package jp.nihongonyuryoku.client;

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

/**
 * 最小限の Win32 / IMM32 バインディング。x64 Windows のみ対象。
 * HWND / HIMC / WPARAM / LPARAM / LRESULT は x64 では 64bit なので long で受ける。
 */
final class Win32 {
    private Win32() {}

    interface WndProc extends StdCallLibrary.StdCallCallback {
        long callback(long hwnd, int msg, long wParam, long lParam);
    }

    interface User32 extends StdCallLibrary {
        User32 I = Native.load("user32", User32.class);

        long SetWindowLongPtrW(long hwnd, int index, Callback newProc);
        long GetWindowLongPtrW(long hwnd, int index);
        long CallWindowProcW(long prevProc, long hwnd, int msg, long wParam, long lParam);
    }

    interface Imm32 extends StdCallLibrary {
        Imm32 I = Native.load("imm32", Imm32.class);

        long ImmGetContext(long hwnd);
        boolean ImmReleaseContext(long hwnd, long himc);
        long ImmAssociateContext(long hwnd, long himc);
        boolean ImmGetOpenStatus(long himc);
        boolean ImmGetConversionStatus(long himc, IntByReference conversion, IntByReference sentence);
        int ImmGetCompositionStringW(long himc, int index, Pointer buf, int len);
        int ImmGetCandidateListW(long himc, int index, Pointer list, int len);
        boolean ImmSetCandidateWindow(long himc, CandidateForm form);
        boolean ImmSetCompositionWindow(long himc, CompositionForm form);
    }

    @Structure.FieldOrder({"dwIndex", "dwStyle", "ptX", "ptY", "left", "top", "right", "bottom"})
    public static class CandidateForm extends Structure {
        public int dwIndex, dwStyle, ptX, ptY, left, top, right, bottom;
    }

    @Structure.FieldOrder({"dwStyle", "ptX", "ptY", "left", "top", "right", "bottom"})
    public static class CompositionForm extends Structure {
        public int dwStyle, ptX, ptY, left, top, right, bottom;
    }
}
