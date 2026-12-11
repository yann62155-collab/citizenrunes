package fr.citizen.runes.item;

import fr.citizen.runes.CitizenRunes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * A rune book permanently teaches one rune to its reader.
 * Profession validation is optional-linked to CitizenMetiers.
 */
public final class RuneBookItem extends Item {
    private final String defaultRuneId;

    public RuneBookItem(Properties properties) { this(properties, "flamme"); }

    public RuneBookItem(Properties properties, String defaultRuneId) {
        super(properties.stacksTo(1));
        this.defaultRuneId = defaultRuneId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.pass(stack);

        if (!isForgeron(serverPlayer)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.need_smith"), true);
            return InteractionResultHolder.fail(stack);
        }

        String runeId = getRuneId(stack);
        if (runeId.isBlank()) runeId = defaultRuneId;
        CompoundTag data = serverPlayer.getPersistentData();
        CompoundTag known = data.getCompound(CitizenRunes.PLAYER_RUNES_TAG);
        if (known.getBoolean(runeId)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.already_known"), true);
            return InteractionResultHolder.fail(stack);
        }
        known.putBoolean(runeId, true);
        data.put(CitizenRunes.PLAYER_RUNES_TAG, known);
        serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.rune_learned", runeId), true);
        if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.success(stack);
    }

    private static String getRuneId(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return "";
        CompoundTag tag = customData.copyTag();
        return tag.contains("RuneId") ? tag.getString("RuneId") : "";
    }

    private static boolean isForgeron(ServerPlayer player) {
        try {
            Class<?> jobs = Class.forName("fr.citizen.metiers.Jobs");
            Object result = jobs.getMethod("of", java.util.UUID.class).invoke(null, player.getUUID());
            if (result == null) return false;
            for (Object job : (java.util.Set<?>) result) {
                if ("forgeron".equalsIgnoreCase(String.valueOf(job))) return true;
            }
            return false;
        } catch (ClassNotFoundException absent) {
            // Standalone development/testing: no profession provider is installed.
            return true;
        } catch (Throwable error) {
            CitizenRunes.LOGGER.warn("Impossible de vérifier le métier du lecteur du livre runique", error);
            return false;
        }
    }
}
