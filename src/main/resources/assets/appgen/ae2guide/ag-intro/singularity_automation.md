---
navigation:
  parent: ag-intro/example_setups.md
  title: Singularity Generator Automation
  icon: appgen:singularity_generator_64k
---

# Singularity Generator Automation

A [Singularity Generator](appgen:ag-intro/singularity_generators.md) accepts <ItemLink id="ae2:singularity" />s from any
side, so all you have to do is keep pushing them in.

Both setups below leave the generator in its default configuration, so the FE goes into the ME network. The network needs
FE storage to hold it, such as an <ItemLink id="appflux:fe_1k_cell" /> (or a larger one), or a
<ItemLink id="appgen:flux_cell" /> connected with an <ItemLink id="ae2:storage_bus" />.

## From a Matter Condenser

This setup turns surplus items into singularities, and the singularities into FE.

<GameScene zoom="6" interactive={true}>
  <ImportStructure src="../assets/singularity_automation_condenser.snbt" />

  <BoxAnnotation color="#dddddd" min="1 2 0" max="1.3 3 1">
    (1) Export Bus: Filtered to an item you have too much of, with 4 Acceleration Cards.
    <Row><ItemImage id="minecraft:cobblestone" scale="2" /><ItemImage id="ae2:speed_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 2 0" max="1 3 1">
    (2) Matter Condenser: Set to singularities, with a 64k ME Storage Component.
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:cell_component_64k" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (3) Hopper: Pointing down.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 0 0" max="1 1 1">
    (4) Singularity Generator: In its default configuration.
  </BoxAnnotation>

  <DiamondAnnotation pos="3 0.5 0.5" color="#00ff00">
    To Main Network
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

### Configurations

* The <ItemLink id="ae2:export_bus" /> (1) is filtered to an item you produce in bulk, such as cobblestone. Every item it
  exports is destroyed. It has 4 <ItemLink id="ae2:speed_card" />s.
* The <ItemLink id="ae2:condenser" /> (2) is set to produce singularities and contains an
  <ItemLink id="ae2:cell_component_64k" />.
* The <ItemLink id="minecraft:hopper" /> (3) points down into the generator.
* The Singularity Generator (4) is in its default configuration.

### How It Works

1. The <ItemLink id="ae2:export_bus" /> pushes items into the <ItemLink id="ae2:condenser" />.
2. The condenser produces one singularity for every 256,000 items.
3. The hopper moves the singularity into the generator.

One export bus with 4 <ItemLink id="ae2:speed_card" />s supplies enough items for a singularity about every 11 minutes.
That keeps a <ItemLink id="appgen:singularity_generator_4k" /> running without pauses. Larger generators consume
singularities faster and need more export buses to run all the time.

## Duplicating with a Genesis Synthesizer

A <ItemLink id="appgen:genesis_synthesizer" /> can duplicate 1 <ItemLink id="ae2:singularity" /> into 2 using 24
<ItemLink id="appgen:ember_crystal_charged" />s, 1,000 mB of lava, and 10,000,000 AE. This setup keeps at least one
singularity for the next duplication and sends the extra one to the generator.

<GameScene zoom="5.5" interactive={true}>
  <ImportStructure src="../assets/singularity_automation_synthesizer.snbt" />

  <BoxAnnotation color="#dddddd" min="2 2 0" max="3 2.3 1">
    (1) Export Bus: Filtered to Charged Ember Crystals and lava, set to Round Robin, with 2 Acceleration Cards.
    <Row><ItemImage id="appgen:ember_crystal_charged" scale="2" /><ItemImage id="minecraft:lava_bucket" scale="2" /><ItemImage id="ae2:speed_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="2 1 0" max="3 2 1">
    (2) Genesis Synthesizer: Auto-Export enabled, with the side facing the Interface enabled in Output Side.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="3 1 0" max="4 2 1">
    (3) Interface: In its default configuration. Returns the duplicated singularities to the network.
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1.3 2 0.3" max="1.7 2.4 0.7">
    (4) Level Emitter: Set to singularities with a limit of 2 (default: emit when levels are above or equal to limit).
    <ItemImage id="ae2:singularity" scale="2" />
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1.7 1 0" max="2 2 1">
    (5) Export Bus: Filtered to singularities, with a Redstone Card set to Active without signal.
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:redstone_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="1 1 0" max="1.3 2 1">
    (6) Export Bus: Filtered to singularities, with a Redstone Card set to Active with signal. No Acceleration Cards.
    <Row><ItemImage id="ae2:singularity" scale="2" /><ItemImage id="ae2:redstone_card" scale="2" /></Row>
  </BoxAnnotation>

  <BoxAnnotation color="#dddddd" min="0 1 0" max="1 2 1">
    (7) Singularity Generator: 256k or larger, in its default configuration.
  </BoxAnnotation>

  <DiamondAnnotation pos="4 0.5 0.5" color="#00ff00">
    To Main Network
  </DiamondAnnotation>

  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

### Requirements

* The main network needs a supply of <ItemLink id="appgen:ember_crystal_charged" />s and lava, FE storage, and at least
  one <ItemLink id="ae2:singularity" /> to start the loop.
* Each duplication costs 10,000,000 AE (= 20,000,000 FE), so use a <ItemLink id="appgen:singularity_generator_256k" /> or
  larger (32,000,000+ FE per singularity) to produce more FE than it consumes. A
  <ItemLink id="appgen:singularity_generator_64k" /> with 3 <ItemLink id="ae2:energy_card" />s also yields a small surplus
  (20,800,000 FE).

### Configurations

* The <ItemLink id="ae2:export_bus" /> (1) is filtered to <ItemLink id="appgen:ember_crystal_charged" /> and lava, set to
  **Round Robin** so it supplies both right away, and has 2 <ItemLink id="ae2:speed_card" />s.
* The <ItemLink id="appgen:genesis_synthesizer" /> (2) has **Auto-Export** turned on, with the side touching the
  <ItemLink id="ae2:interface" /> enabled in **Output Side**.
* The <ItemLink id="ae2:interface" /> (3) is in its default configuration and puts the duplicated singularities back into
  the network.
* The <ItemLink id="ae2:level_emitter" /> (4) points down into the cable holding both singularity export buses. It is set
  to <ItemLink id="ae2:singularity" /> with a limit of **2**, in its default mode (emit when levels are above or equal to
  limit).
* The <ItemLink id="ae2:export_bus" /> (5) into the synthesizer is filtered to <ItemLink id="ae2:singularity" /> and has a
  <ItemLink id="ae2:redstone_card" /> set to **Active without signal**.
* The <ItemLink id="ae2:export_bus" /> (6) into the generator is filtered to <ItemLink id="ae2:singularity" /> and has a
  <ItemLink id="ae2:redstone_card" /> set to **Active with signal**. Leave it without <ItemLink id="ae2:speed_card" />s so
  it only exports one singularity at a time and never takes the last one.
* The Singularity Generator (7) is in its default configuration.

### How It Works

1. With 1 singularity in the network, the <ItemLink id="ae2:level_emitter" /> (4) is off. Export bus (5) sends that
   singularity to the <ItemLink id="appgen:genesis_synthesizer" /> (2), while export bus (6) stays off so the last
   singularity is never lost.
2. The synthesizer duplicates it into 2 singularities and auto-exports both into the <ItemLink id="ae2:interface" /> (3),
   bringing the network's stock to 2.
3. The level emitter turns on. Export bus (5) stops, and export bus (6) sends 1 singularity to the generator, dropping the
   stock back to 1 and starting the next cycle.
4. When the generator's slot is full, the network stays at 2 singularities and duplication pauses automatically, so no
   crystals, lava, or AE are wasted.
