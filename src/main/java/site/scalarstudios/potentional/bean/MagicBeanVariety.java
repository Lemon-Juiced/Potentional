package site.scalarstudios.potentional.bean;

import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringRepresentable;

/**
 * Every Magic Bean variety, one per chat color. The grayscale bean textures are tinted with tintColor().
 *
 * Which potion effect a variety carries is decided per world, see BeanEffectAssignments.
 */
public enum MagicBeanVariety implements StringRepresentable {
    BLACK("black", TextColor.BLACK),
    DARK_BLUE("dark_blue", TextColor.DARK_BLUE),
    DARK_GREEN("dark_green", TextColor.DARK_GREEN),
    DARK_AQUA("dark_aqua", TextColor.DARK_AQUA),
    DARK_RED("dark_red", TextColor.DARK_RED),
    DARK_PURPLE("dark_purple", TextColor.DARK_PURPLE),
    GOLD("gold", TextColor.GOLD),
    GRAY("gray", TextColor.GRAY),
    DARK_GRAY("dark_gray", TextColor.DARK_GRAY),
    BLUE("blue", TextColor.BLUE),
    GREEN("green", TextColor.GREEN),
    AQUA("aqua", TextColor.AQUA),
    RED("red", TextColor.RED),
    LIGHT_PURPLE("light_purple", TextColor.LIGHT_PURPLE),
    YELLOW("yellow", TextColor.YELLOW),
    WHITE("white", TextColor.WHITE);

    public static final StringRepresentable.EnumCodec<MagicBeanVariety> CODEC = StringRepresentable.fromEnum(MagicBeanVariety::values);

    // Pure black would multiply the texture into a flat silhouette, so black beans get a very dark gray instead
    private static final int BLACK_TINT = 0x2E2E2E;

    private final String name;
    private final TextColor chatColor;

    MagicBeanVariety(String name, TextColor chatColor) {
        this.name = name;
        this.chatColor = chatColor;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /**
     * Gets the registry name of this variety's bean item
     *
     * @return the bean item id path, e.g. gold_magic_bean
     */
    public String beanId() {
        return this.name + "_magic_bean";
    }

    /**
     * Gets the registry name of this variety's pod block
     *
     * @return the pod block id path, e.g. gold_magic_bean_pod
     */
    public String podId() {
        return this.name + "_magic_bean_pod";
    }

    /**
     * Gets the color used to tint the bean and pod textures
     *
     * @return the RGB tint color
     */
    public int tintColor() {
        return this == BLACK ? BLACK_TINT : this.chatColor.getValue();
    }

    /**
     * Gets the color used for this bean's name in tooltips and chat (black text is unreadable on tooltips)
     *
     * @return the text color
     */
    public TextColor textColor() {
        return this == BLACK ? TextColor.DARK_GRAY : this.chatColor;
    }
}
