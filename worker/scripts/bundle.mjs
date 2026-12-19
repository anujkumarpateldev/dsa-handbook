// Builds dashboard/worker.js: the whole Worker as one file, for pasting into
// the Cloudflare dashboard editor. Run `npm run bundle` after changing src/.
import { execSync } from 'node:child_process';
import { mkdtempSync, readFileSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const out = mkdtempSync(join(tmpdir(), 'dsa-ai-bundle-'));
execSync(`npx wrangler deploy --dry-run --outdir "${out}"`, { stdio: 'ignore' });
const code = readFileSync(join(out, 'index.js'), 'utf8').replace(/\n\/\/# sourceMappingURL=.*\n?$/, '\n');
const header = `// GENERATED from worker/src by \`npm run bundle\`. Do not edit by hand.
// Paste this whole file into the Cloudflare dashboard editor (worker.js).
// Setup guide: docs/ai-assistant.md ("Deploy from the browser").
`;
writeFileSync('dashboard/worker.js', header + code);
console.log('wrote dashboard/worker.js');
