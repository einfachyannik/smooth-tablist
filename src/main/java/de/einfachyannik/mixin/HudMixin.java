package de.einfachyannik.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.einfachyannik.config.ModConfig;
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
        if (ModConfig.HANDLER.instance().enableSmoothTablist) {
            long now = System.nanoTime();
            ModConfig config = ModConfig.HANDLER.instance();
            int millis = keyDown ? config.inMillis : config.outMillis;
            float step = (now - lastNanos) / (Math.max(1, millis) * 1_000_000f);
            lastNanos = now;
            progress = Math.clamp(progress + (keyDown ? step : -step), 0f, 1f);
            return progress > 0f;
        }
        return keyDown;
    }

    @WrapOperation(method = "extractTabList", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/world/scores/Scoreboard;Lnet/minecraft/world/scores/Objective;)V"))
    private void smoothTablist$animation(PlayerTabOverlay instance, GuiGraphicsExtractor graphics, int screenWidth, Scoreboard scoreboard, Objective displayObjective, Operation<Void> original){

        float offsetY = 0;
        if (ModConfig.HANDLER.instance().enableSmoothTablist) {
            float eased = ModConfig.HANDLER.instance().easing.apply(progress);
            offsetY = -(1f - eased) * graphics.guiHeight();
        }

        if (ModConfig.HANDLER.instance().enableSmoothTablist) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0f, offsetY);
        }
        original.call(instance, graphics, screenWidth, scoreboard, displayObjective);
        if (ModConfig.HANDLER.instance().enableSmoothTablist) {
            graphics.pose().popMatrix();
        }

    }

}
