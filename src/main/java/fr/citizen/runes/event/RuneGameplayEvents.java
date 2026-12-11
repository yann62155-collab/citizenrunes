package fr.citizen.runes.event;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.item.RunicEquipment;
import fr.citizen.runes.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.MaceItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Server-side rune application/combat effects and client-visible rune descriptions. */
public final class RuneGameplayEvents {
    private RuneGameplayEvents() {}

    @SubscribeEvent
    public static void onRuneFragmentUse(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = event.getItemStack();
        if (!isForgeron(player)) {
            player.displayClientMessage(Component.translatable("message.citizenrunes.need_smith"), true);
            event.setCanceled(true);
            return;
        }
        String runeId;
        if (held.is(ModItems.RUNE_FRAGMENT.get())) runeId = "flamme";
        else if (held.is(ModItems.RUNE_FRAGMENT_GIVRE.get())) runeId = "givre";
        else if (held.is(ModItems.RUNE_FRAGMENT_FOUDRE.get())) runeId = "foudre";
        else return;

        ItemStack equipment = player.getOffhandItem();
        if (!isRuneCompatibleEquipment(equipment)) {
            player.displayClientMessage(Component.literal("Place une arme ou une armure dans ta main secondaire."), true);
            event.setCanceled(true);
            return;
        }

        CompoundTag known = player.getPersistentData().getCompound(CitizenRunes.PLAYER_RUNES_TAG);
        if (!known.getBoolean(runeId)) {
            player.displayClientMessage(Component.literal("Tu dois d'abord apprendre cette rune dans son livre."), true);
            event.setCanceled(true);
            return;
        }

        if (!RunicEquipment.applyRune(equipment, runeId)) {
            player.displayClientMessage(Component.literal("Cet équipement porte déjà cette rune."), true);
            event.setCanceled(true);
            return;
        }

        if (!player.getAbilities().instabuild) held.shrink(1);
        player.displayClientMessage(Component.literal("Rune " + runeId + " appliquée à ton équipement !"), true);
        event.setCanceled(true);
    }

    /**
     * CitizenMetiers profession bridge. If CitizenMetiers is installed but its
     * API cannot be read, engraving is denied rather than bypassing the job gate.
     */
    private static boolean isForgeron(ServerPlayer player) {
        try {
            Class<?> jobs = Class.forName("fr.citizen.metiers.Jobs");
            Object result = jobs.getMethod("of", java.util.UUID.class).invoke(null, player.getUUID());
            if (!(result instanceof java.util.Set<?> jobSet)) return false;
            return jobSet.stream().anyMatch(job -> "forgeron".equalsIgnoreCase(String.valueOf(job)));
        } catch (ClassNotFoundException absent) {
            // Keep the mod usable in standalone test environments without CitizenMetiers.
            return true;
        } catch (Throwable error) {
            CitizenRunes.LOGGER.warn("Impossible de vérifier le métier du graveur runique", error);
            return false;
        }
    }

    /**
     * Runes are intended for combat equipment only. This prevents fragments
     * from being wasted on pickaxes, tools, shields, or arbitrary damageable items.
     */
    private static boolean isRuneCompatibleEquipment(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        return stack.getItem() instanceof ArmorItem
                || stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof BowItem
                || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof MaceItem;
    }

    @SubscribeEvent
    public static void onRunicWeaponHit(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            ItemStack weapon = player.getMainHandItem();
            if (RunicEquipment.hasRune(weapon, "flamme")) {
                event.setAmount(event.getAmount() + 1.0F);
                event.getEntity().igniteForSeconds(4.0F);
            }
            if (RunicEquipment.hasRune(weapon, "givre")) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            if (RunicEquipment.hasRune(weapon, "foudre")) {
                event.setAmount(event.getAmount() + 2.0F);
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            }
        }

        // Defensive runes on worn armor retaliate against the living attacker.
        if (event.getEntity() instanceof ServerPlayer defender
                && event.getSource().getEntity() instanceof LivingEntity attacker) {
            boolean flamme = false;
            boolean givre = false;
            boolean foudre = false;
            for (ItemStack armorPiece : defender.getArmorSlots()) {
                flamme |= RunicEquipment.hasRune(armorPiece, "flamme");
                givre |= RunicEquipment.hasRune(armorPiece, "givre");
                foudre |= RunicEquipment.hasRune(armorPiece, "foudre");
            }
            if (flamme) attacker.igniteForSeconds(3.0F);
            if (givre) attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            if (foudre) attacker.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0));
        }
    }

    @SubscribeEvent
    public static void onRunicEquipmentTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        boolean hasFlamme = RunicEquipment.hasRune(stack, "flamme");
        boolean hasGivre = RunicEquipment.hasRune(stack, "givre");
        boolean hasFoudre = RunicEquipment.hasRune(stack, "foudre");
        if (!hasFlamme && !hasGivre && !hasFoudre) return;
        event.getToolTip().add(Component.translatable("tooltip.citizenrunes.inscribed")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
        if (hasFlamme) event.getToolTip().add(Component.translatable("tooltip.citizenrunes.rune.flamme").withStyle(ChatFormatting.GOLD));
        if (hasGivre) event.getToolTip().add(Component.translatable("tooltip.citizenrunes.rune.givre").withStyle(ChatFormatting.AQUA));
        if (hasFoudre) event.getToolTip().add(Component.translatable("tooltip.citizenrunes.rune.foudre").withStyle(ChatFormatting.YELLOW));
    }
}
