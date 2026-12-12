# Nihongo Nyuryoku(nihongo_nyuryoku)

Minecraft Forge 1.20.1 用の、Windows の IME を使った日本語入力 Mod です(client_side)。
コーディング全編にわたってAIを使用しています。
自環境で動作確認はしていますが、なにぶん始めて作ってもらったmodなので、不具合があるかもしれません。お許しを。
自機がwindowsのみなので、MacやLinuxには未対応です。動作しません。

## 特長
- 変換中の文字をゲーム内の入力欄に表示します(下線・変換対象の文節の強調つき)
- 変換候補のリストをゲーム内に表示します(OS の候補ウィンドウに戻すことも可能)
- テキスト入力欄にフォーカスがあるときだけ IME を有効にするため、通常のプレイ中は WASD などの操作に影響しません
- Windows 標準の IME 機能のみを使用し、ネイティブライブラリは同梱していません(つまりいつもに近い変換をできます)

## 対応する入力欄
- Minecraft 標準の入力欄(チャット、金床の名前入力、検索欄など `EditBox` を使うもの)
- 追加でFTB Library を使う入力欄にも対応(FTB Quests のアイテム検索、クエスト説明文の編集など)

## 動作環境
- Minecraft 1.20.1 / Forge 47 以降
- Windows(x64)。他の OS では何もしません
- client_sideなのでサーバーに導入する必要はありません

## 注意
- CaramelChat など、同じくウィンドウの IME を扱う Mod と競合します。同時に導入しないでください
- Modern UI が独自に描画する入力欄(Modern UI 自身の画面)には対応していません(動作自体はするように互換性を入れてます)

## 設定
初回起動後に `config/nihongo_nyuryoku-client.toml` が生成されます。

| 項目 | 既定値 | 説明 |
| --- | --- | --- |
| `hideSystemComposition` | false | true にすると OS 標準の変換ウィンドウを隠します。IME によっては候補ウィンドウごと消える場合があります |
| `drawInlinePreedit` | true | 変換中の文字をゲーム内に描画します。OS の変換ウィンドウと重なって見づらい場合は false にしてください |
| `drawInlineCandidates` | true | 候補リストをゲーム内に描画し、OS の候補ウィンドウは隠します。false で OS の候補ウィンドウに戻します |
| `candidateStyle` | POSITION | 候補ウィンドウの位置の伝え方(`POSITION` / `EXCLUDE`) |
| `debugLog` | false | IME のメッセージやフォーカス変更を `latest.log` に出力します(最大500行)。名前の通りデバッグ用 |

設定の変更後はゲームを再起動するか、configuredなどを使用してください。
configuredなどの設定modでの変更が再起動なしで反映されるかの確認は行ってません。

## ビルド方法
1. JDK 17 を用意する
2. Forge 1.20.1 の MDK から `gradlew`、`gradlew.bat`、`gradle/` をこのフォルダへコピーする
3. `gradlew build`(PowerShell では `.\gradlew.bat build`)
4. `build/libs/nihongo_nyuryoku-<version>.jar` が生成されます

## ライセンス
MIT License(`LICENSE` を参照)

## 更新履歴
- 0.1.3: LICENSE(MIT)・作者名・`.gitignore` を追加
- 0.1.2: 配布準備
- 0.1.1: Modern UI 環境で変換中の文字・候補リストが表示されない問題を修正
- 0.1.0: 初期版
