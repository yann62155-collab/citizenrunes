package fr.citizen.runes.registry;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.item.RuneBookItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CitizenRunes.MOD_ID);

    /** rune -> eclat / livre, dans l'ordre d'enregistrement. */
    public static final Map<String, DeferredItem<Item>> FRAGMENTS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<Item>> BOOKS = new LinkedHashMap<>();

    public static final DeferredItem<BlockItem> RUNE_WORKBENCH =
            ITEMS.register("rune_workbench",
                    () -> new BlockItem(ModBlocks.RUNE_WORKBENCH.get(), new Item.Properties()));

    // identifiants historiques de la rune Flamme conserves (objets deja en jeu)
    public static final DeferredItem<Item> RUNE_BOOK = book("flamme", "rune_book");
    public static final DeferredItem<Item> RUNE_FRAGMENT = fragment("flamme", "rune_fragment");
    public static final DeferredItem<Item> RUNE_BOOK_GIVRE = book("givre", "rune_book_givre");
    public static final DeferredItem<Item> RUNE_FRAGMENT_GIVRE = fragment("givre", "rune_fragment_givre");
    public static final DeferredItem<Item> RUNE_BOOK_FOUDRE = book("foudre", "rune_book_foudre");
    public static final DeferredItem<Item> RUNE_FRAGMENT_FOUDRE = fragment("foudre", "rune_fragment_foudre");

    public static final DeferredItem<Item> RUNE_BOOK_VIE = book("vie", "rune_book_vie");
    public static final DeferredItem<Item> RUNE_FRAGMENT_VIE = fragment("vie", "rune_fragment_vie");
    public static final DeferredItem<Item> RUNE_BOOK_INFERNALE = book("infernale", "rune_book_infernale");
    public static final DeferredItem<Item> RUNE_FRAGMENT_INFERNALE = fragment("infernale", "rune_fragment_infernale");
    public static final DeferredItem<Item> RUNE_BOOK_VOLEUR = book("voleur", "rune_book_voleur");
    public static final DeferredItem<Item> RUNE_FRAGMENT_VOLEUR = fragment("voleur", "rune_fragment_voleur");
    public static final DeferredItem<Item> RUNE_BOOK_NUIT = book("nuit", "rune_book_nuit");
    public static final DeferredItem<Item> RUNE_FRAGMENT_NUIT = fragment("nuit", "rune_fragment_nuit");
    public static final DeferredItem<Item> RUNE_BOOK_DIVINE = book("divine", "rune_book_divine");
    public static final DeferredItem<Item> RUNE_FRAGMENT_DIVINE = fragment("divine", "rune_fragment_divine");

    private static DeferredItem<Item> fragment(String rune, String id) {
        DeferredItem<Item> item = ITEMS.register(id, () -> new Item(new Item.Properties()));
        FRAGMENTS.put(rune, item);
        return item;
    }

    private static DeferredItem<Item> book(String rune, String id) {
        DeferredItem<Item> item = ITEMS.register(id, () -> new RuneBookItem(new Item.Properties(), rune));
        BOOKS.put(rune, item);
        return item;
    }

    private ModItems() {}
}
