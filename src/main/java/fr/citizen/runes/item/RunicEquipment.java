package fr.citizen.runes.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Shared persistent rune data stored directly on equipment stacks. */
public final class RunicEquipment {
    public static final String RUNES_TAG = "CitizenRunes";

    private RunicEquipment() {}

    public static boolean hasRune(ItemStack stack, String runeId) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(RUNES_TAG) && tag.getCompound(RUNES_TAG).getBoolean(runeId);
    }

    public static boolean applyRune(ItemStack stack, String runeId) {
        if (stack.isEmpty() || hasRune(stack, runeId)) return false;
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag runes = root.getCompound(RUNES_TAG);
        runes.putBoolean(runeId, true);
        root.put(RUNES_TAG, runes);
        return true;
    }
}
