package jp.nihongonyuryoku.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/nihongo_nyuryoku-client.toml。IME ごとの挙動差(ATOK など)を切り替えて試せるようにする。 */
public final class ClientConfig {
    public enum CandidateStyle { POSITION, EXCLUDE }

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue HIDE_SYSTEM_COMPOSITION;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_PREEDIT;
    private static final ForgeConfigSpec.BooleanValue DRAW_INLINE_CANDIDATES;
    private static final ForgeConfigSpec.EnumValue<CandidateStyle> CANDIDATE_STYLE;
    private static final ForgeConfigSpec.BooleanValue DEBUG_LOG;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        HIDE_SYSTEM_COMPOSITION = b
                .comment("true: OS standard composition window is hidden (candidate window may vanish with some IMEs, e.g. ATOK).")
                .translation("config.nihongo_nyuryoku.hide_system_composition")
                .define("hideSystemComposition", false);
        DRAW_INLINE_PREEDIT = b
                .comment("Draw the composition text inside the game. Turn off if it overlaps with the OS composition window.")
                .translation("config.nihongo_nyuryoku.inline_preedit")
                .define("drawInlinePreedit", true);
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
                .define("debugLog", true);
        SPEC = b.build();
    }

    private ClientConfig() {}

    public static boolean hideSystemComposition() { try { return HIDE_SYSTEM_COMPOSITION.get(); } catch (Throwable t) { return false; } }
    public static boolean drawInlinePreedit() { try { return DRAW_INLINE_PREEDIT.get(); } catch (Throwable t) { return true; } }
    public static boolean drawInlineCandidates() { try { return DRAW_INLINE_CANDIDATES.get(); } catch (Throwable t) { return true; } }
    public static CandidateStyle candidateStyle() { try { return CANDIDATE_STYLE.get(); } catch (Throwable t) { return CandidateStyle.POSITION; } }
    public static boolean debugLog() { try { return DEBUG_LOG.get(); } catch (Throwable t) { return true; } }
}
