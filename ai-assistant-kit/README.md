# AI assistant kit

Copy-and-adapt code that adds an **AI chat box** to any static website (GitHub Pages, plain HTML, Jekyll, Hugo, Astro, a Vite build...):

- an **Explain with AI** button under the page title,
- an **Explain selection** bubble when the reader highlights text,
- a floating **Ask AI** chat that answers with the current page as context. It can be dragged anywhere and minimized.

Answers come from DeepSeek through a **Cloudflare Worker**, so the API key never reaches the browser or the repo. This is the same code that runs the DSA Handbook's assistant.

**Each app gets its own setup:** its own DeepSeek key, its own Worker and its own GitHub Actions variables. Nothing is shared between apps.

> **For AI coding agents:** follow [AGENTS.md](AGENTS.md). It has the exact integration steps and the values you must ask the user for.

## Files

| File | What it is | Where it goes |
| --- | --- | --- |
| [`worker.js`](worker.js) | The Cloudflare Worker, one file with no dependencies. It has a **CONFIG** block at the top. | Pasted into the Cloudflare dashboard, or deployed with Wrangler |
| [`ai-assistant.js`](ai-assistant.js) | The chat widget, one file with no dependencies. | Copied into the app's published static files |
| [`wrangler.toml.example`](wrangler.toml.example) | Config for deploying `worker.js` with the CLI, including rate-limit bindings. | Optional |
| [`examples/`](examples/) | Snippets for plain HTML, Astro or Starlight, Vite, and the GitHub Actions build step. | Reference |
| [`test/worker.test.js`](test/worker.test.js) | Unit tests for the Worker's validation (`node --test ai-assistant-kit/test/*.test.js`). | Reference |

## How it works

```
App page (GitHub Pages)  ──POST /chat { path, question }──▶  the app's Worker  ──▶  DeepSeek
  ai-assistant.js                                         key = Worker secret
                                                          checks Origin + path
                                                          downloads the page itself
```

The browser sends only the **page path** and the question. The Worker downloads that page from the app's own site, reads the text inside `CONTENT_SELECTOR`, and builds a fixed prompt. So the Worker can't be used as a free general-purpose AI endpoint.

## Setup for one app (about 15 minutes)

You need: the app's GitHub Pages URL, a Cloudflare account (free) and a DeepSeek account.

### 1. DeepSeek key

In the [DeepSeek platform](https://platform.deepseek.com/), create an API key **for this app only**. Keep only a small prepaid balance on the account (for example 2 to 5 USD). That balance is your worst-case spend.

### 2. Worker (Cloudflare dashboard, no CLI)

1. **Workers & Pages**, then **Create**, then **Start with Hello World**. Name it after the app (for example `my-app-ai`) and click **Deploy**.
2. Click **Edit code**. Replace everything in `worker.js` with this kit's [`worker.js`](worker.js).
3. Edit the **CONFIG** block at the top of the file, or leave it and set the same names as **Text** variables in step 5 (variables win):

   | Setting | Example | Meaning |
   | --- | --- | --- |
   | `ALLOWED_ORIGINS` | `https://alice.github.io` | Origin(s) allowed to call the Worker. Scheme and host only, comma-separated. |
   | `SITE_ORIGIN` | `https://alice.github.io` | Where the Worker downloads pages from. |
   | `SITE_BASE_PATH` | `/my-app/` | The app's path: `/<repo>/` for a project page, `/` for a user page or custom domain. |
   | `CONTENT_SELECTOR` | `main` | One CSS selector for the main text on each page, such as `main`, `article`, `.markdown-body` or `.sl-markdown-content`. |
   | `SITE_NAME` | `My App` | Name used in the prompt. |
   | `SITE_ABOUT` | `a site that teaches Rust to beginners. Use Rust for code.` | One sentence on what the app is for, plus style rules. |
   | `SITE_TOPICS` | *(optional)* `Rust programming and tooling` | What the assistant may help with. Anything else is declined. |
   | `EXPLAIN_PROMPT` | *(optional)* | What **Explain with AI** should produce. |
   | `DEEPSEEK_MODEL`, `MAX_TOKENS` | `deepseek-flash`, `1200` | Model and answer length. |

4. Click **Deploy**.
5. **Settings > Variables and Secrets > Add**, type **Secret**, name `DEEPSEEK_API_KEY`, value: the key from step 1. Click **Deploy**.
6. **Rate limits (optional):** if **Settings > Bindings > Add binding** offers **Rate limiting**, add `RATE_LIMIT_IP` (10 per 60 s) and `RATE_LIMIT_GLOBAL` (60 per 60 s). If not, the Worker uses built-in limits with the same numbers, counted per instance, so they're weaker.
7. **Check it:** open `https://my-app-ai.<subdomain>.workers.dev/chat`. `{"error":"Origin not allowed."}` means it's running.

**With the CLI instead:** copy `worker.js` and `wrangler.toml.example` (renamed to `wrangler.toml`) into a folder, edit the values, then run `npx wrangler login`, `npx wrangler secret put DEEPSEEK_API_KEY` and `npx wrangler deploy`. This also sets up the rate-limit bindings.

### 3. Turnstile bot check (recommended)

In Cloudflare, open **Turnstile**, then **Add widget**. Add the app's hostname (for example `alice.github.io`) and choose **Invisible**. Then:
- On the Worker: add a **Secret** `TURNSTILE_SECRET` with the secret key.
- In the app: put the **site key** in `data-turnstile` (step 4).

Once `TURNSTILE_SECRET` is set, requests without a valid token are rejected. Add the site key to the app at the same time.

### 4. Widget in the app

1. Copy [`ai-assistant.js`](ai-assistant.js) into the app's published static folder (repo root, `public/`, `static/` or `assets/`, depending on the framework).
2. Add before `</body>` on every page, or in the shared layout:

   ```html
   <script src="/my-app/ai-assistant.js" defer
     data-worker="https://my-app-ai.<subdomain>.workers.dev"
     data-content="main"
     data-title="h1"
     data-name="AI assistant"
     data-turnstile=""></script>
   ```

   | Attribute | Meaning |
   | --- | --- |
   | `data-worker` | The Worker URL, without `/chat`. **Public by design.** It is not the key. |
   | `data-content` | **Same** selector as `CONTENT_SELECTOR`. Highlighting only works inside it. |
   | `data-title` | The **Explain with AI** button is inserted after this element. Use `none` and add your own element with the `data-ai-explain` attribute to place it yourself. |
   | `data-name` | Chat panel title. |
   | `data-turnstile` | Turnstile site key, or empty. |

3. Framework-specific versions are in [`examples/`](examples/).

### 5. GitHub Actions variables (apps with a build step)

To keep the Worker URL out of the source, render the tag from build-time variables. In the app's repo, go to **Settings > Secrets and variables > Actions > Variables** and add:

- `AI_WORKER_URL`: the Worker URL
- `TURNSTILE_SITE_KEY`: optional

Pass them to the build step with the framework's public prefix (see [`examples/github-actions-build-step.yml`](examples/github-actions-build-step.yml)). These are **variables, not secrets**, because both values end up in the public HTML anyway. The DeepSeek key is **never** a GitHub variable or secret.

Plain HTML sites without a build can simply hard-code the Worker URL in the tag.

## Theming

The widget follows the OS light or dark setting, or `data-theme="light|dark"` on `<html>`. Override the colours with CSS:

```css
ai-page-assistant {
  --aia-accent: #0a7cff;  --aia-accent-soft: #e3efff;  --aia-on-accent: #fff;
  --aia-bg: #fff;  --aia-bg-alt: #f5f5f7;  --aia-text: #222;  --aia-muted: #777;
  --aia-border: #ddd;  --aia-bubble: #eee;  --aia-code-bg: #f3f3f3;  --aia-error: #c00;
}
```

## Security model

- The DeepSeek key exists only as a Cloudflare Worker **secret**. It is never in a repo, a build, a GitHub variable or the browser.
- The Worker only accepts `ALLOWED_ORIGINS`, and only page paths under `SITE_BASE_PATH`.
- The Worker downloads the page itself, so callers can't supply their own text. Highlighted text must appear on that page.
- The model, system prompt, `max_tokens` and temperature are fixed on the server. Callers can't add a system message.
- Questions are capped at 1,000 characters, history at 10 messages, highlights at 2,000 characters and request bodies at 16 KB.
- There are per-IP and overall rate limits, optional Turnstile, and a small prepaid balance as the final cap.
- Answers are rendered with `textContent` only, so model output can't inject HTML or scripts.
- DeepSeek errors and usage data are never forwarded to the browser.

## Troubleshooting

| Message in the chat | Fix |
| --- | --- |
| Origin not allowed. | `ALLOWED_ORIGINS` must be exactly the scheme and host the page is served from (no path, no trailing slash). |
| Unknown page. | Check that `SITE_BASE_PATH` matches the app's path, that the page is public, and that `CONTENT_SELECTOR` matches an element on the published page. Client-rendered single-page apps have no text in their HTML: pre-render them. |
| The highlighted text was not found on this page. | Highlight inside the main content area (`data-content`). |
| Bot check failed. | `TURNSTILE_SECRET` is set on the Worker, but the app has no or a wrong `data-turnstile`, or the hostname isn't on the Turnstile widget. |
| The assistant is not configured yet. | Add the `DEEPSEEK_API_KEY` secret and click **Deploy**. |
| The AI service failed / is busy. | Check the DeepSeek balance and key. The Worker's logs (dashboard, then **Logs**, or `npx wrangler tail`) show DeepSeek's error. |
| No buttons appear. | Check the browser console. `data-worker is missing` means the build variable was empty. |

## Updating

- **Worker:** paste the new `worker.js` again. Keep your CONFIG values, or keep them in dashboard variables so a paste never overwrites them. Secrets stay in place.
- **Widget:** copy the new `ai-assistant.js` into the app.
