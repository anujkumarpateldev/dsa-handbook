# DSA Handbook

A learner-built handbook of data structures and algorithms, aimed at senior and principal software engineering interviews. Every lesson covers the concept, tested Java code, complexity with a proof sketch, real-world usage, and practice problems.

**Site:** https://anujkumarpateldev.github.io/dsa-handbook/ (once GitHub Pages is enabled)

## What's inside

| Topic | Status |
| --- | --- |
| Basics: Big O, time and space complexity, recursion, deriving complexity | Written |
| Trees, Module 1: Foundations | Written |
| Trees, Module 2: Traversals | Written |
| Trees, Module 3: Binary search trees | Written |
| Trees, Module 4: Balanced trees | Written |
| Trees, Module 5: Heaps and priority queues | Written |
| Trees, Module 6: Disk-based trees | Written |
| Trees, Module 7: Specialised trees | Written |
| Trees, Module 8: Interview patterns | Written |
| Graphs, DP, and more | Planned |

## Project layout

```
src/content/docs/          Lessons (Markdown / MDX), one folder per topic and module
src/components/TreeViz.astro     Interactive binary-tree diagram (BST, AVL, heap modes)
src/components/BTreeViz.astro    Interactive B-tree diagram
src/components/TrieViz.astro     Interactive trie diagram
src/components/SegTreeViz.astro  Interactive segment tree diagram
src/components/GrowthViz.astro   Interactive chart and table of the common complexity classes
src/components/RecurrenceViz.astro  Interactive level-by-level expansion of a recurrence
src/plugins/katex.mjs            Renders LaTeX maths ($...$, $$...$$) at build time
src/components/JavaSource.astro  Embeds Java from code/java/src into lessons
src/components/AiAssistant.astro AI study assistant: "Explain with AI" and chat panel
src/components/overrides/        Starlight PageTitle/Footer overrides that add the assistant
worker/                    Cloudflare Worker that proxies DeepSeek (holds the API key)
docs/ai-assistant.md       How to deploy and secure the AI assistant
ai-assistant-kit/          Copy-and-adapt kit (worker.js + chat widget + guides) for adding the assistant to other apps
code/java/src/             Java implementations (package dsa.<topic>.<module>)
code/java/test/            Dependency-free tests for every implementation
scripts/test-java.sh       Compiles and runs all Java tests
astro.config.mjs           Site config and sidebar
```

## AI study assistant

Each lesson can show an **Explain with AI** button and an **Ask AI** chat panel that answer questions using the lesson as context. It runs through a Cloudflare Worker so the DeepSeek API key never reaches the browser or this repo. It stays hidden until you deploy the Worker and set the `AI_WORKER_URL` repository variable. See [docs/ai-assistant.md](docs/ai-assistant.md). To add the same chat to another app, with its own key and Worker, use [ai-assistant-kit/](ai-assistant-kit/README.md).

## Running locally

Needs Node 22+ and JDK 17+.

```bash
npm install
npm run dev              # http://localhost:4321/dsa-handbook/
./scripts/test-java.sh   # run all Java tests
npm run build            # static site in dist/
```

## Adding content

- New lesson: copy the [lesson template](src/content/docs/start/lesson-template.md) into the module folder.
- New topic (for example Graphs): create `src/content/docs/graphs/`, add a sidebar group in `astro.config.mjs`, and put code in `code/java/src/dsa/graphs/`.
- Show code with `<JavaSource file="dsa/..." region="name" />`, never by pasting it, so the site always shows tested code.

See [CONTRIBUTING.md](CONTRIBUTING.md).

## Deploying

Pushing to `main` runs the Java tests, builds the site and deploys it to GitHub Pages (`.github/workflows/deploy.yml`). One-time setup: make the repository public, then in **Settings → Pages**, set **Source** to **GitHub Actions**.

## License

Content: [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Code: MIT.
