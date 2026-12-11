package fr.citizen.runes.registry;

import fr.citizen.runes.CitizenRunes;
import fr.citizen.runes.block.RuneWorkbenchBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;


public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(CitizenRunes.MOD_ID);

    public static final DeferredBlock<RuneWorkbenchBlock> RUNE_WORKBENCH = BLOCKS.register(
            "rune_workbench",
            () -> new RuneWorkbenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SMITHING_TABLE))
    );

    private ModBlocks() {}
}
