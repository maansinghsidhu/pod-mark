# プライバシーポリシー — PodMark

**発効日:** 2026年12月27日  
**提供者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** maanindersinghsidhu@gmail.com  
**オンラインURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. オフラインファーストのローカルストレージ
PodMarkは、Room (SQLite) および Android DataStore を使用して、あなたの番組、エピソード、タイムスタンプキューマーカー、スポンサー原稿、サムネイルA/Bドラフトをデバイス上にローカル保存します。コアとなる録音キュー、スポンサープロンプターのタイマー、YouTubeチャプターの整形機能は、アカウント不要かつ広告SDKなしで100%オフラインで動作します。

## 2. オプショナルのGoogleログイン & クラウド同期 (Pro)
**スタジオ**画面でマルチデバイスのクラウドバックアップを有効にすることを選択した場合、PodMarkはGoogleログインを備えたAndroid Credential Managerとテナント分離されたFirebase Authentication (`pod-mark-s92ul`) を使用します。同期された番組、エピソード、キュー、スポンサー、サムネイルのデータは、Cloud Firestore (`pod-mark`) 内のプライベートなオーナー専用パスに保存され、第三者や広告主と共有されることは一切ありません。

## 3. オプショナルのAIスタジオ分析 (Pro)
**Gemini 2.5 Flash CTR分析** または **AIブラッシュアップ** を明示的にタップした場合、選択されたタイトル案、キューラベル、またはサムネイルフレームは、要求された分析結果またはブラッシュアップされたチャプタータイトルを返すためだけに、Firebase AI Logicを経由してGoogleのGemini APIに送信されます。

## 4. サブスクリプション & 決済
オプショナルのProサブスクリプション (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) は、Google Play Billingによって排他的に処理されます。Northfield Software LTDがお客様の決済カード情報を受信または保存することはありません。

## 5. データ削除 & サポート
アプリ内のエピソードやキューの削除、またはAndroid設定からのアプリストレージのクリアはいつでも可能です。クラウド同期されたFirestoreレコードの削除をリクエストするには、アカウントのメールアドレスを添えて `maanindersinghsidhu@gmail.com` までメールでお問い合わせください。
