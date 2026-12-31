package wiki.minecraft.heywiki.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wiki.minecraft.heywiki.gui.screen.CallbackGameMenuScreen;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "lambda$createPauseMenu$0", at = @At("HEAD"), cancellable = true)
    private void onReturnToGame(Button button, CallbackInfo ci) {
        if ((Screen) this instanceof CallbackGameMenuScreen that) {
            that.onClose();
            ci.cancel();
        }
    }
}
