// @ts-check
import katex from 'katex';

/**
 * Renders `$inline$` and `$$display$$` math in lessons to static HTML at build
 * time with KaTeX, so pages need no math JavaScript in the browser. A formula
 * that does not parse fails the build instead of shipping a broken page.
 *
 * Needs `features: { math: true }` on the Markdown processor, and KaTeX's
 * stylesheet in `customCss`. See astro.config.mjs.
 */
const render = (/** @type {string} */ tex, /** @type {boolean} */ displayMode) => ({
  raw: katex.renderToString(tex, { displayMode, throwOnError: true, strict: 'error' }),
  mdxExpressions: false,
});

export const katexPlugin = {
  name: 'katex',
  math: (/** @type {{ value: string }} */ node) => render(node.value, true),
  inlineMath: (/** @type {{ value: string }} */ node) => render(node.value, false),
};
