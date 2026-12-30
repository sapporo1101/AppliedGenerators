---
navigation:
  parent: ag-intro/ag-index.md
  title: Flux Cells
  icon: appgen:flux_cell
categories:
  - blocks
  - featured_blocks
item_ids:
  - appgen:flux_cell
  - appgen:dense_flux_cell
  - appgen:creative_flux_cell
---

# Flux Cells

<Row gap="10">
  <BlockImage id="appgen:flux_cell" scale="8" p:fullness="4" />
  <BlockImage id="appgen:dense_flux_cell" scale="8" p:fullness="4" />
  <BlockImage id="appgen:creative_flux_cell" scale="8" />
</Row>

The Flux Cells are a type of energy storage device that can store Forge Energy. They can also send energy to the
neighboring blocks.

## FE Storage

The Flux Cells can store following amount of FE.

| Flux Cell                                   | FE Capacity Per Slot |
|---------------------------------------------|---------------------:|
| <ItemLink id="appgen:flux_cell" />          |            1,048,576 |
| <ItemLink id="appgen:dense_flux_cell" />    |           16,777,216 |
| <ItemLink id="appgen:creative_flux_cell" /> |            Unlimited |

They all have 36 slots, so the total capacity is calculated by multiplying the capacity per slot by 36.

## Settings

The Flux Cells can send FE to adjacent energy storage blocks.

## Recipes

<Row>
  <RecipeFor id="appgen:flux_cell" />

  <RecipeFor id="appgen:dense_flux_cell" />
</Row>