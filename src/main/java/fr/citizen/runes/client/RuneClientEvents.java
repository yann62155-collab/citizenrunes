package fr.citizen.runes.client;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = CitizenRunes.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RuneClientEvents {
    private RuneClientEvents() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.RUNE_WORKBENCH.get(), RuneWorkbenchScreen::new);
    }
}
