package fr.citizen.runes.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Shared persistent rune data stored directly on equipment stacks. */
public final class RunicEquipment {
    public static final String RUNES_TAG = "CitizenRunes";

    private RunicEquipment() {}

    public static boolean hasRune(ItemStack stack, String runeId) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return false;
        CompoundTag root = customData.copyTag();
        return root.contains(RUNES_TAG) && root.getCompound(RUNES_TAG).getBoolean(runeId);
    }

    /**
     * Adds a rune to an item and enables the vanilla enchantment glint so that
     * runic equipment can be distinguished in inventories without a resource pack.
     */
    public static boolean applyRune(ItemStack stack, String runeId) {
        if (stack.isEmpty() || hasRune(stack, runeId)) return false;
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag root = existing == null ? new CompoundTag() : existing.copyTag();
        CompoundTag runes = root.getCompound(RUNES_TAG);
        runes.putBoolean(runeId, true);
        root.put(RUNES_TAG, runes);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return true;
    }
}
