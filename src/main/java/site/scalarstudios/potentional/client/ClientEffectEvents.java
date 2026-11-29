package site.scalarstudios.potentional.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.bean.PotentionalAttachments;
import site.scalarstudios.potentional.effect.AnchorEffect;
import site.scalarstudios.potentional.effect.PotentionalEffects;
import site.scalarstudios.potentional.effect.SpinnyEffect;

import java.util.List;

/**
 * Client side behavior for effects that change how the game looks or how the local player moves:
 * Quake, Inverted, Goop, Zoomies, Wobble, Anchor, Topsy Turvy, Pogo and Spinny.
 *
 * Player movement is decided on the client, so the movement effects have to live here.
 */
@EventBusSubscriber(modid = Potentional.MODID, value = Dist.CLIENT)
public class ClientEffectEvents {
    // Quake: level I is Minecraft's own "Quake Pro" FOV (the slider's max), level II is absurdly wide
    private static final float QUAKE_FOV = 110.0F;
    private static final float QUAKE_FOV_MAX = 170.0F;

    // Goop: momentum kept per tick when not pressing movement keys (vanilla ground is about 0.55, ice about 0.89)
    private static final double GOOP_SLIDE = 0.9;
    private static final double GOOP_BOUNCE = 0.8;
    private static final double GOOP_MIN_BOUNCE_SPEED = 0.25;

    // Zoomies: extra arm/leg swing steps per tick while sprinting, and the idle jitter
    private static final int ZOOMIES_EXTRA_SWINGS = 2;
    private static final int ZOOMIES_IDLE_TICKS = 40;
    private static final double ZOOMIES_JITTER = 0.2;

    // Wobble: screen shaders in assets/potentional/post_effect
    private static final Identifier WOBBLE_SHADER = Identifier.fromNamespaceAndPath(Potentional.MODID, "wobble");
    private static final Identifier WOBBLE_STRONG_SHADER = Identifier.fromNamespaceAndPath(Potentional.MODID, "wobble_strong");

    private static Vec3 preTickMotion = Vec3.ZERO;
    private static boolean wasOnGround = true;
    private static int idleTicks = 0;
    // Spinny: 1 for right, -1 for left, 0 while not spinning
    private static int spinDirection = 0;

    /**
     * Quake: cranks the field of view way up
     *
     * @param event the FOV event
     */
    @SubscribeEvent
    static void onComputeFov(ViewportEvent.ComputeFov event) {
        Player player = Minecraft.getInstance().player;
        MobEffectInstance quake = player == null ? null : player.getEffect(PotentionalEffects.QUAKE);
        if (quake != null) {
            event.setFOV(quake.getAmplifier() >= 1 ? QUAKE_FOV_MAX : QUAKE_FOV);
        }
    }

    /**
     * Spinny: locks the mouse so it can't turn the player at all.
     * Inverted: flips mouse look by making the sensitivity negative with the same strength.
     *
     * @param event the player turn event
     */
    @SubscribeEvent
    static void onCalculatePlayerTurn(CalculatePlayerTurnEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        // Vanilla turns sensitivity s into (s * 0.6 + 0.2)^3
        if (player.hasEffect(PotentionalEffects.SPINNY)) {
            // makes the base exactly 0, so the mouse does nothing
            event.setMouseSensitivity(-1.0 / 3.0);
        } else if (player.hasEffect(PotentionalEffects.INVERTED)) {
            // makes the base exactly -(s * 0.6 + 0.2)
            event.setMouseSensitivity(-event.getMouseSensitivity() - 2.0 / 3.0);
        }
    }

    /**
     * Topsy Turvy: rolls the camera all the way over so the screen is upside down
     *
     * @param event the camera angles event
     */
    @SubscribeEvent
    static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(PotentionalEffects.TOPSY_TURVY)) {
            event.setRoll(event.getRoll() + 180.0F);
        }
    }

    /**
     * Inverted: swaps the local player's keyboard input for an inverted one while the effect lasts.
     * Wobble: turns the wobble screen shader on and off to match the effect.
     *
     * @param event the client tick event
     */
    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        boolean inverted = player.hasEffect(PotentionalEffects.INVERTED);
        if (inverted && player.input.getClass() == KeyboardInput.class) {
            player.input = new InvertedKeyboardInput(minecraft.options);
        } else if (!inverted && player.input instanceof InvertedKeyboardInput) {
            player.input = new KeyboardInput(minecraft.options);
        }

        updateWobble(player);
    }

    /**
     * Wobble: keeps the right wobble shader in the player's active post effects (or none without the effect).
     * The renderer applies that list every frame. Re-checked every tick, since the server can replace the list.
     *
     * @param player the local player
     */
    private static void updateWobble(LocalPlayer player) {
        MobEffectInstance wobble = player.getEffect(PotentionalEffects.WOBBLE);
        Identifier wanted = wobble == null ? null : (wobble.getAmplifier() >= 1 ? WOBBLE_STRONG_SHADER : WOBBLE_SHADER);
        List<Identifier> postEffects = player.getActivePostEffects();
        postEffects.removeIf(id -> (id.equals(WOBBLE_SHADER) || id.equals(WOBBLE_STRONG_SHADER)) && !id.equals(wanted));
        if (wanted != null && !postEffects.contains(wanted)) {
            postEffects.add(wanted);
        }
    }

    /**
     * Pogo jumping, and remembering the local player's motion before they move for Goop
     *
     * @param event the player tick event, before the tick
     */
    @SubscribeEvent
    static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof LocalPlayer player) {
            // Pogo: can't stop jumping
            if (player.onGround() && player.hasEffect(PotentionalEffects.POGO) && !player.isInWater() && !player.isPassenger() && !player.getAbilities().flying) {
                player.jumpFromGround();
            }
            preTickMotion = player.getDeltaMovement();
        }
    }

    /**
     * Goop sliding and bouncing, Zoomies jitter, Anchor sinking and Spinny for the local player, plus Zoomies arm swinging
     *
     * @param event the player tick event, after the tick
     */
    @SubscribeEvent
    static void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            return;
        }

        // Other players' effects never reach this client, so the server's synced Zoomies flag is checked too
        boolean zoomies = player.hasEffect(PotentionalEffects.ZOOMIES)
                || (player.hasData(PotentionalAttachments.ZOOMIES) && player.getData(PotentionalAttachments.ZOOMIES));
        if (player.isSprinting() && zoomies) {
            swingFaster(player.walkAnimation);
        }

        if (player instanceof LocalPlayer localPlayer) {
            boolean noInput = localPlayer.input.getMoveVector().equals(Vec2.ZERO);
            if (localPlayer.hasEffect(PotentionalEffects.GOOP)) {
                tickGoop(localPlayer, noInput);
            }
            tickZoomiesJitter(localPlayer, noInput);
            AnchorEffect.sink(localPlayer);
            tickSpinny(localPlayer);
            wasOnGround = localPlayer.onGround();
        }
    }

    /**
     * Goop: bounces the player when they land and keeps their momentum when they let go of the movement keys
     *
     * @param player the local player
     * @param noInput whether the player isn't pressing any movement keys
     */
    private static void tickGoop(LocalPlayer player, boolean noInput) {
        if (player.getAbilities().flying || player.isInWater() || player.isPassenger()) {
            return;
        }

        if (player.onGround() && !wasOnGround && preTickMotion.y < -GOOP_MIN_BOUNCE_SPEED && !player.isShiftKeyDown()) {
            // Sneak to land without bouncing, like a slime block
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, -preTickMotion.y * GOOP_BOUNCE, motion.z);
        } else if (player.onGround() && noInput) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(preTickMotion.x * GOOP_SLIDE, motion.y, preTickMotion.z * GOOP_SLIDE);
        }
    }

    /**
     * Zoomies: after standing still for a bit, the player can't help but scoot around
     *
     * @param player the local player
     * @param noInput whether the player isn't pressing any movement keys
     */
    private static void tickZoomiesJitter(LocalPlayer player, boolean noInput) {
        if (!noInput || !player.onGround() || !player.hasEffect(PotentionalEffects.ZOOMIES)) {
            idleTicks = 0;
            return;
        }

        idleTicks++;
        RandomSource random = player.getRandom();
        if (idleTicks > ZOOMIES_IDLE_TICKS && random.nextInt(6) == 0) {
            double push = (random.nextBoolean() ? 1 : -1) * ZOOMIES_JITTER;
            player.push(random.nextBoolean() ? push : 0.0, 0.0, random.nextBoolean() ? 0.0 : push);
        }
    }

    /**
     * Spinny: turns the local player every tick in a direction picked when the effect starts
     *
     * @param player the local player
     */
    private static void tickSpinny(LocalPlayer player) {
        MobEffectInstance spinny = player.getEffect(PotentionalEffects.SPINNY);
        if (spinny == null) {
            spinDirection = 0;
            return;
        }
        if (spinDirection == 0) {
            spinDirection = player.getRandom().nextBoolean() ? 1 : -1;
        }
        SpinnyEffect.turn(player, SpinnyEffect.spinSpeed(spinny.getAmplifier()) * spinDirection);
    }

    /**
     * Zoomies: advances the walk animation extra steps so arms and legs swing rapidly
     *
     * @param walkAnimation the player's walk animation state
     */
    private static void swingFaster(WalkAnimationState walkAnimation) {
        for (int i = 0; i < ZOOMIES_EXTRA_SWINGS; i++) {
            walkAnimation.update(walkAnimation.speed(), 1.0F, 1.0F);
        }
    }
}
