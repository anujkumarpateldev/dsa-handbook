# Astro (including Starlight)

1. Copy `ai-assistant.js` to `public/ai-assistant.js`.
2. Add to your base layout (or, for Starlight, a `Footer` component override):

```astro
---
const worker = import.meta.env.PUBLIC_AI_WORKER_URL;
const turnstile = import.meta.env.PUBLIC_TURNSTILE_SITE_KEY || '';
const src = `${import.meta.env.BASE_URL.replace(/\/$/, '')}/ai-assistant.js`;
---
{worker && (
  <script is:inline defer src={src}
    data-worker={worker}
    data-content="main"
    data-title="h1"
    data-name="AI assistant"
    data-turnstile={turnstile}></script>
)}
```

For Starlight use `data-content=".sl-markdown-content"` (and the same `CONTENT_SELECTOR` in the Worker). To theme it with Starlight colours, add to your custom CSS:

```css
ai-page-assistant {
  --aia-accent: var(--sl-color-accent);
  --aia-accent-soft: var(--sl-color-accent-low);
  --aia-on-accent: var(--sl-color-black);
  --aia-bg: var(--sl-color-bg);
  --aia-bg-alt: var(--sl-color-bg-nav);
  --aia-text: var(--sl-color-white);
  --aia-muted: var(--sl-color-gray-3);
  --aia-border: var(--sl-color-hairline-light);
  --aia-bubble: var(--sl-color-gray-6);
}
```

3. Pass `PUBLIC_AI_WORKER_URL` and `PUBLIC_TURNSTILE_SITE_KEY` to the build step (see `github-actions-build-step.yml`).
