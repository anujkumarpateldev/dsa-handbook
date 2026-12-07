---
title: "8. Interview patterns"
description: "About 60 tree problems grouped by pattern, plus system-design questions that hinge on tree choices."
sidebar:
  label: Outline
  badge:
    text: Planned
    variant: caution
---

:::note[Not written yet]
This module is outlined but not written. The lessons below are the plan; see the [roadmap](../../start/roadmap/).
:::

## Planned pattern groups

| Pattern | Example problems |
| --- | --- |
| Pass information down (pre-order) | 112, 113, 129, 1448, 988 |
| Collect information up (post-order) | 543, 124, 687, 1372, 979, 968 |
| Level-order processing | 102, 103, 199, 515, 662, 1302 |
| BST property | 98, 230, 235, 450, 669, 538 |
| Two trees at once | 100, 101, 572, 617, 951 |
| Lowest common ancestor | 236, 235, 1650, 1123, 2096 |
| Construction and serialisation | 105, 106, 889, 297, 449, 1008 |
| Path sums and prefix sums on trees | 437, 112, 124, 666 |
| Tree as graph (rerooting, distances) | 863, 834, 310, 2385 |
| Tree DP | 337, 968, 1372, 2246 |
| Heaps and k-th element | 215, 23, 295, 378 |
| Tries | 208, 211, 212, 1268, 421 |
| Range structures | 307, 315, 327, 218 |

## Design questions

- Design autocomplete for a search box (trie, top-k per node, sharding).
- Design a leaderboard with rank queries (order-statistic tree vs Redis sorted set).
- Design a key-value store (B+ tree vs LSM).
- Find nearby drivers (quadtree, geohash, R-tree).
- Sync files between devices efficiently (Merkle trees).
