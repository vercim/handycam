package dev.vercim.handycam.mixin;

//? forge {
/*import me.shedaniel.clothconfig2.api.Tooltip;
import me.shedaniel.clothconfig2.gui.AbstractConfigScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractConfigScreen.class, remap = false)
abstract class ForgeConfigTooltipMixin {
    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true)
    private void handycam$deferTooltip(Tooltip tooltip, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (screen.getTitle().getContents() instanceof TranslatableContents title
                && title.getKey().equals("handycam.config.title")) {
            // Draw after Cloth Config's sidebar has removed its scissor rectangle.
            screen.setTooltipForNextRenderPass(tooltip.getText());
            ci.cancel();
        }
    }
}
*///?}
