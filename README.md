# Nihongo Nyuryoku(nihongo_nyuryoku)

Minecraft Forge 1.20.1 用の、Windows の IME を使った日本語入力 Mod です(クライアント専用)。

## 特長
- 変換中の文字をゲーム内の入力欄に表示します(下線・変換対象の文節の強調つき)
- 変換候補のリストをゲーム内に表示します(OS の候補ウィンドウに戻すことも可能)
- テキスト入力欄にフォーカスがあるときだけ IME を有効にするため、通常のプレイ中は WASD などの操作に影響しません
- 半角/全角キーなどで入力モードを切り替えたときに、現在のモードを小さく一瞬だけ表示します
- Windows 標準の IME 機能のみを使用し、ネイティブライブラリは同梱していません

## 対応する入力欄
- Minecraft 標準の入力欄(チャット、金床の名前入力、検索欄など `EditBox` を使うもの)
- FTB Library を使う入力欄(FTB Quests のアイテム検索、クエスト説明文の編集など)
- Patchouli のブックの検索欄(カテゴリ・インデックス・履歴の各画面)

## 動作環境
- Minecraft 1.20.1 / Forge 47 以降
- Windows(x64)。他の OS では何もしません
- クライアント側のみに導入してください(サーバー側は不要です)

## 注意
- CaramelChat など、同じくウィンドウの IME を扱う Mod とは競合する可能性があります。同時に導入しないでください
- Modern UI が独自に描画する入力欄(Modern UI 自身の画面)には対応していません

## 設定
初回起動後に `config/nihongo_nyuryoku-client.toml` が生成されます。

| 項目 | 既定値 | 説明 |
| --- | --- | --- |
| `hideSystemComposition` | false | true にすると OS 標準の変換ウィンドウを隠します。IME によっては候補ウィンドウごと消える場合があります |
| `drawInlinePreedit` | true | 変換中の文字をゲーム内に描画します。OS の変換ウィンドウと重なって見づらい場合は false にしてください |
| `drawInlineCandidates` | true | 候補リストをゲーム内に描画し、OS の候補ウィンドウは隠します。false で OS の候補ウィンドウに戻します |
| `candidateStyle` | POSITION | 候補ウィンドウの位置の伝え方(`POSITION` / `EXCLUDE`) |
| `showModeIndicator` | true | 入力モードを切り替えたときに、モード(あ / A など)を入力位置の近くに表示します |
| `debugLog` | false | IME のメッセージやフォーカス変更を `latest.log` に出力します(最大500行)。不具合報告のときに有効にしてください |

設定の変更後はゲームを再起動してください。

## ビルド方法
1. JDK 17 を用意する
2. Forge 1.20.1 の MDK から `gradlew`、`gradlew.bat`、`gradle/` をこのフォルダへコピーする
3. `gradlew build`(PowerShell では `.\gradlew.bat build`)
4. `build/libs/nihongo_nyuryoku-<version>.jar` が生成されます

## ライセンス
MIT License(`LICENSE` を参照)

## 更新履歴
- 0.3.0: 半角/全角キーなどで IME の入力モードを切り替えたとき、その状態(あ / A / カ / ｶ / Ａ)を入力位置の近くに小さく表示する機能を追加
- 0.2.1: 入力欄のフォーカスを毎フレーム設定する Mod(Cloth Config など)向けに、フォーカスのログ出力と変換中状態のクリアを、入力欄が切り替わったときだけ行うように整理
- 0.2.0: Patchouli のブックの検索欄(カテゴリ・インデックス・履歴の各画面)に対応
- 0.1.4: 画面を拡大縮小・移動して入力欄を描画する Mod(Patchouli など)で、変換中の文字・候補リストの位置がずれる問題を修正
- 0.1.3: LICENSE(MIT)・作者名・`.gitignore` を追加
- 0.1.2: 配布準備(デバッグログを既定で無効化、ソースの整理)
- 0.1.1: Modern UI 環境で変換中の文字・候補リストが表示されない問題を修正
- 0.1.0: 初期版
