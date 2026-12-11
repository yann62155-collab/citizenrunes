package fr.citizen.runes.item;

import fr.citizen.runes.core.ForgeronCheck;
import fr.citizen.runes.core.RuneKnowledge;
import fr.citizen.runes.core.RuneTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** Un livre de rune apprend definitivement une rune a un forgeron, puis est consomme. */
public final class RuneBookItem extends Item {
    private final String defaultRuneId;

    public RuneBookItem(Properties properties) { this(properties, RuneTypes.FLAMME); }

    public RuneBookItem(Properties properties, String defaultRuneId) {
        super(properties.stacksTo(1));
        this.defaultRuneId = defaultRuneId;
    }

    public String runeOf(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains("RuneId") && !tag.getString("RuneId").isBlank()) return tag.getString("RuneId");
        }
        return defaultRuneId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.pass(stack);

        if (!ForgeronCheck.isForgeron(serverPlayer)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.need_smith"), true);
            return InteractionResultHolder.fail(stack);
        }

        String runeId = runeOf(stack);
        if (!RuneKnowledge.learn(serverPlayer, runeId)) {
            serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.already_known"), true);
            return InteractionResultHolder.fail(stack);
        }
        serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.rune_learned", RuneTypes.name(runeId)), true);
        if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.success(stack);
    }
}
