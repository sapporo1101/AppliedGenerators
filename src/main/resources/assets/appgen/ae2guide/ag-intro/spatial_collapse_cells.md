---
navigation:
  parent: ag-intro/ag-index.md
  title: Spatial Collapse Cells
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

# Spatial Collapse Cells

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

Spatial Collapse Cells capture regions of blocks using an <ItemLink id="ae2:spatial_io_port" /> and
<ItemLink id="ae2:spatial_pylon" />s, then feed those captured blocks into a
[Spatial Collapse Generator](appgen:ag-intro/spatial_collapse_generator.md).

## Sizes

| Cell | Max Region | Max Blocks |
|---|---:|---:|
| <ItemLink id="appgen:spatial_collapse_cell_1" /> | 1×1×1 | 1 |
| <ItemLink id="appgen:spatial_collapse_cell_2" /> | 2×2×2 | 8 |
| <ItemLink id="appgen:spatial_collapse_cell_4" /> | 4×4×4 | 64 |

Fluids, block entities, unbreakable blocks, and blocks on the spatial blacklist cannot be captured.

## Disassembly & Upgrading

Just like AE2 storage cells, an **empty** Spatial Collapse Cell can be disassembled by **Shift + Right-Clicking** in hand,
returning its <ItemLink id="appgen:spatial_collapse_cell_housing" /> and Spatial Collapse Component.

Higher-tier Spatial Collapse Components are synthesized in the
<ItemLink id="appgen:genesis_synthesizer" /> using lower-tier components and
[Degenerate Cores](appgen:ag-intro/degenerate_cores.md).

## Recipes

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
