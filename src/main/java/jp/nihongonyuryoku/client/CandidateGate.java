package jp.nihongonyuryoku.client;

/**
 * 候補ウィンドウの通知を Windows の標準処理に渡すかどうかを決める。
 * 渡すと標準の候補ウィンドウが開くため、ゲーム内に表示できる間は渡さない。
 * IME の候補一覧を一度も読めない場合だけ標準の表示に戻し、候補がどこにも出ない状態を防ぐ。
 */
final class CandidateGate {
    enum Change { CONSUME, PASS, OPEN_NATIVE_THEN_PASS }

    private boolean nativeShown; // 標準の表示に任せている
    private boolean hasRead;     // この候補ウィンドウで一覧を読めた

    /** @return true なら通知を標準処理に渡さない */
    boolean open(boolean inline, boolean read) {
        nativeShown = !inline;
        hasRead = read;
        return inline;
    }

    Change change(boolean inline, boolean read) {
        if (nativeShown) return Change.PASS;
        if (inline) {
            hasRead |= read;
            // 一度読めたあとの一時的な読み取り失敗では、標準の表示に切り替えない
            if (hasRead) return Change.CONSUME;
        }
        nativeShown = true;
        return Change.OPEN_NATIVE_THEN_PASS;
    }

    /** @return true なら通知を標準処理に渡さない */
    boolean close() {
        boolean consume = !nativeShown;
        nativeShown = false;
        hasRead = false;
        return consume;
    }
}
