# Reusable AI assistant for any GitHub Pages site

Use these steps to add the same **Explain with AI** button, **Explain selection** bubble and movable **Ask AI** chat to any static site (GitHub Pages, plain HTML, Jekyll, Hugo, Astro, a Vite or React build...). It's the same setup as the DSA Handbook, written so you can repeat it for each app.

You need two pieces, and both live in this repo:

| Piece | File | Where it runs |
| --- | --- | --- |
| Worker (holds the DeepSeek key) | [`worker/dashboard/worker.js`](../worker/dashboard/worker.js) | Cloudflare, deployed once |
| Widget (the buttons and chat) | [`public/ai-assistant.js`](../public/ai-assistant.js) | Copied into each site |

```
Your sites (GitHub Pages)  ──POST /chat──▶  one Cloudflare Worker  ──▶  DeepSeek
  page path + question                      key stored as a secret
                                            checks origin + path against SITES
                                            fetches the page text itself
```

## One Worker or one per site?

**One Worker can serve all your sites.** You list them in a single `SITES` variable. Each request is matched by its **Origin** and its **page path**, so a site can only ask about its own pages.

All your project sites share one origin, `https://anujkumarpateldev.github.io`, so the **`basePath`** (`/dsa-handbook/`, `/my-other-app/`...) is what tells them apart. The Worker only answers for paths you have listed.

Use **one Worker** (recommended) when the sites are yours and have modest traffic: one key, one place to rotate it, one bill.

Use **a separate Worker per site** when a site needs its own DeepSeek key or budget, different rate limits, or belongs to someone else. Repeat Part A for it, with its own name and key.

Rate limits are shared by every site on a Worker: 10 requests a minute per visitor and 60 a minute in total.

---

## Part A: the Worker (once, in the browser)

Skip this if you already deployed the DSA Handbook Worker. Go to Part B and only update it.

1. **DeepSeek:** create an API key used only for these sites, and keep only a small prepaid balance (for example 2 to 5 USD).
2. **Cloudflare dashboard:** **Workers & Pages**, then **Create**, then **Start with Hello World**. Name it, for example `my-ai`, and click **Deploy**.
3. Click **Edit code**. Replace **everything** in `worker.js` with the contents of [`worker/dashboard/worker.js` (raw)](https://raw.githubusercontent.com/anujkumarpateldev/dsa-handbook/main/worker/dashboard/worker.js). Click **Deploy**.
4. **Settings > Variables and Secrets > Add**, type **Secret**, name `DEEPSEEK_API_KEY`, value: your key. Click **Deploy**.
5. (Recommended) **Turnstile:** in the dashboard, open **Turnstile**, then **Add widget**. Add the hostname of every site (`anujkumarpateldev.github.io` covers all your project sites) and choose **Invisible**. Store the secret key as a **Secret** named `TURNSTILE_SECRET`. You'll put the site key in each site in Part C.
6. (Optional) If **Settings > Bindings > Add binding** offers **Rate limiting**, add `RATE_LIMIT_IP` (10 per 60 s) and `RATE_LIMIT_GLOBAL` (60 per 60 s). If it isn't offered, the Worker uses built-in limits with the same numbers.

## Part B: tell the Worker about your sites

<a id="config"></a>

### ✏️ The config block: the only site-specific part

Add a variable in **Settings > Variables and Secrets > Add**, type **Text** (or JSON), named **`SITES`**, with one entry per site:

```json
[
  {
    "name": "DSA Handbook",
    "about": "a site that teaches data structures and algorithms for senior and principal software engineer interviews. Use Java for code unless the learner asks for another language.",
    "topics": "data structures, algorithms, maths for computer science, system design and software interviews",
    "siteOrigin": "https://anujkumarpateldev.github.io",
    "basePath": "/dsa-handbook/",
    "contentSelector": ".sl-markdown-content"
  },
  {
    "name": "My Other App",
    "about": "a site about <what this app teaches or does>.",
    "siteOrigin": "https://anujkumarpateldev.github.io",
    "basePath": "/my-other-app/",
    "contentSelector": "main"
  }
]
```

A full example is in [`worker/sites.example.json`](../worker/sites.example.json).

| Field | Required | Meaning |
| --- | --- | --- |
| `siteOrigin` | yes | Scheme and host the site is served from, with no path. For GitHub project pages, `https://<user>.github.io`. For a custom domain, `https://example.com`. |
| `basePath` | yes | Path where the site lives. For a project page, `/<repo-name>/`. For a user page or custom domain, `/`. |
| `contentSelector` | yes | **One** CSS selector for the element holding the page's main text, such as `main`, `article`, `#content` or `.markdown-body`. The Worker reads only the text inside it. It must match `data-content` in Part C. |
| `name` | yes | Shown to the model ("You are the assistant inside …"). |
| `about` | recommended | One sentence on what the site is for, plus any style rules (language for code, tone). |
| `topics` | optional | What the assistant may help with. Anything else is politely declined. Defaults to "the subject of *name* and closely related questions". |
| `explainPrompt` | optional | What **Explain with AI** asks for. The default is the core idea, key points, an example and two check questions. |
| `origins` | optional | Extra allowed origins, for example `["http://localhost:5173"]` for local testing. Defaults to `[siteOrigin]`. |

**Important:** once `SITES` is set, it **replaces** the built-in DSA Handbook settings. Keep the DSA Handbook entry in the list, as in the example above.

Click **Deploy** after each change. To add another app later, add another entry and deploy again. Nothing in the existing sites changes.

To check it, open `https://<your-worker>.workers.dev/chat` in a browser. `{"error":"Origin not allowed."}` means it's running. `{"error":"The assistant is misconfigured."}` means the `SITES` JSON has a mistake (see Troubleshooting).

## Part C: add the widget to a site

1. Copy [`public/ai-assistant.js`](../public/ai-assistant.js) into the site's repo, wherever its static files are published. For example, the repo root for a plain HTML site, `public/` for Vite, Astro or Create React App, or `assets/` for Jekyll.
2. Add this tag just before `</body>` on every page (in a layout or template, if the site has one):

   ```html
   <script src="/my-other-app/ai-assistant.js" defer
     data-worker="https://my-ai.<your-subdomain>.workers.dev"
     data-content="main"
     data-title="h1"
     data-name="AI assistant"
     data-turnstile=""></script>
   ```

   | Attribute | Meaning |
   | --- | --- |
   | `src` | Path to the copied file. Include the repo name for project pages (`/<repo>/ai-assistant.js`). |
   | `data-worker` | Your Worker URL, without `/chat`. **This is public by design.** It is not the key, so it can sit in the HTML. |
   | `data-content` | Same selector as `contentSelector` in `SITES`. Highlighting only works inside it. |
   | `data-title` | The **Explain with AI** button is added right after this element. Default `h1`. Use `none` to place your own button instead: any element with the attribute `data-ai-explain` works. |
   | `data-name` | Title of the chat panel. |
   | `data-turnstile` | The Turnstile **site key** from Part A step 5, or leave it empty. If `TURNSTILE_SECRET` is set on the Worker, every site must have the site key here. |

3. Commit and push. GitHub Pages publishes it, and the buttons appear.

**Sites with a build step and environment variables** (Vite, Astro...) can render the tag from a variable such as `VITE_AI_WORKER_URL`, set as a GitHub Actions **repository variable**, so the URL isn't hard-coded. That's what the DSA Handbook does with `AI_WORKER_URL`. Either way the value is public.

**Colours:** the widget picks light or dark from the OS, or from `data-theme="dark"` / `data-theme="light"` on `<html>`. To match your site's colours, override the CSS variables:

```css
ai-page-assistant {
  --aia-accent: #0a7cff;     /* buttons and highlights */
  --aia-on-accent: #fff;     /* text on accent */
  --aia-bg: #fff;  --aia-bg-alt: #f5f5f7;  --aia-text: #222;  --aia-muted: #777;
  --aia-border: #ddd;  --aia-bubble: #eee;  --aia-code-bg: #f3f3f3;
}
```

## Checklist for each new app

- [ ] Add an entry to `SITES` on the Worker (Part B) and click **Deploy**.
- [ ] Copy `ai-assistant.js` into the app and add the `<script>` tag (Part C).
- [ ] If Turnstile is on, make sure the app's hostname is on the Turnstile widget and the site key is in `data-turnstile`.
- [ ] Push, open a page, and click **Explain with AI**.

## Security model (same for every site)

- The DeepSeek key exists only as a Worker secret. It is never in any repo, build or browser.
- The Worker accepts only listed origins, and only paths under a listed `basePath` for that origin.
- The browser sends only the page **path**. The Worker downloads the page itself from `siteOrigin` and reads the text inside `contentSelector`, so callers can't send their own documents or prompts. Highlighted text must appear on that page.
- Model, system prompt, `max_tokens` (1200) and temperature are fixed on the Worker.
- There are per-visitor and overall rate limits, plus optional Turnstile, plus your small prepaid DeepSeek balance as the final cap.
- Answers are rendered as text only, so a model reply can't inject HTML or scripts into your site.

## Troubleshooting

| Message in the chat | Cause | Fix |
| --- | --- | --- |
| Origin not allowed. | The site's origin isn't in `SITES` (or `origins`). | Check `siteOrigin`: scheme and host only, no trailing path. |
| Unknown page. | The path isn't under any `basePath` for that origin, the page returned 404 to the Worker, or the Worker found no text inside `contentSelector`. | Check `basePath` (needs leading and trailing `/`), that the page is public, and that `contentSelector` matches an element on the published page. |
| Could not load this page. | The Worker couldn't fetch the page (the site was down or returned an error). | Open the page yourself and try again. |
| The highlighted text was not found on this page. | The highlight was outside `contentSelector`, or the text is added by JavaScript after load. | Highlight text inside the main content. Pages that render their text with JavaScript only (single-page apps) can't be read by the Worker. Use pre-rendered or static HTML. |
| Bot check failed. | `TURNSTILE_SECRET` is set but the site has no or a wrong `data-turnstile`, or its hostname isn't on the Turnstile widget. | Add the site key and hostname. |
| The assistant is misconfigured. | `SITES` isn't valid JSON or an entry is wrong. | Paste it into a JSON validator. Each entry needs `siteOrigin` like `https://x.github.io` and a single, simple `contentSelector`. |
| The assistant is not configured yet. | `DEEPSEEK_API_KEY` secret is missing. | Part A step 4. |

Updating the Worker code later: paste the new [`worker/dashboard/worker.js`](../worker/dashboard/worker.js) and click **Deploy**. Your secrets and `SITES` stay in place. Updating the widget: copy the new `public/ai-assistant.js` into each site.
