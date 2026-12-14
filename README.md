# Nihongo Nyuryoku(nihongo_nyuryoku)

Minecraft **NeoForge 1.21.1** 用の、Windows の IME を使った日本語入力 Mod です(クライアント専用)。

## 特長
- 変換中の文字をゲーム内の入力欄に表示します(下線・変換対象の文節の強調つき)
- 変換候補のリストをゲーム内に表示します(OS の候補ウィンドウに戻すことも可能)
- テキスト入力欄にフォーカスがあるときだけ IME を有効にするため、通常のプレイ中は WASD などの操作に影響しません
- 半角/全角キーなどで入力モードを切り替えたときに、切り替え前から切り替え後のモードへ滑らかに入れ替わる小さな表示(古い文字は左へ消え、新しい文字は右から左へ現れる)を、一瞬だけ出します
- Windows 標準の IME 機能のみを使用し、ネイティブライブラリは同梱していません

## 対応する入力欄
- Minecraft 標準の入力欄(チャット、金床の名前入力、検索欄など `EditBox` を使うもの)
- FTB Library を使う入力欄(FTB Quests のアイテム検索、クエスト説明文の編集など)
- REI(Roughly Enough Items)の検索欄

## 動作環境
- Minecraft 1.21.1 / NeoForge 21.1 以降(Java 21)
- Windows(x64)。他の OS では何もしません
- クライアント側のみに導入してください(サーバー側は不要です)

## 注意
- Forge 1.20.1 版にある Patchouli の検索欄への対応は、この版には含まれていません(Patchouli の NeoForge 1.21.1 版で動作を確認できていないため)
- CaramelChat など、同じくウィンドウの IME を扱う Mod とは競合する可能性があります。同時に導入しないでください
- Modern UI が独自に描画する入力欄(Modern UI 自身の画面)には対応していません

## 設定
初回起動後に `config/nihongo_nyuryoku-client.toml` が生成されます。
Configured などの設定画面 Mod からも変更できます(各項目の名前と説明は翻訳キーで日本語・英語に対応しています。変更はすぐに反映されます。ただし `hideSystemComposition` と `drawInlineCandidates` は、次に入力欄を選択したときから反映されます)。

| 項目 | 既定値 | 説明 |
| --- | --- | --- |
| `hideSystemComposition` | false | true にすると OS 標準の変換ウィンドウを隠します。IME によっては候補ウィンドウごと消える場合があります |
| `drawInlinePreedit` | true | 変換中の文字をゲーム内に描画します。OS の変換ウィンドウと重なって見づらい場合は false にしてください |
| `drawInlineCandidates` | true | 候補リストをゲーム内に描画し、OS の候補ウィンドウは隠します。false で OS の候補ウィンドウに戻します |
| `candidateStyle` | POSITION | 候補ウィンドウの位置の伝え方(`POSITION` / `EXCLUDE`) |
| `showModeIndicator` | true | 入力モードを切り替えたときに、モード(あ / A など)を入力位置の近くに表示します |
| `modeIndicatorScale` | 0.8 | 入力モード表示の大きさ(1.0 が標準のフォントの大きさ。0.4〜2.0) |
| `debugLog` | false | IME のメッセージやフォーカス変更を `latest.log` に出力します(最大500行)。不具合報告のときに有効にしてください |


## ビルド方法
1. JDK 21 を用意する
2. NeoForge 1.21.1 の MDK から `gradlew`、`gradlew.bat`、`gradle/` をこのフォルダへコピーする(`build.gradle` の `net.neoforged.moddev` のバージョンと `gradle.properties` の `neo_version` も、MDK の値に合わせてよい)
3. `gradlew build`(PowerShell では `.\gradlew.bat build`)
4. `build/libs/nihongo_nyuryoku-neoforge-1.21.1-<version>.jar` が生成されます

## ライセンス
MIT License(`LICENSE` を参照)

## 更新履歴
[CHANGELOG.md](CHANGELOG.md) を参照してください。
