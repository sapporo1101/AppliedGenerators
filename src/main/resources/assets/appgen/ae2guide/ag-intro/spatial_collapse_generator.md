---
navigation:
  parent: ag-intro/ag-index.md
  title: Spatial Collapse Generator
  icon: appgen:spatial_collapse_generator
categories:
  - blocks
  - generators
item_ids:
  - appgen:spatial_collapse_generator
---

# Spatial Collapse Generator

<BlockImage id="appgen:spatial_collapse_generator" scale="8" p:active="true" />

The Spatial Collapse Generator generates massive amounts of Forge Energy by collapsing regions of blocks captured inside
[Spatial Collapse Cells](appgen:ag-intro/spatial_collapse_cells.md).

Insert a filled Spatial Collapse Cell into the generator to consume its stored blocks over **120 seconds (2,400 ticks)
**.
Once finished, the empty cell is moved to the output slot and can be reused.

## FE Generation

Each normal non-air block captured in the cell provides a base of **500,000 FE**, while each
[Degenerate Core](appgen:ag-intro/degenerate_cores.md) provides **1,000,000 FE** and multiplies the total energy
exponentially per block:

`Total FE = (500,000 × Normal Blocks + 1,000,000 × Cores) × 1.05^(Electron) × 1.10^(Neutron) × 1.15^(Quark)`

| Captured Contents                                          | Total FE (Default) | FE/t (Default) |
|------------------------------------------------------------|-------------------:|---------------:|
| 1³ Normal Block (×1)                                       |            500,000 |            209 |
| 1³ <ItemLink id="appgen:electron_degenerate_core" /> (×1)  |          1,050,000 |            438 |
| 2³ Normal Blocks (×8)                                      |          4,000,000 |          1,667 |
| 2³ <ItemLink id="appgen:electron_degenerate_core" /> (×8)  |         11,819,644 |          4,925 |
| 4³ Normal Blocks (×64)                                     |         32,000,000 |         13,334 |
| 4³ <ItemLink id="appgen:electron_degenerate_core" /> (×64) |      1,453,098,701 |        605,458 |
| 4³ <ItemLink id="appgen:neutron_degenerate_core" /> (×64)  |     28,530,660,381 |     11,887,776 |
| 4³ <ItemLink id="appgen:quark_degenerate_core" /> (×64)    |    490,729,037,193 |    204,470,433 |

## Settings

The Spatial Collapse Generator sends FE to one of the following destinations:

- The ME System which the Spatial Collapse Generator belongs to. (Default)
- The energy storages adjacent to the Spatial Collapse Generator.

## Upgrades

The Spatial Collapse Generator supports the following [upgrades](ae2:items-blocks-machines/upgrade_cards.md):

-   <ItemLink id="ae2:speed_card" /> reduces the empty cell release time of the Spatial Collapse Generator by -5%, for a max of -10%, or 90% of the base release time.
-   <ItemLink id="ae2:redstone_card" /> allows the Spatial Collapse Generator to be controlled by redstone signals. In High/Low mode, generation pauses when the signal condition is not met. In Pulse mode, a signal starts the next cell and lets it run to completion.

## Example Setups

-   [Spatial Collapse Generator Automation](appgen:ag-intro/spatial_collapse_automation.md)
-   [Using the Generated FE](appgen:ag-intro/using_fe.md)

## Recipe

<RecipeFor id="appgen:spatial_collapse_generator" />
