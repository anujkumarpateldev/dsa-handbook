# Vite (React, Vue, Svelte...) on GitHub Pages

1. Copy `ai-assistant.js` to `public/ai-assistant.js`.
2. In `index.html`, just before `</body>`:

```html
<script src="%BASE_URL%ai-assistant.js" defer
  data-worker="%VITE_AI_WORKER_URL%"
  data-content="main"
  data-title="h1"
  data-name="AI assistant"
  data-turnstile="%VITE_TURNSTILE_SITE_KEY%"></script>
```

Vite replaces `%VITE_...%` and `%BASE_URL%` in `index.html` at build time (Vite 4.2+). Set the values as GitHub Actions repository variables and pass them to the build step (see `github-actions-build-step.yml`, using the `VITE_` prefix). Make sure `VITE_AI_WORKER_URL` is always set for production builds. Vite leaves an undefined `%VITE_...%` as literal text, so the widget would try to call that text as a URL.

3. **Single-page apps:** the Worker reads the page by downloading its HTML, so it only sees text that is in the HTML file, not text React renders later. The assistant works on pre-rendered or static pages (Astro, Jekyll, Hugo, VitePress, Docusaurus, Next.js static export). For a client-rendered SPA, pre-render the pages (static site generation), or the Worker answers "Unknown page".
