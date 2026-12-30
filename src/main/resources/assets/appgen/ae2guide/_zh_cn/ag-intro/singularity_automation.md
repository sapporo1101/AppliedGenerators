---
navigation:
  parent: ag-intro/example_setups.md
  title: 奇点发电机自动化
  icon: appgen:singularity_generator_64k
---

# 奇点发电机自动化

[奇点发电机](appgen:ag-intro/singularity_generators.md)的任意一面都可以输入<ItemLink id="ae2:singularity" />，因此只需持续向其中输入奇点即可。

以下两种布局中的发电机均使用默认设置，FE会输入ME网络。网络中需要有FE存储，例如<ItemLink id="appflux:fe_1k_cell" />（或更大容量的元件），或通过<ItemLink id="ae2:storage_bus" />连接的<ItemLink id="appgen:flux_cell" />。

## 使用物质聚合器

此布局先将多余的物品转化为奇点，再将奇点转化为FE。

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/singularity_automation_condenser.snbt" />

  <BoxAnnotation color="#dddddd" min="1 2 0" max="1.3 3 1">
    (1) 输出总线：过滤设为数量过剩的物品，并装有4张加速卡。
    <Row><ItemImage id="minecraft:cobblestone" scale="2" /><ItemImage id="ae2:speed_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 2 0" max="1 3 1">
    (2) 物质聚合器：设为产出奇点，并装有64k ME存储组件。
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:cell_component_64k" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (3) 漏斗：朝向下方。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (4) 奇点发电机：默认设置。
  </BoxAnnotation>

  <DiamondAnnotation pos="3 0.5 0.5" color="#00ff00">
    连接至主网络
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

### 设置

* <ItemLink id="ae2:export_bus" />(1)的过滤设为圆石等大量生产的物品，输出的物品都会被销毁。其中装有4张<ItemLink id="ae2:speed_card" />。
* <ItemLink id="ae2:condenser" />(2)设为产出奇点，并装有<ItemLink id="ae2:cell_component_64k" />。
* <ItemLink id="minecraft:hopper" />(3)朝下连接发电机。
* 奇点发电机(4)使用默认设置。

### 工作原理

1. <ItemLink id="ae2:export_bus" />将物品输入<ItemLink id="ae2:condenser" />。
2. 每输入256,000个物品，便会产出一个奇点。
3. 漏斗将奇点送入发电机。

一个装有4张<ItemLink id="ae2:speed_card" />的输出总线大约每11分钟可提供一个奇点所需的物品，足以让<ItemLink id="appgen:singularity_generator_4k" />不间断运行。更高级的发电机消耗奇点更快，需要更多输出总线才能持续运行。

## 使用起源装配器复制奇点

<ItemLink id="appgen:genesis_synthesizer" />可以消耗24个<ItemLink id="appgen:ember_crystal_charged" />、1,000 mB熔岩和10,000,000 AE，将1个<ItemLink id="ae2:singularity" />复制为2个。此布局会保留至少1个奇点用于下一次复制，并将多出的奇点送入发电机。

<GameScene zoom="5.5" interactive={true}>
  <ImportStructure src="../assets/singularity_automation_synthesizer.snbt" />

  <BoxAnnotation color="#dddddd" min="2 2 0" max="3 2.3 1">
    (1) 输出总线：过滤设为充能余烬石英水晶和熔岩，设为轮询输出模式，装有2张加速卡。
    <Row><ItemImage id="appgen:ember_crystal_charged" scale="2" /><ItemImage id="minecraft:lava_bucket" scale="2" /><ItemImage id="ae2:speed_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 1 0" max="3 2 1">
    (2) 起源装配器：开启自动输出，并在输出方向中启用朝向接口的一面。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 1 0" max="4 2 1">
    (3) 接口：默认设置，将复制出的奇点返回网络。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1.3 2 0.3" max="1.7 2.4 0.7">
    (4) 标准发信器：过滤设为奇点，阈值设为2（默认模式：数量大于或等于阈值时发出信号）。
    <ItemImage id="ae2:singularity" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1.7 1 0" max="2 2 1">
    (5) 输出总线：过滤设为奇点，装有红石卡并设为无红石信号时激活。
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:redstone_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="1.3 2 1">
    (6) 输出总线：过滤设为奇点，装有红石卡并设为有红石信号时激活。不要装加速卡。
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:redstone_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (7) 奇点发电机：256k或更高级别，默认设置。
  </BoxAnnotation>

  <DiamondAnnotation pos="4 0.5 0.5" color="#00ff00">
    连接至主网络
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

### 前置条件

* 主网络需要有<ItemLink id="appgen:ember_crystal_charged" />和熔岩供应、FE存储，以及至少1个<ItemLink id="ae2:singularity" />作为起始种子。
* 每次复制消耗10,000,000 AE（即20,000,000 FE），因此需要<ItemLink id="appgen:singularity_generator_256k" />或更高级别（每个奇点产出32,000,000+ FE）才能实现净产能。装有3张<ItemLink id="ae2:energy_card" />的<ItemLink id="appgen:singularity_generator_64k" />也可略有盈余（20,800,000 FE）。

### 设置

* <ItemLink id="ae2:export_bus" />(1)的过滤设为<ItemLink id="appgen:ember_crystal_charged" />和熔岩，设为**轮询输出模式**以同时供给两者，并装有2张<ItemLink id="ae2:speed_card" />。
* <ItemLink id="appgen:genesis_synthesizer" />(2)开启**自动输出**，并在**输出方向**中启用与<ItemLink id="ae2:interface" />相邻的一面。
* <ItemLink id="ae2:interface" />(3)使用默认设置，将复制出的奇点直接送回网络。
* <ItemLink id="ae2:level_emitter" />(4)朝下指向同时装着两个奇点输出总线的线缆，过滤设为<ItemLink id="ae2:singularity" />，阈值设为**2**，使用默认模式（大于或等于阈值时发出信号）。
* 朝向起源装配器的<ItemLink id="ae2:export_bus" />(5)过滤设为<ItemLink id="ae2:singularity" />，装有<ItemLink id="ae2:redstone_card" />并设为**无红石信号时激活**。
* 朝向发电机的<ItemLink id="ae2:export_bus" />(6)过滤设为<ItemLink id="ae2:singularity" />，装有<ItemLink id="ae2:redstone_card" />并设为**有红石信号时激活**。请不要装入<ItemLink id="ae2:speed_card" />，以确保每次只输出1个奇点，不会拿走最后一个种子。
* 奇点发电机(7)使用默认设置。

### 工作原理

1. 网络中只有1个奇点时，<ItemLink id="ae2:level_emitter" />(4)熄灭。输出总线(5)将该奇点送入<ItemLink id="appgen:genesis_synthesizer" />(2)，而输出总线(6)保持关闭，避免最后一个奇点被送进发电机。
2. 起源装配器将其复制为2个奇点并自动输出至<ItemLink id="ae2:interface" />(3)，网络中的奇点数量变为2。
3. 标准发信器亮起，输出总线(5)停止工作，输出总线(6)向发电机送入1个奇点，网络存量回到1并开始下一轮复制。
4. 发电机槽位装满后，网络会维持在2个奇点并自动暂停复制，不会浪费水晶、熔岩或AE。
