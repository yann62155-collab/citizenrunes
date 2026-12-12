package fr.citizen.runes.core;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.Map;

/** Liste des runes et regles communes (eclats, objets compatibles avec chaque rune). */
public final class RuneTypes {
    public static final String FLAMME = "flamme";
    public static final String GIVRE = "givre";
    public static final String FOUDRE = "foudre";
    /** +PV max par piece d'armure gravee. */
    public static final String VIE = "vie";
    /** degats de l'arme x4. */
    public static final String INFERNALE = "infernale";
    /** butin des minerais et cultures x4 avec un outil. */
    public static final String VOLEUR = "voleur";
    /** frappes magiques aleatoires. */
    public static final String NUIT = "nuit";
    /** soin de 1 % des PV max de la cible a chaque coup. */
    public static final String DIVINE = "divine";

    public static final List<String> ALL = List.of(FLAMME, GIVRE, FOUDRE, VIE, INFERNALE, VOLEUR, NUIT, DIVINE);

    private RuneTypes() {}

    /** Rune portee par un eclat, ou null si ce n'est pas un eclat runique. */
    public static String fromFragment(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (Map.Entry<String, DeferredItem<Item>> e : ModItems.FRAGMENTS.entrySet()) {
            if (stack.is(e.getValue().get())) return e.getKey();
        }
        return null;
    }

    public static boolean isFragment(ItemStack stack) {
        return fromFragment(stack) != null;
    }

    public static boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }

    public static boolean isWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem
                || item instanceof BowItem || item instanceof CrossbowItem || item instanceof MaceItem;
    }

    /** Pioche, pelle, houe, hache. */
    public static boolean isTool(ItemStack stack) {
        return stack.getItem() instanceof DiggerItem;
    }

    /** Peut etre pose dans la case equipement de l'etabli. */
    public static boolean isEquipment(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        return isArmor(stack) || isWeapon(stack) || isTool(stack);
    }

    /** Cette rune peut-elle etre gravee sur cet objet ? */
    public static boolean canEngrave(String rune, ItemStack stack) {
        if (!isEquipment(stack)) return false;
        return switch (rune) {
            case VIE -> isArmor(stack);
            case INFERNALE, NUIT, DIVINE -> isWeapon(stack);
            case VOLEUR -> isTool(stack);
            default -> isArmor(stack) || isWeapon(stack); // Flamme, Givre, Foudre
        };
    }

    /** Objet de ce mod (eclats, livres, etabli) : fabrication reservee aux forgerons. */
    public static boolean isRunesItem(ItemStack stack) {
        return !stack.isEmpty() && CitizenRunes.MOD_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }

    public static Component name(String runeId) {
        return Component.translatable("rune.citizenrunes." + runeId);
    }
}
