package site.scalarstudios.potentional.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * Remembers who left a piece of goop trail, so it can goop other players but never the one who left it.
 */
public class GoopTrailBlockEntity extends BlockEntity {
    private @Nullable UUID owner;
    private String ownerName = "";

    public GoopTrailBlockEntity(BlockPos pos, BlockState state) {
        super(PotentionalBlockEntities.GOOP_TRAIL.get(), pos, state);
    }

    /**
     * Sets who this goop came from
     *
     * @param entity the entity that left the goop
     */
    public void setOwner(Entity entity) {
        if (!entity.getUUID().equals(this.owner)) {
            this.owner = entity.getUUID();
            this.ownerName = entity.getName().getString();
            this.setChanged();
        }
    }

    /**
     * Checks whether an entity left this goop
     *
     * @param entity the entity to check
     * @return whether the entity is the goop's owner
     */
    public boolean isOwner(Entity entity) {
        return entity.getUUID().equals(this.owner);
    }

    /**
     * Gets who left this goop
     *
     * @return the owner's UUID, or null if it isn't known
     */
    public @Nullable UUID getOwner() {
        return this.owner;
    }

    /**
     * Gets the name of whoever left this goop, for the "you've been gooped" message
     *
     * @return the owner's name, or "someone" if it isn't known
     */
    public Component getOwnerName() {
        return this.ownerName.isEmpty() ? Component.translatable("message.potentional.gooped.someone") : Component.literal(this.ownerName);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        this.ownerName = input.getStringOr("owner_name", "");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.owner != null) {
            output.store("owner", UUIDUtil.CODEC, this.owner);
            output.putString("owner_name", this.ownerName);
        }
    }
}
