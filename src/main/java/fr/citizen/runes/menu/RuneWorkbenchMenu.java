package fr.citizen.runes.menu;

import fr.citizen.runes.core.ForgeronCheck;
import fr.citizen.runes.core.RuneKnowledge;
import fr.citizen.runes.core.RuneTypes;
import fr.citizen.runes.item.RunicEquipment;
import fr.citizen.runes.registry.ModBlocks;
import fr.citizen.runes.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Etabli runique : case equipement (arme/armure/outil) + case eclat, bouton GRAVER.
 * Tout se decide cote serveur ; les objets poses sont rendus a la fermeture (ou au sol si l'inventaire est plein,
 * si le joueur est mort ou deconnecte), comme l'etabli vanilla.
 */
public final class RuneWorkbenchMenu extends AbstractContainerMenu {
    public static final int BUTTON_ENGRAVE = 0;
    public static final int SLOT_EQUIPMENT = 0;
    public static final int SLOT_FRAGMENT = 1;
    private static final int INV_START = 2;
    private static final int HOTBAR_START = INV_START + 27;
    private static final int INV_END = HOTBAR_START + 9;

    private final Container inputs;
    private final ContainerLevelAccess access;
    private final BlockPos blockPos;

    /** Constructeur client (ouvert par le paquet du serveur). */
    public RuneWorkbenchMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, new SimpleContainer(2), ContainerLevelAccess.NULL, data.readBlockPos());
    }

    public RuneWorkbenchMenu(int id, Inventory inventory, Container inputs, ContainerLevelAccess access, BlockPos pos) {
        super(ModMenus.RUNE_WORKBENCH.get(), id);
        checkContainerSize(inputs, 2);
        this.inputs = inputs;
        this.access = access;
        this.blockPos = pos;

        this.addSlot(new Slot(inputs, SLOT_EQUIPMENT, 44, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return RuneTypes.isEquipment(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        this.addSlot(new Slot(inputs, SLOT_FRAGMENT, 80, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return RuneTypes.isFragment(stack); }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    public BlockPos getBlockPos() { return blockPos; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_ENGRAVE || !(player instanceof ServerPlayer serverPlayer)) return false;
        engrave(serverPlayer);
        return true;
    }

    /** Resultat d'une tentative de gravure (utilise aussi par les GameTests). */
    public enum Result { SUCCESS, NOT_SMITH, MISSING_ITEMS, WRONG_EQUIPMENT, UNKNOWN_RUNE, ALREADY_INSCRIBED }

    public Result engrave(ServerPlayer player) {
        Result result = tryEngrave(player);
        switch (result) {
            case NOT_SMITH -> player.displayClientMessage(Component.translatable("message.citizenrunes.workbench_need_smith"), true);
            case MISSING_ITEMS -> player.displayClientMessage(Component.translatable("message.citizenrunes.forge_missing_items"), true);
            case WRONG_EQUIPMENT -> player.displayClientMessage(Component.translatable("message.citizenrunes.forge_wrong_equipment"), true);
            case UNKNOWN_RUNE -> player.displayClientMessage(Component.translatable("message.citizenrunes.forge_unknown_rune"), true);
            case ALREADY_INSCRIBED -> player.displayClientMessage(Component.translatable("message.citizenrunes.forge_already_inscribed"), true);
            case SUCCESS -> { }
        }
        return result;
    }

    private Result tryEngrave(ServerPlayer player) {
        if (!ForgeronCheck.isForgeron(player)) return Result.NOT_SMITH;
        ItemStack equipment = inputs.getItem(SLOT_EQUIPMENT);
        ItemStack fragment = inputs.getItem(SLOT_FRAGMENT);
        String rune = RuneTypes.fromFragment(fragment);
        if (!RuneTypes.isEquipment(equipment) || equipment.getCount() != 1 || rune == null) return Result.MISSING_ITEMS;
        if (!RuneTypes.canEngrave(rune, equipment)) return Result.WRONG_EQUIPMENT;
        if (!RuneKnowledge.knows(player, rune)) return Result.UNKNOWN_RUNE;
        if (!RunicEquipment.applyRune(equipment, rune)) return Result.ALREADY_INSCRIBED;

        // un seul eclat consomme par gravure, jamais avant que la rune soit posee
        fragment.shrink(1);
        if (fragment.isEmpty()) inputs.setItem(SLOT_FRAGMENT, ItemStack.EMPTY);
        inputs.setChanged();
        broadcastChanges();
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
        player.displayClientMessage(Component.translatable("message.citizenrunes.forge_success", RuneTypes.name(rune)), true);
        return Result.SUCCESS;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player, ModBlocks.RUNE_WORKBENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < INV_START) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
        } else if (RuneTypes.isFragment(stack)) {
            if (!moveItemStackTo(stack, SLOT_FRAGMENT, SLOT_FRAGMENT + 1, false)) return ItemStack.EMPTY;
        } else if (RuneTypes.isEquipment(stack) && !this.slots.get(SLOT_EQUIPMENT).hasItem()) {
            if (!moveItemStackTo(stack, SLOT_EQUIPMENT, SLOT_EQUIPMENT + 1, false)) return ItemStack.EMPTY;
        } else if (index < HOTBAR_START) {
            if (!moveItemStackTo(stack, HOTBAR_START, INV_END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, INV_START, HOTBAR_START, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // rend les objets poses (au sol si mort, deconnecte ou inventaire plein) : aucune perte, aucune copie
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputs));
    }
}
