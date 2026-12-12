package fr.citizen.runes.gametest;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.core.ForgeronCheck;
import fr.citizen.runes.core.RuneKnowledge;
import fr.citizen.runes.core.RuneTypes;
import fr.citizen.runes.item.RunicEquipment;
import fr.citizen.runes.menu.RuneWorkbenchMenu;
import fr.citizen.runes.registry.ModBlocks;
import fr.citizen.runes.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Verifications automatiques (lancees par GitHub Actions : gradle runGameTestServer).
 * Non chargees en jeu normal : uniquement quand le namespace citizenrunes est active pour les GameTests.
 */
@GameTestHolder(CitizenRunes.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RuneGameTests {
    private static final Set<UUID> SMITHS = new HashSet<>();
    private static final BlockPos BENCH = new BlockPos(1, 1, 1);

    static {
        ForgeronCheck.testOverride = SMITHS::contains;
    }

    private RuneGameTests() {}

    private static ServerPlayer smith(GameTestHelper helper) {
        ServerPlayer player = survival(helper);
        SMITHS.add(player.getUUID());
        return player;
    }

    /** Joueur de test en survie, place a cote de l'etabli (le joueur fictif est cree en creatif). */
    @SuppressWarnings("removal")
    private static ServerPlayer survival(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos at = helper.absolutePos(BENCH.east());
        player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        return player;
    }

    private static RuneWorkbenchMenu openBench(GameTestHelper helper, ServerPlayer player) {
        helper.setBlock(BENCH, ModBlocks.RUNE_WORKBENCH.get());
        BlockPos abs = helper.absolutePos(BENCH);
        RuneWorkbenchMenu menu = new RuneWorkbenchMenu(1, player.getInventory(), new SimpleContainer(2),
                ContainerLevelAccess.create(helper.getLevel(), abs), abs);
        player.containerMenu = menu;
        return menu;
    }

    private static int count(ServerPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (ItemStack s : player.getInventory().items) if (s.is(item)) total += s.getCount();
        if (player.containerMenu instanceof RuneWorkbenchMenu menu) {
            for (int i = 0; i < 2; i++) if (menu.getSlot(i).getItem().is(item)) total += menu.getSlot(i).getItem().getCount();
        }
        return total;
    }

    // ---------- 1. interface ----------
    @GameTest(template = "empty")
    public static void menuOpensWithExpectedSlots(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneWorkbenchMenu menu = openBench(helper, player);
        helper.assertTrue(menu.slots.size() == 2 + 36, "L'etabli doit avoir 2 cases + l'inventaire");
        helper.assertTrue(menu.getSlot(0).mayPlace(new ItemStack(Items.IRON_SWORD)), "Une epee doit aller dans la case equipement");
        helper.assertTrue(menu.getSlot(0).mayPlace(new ItemStack(Items.DIAMOND_CHESTPLATE)), "Une armure doit aller dans la case equipement");
        helper.assertTrue(menu.getSlot(0).mayPlace(new ItemStack(Items.IRON_PICKAXE)), "Une pioche va dans la case equipement (Voleur)");
        helper.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(Items.STICK)), "Un baton est refuse");
        helper.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(Items.SHIELD)), "Un bouclier est refuse");
        helper.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(ModItems.RUNE_FRAGMENT.get())), "Un eclat est refuse en case equipement");
        helper.assertTrue(menu.getSlot(1).mayPlace(new ItemStack(ModItems.RUNE_FRAGMENT_GIVRE.get())), "Un eclat va dans la case eclat");
        helper.assertFalse(menu.getSlot(1).mayPlace(new ItemStack(Items.DIAMOND)), "Un diamant est refuse en case eclat");
        helper.assertTrue(menu.stillValid(player), "Le menu reste valide pres de l'etabli");
        helper.succeed();
    }

    // ---------- 2. gravure + consommation ----------
    @GameTest(template = "empty")
    public static void engravingConsumesExactlyOneFragment(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneKnowledge.learn(player, RuneTypes.FLAMME);
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT.get(), 3));

        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.SUCCESS, "La gravure doit reussir");
        ItemStack sword = menu.getSlot(0).getItem();
        helper.assertTrue(sword.is(Items.IRON_SWORD) && sword.getCount() == 1, "L'epee reste unique dans la case");
        helper.assertTrue(RunicEquipment.hasRune(sword, RuneTypes.FLAMME), "L'epee porte la rune Flamme");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 2, "Un seul eclat consomme");

        // meme rune une 2e fois : refus, aucun eclat consomme
        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.ALREADY_INSCRIBED, "Pas deux fois la meme rune");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 2, "Aucun eclat consomme sur un refus");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void multipleRunesOnSameItem(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneTypes.ALL.forEach(r -> RuneKnowledge.learn(player, r));
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.DIAMOND_CHESTPLATE));
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT_GIVRE.get()));
        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.SUCCESS, "Givre gravee");
        helper.assertTrue(menu.getSlot(1).getItem().isEmpty(), "Dernier eclat consomme, case vide");
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT_FOUDRE.get()));
        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.SUCCESS, "Foudre gravee");
        ItemStack chest = menu.getSlot(0).getItem();
        helper.assertTrue(RunicEquipment.hasRune(chest, RuneTypes.GIVRE) && RunicEquipment.hasRune(chest, RuneTypes.FOUDRE), "Deux runes sur l'armure");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void unknownRuneIsRefusedWithoutLoss(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT_FOUDRE.get()));
        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.UNKNOWN_RUNE, "Rune non apprise refusee");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "Eclat intact");
        helper.assertFalse(RunicEquipment.hasRune(menu.getSlot(0).getItem(), RuneTypes.FOUDRE), "Epee non gravee");
        helper.succeed();
    }

    // ---------- 4. CitizenMetiers : forgeron uniquement ----------
    @GameTest(template = "empty")
    public static void nonSmithCannotEngraveOrLearn(GameTestHelper helper) {
        ServerPlayer player = survival(helper); // pas forgeron
        RuneKnowledge.learn(player, RuneTypes.FLAMME);
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT.get()));
        helper.assertTrue(menu.engrave(player) == RuneWorkbenchMenu.Result.NOT_SMITH, "Un non-forgeron ne grave pas");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "Eclat intact");

        ServerPlayer reader = survival(helper);
        ItemStack book = new ItemStack(ModItems.RUNE_BOOK_GIVRE.get());
        reader.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, book);
        book.getItem().use(helper.getLevel(), reader, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertFalse(RuneKnowledge.knows(reader, RuneTypes.GIVRE), "Un non-forgeron n'apprend pas");
        helper.assertTrue(reader.getMainHandItem().getCount() == 1, "Le livre n'est pas consomme");

        // logique de lecture de l'API CitizenMetiers (Jobs.of -> Set<String>)
        helper.assertTrue(ForgeronCheck.allows(Set.of("forgeron")), "forgeron accepte");
        helper.assertTrue(ForgeronCheck.allows(Set.of("menuisier", "Forgeron")), "forgeron parmi d'autres metiers");
        helper.assertFalse(ForgeronCheck.allows(Set.of("menuisier")), "menuisier refuse");
        helper.assertFalse(ForgeronCheck.allows(Set.of()), "sans entreprise refuse");
        helper.assertFalse(ForgeronCheck.allows(null), "Citizen Economy absent : refuse");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void smithLearnsFromBook(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        ItemStack book = new ItemStack(ModItems.RUNE_BOOK_GIVRE.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, book);
        book.getItem().use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        helper.assertTrue(RuneKnowledge.knows(player, RuneTypes.GIVRE), "Le forgeron apprend Givre");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Le livre est consomme");
        helper.succeed();
    }

    // ---------- 3. conservation apres reconnexion / mort ----------
    @GameTest(template = "empty")
    public static void knowledgeSurvivesReconnectAndDeath(GameTestHelper helper) {
        ServerPlayer original = smith(helper);
        RuneKnowledge.learn(original, RuneTypes.FLAMME);
        RuneKnowledge.learn(original, RuneTypes.FOUDRE);

        // reconnexion : sauvegarde du joueur (playerdata) puis rechargement dans un nouveau joueur
        CompoundTag saved = new CompoundTag();
        original.saveWithoutId(saved);
        saved.remove("UUID"); // garde l'identite du joueur de test deja dans le monde
        ServerPlayer reloaded = survival(helper);
        reloaded.load(saved);
        helper.assertTrue(RuneKnowledge.known(reloaded).containsAll(List.of(RuneTypes.FLAMME, RuneTypes.FOUDRE)),
                "Runes conservees apres reconnexion");

        // mort puis reapparition
        ServerPlayer respawned = survival(helper);
        respawned.restoreFrom(original, false);
        NeoForge.EVENT_BUS.post(new PlayerEvent.Clone(respawned, original, true));
        helper.assertTrue(RuneKnowledge.knows(respawned, RuneTypes.FOUDRE), "Runes conservees apres la mort");

        // runes gravees sur l'objet : conservees par la sauvegarde de l'objet
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        RunicEquipment.applyRune(sword, RuneTypes.GIVRE);
        ItemStack copy = ItemStack.parseOptional(helper.getLevel().registryAccess(),
                (CompoundTag) sword.save(helper.getLevel().registryAccess()));
        helper.assertTrue(RunicEquipment.hasRune(copy, RuneTypes.GIVRE), "Rune de l'objet conservee a la sauvegarde");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void legacyKnowledgeIsMigrated(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        CompoundTag legacy = new CompoundTag();
        legacy.putBoolean(RuneTypes.GIVRE, true);
        player.getPersistentData().put(RuneKnowledge.LEGACY_TAG, legacy);
        RuneKnowledge.migrateLegacy(player);
        helper.assertTrue(RuneKnowledge.knows(player, RuneTypes.GIVRE), "Ancienne rune recuperee");
        helper.assertFalse(player.getPersistentData().contains(RuneKnowledge.LEGACY_TAG), "Ancien stockage nettoye");
        helper.succeed();
    }

    // ---------- 5. ni duplication ni perte ----------
    @GameTest(template = "empty")
    public static void closingMenuReturnsEverything(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        player.getInventory().add(new ItemStack(Items.IRON_SWORD));
        player.getInventory().add(new ItemStack(ModItems.RUNE_FRAGMENT.get(), 5));
        RuneWorkbenchMenu menu = openBench(helper, player);

        // maj+clic depuis l'inventaire vers les cases de l'etabli
        for (int i = 2; i < menu.slots.size(); i++) {
            if (menu.getSlot(i).hasItem()) menu.clicked(i, 0, ClickType.QUICK_MOVE, player);
        }
        helper.assertTrue(menu.getSlot(0).getItem().is(Items.IRON_SWORD), "Epee placee par maj+clic");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 5, "Eclats places par maj+clic");
        helper.assertTrue(count(player, Items.IRON_SWORD) == 1 && count(player, ModItems.RUNE_FRAGMENT.get()) == 5, "Aucune copie au deplacement");

        // maj+clic retour vers l'inventaire
        menu.clicked(1, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(menu.getSlot(1).getItem().isEmpty(), "Eclats retires");
        helper.assertTrue(count(player, ModItems.RUNE_FRAGMENT.get()) == 5, "Aucune copie au retour");

        // fermeture avec une epee dans l'etabli : rendue a l'inventaire
        menu.removed(player);
        player.containerMenu = player.inventoryMenu;
        helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "Etabli vide apres fermeture");
        int swords = 0;
        for (ItemStack s : player.getInventory().items) if (s.is(Items.IRON_SWORD)) swords += s.getCount();
        helper.assertTrue(swords == 1, "Epee rendue une seule fois");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void closingWithFullInventoryDropsInsteadOfLosing(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.NETHERITE_SWORD));
        for (int i = 0; i < player.getInventory().items.size(); i++) player.getInventory().items.set(i, new ItemStack(Items.DIRT, 64));
        menu.removed(player);
        helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "Etabli vide");
        // l'epee doit etre au sol (entite objet) a cote du joueur
        boolean dropped = !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                player.getBoundingBox().inflate(4), e -> e.getItem().is(Items.NETHERITE_SWORD)).isEmpty();
        helper.assertTrue(dropped, "Epee posee au sol si l'inventaire est plein");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void engravingDoesNotDuplicateEquipment(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneTypes.ALL.forEach(r -> RuneKnowledge.learn(player, r));
        RuneWorkbenchMenu menu = openBench(helper, player);
        menu.getSlot(0).set(new ItemStack(Items.BOW));
        menu.getSlot(1).set(new ItemStack(ModItems.RUNE_FRAGMENT.get(), 4));
        for (int i = 0; i < 4; i++) menu.engrave(player); // 1 succes puis 3 refus
        helper.assertTrue(menu.getSlot(0).getItem().getCount() == 1, "Toujours un seul arc");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 3, "Un seul eclat consomme au total");
        menu.removed(player);
        helper.assertTrue(count(player, Items.BOW) == 1 && count(player, ModItems.RUNE_FRAGMENT.get()) == 3, "Tout rendu, rien de plus");
        helper.succeed();
    }

    // ---------- nouvelles runes ----------
    private static ItemStack engraved(net.minecraft.world.item.Item item, String rune) {
        ItemStack stack = new ItemStack(item);
        RunicEquipment.applyRune(stack, rune);
        return stack;
    }

    @GameTest(template = "empty")
    public static void runesOnlyGoOnTheRightEquipment(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        RuneTypes.ALL.forEach(r -> RuneKnowledge.learn(player, r));
        RuneWorkbenchMenu menu = openBench(helper, player);

        Object[][] cases = {
                {Items.IRON_PICKAXE, ModItems.RUNE_FRAGMENT_INFERNALE.get(), RuneWorkbenchMenu.Result.WRONG_EQUIPMENT},
                {Items.IRON_SWORD, ModItems.RUNE_FRAGMENT_VIE.get(), RuneWorkbenchMenu.Result.WRONG_EQUIPMENT},
                {Items.IRON_CHESTPLATE, ModItems.RUNE_FRAGMENT_VOLEUR.get(), RuneWorkbenchMenu.Result.WRONG_EQUIPMENT},
                {Items.IRON_PICKAXE, ModItems.RUNE_FRAGMENT.get(), RuneWorkbenchMenu.Result.WRONG_EQUIPMENT},
                {Items.IRON_PICKAXE, ModItems.RUNE_FRAGMENT_VOLEUR.get(), RuneWorkbenchMenu.Result.SUCCESS},
                {Items.IRON_CHESTPLATE, ModItems.RUNE_FRAGMENT_VIE.get(), RuneWorkbenchMenu.Result.SUCCESS},
                {Items.BOW, ModItems.RUNE_FRAGMENT_INFERNALE.get(), RuneWorkbenchMenu.Result.SUCCESS},
                {Items.IRON_SWORD, ModItems.RUNE_FRAGMENT_NUIT.get(), RuneWorkbenchMenu.Result.SUCCESS},
                {Items.IRON_AXE, ModItems.RUNE_FRAGMENT_DIVINE.get(), RuneWorkbenchMenu.Result.SUCCESS},
        };
        for (Object[] c : cases) {
            menu.getSlot(0).set(new ItemStack((net.minecraft.world.item.Item) c[0]));
            menu.getSlot(1).set(new ItemStack((net.minecraft.world.item.Item) c[1]));
            RuneWorkbenchMenu.Result r = menu.engrave(player);
            helper.assertTrue(r == c[2], c[1] + " sur " + c[0] + " : attendu " + c[2] + ", obtenu " + r);
            boolean consumed = menu.getSlot(1).getItem().isEmpty();
            helper.assertTrue(consumed == (c[2] == RuneWorkbenchMenu.Result.SUCCESS), "Eclat consomme seulement en cas de succes");
            menu.getSlot(0).set(ItemStack.EMPTY);
            menu.getSlot(1).set(ItemStack.EMPTY);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vieAddsMaxHealthOnArmor(GameTestHelper helper) {
        ItemStack chest = engraved(Items.IRON_CHESTPLATE, RuneTypes.VIE);
        double[] bonus = {0};
        chest.forEachModifier(net.minecraft.world.entity.EquipmentSlot.CHEST, (attr, mod) -> {
            if (attr.value() == net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()) bonus[0] += mod.amount();
        });
        helper.assertTrue(bonus[0] == fr.citizen.runes.event.RuneGameplayEvents.VIE_HEALTH_PER_PIECE,
                "Plastron de Vie : +" + fr.citizen.runes.event.RuneGameplayEvents.VIE_HEALTH_PER_PIECE + " PV max (obtenu " + bonus[0] + ")");
        double[] none = {0};
        new ItemStack(Items.IRON_CHESTPLATE).forEachModifier(net.minecraft.world.entity.EquipmentSlot.CHEST, (attr, mod) -> {
            if (attr.value() == net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()) none[0] += mod.amount();
        });
        helper.assertTrue(none[0] == 0, "Plastron normal : aucun bonus de vie");
        helper.succeed();
    }

    private static net.minecraft.world.entity.animal.IronGolem golem(GameTestHelper helper, BlockPos pos) {
        net.minecraft.world.entity.animal.IronGolem golem = helper.spawn(net.minecraft.world.entity.EntityType.IRON_GOLEM, pos);
        golem.setNoAi(true);
        return golem;
    }

    @GameTest(template = "empty")
    public static void infernaleMultipliesDamageByFour(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, engraved(Items.IRON_SWORD, RuneTypes.INFERNALE));
        var target = golem(helper, new BlockPos(0, 1, 0));
        float before = target.getHealth();
        target.hurt(player.damageSources().playerAttack(player), 5.0F);
        float dealt = before - target.getHealth();
        helper.assertTrue(Math.abs(dealt - 20.0F) < 0.01F, "5 degats x4 = 20 (obtenu " + dealt + ")");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void divineHealsOnePercentOfTargetMaxHealth(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, engraved(Items.IRON_SWORD, RuneTypes.DIVINE));
        player.setHealth(10.0F);
        var target = golem(helper, new BlockPos(2, 1, 0));
        target.hurt(player.damageSources().playerAttack(player), 2.0F);
        float expected = 10.0F + target.getMaxHealth() * 0.01F;
        helper.assertTrue(Math.abs(player.getHealth() - expected) < 0.01F, "Soin de 1 % de 100 PV = 1 (obtenu " + player.getHealth() + ")");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void nuitStrikesSometimes(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, engraved(Items.IRON_SWORD, RuneTypes.NUIT));
        int magic = 0;
        for (int i = 0; i < 40; i++) {
            var target = golem(helper, new BlockPos(i % 3, 1, 2));
            float before = target.getHealth();
            target.hurt(player.damageSources().playerAttack(player), 1.0F);
            float dealt = before - target.getHealth();
            if (dealt > 1.5F) magic++;
            target.discard();
        }
        helper.assertTrue(magic > 0 && magic < 40, "Frappes magiques occasionnelles (" + magic + "/40)");
        helper.succeed();
    }

    private static int droppedCount(GameTestHelper helper, BlockPos rel, net.minecraft.world.item.Item item) {
        BlockPos abs = helper.absolutePos(rel);
        int total = 0;
        for (var e : helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(abs).inflate(1.5), e -> e.getItem().is(item))) {
            total += e.getItem().getCount();
        }
        return total;
    }

    @GameTest(template = "empty")
    public static void voleurMultipliesOreLootOnly(GameTestHelper helper) {
        ServerPlayer player = smith(helper);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, engraved(Items.IRON_PICKAXE, RuneTypes.VOLEUR));
        BlockPos ore = new BlockPos(0, 1, 2);
        helper.setBlock(ore, net.minecraft.world.level.block.Blocks.IRON_ORE);
        player.gameMode.destroyBlock(helper.absolutePos(ore));
        int raw = droppedCount(helper, ore, Items.RAW_IRON);
        helper.assertTrue(raw == 4, "Minerai de fer : 1 fer brut x4 = 4 (obtenu " + raw + ")");

        // bloc fabricable : pas de multiplication (sinon duplication infinie)
        BlockPos glow = new BlockPos(2, 1, 2);
        helper.setBlock(glow, net.minecraft.world.level.block.Blocks.GLOWSTONE);
        player.gameMode.destroyBlock(helper.absolutePos(glow));
        int dust = droppedCount(helper, glow, Items.GLOWSTONE_DUST);
        helper.assertTrue(dust >= 2 && dust <= 4, "Glowstone non multipliee (obtenu " + dust + ")");
        helper.succeed();
    }
}
