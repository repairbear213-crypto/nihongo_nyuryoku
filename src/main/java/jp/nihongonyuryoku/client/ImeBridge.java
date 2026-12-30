package jp.nihongonyuryoku.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import com.sun.jna.Memory;
import com.sun.jna.ptr.IntByReference;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * GLFW ウィンドウの WndProc をサブクラス化して IME メッセージを受け取る。
 * 確定文字は元の WndProc に流す(= GLFW の char コールバック経由で従来どおり入力される)。
 */
public final class ImeBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int GWL_WNDPROC = -4;

    private static final int WM_IME_STARTCOMPOSITION = 0x010D;
    private static final int WM_IME_ENDCOMPOSITION = 0x010E;
    private static final int WM_IME_COMPOSITION = 0x010F;
    private static final int WM_IME_SETCONTEXT = 0x0281;
    private static final int WM_IME_NOTIFY = 0x0282;

    private static final int GCS_COMPSTR = 0x0008;
    private static final int GCS_COMPATTR = 0x0010;
    private static final int GCS_CURSORPOS = 0x0080;
    private static final int GCS_RESULTSTR = 0x0800;
    private static final long GCS_RESULT_ALL = 0x1E00L; // 確定文字に関するフラグ(GCS_RESULT*)

    private static final int CFS_CANDIDATEPOS = 0x0040;
    private static final int CFS_EXCLUDE = 0x0080;
    private static final int CFS_POINT = 0x0002;

    private static final long ISC_SHOWUICOMPOSITIONWINDOW = 0x80000000L;
    private static final long ISC_SHOWUIALLCANDIDATEWINDOW = 0x0000000FL;

    private static final int IMN_CHANGECANDIDATE = 0x0003;
    private static final int IMN_CLOSECANDIDATE = 0x0004;
    private static final int IMN_OPENCANDIDATE = 0x0005;
    private static final int IMN_SETCONVERSIONMODE = 0x0006;
    private static final int IMN_SETOPENSTATUS = 0x0008;

    // IME_CMODE_*
    private static final int CMODE_NATIVE = 0x0001;
    private static final int CMODE_KATAKANA = 0x0002;
    private static final int CMODE_FULLSHAPE = 0x0008;

    private static boolean initialized;
    private static boolean enabled = true;
    private static long hwnd;
    private static long oldProc;
    private static long defaultHimc;
    private static Win32.WndProc proc; // GC されると落ちるので static で保持

    private static final CandidateGate candidateGate = new CandidateGate();

    private static int logBudget = 500; // デバッグログの上限行数

    private ImeBridge() {}

    static void debug(String fmt, Object... args) {
        if (logBudget <= 0 || !ClientConfig.debugLog()) return;
        logBudget--;
        LOGGER.info("[nihongo_nyuryoku][debug] " + fmt, args);
    }

    public static void init(long glfwWindow) {
        if (initialized) return;
        if (Util.getPlatform() != Util.OS.WINDOWS) {
            LOGGER.info("[nihongo_nyuryoku] Not Windows; IME bridge disabled.");
            return;
        }
        try {
            hwnd = GLFWNativeWin32.glfwGetWin32Window(glfwWindow);
            if (hwnd == 0L) {
                LOGGER.warn("[nihongo_nyuryoku] HWND not available; IME bridge disabled.");
                return;
            }
            long himc = Win32.Imm32.I.ImmGetContext(hwnd);
            defaultHimc = himc;
            Win32.Imm32.I.ImmReleaseContext(hwnd, himc);

            proc = ImeBridge::wndProc;
            oldProc = Win32.User32.I.SetWindowLongPtrW(hwnd, GWL_WNDPROC, proc);
            initialized = true;
            LOGGER.info("[nihongo_nyuryoku] IME bridge installed. hwnd=0x{} defaultHimc=0x{} hideSystemComposition={} drawInlineCandidates={} candidateStyle={}",
                    Long.toHexString(hwnd), Long.toHexString(defaultHimc),
                    ClientConfig.hideSystemComposition(), ClientConfig.drawInlineCandidates(), ClientConfig.candidateStyle());

            setEnabled(false); // テキスト入力欄にフォーカスがあるときだけ ON
        } catch (Throwable t) {
            LOGGER.error("[nihongo_nyuryoku] Failed to install IME bridge", t);
        }
    }

    private static String name(int msg) {
        return switch (msg) {
            case WM_IME_STARTCOMPOSITION -> "WM_IME_STARTCOMPOSITION";
            case WM_IME_ENDCOMPOSITION -> "WM_IME_ENDCOMPOSITION";
            case WM_IME_COMPOSITION -> "WM_IME_COMPOSITION";
            case WM_IME_SETCONTEXT -> "WM_IME_SETCONTEXT";
            case WM_IME_NOTIFY -> "WM_IME_NOTIFY";
            default -> null;
        };
    }

    private static long wndProc(long h, int msg, long wParam, long lParam) {
        try {
            String n = name(msg);
            // IME 独自(ベンダー固有)の通知は大量に来るのでログから除外
            boolean noisy = msg == WM_IME_NOTIFY && (wParam == 0xF || wParam == 0x10D);
            if (n != null && !noisy) debug("{} wParam=0x{} lParam=0x{}", n, Long.toHexString(wParam), Long.toHexString(lParam));

            switch (msg) {
                case WM_IME_STARTCOMPOSITION -> {
                    ImeState.clearPreedit();
                    // ゲーム内に表示する間は標準処理に渡さない(OS の変換ウィンドウを作らせない)
                    if (ClientConfig.drawInlinePreedit()) return 0L;
                }
                case WM_IME_ENDCOMPOSITION -> ImeState.clearPreedit();
                case WM_IME_COMPOSITION -> {
                    readComposition((int) lParam);
                    if (ClientConfig.drawInlinePreedit()) {
                        if ((lParam & GCS_RESULTSTR) == 0) return 0L;
                        lParam &= GCS_RESULT_ALL; // 確定文字だけを標準処理に渡す(ここから文字入力になる)
                    }
                }
                case WM_IME_NOTIFY -> {
                    int code = (int) wParam;
                    if (code == IMN_OPENCANDIDATE) {
                        // true を返した通知は標準処理に渡さない(標準の候補ウィンドウを開かせない)
                        if (candidateGate.open(ClientConfig.drawInlineCandidates(), readCandidates())) return 0L;
                    } else if (code == IMN_CHANGECANDIDATE) {
                        switch (candidateGate.change(ClientConfig.drawInlineCandidates(), readCandidates())) {
                            case CONSUME -> { return 0L; }
                            case OPEN_NATIVE_THEN_PASS -> {
                                debug("candidate list unreadable; using the system candidate window");
                                Win32.User32.I.CallWindowProcW(oldProc, h, msg, IMN_OPENCANDIDATE, lParam);
                            }
                            case PASS -> {}
                        }
                    } else if (code == IMN_CLOSECANDIDATE) {
                        ImeState.clearCandidates();
                        if (candidateGate.close()) return 0L;
                    } else if (code == IMN_SETOPENSTATUS) onModeChanged(true);        // 半角/全角キーなどによる ON/OFF
                    else if (code == IMN_SETCONVERSIONMODE) onModeChanged(false);   // ひらがな/カタカナ/全角/半角の切り替え
                }
                case WM_IME_SETCONTEXT -> {
                    if (ClientConfig.hideSystemComposition()) lParam &= ~ISC_SHOWUICOMPOSITIONWINDOW;
                    if (ClientConfig.drawInlineCandidates()) lParam &= ~ISC_SHOWUIALLCANDIDATEWINDOW;
                }
                default -> {}
            }
        } catch (Throwable t) {
            LOGGER.error("[nihongo_nyuryoku] IME message handling failed", t);
        }
        return Win32.User32.I.CallWindowProcW(oldProc, h, msg, wParam, lParam);
    }

    private static void readComposition(int flags) {
        if (flags == 0) { // 変換のキャンセル
            ImeState.clearPreedit();
            return;
        }
        if ((flags & GCS_COMPSTR) == 0) return;

        long himc = Win32.Imm32.I.ImmGetContext(hwnd);
        if (himc == 0L) return;
        try {
            String text = getCompositionString(himc, GCS_COMPSTR);
            byte[] attr = (flags & GCS_COMPATTR) != 0 ? getCompositionBytes(himc, GCS_COMPATTR) : new byte[0];
            int cursor = Win32.Imm32.I.ImmGetCompositionStringW(himc, GCS_CURSORPOS, null, 0);
            ImeState.setPreedit(text, attr, Math.max(0, Math.min(cursor, text.length())));
            debug("preedit=\"{}\" cursor={} attrLen={}", text, cursor, attr.length);
        } finally {
            Win32.Imm32.I.ImmReleaseContext(hwnd, himc);
        }
    }

    private static void onModeChanged(boolean explicitToggle) {
        String label = readModeLabel();
        debug("IME mode label={} explicitToggle={}", label, explicitToggle);
        ImeModeIndicator.onModeEvent(label, explicitToggle);
    }

    /** 現在の IME の入力モードを 1 文字で表す(直接入力 = A、ひらがな = あ、全角カタカナ = カ、半角カタカナ = ｶ、全角英数 = Ａ)。 */
    static String readModeLabel() {
        long himc = Win32.Imm32.I.ImmGetContext(hwnd);
        if (himc == 0L) return null;
        try {
            if (!Win32.Imm32.I.ImmGetOpenStatus(himc)) return "A";
            IntByReference conversion = new IntByReference();
            IntByReference sentence = new IntByReference();
            if (!Win32.Imm32.I.ImmGetConversionStatus(himc, conversion, sentence)) return "\u3042";
            int c = conversion.getValue();
            boolean nativeMode = (c & CMODE_NATIVE) != 0;
            boolean katakana = (c & CMODE_KATAKANA) != 0;
            boolean fullShape = (c & CMODE_FULLSHAPE) != 0;
            if (nativeMode) return katakana ? (fullShape ? "\u30AB" : "\uFF76") : "\u3042";
            return fullShape ? "\uFF21" : "A";
        } finally {
            Win32.Imm32.I.ImmReleaseContext(hwnd, himc);
        }
    }

    /** IME の候補リスト(CANDIDATELIST)を読み、現在ページの候補だけを ImeState に入れる。 */
    private static boolean readCandidates() {
        long himc = Win32.Imm32.I.ImmGetContext(hwnd);
        if (himc == 0L) return false;
        try {
            int size = Win32.Imm32.I.ImmGetCandidateListW(himc, 0, null, 0);
            if (size <= 24) {
                debug("ImmGetCandidateListW size={} (no candidate list available)", size);
                return false;
            }
            Memory m = new Memory(size);
            try {
                Win32.Imm32.I.ImmGetCandidateListW(himc, 0, m, size);
                // CANDIDATELIST: dwSize, dwStyle, dwCount, dwSelection, dwPageStart, dwPageSize, dwOffset[]
                int count = m.getInt(8);
                int selection = m.getInt(12);
                int pageStart = m.getInt(16);
                int pageSize = m.getInt(20);
                if (pageSize <= 0) pageSize = 9;
                if (selection >= 0 && (selection < pageStart || selection >= pageStart + pageSize)) {
                    pageStart = (selection / pageSize) * pageSize;
                }
                int end = Math.min(count, pageStart + pageSize);
                List<String> items = new ArrayList<>();
                for (int i = Math.max(0, pageStart); i < end; i++) {
                    long off = m.getInt(24L + 4L * i) & 0xFFFFFFFFL;
                    if (off < 24 || off >= size) break;
                    items.add(m.getWideString(off)); // wchar_t (UTF-16)
                }
                ImeState.setCandidates(items, selection - pageStart);
                debug("candidates count={} selection={} pageStart={} pageSize={} items={}", count, selection, pageStart, pageSize, items);
                return !items.isEmpty();
            } finally {
                m.close();
            }
        } finally {
            Win32.Imm32.I.ImmReleaseContext(hwnd, himc);
        }
    }

    private static String getCompositionString(long himc, int index) {
        return new String(getCompositionBytes(himc, index), StandardCharsets.UTF_16LE);
    }

    private static byte[] getCompositionBytes(long himc, int index) {
        int bytes = Win32.Imm32.I.ImmGetCompositionStringW(himc, index, null, 0);
        if (bytes <= 0) return new byte[0];
        Memory m = new Memory(bytes);
        try {
            Win32.Imm32.I.ImmGetCompositionStringW(himc, index, m, bytes);
            return m.getByteArray(0, bytes);
        } finally {
            m.close();
        }
    }

    /** IME の ON/OFF。OFF の間は WASD 等がゲームにそのまま届く。 */
    public static void setEnabled(boolean on) {
        if (!initialized || enabled == on) return;
        enabled = on;
        debug("IME {}", on ? "ENABLED" : "DISABLED");
        Win32.Imm32.I.ImmAssociateContext(hwnd, on ? defaultHimc : 0L);
        lastX = Integer.MIN_VALUE; // 再有効化後は位置を送り直す
        if (on) ImeModeIndicator.initialize(readModeLabel()); // 入力欄に入った時点のモードは表示しない
    }

    // 位置が変わったときだけ IME に通知する
    private static int lastX = Integer.MIN_VALUE, lastY, lastW, lastH;
    private static int posLogCount;

    /** 候補ウィンドウを、preedit(または入力位置)の直下に出す。座標は GUI スケール後のもの。 */
    public static void updateCandidateWindow(int guiX, int guiY, int guiW, int guiH) {
        if (!initialized || !enabled) return;
        if (guiX == lastX && guiY == lastY && guiW == lastW && guiH == lastH) return;
        lastX = guiX; lastY = guiY; lastW = guiW; lastH = guiH;

        Window w = Minecraft.getInstance().getWindow();
        // GUI 座標 → ウィンドウのクライアント座標(DPI スケール考慮)
        double s = w.getGuiScale() * (double) w.getScreenWidth() / (double) w.getWidth();
        int px = (int) (guiX * s), py = (int) (guiY * s);
        int pw = (int) (guiW * s), ph = (int) (guiH * s);
        if (posLogCount++ < 3) debug("candidate pos gui=({},{}) px=({},{}) size=({},{}) scale={}", guiX, guiY, px, py, pw, ph, s);

        long himc = Win32.Imm32.I.ImmGetContext(hwnd);
        if (himc == 0L) {
            debug("ImmGetContext returned 0 (IME context unavailable)");
            return;
        }
        try {
            int style = ClientConfig.candidateStyle() == ClientConfig.CandidateStyle.EXCLUDE ? CFS_EXCLUDE : CFS_CANDIDATEPOS;
            for (int i = 0; i < 4; i++) { // IME によって使う候補ウィンドウ番号が違うので全部に送る
                Win32.CandidateForm cf = new Win32.CandidateForm();
                cf.dwIndex = i;
                cf.dwStyle = style;
                cf.ptX = px; cf.ptY = py + ph;
                cf.left = px; cf.top = py; cf.right = px + pw; cf.bottom = py + ph;
                boolean ok = Win32.Imm32.I.ImmSetCandidateWindow(himc, cf);
                if (i == 0 && posLogCount <= 3) debug("ImmSetCandidateWindow ok={} style=0x{}", ok, Integer.toHexString(style));
            }

            Win32.CompositionForm cmp = new Win32.CompositionForm();
            cmp.dwStyle = CFS_POINT;
            cmp.ptX = px; cmp.ptY = py;
            boolean ok2 = Win32.Imm32.I.ImmSetCompositionWindow(himc, cmp);
            if (posLogCount <= 3) debug("ImmSetCompositionWindow ok={}", ok2);
        } finally {
            Win32.Imm32.I.ImmReleaseContext(hwnd, himc);
        }
    }
}
