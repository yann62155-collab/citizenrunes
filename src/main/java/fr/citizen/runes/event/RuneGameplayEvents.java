package fr.citizen.runes.event;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.core.RuneKnowledge;
import fr.citizen.runes.core.RuneTypes;
import fr.citizen.runes.item.RunicEquipment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import java.util.ArrayList;
import java.util.List;

/** Effets des runes, infobulles, et migration des anciennes donnees joueur. */
public final class RuneGameplayEvents {
    /** Rune de Vie : PV max ajoutes par piece d'armure gravee (4 = 2 coeurs). */
    public static final double VIE_HEALTH_PER_PIECE = 4.0D;
    /** Rune Infernale : multiplicateur des degats. */
    public static final float INFERNALE_MULTIPLIER = 4.0F;
    /** Rune du Voleur : multiplicateur du butin. */
    public static final int VOLEUR_MULTIPLIER = 4;
    /** Rune de la Nuit : chance de frappe magique par coup, degats et aveuglement. */
    public static final float NUIT_CHANCE = 0.25F;
    public static final float NUIT_BONUS_DAMAGE = 4.0F;
    /** Rune Divine : part des PV max de la cible rendue au porteur a chaque coup. */
    public static final float DIVINE_HEAL_RATIO = 0.01F;

    private RuneGameplayEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        RuneKnowledge.migrateLegacy(event.getEntity());
    }

    // ---------- Rune de Vie ----------
    @SubscribeEvent
    public static void onArmorAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ArmorItem armor) || !RunicEquipment.hasRune(stack, RuneTypes.VIE)) return;
        EquipmentSlot slot = armor.getEquipmentSlot();
        event.addModifier(Attributes.MAX_HEALTH,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath(CitizenRunes.MOD_ID, "rune_vie_" + slot.getName()),
                        VIE_HEALTH_PER_PIECE, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.bySlot(slot));
    }

    // ---------- Runes de combat ----------
    @SubscribeEvent
    public static void onRunicWeaponHit(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getSource().getEntity() instanceof ServerPlayer player && player != target) {
            ItemStack weapon = player.getMainHandItem();
            if (RunicEquipment.hasRune(weapon, RuneTypes.FLAMME)) {
                event.setAmount(event.getAmount() + 1.0F);
                target.igniteForSeconds(4.0F);
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.GIVRE)) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.FOUDRE)) {
                event.setAmount(event.getAmount() + 2.0F);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.NUIT) && player.getRandom().nextFloat() < NUIT_CHANCE) {
                event.setAmount(event.getAmount() + NUIT_BONUS_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                player.serverLevel().sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() / 2,
                        target.getZ(), 25, 0.3, 0.5, 0.3, 0.05);
                player.serverLevel().playSound(null, target.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8F, 1.2F);
            }
            // l'Infernale multiplie le total (bonus des autres runes compris)
            if (RunicEquipment.hasRune(weapon, RuneTypes.INFERNALE)) {
                event.setAmount(event.getAmount() * INFERNALE_MULTIPLIER);
            }
            if (RunicEquipment.hasRune(weapon, RuneTypes.DIVINE)) {
                player.heal(target.getMaxHealth() * DIVINE_HEAL_RATIO);
            }
        }

        // Runes defensives des armures portees : riposte contre l'attaquant.
        if (target instanceof ServerPlayer defender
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

    // ---------- Rune du Voleur ----------
    /**
     * Butin x4 sur les minerais et les cultures seulement. Les blocs fabricables qui donnent autre chose
     * qu'eux-memes (glowstone, melon, argile...) sont exclus : sinon on pourrait les crafter et les casser
     * en boucle pour multiplier les ressources a l'infini.
     */
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer)) return;
        if (!RunicEquipment.hasRune(event.getTool(), RuneTypes.VOLEUR)) return;
        BlockState state = event.getState();
        boolean ore = state.is(Tags.Blocks.ORES);
        if (!ore && !state.is(BlockTags.CROPS)) return;
        Item self = state.getBlock().asItem();

        List<ItemEntity> extra = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (ore && stack.is(self)) continue; // minerai recupere au toucher de soie : pas de multiplication
            int total = stack.getCount() * VOLEUR_MULTIPLIER;
            int max = stack.getMaxStackSize();
            ItemStack base = stack.copy();
            int first = Math.min(total, max);
            drop.setItem(base.copyWithCount(first));
            for (int remaining = total - first; remaining > 0; ) {
                int n = Math.min(remaining, max);
                extra.add(new ItemEntity(event.getLevel(), drop.getX(), drop.getY(), drop.getZ(), base.copyWithCount(n)));
                remaining -= n;
            }
        }
        event.getDrops().addAll(extra);
    }

    // ---------- Infobulles ----------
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
            event.getToolTip().add(Component.translatable("tooltip.citizenrunes.rune." + rune).withStyle(color(rune)));
        }
    }

    private static ChatFormatting color(String rune) {
        return switch (rune) {
            case RuneTypes.FLAMME -> ChatFormatting.GOLD;
            case RuneTypes.GIVRE -> ChatFormatting.AQUA;
            case RuneTypes.FOUDRE -> ChatFormatting.YELLOW;
            case RuneTypes.VIE -> ChatFormatting.RED;
            case RuneTypes.INFERNALE -> ChatFormatting.DARK_RED;
            case RuneTypes.VOLEUR -> ChatFormatting.GREEN;
            case RuneTypes.NUIT -> ChatFormatting.DARK_PURPLE;
            case RuneTypes.DIVINE -> ChatFormatting.WHITE;
            default -> ChatFormatting.GRAY;
        };
    }
}
