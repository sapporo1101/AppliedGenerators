---
navigation:
  parent: ag-intro/example_setups.md
  title: 空间坍缩发电机自动化
  icon: appgen:spatial_collapse_cell_2
---

# 空间坍缩发电机自动化

此布局只需一个<ItemLink id="appgen:spatial_collapse_cell_2" />即可让<ItemLink id="appgen:spatial_collapse_generator" />持续运行：在2×2×2的区域内放满方块，将其捕获并坍缩，然后重复使用空元件。

它由[空间IO](ae2:ae2-mechanics/spatial-io.md)结构和数个[“管道”子网络](ae2:example-setups/pipe-subnet.md)组成。

<GameScene zoom="4" interactive={true}>
  <ImportStructure src="../assets/spatial_collapse_automation.snbt" />

  <BoxAnnotation color="#33dd33" min="3 1 2" max="5 3 4">
    被捕获的区域
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 2" max="2 2 3">
    (1) 接口：设为储备要坍缩的方块。
    <BlockImage id="appgen:electron_degenerate_core" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 0.7 2" max="2 1 3">
    (2) 输入总线：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 2 2" max="2 2.3 3">
    (2) 输入总线：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0.7 2" max="5 1 4">
    (3) 成型面板：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 3 2" max="5 3.3 4">
    (3) 成型面板：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="5 0 1" max="6 4 2">
    (4) 空间塔
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="5 0 4" max="6 4 5">
    (4) 空间塔
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 0 4" max="3 4 5">
    (4) 空间塔
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 2 1" max="7 3 2">
    (5) 空间IO端口：放入一个空元件即可启动。
    <ItemImage id="appgen:spatial_collapse_cell_2" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 0 1" max="7 2 2">
    (6) 侦测器：两个侦测器相对放置，作为红石时钟。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 3 1" max="7 4 2">
    (7) 空间坍缩发电机：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#33dd33" min="7 2 1" max="7.3 3 2">
    (8) 输入总线：从空间IO端口取出已填充的元件。默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#33dd33" min="7 3 1" max="7.3 4 2">
    (9) 存储总线：将已填充的元件放入发电机。默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dd3333" min="6 3 0.7" max="7 4 1">
    (10) 输入总线：从发电机取出空元件。默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dd3333" min="6 2 0.7" max="7 3 1">
    (11) 存储总线：将空元件放回空间IO端口。默认设置。
  </BoxAnnotation>

  <DiamondAnnotation pos="0 0.5 1.5" color="#00ff00">
    连接至主网络
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## 前置条件

* 主网络（蓝色）需要有FE存储，例如<ItemLink id="appflux:fe_1k_cell" />（或更大容量的元件），或通过<ItemLink id="ae2:storage_bus" />连接的<ItemLink id="appgen:flux_cell" />。
* 每次捕获会瞬间消耗33,750 AE，因此主网络还需要<ItemLink id="ae2:energy_cell" />。

## 设置

* <ItemLink id="ae2:interface" />(1)设为储备要坍缩的方块。普通方块均可使用，但[简并核心](appgen:ag-intro/degenerate_cores.md)产出的FE要多得多。装入<ItemLink id="ae2:crafting_card" />后，接口还可以通过自动合成请求这些方块。
* 橙色子网络由<ItemLink id="ae2:import_bus" />(2)和<ItemLink id="ae2:formation_plane" />(3)组成，均使用默认设置。区域内的每个方块各对应一个成型面板。
* <ItemLink id="ae2:spatial_pylon" />(4)用于划定区域，它们和<ItemLink id="ae2:spatial_io_port" />(5)都位于主网络中。
* <ItemLink id="minecraft:observer" />(6)可以替换为任意其他红石时钟。
* 空间坍缩发电机(7)使用默认设置。此处它通过下方的<ItemLink id="ae2:spatial_io_port" />接入主网络（装有输入总线和存储总线的面不会将其接入对应子网络）。
* 绿色子网络(8、9)和红色子网络(10、11)均使用默认设置。
* 各子网络通过<ItemLink id="ae2:quartz_fiber" />获得能量，除此之外不能相互连接，也不能与主网络连接。

启动时，请先等待区域被放满，再将一个空的<ItemLink id="appgen:spatial_collapse_cell_2" />放入<ItemLink id="ae2:spatial_io_port" />(5)。

## 工作原理

1. 橙色子网络中的<ItemLink id="ae2:import_bus" />从接口取出方块。这些子网络中唯一的存储是<ItemLink id="ae2:formation_plane" />，因此方块会被放置到区域内。
2. <ItemLink id="ae2:spatial_io_port" />中有空元件时，下一次红石脉冲会捕获该区域。
3. 绿色子网络将已填充的元件送入发电机。
4. 发电机在120秒内坍缩这些方块，并将FE输入主网络。与此同时，成型面板会重新填满区域。
5. 红色子网络将空元件送回空间IO端口，如此循环。

## 提示

* 在发电机中装入2张<ItemLink id="ae2:speed_card" />后，空元件会提前释放，在当前发电周期结束前就能重新填充并送回，发电机便可不间断运行。
* 如果想自动化3×3×3区域（使用<ItemLink id="appgen:spatial_collapse_cell_4" />），可以利用[简并核心](appgen:ag-intro/degenerate_cores.md)会受重力坠落的特性：在区域下方铺上实心底板，仅在顶层上方放置<ItemLink id="ae2:formation_plane" />，让核心向下坠落并逐层堆叠，从而填满包括中心在内的所有位置。
* 每个网络只能有一个空间IO结构。如需建造多个，请将每个空间IO端口及其空间塔分别置于独立的子网络中。
