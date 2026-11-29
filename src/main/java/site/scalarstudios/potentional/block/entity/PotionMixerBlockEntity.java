package site.scalarstudios.potentional.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.potentional.menu.PotionMixerMenu;
import site.scalarstudios.potentional.potion.PotionMixing;

import java.util.Optional;

/**
 * The Potion Mixer: two potions go in, and after a few seconds two of the mixed potion come out. It costs nothing.
 *
 * Slots 0 and 1 are the inputs, 2 and 3 the outputs. Hoppers fill the inputs from the top and sides and empty the
 * outputs from the bottom.
 */
public class PotionMixerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int FIRST_INPUT = 0;
    public static final int SECOND_INPUT = 1;
    public static final int FIRST_OUTPUT = 2;
    public static final int SECOND_OUTPUT = 3;
    public static final int SLOT_COUNT = 4;
    public static final int MIX_TIME = 100;

    private static final Component DEFAULT_NAME = Component.translatable("container.potentional.potion_mixer");
    private static final int[] INPUT_SLOTS = {FIRST_INPUT, SECOND_INPUT};
    private static final int[] OUTPUT_SLOTS = {FIRST_OUTPUT, SECOND_OUTPUT};

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int mixProgress;

    // Sent to the open menu so the arrow can fill up: 0 is the progress, 1 the total
    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? PotionMixerBlockEntity.this.mixProgress : MIX_TIME;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                PotionMixerBlockEntity.this.mixProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public PotionMixerBlockEntity(BlockPos pos, BlockState state) {
        super(PotentionalBlockEntities.POTION_MIXER.get(), pos, state);
    }

    /**
     * Mixes the inputs over time once both are ready and both outputs are free
     *
     * @param level the level
     * @param pos the block position
     * @param state the block state
     * @param mixer the mixer to tick
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, PotionMixerBlockEntity mixer) {
        Optional<ItemStack> result = mixer.items.get(FIRST_OUTPUT).isEmpty() && mixer.items.get(SECOND_OUTPUT).isEmpty()
                ? PotionMixing.mix(mixer.items.get(FIRST_INPUT), mixer.items.get(SECOND_INPUT))
                : Optional.empty();

        if (result.isEmpty()) {
            if (mixer.mixProgress != 0) {
                mixer.mixProgress = 0;
                mixer.setChanged();
            }
            return;
        }

        mixer.mixProgress++;
        if (mixer.mixProgress >= MIX_TIME) {
            mixer.mixProgress = 0;
            mixer.items.get(FIRST_INPUT).shrink(1);
            mixer.items.get(SECOND_INPUT).shrink(1);
            mixer.items.set(FIRST_OUTPUT, result.get().copy());
            mixer.items.set(SECOND_OUTPUT, result.get().copy());
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        mixer.setChanged();
    }

    @Override
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return (slot == FIRST_INPUT || slot == SECOND_INPUT) && PotionMixing.isMixable(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return direction == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == FIRST_OUTPUT || slot == SECOND_OUTPUT;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.mixProgress = input.getIntOr("mix_progress", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("mix_progress", this.mixProgress);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new PotionMixerMenu(containerId, inventory, this, this.dataAccess);
    }
}
