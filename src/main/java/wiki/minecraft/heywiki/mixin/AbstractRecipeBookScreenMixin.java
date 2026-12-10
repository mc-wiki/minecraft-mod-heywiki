package wiki.minecraft.heywiki.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wiki.minecraft.heywiki.HeyWikiClient;
import wiki.minecraft.heywiki.target.Target;
import wiki.minecraft.heywiki.wiki.WikiPage;

import static wiki.minecraft.heywiki.wiki.WikiPage.NO_FAMILY_MESSAGE;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin {
    @Shadow
    @Final
    private RecipeBookComponent<?> recipeBookComponent;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void heywiki$handleWikiKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!HeyWikiClient.openWikiKey.matches(event) || !this.recipeBookComponent.isVisible()) return;

        RecipeBookComponentAccessor accessor = (RecipeBookComponentAccessor) this.recipeBookComponent;
        EditBox searchBox = accessor.heywiki$getSearchBox();
        if (searchBox != null && searchBox.isFocused()) return;

        RecipeButton button = heywiki$getHoveredButton(accessor.heywiki$getRecipeBookPage());
        if (button == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        RecipeDisplayEntry entry = button.getCollection().getRecipes().getFirst();
        assert minecraft.level != null;
        var contextParameterMap = SlotDisplayContext.fromLevel(minecraft.level);
        var target = Target.of(entry.display().result().resolveForFirstStack(contextParameterMap));
        if (target == null) return;

        var page = WikiPage.fromTarget(target);
        if (page == null) {
            minecraft.gui.hud.setOverlayMessage(NO_FAMILY_MESSAGE, false);
            cir.setReturnValue(true);
            return;
        }

        page.openInBrowser(minecraft.gui.screen());
        cir.setReturnValue(true);
    }

    @Unique
    private static @Nullable RecipeButton heywiki$getHoveredButton(RecipeBookPage page) {
        Minecraft client = Minecraft.getInstance();
        double mouseX = client.mouseHandler.getScaledXPos(client.getWindow());
        double mouseY = client.mouseHandler.getScaledYPos(client.getWindow());

        for (RecipeButton button : ((RecipeBookPageAccessor) page).heywiki$getButtons()) {
            if (button.isVisible() && button.isMouseOver(mouseX, mouseY)) {
                return button;
            }
        }

        return null;
    }
}
