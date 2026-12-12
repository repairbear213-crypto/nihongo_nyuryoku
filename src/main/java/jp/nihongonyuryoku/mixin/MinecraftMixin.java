package jp.nihongonyuryoku.mixin;

import jp.nihongonyuryoku.client.ImeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    /** 画面切り替えの直前に IME 状態をリセット(新しい画面の init で再びフォーカスされれば ON になる)。 */
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void nihongo_nyuryoku$resetIme(Screen screen, CallbackInfo ci) {
        ImeState.reset();
    }
}
