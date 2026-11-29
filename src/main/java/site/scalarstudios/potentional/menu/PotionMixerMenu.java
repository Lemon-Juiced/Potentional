package site.scalarstudios.potentional.menu;

import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import site.scalarstudios.potentional.block.entity.PotionMixerBlockEntity;
import site.scalarstudios.potentional.potion.PotionMixing;

/**
 * The Potion Mixer's menu: two potion inputs, two take-only outputs and the player's inventory.
 * Slot positions match textures/gui/potion_mixer.png.
 */
public class PotionMixerMenu extends AbstractContainerMenu {
    private static final int INV_SLOT_START = PotionMixerBlockEntity.SLOT_COUNT;
    private static final int USE_ROW_SLOT_START = INV_SLOT_START + 27;
    private static final int USE_ROW_SLOT_END = USE_ROW_SLOT_START + 9;

    private final Container container;
    private final ContainerData data;

    public PotionMixerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(PotionMixerBlockEntity.SLOT_COUNT), new SimpleContainerData(2));
    }

    public PotionMixerMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(PotentionalMenuTypes.POTION_MIXER.get(), containerId);
        checkContainerSize(container, PotionMixerBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        this.addSlot(new InputSlot(container, PotionMixerBlockEntity.FIRST_INPUT, 38, 35));
        this.addSlot(new InputSlot(container, PotionMixerBlockEntity.SECOND_INPUT, 56, 35));
        this.addSlot(new OutputSlot(container, PotionMixerBlockEntity.FIRST_OUTPUT, 119, 35));
        this.addSlot(new OutputSlot(container, PotionMixerBlockEntity.SECOND_OUTPUT, 137, 35));
        this.addStandardInventorySlots(inventory, 8, 84);
        this.addDataSlots(data);
    }

    /**
     * Gets how far along the current mix is, for the arrow
     *
     * @return the mixing progress from 0 to 1
     */
    public float getMixProgress() {
        int total = this.data.get(1);
        return total == 0 ? 0.0F : Mth.clamp((float) this.data.get(0) / total, 0.0F, 1.0F);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (slotIndex < INV_SLOT_START) {
            // Out of the mixer and into the player's inventory
            if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (PotionMixing.isMixable(stack)) {
            // Potions go into the inputs
            if (!this.moveItemStackTo(stack, PotionMixerBlockEntity.FIRST_INPUT, PotionMixerBlockEntity.SECOND_INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slotIndex < USE_ROW_SLOT_START) {
            if (!this.moveItemStackTo(stack, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_START, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    /**
     * An input slot that only takes one potion with effects at a time
     */
    private static class InputSlot extends Slot {
        InputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return PotionMixing.isMixable(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    /**
     * An output slot players can only take from
     */
    private static class OutputSlot extends Slot {
        OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
