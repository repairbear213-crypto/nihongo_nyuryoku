package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.compat.NotesCompat;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Notes mod のノート本文欄(複数行)。vanilla の入力欄ではなく独自の AbstractWidget。
 * 描画の先頭でキャレット位置を報告するだけにする(描画は ImeRenderHook)。
 * 処理は NotesCompat にまとめてあり、ここには Notes のフィールドを直接参照するものを置かない
 * (Notes 側が変わっても、起動時にエラーにならないようにするため)。
 * Notes 本体のメソッド名は、vanilla のメソッドを上書きしているものが Forge の実行時の名前になっているので、その名前で指定している(m_87963_ = renderWidget)。
 */
@Pseudo
@Mixin(targets = "com.chaosthedude.notes.gui.NotesTextField", remap = false)
public abstract class NotesTextFieldMixin {
    @Inject(method = "m_87963_", at = @At("HEAD"), remap = false, require = 0)
    private void nihongo_nyuryoku$trackCaret(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        NotesCompat.trackBody(this, g);
    }
}
