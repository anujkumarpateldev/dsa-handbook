# Contributing

Corrections, clearer explanations and new practice problems are all welcome.

1. Fork and create a branch.
2. Follow the [lesson template](src/content/docs/start/lesson-template.md): concept, code, complexity, real world, practice, interview angle.
3. Put code in `code/java/src`, add checks in `code/java/test`, and embed it with `<JavaSource>`.
4. Run `./scripts/test-java.sh` and `npm run build`. Both must pass.
5. Open a pull request describing what you changed and why.

## Style

- Plain, direct sentences. Define a term before using it.
- Height counts edges; depth of the root is 0. Say so if a problem uses another convention.
- Every complexity claim gets a proof sketch or a link to one.
- Every "used in production" claim names the system.
