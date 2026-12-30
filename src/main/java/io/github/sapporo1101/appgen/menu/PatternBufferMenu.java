package io.github.sapporo1101.appgen.menu;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.util.IConfigManager;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.RestrictedInputSlot;
import appeng.util.ConfigMenuInventory;
import io.github.sapporo1101.appgen.AppliedGenerators;
import io.github.sapporo1101.appgen.api.AGSettings;
import io.github.sapporo1101.appgen.api.KeepSignalMode;
import io.github.sapporo1101.appgen.common.blockentities.PatternBufferBlockEntity;
import io.github.sapporo1101.appgen.menu.inventory.PatternBufferMenuInventory;
import io.github.sapporo1101.appgen.menu.slots.PatternBufferInvSlot;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PatternBufferMenu extends UpgradeableMenu<PatternBufferBlockEntity> {


    private static final ClientActionKey<Integer> ACTION_CLEAR =
            new ClientActionKey<>("clearPatternBuffer");

    public static final int CLEAR_ALL = -1;

    @GuiSync(2)
    public KeepSignalMode keepSignal = KeepSignalMode.OFF;

    @GuiSync(3)
    public boolean patternSlotLocked = false;

    public static final MenuType<@NotNull PatternBufferMenu> TYPE = MenuTypeBuilder
            .create(PatternBufferMenu::new, PatternBufferBlockEntity.class)
            .buildUnregistered(AppliedGenerators.id("pattern_buffer"));

    public final RestrictedInputSlot patternSlot;

    public PatternBufferMenu(int id, Inventory playerInventory, PatternBufferBlockEntity host) {
        super(TYPE, id, playerInventory, host);
        for (int index = 0; index < host.getStorageInv().size(); index++) {
            this.addSlot(new PatternBufferInvSlot(new PatternBufferMenuInventory(host.getStorageInv()), index, host.getPatternInput()), SlotSemantics.STORAGE);
        }
        this.patternSlot = new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.PROVIDER_PATTERN, new ConfigMenuInventory(host.getPatternInv()), 0) {
            @Override
            public boolean mayPickup(Player player) {
                return !PatternBufferMenu.this.isPatternSlotLocked() && super.mayPickup(player);
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !PatternBufferMenu.this.isPatternSlotLocked() && super.mayPlace(stack);
            }

            @Override
            public boolean isHighlightable() {
                return !PatternBufferMenu.this.isPatternSlotLocked() && super.isHighlightable();
            }
        };
        this.addSlot(patternSlot, SlotSemantics.ENCODED_PATTERN);

        registerClientAction(ACTION_CLEAR, ByteBufCodecs.INT, this::onClearRequested);
    }

    @Override
    public void broadcastChanges() {
        if (this.isServerSide()) {
            this.patternSlotLocked = this.getHost().isPatternSlotLocked();
        }
        super.broadcastChanges();
    }

    public boolean isPatternSlotLocked() {
        return this.isClientSide() ? this.patternSlotLocked : this.getHost().isPatternSlotLocked();
    }

    public void requestClear(int slot) {
        if (isClientSide()) {
            sendClientAction(ACTION_CLEAR, slot);
        }
    }

    private void onClearRequested(Integer slot) {
        if (isClientSide() || slot == null) {
            return;
        }

        var storageInv = this.getHost().getStorageInv();
        if (slot < 0) {
            storageInv.clear();
        } else if (slot < storageInv.size()) {
            storageInv.setStack(slot, null);
        }

        this.getHost().saveChanges();
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        this.keepSignal = this.getHost().getConfigManager().getSetting(AGSettings.KEEP_SIGNAL);
    }

    public KeepSignalMode getKeepSignal() {
        return this.keepSignal;
    }

    @Override
    public void swapSlotContents(int slotIdA, int slotIdB) {
        Slot slotA = this.slots.get(slotIdA);
        Slot slotB = this.slots.get(slotIdB);
        if (!canSwapSlots(slotA, slotB) || !canSwapSlots(slotB, slotA)) return;
        super.swapSlotContents(slotIdA, slotIdB);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private boolean canSwapSlots(Slot fromSlot, Slot toSlot) {
        if (toSlot instanceof PatternBufferInvSlot) {
            AEKey fromKey = getAEKeyFromSlot(fromSlot);
            int fromCount = fromSlot.getItem().getCount();
            return PatternBufferBlockEntity.canInsert(toSlot.getSlotIndex(), fromKey, fromCount, this.getHost().getPatternInput(), 0) == fromCount;
        } else if (toSlot == this.patternSlot) {
            return !this.isPatternSlotLocked();
        }
        return true;
    }

    private AEKey getAEKeyFromSlot(Slot slot) {
        if (slot instanceof AppEngSlot aeSlot && aeSlot.getInventory() instanceof PatternBufferMenuInventory inv) {
            return inv.getDelegate().getKey(aeSlot.getSlotIndex());
        }
        return AEItemKey.of(slot.getItem());
    }
}
