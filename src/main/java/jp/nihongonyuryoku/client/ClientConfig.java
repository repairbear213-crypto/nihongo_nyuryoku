package jp.nihongonyuryoku.client;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * クライアント設定(config/nihongo_nyuryoku-client.toml)。
 * toml のコメントは生成時に固定の文字列で書き出されるため、翻訳キーは使えない。日英併記にしている。
 * ゲーム内の設定画面を出す Mod 向けには、各項目の翻訳キー(config.nihongo_nyuryoku.<項目>)と、
 * 説明文の翻訳キー(同 .tooltip)を lang ファイルに用意している。
 */
public final class ClientConfig {
    public enum CandidateStyle { POSITION, EXCLUDE }

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue HIDE_SYSTEM_COMPOSITION;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_PREEDIT;
    private static final ForgeConfigSpec.BooleanValue SHOW_MODE_INDICATOR;
    private static final ForgeConfigSpec.DoubleValue MODE_INDICATOR_SCALE;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_CANDIDATES;
    private static final ForgeConfigSpec.EnumValue<CandidateStyle> CANDIDATE_STYLE;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOG;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        HIDE_SYSTEM_COMPOSITION = b
                .comment("true: hide the OS standard composition window (some IMEs may then hide the candidate window as well).",
                         "true: OS 標準の変換ウィンドウを隠します(IME によっては候補ウィンドウも消えます)。")
                .translation("config.nihongo_nyuryoku.hide_system_composition")
                .define("hideSystemComposition", false);
        DRAW_INLINE_PREEDIT = b
                .comment("Draw the composition text inside the game. Turn off if it overlaps with the OS composition window.",
                         "変換中の文字をゲーム内に描画します。OS の変換ウィンドウと重なる場合は false にしてください。")
                .translation("config.nihongo_nyuryoku.inline_preedit")
                .define("drawInlinePreedit", true);
        SHOW_MODE_INDICATOR = b
                .comment("Briefly show the IME input mode (e.g. \u3042 / A) near the text cursor when it is switched, such as with the Hankaku/Zenkaku key.",
                         "半角/全角キーなどで入力モードを切り替えたとき、モード(\u3042 / A など)を入力位置の近くに一瞬だけ表示します。")
                .translation("config.nihongo_nyuryoku.mode_indicator")
                .define("showModeIndicator", true);
        MODE_INDICATOR_SCALE = b
                .comment("Size of the IME mode indicator (1.0 = standard font size).",
                         "入力モード表示の大きさ(1.0 が標準のフォントの大きさ)。")
                .translation("config.nihongo_nyuryoku.mode_indicator_scale")
                .defineInRange("modeIndicatorScale", 0.8D, 0.4D, 2.0D);
        DRAW_INLINE_CANDIDATES = b
                .comment("true: draw the candidate list inside the game and hide the OS candidate window. Set false to use the OS candidate window instead.",
                         "true: 候補リストをゲーム内に描画し、OS の候補ウィンドウは隠します。false で OS の候補ウィンドウに戻します。")
                .translation("config.nihongo_nyuryoku.inline_candidates")
                .define("drawInlineCandidates", true);
        CANDIDATE_STYLE = b
                .comment("How the candidate window position is sent to the IME: POSITION (CFS_CANDIDATEPOS) or EXCLUDE (CFS_EXCLUDE).",
                         "候補ウィンドウの位置の IME への伝え方: POSITION または EXCLUDE。")
                .translation("config.nihongo_nyuryoku.candidate_style")
                .defineEnum("candidateStyle", CandidateStyle.POSITION);
        DEBUG_LOG = b
                .comment("Log IME messages and focus changes to latest.log (limited number of lines).",
                         "IME のメッセージとフォーカスの変更を latest.log に出力します(行数に上限あり)。")
                .translation("config.nihongo_nyuryoku.debug_log")
                .define("debugLog", false);
        SPEC = b.build();
    }

    private ClientConfig() {}

    public static boolean hideSystemComposition() { try { return HIDE_SYSTEM_COMPOSITION.get(); } catch (Throwable t) { return false; } }
    public static boolean drawInlinePreedit() { try { return DRAW_INLINE_PREEDIT.get(); } catch (Throwable t) { return true; } }
    public static boolean showModeIndicator() { try { return SHOW_MODE_INDICATOR.get(); } catch (Throwable t) { return true; } }
    public static double modeIndicatorScale() { try { return MODE_INDICATOR_SCALE.get(); } catch (Throwable t) { return 0.8D; } }
    public static boolean drawInlineCandidates() { try { return DRAW_INLINE_CANDIDATES.get(); } catch (Throwable t) { return true; } }
    public static CandidateStyle candidateStyle() { try { return CANDIDATE_STYLE.get(); } catch (Throwable t) { return CandidateStyle.POSITION; } }
    public static boolean debugLog() { try { return DEBUG_LOG.get(); } catch (Throwable t) { return false; } }
}
