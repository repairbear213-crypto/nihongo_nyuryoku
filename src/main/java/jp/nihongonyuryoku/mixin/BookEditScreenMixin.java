package jp.nihongonyuryoku.mixin;

import jp.nihongonyuryoku.client.ImeState;
import jp.nihongonyuryoku.client.compat.CaxtonCompat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.network.chat.CommonComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * vanilla の本と羽根ペンの編集画面。
 * 入力欄(EditBox)ではなく、画面自身が TextFieldHelper で文字を受け取って描画しているため、
 * 画面そのものを IME の入力対象にして、キャレット位置を報告する(描画は ImeRenderHook)。
 * <ul>
 *   <li>ページの本文: vanilla がキャレットを描く renderCursor の先頭で、その位置を使う</li>
 *   <li>署名するときの題名: 文字列の最後(題名は常に末尾に入力される)</li>
 * </ul>
 */
@Mixin(BookEditScreen.class)
public abstract class BookEditScreenMixin extends Screen {
    @Shadow private boolean isSigning;
    @Shadow private String title;

    // Mixin 用のダミーコンストラクタ(実際には呼ばれない)
    private BookEditScreenMixin() {
        super(CommonComponents.EMPTY);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void nihongo_nyuryoku$trackTitleCaret(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // この画面にいる間は、画面全体を入力対象にする(画面を閉じると MinecraftMixin が IME を OFF にする)
        if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);
        if (!this.isSigning) return; // ページの本文は renderCursor で報告する

        // vanilla の描画と同じ位置: 「題名 + カーソル(_)」を枠の中央に揃えて描くので、題名の末尾がキャレット位置
        int titleWidth = this.font.width(this.title);
        int totalWidth = titleWidth + this.font.width("_");
        int x = (this.width - 192) / 2 + 36 + (114 - totalWidth) / 2 + titleWidth;
        ImeState.setCaret(this, g, x, 50, this.font.lineHeight);
    }

    /** pos は BookEditScreen.Pos2i(本の左上を基準にした位置)。非公開クラスなので @Coerce で受けて、アクセサ経由で読む。 */
    @Inject(method = "renderCursor", at = @At("HEAD"))
    private void nihongo_nyuryoku$trackPageCaret(GuiGraphics g, @Coerce Object pos, boolean atEnd, CallbackInfo ci) {
        BookEditScreenPos2iAccessor p = (BookEditScreenPos2iAccessor) pos;
        // vanilla の convertLocalToScreen と同じ変換。Caxton があるときは x が 16 倍で入っているので、倍率で戻す
        float xScale = CaxtonCompat.bookXScale(this.font);
        int x = Math.round(p.nihongo_nyuryoku$getX() / xScale) + (this.width - 192) / 2 + 36;
        int y = p.nihongo_nyuryoku$getY() + 32;
        ImeState.setCaret(this, g, x, y, this.font.lineHeight);
    }
}
