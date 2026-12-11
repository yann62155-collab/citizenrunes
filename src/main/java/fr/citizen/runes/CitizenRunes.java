package fr.citizen.runes;

import fr.citizen.runes.registry.ModBlocks;
import fr.citizen.runes.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CitizenRunes.MOD_ID)
public final class CitizenRunes {
    public static final String MOD_ID = "citizenrunes";

    public CitizenRunes(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
    }
}
