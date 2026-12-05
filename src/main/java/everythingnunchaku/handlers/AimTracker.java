package everythingnunchaku.handlers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

// What I would consider client cheating, but I've already let the userbase make me tweak the original request further
public class AimTracker {

    private static int clientTick = 0;
    private static int stillTicks = 0;
    private static int lastLeftClickTick = Integer.MIN_VALUE;
    private static BlockPos lastLeftClickPos = null;

    private static float lastYaw = 0F;
    private static float lastPitch = 0F;
    private static boolean haveLastRotation = false;


    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        clientTick++;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || player.isSpectator() || mc.currentScreen != null) {
            stillTicks = 0;
            lastLeftClickPos = null;
            haveLastRotation = false;
            return;
        }

        float yaw = player.rotationYaw;
        float pitch = player.rotationPitch;
        if (haveLastRotation) {
            float deltaX = yaw - lastYaw;
            float deltaY = pitch - lastPitch;
            float distance = (float) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
            if (distance > ForgeConfigHandler.aimTrack.stillAimAngle) {
                stillTicks = 0;
            }
            else {
                stillTicks++;
            }
        }
        lastYaw = yaw;
        lastPitch = pitch;
        haveLastRotation = true;
    }

    // Double click check, must be stepped for correct results
    public static boolean getPosDoubleClicked(BlockPos blockPos) {
        boolean doubleTap = lastLeftClickPos != null
                && lastLeftClickPos.equals(blockPos)
                && lastLeftClickTick != Integer.MIN_VALUE
                && (clientTick - lastLeftClickTick) <= ForgeConfigHandler.aimTrack.doubleClickTicks;

        lastLeftClickTick = clientTick;
        lastLeftClickPos = blockPos;
        return doubleTap;
    }

    // Hold click check, affected by RLCombat Animations but idc
    public static boolean isMouseStill() {
        return stillTicks >= ForgeConfigHandler.aimTrack.stillAimTicks;
    }
}
