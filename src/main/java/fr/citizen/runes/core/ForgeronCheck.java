package fr.citizen.runes.core;

import fr.citizen.runes.CitizenRunes;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Seuls les forgerons gravent, apprennent et fabriquent les runes.
 * Le metier vient de Citizen Economy (entreprise ACTIVE a l'embleme FOR) via l'API de Citizen Metiers
 * ({@code fr.citizen.metiers.Jobs#of(UUID)}). Regle stricte : si l'un des deux mods est absent ou injoignable,
 * personne n'est forgeron (seuls les admins OP passent, comme dans Citizen Metiers).
 */
public final class ForgeronCheck {
    public static final String FORGERON = "forgeron";

    /** Reserve aux GameTests : force la reponse pour un joueur donne. null en jeu. */
    public static volatile Predicate<UUID> testOverride;

    private static volatile boolean warnedMissing;

    private ForgeronCheck() {}

    public static boolean isForgeron(ServerPlayer player) {
        Predicate<UUID> override = testOverride;
        if (override != null) return override.test(player.getUUID());
        if (adminBypass(player)) return true;
        try {
            Class<?> jobs = Class.forName("fr.citizen.metiers.Jobs");
            Object result = jobs.getMethod("of", UUID.class).invoke(null, player.getUUID());
            if (result == null) {
                warnMissing("Citizen Economy est indisponible : personne n'est reconnu forgeron pour les runes.");
                return false;
            }
            return result instanceof Collection<?> set && allows(set);
        } catch (ClassNotFoundException absent) {
            warnMissing("Citizen Metiers est absent : personne n'est reconnu forgeron pour les runes.");
            return false;
        } catch (Throwable error) {
            CitizenRunes.LOGGER.warn("CitizenRunes : impossible de verifier le metier de {}", player.getGameProfile().getName(), error);
            return false;
        }
    }

    /** Logique pure (testee) : la liste des metiers contient-elle "forgeron" ? */
    public static boolean allows(Collection<?> jobs) {
        if (jobs == null) return false;
        for (Object job : jobs) if (FORGERON.equalsIgnoreCase(String.valueOf(job))) return true;
        return false;
    }

    /** Meme regle que Citizen Metiers : OP niveau 2, sauf en mode test /metiers, si "adminsPassent" est actif. */
    private static boolean adminBypass(ServerPlayer player) {
        if (!player.hasPermissions(2)) return false;
        try {
            Class<?> guard = Class.forName("fr.citizen.metiers.Guard");
            Object testMode = guard.getField("TEST_MODE").get(null);
            if (testMode instanceof Set<?> set && set.contains(player.getUUID())) return false;
            Class<?> config = Class.forName("fr.citizen.metiers.MetiersConfig");
            Object data = config.getMethod("get").invoke(null);
            return data.getClass().getField("adminsPassent").getBoolean(data);
        } catch (ClassNotFoundException absent) {
            return true;
        } catch (Throwable error) {
            return true;
        }
    }

    private static void warnMissing(String message) {
        if (warnedMissing) return;
        warnedMissing = true;
        CitizenRunes.LOGGER.warn("CitizenRunes : {}", message);
    }
}
