package site.scalarstudios.potentional.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import site.scalarstudios.potentional.bean.MagicBeanVariety;
import site.scalarstudios.potentional.block.MagicBeanPodBlock;

/**
 * A Magic Bean. Plants a pod on logs like cocoa beans. Its effect is a secret until analyzed with a Beanalyzer.
 * The "known effect" tooltip line is added client side, see PotentionalClient.
 */
public class MagicBeanItem extends BlockItem {
    private final MagicBeanVariety variety;

    public MagicBeanItem(MagicBeanPodBlock pod, Properties properties) {
        super(pod, properties);
        this.variety = pod.getVariety();
    }

    /**
     * Gets this bean's variety
     *
     * @return the bean variety
     */
    public MagicBeanVariety getVariety() {
        return this.variety;
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return super.getName(itemStack).copy().withColor(this.variety.textColor().getValue());
    }
}
