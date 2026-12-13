package jp.nihongonyuryoku.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** クライアント設定(config/nihongo_nyuryoku-client.toml)。 */
public final class ClientConfig {
    public enum CandidateStyle { POSITION, EXCLUDE }

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue HIDE_SYSTEM_COMPOSITION;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_PREEDIT;
    private static final ForgeConfigSpec.BooleanValue SHOW_MODE_INDICATOR;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_CANDIDATES;
    private static final ForgeConfigSpec.EnumValue<CandidateStyle> CANDIDATE_STYLE;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOG;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        HIDE_SYSTEM_COMPOSITION = b
                .comment("true: OS standard composition window is hidden (some IMEs may then hide the candidate window as well).")
                .translation("config.nihongo_nyuryoku.hide_system_composition")
                .define("hideSystemComposition", false);
        DRAW_INLINE_PREEDIT = b
                .comment("Draw the composition text inside the game. Turn off if it overlaps with the OS composition window.")
                .translation("config.nihongo_nyuryoku.inline_preedit")
                .define("drawInlinePreedit", true);
        SHOW_MODE_INDICATOR = b
                .comment("Briefly show the IME input mode (e.g. \u3042 / A) near the text cursor when it is switched, such as with the Hankaku/Zenkaku key.")
                .translation("config.nihongo_nyuryoku.mode_indicator")
                .define("showModeIndicator", true);
        DRAW_INLINE_CANDIDATES = b
                .comment("true: draw the candidate list inside the game and hide the OS candidate window. Set false to use the OS candidate window instead.")
                .translation("config.nihongo_nyuryoku.inline_candidates")
                .define("drawInlineCandidates", true);
        CANDIDATE_STYLE = b
                .comment("How the candidate window position is sent to the IME: POSITION (CFS_CANDIDATEPOS) or EXCLUDE (CFS_EXCLUDE).")
                .translation("config.nihongo_nyuryoku.candidate_style")
                .defineEnum("candidateStyle", CandidateStyle.POSITION);
        DEBUG_LOG = b
                .comment("Log IME messages and focus changes to latest.log (limited number of lines).")
                .translation("config.nihongo_nyuryoku.debug_log")
                .define("debugLog", false);
        SPEC = b.build();
    }

    private ClientConfig() {}

    public static boolean hideSystemComposition() { try { return HIDE_SYSTEM_COMPOSITION.get(); } catch (Throwable t) { return false; } }
    public static boolean drawInlinePreedit() { try { return DRAW_INLINE_PREEDIT.get(); } catch (Throwable t) { return true; } }
    public static boolean showModeIndicator() { try { return SHOW_MODE_INDICATOR.get(); } catch (Throwable t) { return true; } }
    public static boolean drawInlineCandidates() { try { return DRAW_INLINE_CANDIDATES.get(); } catch (Throwable t) { return true; } }
    public static CandidateStyle candidateStyle() { try { return CANDIDATE_STYLE.get(); } catch (Throwable t) { return CandidateStyle.POSITION; } }
    public static boolean debugLog() { try { return DEBUG_LOG.get(); } catch (Throwable t) { return false; } }
}
