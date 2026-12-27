package dev.vercim.handycam.mixin;

import me.shedaniel.clothconfig2.gui.ClothConfigScreen.ListWidget;
import me.shedaniel.clothconfig2.gui.entries.EmptyEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen$CategoryReference", remap = false)
public abstract class CategoryReferenceMixin {
    @Shadow @Final private Component category;

    @Redirect(method = "go", at = @At(value = "INVOKE",
        target = "Lme/shedaniel/clothconfig2/gui/ClothConfigScreen$ListWidget;scrollTo(DZ)V"))
    private void handycam$centerCategory(ListWidget<?> list, double offset, boolean animated) {
        if (category.getContents() instanceof TranslatableContents title
                && title.getKey().startsWith("handycam.config.category.")) {
            var rows = list.visibleChildren();
            for (int i = 0; i < rows.size(); i++) {
                var row = rows.get(i);
                if (row instanceof CategoryTextEntryAccessor heading && heading.handycam$getCategory() == category) {
                    int scroll = (int) list.getScroll();
                    int center = (list.top + list.bottom) / 2;
                    int target = list.getRowTop(i) + scroll + row.getItemHeight() / 2 - center;
                    int end = list.getRowTop(rows.size()) + scroll - list.bottom;
                    list.scrollTo(handycam$padEdges(list, target, end), animated);
                    return;
                }
            }
        }
        list.scrollTo(offset, animated);
    }

    // Cloth's recursive entry type hides the concrete config entry types in the list.
    @Unique
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static int handycam$padEdges(ListWidget list, int target, int end) {
        if (target < 0) {
            list.children().add(0, new EmptyEntry(-target));
        } else if (target > end) {
            list.children().add(new EmptyEntry(target - end));
        } else {
            return target;
        }
        // Refresh the visible rows before Cloth clamps the animated scroll target.
        list.tickList();
        return Math.max(0, target);
    }
}
