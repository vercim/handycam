package dev.vercim.handycam.mixin;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen$CategoryTextEntry", remap = false)
public interface CategoryTextEntryAccessor {
    @Accessor("category")
    Component handycam$getCategory();
}
