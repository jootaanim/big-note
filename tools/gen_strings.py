#!/usr/bin/env python3
"""초간단 큰글씨메모장 문자열 리소스 10개 언어 생성기.

기본(values/, 영어) + values-ko / ja / zh-rTW / es / pt-rBR / de / fr / in / vi.
실행: python3 tools/gen_strings.py
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# Google AdMob 배너 광고 단위 (Simple Big Note · banner_main, pub-4656291081553950) — 2026-12-29 발급.
ADMOB_BANNER_UNIT_ID = "ca-app-pub-4656291081553950/4529747140"
PRIVACY_URL = "https://jootaanim.github.io/big-note/privacy-policy.html"
CONTACT_URL = "https://jootaanim.github.io/big-note/contact.html"
VERSION_LABEL = "v1.0.1"

LANGS = [
    ("values", 0),          # en (default)
    ("values-ko", 1),
    ("values-ja", 2),
    ("values-zh-rTW", 3),
    ("values-es", 4),
    ("values-pt-rBR", 5),
    ("values-de", 6),
    ("values-fr", 7),
    ("values-in", 8),
    ("values-vi", 9),
]

# key: (en, ko, ja, zh-TW, es, pt-BR, de, fr, id, vi)
S = {}


def k(key, *tr):
    assert len(tr) == 10, key
    for t in tr:
        assert t.strip(), key
    S[key] = tr


k("app_name",
  "Simple Big Note", "초간단 큰글씨메모장", "シンプル大文字メモ帳", "簡易大字記事本",
  "Bloc de Notas Grande Simple", "Bloco de Notas Grande", "Einfacher Großtext-Notizblock",
  "Grand Bloc-Notes Simple", "Catatan Huruf Besar Sederhana", "Ghi Chú Chữ Lớn Đơn Giản")

# ── 하단 탭 · 목록 화면 ──
k("tab_notes", "Notes", "메모", "メモ", "記事", "Notas", "Notas", "Notizen", "Notes", "Catatan", "Ghi chú")
k("tab_new", "New Note", "새 메모", "新規メモ", "新增", "Nueva", "Nova", "Neu", "Nouveau", "Baru", "Mới")
k("tab_settings", "Settings", "설정", "設定", "設定", "Ajustes", "Configurações", "Einstellungen", "Paramètres", "Pengaturan", "Cài đặt")

k("search_hint", "Search notes", "메모 검색", "メモを検索", "搜尋記事", "Buscar notas",
  "Pesquisar notas", "Notizen suchen", "Rechercher des notes", "Cari catatan", "Tìm ghi chú")
k("filter_all", "All", "전체", "すべて", "全部", "Todas", "Todas", "Alle", "Tout", "Semua", "Tất cả")
k("filter_pinned", "Pinned", "고정", "固定", "置頂", "Fijadas", "Fixadas", "Angeheftet", "Épinglées",
  "Disematkan", "Đã ghim")

k("color_0", "Blue", "파랑", "青", "藍色", "Azul", "Azul", "Blau", "Bleu", "Biru", "Xanh dương")
k("color_1", "Yellow", "노랑", "黄", "黃色", "Amarillo", "Amarelo", "Gelb", "Jaune", "Kuning", "Vàng")
k("color_2", "Green", "초록", "緑", "綠色", "Verde", "Verde", "Grün", "Vert", "Hijau", "Xanh lá")
k("color_3", "Red", "빨강", "赤", "紅色", "Rojo", "Vermelho", "Rot", "Rouge", "Merah", "Đỏ")
k("color_4", "Purple", "보라", "紫", "紫色", "Morado", "Roxo", "Lila", "Violet", "Ungu", "Tím")

k("empty_title", "No notes yet", "아직 메모가 없어요", "メモはまだありません", "還沒有記事",
  "Aún no hay notas", "Ainda não há notas", "Noch keine Notizen", "Aucune note pour l’instant",
  "Belum ada catatan", "Chưa có ghi chú nào")
k("empty_body", "Write comfortably in big letters on the New Note tab.",
  "새 메모 탭에서 큰 글씨로 편하게 적어 보세요.",
  "新規メモタブで大きな文字で気楽に書いてみましょう。",
  "在「新增」分頁用大字輕鬆寫下吧。",
  "Escribe con comodidad en letra grande en la pestaña Nueva.",
  "Escreva com conforto em letras grandes na aba Nova.",
  "Schreiben Sie bequem in großer Schrift im Tab „Neu“.",
  "Écrivez confortablement en grandes lettres dans l’onglet Nouveau.",
  "Tulis dengan nyaman dalam huruf besar di tab Baru.",
  "Hãy viết thoải mái bằng chữ lớn ở thẻ Mới.")
k("btn_write_new", "Write a new note", "새 메모 쓰기", "新しいメモを書く", "寫新記事",
  "Escribir nota nueva", "Escrever nova nota", "Neue Notiz schreiben", "Écrire une nouvelle note",
  "Tulis catatan baru", "Viết ghi chú mới")
k("search_empty", "No notes match your search", "검색 결과가 없어요", "検索結果がありません",
  "沒有符合的搜尋結果", "No hay resultados", "Nenhum resultado", "Keine Treffer", "Aucun résultat",
  "Tidak ada hasil", "Không có kết quả")

k("card_copy", "Copy", "복사", "コピー", "複製", "Copiar", "Copiar", "Kopieren", "Copier", "Salin", "Sao chép")
k("card_share", "Share", "공유", "共有", "分享", "Compartir", "Compartilhar", "Teilen", "Partager",
  "Bagikan", "Chia sẻ")
k("card_delete", "Delete", "삭제", "削除", "刪除", "Eliminar", "Excluir", "Löschen", "Supprimer",
  "Hapus", "Xóa")
k("btn_cancel", "Cancel", "취소", "キャンセル", "取消", "Cancelar", "Cancelar", "Abbrechen",
  "Annuler", "Batal", "Hủy")
k("toast_copied", "Copied", "복사했어요", "コピーしました", "已複製", "Copiado", "Copiado",
  "Kopiert", "Copié", "Disalin", "Đã sao chép")
k("toast_deleted", "Note deleted", "메모를 삭제했어요", "メモを削除しました", "已刪除記事",
  "Nota eliminada", "Nota excluída", "Notiz gelöscht", "Note supprimée", "Catatan dihapus",
  "Đã xóa ghi chú")
k("delete_confirm_title", "Delete this note?", "메모를 삭제할까요?", "このメモを削除しますか？",
  "要刪除這則記事嗎？", "¿Eliminar esta nota?", "Excluir esta nota?", "Diese Notiz löschen?",
  "Supprimer cette note ?", "Hapus catatan ini?", "Xóa ghi chú này?")
k("delete_confirm_msg", "This can’t be undone.", "삭제한 메모는 되돌릴 수 없어요.",
  "削除したメモは元に戻せません。", "刪除後無法復原。", "No se puede deshacer.",
  "Não é possível desfazer.", "Das lässt sich nicht rückgängig machen.",
  "Cette action est irréversible.", "Tidak dapat dibatalkan.", "Không thể hoàn tác.")

# ── 편집(새 메모) 화면 ──
k("editor_new_title", "New note", "새 메모", "新しいメモ", "新記事", "Nota nueva", "Nova nota",
  "Neue Notiz", "Nouvelle note", "Catatan baru", "Ghi chú mới")
k("editor_edit_title", "Edit note", "메모 편집", "メモを編集", "編輯記事", "Editar nota",
  "Editar nota", "Notiz bearbeiten", "Modifier la note", "Edit catatan", "Sửa ghi chú")
k("title_hint", "Title (optional)", "제목 (선택)", "タイトル（任意）", "標題（選填）",
  "Título (opcional)", "Título (opcional)", "Titel (optional)", "Titre (facultatif)",
  "Judul (opsional)", "Tiêu đề (tùy chọn)")
k("content_hint", "Write your note here", "여기에 메모를 적어 주세요", "ここにメモを書いてください",
  "在這裡寫下記事", "Escribe tu nota aquí", "Escreva sua nota aqui", "Notiz hier schreiben",
  "Écrivez votre note ici", "Tulis catatan di sini", "Viết ghi chú ở đây")
k("btn_font_minus", "A-", "가-", "A-", "A-", "A-", "A-", "A-", "A-", "A-", "A-")
k("btn_font_plus", "A+", "가+", "A+", "A+", "A+", "A+", "A+", "A+", "A+", "A+")
k("font_size_value", "%1$dsp", "%1$dsp", "%1$dsp", "%1$dsp", "%1$dsp", "%1$dsp", "%1$dsp",
  "%1$dsp", "%1$dsp", "%1$dsp")
k("btn_dictate", "Dictate", "받아쓰기", "音声入力", "語音輸入", "Dictar", "Ditar", "Diktieren",
  "Dicter", "Dikte", "Đọc chính tả")
k("btn_read", "Read aloud", "읽기", "読み上げ", "朗讀", "Leer", "Ler", "Vorlesen", "Lire",
  "Bacakan", "Đọc to")
k("btn_checklist", "Checklist", "체크리스트", "チェックリスト", "清單", "Lista", "Lista",
  "Checkliste", "Liste", "Daftar centang", "Danh sách")
k("btn_pin", "Pin", "고정", "固定", "置頂", "Fijar", "Fixar", "Anheften", "Épingler", "Sematkan", "Ghim")
k("saved_status", "Saved automatically", "자동 저장됨", "自動保存済み", "已自動儲存",
  "Guardado automático", "Salvo automaticamente", "Automatisch gespeichert",
  "Enregistré automatiquement", "Tersimpan otomatis", "Đã tự động lưu")
k("dictation_prompt", "Speak now", "말씀하세요", "話してください", "請開始說話", "Habla ahora",
  "Fale agora", "Jetzt sprechen", "Parlez maintenant", "Silakan bicara", "Hãy nói")
k("dictation_unavailable", "Voice dictation isn’t available on this device",
  "이 기기에서 음성 받아쓰기를 사용할 수 없어요", "この端末では音声入力を使えません",
  "此裝置無法使用語音輸入", "El dictado por voz no está disponible en este dispositivo",
  "O ditado por voz não está disponível neste aparelho",
  "Sprachdiktat ist auf diesem Gerät nicht verfügbar",
  "La dictée vocale n’est pas disponible sur cet appareil",
  "Dikte suara tidak tersedia di perangkat ini",
  "Thiết bị này không hỗ trợ đọc chính tả bằng giọng nói")
k("tts_unavailable", "Read aloud isn’t available on this device",
  "이 기기에서 소리 내어 읽기를 사용할 수 없어요", "この端末では読み上げを使えません",
  "此裝置無法使用朗讀", "La lectura en voz alta no está disponible en este dispositivo",
  "A leitura em voz alta não está disponível neste aparelho",
  "Die Sprachausgabe ist auf diesem Gerät nicht verfügbar",
  "La lecture à voix haute n’est pas disponible sur cet appareil",
  "Bacakan tidak tersedia di perangkat ini", "Thiết bị này không hỗ trợ đọc to")
k("checklist_add_hint", "Add a to-do", "할 일 추가", "やることを追加", "新增待辦", "Añadir tarea",
  "Adicionar tarefa", "Aufgabe hinzufügen", "Ajouter une tâche", "Tambah tugas",
  "Thêm việc cần làm")
k("btn_add", "Add", "추가", "追加", "新增", "Añadir", "Adicionar", "Hinzufügen", "Ajouter",
  "Tambah", "Thêm")
k("checklist_empty", "Add your to-dos below", "아래에 할 일을 적어 보세요",
  "下にやることを書いてください", "在下方新增待辦事項", "Añade tus tareas abajo",
  "Adicione suas tarefas abaixo", "Aufgaben unten hinzufügen",
  "Ajoutez vos tâches ci-dessous", "Tambahkan tugas di bawah",
  "Thêm việc cần làm bên dưới")
k("empty_memo_toast", "There’s nothing to read yet", "읽을 메모 내용이 없어요",
  "読み上げる内容がありません", "沒有可朗讀的內容", "No hay nada que leer",
  "Não há nada para ler", "Es gibt noch nichts zum Vorlesen", "Il n’y a rien à lire",
  "Belum ada yang bisa dibacakan", "Chưa có nội dung để đọc")

# ── 설정 화면 ──
k("settings_subtitle", "Big note settings", "큰글씨메모장 설정", "大文字メモ帳の設定",
  "大字記事本設定", "Ajustes de notas grandes", "Configurações do bloco de notas",
  "Einstellungen für Großtext-Notizen", "Paramètres du bloc-notes",
  "Pengaturan catatan besar", "Cài đặt ghi chú chữ lớn")
k("font_size_title", "Default text size", "기본 글자 크기", "基本の文字サイズ", "預設字體大小",
  "Tamaño de letra", "Tamanho da letra", "Standard-Schriftgröße", "Taille du texte",
  "Ukuran huruf", "Cỡ chữ mặc định")
k("font_preview", "This is how your notes will look.", "메모가 이 크기로 보여요",
  "メモはこの大きさで表示されます", "記事會以這個大小顯示", "Así se verán tus notas.",
  "Suas notas aparecerão assim.", "So werden Ihre Notizen angezeigt.",
  "Vos notes s’afficheront ainsi.", "Catatan akan tampil seperti ini.",
  "Ghi chú sẽ hiển thị như thế này.")
k("theme_section", "Theme", "테마", "テーマ", "主題", "Tema", "Tema", "Design", "Thème", "Tema",
  "Giao diện")
k("theme_light", "Light", "라이트", "ライト", "淺色", "Claro", "Claro", "Hell", "Clair", "Terang", "Sáng")
k("theme_dark", "Dark", "다크", "ダーク", "深色", "Oscuro", "Escuro", "Dunkel", "Sombre", "Gelap", "Tối")
k("theme_high_contrast", "High-contrast yellow", "고대비 노랑", "高コントラスト黄", "高對比黃",
  "Amarillo de alto contraste", "Amarelo de alto contraste", "Kontrastgelb", "Jaune contrasté",
  "Kuning kontras tinggi", "Vàng tương phản cao")
k("line_spacing_title", "Line spacing", "줄 간격", "行間", "行距", "Interlineado",
  "Espaçamento entre linhas", "Zeilenabstand", "Interligne", "Jarak baris", "Giãn dòng")
k("line_spacing_narrow", "Narrow", "좁게", "狭い", "緊湊", "Estrecho", "Estreito", "Eng", "Serré",
  "Rapat", "Hẹp")
k("line_spacing_normal", "Normal", "보통", "標準", "標準", "Normal", "Normal", "Normal", "Normal",
  "Normal", "Bình thường")
k("line_spacing_wide", "Wide", "넓게", "広い", "寬鬆", "Amplio", "Largo", "Breit", "Large", "Lebar",
  "Rộng")
k("section_language", "Language", "언어", "言語", "語言", "Idioma", "Idioma", "Sprache", "Langue",
  "Bahasa", "Ngôn ngữ")
k("language_label", "App language", "앱 언어", "アプリの言語", "應用程式語言",
  "Idioma de la app", "Idioma do app", "App-Sprache", "Langue de l’app",
  "Bahasa aplikasi", "Ngôn ngữ ứng dụng")
k("language_system", "System default", "시스템 기본", "システム設定", "系統預設",
  "Predeterminado del sistema", "Padrão do sistema", "Systemstandard",
  "Par défaut du système", "Bawaan sistem", "Mặc định hệ thống")
k("btn_change", "Change", "변경", "変更", "變更", "Cambiar", "Alterar", "Ändern", "Changer",
  "Ubah", "Đổi")
k("dialog_language_title", "Choose language", "언어 선택", "言語を選択", "選擇語言",
  "Elegir idioma", "Escolher idioma", "Sprache wählen", "Choisir la langue", "Pilih bahasa",
  "Chọn ngôn ngữ")
k("section_info", "Info", "정보", "情報", "資訊", "Información", "Informações", "Info", "Infos",
  "Info", "Thông tin")
k("contact_info_title", "Contact & App info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報",
  "聯絡與應用程式資訊", "Contacto e información", "Contato e informações", "Kontakt & App-Info",
  "Contact et infos", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
k("privacy_policy", "Privacy policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策",
  "Política de privacidad", "Política de privacidade", "Datenschutzerklärung",
  "Politique de confidentialité", "Kebijakan privasi", "Chính sách quyền riêng tư")
k("app_version", "App version", "앱 버전", "アプリバージョン", "應用程式版本", "Versión de la app",
  "Versão do app", "App-Version", "Version de l’app", "Versi aplikasi", "Phiên bản ứng dụng")
k("local_only_notice", "Notes and settings are stored only on this device. No sign-up, no login.",
  "메모와 설정은 이 기기 안에만 저장됩니다. 회원가입도 로그인도 없습니다.",
  "メモと設定はこの端末内にのみ保存されます。会員登録もログインもありません。",
  "記事與設定只儲存在這台裝置上。不需註冊，也不需登入。",
  "Las notas y los ajustes se guardan solo en este dispositivo. Sin registro ni inicio de sesión.",
  "Notas e configurações ficam salvas apenas neste aparelho. Sem cadastro nem login.",
  "Notizen und Einstellungen werden nur auf diesem Gerät gespeichert. Keine Anmeldung, kein Konto.",
  "Les notes et réglages sont enregistrés uniquement sur cet appareil. Sans inscription ni connexion.",
  "Catatan dan pengaturan hanya disimpan di perangkat ini. Tanpa pendaftaran, tanpa login.",
  "Ghi chú và cài đặt chỉ được lưu trên thiết bị này. Không cần đăng ký, không cần đăng nhập.")
k("admob_notice", "A Google AdMob banner ad appears at the bottom of the screen.",
  "화면 아래에는 Google AdMob 배너 광고가 표시됩니다.",
  "画面の下部に Google AdMob のバナー広告が表示されます。",
  "畫面下方會顯示 Google AdMob 橫幅廣告。",
  "En la parte inferior de la pantalla se muestra un anuncio de banner de Google AdMob.",
  "Um anúncio em banner do Google AdMob aparece na parte inferior da tela.",
  "Am unteren Bildschirmrand wird eine Google-AdMob-Banneranzeige eingeblendet.",
  "Une bannière publicitaire Google AdMob s’affiche en bas de l’écran.",
  "Iklan banner Google AdMob tampil di bagian bawah layar.",
  "Một quảng cáo biểu ngữ Google AdMob hiển thị ở cuối màn hình.")

# ── 문의하기 · 앱 정보 다이얼로그 ──
k("contact_intro", "Tell us about any question or inconvenience. You can reach us directly below.",
  "궁금한 점이나 불편한 점을 알려 주세요. 아래로 직접 연락하실 수 있어요.",
  "ご不明な点やお困りのことがあればお知らせください。下から直接ご連絡いただけます。",
  "有任何疑問或不便，歡迎告訴我們。可透過下方直接聯絡。",
  "Cuéntanos cualquier duda o inconveniente. Puedes contactarnos directamente abajo.",
  "Conte-nos qualquer dúvida ou problema. Você pode falar conosco diretamente abaixo.",
  "Teilen Sie uns Fragen oder Probleme mit. Sie erreichen uns direkt unten.",
  "Dites-nous votre question ou gêne. Vous pouvez nous joindre directement ci-dessous.",
  "Sampaikan pertanyaan atau kendala Anda. Anda bisa menghubungi kami langsung di bawah.",
  "Hãy cho chúng tôi biết câu hỏi hoặc bất tiện của bạn. Bạn có thể liên hệ trực tiếp bên dưới.")
k("contact_operator_label", "Operator", "운영자", "運営者", "營運者", "Operador", "Operador",
  "Betreiber", "Exploitant", "Operator", "Người vận hành")
k("contact_email_label", "Email", "이메일", "メール", "電子郵件", "Correo", "E-mail", "E-Mail",
  "E-mail", "Email", "Email")
k("contact_open_email", "Send email", "메일 보내기", "メールを送る", "寄送郵件", "Enviar correo",
  "Enviar e-mail", "E-Mail senden", "Envoyer un e-mail", "Kirim email", "Gửi email")
k("contact_copy_email", "Copy email", "이메일 복사", "メールをコピー", "複製郵件", "Copiar correo",
  "Copiar e-mail", "E-Mail kopieren", "Copier l’e-mail", "Salin email", "Sao chép email")
k("contact_copy_done", "Email address copied", "이메일 주소를 복사했어요",
  "メールアドレスをコピーしました", "已複製電子郵件地址", "Correo copiado", "E-mail copiado",
  "E-Mail-Adresse kopiert", "Adresse e-mail copiée", "Alamat email disalin",
  "Đã sao chép địa chỉ email")
k("contact_copy_failed", "Couldn’t copy", "복사하지 못했어요", "コピーできませんでした", "無法複製",
  "No se pudo copiar", "Não foi possível copiar", "Kopieren fehlgeschlagen", "Copie impossible",
  "Gagal menyalin", "Không thể sao chép")
k("contact_page", "Open contact page", "문의하기 페이지 열기", "お問い合わせページを開く",
  "開啟聯絡頁面", "Abrir página de contacto", "Abrir página de contato", "Kontaktseite öffnen",
  "Ouvrir la page de contact", "Buka halaman kontak", "Mở trang liên hệ")
k("btn_close", "Close", "닫기", "閉じる", "關閉", "Cerrar", "Fechar", "Schließen", "Fermer",
  "Tutup", "Đóng")
k("toast_cant_open_browser", "Couldn’t open the browser", "브라우저를 열 수 없어요",
  "ブラウザを開けませんでした", "無法開啟瀏覽器", "No se pudo abrir el navegador",
  "Não foi possível abrir o navegador", "Browser konnte nicht geöffnet werden",
  "Impossible d’ouvrir le navigateur", "Tidak bisa membuka browser",
  "Không thể mở trình duyệt")
k("share_chooser_title", "Share note", "메모 공유", "メモを共有", "分享記事", "Compartir nota",
  "Compartilhar nota", "Notiz teilen", "Partager la note", "Bagikan catatan", "Chia sẻ ghi chú")

# ── 광고 제거 인앱 결제 (remove_ads, v1.0.1) ──
k("remove_ads_title",
  "Remove ads", "광고 제거", "広告を削除", "移除廣告", "Quitar anuncios",
  "Remover anúncios", "Werbung entfernen", "Supprimer les publicités", "Hapus iklan", "Xóa quảng cáo")
k("remove_ads_sub",
  "One purchase removes ads permanently for this Google account. If you reinstall the app, use Restore purchase to bring it back.", "한 번 결제하면 이 Google 계정에서 광고가 영구히 사라져요. 앱을 다시 설치해도 구매 복원으로 되살릴 수 있어요.", "1回の購入で、この Google アカウントの広告が永久に表示されなくなります。アプリを再インストールしても「購入を復元」で戻せます。", "購買一次後，這個 Google 帳號將永久不再顯示廣告。重新安裝 App 後，也可以用「恢復購買」找回。", "Con una sola compra, los anuncios desaparecen para siempre en esta cuenta de Google. Si reinstalas la app, puedes recuperarla con Restaurar compra.",
  "Uma única compra remove os anúncios permanentemente nesta conta do Google. Se reinstalar o app, use Restaurar compra para recuperá-la.", "Ein einmaliger Kauf entfernt die Werbung für dieses Google-Konto dauerhaft. Nach einer Neuinstallation kannst du sie mit „Kauf wiederherstellen“ zurückholen.", "Un seul achat supprime définitivement les publicités pour ce compte Google. Si vous réinstallez l'application, utilisez « Restaurer l'achat » pour le récupérer.", "Sekali beli, iklan hilang permanen untuk akun Google ini. Jika memasang ulang aplikasi, gunakan Pulihkan pembelian untuk mengembalikannya.", "Chỉ cần mua một lần, quảng cáo sẽ biến mất vĩnh viễn trên tài khoản Google này. Nếu cài lại ứng dụng, hãy dùng Khôi phục giao dịch để lấy lại.")
k("remove_ads_button",
  "Remove ads · %1$s", "광고 제거 · %1$s", "広告を削除 · %1$s", "移除廣告 · %1$s", "Quitar anuncios · %1$s",
  "Remover anúncios · %1$s", "Werbung entfernen · %1$s", "Supprimer les publicités · %1$s", "Hapus iklan · %1$s", "Xóa quảng cáo · %1$s")
k("remove_ads_done_badge",
  "Ads removed ✓", "광고 제거 완료 ✓", "広告削除済み ✓", "已移除廣告 ✓", "Anuncios quitados ✓",
  "Anúncios removidos ✓", "Werbung entfernt ✓", "Publicités supprimées ✓", "Iklan dihapus ✓", "Đã xóa quảng cáo ✓")
k("remove_ads_done_sub",
  "Ads are no longer shown.", "광고가 더 이상 표시되지 않아요.", "広告は表示されなくなりました。", "不再顯示廣告。", "Los anuncios ya no se muestran.",
  "Os anúncios não são mais exibidos.", "Es wird keine Werbung mehr angezeigt.", "Les publicités ne sont plus affichées.", "Iklan tidak lagi ditampilkan.", "Quảng cáo không còn hiển thị nữa.")
k("remove_ads_restore",
  "Restore purchase", "구매 복원", "購入を復元", "恢復購買", "Restaurar compra",
  "Restaurar compra", "Kauf wiederherstellen", "Restaurer l'achat", "Pulihkan pembelian", "Khôi phục giao dịch")
k("remove_ads_play_note",
  "Payment is processed through Google Play.", "결제는 Google Play 스토어를 통해 진행돼요.", "お支払いは Google Play で処理されます。", "付款由 Google Play 處理。", "El pago se procesa a través de Google Play.",
  "O pagamento é processado pelo Google Play.", "Die Zahlung wird über Google Play abgewickelt.", "Le paiement est traité par Google Play.", "Pembayaran diproses melalui Google Play.", "Thanh toán được xử lý qua Google Play.")
k("remove_ads_status_connecting",
  "Connecting to Google Play…", "Google Play 스토어에 연결하는 중…", "Google Play に接続中…", "正在連線至 Google Play…", "Conectando con Google Play…",
  "Conectando ao Google Play…", "Verbindung zu Google Play wird hergestellt…", "Connexion à Google Play…", "Menghubungkan ke Google Play…", "Đang kết nối với Google Play…")
k("remove_ads_status_connected",
  "Connected to Google Play.", "Google Play 스토어에 연결됐어요.", "Google Play に接続しました。", "已連線至 Google Play。", "Conectado a Google Play.",
  "Conectado ao Google Play.", "Mit Google Play verbunden.", "Connecté à Google Play.", "Terhubung ke Google Play.", "Đã kết nối với Google Play.")
k("remove_ads_status_unavailable",
  "Google Play is not available right now. Please try again shortly.", "Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.", "現在 Google Play に接続できません。しばらくしてからもう一度お試しください。", "目前無法連線至 Google Play，請稍後再試。", "Google Play no está disponible ahora mismo. Inténtalo de nuevo en unos instantes.",
  "O Google Play não está disponível no momento. Tente novamente em instantes.", "Google Play ist gerade nicht verfügbar. Bitte versuche es in Kürze erneut.", "Google Play n'est pas disponible pour le moment. Réessayez dans un instant.", "Google Play tidak tersedia saat ini. Coba lagi sebentar lagi.", "Google Play hiện không khả dụng. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_product_unavailable",
  "The remove-ads item could not be loaded. Please try again shortly.", "지금은 광고 제거 상품을 불러올 수 없어요. 잠시 후 다시 시도해 주세요.", "現在、広告削除アイテムを読み込めません。しばらくしてからもう一度お試しください。", "目前無法載入移除廣告商品，請稍後再試。", "No se pudo cargar el artículo de quitar anuncios. Inténtalo de nuevo en unos instantes.",
  "Não foi possível carregar o item de remover anúncios. Tente novamente em instantes.", "Das Werbung-entfernen-Produkt konnte nicht geladen werden. Bitte versuche es in Kürze erneut.", "Impossible de charger l'article Supprimer les publicités. Réessayez dans un instant.", "Item hapus iklan tidak dapat dimuat. Coba lagi sebentar lagi.", "Không thể tải mục xóa quảng cáo. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_purchasing",
  "Opening the payment screen…", "결제 화면을 여는 중…", "お支払い画面を開いています…", "正在開啟付款畫面…", "Abriendo la pantalla de pago…",
  "Abrindo a tela de pagamento…", "Zahlungsbildschirm wird geöffnet…", "Ouverture de l'écran de paiement…", "Membuka layar pembayaran…", "Đang mở màn hình thanh toán…")
k("remove_ads_status_pending",
  "Your payment is pending approval. Ads will disappear once approved.", "결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", "購入を承認中です。承認されると広告が自動で消えます。", "正在等待付款核准，核准後廣告會自動消失。", "El pago está pendiente de aprobación. Los anuncios desaparecerán cuando se apruebe.",
  "O pagamento está aguardando aprovação. Os anúncios sumirão quando for aprovado.", "Deine Zahlung wartet auf die Freigabe. Sobald sie freigegeben ist, verschwindet die Werbung.", "Le paiement est en attente de validation. Les publicités disparaîtront une fois validé.", "Pembayaran menunggu persetujuan. Iklan akan hilang setelah disetujui.", "Giao dịch đang chờ phê duyệt. Quảng cáo sẽ biến mất khi được duyệt.")
k("remove_ads_status_purchased",
  "Ads removed.", "광고 제거가 완료됐어요.", "広告の削除が完了しました。", "已移除廣告。", "Anuncios quitados.",
  "Anúncios removidos.", "Werbung entfernt.", "Publicités supprimées.", "Iklan dihapus.", "Đã xóa quảng cáo.")
k("remove_ads_status_restored",
  "Purchase restored.", "기존 구매를 복원했어요.", "以前の購入を復元しました。", "已恢復先前的購買。", "Compra restaurada.",
  "Compra restaurada.", "Kauf wiederhergestellt.", "Achat restauré.", "Pembelian dipulihkan.", "Đã khôi phục giao dịch.")
k("remove_ads_status_restore_empty",
  "No purchase to restore was found.", "복원할 구매 내역이 없어요.", "復元できる購入履歴がありません。", "沒有可恢復的購買紀錄。", "No se encontró ninguna compra para restaurar.",
  "Nenhuma compra para restaurar foi encontrada.", "Kein Kauf zum Wiederherstellen gefunden.", "Aucun achat à restaurer n'a été trouvé.", "Tidak ada pembelian untuk dipulihkan.", "Không tìm thấy giao dịch nào để khôi phục.")
k("remove_ads_status_canceled",
  "Purchase canceled.", "결제가 취소됐어요.", "購入がキャンセルされました。", "已取消購買。", "Compra cancelada.",
  "Compra cancelada.", "Kauf abgebrochen.", "Achat annulé.", "Pembelian dibatalkan.", "Đã hủy giao dịch.")
k("remove_ads_status_failed",
  "The purchase could not be completed. Please try again shortly.", "결제를 완료하지 못했어요. 잠시 후 다시 시도해 주세요.", "購入を完了できませんでした。しばらくしてからもう一度お試しください。", "無法完成購買，請稍後再試。", "No se pudo completar la compra. Inténtalo de nuevo en unos instantes.",
  "Não foi possível concluir a compra. Tente novamente em instantes.", "Der Kauf konnte nicht abgeschlossen werden. Bitte versuche es in Kürze erneut.", "L'achat n'a pas pu être finalisé. Réessayez dans un instant.", "Pembelian tidak dapat diselesaikan. Coba lagi sebentar lagi.", "Không thể hoàn tất giao dịch. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_already_owned",
  "You already own this item. Loading your purchase…", "이미 구매한 상품이에요. 구매 내역을 불러오는 중…", "すでに購入済みの商品です。購入履歴を読み込んでいます…", "您已經購買此商品，正在載入購買紀錄…", "Ya tienes este artículo. Cargando tu compra…",
  "Você já possui este item. Carregando sua compra…", "Du besitzt diesen Artikel bereits. Dein Kauf wird geladen…", "Vous possédez déjà cet article. Chargement de votre achat…", "Anda sudah memiliki item ini. Memuat pembelian…", "Bạn đã sở hữu mục này. Đang tải giao dịch…")

# non-translatable (기본 values/strings.xml 에만 기록)
NON_TRANSLATABLE = [
    ("privacy_policy_url", PRIVACY_URL),
    ("contact_page_url", CONTACT_URL),
    ("admob_banner_unit_id", ADMOB_BANNER_UNIT_ID),
    ("app_version_label", VERSION_LABEL),
    ("operator_name", "psdus"),
    ("contact_email", "psdus0331@gmail.com"),
    ("app_package", "com.jootaanim.bignote"),
]

HEADER = {
    "values": "English (default)",
    "values-ko": "한국어",
    "values-ja": "日本語",
    "values-zh-rTW": "繁體中文",
    "values-es": "Español",
    "values-pt-rBR": "Português (Brasil)",
    "values-de": "Deutsch",
    "values-fr": "Français",
    "values-in": "Bahasa Indonesia",
    "values-vi": "Tiếng Việt",
}


def esc(s: str) -> str:
    return (s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("&lt;", "&lt;"))


def android_escape(s: str) -> str:
    """Android string resource escaping: apostrophes need \\' unless double-quoted."""
    out = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    # 작은따옴표는 이스케이프한다 (리소스 파싱 오류 방지)
    out = out.replace("'", "\\'")
    # 큰따옴표는 그대로 두면 속성처럼 오해될 수 있어 이스케이프
    out = out.replace('"', '\\"')
    return out


def main():
    keys = list(S.keys())
    for i, (folder, idx) in enumerate(LANGS):
        d = os.path.join(RES, folder)
        os.makedirs(d, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>',
                 f"<!-- {HEADER[folder]} -->",
                 "<resources>"]
        if folder == "values":
            for name, value in NON_TRANSLATABLE:
                lines.append(f'    <string name="{name}" translatable="false">{esc(value)}</string>')
        for key in keys:
            lines.append(f'    <string name="{key}">{android_escape(S[key][idx])}</string>')
        lines.append("</resources>")
        with open(os.path.join(d, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
        print(f"wrote {folder}/strings.xml ({len(keys)} keys)")

    # debug 전용 테스트 배너 ID
    dbg = os.path.join(ROOT, "app", "src", "debug", "res", "values")
    os.makedirs(dbg, exist_ok=True)
    with open(os.path.join(dbg, "strings.xml"), "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
                '    <!-- 디버그 빌드 전용 Google 공식 테스트 배너 광고 단위 ID -->\n'
                '    <string name="admob_banner_unit_id" translatable="false">'
                'ca-app-pub-3940256099942544/6300978111</string>\n</resources>\n')
    print("wrote debug/res/values/strings.xml")

    # locales_config.xml
    xd = os.path.join(RES, "xml")
    os.makedirs(xd, exist_ok=True)
    tags = ["en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "in", "vi"]
    body = "\n".join(f'    <locale android:name="{t}" />' for t in tags)
    with open(os.path.join(xd, "locales_config.xml"), "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n'
                '<locale-config xmlns:android="http://schemas.android.com/apk/res/android">\n'
                + body + "\n</locale-config>\n")
    print("wrote xml/locales_config.xml")


if __name__ == "__main__":
    main()
