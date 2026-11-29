package site.scalarstudios.potentional.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import site.scalarstudios.potentional.Potentional;
import site.scalarstudios.potentional.menu.PotionMixerMenu;

/**
 * The Potion Mixer's screen, drawn from textures/gui/potion_mixer.png. The filled arrow sits to the right of the
 * panel in that texture and is drawn over the empty one as the mix progresses.
 */
public class PotionMixerScreen extends AbstractContainerScreen<PotionMixerMenu> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Potentional.MODID, "textures/gui/potion_mixer.png");
    public static final int ARROW_X = 80;
    public static final int ARROW_Y = 35;
    public static final int ARROW_U = 176;
    public static final int ARROW_V = 3;
    public static final int ARROW_WIDTH = 22;
    public static final int ARROW_HEIGHT = 15;

    public PotionMixerScreen(PotionMixerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        int filled = Mth.ceil(this.menu.getMixProgress() * ARROW_WIDTH);
        if (filled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + ARROW_X, this.topPos + ARROW_Y, ARROW_U, ARROW_V, filled, ARROW_HEIGHT, 256, 256);
        }
    }
}
