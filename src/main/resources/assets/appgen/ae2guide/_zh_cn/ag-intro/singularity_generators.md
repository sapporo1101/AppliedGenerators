---
navigation:
  parent: ag-intro/ag-index.md
  title: 奇点发电机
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

奇点发电机是一种能够通过消耗<ItemLink id="ae2:singularity" />生产FE的高能设备。

奇点发电机可以直接合成，也可以在合成台或直接对着放置好的<ItemLink id="appgen:singularity_generator_frame" />右键安装任意[产能组件](appgen:ag-intro/components.md)。手持其他组件右键已放置的发电机可直接替换，空手潜行右键可拆下组件还原为框架，手持发电机对着空气潜行右键也可直接拆解。

## FE产能

当奇点发电机消耗<ItemLink id="ae2:singularity" />时，其按下表生产FE。

| 奇点发电机                                               | 每个奇点产出的FE（默认） | 每刻生产的FE（默认） |
|-----------------------------------------------------|---------------------:|------------------:|
| <ItemLink id="appgen:singularity_generator_1k" />   |            2,000,000 |                50 |
| <ItemLink id="appgen:singularity_generator_4k" />   |            4,000,000 |               200 |
| <ItemLink id="appgen:singularity_generator_16k" />  |            8,000,000 |               800 |
| <ItemLink id="appgen:singularity_generator_64k" />  |           16,000,000 |             3,200 |
| <ItemLink id="appgen:singularity_generator_256k" /> |           32,000,000 |            12,800 |
| <ItemLink id="appgen:singularity_generator_1m" />   |           64,000,000 |            51,200 |
| <ItemLink id="appgen:singularity_generator_4m" />   |          128,000,000 |           204,800 |
| <ItemLink id="appgen:singularity_generator_16m" />  |          256,000,000 |           819,200 |
| <ItemLink id="appgen:singularity_generator_64m" />  |          512,000,000 |         3,276,800 |
| <ItemLink id="appgen:singularity_generator_256m" /> |        1,024,000,000 |        13,107,200 |

## 设置

奇点发电机向以下方向输送FE：

- 奇点发电机所在的ME网络。（默认）
- 与奇点发电机相邻的储能方块。

## 升级

奇点发电机支持以下[升级](ae2:items-blocks-machines/upgrade_cards.md)：

-   <ItemLink id="ae2:speed_card" /> 提升5%的产能速率，最多提升15%（即原速率的115%）。
-   <ItemLink id="ae2:energy_card" /> 提升10%的产能效率，最多提升30%（即原效率的130%）。

## 示例布局

-   [奇点发电机自动化](appgen:ag-intro/singularity_automation.md)
-   [使用产出的FE](appgen:ag-intro/using_fe.md)

## 配方

### 框架

<RecipeFor id="appgen:singularity_generator_frame" />

### 直接合成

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

### 框架组装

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
