---
navigation:
  parent: ag-intro/ag-index.md
  title: 通量元件
  icon: appgen:flux_cell
categories:
  - blocks
  - featured_blocks
item_ids:
  - appgen:flux_cell
  - appgen:dense_flux_cell
  - appgen:creative_flux_cell
---

# 通量元件

<Row gap="10">
  <BlockImage id="appgen:flux_cell" scale="8" p:fullness="4" />
  <BlockImage id="appgen:dense_flux_cell" scale="8" p:fullness="4" />
  <BlockImage id="appgen:creative_flux_cell" scale="8" />
</Row>

通量元件是一种能存储FE的能量容器。
其也能够向相邻方块输送能量。

## FE存储
通量元件的FE容量如下。

| 通量元件                                        | 每格FE容量 |
|---------------------------------------------|------------:|
| <ItemLink id="appgen:flux_cell" />          |   1,048,576 |
| <ItemLink id="appgen:dense_flux_cell" />    |  16,777,216 |
| <ItemLink id="appgen:creative_flux_cell" /> |   无限       |

通量元件都有 36 格存储空间，所以总容量是单格容量的36倍。

## 设置

通量元件能够向相邻的储能方块输送FE。

## 配方

<Row>
  <RecipeFor id="appgen:flux_cell" />

  <RecipeFor id="appgen:dense_flux_cell" />
</Row>