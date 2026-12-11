package fr.citizen.runes.block;

import fr.citizen.runes.core.ForgeronCheck;
import fr.citizen.runes.menu.RuneWorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class RuneWorkbenchBlock extends Block {
    public RuneWorkbenchBlock(Properties properties) { super(properties); }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) ->
                new RuneWorkbenchMenu(id, inventory, new SimpleContainer(2),
                        ContainerLevelAccess.create(level, pos), pos),
                Component.translatable("container.citizenrunes.rune_workbench"));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (!ForgeronCheck.isForgeron(serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.workbench_need_smith"), true);
                return InteractionResult.CONSUME;
            }
            serverPlayer.openMenu(getMenuProvider(state, level, pos), buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
