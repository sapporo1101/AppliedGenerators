---
navigation:
  parent: ag-intro/ag-index.md
  title: 空间坍缩发电机
  icon: appgen:spatial_collapse_generator
categories:
  - blocks
  - generators
item_ids:
  - appgen:spatial_collapse_generator
---

# 空间坍缩发电机

<BlockImage id="appgen:spatial_collapse_generator" scale="8" p:active="true" />

空间坍缩发电机通过坍缩存储在[空间坍缩元件](appgen:ag-intro/spatial_collapse_cells.md)中的方块区域来产生巨量FE。

将装有方块的空间坍缩元件放入发电机后，其中的方块会在 **120秒（2,400刻）** 内被坍缩消耗并持续发电。
消耗完毕后，空元件会移至输出槽并可重复使用。

## FE产能

元件中每个普通非空气方块提供 **500,000 FE** 的基础能量，每个[简并核心](appgen:ag-intro/degenerate_cores.md)提供 **1,000,000 FE** 基础能量并按方块数量指数倍提升总产能：

`总FE = (500,000 × 普通方块 + 1,000,000 × 简并核心) × 1.05^(电子) × 1.10^(中子) × 1.15^(夸克)`

| 捕获内容 | 总FE（默认） | 每刻FE（默认） |
|---|---:|---:|
| 1³ 普通方块 (×1) | 500,000 | 209 |
| 1³ <ItemLink id="appgen:electron_degenerate_core" /> (×1) | 1,050,000 | 438 |
| 2³ 普通方块 (×8) | 4,000,000 | 1,667 |
| 2³ <ItemLink id="appgen:electron_degenerate_core" /> (×8) | 11,819,644 | 4,925 |
| 4³ 普通方块 (×64) | 32,000,000 | 13,334 |
| 4³ <ItemLink id="appgen:electron_degenerate_core" /> (×64) | 1,453,098,701 | 605,458 |
| 4³ <ItemLink id="appgen:neutron_degenerate_core" /> (×64) | 28,530,660,381 | 11,887,776 |
| 4³ <ItemLink id="appgen:quark_degenerate_core" /> (×64) | 490,729,037,193 | 204,470,433 |

## 设置

空间坍缩发电机向以下方向输送FE：

- 空间坍缩发电机所在的ME网络。（默认）
- 与空间坍缩发电机相邻的储能方块。

## 升级

空间坍缩发电机支持以下[升级](ae2:items-blocks-machines/upgrade_cards.md)：

-   <ItemLink id="ae2:speed_card" /> 缩短5%的空元件回收时间，最多缩短10%（即原回收时间的90%）。
-   <ItemLink id="ae2:redstone_card" /> 允许通过红石信号控制空间坍缩发电机。高/低电平模式下未满足信号条件时会暂停发电。脉冲模式下收到信号后开始处理下一个元件并持续运行直至完成。

## 示例布局

-   [空间坍缩发电机自动化](appgen:ag-intro/spatial_collapse_automation.md)
-   [使用产出的FE](appgen:ag-intro/using_fe.md)

## 配方

<RecipeFor id="appgen:spatial_collapse_generator" />
