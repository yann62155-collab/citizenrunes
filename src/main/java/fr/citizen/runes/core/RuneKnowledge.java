package fr.citizen.runes.core;

import com.mojang.serialization.Codec;
import fr.citizen.runes.CitizenRunes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Runes connues par joueur. Stockees dans une piece jointe NeoForge sauvegardee avec le joueur :
 * conservees a la deconnexion/reconnexion, au redemarrage et a la mort (copyOnDeath).
 */
public final class RuneKnowledge {
    /** Ancien stockage (getPersistentData) des premieres versions : migre a la connexion. */
    public static final String LEGACY_TAG = "CitizenRunesKnown";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CitizenRunes.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<String>>> KNOWN =
            ATTACHMENTS.register("known_runes", () -> AttachmentType.<List<String>>builder(() -> List.of())
                    .serialize(Codec.STRING.listOf())
                    .copyOnDeath()
                    .build());

    private RuneKnowledge() {}

    public static boolean knows(Player player, String runeId) {
        return player.getData(KNOWN).contains(runeId);
    }

    public static List<String> known(Player player) {
        return player.getData(KNOWN);
    }

    /** @return false si la rune etait deja connue. */
    public static boolean learn(Player player, String runeId) {
        List<String> current = player.getData(KNOWN);
        if (current.contains(runeId)) return false;
        List<String> next = new ArrayList<>(current);
        next.add(runeId);
        player.setData(KNOWN, List.copyOf(next));
        return true;
    }

    /** Recupere les runes apprises avec l'ancien stockage, puis le supprime. */
    public static void migrateLegacy(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(LEGACY_TAG)) return;
        CompoundTag legacy = persistent.getCompound(LEGACY_TAG);
        for (String runeId : legacy.getAllKeys()) {
            if (legacy.getBoolean(runeId)) learn(player, runeId);
        }
        persistent.remove(LEGACY_TAG);
    }
}
