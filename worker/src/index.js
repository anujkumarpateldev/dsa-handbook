// AI page assistant proxy (Cloudflare Worker) for one or more static sites,
// such as GitHub Pages. Built for the DSA Handbook; see
// docs/reusable-ai-assistant.md to serve other sites from the same Worker.
//
// The browser sends { path, mode, selection?, messages?, turnstileToken? }.
// The Worker:
//   1. accepts only allowlisted Origins (CORS + server-side check),
//   2. rate-limits per IP and site-wide,
//   3. verifies a Turnstile token when TURNSTILE_SECRET is set,
//   4. fetches the lesson itself from the published site (so callers can only
//      ask about real handbook pages, not send an arbitrary prompt),
//   5. calls DeepSeek with a fixed model, system prompt and max_tokens,
//   6. streams back plain text chunks.
// The DeepSeek key lives only in the DEEPSEEK_API_KEY Worker secret.

import {
  BadRequest,
  LIMITS,
  allOrigins,
  buildMessages,
  cleanText,
  corsHeaders,
  findSite,
  looseText,
  parseSites,
  toClientStream,
  validateBody,
} from './lib.js';

// Fallback limits used only when the rate-limit bindings are missing
// (for example a dashboard-only deploy). Counted per Worker instance, so they
// are weaker than the bindings, but still stop a single client hammering it.
const FALLBACK_IP_LIMIT = 10; // per IP per minute
const FALLBACK_GLOBAL_LIMIT = 60; // per instance per minute
const hits = new Map();
function fallbackLimit(key, limit) {
  const now = Date.now();
  const recent = (hits.get(key) || []).filter((t) => now - t < 60_000);
  if (recent.length >= limit) return false;
  recent.push(now);
  hits.set(key, recent);
  if (hits.size > 5000) hits.clear();
  return true;
}

export default {
  async fetch(request, env, ctx) {
    let sites;
    try {
      sites = parseSites(env);
    } catch (err) {
      console.log('config error', err.message);
      return new Response(JSON.stringify({ error: 'The assistant is misconfigured.' }), { status: 500 });
    }
    const origin = (request.headers.get('Origin') || '').replace(/\/$/, '');
    const originOk = allOrigins(sites).has(origin);
    const cors = originOk ? corsHeaders(origin) : {};
    const json = (status, obj) =>
      new Response(JSON.stringify(obj), { status, headers: { 'Content-Type': 'application/json', ...cors } });

    const url = new URL(request.url);
    if (url.pathname !== '/chat') return json(404, { error: 'Not found.' });
    if (!originOk) return json(403, { error: 'Origin not allowed.' });
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: cors });
    if (request.method !== 'POST') return json(405, { error: 'Use POST.' });
    if (!(request.headers.get('Content-Type') || '').includes('application/json')) {
      return json(415, { error: 'Send JSON.' });
    }
    if (!env.DEEPSEEK_API_KEY) return json(500, { error: 'The assistant is not configured yet.' });

    // Rate limits: Cloudflare bindings when configured, else the in-memory fallback.
    const ip = request.headers.get('CF-Connecting-IP') || 'unknown';
    const ipOk = env.RATE_LIMIT_IP
      ? (await env.RATE_LIMIT_IP.limit({ key: `ip:${ip}` })).success
      : fallbackLimit(`ip:${ip}`, FALLBACK_IP_LIMIT);
    if (!ipOk) return json(429, { error: 'Too many requests. Wait a minute and try again.' });
    const globalOk = env.RATE_LIMIT_GLOBAL
      ? (await env.RATE_LIMIT_GLOBAL.limit({ key: 'global' })).success
      : fallbackLimit('global', FALLBACK_GLOBAL_LIMIT);
    if (!globalOk) return json(429, { error: 'The assistant is busy. Try again in a minute.' });

    // Body: size-capped JSON.
    const raw = await request.text();
    if (raw.length > LIMITS.bodyBytes) return json(413, { error: 'Request too large.' });
    let input;
    try {
      input = validateBody(JSON.parse(raw));
    } catch (err) {
      return json(400, { error: err instanceof BadRequest ? err.message : 'Invalid JSON.' });
    }
    // The page must belong to a site that this Origin is allowed to use.
    const match = findSite(sites, origin, input.path);
    if (!match) return json(404, { error: 'Unknown page.' });
    const { site } = match;
    input.path = match.path;

    // Bot check.
    if (env.TURNSTILE_SECRET) {
      const ok = await verifyTurnstile(env.TURNSTILE_SECRET, input.turnstileToken, ip);
      if (!ok) return json(403, { error: 'Bot check failed. Reload the page and try again.' });
    }

    // Lesson text, fetched from the real site.
    let page;
    try {
      page = await fetchPage(site, input.path);
    } catch {
      return json(502, { error: 'Could not load this page.' });
    }
    if (!page) return json(404, { error: 'Unknown page.' });

    // A highlighted passage must come from this lesson.
    if (input.selection && !looseText(page.text).includes(looseText(input.selection))) {
      return json(400, { error: 'The highlighted text was not found on this page.' });
    }

    const upstream = await fetch(`${env.DEEPSEEK_BASE_URL || 'https://api.deepseek.com'}/chat/completions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${env.DEEPSEEK_API_KEY}` },
      body: JSON.stringify({
        model: env.DEEPSEEK_MODEL || 'deepseek-flash',
        messages: buildMessages({ site, pageTitle: page.title, pageText: page.text, ...input }),
        max_tokens: Math.min(Number(env.MAX_TOKENS) || 1200, 4000),
        temperature: 0.3,
        stream: true,
        thinking: { type: 'disabled' },
      }),
      signal: AbortSignal.timeout(90_000),
    }).catch(() => null);

    if (!upstream || !upstream.ok || !upstream.body) {
      // Log the status for `wrangler tail`, but never echo upstream errors to the browser.
      console.log('deepseek error', upstream && upstream.status, upstream && (await upstream.text().catch(() => '')));
      const busy = upstream && (upstream.status === 429 || upstream.status === 503);
      return json(502, { error: busy ? 'The AI service is busy. Try again shortly.' : 'The AI service failed. Try again later.' });
    }

    return new Response(toClientStream(upstream.body), {
      headers: {
        'Content-Type': 'text/event-stream; charset=utf-8',
        'Cache-Control': 'no-store',
        ...cors,
      },
    });
  },
};

async function verifyTurnstile(secret, token, ip) {
  if (!token) return false;
  const form = new FormData();
  form.append('secret', secret);
  form.append('response', token);
  if (ip !== 'unknown') form.append('remoteip', ip);
  try {
    const res = await fetch('https://challenges.cloudflare.com/turnstile/v0/siteverify', { method: 'POST', body: form });
    const data = await res.json();
    return data.success === true;
  } catch {
    return false;
  }
}

/** Fetches a published page and extracts its title and readable text. Returns null on 404. */
async function fetchPage(site, path) {
  const root = site.contentSelector;
  const res = await fetch(new URL(path, site.siteOrigin).toString(), {
    cf: { cacheTtl: 600, cacheEverything: true },
    redirect: 'follow',
  });
  if (res.status === 404) return null;
  if (!res.ok) throw new Error(`site ${res.status}`);

  let title = '';
  let text = '';
  let skip = 0;
  const rewriter = new HTMLRewriter().on('title', { text: (t) => void (title += t.text) });
  // Text inside these is not lesson content (widget scripts, icons, copy buttons,
  // "Section titled" screen-reader labels).
  for (const tag of ['script', 'style', 'svg', 'button', 'a.sl-anchor-link', '.sr-only']) {
    rewriter.on(`${root} ${tag}`, {
      element(el) {
        skip++;
        el.onEndTag(() => void skip--);
      },
    });
  }
  // Block elements start a new line, so paragraphs and code lines don't run together.
  for (const tag of ['p', 'li', 'h2', 'h3', 'h4', 'h5', 'h6', 'pre', 'tr', 'br', 'blockquote', 'div.ec-line', 'summary', 'figcaption']) {
    rewriter.on(`${root} ${tag}`, {
      element() {
        text += '\n';
      },
    });
  }
  rewriter.on(root, {
    text(t) {
      if (!skip) text += t.text;
    },
  });
  const rewritten = rewriter.transform(res);
  await rewritten.arrayBuffer();

  const suffix = new RegExp(`\\s*[|\\-–—]\\s*${site.name.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\s*$`, 'i');
  title = cleanText(decodeEntities(title)).replace(suffix, '');
  text = cleanText(decodeEntities(text));
  if (!text) return null;
  return { title, text };
}

function decodeEntities(s) {
  return s
    .replace(/&#(\d+);/g, (_, n) => String.fromCodePoint(Number(n)))
    .replace(/&#x([0-9a-f]+);/gi, (_, n) => String.fromCodePoint(parseInt(n, 16)))
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;|&apos;/g, "'")
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&');
}
