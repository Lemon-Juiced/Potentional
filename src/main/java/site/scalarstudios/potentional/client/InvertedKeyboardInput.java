package site.scalarstudios.potentional.client;

import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

/**
 * Keyboard input with forward/back and left/right swapped, swapped in for the local player while they have Inverted.
 */
public class InvertedKeyboardInput extends KeyboardInput {
    public InvertedKeyboardInput(Options options) {
        super(options);
    }

    @Override
    public void tick() {
        super.tick();
        Input keys = this.keyPresses;
        this.keyPresses = new Input(keys.backward(), keys.forward(), keys.right(), keys.left(), keys.jump(), keys.shift(), keys.sprint());
        this.moveVector = new Vec2(-this.moveVector.x, -this.moveVector.y);
    }
}
