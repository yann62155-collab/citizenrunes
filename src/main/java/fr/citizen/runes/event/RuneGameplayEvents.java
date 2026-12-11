package fr.citizen.runes.event;

import fr.citizen.runes.core.RuneKnowledge;
import fr.citizen.runes.core.RuneTypes;
import fr.citizen.runes.item.RunicEquipment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Effets de combat des runes, infobulles, et migration des anciennes donnees joueur. */
public final class RuneGameplayEvents {
    private RuneGameplayEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        RuneKnowledge.migrateLegacy(event.getEntity());
    }

    @SubscribeEvent
    public static void onRunicWeaponHit(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            ItemStack weapon = player.getMainHandItem();
            if (RunicEquipment.hasRune(weapon, RuneTypes.FLAMME)) {
                event.setAmount(event.getAmount() + 1.0F);
                event.getEntity().igniteForSeconds(4.0F);
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.GIVRE)) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.FOUDRE)) {
                event.setAmount(event.getAmount() + 2.0F);
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            }
        }

        // Runes defensives des armures portees : riposte contre l'attaquant.
        if (event.getEntity() instanceof ServerPlayer defender
                && event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker != defender) {
            boolean flamme = false, givre = false, foudre = false;
            for (ItemStack armorPiece : defender.getArmorSlots()) {
                flamme |= RunicEquipment.hasRune(armorPiece, RuneTypes.FLAMME);
                givre |= RunicEquipment.hasRune(armorPiece, RuneTypes.GIVRE);
                foudre |= RunicEquipment.hasRune(armorPiece, RuneTypes.FOUDRE);
            }
            if (flamme) attacker.igniteForSeconds(3.0F);
            if (givre) attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            if (foudre) attacker.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0));
        }
    }

    @SubscribeEvent
    public static void onRunicEquipmentTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        boolean header = false;
        for (String rune : RuneTypes.ALL) {
            if (!RunicEquipment.hasRune(stack, rune)) continue;
            if (!header) {
                event.getToolTip().add(Component.translatable("tooltip.citizenrunes.inscribed")
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
                header = true;
            }
            ChatFormatting color = switch (rune) {
                case RuneTypes.FLAMME -> ChatFormatting.GOLD;
                case RuneTypes.GIVRE -> ChatFormatting.AQUA;
                default -> ChatFormatting.YELLOW;
            };
            event.getToolTip().add(Component.translatable("tooltip.citizenrunes.rune." + rune).withStyle(color));
        }
    }
}
