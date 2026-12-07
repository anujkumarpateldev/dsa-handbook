---
title: "6. Disk-based trees"
description: "B-trees, B+ trees and LSM trees: how databases and storage engines index data on disk."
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

1. **The memory hierarchy** and why a disk read changes the cost model.
2. **B-trees**: order, node splits and merges, height bounds using the fan-out math from Module 1.
3. **B+ trees**: values only in leaves, linked leaves for range scans; how PostgreSQL and InnoDB use them; clustered vs secondary indexes.
4. **LSM trees**: memtables, SSTables, compaction strategies, Bloom filters. RocksDB, Cassandra, LevelDB.
5. **Trade-offs**: read, write and space amplification; when to choose B+ tree vs LSM.
6. **Design questions**: build a key-value store; why does a UUIDv4 primary key hurt insert performance?
