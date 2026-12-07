---
title: "4. Balanced trees"
description: "AVL trees, red-black trees, treaps and splay trees: invariants, rotations, proofs of O(log n) height, and production choices."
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

1. **Rotations**: the single primitive behind every balanced BST.
2. **AVL trees**: the balance-factor invariant, the four rotation cases, and the Fibonacci proof that height is under 1.44 log₂ n.
3. **Red-black trees**: the five properties, why height is at most 2 log₂(n + 1), and the link to 2-3-4 trees. Left-leaning red-black trees as an easier variant.
4. **Treaps**: randomised balancing with priorities; split and merge.
5. **Splay trees**: amortised O(log n) with the potential method, and why caches like them.
6. **Skip lists** as the probabilistic alternative (Redis sorted sets, LevelDB memtable).
7. **Choosing**: why Java's TreeMap and Linux use red-black trees, and when AVL wins (read-heavy workloads).
