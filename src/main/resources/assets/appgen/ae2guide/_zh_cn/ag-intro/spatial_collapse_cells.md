---
navigation:
  parent: ag-intro/ag-index.md
  title: 空间坍缩元件
  icon: appgen:spatial_collapse_cell_4
categories:
  - items
item_ids:
  - appgen:spatial_collapse_cell_1
  - appgen:spatial_collapse_cell_2
  - appgen:spatial_collapse_cell_4
  - appgen:spatial_collapse_cell_housing
  - appgen:spatial_collapse_component_1
  - appgen:spatial_collapse_component_2
  - appgen:spatial_collapse_component_4
---

# 空间坍缩元件

<Column gap="1">
  <Row gap="2">
    <ItemImage id="appgen:spatial_collapse_cell_1" scale="4" />
    <ItemImage id="appgen:spatial_collapse_cell_2" scale="4" />
    <ItemImage id="appgen:spatial_collapse_cell_4" scale="4" />
  </Row>
  <Row gap="2">
    <ItemImage id="appgen:spatial_collapse_cell_1" components="appgen:spatial_collapse_data={size:[I;1,1,1],blocks:[{Name:'minecraft:stone'}]}" scale="4" />
    <ItemImage id="appgen:spatial_collapse_cell_2" components="appgen:spatial_collapse_data={size:[I;1,1,1],blocks:[{Name:'minecraft:stone'}]}" scale="4" />
    <ItemImage id="appgen:spatial_collapse_cell_4" components="appgen:spatial_collapse_data={size:[I;1,1,1],blocks:[{Name:'minecraft:stone'}]}" scale="4" />
  </Row>
  <Row gap="2">
    <ItemImage id="appgen:spatial_collapse_cell_housing" scale="4" />
    <ItemImage id="appgen:spatial_collapse_component_1" scale="4" />
    <ItemImage id="appgen:spatial_collapse_component_2" scale="4" />
    <ItemImage id="appgen:spatial_collapse_component_4" scale="4" />
  </Row>
</Column>

空间坍缩元件配合<ItemLink id="ae2:spatial_io_port" />与<ItemLink id="ae2:spatial_pylon" />使用，可捕获指定区域内的方块并送入[空间坍缩发电机](appgen:ag-intro/spatial_collapse_generator.md)进行发电。

## 规格

| 元件 | 最大区域 | 最大方块数 |
|---|---:|---:|
| <ItemLink id="appgen:spatial_collapse_cell_1" /> | 1×1×1 | 1 |
| <ItemLink id="appgen:spatial_collapse_cell_2" /> | 2×2×2 | 8 |
| <ItemLink id="appgen:spatial_collapse_cell_4" /> | 4×4×4 | 64 |

流体、方块实体、不可破坏方块以及位于空间黑名单中的方块无法被捕获。

## 拆解与升级

与AE2存储元件相同，手持**空的**空间坍缩元件**潜行右键**可将其拆解为<ItemLink id="appgen:spatial_collapse_cell_housing" />与对应的空间坍缩组件。

更高级的空间坍缩组件需在<ItemLink id="appgen:genesis_synthesizer" />中使用低级组件与[简并核心](appgen:ag-intro/degenerate_cores.md)合成。

## 配方

<RecipeFor id="appgen:spatial_collapse_cell_housing" />

<Row>
  <Recipe id="appgen:crafting/spatial_collapse_cell_1" />

  <Recipe id="appgen:crafting/spatial_collapse_cell_2" />

  <Recipe id="appgen:crafting/spatial_collapse_cell_4" />
</Row>

<Row>
  <Recipe id="appgen:crafting/spatial_collapse_cell_1_storage" />

  <Recipe id="appgen:crafting/spatial_collapse_cell_2_storage" />

  <Recipe id="appgen:crafting/spatial_collapse_cell_4_storage" />
</Row>
