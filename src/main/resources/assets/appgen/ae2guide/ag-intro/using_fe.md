---
navigation:
  parent: ag-intro/example_setups.md
  title: Using the Generated FE
  icon: appflux:flux_accessor
---

# Using the Generated FE

A generator can send its FE to two places:

* With **ME Export** on (default), into the ME network, where it is kept in FE storage such as an
  <ItemLink id="appflux:fe_1k_cell" /> or a <ItemLink id="appgen:flux_cell" /> connected with an
  <ItemLink id="ae2:storage_bus" />.
* With **ME Export** off, into the blocks next to it, through the sides you enable in **Output Side**.

The setups below use a <ItemLink id="appgen:flux_generator_64k" />, but they work the same way with every generator in this
mod.

## Powering the ME Network

FE stored in the ME network is not the same as the [energy](ae2:ae2-mechanics/energy.md) (AE) the network runs on. An
<ItemLink id="ae2:energy_acceptor" /> converts 2 FE into 1 AE.

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_energy_acceptor.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (1) Generator: ME Export turned off, with the side touching the Energy Acceptor enabled in Output Side.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 0 0" max="2 1 1">
    (2) Energy Acceptor
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 0 0" max="3 1 1">
    (3) Energy Cell
  </BoxAnnotation>

  <DiamondAnnotation pos="4 0.5 0.5" color="#00ff00">
    To Main Network
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* The generator (1) has **ME Export** turned off. In **Output Side**, the side touching the energy acceptor is enabled.
* The <ItemLink id="ae2:energy_acceptor" /> (2) can only take in as much as the network has room for, so add an
  <ItemLink id="ae2:energy_cell" /> (3).

This works even if the network has no power at all, so it is a good way to start a new network. Any other block that accepts
FE can be placed next to the generator in the same way.

## Powering Machines

Applied Flux's <ItemLink id="appflux:flux_accessor" /> takes FE out of the ME network and sends it to the blocks next to it.
Machines anywhere on your network can then use the FE of all your generators.

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_flux_accessor.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (1) Generator: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="2 2 1">
    (2) Drive: Contains an FE storage cell.
    <ItemImage id="appflux:fe_1k_cell" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0.7 0" max="4 1 1">
    (3) Flux Accessor: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3.7 0 0" max="4 1 1">
    (3) Flux Accessor: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 1 0" max="4 2 1">
    (4) A machine that uses FE
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="4 0 0" max="5 1 1">
    (4) A machine that uses FE
  </BoxAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* The generator (1) is in its default configuration and stores FE in the FE storage cell in the
  <ItemLink id="ae2:drive" /> (2).
* The <ItemLink id="appflux:flux_accessor" />s (3) are in their default configuration. The cable part powers the block in
  front of it. The full block powers every block around it that is not part of the same ME network.
* The machines (4) can be any block that accepts FE.

## Powering the ME Network From Stored FE

A <ItemLink id="appflux:flux_accessor" /> cannot send FE to an <ItemLink id="ae2:energy_acceptor" /> directly. Put a
<ItemLink id="appgen:flux_cell" /> between them.

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/fe_power_network.snbt" />

  <BoxAnnotation color="#dddddd" min="0 0.7 0" max="1 1 1">
    (1) Flux Accessor: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (2) Flux Cell: The side touching the Energy Acceptor is enabled in Output Side.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="2 2 1">
    (3) Energy Acceptor
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 1 0" max="3 2 1">
    (4) Drive: Contains an FE storage cell.
    <ItemImage id="appflux:fe_1k_cell" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0 0" max="4 1 1">
    (5) Energy Cell
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="4 0 0" max="5 1 1">
    (6) Generator: In its default configuration.
  </BoxAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

* The <ItemLink id="appflux:flux_accessor" /> (1) is in its default configuration and fills the flux cell.
* The <ItemLink id="appgen:flux_cell" /> (2) sends FE to the <ItemLink id="ae2:energy_acceptor" /> (3). In **Output Side**,
  the side touching the energy acceptor is enabled.
* The generator (6) is in its default configuration, so all of its FE goes through the ME network.

This setup cannot start in a network without any power, because the flux accessor and the drive need power themselves.
Start the network another way first, for example with the first setup on this page. Once the flux cell holds some FE, it can
restart the network on its own.

Alternatively, Applied Flux has a config option in `config/appflux-common.toml`: setting `enable = true` under
`[flux_accessor]` (disabled by default) lets any active <ItemLink id="appflux:flux_accessor" /> with output enabled
automatically convert FE stored in the ME network into AE to charge the network directly, without needing a
<ItemLink id="appgen:flux_cell" /> or <ItemLink id="ae2:energy_acceptor" />. As above, the network still needs power first
for the flux accessor and FE storage to come online.
