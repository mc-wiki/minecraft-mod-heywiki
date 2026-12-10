package wiki.minecraft.heywiki.mixin;

import com.google.common.collect.Ordering;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wiki.minecraft.heywiki.HeyWikiClient;
import wiki.minecraft.heywiki.extension.AbstractContainerScreenInterface;
import wiki.minecraft.heywiki.extension.MerchantScreenInterface;
import wiki.minecraft.heywiki.platform.HeyWikiPlatform;
import wiki.minecraft.heywiki.target.Target;
import wiki.minecraft.heywiki.wiki.WikiPage;

import java.util.Collection;

import static wiki.minecraft.heywiki.wiki.WikiPage.NO_FAMILY_MESSAGE;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends ScreenMixin implements AbstractContainerScreenInterface {
    @Shadow
    protected abstract SlotWidget getHoveredSlot();

    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Final
    @Shadow
    protected int imageWidth;

    @Unique
    private int heywiki$mouseX;
    @Unique
    private int heywiki$mouseY;
    @Unique
    private boolean heywiki$hasStatusEffect = false;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void render(GuiGraphicsExtractor graphics, CallbackInfo cir) {
        this.heywiki$mouseX = graphics.mouseX();
        this.heywiki$mouseY = graphics.mouseY();
    }

    @Inject(method = "keyPressed", at = @At("HEAD"))
    public void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!HeyWikiClient.openWikiKey.matches(event)) return;
        if (!heywiki$tryFocusedSlot()) {
            heywiki$tryStatusEffect();
        }
    }

    @Unique private boolean heywiki$tryFocusedSlot() {
        SlotWidget hoveredSlot = this.getHoveredSlot();
        Slot slot = hoveredSlot == null ? null : hoveredSlot.slot();
        ItemStack stack = null;
        if (slot != null && slot.hasItem()) {
            stack = slot.getItem();
        } else if ((AbstractContainerScreen<?>) (Object) this instanceof MerchantScreen that) {
            stack = ((MerchantScreenInterface) that).heywiki$getHoveredStack();
        }

        var target = Target.of(stack);
        if (target != null) {
            var page = WikiPage.fromTarget(target);
            if (page == null) {
                Minecraft.getInstance().gui.hud.setOverlayMessage(NO_FAMILY_MESSAGE, false);
                return false;
            }
            page.openInBrowser(Minecraft.getInstance().gui.screen());
            return true;
        }

        return false;
    }

    @SuppressWarnings("UnusedReturnValue")
    @Unique private boolean heywiki$tryStatusEffect() {
        if (HeyWikiPlatform.get().isModLoaded("emi") || !heywiki$hasStatusEffect) return false;

        var client = Minecraft.getInstance();

        int effectX = this.leftPos + this.imageWidth + 2;
        int availableWidth = this.width - effectX;
        assert client.player != null;
        Collection<MobEffectInstance> effectInstances = client.player.getActiveEffects();
        Iterable<MobEffectInstance> effectInstancesSorted = Ordering.natural().sortedCopy(effectInstances);
        int effectWidth = 33;
        if (availableWidth >= 120) {
            effectWidth = 121;
        }
        int effectHeight = 33;
        if (effectInstances.size() > 5) {
            effectHeight = 132 / (effectInstances.size() - 1);
        }

        if (availableWidth > 32 && this.heywiki$mouseX >= effectX && this.heywiki$mouseX <= effectX + effectWidth) {
            int effectY = this.topPos;
            MobEffectInstance effectFound = null;

            for (MobEffectInstance effect : effectInstancesSorted) {
                if (this.heywiki$mouseY >= effectY && this.heywiki$mouseY <= effectY + effectHeight) {
                    effectFound = effect;
                }

                effectY += effectHeight;
            }

            if (effectFound != null) {
                var target = Target.of(effectFound);
                assert target != null;
                var page = WikiPage.fromTarget(target);
                if (page == null) {
                    client.gui.hud.setOverlayMessage(NO_FAMILY_MESSAGE, false);
                    return false;
                }
                page.openInBrowser(Minecraft.getInstance().gui.screen());
                return true;
            }
        }

        return false;
    }

    @Unique
    public void heywiki$setHasStatusEffect() {
        this.heywiki$hasStatusEffect = true;
    }
}