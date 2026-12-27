package dev.vercim.handycam.mixin;

import me.shedaniel.clothconfig2.api.scroll.ScrollingContainer;
import me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(GlobalizedClothConfigScreen.class)
public abstract class ConfigSidebarMixin {
    @Unique private static final Component HANDYCAM_TITLE = Component.translatable("handycam.config.title");
    @Unique private boolean handycam$subitem;

    @Unique
    private boolean handycam$isSettingsScreen() {
        return HANDYCAM_TITLE.equals(((Screen) (Object) this).getTitle());
    }

    @Redirect(
        //? if >=26.1 {
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lme/shedaniel/clothconfig2/api/scroll/ScrollingContainer;renderScrollBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"),
        //?} else {
        /*method = "render",
        at = @At(value = "INVOKE", target = "Lme/shedaniel/clothconfig2/api/scroll/ScrollingContainer;renderScrollBar(Lnet/minecraft/client/gui/GuiGraphics;)V"),
        *///?}
        require = 0
    )
    //? if >=26.1 {
    private void handycam$renderSidebarScrollBar(ScrollingContainer sidebar, GuiGraphicsExtractor graphics) {
    //?} else {
    /*private void handycam$renderSidebarScrollBar(ScrollingContainer sidebar, GuiGraphics graphics) {
    *///?}
        if (!handycam$isSettingsScreen()) sidebar.renderScrollBar(graphics);
    }

    // Cloth builds each sidebar prefix from the indentation followed by "- ".
    @ModifyArg(
        //? if >=26.1 {
        method = "extractRenderState",
        //?} else {
        /*method = "render",
        *///?}
        slice = @Slice(from = @At(value = "INVOKE", remap = false,
            target = "Lorg/apache/commons/lang3/StringUtils;repeat(Ljava/lang/String;I)Ljava/lang/String;")),
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
        require = 0
    )
    private String handycam$sidebarPrefix(String prefix) {
        boolean handycam = handycam$isSettingsScreen();
        handycam$subitem = handycam && prefix.startsWith(" ");
        return handycam && prefix.equals("- ") ? "" : prefix;
    }

    @ModifyArg(
        //? if >=26.1 {
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"),
        //?} else if >=1.21.10 {
        /*method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"),
        *///?} else {
        /*method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I"),
        *///?}
        slice = @Slice(from = @At(value = "INVOKE", remap = false,
            target = "Lorg/apache/commons/lang3/StringUtils;repeat(Ljava/lang/String;I)Ljava/lang/String;")),
        index = 4,
        require = 0
    )
    private int handycam$sidebarColor(int color) {
        return handycam$subitem && (color & 0xFFFFFF) == 0xFFFFFF ? 0xA6FFFFFF : color;
    }
}
