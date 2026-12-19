# AI study assistant: setup and security

Every lesson can have an **Explain with AI** button under its title, an **Ask AI** chat panel in the corner, and an **Explain selection** bubble when you highlight text. Answers come from DeepSeek and use the current lesson as context.

Want the same assistant on your other GitHub Pages sites? See [reusable-ai-assistant.md](reusable-ai-assistant.md): one Worker can serve them all.

The feature stays hidden until you finish the steps below, so merging the code changes nothing on the live site.

## How it works

```
Browser (GitHub Pages)  ──POST /chat──▶  Cloudflare Worker  ──▶  DeepSeek API
  page path + question                    holds the API key
                                          checks origin, rate limit, Turnstile
                                          fetches the lesson text itself
```

GitHub Pages only serves static files, so anything in the site's HTML or JavaScript is public. The DeepSeek key therefore lives **only** in a Cloudflare Worker secret. The browser never sees it, and it is never in this repo.

The Worker is locked down so it can't be used as a free general-purpose AI endpoint:

| Protection | What it does |
| --- | --- |
| Origin allowlist | CORS plus a server-side check. Only `https://anujkumarpateldev.github.io` is accepted. (Headers can be forged by scripts, so this is only the first layer.) |
| Per-IP rate limit | 10 requests a minute per visitor (`RATE_LIMIT_IP` in `worker/wrangler.toml`). |
| Site-wide rate limit | 60 requests a minute in total, per Cloudflare location (`RATE_LIMIT_GLOBAL`). Caps the damage from many IPs at once. |
| Turnstile (optional) | Cloudflare's free invisible bot check. Each request needs a fresh token, verified on the server. |
| Fixed model and prompt | Model, system prompt, `max_tokens` (1200), temperature and thinking mode are set by the Worker. Callers can't change them or add a system message. |
| Lesson fetched server-side | The browser sends only the page path. The Worker fetches that page from the published site and rejects paths outside `/dsa-handbook/`. Highlighted text must actually appear on that page. |
| Size limits | Questions up to 1,000 characters, 10 messages of history, highlights up to 2,000 characters, 16 KB per request. |
| No upstream leaks | DeepSeek errors and usage data are never forwarded to the browser. |
| Safe rendering | Answers are rendered with `textContent` only, so model output can't inject HTML or scripts. |

## One-time setup (about 15 minutes)

You run these yourself. Nobody else needs your key.

### 1. Protect your DeepSeek account

1. In the [DeepSeek platform](https://platform.deepseek.com/), create a **new API key used only for this site**, named something like `dsa-handbook`.
2. DeepSeek is prepaid. Keep only a small balance on the account (for example 2 to 5 USD) so that, in the worst case, abuse can only spend that.

### 2. Deploy the Worker

You need a free [Cloudflare account](https://dash.cloudflare.com/sign-up) and Node 22+.

```bash
cd worker
npm install
npx wrangler login                        # opens the browser to sign in to Cloudflare
npx wrangler secret put DEEPSEEK_API_KEY  # paste the key when prompted; it is never written to disk
npx wrangler deploy
```

`wrangler deploy` prints the Worker URL, for example `https://dsa-handbook-ai.<your-subdomain>.workers.dev`. Keep it for step 4.

If you later serve the site from a custom domain, add it to `ALLOWED_ORIGINS` and `SITE_ORIGIN` in `worker/wrangler.toml` and deploy again.

#### Or: deploy from the browser (no CLI)

If you'd rather not install anything, you can do the same thing in the Cloudflare dashboard. The Worker is also published as **one file**, [`worker/dashboard/worker.js`](../worker/dashboard/worker.js), which is the same code as `worker/src` bundled together. It already has the right settings for this site built in, so you don't need to add any plain variables.

1. In the [Cloudflare dashboard](https://dash.cloudflare.com/), open **Workers & Pages**, then **Create**, then **Start with Hello World**. Name it `dsa-handbook-ai` and click **Deploy**.
2. Click **Edit code**. The editor shows one file (`worker.js`). Select all of its contents and delete them.
3. Open [`worker/dashboard/worker.js` (raw)](https://raw.githubusercontent.com/anujkumarpateldev/dsa-handbook/main/worker/dashboard/worker.js), copy **everything**, and paste it into that same `worker.js`. Don't create extra files and don't rename it. Click **Deploy**.
4. Go back to the Worker, open **Settings**, then **Variables and Secrets**, then **Add**:
   - Type **Secret**, name `DEEPSEEK_API_KEY`, value: your DeepSeek key. Click **Deploy**.
   - (Optional, after step 3 below) Type **Secret**, name `TURNSTILE_SECRET`, value: your Turnstile secret key.
5. **Rate limits.** If **Settings > Bindings > Add binding** offers **Rate limiting**, add two bindings: `RATE_LIMIT_IP` with limit `10` per `60` seconds, and `RATE_LIMIT_GLOBAL` with limit `60` per `60` seconds. If your dashboard doesn't offer it, skip this step: the Worker then uses a built-in fallback with the same limits. The fallback is counted per Worker instance, so it is weaker, which makes Turnstile and a small DeepSeek balance more important.
6. **Check it's running.** Open `https://dsa-handbook-ai.<your-subdomain>.workers.dev/chat` in your browser. You should see `{"error":"Origin not allowed."}`. That means the Worker is up and is refusing anything that isn't your site, which is correct.
7. Continue with step 3 (Turnstile) and step 4 (repository variables) below. The Worker URL is the one from step 6, without `/chat`.

Optional plain variables you can add under **Variables and Secrets** (type **Text**): `ALLOWED_ORIGINS` and `SITE_ORIGIN` if you move to a custom domain, `MAX_TOKENS` (default 1200), `DEEPSEEK_MODEL` (default `deepseek-flash`).

To update a dashboard-deployed Worker after the code changes, paste the new `worker/dashboard/worker.js` again and click **Deploy**. Your secrets stay in place.

### 3. (Recommended) Turn on Turnstile

1. In the Cloudflare dashboard, open **Turnstile** and **Add widget**. Hostname: `anujkumarpateldev.github.io`. Widget mode: **Invisible**.
2. Copy the **site key** (public) and the **secret key** (private).
3. Store the secret in the Worker:
   ```bash
   cd worker
   npx wrangler secret put TURNSTILE_SECRET
   ```
   From now on the Worker rejects requests without a valid token. Do step 4 straight away, otherwise the assistant shows "Bot check failed".

### 4. Turn the feature on for the site

In GitHub, open the repo's **Settings > Secrets and variables > Actions > Variables** tab and add **repository variables** (not secrets; both values are public by design):

| Name | Value |
| --- | --- |
| `AI_WORKER_URL` | The Worker URL from step 2, without a trailing slash |
| `TURNSTILE_SITE_KEY` | The Turnstile site key from step 3 (skip if you didn't do step 3) |

Then re-run the **Test and deploy** workflow (Actions tab, **Run workflow**) or push to `main`. The buttons appear after the deploy.

## Running it locally

```bash
# terminal 1: the Worker
cd worker
cp .dev.vars.example .dev.vars   # put your key in .dev.vars (git-ignored)
npm run dev                      # http://localhost:8787

# terminal 2: the site, pointed at the local Worker
PUBLIC_AI_WORKER_URL=http://localhost:8787 npm run build
npx astro preview                # http://localhost:4321/dsa-handbook/
```

The Worker fetches lesson text from `SITE_ORIGIN`, so the local preview has to be running. `npm run dev` for the site also works, but the Worker reads the built HTML, so `astro preview` is closer to production.

Unit tests for the Worker's validation and streaming code: `cd worker && npm test` (also run in CI).

After changing anything in `worker/src`, run `cd worker && npm run bundle` to regenerate `worker/dashboard/worker.js`. CI fails if the bundle is out of date.

## Operating it

- **Watch usage:** `npx wrangler tail` streams Worker logs. DeepSeek's dashboard shows token spend.
- **Change limits:** edit the `[[ratelimits]]` blocks or `MAX_TOKENS` in `worker/wrangler.toml`, then `npx wrangler deploy`.
- **Change the model:** set `DEEPSEEK_MODEL` in `worker/wrangler.toml` (default `deepseek-flash`, with thinking turned off for fast, cheap answers).
- **Rotate the key:** create a new key in DeepSeek, run `npx wrangler secret put DEEPSEEK_API_KEY` again, then delete the old key in DeepSeek.
- **Turn it off quickly:** delete the `AI_WORKER_URL` variable and redeploy the site, or run `npx wrangler delete` to remove the Worker.
- **If a key ever lands in git history or a chat:** revoke it in DeepSeek immediately. Deleting the commit is not enough.
