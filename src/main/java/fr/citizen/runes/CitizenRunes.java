package fr.citizen.runes;

import com.mojang.logging.LogUtils;
import fr.citizen.runes.event.RuneGameplayEvents;
import fr.citizen.runes.registry.ModBlocks;
import fr.citizen.runes.registry.ModItems;
import fr.citizen.runes.registry.ModMenus;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(CitizenRunes.MOD_ID)
public final class CitizenRunes {
    public static final String MOD_ID = "citizenrunes";
    public static final String PLAYER_RUNES_TAG = "CitizenRunesKnown";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CitizenRunes(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        NeoForge.EVENT_BUS.register(RuneGameplayEvents.class);
    }
}
