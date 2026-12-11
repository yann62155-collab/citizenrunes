package fr.citizen.runes.core;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;

import java.util.List;

/** Liste des runes et regles communes (eclats, equipements compatibles). */
public final class RuneTypes {
    public static final String FLAMME = "flamme";
    public static final String GIVRE = "givre";
    public static final String FOUDRE = "foudre";
    public static final List<String> ALL = List.of(FLAMME, GIVRE, FOUDRE);

    private RuneTypes() {}

    /** Rune portee par un eclat, ou null si ce n'est pas un eclat runique. */
    public static String fromFragment(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.is(ModItems.RUNE_FRAGMENT.get())) return FLAMME;
        if (stack.is(ModItems.RUNE_FRAGMENT_GIVRE.get())) return GIVRE;
        if (stack.is(ModItems.RUNE_FRAGMENT_FOUDRE.get())) return FOUDRE;
        return null;
    }

    public static boolean isFragment(ItemStack stack) {
        return fromFragment(stack) != null;
    }

    /** Armes et armures uniquement : pas d'outils, de boucliers ni d'objets quelconques. */
    public static boolean isCombatEquipment(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof MaceItem;
    }

    /** Objet de ce mod (eclats, livres, etabli) : fabrication reservee aux forgerons. */
    public static boolean isRunesItem(ItemStack stack) {
        return !stack.isEmpty() && CitizenRunes.MOD_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }

    public static Component name(String runeId) {
        return Component.translatable("rune.citizenrunes." + runeId);
    }
}
