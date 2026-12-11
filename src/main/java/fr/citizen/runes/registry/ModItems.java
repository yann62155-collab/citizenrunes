package fr.citizen.runes.registry;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.item.RuneBookItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CitizenRunes.MOD_ID);

    public static final DeferredItem<BlockItem> RUNE_WORKBENCH =
            ITEMS.register("rune_workbench",
                    () -> new BlockItem(ModBlocks.RUNE_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredItem<Item> RUNE_BOOK =
            ITEMS.register("rune_book", () -> new RuneBookItem(new Item.Properties()));

    public static final DeferredItem<Item> RUNE_FRAGMENT =
            ITEMS.register("rune_fragment", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RUNE_BOOK_GIVRE =
            ITEMS.register("rune_book_givre", () -> new RuneBookItem(new Item.Properties(), "givre"));

    public static final DeferredItem<Item> RUNE_FRAGMENT_GIVRE =
            ITEMS.register("rune_fragment_givre", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RUNE_BOOK_FOUDRE =
            ITEMS.register("rune_book_foudre", () -> new RuneBookItem(new Item.Properties(), "foudre"));

    public static final DeferredItem<Item> RUNE_FRAGMENT_FOUDRE =
            ITEMS.register("rune_fragment_foudre", () -> new Item(new Item.Properties()));

    private ModItems() {}
}
