package fr.citizen.runes.menu;

import fr.citizen.runes.registry.ModBlocks;
import fr.citizen.runes.registry.ModItems;
import fr.citizen.runes.item.RunicEquipment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public final class RuneWorkbenchMenu extends AbstractContainerMenu {
    private final Container inputs;
    private final ContainerLevelAccess access;
    private final BlockPos blockPos;

    public RuneWorkbenchMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, new SimpleContainer(2), ContainerLevelAccess.NULL, data.readBlockPos());
    }

    public RuneWorkbenchMenu(int id, Inventory inventory, Container inputs, ContainerLevelAccess access, BlockPos pos) {
        super(fr.citizen.runes.registry.ModMenus.RUNE_WORKBENCH.get(), id);
        checkContainerSize(inputs, 2);
        this.inputs = inputs;
        this.access = access;
        this.blockPos = pos;

        this.addSlot(new Slot(inputs, 0, 44, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return isCombatEquipment(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        this.addSlot(new Slot(inputs, 1, 80, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return isRuneFragment(stack); }
            @Override public int getMaxStackSize() { return 1; }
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

    private static boolean isCombatEquipment(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return false;
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof MaceItem;
    }

    private static boolean isRuneFragment(ItemStack stack) {
        return stack.is(ModItems.RUNE_FRAGMENT.get())
                || stack.is(ModItems.RUNE_FRAGMENT_GIVRE.get())
                || stack.is(ModItems.RUNE_FRAGMENT_FOUDRE.get());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != 0 || !(player instanceof ServerPlayer serverPlayer)) return false;
        if (!isForgeron(serverPlayer)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.need_smith"), true);
            return true;
        }

        ItemStack equipment = inputs.getItem(0);
        ItemStack fragment = inputs.getItem(1);
        if (!isCombatEquipment(equipment) || !isRuneFragment(fragment)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.forge_missing_items"), true);
            return true;
        }

        String rune = fragment.is(ModItems.RUNE_FRAGMENT.get()) ? "flamme"
                : fragment.is(ModItems.RUNE_FRAGMENT_GIVRE.get()) ? "givre" : "foudre";
        if (!serverPlayer.getPersistentData().getCompound("CitizenRunesKnown").getBoolean(rune)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.forge_unknown_rune"), true);
            return true;
        }
        if (!RunicEquipment.applyRune(equipment, rune)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.forge_already_inscribed"), true);
            return true;
        }

        fragment.shrink(1);
        inputs.setChanged();
        serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.forge_success", rune), true);
        return true;
    }

    private static boolean isForgeron(ServerPlayer player) {
        try {
            Class<?> jobs = Class.forName("fr.citizen.metiers.Jobs");
            Object result = jobs.getMethod("of", java.util.UUID.class).invoke(null, player.getUUID());
            if (!(result instanceof java.util.Set<?> jobSet)) return false;
            return jobSet.stream().anyMatch(job -> "forgeron".equalsIgnoreCase(String.valueOf(job)));
        } catch (ClassNotFoundException absent) {
            return true;
        } catch (Throwable error) {
            fr.citizen.runes.CitizenRunes.LOGGER.warn("Impossible de vérifier le métier du graveur runique", error);
            return false;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player, ModBlocks.RUNE_WORKBENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // Shift-click is intentionally disabled until each input path has dedicated
        // server-side routing; normal slot clicks remain fully supported.
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            for (int i = 0; i < inputs.getContainerSize(); i++) {
                ItemStack stack = inputs.removeItemNoUpdate(i);
                if (!stack.isEmpty() && !player.getInventory().add(stack)) player.drop(stack, false);
            }
        }
    }
}
