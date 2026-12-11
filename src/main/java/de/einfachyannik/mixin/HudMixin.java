package de.einfachyannik.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
    private static final float DURATION_NS = 200000000f;
    @Unique
    private static float progress;
    @Unique
    private static long lastNanos = System.nanoTime();

    @ModifyExpressionValue(method = "extractTabList", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
    private boolean smoothTablist$keepVisible(boolean keyDown) {
        long now = System.nanoTime();
        float step = (now - lastNanos) / DURATION_NS;
        lastNanos = now;
        progress = Math.clamp(progress + (keyDown ? step : -step), 0f, 1f);
        return progress > 0f;
    }

    @WrapOperation(method = "extractTabList", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"))
    private void smoothTablist$animation(PlayerTabOverlay instance, GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective displayObjective, Operation<Void> original){

        float inv = 1f - progress;
        float offsetY = -inv * inv * inv * graphics.guiHeight(); // Cubic Easing maybe something else in the future

        graphics.pose().pushMatrix();
        graphics.pose().translate(0f, offsetY);
        original.call(instance, graphics, screenWidth, scoreboard, displayObjective);
        graphics.pose().popMatrix();

    }

}
