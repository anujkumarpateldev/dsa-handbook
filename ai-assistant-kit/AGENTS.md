# Instructions for AI agents: add the AI assistant to an app

You are adding the AI page assistant from this kit to a **separate** static web app (usually hosted on GitHub Pages). Each app has its **own** DeepSeek key, **own** Cloudflare Worker and **own** GitHub Actions variables. Do not point an app at another app's Worker.

Source of truth (copy these files exactly; do not rewrite them):
- `ai-assistant-kit/worker.js`: Cloudflare Worker
- `ai-assistant-kit/ai-assistant.js`: browser widget
- Raw URLs: `https://raw.githubusercontent.com/anujkumarpateldev/dsa-handbook/main/ai-assistant-kit/<file>`

Human-facing guide with the same steps: `ai-assistant-kit/README.md`.

## Hard rules

1. **Never** put a DeepSeek (or any AI provider) API key in the app's repo, code, build output, `.env` files that get committed, GitHub Actions variables, or GitHub Actions secrets used by the site build. The key exists only as the Worker secret `DEEPSEEK_API_KEY`, and the **user** sets it themselves in Cloudflare. Never ask the user to paste the key into a chat, issue or PR.
2. Do not loosen the Worker's protections: origin check, path check under `SITE_BASE_PATH`, server-side page download, fixed system prompt, size limits, rate limits, Turnstile check and text-only rendering. Only change values in the **CONFIG** block.
3. The Worker URL and the Turnstile **site** key are public. Putting them in HTML or GitHub Actions **variables** is fine. The Turnstile **secret** key is a Worker secret only.
4. You cannot deploy the Worker or create Cloudflare or DeepSeek accounts for the user. Prepare everything, then give the user the exact dashboard steps (README sections 1 to 3).

## Values to determine (inspect the repo first, ask the user only for what you can't find)

| Value | How to find it |
| --- | --- |
| Site origin | GitHub Pages URL host: `https://<owner>.github.io` for project and user pages, or the custom domain in `CNAME` or the Pages settings. |
| Base path | `/<repo-name>/` for project pages (check the framework's `base`, `baseurl`, `basePath` or `publicPath` config), `/` for user pages or custom domains. |
| Content selector | Open a built page and pick **one** selector wrapping the main text: `main`, `article`, `.markdown-body`, `.sl-markdown-content` (Starlight), `.theme-doc-markdown` (Docusaurus), `.vp-doc` (VitePress)... It must exist on every page and must not be a comma list. |
| Title element | Where the Explain button goes. Usually `h1`. Use `none` if the app has no h1, and add an element with `data-ai-explain` yourself. |
| App name and description | From the README or site title. `SITE_ABOUT` is one sentence plus style rules (for example "Use Python for code"). |
| Worker name and URL | Ask the user, or propose `<repo>-ai`. The URL is `https://<worker-name>.<their-subdomain>.workers.dev`. Until they deploy, use a build variable so no URL is hard-coded. |
| Static folder | Where files are copied verbatim to the site root: `public/` (Vite, Astro, CRA, Next), `static/` (Hugo, Docusaurus, SvelteKit), repo root or `assets/` (Jekyll, plain HTML). |

If the app is a **client-rendered SPA** (content only appears after JavaScript runs), tell the user that the Worker reads the HTML file, so it needs pre-rendered or static pages. Do not work around this by sending page text from the browser, because that would let anyone send arbitrary prompts.

## Steps

1. **Copy the widget:** `ai-assistant-kit/ai-assistant.js` goes to `<static folder>/ai-assistant.js`, unchanged.
2. **Add the script tag** to the shared layout or template (every page), just before `</body>`:
   ```html
   <script src="<BASE_PATH>ai-assistant.js" defer
     data-worker="<WORKER_URL>"
     data-content="<CONTENT_SELECTOR>"
     data-title="h1"
     data-name="AI assistant"
     data-turnstile="<TURNSTILE_SITE_KEY or empty>"></script>
   ```
   - With a build step, fill `data-worker` and `data-turnstile` from public build env vars, and render **nothing** when the Worker URL is empty (see `examples/astro.md` and `examples/vite-react.md`).
   - Plain HTML with no build step: hard-code the Worker URL (it is public).
3. **Wire the GitHub Actions variables** (build-step apps): in the Pages workflow's build step, add
   ```yaml
   env:
     <PREFIX>AI_WORKER_URL: ${{ vars.AI_WORKER_URL }}
     <PREFIX>TURNSTILE_SITE_KEY: ${{ vars.TURNSTILE_SITE_KEY }}
   ```
   where `<PREFIX>` is the framework's client prefix (`PUBLIC_`, `VITE_`, `NEXT_PUBLIC_`, `REACT_APP_`). Use `vars.`, never `secrets.`. The user creates the variables under **Settings > Secrets and variables > Actions > Variables**.
4. **Prepare the Worker:** copy `ai-assistant-kit/worker.js` into the app repo (for example `ai-worker/worker.js`) and fill the **CONFIG** block with the values above: `ALLOWED_ORIGINS`, `SITE_ORIGIN`, `SITE_BASE_PATH`, `CONTENT_SELECTOR`, `SITE_NAME`, `SITE_ABOUT`, and optionally `SITE_TOPICS` and `EXPLAIN_PROMPT`. Change nothing outside CONFIG. Optionally add `ai-worker/wrangler.toml` from `wrangler.toml.example`, with a unique Worker `name` and unique `namespace_id` values.
5. **Theme (optional):** map `--aia-*` CSS variables to the app's design tokens (README "Theming").
6. **Verify locally if you can run commands:** the site build passes. Optionally run `npx wrangler dev ai-worker/worker.js` with a git-ignored `.dev.vars` that holds a **placeholder** key, `ALLOWED_ORIGINS=http://localhost:<port>` and `SITE_ORIGIN=http://localhost:<port>`, serve the built site, and check that `POST /chat` from a wrong origin returns 403 and a path outside the base returns 400 "Unknown page.". Make sure `.dev.vars` and `.wrangler/` are in `.gitignore`.
7. **Hand off to the user** with these exact steps (from README sections 1 to 3 and 5):
   1. Create a DeepSeek key for this app and keep a small prepaid balance.
   2. In Cloudflare, go to **Workers & Pages > Create > Hello World**, name it `<worker-name>`, then **Edit code**. Paste `ai-worker/worker.js` and click **Deploy**.
   3. Go to **Settings > Variables and Secrets > Add** and add a **Secret** `DEEPSEEK_API_KEY`. Click **Deploy**.
   4. Optional: add a Turnstile widget for `<hostname>`, the `TURNSTILE_SECRET` secret on the Worker, and the `TURNSTILE_SITE_KEY` repo variable.
   5. Add the repo variable `AI_WORKER_URL` = `https://<worker-name>.<subdomain>.workers.dev`, then re-run the Pages workflow.
   6. Check: `<worker URL>/chat` in a browser shows `{"error":"Origin not allowed."}`. Then open a page and click **Explain with AI**.

## Done when

- `ai-assistant.js` is published with the site, and the tag renders only when a Worker URL is configured.
- The Worker file's CONFIG matches the site (origin, base path, content selector, name, description).
- No API key appears anywhere in the repo, its history or the build output (`grep -ri "sk-" dist/` finds nothing).
- The user has the hand-off steps.
