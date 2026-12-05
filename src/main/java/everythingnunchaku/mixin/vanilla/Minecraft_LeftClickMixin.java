package everythingnunchaku.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import everythingnunchaku.handlers.AimTracker;
import everythingnunchaku.handlers.ForgeConfigHandler;
import everythingnunchaku.handlers.ForgeConfigProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class Minecraft_LeftClickMixin {

    @Shadow public WorldClient world;
    @Shadow public EntityPlayerSP player;

    // Used to pass the result of a single click -> continued click
    @Unique
    private boolean everythingNunchaku$whiffBlock = false;

    @Inject(
            method = "clickMouse",
            at = @At("HEAD")
    )
    private void everythingNunchaku_vanillaMinecraft_clickMouseResetWhiff(CallbackInfo ci){
        this.everythingNunchaku$whiffBlock = false;
    }

    @Inject(
            method = "clickMouse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;clickBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z"),
            cancellable = true
    )
    private void everythingNunchaku_vanillaMinecraft_clickMouseSingleClickBreakOverride(CallbackInfo ci, @Local(name = "blockpos") BlockPos blockpos){
        ItemStack itemStack = this.player.getHeldItemMainhand();
        IBlockState blockState = this.world.getBlockState(blockpos);

        // If double click enabled, need to step handling else it will freeze
        boolean singleClickOverride = ForgeConfigHandler.aimTrack.doubleClickOverride && AimTracker.getPosDoubleClicked(blockpos);

        if(!singleClickOverride) {
            singleClickOverride = ForgeConfigHandler.aimTrack.sneakOverride && this.player.isSneaking();
        }

        if(!singleClickOverride) {
            singleClickOverride = ForgeConfigHandler.aimTrack.enableWhiffProtection
                    && everythingNunchaku$simpleDenyBreakCheck(itemStack, blockState)
                    && blockState.getBlockHardness(this.world, blockpos) != 0;
        }

        this.everythingNunchaku$whiffBlock = !singleClickOverride && ForgeConfigProvider.isClientNunchaku(itemStack.getItem());

        if(this.everythingNunchaku$whiffBlock)
            ci.cancel();
    }

    @Inject(
            method = "clickMouse",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;swingArm(Lnet/minecraft/util/EnumHand;)V"),
            cancellable = true
    )
    private void everythingNunchaku_vanillaMinecraft_clickMouseSingleClickNoSwing(CallbackInfo ci){
        if(this.everythingNunchaku$whiffBlock)
            ci.cancel();
    }

    @ModifyExpressionValue(
            method = "sendClickBlockToController",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;isAirBlock(Lnet/minecraft/util/math/BlockPos;)Z")
    )
    private boolean everythingNunchaku_vanillaMinecraft_sendClickBlockToControllerContinuedClickBreakOverride(boolean isAirBlock){
        if(isAirBlock) return true;
        if(!everythingNunchaku$whiffBlock) return false;

        boolean continuedClickBreakOverride = (ForgeConfigHandler.aimTrack.sneakOverride && this.player.isSneaking())
                || (ForgeConfigHandler.aimTrack.stillAimOverride && AimTracker.isMouseStill());
        return !continuedClickBreakOverride;
    }

    @Unique
    private static boolean everythingNunchaku$simpleDenyBreakCheck(ItemStack itemStack, IBlockState blockState) {
        return !itemStack.canHarvestBlock(blockState)
                && itemStack.getDestroySpeed(blockState) <= 1.0F
                && !blockState.getBlock().hasTileEntity(blockState)
                && everythingNunchaku$isToolEffectiveBeforeHarvest(itemStack, blockState);
    }

    // From SME Smelter
    @Unique
    private static boolean everythingNunchaku$isToolEffectiveBeforeHarvest(ItemStack tool, IBlockState state) {
        for (String type : tool.getItem().getToolClasses(tool)) {
            if (state.getBlock().isToolEffective(type, state))
                return true;
        }
        return false;
    }
}
