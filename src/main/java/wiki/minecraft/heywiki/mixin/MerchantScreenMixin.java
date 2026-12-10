package wiki.minecraft.heywiki.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wiki.minecraft.heywiki.extension.MerchantScreenInterface;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> implements
        MerchantScreenInterface {
    @Shadow
    private ScrollableLayout tradeArea;
    @Unique
    private int heywiki$mouseX;
    @Unique
    private int heywiki$mouseY;

    public MerchantScreenMixin(MerchantMenu menu,
                               Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    public void renderContents(GuiGraphicsExtractor graphics, CallbackInfo cir) {
        this.heywiki$mouseX = graphics.mouseX();
        this.heywiki$mouseY = graphics.mouseY();
    }

    @Unique @Nullable public ItemStack heywiki$getHoveredStack() {
        if (this.tradeArea == null) return null;

        AtomicReference<ItemStack> hovered = new AtomicReference<>();
        this.tradeArea.visitChildren(child -> {
            if (hovered.get() != null || !(child instanceof AbstractContainerWidget container)) return;

            for (GuiEventListener listener : container.children()) {
                if (!(listener instanceof TradeOfferButtonAccessor button) ||
                    !(listener instanceof AbstractWidget widget) ||
                    !widget.isMouseOver(heywiki$mouseX, heywiki$mouseY)) {
                    continue;
                }

                MerchantOffer offer = button.heywiki$getOffer();
                int x = widget.getX();
                if (heywiki$mouseX < x + 20) {
                    hovered.set(offer.getCostA());
                } else if (heywiki$mouseX < x + 50 && heywiki$mouseX > x + 30) {
                    ItemStack itemStack = offer.getCostB();
                    if (!itemStack.isEmpty()) {
                        hovered.set(itemStack);
                    }
                } else if (heywiki$mouseX > x + 65) {
                    hovered.set(offer.getResult());
                }

                break;
            }
        });

        return hovered.get();
    }
}
