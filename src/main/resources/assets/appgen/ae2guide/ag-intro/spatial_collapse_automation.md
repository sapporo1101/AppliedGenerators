---
navigation:
  parent: ag-intro/example_setups.md
  title: Spatial Collapse Generator Automation
  icon: appgen:spatial_collapse_cell_2
---

# Spatial Collapse Generator Automation

This setup keeps a <ItemLink id="appgen:spatial_collapse_generator" /> running with a single
<ItemLink id="appgen:spatial_collapse_cell_2" />. It fills a 2×2×2 region with blocks, captures them, collapses them, and
reuses the empty cell.

It is a [spatial IO](ae2:ae2-mechanics/spatial-io.md) setup combined with a few
[pipe subnets](ae2:example-setups/pipe-subnet.md).

<GameScene zoom="4" interactive={true}>
  <ImportStructure src="../assets/spatial_collapse_automation.snbt" />

  <BoxAnnotation color="#33dd33" min="3 1 2" max="5 3 4">
    The captured region
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 2" max="2 2 3">
    (1) Interface: Set to stock the block you want to collapse.
    <BlockImage id="appgen:electron_degenerate_core" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 0.7 2" max="2 1 3">
    (2) Import Bus: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 2 2" max="2 2.3 3">
    (2) Import Bus: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 0.7 2" max="5 1 4">
    (3) Formation Planes: In their default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 3 2" max="5 3.3 4">
    (3) Formation Planes: In their default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="5 0 1" max="6 4 2">
    (4) Spatial Pylons
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="5 0 4" max="6 4 5">
    (4) Spatial Pylons
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 0 4" max="3 4 5">
    (4) Spatial Pylons
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 2 1" max="7 3 2">
    (5) Spatial IO Port: Insert one empty cell to start the setup.
    <ItemImage id="appgen:spatial_collapse_cell_2" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 0 1" max="7 2 2">
    (6) Observers: Two observers facing each other, used as a redstone clock.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="6 3 1" max="7 4 2">
    (7) Spatial Collapse Generator: In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#33dd33" min="7 2 1" max="7.3 3 2">
    (8) Import Bus: Takes the filled cell out of the Spatial IO Port. In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#33dd33" min="7 3 1" max="7.3 4 2">
    (9) Storage Bus: Puts the filled cell into the generator. In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dd3333" min="6 3 0.7" max="7 4 1">
    (10) Import Bus: Takes the empty cell out of the generator. In its default configuration.
  </BoxAnnotation>

  <BoxAnnotation color="#dd3333" min="6 2 0.7" max="7 3 1">
    (11) Storage Bus: Puts the empty cell back into the Spatial IO Port. In its default configuration.
  </BoxAnnotation>

  <DiamondAnnotation pos="0 0.5 1.5" color="#00ff00">
    To Main Network
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Requirements

* The main network (blue) needs FE storage to hold the generated FE, such as an <ItemLink id="appflux:fe_1k_cell" />
  (or a larger one), or a <ItemLink id="appgen:flux_cell" /> connected with an <ItemLink id="ae2:storage_bus" />.
* Each capture uses 33,750 AE at once, so the main network also needs an <ItemLink id="ae2:energy_cell" />.

## Configurations

* The <ItemLink id="ae2:interface" /> (1) is set to stock the block you want to collapse. Any normal block works, but
  [Degenerate Cores](appgen:ag-intro/degenerate_cores.md) give far more FE. With a <ItemLink id="ae2:crafting_card" />, the
  interface can also request them from your autocrafting.
* The orange subnets, made of the first <ItemLink id="ae2:import_bus" />es (2) and the
  <ItemLink id="ae2:formation_plane" />s (3), are in their default configuration. There is one plane for each block of the
  region.
* The <ItemLink id="ae2:spatial_pylon" />s (4) define the region. They and the <ItemLink id="ae2:spatial_io_port" /> (5) are
  on the main network.
* The <ItemLink id="minecraft:observer" />s (6) can be replaced with any other redstone clock.
* The Spatial Collapse Generator (7) is in its default configuration. Here it connects to the main network through the
  <ItemLink id="ae2:spatial_io_port" /> below it (the faces with the import and storage buses do not connect it to those
  subnets).
* The green subnet (8, 9) and the red subnet (10, 11) are in their default configuration.
* The subnets get their energy through <ItemLink id="ae2:quartz_fiber" />s and must not be connected to each other or to
  the main network in any other way.

To start the setup, wait until the region is full, then put one empty <ItemLink id="appgen:spatial_collapse_cell_2" /> into
the <ItemLink id="ae2:spatial_io_port" /> (5).

## How It Works

1. The <ItemLink id="ae2:import_bus" />es on the orange subnets take blocks out of the interface. The only storage on these
   subnets is the <ItemLink id="ae2:formation_plane" />s, so the blocks are placed in the region.
2. When an empty cell is in the <ItemLink id="ae2:spatial_io_port" />, the next redstone pulse captures the region.
3. The green subnet moves the filled cell into the generator.
4. The generator collapses the blocks over 120 seconds and sends the FE to the main network. Meanwhile, the planes refill
   the region.
5. The red subnet moves the empty cell back into the IO port, and the cycle repeats.

## Tips

* With 2 <ItemLink id="ae2:speed_card" />s in the generator, the empty cell is released early enough to be refilled and
  returned before the current generation cycle finishes, so the generator runs without pauses.
* To automate a 3×3×3 region (with a <ItemLink id="appgen:spatial_collapse_cell_4" />), take advantage of the fact that
  [Degenerate Cores](appgen:ag-intro/degenerate_cores.md) fall under gravity: place a solid floor under the region and
  <ItemLink id="ae2:formation_plane" />s above the top layer so the cores drop and stack up to fill every layer, including
  the center.
* A network can only have one spatial IO setup. To build more than one, put each IO port and its pylons on their own subnet.
