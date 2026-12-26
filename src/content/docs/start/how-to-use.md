---
title: How to use this handbook
description: How lessons are laid out, how to run the code, and how to study with it.
---

This handbook is written by a learner for learners. It started as personal preparation for principal-level software engineering interviews at large tech companies, and is shared so others can use it and improve it.

New to complexity or recursion? Start with the [basics](../../basics/).

## How a topic is organised

Each **topic** (Trees, Graphs, Dynamic programming, ...) is split into **modules**, and each module into **lessons**. Every module ends with a **practice** page.

Every lesson follows the same [lesson template](../lesson-template/):

1. **Concept**: definitions and intuition.
2. **Code**: tested Java, pulled straight from the repository.
3. **Complexity**: time and space, with a proof sketch.
4. **In the real world**: where production systems use it, and why.
5. **Practice**: problems to solve, from warm-up to hard.
6. **Interview angle**: what a senior or principal interviewer will push on.

## Interactive diagrams

Lessons on trees include a live diagram. Type a tree as a level-order array, the format LeetCode uses, for example `[1,2,3,null,5]`, and press **Draw**. Click a node to see its depth, height, subtree size and array index.

## Running the code

All code lives in `code/java` and needs only a JDK (17 or newer). No Maven or Gradle.

```bash
git clone https://github.com/anujkumarpateldev/dsa-handbook
cd dsa-handbook
./scripts/test-java.sh
```

## Suggested study loop

1. Read the concept and play with the diagram until the definitions feel obvious.
2. Close the page and write the code yourself. Then compare with the tested version.
3. Re-derive the complexity proof on paper.
4. Solve the practice problems with a 25-minute timer, talking out loud.
5. Answer the interview-angle questions as if to a skeptical colleague.

## Conventions

- **Height** counts edges: an empty tree has height −1 and a single node has height 0. Where LeetCode counts nodes instead, the lesson says so.
- **Depth** of the root is 0. **Level** *d* means all nodes at depth *d*.
- `log` means log base 2 unless stated otherwise.
- In the tree lessons, *n* is the number of nodes and *h* is the height.
