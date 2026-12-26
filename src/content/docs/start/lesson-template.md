---
title: Lesson template
description: The structure every lesson follows. Copy it when adding a new lesson.
---

Copy this skeleton into `src/content/docs/<topic>/<module>/<NN-lesson>.mdx` when adding a lesson.

````mdx
---
title: Lesson title
description: One sentence on what the reader will be able to do afterwards.
sidebar:
  order: 1
---

import TreeViz from '~/components/TreeViz.astro';
import JavaSource from '~/components/JavaSource.astro';
import { Aside } from '@astrojs/starlight/components';

## Concept
Definitions, intuition, a picture.

## Code
<JavaSource file="dsa/<topic>/<module>/File.java" region="name" />

## Complexity
| Operation | Time | Space |
| --- | --- | --- |
Proof sketch.

## In the real world
Named systems, and why they chose this structure.

## Practice
Problems, with links and the key idea hidden in a <details> block.

## Interview angle
Questions a principal-level interviewer would push on.
````

## Maths

Write formulas in LaTeX: `$T(n) = O(\log n)$` inside a sentence, and `$$ ... $$` on its own lines for a displayed formula. They are rendered with KaTeX when the site is built, and a formula that does not parse fails the build.

## Code rules

- Code shown on the site must come from `code/java/src` through the `JavaSource` component, so it is always the tested version.
- Mark the snippet you want to show with `// region name` and `// endregion name`.
- Every public method needs at least one check in a `*Test.java` file under `code/java/test`.
- Run `./scripts/test-java.sh` before committing.
