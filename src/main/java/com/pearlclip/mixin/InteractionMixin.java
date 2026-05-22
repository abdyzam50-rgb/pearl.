package com.pearlclip.mixin;

import com.pearlclip.ClipHistory;
import com.pearlclip.ClipResult;
import com.pearlclip.HumanNoise;
import com.pearlclip.PearlClipCalculator;
import com.pearlclip.PearlClipMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionMixin {

    private float pearlclip$savedYaw = 0f;
    private float pearlclip$savedPitch = 0f;
    private boolean pearlclip$didModify = false;

    @Inject(
        method = "interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
        at = @At("HEAD")
    )
    private void pearlclip$beforeInteract(PlayerEntity player, Hand hand,
            CallbackInfoReturnable<ActionResult> cir) {

        pearlclip$didModify = false;

        if (!PearlClipMod.isClipActive()) return;

        ItemStack stack = player.getStackInHand(hand);
        if (!(stack.getItem() instanceof EnderPearlItem)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ClipResult result = PearlClipCalculator.findClipTarget(client.player);
        if (result == null) return;

        pearlclip$savedYaw = player.getYaw();
        pearlclip$savedPitch = player.getPitch();

        float finalYaw = HumanNoise.applyYaw(result.yaw);
        float finalPitch = HumanNoise.applyPitch(result.pitch);

        player.setYaw(finalYaw);
        player.setPitch(finalPitch);

        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();
        if (networkHandler != null) {
            networkHandler.sendPacket(
                new PlayerMoveC2SPacket.LookAndOnGround(
                    finalYaw,
                    finalPitch,
                    player.isOnGround(),
                    player.horizontalCollision
                )
            );
        }

        ClipHistory.record(client.player.getPos(), result.wallThickness);
        pearlclip$didModify = true;
    }

    @Inject(
        method = "interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
        at = @At("RETURN")
    )
    private void pearlclip$afterInteract(PlayerEntity player, Hand hand,
            CallbackInfoReturnable<ActionResult> cir) {

        if (!pearlclip$didModify) return;
        player.setYaw(pearlclip$savedYaw);
        player.setPitch(pearlclip$savedPitch);
        pearlclip$didModify = false;
    }
}
