package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.compat.NotesCompat;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Notes mod のノートタイトル欄。vanilla の EditBox を継承しているが、描画を丸ごと置き換えていて
 * EditBox の描画処理を呼ばないため、EditBoxMixin ではキャレット位置を取れない。
 * フォーカスの ON/OFF は、EditBox#setFocused への注入(EditBoxMixin)がそのまま効く。
 * Notes 本体のメソッド名は、vanilla のメソッドを上書きしているものが Forge の実行時の名前になっているので、その名前で指定している(m_88315_ = render)。
 */
@Pseudo
@Mixin(targets = "com.chaosthedude.notes.gui.NotesTitleField", remap = false)
public abstract class NotesTitleFieldMixin {
    @Inject(method = "m_88315_", at = @At("HEAD"), remap = false, require = 0)
    private void nihongo_nyuryoku$trackCaret(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        NotesCompat.trackTitle(this, g);
    }
}
