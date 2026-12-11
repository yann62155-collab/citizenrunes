package fr.citizen.runes.mixin;

import fr.citizen.runes.core.ForgeronCheck;
import fr.citizen.runes.core.RuneTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Seuls les forgerons peuvent retirer un objet CitizenRunes (eclat, livre, etabli) de la case resultat
 * d'un etabli : clic, maj+clic, touche numerique et touche Q passent tous par mayPickup.
 */
@Mixin(Slot.class)
public abstract class SlotMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void citizenrunes$mayPickup(Player player, CallbackInfoReturnable<Boolean> cir) {
        Slot self = (Slot) (Object) this;
        if (!(self instanceof ResultSlot) || !(player instanceof ServerPlayer serverPlayer)) return;
        if (!RuneTypes.isRunesItem(self.getItem())) return;
        if (ForgeronCheck.isForgeron(serverPlayer)) return;
        serverPlayer.displayClientMessage(Component.translatable("message.citizenrunes.craft_need_smith"), true);
        cir.setReturnValue(false);
    }
}
