package fr.citizen.runes.event;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.item.RunicEquipment;
import fr.citizen.runes.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingHurtEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Server-side rune application and combat effects. */
public final class RuneGameplayEvents {
    private RuneGameplayEvents() {}

    @SubscribeEvent
    public static void onRuneFragmentUse(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = event.getItemStack();
        if (!held.is(ModItems.RUNE_FRAGMENT.get())) return;

        ItemStack equipment = player.getOffhandItem();
        if (equipment.isEmpty() || !equipment.isDamageableItem()) {
            player.displayClientMessage(Component.literal("Place une arme ou une armure dans ta main secondaire."), true);
            event.setCanceled(true);
            return;
        }

        CompoundTag known = player.getPersistentData().getCompound(CitizenRunes.PLAYER_RUNES_TAG);
        if (!known.getBoolean("flamme")) {
            player.displayClientMessage(Component.literal("Tu dois d'abord apprendre la rune Flamme."), true);
            event.setCanceled(true);
            return;
        }

        if (!RunicEquipment.applyRune(equipment, "flamme")) {
            player.displayClientMessage(Component.literal("Cet équipement porte déjà cette rune."), true);
            event.setCanceled(true);
            return;
        }

        if (!player.getAbilities().instabuild) held.shrink(1);
        player.displayClientMessage(Component.literal("Rune Flamme appliquée à ton équipement !"), true);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRunicWeaponHit(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        ItemStack weapon = player.getMainHandItem();
        if (!RunicEquipment.hasRune(weapon, "flamme")) return;

        event.setAmount(event.getAmount() + 1.0F);
        if (event.getEntity() instanceof LivingEntity target) target.setSecondsOnFire(4);
    }
}
