---
navigation:
  parent: ag-intro/ag-index.md
  title: Singularity Generators
  icon: appgen:singularity_generator_1k
categories:
  - blocks
  - generators
item_ids:
  - appgen:singularity_generator_frame
  - appgen:singularity_generator_1k
  - appgen:singularity_generator_4k
  - appgen:singularity_generator_16k
  - appgen:singularity_generator_64k
  - appgen:singularity_generator_256k
  - appgen:singularity_generator_1m
  - appgen:singularity_generator_4m
  - appgen:singularity_generator_16m
  - appgen:singularity_generator_64m
  - appgen:singularity_generator_256m
---

# Singularity Generators

<Column gap="1">
  <Row gap="1">
    <BlockImage id="appgen:singularity_generator_1k" scale="4" p:active="true"/>
    <BlockImage id="appgen:singularity_generator_4k" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_16k" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_64k" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_256k" scale="4" p:active="true" />
  </Row>
  <Row gap="1">
    <BlockImage id="appgen:singularity_generator_1m" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_4m" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_16m" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_64m" scale="4" p:active="true" />
    <BlockImage id="appgen:singularity_generator_256m" scale="4" p:active="true" />
  </Row>
</Column>

The Singularity Generators are powerful devices that can generate Forge Energy by
consuming a <ItemLink id="ae2:singularity" />.

You can craft a generator directly or combine a <ItemLink id="appgen:singularity_generator_frame" /> with any
[Generating Component](appgen:ag-intro/components.md) in a crafting grid or by right-clicking a placed frame.
Right-clicking a placed generator with another component swaps it in place, and sneaking while right-clicking with an
empty hand detaches the component back into a frame. You can also sneak and right-click in the air while holding a
generator to disassemble it.

## FE Generation

When <ItemLink id="ae2:singularity" /> is consumed by the Singularity Generator, the following amount of FE is generated
at the following rates.

| Singularity Generator                               | FE Generation Per Singularity (Default) | FE Generation Per Tick (Default) |
|-----------------------------------------------------|----------------------------------------:|---------------------------------:|
| <ItemLink id="appgen:singularity_generator_1k" />   |                               2,000,000 |                               50 |
| <ItemLink id="appgen:singularity_generator_4k" />   |                               4,000,000 |                              200 |
| <ItemLink id="appgen:singularity_generator_16k" />  |                               8,000,000 |                              800 |
| <ItemLink id="appgen:singularity_generator_64k" />  |                              16,000,000 |                            3,200 |
| <ItemLink id="appgen:singularity_generator_256k" /> |                              32,000,000 |                           12,800 |
| <ItemLink id="appgen:singularity_generator_1m" />   |                              64,000,000 |                           51,200 |
| <ItemLink id="appgen:singularity_generator_4m" />   |                             128,000,000 |                          204,800 |
| <ItemLink id="appgen:singularity_generator_16m" />  |                             256,000,000 |                          819,200 |
| <ItemLink id="appgen:singularity_generator_64m" />  |                             512,000,000 |                        3,276,800 |
| <ItemLink id="appgen:singularity_generator_256m" /> |                           1,024,000,000 |                       13,107,200 |

## Settings

The Singularity Generators send FE to one of the following destinations:

- The ME System which the Singularity Generator belongs to. (Default)
- The energy storages adjacent to the Singularity Generator.

## Upgrades

The Singularity Generators support the following [upgrades](ae2:items-blocks-machines/upgrade_cards.md):

-   <ItemLink id="ae2:speed_card" /> increases the generation speed of the Singularity Generator by +5%, for a max of +15%, or 115% of the base generation speed.
-   <ItemLink id="ae2:energy_card" /> increases the FE generation per singularity by +10%, for a max of +30%, or 130% of the base FE generation.

## Example Setups

-   [Singularity Generator Automation](appgen:ag-intro/singularity_automation.md)
-   [Using the Generated FE](appgen:ag-intro/using_fe.md)

## Recipes

### Frame

<RecipeFor id="appgen:singularity_generator_frame" />

### Direct Crafting

<Row>
  <Recipe id="appgen:crafting/singularity_generator_1k" />

  <Recipe id="appgen:crafting/singularity_generator_4k" />

  <Recipe id="appgen:crafting/singularity_generator_16k" />

  <Recipe id="appgen:crafting/singularity_generator_64k" />

  <Recipe id="appgen:crafting/singularity_generator_256k" />

  <Recipe id="appgen:crafting/singularity_generator_1m" />

  <Recipe id="appgen:crafting/singularity_generator_4m" />

  <Recipe id="appgen:crafting/singularity_generator_16m" />

  <Recipe id="appgen:crafting/singularity_generator_64m" />

  <Recipe id="appgen:crafting/singularity_generator_256m" />
</Row>

### Frame Assembly

<Row>
  <Recipe id="appgen:crafting/singularity_generator_1k_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_4k_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_16k_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_64k_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_256k_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_1m_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_4m_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_16m_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_64m_assembly" />

  <Recipe id="appgen:crafting/singularity_generator_256m_assembly" />
</Row>
