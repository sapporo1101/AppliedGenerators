---
navigation:
  parent: ag-intro/example_setups.md
  title: 使用产出的FE
  icon: appflux:flux_accessor
---

# 使用产出的FE

发电机可以将FE输送到两个地方：

* **ME输出**开启时（默认），FE会输入ME网络，存储在<ItemLink id="appflux:fe_1k_cell" />等能源存储元件，或通过<ItemLink id="ae2:storage_bus" />连接的<ItemLink id="appgen:flux_cell" />中。
* **ME输出**关闭时，FE会通过在**输出方向**中启用的面输入相邻的方块。

以下布局以<ItemLink id="appgen:flux_generator_64k" />为例，换成本模组的其他发电机同样适用。

## 为ME网络供能

存储在ME网络中的FE与网络运行所需的[能量](ae2:ae2-mechanics/energy.md)（AE）不同。<ItemLink id="ae2:energy_acceptor" />可将2 FE转换为1 AE。

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_energy_acceptor.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (1) 发电机：关闭ME输出，并在输出方向中启用与能源接收器相邻的面。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 0 0" max="2 1 1">
    (2) 能源接收器
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 0 0" max="3 1 1">
    (3) 能源元件
  </BoxAnnotation>

  <DiamondAnnotation pos="4 0.5 0.5" color="#00ff00">
    连接至主网络
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* 发电机(1)关闭**ME输出**，并在**输出方向**中启用与能源接收器相邻的面。
* <ItemLink id="ae2:energy_acceptor" />(2)接收的能量不会超过网络的剩余容量，因此请加上<ItemLink id="ae2:energy_cell" />(3)。

即使网络完全没有能量，此布局也能工作，因此很适合用来启动新网络。其他能接收FE的方块也可以用同样的方式放在发电机旁边。

## 为机器供能

应用通量的<ItemLink id="appflux:flux_accessor" />可从ME网络中取出FE，并输送给相邻的方块。这样，无论机器位于网络的何处，都能使用所有发电机产出的FE。

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_flux_accessor.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (1) 发电机：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="2 2 1">
    (2) 驱动器：装有能源存储元件。
    <ItemImage id="appflux:fe_1k_cell" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0.7 0" max="4 1 1">
    (3) 通量访问点：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3.7 0 0" max="4 1 1">
    (3) 通量访问点：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 1 0" max="4 2 1">
    (4) 使用FE的机器
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="4 0 0" max="5 1 1">
    (4) 使用FE的机器
  </BoxAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* 发电机(1)使用默认设置，将FE存入<ItemLink id="ae2:drive" />(2)中的能源存储元件。
* <ItemLink id="appflux:flux_accessor" />(3)使用默认设置。线缆部件形态为其正前方的方块供能，完整方块形态则为周围所有不属于同一ME网络的方块供能。
* 机器(4)可以是任意能接收FE的方块。

## 使用存储的FE为ME网络供能

<ItemLink id="appflux:flux_accessor" />无法直接向<ItemLink id="ae2:energy_acceptor" />输送FE，需要在两者之间放置一个<ItemLink id="appgen:flux_cell" />。

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_power_network.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0.7 0" max="1 1 1">
    (1) 通量访问点：默认设置。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (2) 通量单元：在输出方向中启用与能源接收器相邻的面。
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="2 2 1">
    (3) 能源接收器
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 1 0" max="3 2 1">
    (4) 驱动器：装有能源存储元件。
    <ItemImage id="appflux:fe_1k_cell" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0 0" max="4 1 1">
    (5) 能源元件
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="4 0 0" max="5 1 1">
    (6) 发电机：默认设置。
  </BoxAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* <ItemLink id="appflux:flux_accessor" />(1)使用默认设置，为通量单元充能。
* <ItemLink id="appgen:flux_cell" />(2)将FE输送给<ItemLink id="ae2:energy_acceptor" />(3)。在**输出方向**中启用与能源接收器相邻的面。
* 发电机(6)使用默认设置，因此其产出的FE全部经由ME网络。

通量访问点和驱动器本身也需要能量，因此此布局无法在完全没有能量的网络中启动。请先用其他方式启动网络，例如本页的第一个布局。通量单元中存有FE后，便可自行重新启动网络。

此外，应用通量在配置文件 `config/appflux-common.toml` 中提供了自动供能选项：将 `[flux_accessor]` 下的 `enable` 设为 `true`（默认为 `false`）后，任意处于激活状态且开启输出的<ItemLink id="appflux:flux_accessor" />都会自动将ME网络中存储的FE转换为AE直接为网络充能，不再需要<ItemLink id="appgen:flux_cell" />和<ItemLink id="ae2:energy_acceptor" />。与上述布局一样，网络仍需先有初始能量让通量访问点和FE存储上线。
