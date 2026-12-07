---
title: "2. Traversals"
description: "Depth-first and breadth-first traversal of trees, recursive and iterative, plus Morris traversal and serialisation."
sidebar:
  label: Outline
  badge:
    text: Planned
    variant: caution
---

:::note[Not written yet]
This module is outlined but not written. The lessons below are the plan; see the [roadmap](../../start/roadmap/).
:::

## Planned lessons

1. **Depth-first orders**: pre-order, in-order, post-order, recursively. Which problems need which order (pass info down vs collect it up).
2. **Iterative DFS** with an explicit stack, including the tricky iterative post-order. Why it matters for deep trees.
3. **Breadth-first (level-order)**: level-by-level processing, zigzag, right-side view, vertical order.
4. **Morris traversal**: O(1) extra space by temporarily threading the n + 1 null pointers. Proof that it runs in O(n).
5. **Serialisation and reconstruction**: pre-order with nulls, level-order, building from pre-order + in-order, and why pre + post is not enough.
6. **Euler tour and timestamps**: entry and exit times, subtree queries as ranges.

## Key problems

94, 144, 145, 102, 103, 199, 314, 297, 105, 106, 116, 987.
