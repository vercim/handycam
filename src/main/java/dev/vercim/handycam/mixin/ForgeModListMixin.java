package dev.vercim.handycam.mixin;

//? forge {
/*import dev.vercim.handycam.HandycamMod;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.forgespi.language.IModInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ModListScreen.class, remap = false)
abstract class ForgeModListMixin {
    @Redirect(method = "updateCache", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/forgespi/language/IModInfo;getDescription()Ljava/lang/String;"), require = 0)
    private String handycam$description(IModInfo mod) {
        if (!HandycamMod.MOD_ID.equals(mod.getModId())) return mod.getDescription();
        return Component.translatableWithFallback("fml.menu.mods.info.description.handycam", mod.getDescription()).getString();
    }
}
*///?}
