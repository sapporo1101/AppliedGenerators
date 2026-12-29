package io.github.sapporo1101.appgen.common.items;

import appeng.items.materials.UpgradeCardItem;

public class StackProcessingCardItem extends UpgradeCardItem {

    public StackProcessingCardItem(Properties props) {
        super(props.fireResistant());
    }
}
