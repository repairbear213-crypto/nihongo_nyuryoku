package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.ImeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Patchouli のエントリ一覧系の画面(カテゴリ・インデックス・履歴)の検索欄。
 * 検索欄の EditBox は入力処理だけに使われ、render は呼ばれない(文字は Patchouli が自前で描画する)ため、
 * EditBox 側の描画フックではキャレット位置を取得できない。そこで画面側の描画処理の末尾で報告する。
 * ここは画面を拡大縮小・移動した状態で実行されるので、位置は ImeState.setCaret が行列で補正する。
 */
@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookEntryList", remap = false)
public abstract class PatchouliEntryListMixin {
    @Shadow private EditBox searchField;

    // Patchouli は検索欄の文字を EditBox の位置から (+7, +1) ずらして描く
    @Unique private static final int nihongo_nyuryoku$TEXT_X = 7;
    @Unique private static final int nihongo_nyuryoku$TEXT_Y = 1;

    @Inject(method = "drawForegroundElements", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$trackCaret(GuiGraphics g, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        EditBox box = this.searchField;
        if (box == null || !ImeState.isOwner(box)) return;

        Font font = Minecraft.getInstance().font;
        String value = box.getValue();
        int cursor = Mth.clamp(box.getCursorPosition(), 0, value.length());
        Component before = Component.literal(value.substring(0, cursor)).withStyle(nihongo_nyuryoku$bookStyle());
        int caretX = box.getX() + nihongo_nyuryoku$TEXT_X + font.width(before);

        ImeState.setCaret(box, g, caretX, box.getY() + nihongo_nyuryoku$TEXT_Y, font.lineHeight);
    }

    /** 本に設定されたフォント。取得できない版では標準のフォントで幅を測る。 */
    @Unique
    private Style nihongo_nyuryoku$bookStyle() {
        try {
            Object book = getClass().getField("book").get(this);
            return (Style) book.getClass().getMethod("getFontStyle").invoke(book);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return Style.EMPTY;
        }
    }
}
