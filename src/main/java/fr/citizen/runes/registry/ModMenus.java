package fr.citizen.runes.registry;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.menu.RuneWorkbenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CitizenRunes.MOD_ID);
    public static final DeferredHolder<MenuType<?>, MenuType<RuneWorkbenchMenu>> RUNE_WORKBENCH =
            MENUS.register("rune_workbench", () -> IMenuTypeExtension.create(RuneWorkbenchMenu::new));
    private ModMenus() {}
}
