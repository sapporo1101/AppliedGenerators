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

元件中每个非空气方块提供 **2,000,000 FE** 的基础能量。捕获[简并核心](appgen:ag-intro/degenerate_cores.md)会按方块数量指数倍提升总产能：

`总FE = 2,000,000 × 方块总数 × 1.05^(电子) × 1.10^(中子) × 1.15^(夸克)`

| 捕获内容 | 总FE（默认） | 每刻FE（默认） |
|---|---:|---:|
| 1³ 普通方块 (×1) | 2,000,000 | 834 |
| 2³ 普通方块 (×8) | 16,000,000 | 6,667 |
| 2³ <ItemLink id="appgen:electron_degenerate_core" /> (×8) | 23,639,287 | 9,850 |
| 4³ 普通方块 (×64) | 128,000,000 | 53,334 |
| 4³ <ItemLink id="appgen:electron_degenerate_core" /> (×64) | 2,906,197,401 | 1,210,916 |
| 4³ <ItemLink id="appgen:neutron_degenerate_core" /> (×64) | 57,061,320,762 | 23,775,551 |
| 4³ <ItemLink id="appgen:quark_degenerate_core" /> (×64) | 981,458,074,387 | 408,940,865 |

## 设置

空间坍缩发电机向以下方向输送FE：

- 空间坍缩发电机所在的ME网络。（默认）
- 与空间坍缩发电机相邻的储能方块。

## 升级

空间坍缩发电机支持以下[升级](ae2:items-blocks-machines/upgrade_cards.md)：

-   <ItemLink id="ae2:speed_card" /> 缩短5%的空元件回收时间，最多缩短10%（即原回收时间的90%）。
-   <ItemLink id="ae2:redstone_card" /> 允许通过红石信号控制空间坍缩发电机。高/低电平模式下未满足信号条件时会暂停发电。脉冲模式下收到信号后开始处理下一个元件并持续运行直至完成。

## 配方

<RecipeFor id="appgen:spatial_collapse_generator" />
