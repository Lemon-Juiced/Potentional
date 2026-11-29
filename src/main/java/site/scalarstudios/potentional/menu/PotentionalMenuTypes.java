package site.scalarstudios.potentional.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.potentional.Potentional;

public class PotentionalMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, Potentional.MODID);

    // Potion Mixer
    public static final DeferredHolder<MenuType<?>, MenuType<PotionMixerMenu>> POTION_MIXER = MENU_TYPES.register("potion_mixer",
            () -> IMenuTypeExtension.create((containerId, inventory, extraData) -> new PotionMixerMenu(containerId, inventory)));

    public static void register(IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}
