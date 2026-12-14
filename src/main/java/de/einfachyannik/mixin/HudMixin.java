package de.einfachyannik.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.einfachyannik.config.SmoothTablistConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public class HudMixin {

    @Unique
    private static float progress;
    @Unique
    private static long lastNanos = System.nanoTime();

    @ModifyExpressionValue(method = "extractTabList", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean smoothTablist$keepVisible(boolean keyDown) {
        SmoothTablistConfig config = SmoothTablistConfig.HANDLER.instance();
        long now = System.nanoTime();
        long elapsedNanos = now - lastNanos;
        lastNanos = now;

        if (!config.enableSmoothTablist) {
            progress = keyDown ? 1f : 0f;
            return keyDown;
        }

        int millis = Math.max(1, keyDown ? config.inMillis : config.outMillis);
        float step = elapsedNanos / (millis * 1_000_000f);
        progress = Math.clamp(progress + (keyDown ? step : -step), 0f, 1f);
        return progress > 0f;
    }

    @WrapOperation(method = "extractTabList", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"))
    private void smoothTablist$animation(PlayerTabOverlay instance, GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective displayObjective, Operation<Void> original){

        SmoothTablistConfig config = SmoothTablistConfig.HANDLER.instance();

        if (!config.enableSmoothTablist) {
            original.call(instance, graphics, screenWidth, scoreboard, displayObjective);
            return;
        }

        float eased = config.easing.apply(progress);
        float offsetY = -(1f - eased) * graphics.guiHeight();

        graphics.pose().pushMatrix();
        graphics.pose().translate(0f, offsetY);
        try {
            original.call(instance, graphics, screenWidth, scoreboard, displayObjective);
        } finally {
            graphics.pose().popMatrix();
        }

    }

}
