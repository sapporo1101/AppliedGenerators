---
navigation:
  parent: ag-intro/ag-index.md
  title: Flux Generators
  icon: appgen:flux_generator_1k
categories:
  - blocks
  - generators
item_ids:
  - appgen:flux_generator_frame
  - appgen:flux_generator_1k
  - appgen:flux_generator_4k
  - appgen:flux_generator_16k
  - appgen:flux_generator_64k
  - appgen:flux_generator_256k
  - appgen:flux_generator_1m
  - appgen:flux_generator_4m
  - appgen:flux_generator_16m
  - appgen:flux_generator_64m
  - appgen:flux_generator_256m
---

# Flux Generators

<Column gap="1">
  <Row gap="1">
    <BlockImage id="appgen:flux_generator_1k" scale="4" p:active="true"/>
    <BlockImage id="appgen:flux_generator_4k" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_16k" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_64k" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_256k" scale="4" p:active="true" />
  </Row>
  <Row gap="1">
    <BlockImage id="appgen:flux_generator_1m" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_4m" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_16m" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_64m" scale="4" p:active="true" />
    <BlockImage id="appgen:flux_generator_256m" scale="4" p:active="true" />
  </Row>
</Column>


The Flux Generators are basic devices that can generate Forge Energy permanently.

You can craft a generator directly or combine a <ItemLink id="appgen:flux_generator_frame" /> with any
[Generating Component](appgen:ag-intro/components.md) in a crafting grid or by right-clicking a placed frame.
Right-clicking a placed generator with another component swaps it in place, and sneaking while right-clicking with an
empty hand detaches the component back into a frame. You can also sneak and right-click in the air while holding a
generator to disassemble it.

## FE Generation

The Flux Generators generate FE at the following rates.

| Flux Generator                               | FE Generation Per Tick (Default) |
|----------------------------------------------|---------------------------------:|
| <ItemLink id="appgen:flux_generator_1k" />   |                               20 |
| <ItemLink id="appgen:flux_generator_4k" />   |                               80 |
| <ItemLink id="appgen:flux_generator_16k" />  |                              320 |
| <ItemLink id="appgen:flux_generator_64k" />  |                            1,280 |
| <ItemLink id="appgen:flux_generator_256k" /> |                            5,120 |
| <ItemLink id="appgen:flux_generator_1m" />   |                           20,480 |
| <ItemLink id="appgen:flux_generator_4m" />   |                           81,920 |
| <ItemLink id="appgen:flux_generator_16m" />  |                          327,680 |
| <ItemLink id="appgen:flux_generator_64m" />  |                        1,310,720 |
| <ItemLink id="appgen:flux_generator_256m" /> |                        5,242,880 |

## Settings

The Flux Generators send FE to one of the following destinations:

- The ME System which the Flux Generator belongs to. (Default)
- The energy storages adjacent to the Flux Generator.

## Upgrades

The Flux Generators support the following [upgrades](ae2:items-blocks-machines/upgrade_cards.md):

-   <ItemLink id="ae2:speed_card" /> increases the generation speed of the Flux Generator by +5%, for a max of +15%, or 115% of the base generation speed.
-   <ItemLink id="ae2:redstone_card" /> allows the Flux Generator to be turned on and off by redstone signals, which can be used to control the generation of FE.

(Note: Pulse-mode Flux Generators don't always produce energy on every pulse. If the pulses are fast
enough, they generate energy all at once.)

## Example Setups

-   [Using the Generated FE](appgen:ag-intro/using_fe.md)

## Recipes

### Frame

<RecipeFor id="appgen:flux_generator_frame" />

### Direct Crafting

<Row>
  <Recipe id="appgen:crafting/flux_generator_1k" />

  <Recipe id="appgen:crafting/flux_generator_4k" />

  <Recipe id="appgen:crafting/flux_generator_16k" />

  <Recipe id="appgen:crafting/flux_generator_64k" />

  <Recipe id="appgen:crafting/flux_generator_256k" />

  <Recipe id="appgen:crafting/flux_generator_1m" />

  <Recipe id="appgen:crafting/flux_generator_4m" />

  <Recipe id="appgen:crafting/flux_generator_16m" />

  <Recipe id="appgen:crafting/flux_generator_64m" />

  <Recipe id="appgen:crafting/flux_generator_256m" />
</Row>

### Frame Assembly

<Row>
  <Recipe id="appgen:crafting/flux_generator_1k_assembly" />

  <Recipe id="appgen:crafting/flux_generator_4k_assembly" />

  <Recipe id="appgen:crafting/flux_generator_16k_assembly" />

  <Recipe id="appgen:crafting/flux_generator_64k_assembly" />

  <Recipe id="appgen:crafting/flux_generator_256k_assembly" />

  <Recipe id="appgen:crafting/flux_generator_1m_assembly" />

  <Recipe id="appgen:crafting/flux_generator_4m_assembly" />

  <Recipe id="appgen:crafting/flux_generator_16m_assembly" />

  <Recipe id="appgen:crafting/flux_generator_64m_assembly" />

  <Recipe id="appgen:crafting/flux_generator_256m_assembly" />
</Row>
