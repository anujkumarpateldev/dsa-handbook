---
title: Math cheat sheet
description: Formulas that come up again and again in tree and algorithm analysis.
---

## Sums

| Sum | Closed form |
| --- | --- |
| 1 + 2 + ... + n | n(n+1)/2 |
| 1 + 2 + 4 + ... + 2<sup>h</sup> | 2<sup>h+1</sup> − 1 |
| 1 + k + k² + ... + k<sup>h</sup> | (k<sup>h+1</sup> − 1) / (k − 1) |
| 1 + 1/2 + 1/3 + ... + 1/n | ln n + O(1) (harmonic number) |
| Σ i·2<sup>i</sup> for i = 0..h | (h − 1)·2<sup>h+1</sup> + 2 |

## Logarithms

- log₂(n) is the number of times you can halve n before reaching 1.
- ⌊log₂ n⌋ in Java: `31 - Integer.numberOfLeadingZeros(n)`.
- log_k(n) = log₂(n) / log₂(k). Fan-out k shrinks height by a factor of log₂(k).
- log(n!) = Θ(n log n) (Stirling), which is why comparison sorting is Ω(n log n).

## Trees

| Fact | Formula |
| --- | --- |
| Max nodes on level d (binary) | 2<sup>d</sup> |
| Max nodes, height h (binary) | 2<sup>h+1</sup> − 1 |
| Min height, n nodes (binary) | ⌊log₂ n⌋ |
| Edges in a tree with n nodes | n − 1 |
| Null child pointers in a binary tree with n nodes | n + 1 |
| Leaves vs two-child nodes (any binary tree) | n₀ = n₂ + 1 |
| Distinct binary tree shapes with n nodes | Catalan C(n) = (2n choose n) / (n + 1) |
| Labelled trees on n vertices | Cayley n<sup>n−2</sup> |

## Recurrences

The derivations are in [Deriving complexity step by step](../../basics/06-deriving-complexity/).

| Recurrence | Solution | Example |
| --- | --- | --- |
| T(n) = T(n/2) + O(1) | O(log n) | Binary search, BST lookup in a balanced tree |
| T(n) = 2T(n/2) + O(1) | O(n) | Tree traversal of a balanced tree |
| T(n) = 2T(n/2) + O(n) | O(n log n) | Merge sort, naive balanced check |
| T(n) = T(n/2) + O(n) | O(n) | Quickselect with good pivots |
| T(n) = T(n − 1) + O(1) | O(n) | Linear recursion |
| T(n) = 2T(n − 1) + O(1) | O(2ⁿ) | Towers of Hanoi, subsets |
| T(n) = T(n − 1) + O(n) | O(n²) | Naive balanced check on a skewed tree |
