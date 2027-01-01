#!/usr/bin/env python3
"""초간단 큰글씨메모장 Play Store 등록 문구 10개 언어 생성기.

출력:
  /workspace/downloads/big-note-store-v1.0.1/playstore_listings_10lang.json
  /workspace/downloads/big-note-store-v1.0.1/playstore_listings_10lang.md
제한: 제목 30자, 간단한 설명 80자, 자세한 설명 4,000자, 출시 노트 500자.
"""
import json
import os

STORE = "/workspace/downloads/big-note-store-v1.0.1"
OUT_JSON = os.path.join(STORE, "playstore_listings_10lang.json")
OUT_MD = os.path.join(STORE, "playstore_listings_10lang.md")
PKG = "com.jootaanim.bignote"
VERSION = "1.0.1"
VERSION_CODE = 2
PRIVACY = "https://jootaanim.github.io/big-note/privacy-policy.html"
CONTACT = "https://jootaanim.github.io/big-note/contact.html"
EMAIL = "psdus0331@gmail.com"

LISTINGS = [
    {
        "locale": "ko-KR", "language": "ko", "title": "초간단 큰글씨메모장",
        "short_description": "18~44sp 큰 글씨 메모장. 받아쓰기·읽기, 체크리스트, 자동 저장, 고대비 테마.",
        "full_description": """눈이 편한 큰 글씨로 적는 메모장, 초간단 큰글씨메모장입니다.

가-·가+ 버튼으로 글자를 18~44sp까지 바로 키우고 줄이고, 말로 적고(받아쓰기) 말로 듣고(읽기), 할 일은 체크리스트로 관리하세요. 적는 즉시 자동으로 저장됩니다.

■ 큰 글씨 실시간 조절 (18~44sp)
• 편집 화면 위쪽의 가- / 가+ 버튼으로 보던 메모가 그 자리에서 바로 커지고 작아집니다
• 2sp씩 18~44sp 범위, 보기 편한 크기를 기본 글자 크기로 저장
• 메모 카드와 편집 화면 모두 큰 글씨

■ 검색 · 고정 · 컬러 라벨 10종
• 검색창에 단어만 넣으면 제목과 본문에서 바로 찾기
• 중요한 메모는 고정(핀)해서 목록 맨 위에
• 파랑 · 노랑 · 초록 · 빨강 · 보라 · 분홍 · 주황 · 민트 · 회색 · 갈색 10가지 컬러 라벨로 색깔별 모아 보기
• 메모마다 복사 · 공유 · 삭제 버튼

■ 음성 받아쓰기 · 소리 내어 읽기
• 받아쓰기 버튼을 누르고 말하면 기기의 음성 인식이 글자로 받아 적습니다
• 읽기 버튼을 누르면 제목과 본문을 그 언어의 목소리로 읽어 줍니다
• 10개 언어 지원

■ 체크리스트 모드
• 버튼 한 번으로 메모의 모든 줄이 할 일 목록으로 변합니다
• 큰 체크박스를 눌러 완료 표시, 할 일 추가, 다시 일반 메모로 전환

■ 적는 즉시 자동 저장
• 저장 버튼을 누르지 않아도 입력을 멈추면 자동 저장
• 앱을 닫거나 다른 탭으로 옮겨도 내용이 그대로 남습니다

■ 테마 3종 · 줄 간격 · 10개 언어
• 라이트 · 다크 · 고대비 노랑(검정 바탕에 노란 글씨)
• 줄 간격 좁게 · 보통 · 넓게
• 한국어, 영어, 일본어, 중국어 번체, 스페인어, 포르투갈어(브라질), 독일어, 프랑스어, 인도네시아어, 베트남어 지원, 그 외 언어는 영어로 표시

■ 손가락이 편한 큰 버튼
• 모든 버튼 터치 영역 52dp 이상

■ 개인정보와 저장
• 메모와 설정은 이 기기 안에만 저장되며 외부 서버로 전송하지 않습니다
• 회원가입·로그인·계정이 없습니다
• 화면 아래에는 Google AdMob 배너 광고가 표시되며, 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다
• 개인정보처리방침: https://jootaanim.github.io/big-note/privacy-policy.html

문의: 운영자 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 업데이트 — 메모 컬러 라벨을 10종(파랑·노랑·초록·빨강·보라·분홍·주황·민트·회색·갈색)으로 늘리고 2줄×5개 선택기와 색상별 필터를 정리했습니다",
    },
    {
        "locale": "en-US", "language": "en", "title": "Simple Big Note",
        "short_description": "Big-text notes (18–44sp) with dictation, read-aloud, checklists, and autosave.",
        "full_description": """A memo app made for easy reading in big letters — Simple Big Note.

Make the text bigger or smaller right away with the A- / A+ buttons (18–44sp), write by voice, listen to your notes read aloud, and turn any note into a checklist. Everything saves automatically as you type.

■ Live big text (18–44sp)
• A- / A+ buttons at the top of the editor resize the note you are reading on the spot
• 2sp steps across 18–44sp; save your favorite size as the default
• Big type on both memo cards and the editor

■ Search · Pin · 10 color labels
• Type a word in the search box to find it in titles and bodies instantly
• Pin important notes to the top of the list
• Ten color labels — Blue, Yellow, Green, Red, Purple, Pink, Orange, Mint, Gray, Brown — to filter notes by color
• Copy, Share and Delete buttons on every note

■ Voice dictation · Read aloud
• Tap Dictate and speak: your device's speech recognition turns it into text
• Tap Read aloud to hear the title and body spoken in your language
• Supports 10 languages

■ Checklist mode
• One tap turns every line of a note into a to-do list
• Tap the big checkboxes to mark items done, add new to-dos, or switch back to a normal note

■ Saves automatically as you type
• No save button needed — your note is saved when you pause typing
• Close the app or switch tabs and your text is still there

■ 3 themes · Line spacing · 10 languages
• Light · Dark · High-contrast yellow (yellow letters on black)
• Line spacing: Narrow · Normal · Wide
• Korean, English, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese; other languages fall back to English

■ Easy-to-tap big buttons
• Every button has a touch area of at least 52dp

■ Privacy and storage
• Notes and settings stay only on your device — nothing is sent to a server
• No sign-up, no login, no account
• A Google AdMob banner appears at the bottom; ads use the internet permission and the advertising ID
• Privacy policy: https://jootaanim.github.io/big-note/privacy-policy.html

Contact: developer psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 update — expanded note color labels to 10 (Blue, Yellow, Green, Red, Purple, Pink, Orange, Mint, Gray, Brown) with a 2×5 picker and color filters",
    },
    {
        "locale": "ja-JP", "language": "ja", "title": "シンプル大文字メモ帳",
        "short_description": "18〜44spの大きな文字のメモ帳。音声入力・読み上げ、チェックリスト、自動保存。",
        "full_description": """見やすさを大切にした大きな文字のメモ帳、シンプル大文字メモ帳です。

A-／A+ボタンで文字を18〜44spまでその場で拡大・縮小。音声で書き、読み上げで聞き、やることはチェックリストで管理できます。入力が止まると自動で保存されます。

■ リアルタイムの大きな文字（18〜44sp）
• 編集中の画面上部にあるA-／A+ボタンで、表示中のメモがその場で大きく・小さくなります
• 2sp刻みで18〜44sp、見やすい大きさを標準の文字サイズとして保存
• メモカードも編集画面も大きな文字

■ 検索・固定・10色ラベル
• 検索欄に言葉を入れると、タイトルと本文からすぐに見つかります
• 大事なメモは固定してリストの一番上へ
• 青・黄・緑・赤・紫・ピンク・オレンジ・ミント・グレー・茶色の10色ラベルで色ごとに絞り込み
• メモごとにコピー・共有・削除ボタン

■ 音声入力・読み上げ
• 「音声入力」を押して話すと、端末の音声認識が文字にします
• 「読み上げ」を押すと、タイトルと本文をその言語の声で読み上げます
• 10言語に対応

■ チェックリストモード
• ボタン1つでメモの各行がやることリストに変わります
• 大きなチェックボックスで完了を付け、項目の追加や通常のメモへの切り替えも可能

■ 入力するとすぐ自動保存
• 保存ボタンを押さなくても、入力が止まると自動で保存
• アプリを閉じたりタブを移っても内容はそのまま

■ テーマ3種類・行間・10言語
• ライト・ダーク・高コントラスト黄（黒地に黄色の文字）
• 行間：狭い・標準・広い
• 韓国語、英語、日本語、繁体字中国語、スペイン語、ポルトガル語（ブラジル）、ドイツ語、フランス語、インドネシア語、ベトナム語に対応。その他の言語は英語で表示

■ 押しやすい大きなボタン
• すべてのボタンのタッチ領域は52dp以上

■ プライバシーと保存
• メモと設定はこの端末内にのみ保存され、外部サーバーには送信されません
• 会員登録・ログイン・アカウントはありません
• 画面下部にGoogle AdMobのバナー広告が表示され、広告配信のためにインターネット権限と広告IDを使用します
• プライバシーポリシー：https://jootaanim.github.io/big-note/privacy-policy.html

お問い合わせ：運営者 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 アップデート — メモの色ラベルを10色（青・黄・緑・赤・紫・ピンク・オレンジ・ミント・グレー・茶色）に拡大し、2行×5個の選択画面と色フィルターを整えました",
    },
    {
        "locale": "zh-TW", "language": "zh-TW", "title": "簡易大字記事本",
        "short_description": "18~44sp 大字記事本。語音輸入、朗讀、清單、自動儲存、高對比黃色主題。",
        "full_description": """為輕鬆閱讀而設計的大字記事本——簡易大字記事本。

用 A-／A+ 按鈕立即把字體放大或縮小（18~44sp），用說的寫（語音輸入）、用聽的讀（朗讀），待辦事項用清單管理。打字時自動儲存。

■ 即時大字（18~44sp）
• 編輯畫面頂部的 A-／A+ 按鈕，讓正在看的記事原地放大或縮小
• 以 2sp 為單位，範圍 18~44sp；把順眼的大小存成預設字體大小
• 記事卡片與編輯畫面都是大字

■ 搜尋・置頂・10 種彩色標籤
• 在搜尋欄輸入詞語，立即從標題與內文找到
• 重要記事可置頂在清單最上方
• 藍、黃、綠、紅、紫、粉紅、橘、薄荷、灰、棕 10 種彩色標籤，可依顏色篩選
• 每則記事都有複製、分享、刪除按鈕

■ 語音輸入・朗讀
• 按下語音輸入後說話，裝置的語音辨識會轉成文字
• 按下朗讀，會用該語言的語音讀出標題與內文
• 支援 10 種語言

■ 清單模式
• 按一下按鈕，記事每一行就變成待辦清單
• 輕點大核取方塊標記完成，可新增待辦或切換回一般記事

■ 輸入即自動儲存
• 不必按儲存鍵，停止輸入就會自動儲存
• 關閉應用程式或切換分頁，內容依然保留

■ 3 種主題・行距・10 種語言
• 淺色・深色・高對比黃（黑底黃字）
• 行距：緊湊・標準・寬鬆
• 韓文、英文、日文、繁體中文、西班牙文、葡萄牙文（巴西）、德文、法文、印尼文、越南文；其他語言以英文顯示

■ 好按的大按鈕
• 所有按鈕的觸控區域至少 52dp

■ 隱私與儲存
• 記事與設定只儲存在這台裝置，不會傳送到伺服器
• 不需註冊、不需登入、沒有帳號
• 畫面下方會顯示 Google AdMob 橫幅廣告，廣告使用網路權限與廣告 ID
• 隱私權政策：https://jootaanim.github.io/big-note/privacy-policy.html

聯絡：營運者 psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 更新 — 記事彩色標籤擴充至 10 種（藍、黃、綠、紅、紫、粉紅、橘、薄荷、灰、棕），並提供 2 列×5 個選擇器與顏色篩選",
    },
    {
        "locale": "es-ES", "language": "es", "title": "Bloc de Notas Grande Simple",
        "short_description": "Letra grande (18–44sp): dictado, lectura en voz alta, listas y autoguardado.",
        "full_description": """Un bloc de notas hecho para leer cómodamente en letra grande: Bloc de Notas Grande Simple.

Aumenta o reduce la letra al momento con los botones A- / A+ (18–44sp), escribe hablando (dictado), escucha tus notas en voz alta y convierte cualquier nota en una lista de tareas. Todo se guarda automáticamente mientras escribes.

■ Letra grande en tiempo real (18–44sp)
• Los botones A- / A+ de la parte superior del editor cambian el tamaño de la nota al instante
• Pasos de 2sp entre 18 y 44sp; guarda tu tamaño preferido como predeterminado
• Letra grande tanto en las tarjetas como en el editor

■ Buscar · Fijar · 10 etiquetas de color
• Escribe una palabra en el buscador para encontrarla en títulos y textos
• Fija las notas importantes arriba de la lista
• Diez etiquetas de color — azul, amarillo, verde, rojo, morado, rosa, naranja, menta, gris y marrón — para filtrar
• Botones de copiar, compartir y eliminar en cada nota

■ Dictado por voz · Leer en voz alta
• Pulsa Dictar y habla: el reconocimiento de voz del dispositivo lo convierte en texto
• Pulsa Leer para escuchar el título y el texto en el idioma del dispositivo
• Compatible con 10 idiomas

■ Modo lista de tareas
• Con un toque, cada línea de la nota se convierte en una tarea
• Marca las casillas grandes, añade tareas o vuelve a una nota normal

■ Guardado automático
• No hace falta botón de guardar: la nota se guarda al pausar la escritura
• Cierra la app o cambia de pestaña y el texto sigue ahí

■ 3 temas · Interlineado · 10 idiomas
• Claro · Oscuro · Amarillo de alto contraste (letras amarillas sobre negro)
• Interlineado: estrecho · normal · amplio
• Coreano, inglés, japonés, chino tradicional, español, portugués (Brasil), alemán, francés, indonesio y vietnamita; otros idiomas se muestran en inglés

■ Botones grandes y fáciles de pulsar
• Todos los botones tienen un área táctil de al menos 52dp

■ Privacidad y almacenamiento
• Las notas y los ajustes se guardan solo en tu dispositivo; nada se envía a un servidor
• Sin registro, sin inicio de sesión, sin cuenta
• En la parte inferior se muestra un anuncio de banner de Google AdMob; usa el permiso de internet y el ID de publicidad
• Política de privacidad: https://jootaanim.github.io/big-note/privacy-policy.html

Contacto: operador psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 actualización — etiquetas de color ampliadas a 10 (azul, amarillo, verde, rojo, morado, rosa, naranja, menta, gris y marrón) con selector de 2×5 y filtros por color",
    },
    {
        "locale": "pt-BR", "language": "pt-BR", "title": "Bloco de Notas Grande",
        "short_description": "Letras grandes: ditado, leitura em voz alta, listas e salvamento automático.",
        "full_description": """Um bloco de notas feito para ler com conforto em letras grandes — Bloco de Notas Grande.

Aumente ou diminua a letra na hora com os botões A- / A+ (18–44sp), escreva falando (ditado), ouça suas notas em voz alta e transforme qualquer nota em lista de tarefas. Tudo é salvo automaticamente enquanto você escreve.

■ Letras grandes em tempo real (18–44sp)
• Os botões A- / A+ no topo do editor mudam o tamanho da nota na mesma hora
• Passos de 2sp entre 18 e 44sp; salve o tamanho preferido como padrão
• Letras grandes tanto nos cartões quanto no editor

■ Pesquisar · Fixar · 10 etiquetas de cor
• Digite uma palavra na busca para encontrá-la no título e no texto
• Fixe notas importantes no topo da lista
• Dez etiquetas de cor — azul, amarelo, verde, vermelho, roxo, rosa, laranja, menta, cinza e marrom — para filtrar
• Botões de copiar, compartilhar e excluir em cada nota

■ Ditado por voz · Ler em voz alta
• Toque em Ditar e fale: o reconhecimento de voz do aparelho transforma em texto
• Toque em Ler para ouvir o título e o texto no idioma do aparelho
• Suporte a 10 idiomas

■ Modo lista de tarefas
• Um toque transforma cada linha da nota em uma tarefa
• Marque as caixas grandes, adicione tarefas ou volte para uma nota comum

■ Salva automaticamente enquanto você escreve
• Não precisa de botão de salvar: a nota é salva quando você para de digitar
• Feche o app ou troque de aba e o texto continua lá

■ 3 temas · Espaçamento entre linhas · 10 idiomas
• Claro · Escuro · Amarelo de alto contraste (letras amarelas no preto)
• Espaçamento: estreito · normal · largo
• Coreano, inglês, japonês, chinês tradicional, espanhol, português (Brasil), alemão, francês, indonésio e vietnamita; outros idiomas aparecem em inglês

■ Botões grandes e fáceis de tocar
• Todos os botões têm área de toque de pelo menos 52dp

■ Privacidade e armazenamento
• Notas e configurações ficam só neste aparelho; nada é enviado a um servidor
• Sem cadastro, sem login, sem conta
• Um anúncio em banner do Google AdMob aparece no rodapé; usa a permissão de internet e o ID de publicidade
• Política de privacidade: https://jootaanim.github.io/big-note/privacy-policy.html

Contato: operador psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 atualização — etiquetas de cor ampliadas para 10 (azul, amarelo, verde, vermelho, roxo, rosa, laranja, menta, cinza e marrom) com seletor 2×5 e filtros por cor",
    },
    {
        "locale": "de-DE", "language": "de", "title": "Einfacher Großtext-Notizblock",
        "short_description": "Große Notizen (18–44sp): Diktat, Vorlesen, Checklisten, Autospeicherung.",
        "full_description": """Ein Notizblock, der auf große, gut lesbare Schrift setzt — Einfacher Großtext-Notizblock.

Vergrößern oder verkleinern Sie den Text sofort mit den Tasten A- / A+ (18–44sp), schreiben Sie per Sprache (Diktat), lassen Sie Notizen vorlesen und machen Sie aus jeder Notiz eine Checkliste. Alles wird beim Tippen automatisch gespeichert.

■ Große Schrift in Echtzeit (18–44sp)
• Mit A- / A+ oben im Editor wird die gerade gelesene Notiz sofort größer oder kleiner
• 2sp-Schritte von 18 bis 44sp; die Lieblingsgröße als Standard speichern
• Große Schrift auf Notizkarten und im Editor

■ Suchen · Anheften · 10 Farbetiketten
• Ein Wort in die Suche tippen und es in Titel und Text sofort finden
• Wichtige Notizen oben anheften
• Zehn Farbetiketten — Blau, Gelb, Grün, Rot, Lila, Rosa, Orange, Minze, Grau, Braun — zum Filtern
• Kopieren-, Teilen- und Löschen-Tasten an jeder Notiz

■ Sprachdiktat · Vorlesen
• Auf Diktieren tippen und sprechen: die Spracherkennung des Geräts macht daraus Text
• Auf Vorlesen tippen, um Titel und Text in der Gerätesprache zu hören
• Unterstützt 10 Sprachen

■ Checklisten-Modus
• Ein Tipp macht jede Zeile der Notiz zur Aufgabe
• Große Kästchen antippen, Aufgaben hinzufügen oder zurück zur normalen Notiz wechseln

■ Automatisch beim Tippen speichern
• Keine Speichern-Taste nötig — die Notiz wird gespeichert, sobald die Eingabe pausiert
• App schließen oder Tab wechseln und der Text bleibt erhalten

■ 3 Designs · Zeilenabstand · 10 Sprachen
• Hell · Dunkel · Kontrastgelb (gelbe Schrift auf Schwarz)
• Zeilenabstand: eng · normal · breit
• Koreanisch, Englisch, Japanisch, Traditionelles Chinesisch, Spanisch, Portugiesisch (Brasilien), Deutsch, Französisch, Indonesisch, Vietnamesisch; andere Sprachen erscheinen auf Englisch

■ Große, gut treffbare Tasten
• Alle Tasten haben eine Trefferfläche von mindestens 52dp

■ Datenschutz und Speicherung
• Notizen und Einstellungen werden nur auf diesem Gerät gespeichert — nichts wird an einen Server gesendet
• Keine Anmeldung, kein Konto
• Unten wird eine Google-AdMob-Banneranzeige eingeblendet; sie nutzt Internet-Berechtigung und Werbe-ID
• Datenschutzerklärung: https://jootaanim.github.io/big-note/privacy-policy.html

Kontakt: Betreiber psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 Update — Farbetiketten auf 10 erweitert (Blau, Gelb, Grün, Rot, Lila, Rosa, Orange, Minze, Grau, Braun) mit 2×5-Auswahl und Farbfiltern",
    },
    {
        "locale": "fr-FR", "language": "fr", "title": "Grand Bloc-Notes Simple",
        "short_description": "Grands caractères : dictée, lecture à voix haute, listes, enregistrement auto.",
        "full_description": """Un bloc-notes pensé pour lire confortablement en grands caractères — Grand Bloc-Notes Simple.

Agrandissez ou réduisez le texte tout de suite avec les boutons A- / A+ (18–44sp), écrivez à la voix (dictée), écoutez vos notes à voix haute et transformez n’importe quelle note en liste de tâches. Tout s’enregistre automatiquement pendant la saisie.

■ Grands caractères en temps réel (18–44sp)
• Les boutons A- / A+ en haut de l’éditeur agrandissent ou réduisent la note affichée sur-le-champ
• Par pas de 2sp de 18 à 44sp ; enregistrez la taille préférée comme taille par défaut
• Grands caractères sur les cartes et dans l’éditeur

■ Rechercher · Épingler · 10 étiquettes de couleur
• Tapez un mot dans la recherche pour le trouver dans le titre et le texte
• Épinglez les notes importantes en haut de la liste
• Dix étiquettes — bleu, jaune, vert, rouge, violet, rose, orange, menthe, gris, marron — pour filtrer
• Boutons copier, partager et supprimer sur chaque note

■ Dictée vocale · Lecture à voix haute
• Touchez Dicter et parlez : la reconnaissance vocale de l’appareil écrit le texte
• Touchez Lire pour entendre le titre et le texte dans la langue de l’appareil
• 10 langues prises en charge

■ Mode liste de tâches
• Un seul geste transforme chaque ligne de la note en tâche
• Cochez les grandes cases, ajoutez des tâches ou revenez à une note normale

■ Enregistrement automatique
• Pas de bouton Enregistrer : la note est enregistrée dès que vous arrêtez d’écrire
• Fermez l’app ou changez d’onglet, le texte reste là

■ 3 thèmes · Interligne · 10 langues
• Clair · Sombre · Jaune contrasté (lettres jaunes sur noir)
• Interligne : serré · normal · large
• Coréen, anglais, japonais, chinois traditionnel, espagnol, portugais (Brésil), allemand, français, indonésien, vietnamien ; les autres langues s’affichent en anglais

■ Gros boutons faciles à toucher
• Tous les boutons ont une zone tactile d’au moins 52dp

■ Confidentialité et stockage
• Notes et réglages restent uniquement sur cet appareil — rien n’est envoyé à un serveur
• Sans inscription, sans connexion, sans compte
• Une bannière publicitaire Google AdMob s’affiche en bas ; elle utilise l’autorisation internet et l’identifiant publicitaire
• Politique de confidentialité : https://jootaanim.github.io/big-note/privacy-policy.html

Contact : exploitant psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 mise à jour — étiquettes de couleur portées à 10 (bleu, jaune, vert, rouge, violet, rose, orange, menthe, gris, marron) avec sélecteur 2×5 et filtres par couleur",
    },
    {
        "locale": "id-ID", "language": "in", "title": "Catatan Huruf Besar Sederhana",
        "short_description": "Catatan huruf besar (18–44sp): dikte, bacakan, daftar centang, autosimpan.",
        "full_description": """Aplikasi catatan yang dibuat agar nyaman dibaca dengan huruf besar — Catatan Huruf Besar Sederhana.

Perbesar atau perkecil huruf langsung dengan tombol A- / A+ (18–44sp), tulis dengan suara (dikte), dengarkan catatan dibacakan, dan ubah catatan apa pun menjadi daftar centang. Semuanya tersimpan otomatis saat Anda menulis.

■ Huruf besar langsung (18–44sp)
• Tombol A- / A+ di bagian atas editor langsung mengubah ukuran catatan yang sedang dibaca
• Langkah 2sp dari 18 hingga 44sp; simpan ukuran favorit sebagai bawaan
• Huruf besar di kartu catatan maupun di editor

■ Cari · Sematkan · 10 label warna
• Ketik kata di kotak pencarian untuk menemukannya di judul dan isi
• Sematkan catatan penting di paling atas daftar
• Sepuluh label warna — biru, kuning, hijau, merah, ungu, merah muda, oranye, mint, abu-abu, cokelat — untuk menyaring
• Tombol salin, bagikan, dan hapus di setiap catatan

■ Dikte suara · Bacakan
• Ketuk Dikte lalu bicara: pengenalan suara perangkat mengubahnya menjadi teks
• Ketuk Bacakan untuk mendengar judul dan isi dalam bahasa perangkat
• Mendukung 10 bahasa

■ Mode daftar centang
• Sekali ketuk, setiap baris catatan menjadi daftar tugas
• Ketuk kotak centang besar untuk menandai selesai, tambah tugas, atau kembali ke catatan biasa

■ Simpan otomatis saat menulis
• Tanpa tombol simpan — catatan tersimpan saat Anda berhenti mengetik
• Tutup aplikasi atau pindah tab dan teksnya tetap ada

■ 3 tema · Jarak baris · 10 bahasa
• Terang · Gelap · Kuning kontras tinggi (huruf kuning di atas hitam)
• Jarak baris: rapat · normal · lebar
• Korea, Inggris, Jepang, Mandarin Tradisional, Spanyol, Portugis (Brasil), Jerman, Prancis, Indonesia, Vietnam; bahasa lain tampil dalam bahasa Inggris

■ Tombol besar yang mudah ditekan
• Semua tombol memiliki area sentuh minimal 52dp

■ Privasi dan penyimpanan
• Catatan dan pengaturan hanya disimpan di perangkat ini — tidak dikirim ke server
• Tanpa pendaftaran, tanpa login, tanpa akun
• Iklan banner Google AdMob tampil di bagian bawah; iklan memakai izin internet dan ID iklan
• Kebijakan privasi: https://jootaanim.github.io/big-note/privacy-policy.html

Kontak: operator psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 pembaruan — label warna catatan diperluas menjadi 10 (biru, kuning, hijau, merah, ungu, merah muda, oranye, mint, abu-abu, cokelat) dengan pemilih 2×5 dan filter warna",
    },
    {
        "locale": "vi-VN", "language": "vi", "title": "Ghi Chú Chữ Lớn Đơn Giản",
        "short_description": "Ghi chú chữ lớn (18–44sp): đọc chính tả, đọc to, danh sách, tự động lưu.",
        "full_description": """Ứng dụng ghi chú được làm để đọc thoải mái bằng chữ lớn — Ghi Chú Chữ Lớn Đơn Giản.

Phóng to hoặc thu nhỏ chữ ngay lập tức bằng nút A- / A+ (18–44sp), viết bằng giọng nói (đọc chính tả), nghe đọc to ghi chú và biến bất kỳ ghi chú nào thành danh sách việc cần làm. Mọi thứ được tự động lưu khi bạn nhập.

■ Chữ lớn ngay lập tức (18–44sp)
• Nút A- / A+ ở đầu màn hình soạn thảo thay đổi cỡ chữ của ghi chú đang xem ngay tại chỗ
• Từng bước 2sp trong khoảng 18–44sp; lưu cỡ chữ ưa thích làm mặc định
• Chữ lớn ở cả thẻ ghi chú lẫn màn hình soạn thảo

■ Tìm kiếm · Ghim · 10 nhãn màu
• Nhập một từ vào ô tìm kiếm để thấy ngay trong tiêu đề và nội dung
• Ghim ghi chú quan trọng lên đầu danh sách
• Mười nhãn màu — xanh dương, vàng, xanh lá, đỏ, tím, hồng, cam, bạc hà, xám, nâu — để lọc theo màu
• Mỗi ghi chú có nút sao chép, chia sẻ, xóa

■ Đọc chính tả · Đọc to
• Chạm Đọc chính tả rồi nói: nhận dạng giọng nói của thiết bị sẽ chuyển thành chữ
• Chạm Đọc to để nghe tiêu đề và nội dung bằng giọng của ngôn ngữ thiết bị
• Hỗ trợ 10 ngôn ngữ

■ Chế độ danh sách việc cần làm
• Một lần chạm biến mọi dòng của ghi chú thành danh sách việc
• Chạm ô chọn lớn để đánh dấu xong, thêm việc mới hoặc trở lại ghi chú thường

■ Tự động lưu khi nhập
• Không cần nút lưu — ghi chú được lưu ngay khi bạn ngừng gõ
• Đóng ứng dụng hoặc chuyển thẻ, nội dung vẫn còn đó

■ 3 giao diện · Giãn dòng · 10 ngôn ngữ
• Sáng · Tối · Vàng tương phản cao (chữ vàng trên nền đen)
• Giãn dòng: hẹp · bình thường · rộng
• Hàn, Anh, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brazil), Đức, Pháp, Indonesia, Việt; ngôn ngữ khác hiển thị bằng tiếng Anh

■ Nút lớn dễ bấm
• Mọi nút đều có vùng chạm tối thiểu 52dp

■ Quyền riêng tư và lưu trữ
• Ghi chú và cài đặt chỉ lưu trên thiết bị này — không gửi lên máy chủ
• Không cần đăng ký, không cần đăng nhập, không cần tài khoản
• Quảng cáo biểu ngữ Google AdMob hiển thị ở cuối màn hình; quảng cáo dùng quyền internet và ID quảng cáo
• Chính sách quyền riêng tư: https://jootaanim.github.io/big-note/privacy-policy.html

Liên hệ: người vận hành psdus · psdus0331@gmail.com""",
        "release_notes": "v1.0.1 cập nhật — mở rộng nhãn màu ghi chú lên 10 màu (xanh dương, vàng, xanh lá, đỏ, tím, hồng, cam, bạc hà, xám, nâu) với bảng chọn 2×5 và bộ lọc theo màu",
    },
]

LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}


def main():
    os.makedirs(STORE, exist_ok=True)
    errors = []
    for item in LISTINGS:
        for field, lim in LIMITS.items():
            n = len(item[field])
            if n > lim:
                errors.append(f"{item['locale']} {field} {n} > {lim}")
            if field in ("title", "short_description", "full_description") and n == 0:
                errors.append(f"{item['locale']} {field} empty")
    # 금지 브랜드명 0건
    banned = ["토스", "toss", "피클", "pickle"]
    for item in LISTINGS:
        blob = json.dumps(item, ensure_ascii=False).lower()
        for b in banned:
            if b in blob:
                errors.append(f"{item['locale']} contains banned word: {b}")
    if errors:
        raise SystemExit("LISTING ERRORS:\n" + "\n".join(errors))

    doc = {
        "app": "초간단 큰글씨메모장 (Simple Big Note)",
        "package": PKG,
        "version_name": VERSION,
        "version_code": VERSION_CODE,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY,
        "contact_page_url": CONTACT,
        "contact_email": EMAIL,
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in LISTINGS],
        "listings": LISTINGS,
    }
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)
        f.write("\n")

    md = [f"# {doc['app']} — Play Store 문구 10개 언어 (v{VERSION}, {PKG})", ""]
    md.append(f"- 개인정보처리방침: {PRIVACY}")
    md.append(f"- 문의하기: {CONTACT} · 운영자 psdus · {EMAIL}")
    md.append("")
    for item in LISTINGS:
        md.append(f"## {item['locale']} (`{item['language']}`)")
        md.append(f"- **제목** ({len(item['title'])}/30): {item['title']}")
        md.append(f"- **간단한 설명** ({len(item['short_description'])}/80): {item['short_description']}")
        md.append(f"- **출시 노트** ({len(item['release_notes'])}/500): {item['release_notes']}")
        md.append(f"- **자세한 설명** ({len(item['full_description'])}/4000):")
        md.append("")
        md.append("```")
        md.append(item["full_description"])
        md.append("```")
        md.append("")
    with open(OUT_MD, "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    print("wrote", OUT_JSON, OUT_MD)
    for item in LISTINGS:
        print(f"{item['locale']:6} title={len(item['title']):2} short={len(item['short_description']):2} "
              f"full={len(item['full_description']):4} notes={len(item['release_notes']):3}")


if __name__ == "__main__":
    main()
