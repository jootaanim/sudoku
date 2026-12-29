#!/usr/bin/env python3
"""초간단 스도쿠 문자열 리소스 10개 언어 생성기.

기본(values/, 영어) + values-ko / ja / zh-rTW / es / pt-rBR / de / fr / in / vi.
실행: python3 tools/gen_strings.py
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# Google AdMob 배너 광고 단위 (Simple Sudoku · banner_main, pub-4656291081553950)
ADMOB_BANNER_UNIT_ID = "ca-app-pub-4656291081553950/3747982661"
PRIVACY_URL = "https://jootaanim.github.io/sudoku/privacy-policy.html"
CONTACT_URL = "https://jootaanim.github.io/sudoku/contact.html"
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
    S[key] = tr


k("app_name",
  "Simple Sudoku", "초간단 스도쿠", "シンプル数独", "簡易數獨",
  "Sudoku Simple", "Sudoku Simples", "Einfaches Sudoku", "Sudoku Simple",
  "Sudoku Sederhana", "Sudoku Đơn Giản")

# 하단 탭
k("tab_game", "Game", "게임", "ゲーム", "遊戲", "Juego", "Jogo", "Spiel", "Jeu", "Game", "Trò chơi")
k("tab_stats", "Stats", "기록", "記録", "紀錄", "Récords", "Recordes", "Statistik", "Stats", "Statistik", "Kỷ lục")
k("tab_settings", "Settings", "설정", "設定", "設定", "Ajustes", "Configurações", "Einstellungen", "Réglages", "Pengaturan", "Cài đặt")

# 난이도
k("difficulty_easy", "Easy", "쉬움", "やさしい", "簡單", "Fácil", "Fácil", "Leicht", "Facile", "Mudah", "Dễ")
k("difficulty_medium", "Medium", "보통", "ふつう", "中等", "Normal", "Médio", "Mittel", "Moyen", "Sedang", "Trung bình")
k("difficulty_hard", "Hard", "어려움", "むずかしい", "困難", "Difícil", "Difícil", "Schwer", "Difficile", "Sulit", "Khó")
k("difficulty_expert", "Expert", "전문가", "エキスパート", "專家", "Experto", "Especialista", "Experte", "Expert", "Ahli", "Chuyên gia")

k("clues_easy", "42 givens · a relaxed start", "숫자 42개 · 여유 있게 시작", "数字42個・のんびりスタート", "42個提示數字・輕鬆開始",
  "42 números · inicio tranquilo", "42 números · começo tranquilo", "42 Vorgaben · entspannter Start",
  "42 chiffres · départ tranquille", "42 angka · mulai santai", "42 số gợi ý · khởi đầu nhẹ nhàng")
k("clues_medium", "33 givens · great for every day", "숫자 33개 · 매일 풀기 좋은", "数字33個・毎日にちょうどいい", "33個提示數字・每天剛剛好",
  "33 números · para cada día", "33 números · para todo dia", "33 Vorgaben · für jeden Tag",
  "33 chiffres · pour tous les jours", "33 angka · pas untuk harian", "33 số gợi ý · hợp mỗi ngày")
k("clues_hard", "28 givens · needs focus", "숫자 28개 · 집중해서", "数字28個・集中して", "28個提示數字・需要專注",
  "28 números · pide concentración", "28 números · exige foco", "28 Vorgaben · volle Konzentration",
  "28 chiffres · demande de la concentration", "28 angka · butuh fokus", "28 số gợi ý · cần tập trung")
k("clues_expert", "24 givens · a real challenge", "숫자 24개 · 고수만의 도전", "数字24個・上級者向け", "24個提示數字・高手挑戰",
  "24 números · reto de expertos", "24 números · desafio de especialistas", "24 Vorgaben · für Profis",
  "24 chiffres · défi d’expert", "24 angka · tantangan ahli", "24 số gợi ý · thử thách chuyên gia")

k("select_difficulty_title", "Pick a difficulty", "난이도를 골라 주세요", "難易度を選んでください", "請選擇難度",
  "Elige una dificultad", "Escolha a dificuldade", "Wähle einen Schwierigkeitsgrad", "Choisissez une difficulté",
  "Pilih tingkat kesulitan", "Chọn độ khó")
k("select_difficulty_sub", "Every puzzle is freshly made with exactly one answer.",
  "모든 퍼즐은 답이 하나뿐인 새 문제로 만들어져요.",
  "すべてのパズルは答えが1つだけの新しい問題です。",
  "每道題都是全新製作、只有唯一解答。",
  "Cada puzle se crea al momento y tiene una única solución.",
  "Cada quebra-cabeça é criado na hora e tem uma única solução.",
  "Jedes Rätsel wird neu erstellt und hat genau eine Lösung.",
  "Chaque grille est créée à la demande et n’a qu’une seule solution.",
  "Setiap teka-teki dibuat baru dengan satu jawaban.",
  "Mỗi câu đố đều được tạo mới và chỉ có một đáp án.")
k("difficulty_footer_format", "Solved %1$d · Best streak %2$d", "완성한 퍼즐 %1$d · 최고 연승 %2$d",
  "クリア %1$d・最高連勝 %2$d", "完成 %1$d · 最高連勝 %2$d", "Resueltos %1$d · Mejor racha %2$d",
  "Resolvidos %1$d · Melhor sequência %2$d", "Gelöst %1$d · Beste Serie %2$d", "Résolus %1$d · Meilleure série %2$d",
  "Selesai %1$d · Rekor beruntun %2$d", "Đã giải %1$d · Chuỗi tốt nhất %2$d")

# 게임 상태·동작
k("btn_pause", "Pause", "일시정지", "一時停止", "暫停", "Pausa", "Pausar", "Pause", "Pause", "Jeda", "Tạm dừng")
k("btn_new_game", "New game", "새 게임", "新しいゲーム", "新遊戲", "Nueva partida", "Novo jogo", "Neues Spiel", "Nouvelle partie", "Game baru", "Ván mới")
k("btn_new_puzzle", "New puzzle", "새 퍼즐", "新しいパズル", "新題目", "Nuevo puzle", "Novo quebra-cabeça", "Neues Rätsel", "Nouvelle grille", "Teka-teki baru", "Câu đố mới")
k("btn_resume_play", "Resume", "계속하기", "続ける", "繼續", "Continuar", "Continuar", "Weiter", "Reprendre", "Lanjutkan", "Tiếp tục")
k("paused_title", "Paused", "일시정지", "一時停止中", "已暫停", "En pausa", "Pausado", "Pausiert", "En pause", "Dijeda", "Đã tạm dừng")
k("paused_sub", "Take a breath — the timer is stopped.", "잠시 숨을 고르세요. 타이머가 멈춰 있어요.",
  "一息つきましょう。タイマーは止まっています。", "先喘口氣，計時器已暫停。",
  "Respira. El cronómetro está detenido.", "Respire. O cronômetro está pausado.",
  "Durchatmen – die Zeit läuft nicht weiter.", "Respirez – le chrono est arrêté.",
  "Tarik napas — timer berhenti.", "Hít thở sâu — đồng hồ đang dừng.")
k("mistakes_format", "Mistakes %1$d/%2$d", "실수 %1$d/%2$d", "ミス %1$d/%2$d", "失誤 %1$d/%2$d",
  "Errores %1$d/%2$d", "Erros %1$d/%2$d", "Fehler %1$d/%2$d", "Erreurs %1$d/%2$d",
  "Kesalahan %1$d/%2$d", "Lỗi %1$d/%2$d")
k("mistakes_unlimited", "Mistakes %1$d", "실수 %1$d", "ミス %1$d", "失誤 %1$d",
  "Errores %1$d", "Erros %1$d", "Fehler %1$d", "Erreurs %1$d", "Kesalahan %1$d", "Lỗi %1$d")
k("cell_desc", "Row %1$d, column %2$d", "%1$d행 %2$d열", "%1$d行 %2$d列", "第%1$d行 第%2$d列",
  "Fila %1$d, columna %2$d", "Linha %1$d, coluna %2$d", "Zeile %1$d, Spalte %2$d",
  "Ligne %1$d, colonne %2$d", "Baris %1$d, kolom %2$d", "Hàng %1$d, cột %2$d")
k("board_desc", "Sudoku board", "스도쿠 판", "数独ボード", "數獨棋盤", "Tablero de sudoku", "Tabuleiro de sudoku",
  "Sudoku-Feld", "Grille de sudoku", "Papan sudoku", "Bàn sudoku")
k("btn_undo", "Undo", "실행 취소", "元に戻す", "復原", "Deshacer", "Desfazer", "Rückgängig", "Annuler", "Urungkan", "Hoàn tác")
k("btn_erase", "Erase", "지우기", "消す", "清除", "Borrar", "Apagar", "Löschen", "Effacer", "Hapus", "Xóa")
k("btn_notes", "Notes", "메모", "メモ", "筆記", "Notas", "Notas", "Notizen", "Notes", "Catatan", "Ghi chú")
k("btn_hint", "Hint", "힌트", "ヒント", "提示", "Pista", "Dica", "Tipp", "Indice", "Petunjuk", "Gợi ý")

# 안내 메시지
k("toast_select_cell", "Select a cell first", "칸을 먼저 골라 주세요", "先にマスを選んでください", "請先選擇格子",
  "Primero elige una casilla", "Escolha uma célula primeiro", "Bitte zuerst ein Feld wählen",
  "Choisissez d’abord une case", "Pilih kotak dulu", "Hãy chọn một ô trước")
k("toast_cell_locked", "This number was given in the puzzle", "처음부터 주어진 숫자예요",
  "最初から与えられた数字です", "這是題目原本的數字",
  "Este número viene dado en el puzle", "Este número já veio no quebra-cabeça",
  "Diese Zahl ist vorgegeben", "Ce chiffre est donné dans la grille",
  "Angka ini sudah diberikan", "Đây là số có sẵn trong đề")
k("toast_notes_on", "Pencil notes on", "메모 모드를 켰어요", "メモモードをオンにしました", "已開啟筆記模式",
  "Modo notas activado", "Modo notas ativado", "Notizmodus an", "Mode notes activé",
  "Mode catatan aktif", "Đã bật chế độ ghi chú")
k("toast_notes_off", "Pencil notes off", "메모 모드를 껐어요", "メモモードをオフにしました", "已關閉筆記模式",
  "Modo notas desactivado", "Modo notas desativado", "Notizmodus aus", "Mode notes désactivé",
  "Mode catatan nonaktif", "Đã tắt chế độ ghi chú")
k("toast_undo_empty", "Nothing to undo", "되돌릴 내용이 없어요", "元に戻す操作はありません", "沒有可復原的步驟",
  "Nada que deshacer", "Nada para desfazer", "Nichts rückgängig zu machen", "Rien à annuler",
  "Tidak ada yang bisa diurungkan", "Không có gì để hoàn tác")
k("toast_hint_none", "No empty cell left for a hint", "힌트를 줄 빈 칸이 없어요",
  "ヒントを出す空きマスがありません", "沒有可提示的空格",
  "No queda ninguna casilla vacía para una pista", "Não há célula vazia para uma dica",
  "Kein leeres Feld für einen Tipp", "Aucune case vide pour un indice",
  "Tidak ada kotak kosong untuk petunjuk", "Không còn ô trống để gợi ý")
k("toast_hint_added", "Hint filled in", "힌트를 채웠어요", "ヒントを入れました", "已填入提示",
  "Pista rellenada", "Dica preenchida", "Tipp eingetragen", "Indice placé", "Petunjuk diisi", "Đã điền gợi ý")
k("toast_reset_done", "Records reset", "기록을 초기화했어요", "記録をリセットしました", "已重設紀錄",
  "Récords restablecidos", "Recordes redefinidos", "Statistiken zurückgesetzt", "Statistiques réinitialisées",
  "Statistik diatur ulang", "Đã đặt lại kỷ lục")
k("toast_email_copied", "Email copied", "이메일을 복사했어요", "メールアドレスをコピーしました", "已複製電子郵件",
  "Correo copiado", "E-mail copiado", "E-Mail kopiert", "E-mail copié", "Email disalin", "Đã sao chép email")
k("toast_no_mail_app", "No email app found", "메일 앱을 찾을 수 없어요", "メールアプリが見つかりません",
  "找不到郵件應用程式", "No se encontró una app de correo", "Nenhum app de e-mail encontrado",
  "Keine E-Mail-App gefunden", "Aucune application e-mail trouvée", "Aplikasi email tidak ditemukan",
  "Không tìm thấy ứng dụng email")
k("toast_cant_open_browser", "Couldn’t open the browser", "브라우저를 열 수 없어요", "ブラウザを開けませんでした",
  "無法開啟瀏覽器", "No se pudo abrir el navegador", "Não foi possível abrir o navegador",
  "Browser konnte nicht geöffnet werden", "Impossible d’ouvrir le navigateur", "Tidak bisa membuka browser",
  "Không thể mở trình duyệt")

# 대화상자
k("confirm_new_title", "Start a new game?", "새 게임을 시작할까요?", "新しいゲームを始めますか？", "要開始新遊戲嗎？",
  "¿Empezar una nueva partida?", "Começar um novo jogo?", "Neues Spiel starten?", "Commencer une nouvelle partie ?",
  "Mulai game baru?", "Bắt đầu ván mới?")
k("confirm_new_msg", "Your current puzzle will be replaced.", "지금 풀던 퍼즐은 사라져요.", "今のパズルは消えます。",
  "目前的題目將會消失。", "El puzle actual se reemplazará.", "O quebra-cabeça atual será substituído.",
  "Das aktuelle Rätsel wird ersetzt.", "La grille en cours sera remplacée.", "Teka-teki saat ini akan diganti.",
  "Câu đố hiện tại sẽ bị thay thế.")
k("btn_start", "Start", "시작", "開始", "開始", "Empezar", "Começar", "Starten", "Commencer", "Mulai", "Bắt đầu")
k("btn_cancel", "Cancel", "취소", "キャンセル", "取消", "Cancelar", "Cancelar", "Abbrechen", "Annuler", "Batal", "Hủy")
k("btn_close", "Close", "닫기", "閉じる", "關閉", "Cerrar", "Fechar", "Schließen", "Fermer", "Tutup", "Đóng")
k("btn_reset", "Reset", "초기화", "リセット", "重設", "Restablecer", "Redefinir", "Zurücksetzen", "Réinitialiser", "Atur ulang", "Đặt lại")
k("btn_change", "Change", "변경", "変更", "變更", "Cambiar", "Alterar", "Ändern", "Modifier", "Ubah", "Đổi")

# 완성·실패
k("win_title", "Solved!", "완성했어요!", "完成！", "完成！", "¡Resuelto!", "Resolvido!", "Gelöst!", "Résolu !", "Selesai!", "Đã giải xong!")
k("win_msg", "You finished the %1$s puzzle in %2$s.", "%1$s 난이도를 %2$s 만에 풀었어요.",
  "%1$sを%2$sで解きました。", "你在 %2$s 內完成了%1$s題目。",
  "Resolviste el puzle %1$s en %2$s.", "Você resolveu o quebra-cabeça %1$s em %2$s.",
  "Du hast das Rätsel %1$s in %2$s gelöst.", "Vous avez résolu la grille %1$s en %2$s.",
  "Kamu menyelesaikan teka-teki %1$s dalam %2$s.", "Bạn đã giải câu đố %1$s trong %2$s.")
k("win_mistakes_hints", "Mistakes %1$d · Hints %2$d", "실수 %1$d · 힌트 %2$d", "ミス %1$d・ヒント %2$d", "失誤 %1$d · 提示 %2$d",
  "Errores %1$d · Pistas %2$d", "Erros %1$d · Dicas %2$d", "Fehler %1$d · Tipps %2$d", "Erreurs %1$d · Indices %2$d",
  "Kesalahan %1$d · Petunjuk %2$d", "Lỗi %1$d · Gợi ý %2$d")
k("win_new_record", "New best time!", "최고 기록을 갱신했어요!", "自己ベスト更新！", "刷新最佳紀錄！",
  "¡Nuevo mejor tiempo!", "Novo melhor tempo!", "Neue Bestzeit!", "Nouveau meilleur temps !",
  "Rekor waktu baru!", "Thời gian tốt nhất mới!")
k("game_over_title", "Three mistakes", "실수 3번", "ミス3回", "失誤3次", "Tres errores", "Três erros", "Drei Fehler",
  "Trois erreurs", "Tiga kesalahan", "Ba lỗi")
k("game_over_msg", "You reached the mistake limit. Retry this puzzle or start a new one.",
  "실수가 3번 쌓였어요. 이 퍼즐을 다시 하거나 새 퍼즐을 시작하세요.",
  "ミスが3回になりました。このパズルをやり直すか、新しいパズルを始めてください。",
  "失誤已達3次。可以重玩這道題或開始新題目。",
  "Llegaste al límite de errores. Reintenta este puzle o empieza uno nuevo.",
  "Você atingiu o limite de erros. Tente este quebra-cabeça de novo ou comece outro.",
  "Du hast das Fehlerlimit erreicht. Versuche dieses Rätsel noch einmal oder starte ein neues.",
  "Vous avez atteint la limite d’erreurs. Recommencez cette grille ou commencez-en une nouvelle.",
  "Kesalahan sudah mencapai batas. Ulangi teka-teki ini atau mulai yang baru.",
  "Bạn đã chạm giới hạn lỗi. Hãy thử lại câu đố này hoặc bắt đầu câu mới.")
k("btn_retry_puzzle", "Retry this puzzle", "이 퍼즐 다시 하기", "このパズルをやり直す", "重玩這道題",
  "Reintentar este puzle", "Tentar este de novo", "Rätsel neu versuchen", "Refaire cette grille",
  "Ulangi teka-teki ini", "Thử lại câu này")

# 기록 탭
k("stats_subtitle", "Your progress is saved on this device.", "기록은 이 기기에만 저장돼요.",
  "記録はこの端末にだけ保存されます。", "紀錄只儲存在這部裝置。",
  "Tu progreso se guarda en este dispositivo.", "Seu progresso fica salvo neste aparelho.",
  "Dein Fortschritt wird nur auf diesem Gerät gespeichert.", "Votre progression est enregistrée sur cet appareil.",
  "Progresmu tersimpan di perangkat ini.", "Thành tích chỉ lưu trên thiết bị này.")
k("stat_total_clears", "Puzzles solved", "완성한 퍼즐", "クリアしたパズル", "完成的題目",
  "Puzles resueltos", "Quebra-cabeças resolvidos", "Gelöste Rätsel", "Grilles résolues",
  "Teka-teki selesai", "Câu đố đã giải")
k("stat_best_streak", "Best streak", "최고 연승", "最高連勝", "最高連勝", "Mejor racha", "Melhor sequência",
  "Beste Serie", "Meilleure série", "Rekor beruntun", "Chuỗi tốt nhất")
k("stat_clears_format", "Solved %1$d", "완성 %1$d", "クリア %1$d", "完成 %1$d", "Resueltos %1$d", "Resolvidos %1$d",
  "Gelöst %1$d", "Résolues %1$d", "Selesai %1$d", "Đã giải %1$d")
k("stat_best_time", "Best time", "최고 기록", "ベストタイム", "最佳紀錄", "Mejor tiempo", "Melhor tempo",
  "Bestzeit", "Meilleur temps", "Waktu terbaik", "Thời gian tốt nhất")
k("stat_avg_time", "Average time", "평균 시간", "平均タイム", "平均時間", "Tiempo medio", "Tempo médio",
  "Durchschnitt", "Temps moyen", "Rata-rata", "Trung bình")
k("stat_streak_label", "Streak", "연승", "連勝", "連勝", "Racha", "Sequência", "Serie", "Série", "Beruntun", "Chuỗi")
k("stats_hint", "Streak counts consecutive solves without hitting the mistake limit.",
  "연승은 실수 3회로 끝나지 않고 연속으로 완성한 횟수예요.",
  "連勝はミス3回で終わらずに連続でクリアした回数です。",
  "連勝是指沒有因失誤3次而中斷、連續完成的次數。",
  "La racha cuenta las soluciones seguidas sin llegar al límite de errores.",
  "A sequência conta resoluções seguidas sem atingir o limite de erros.",
  "Die Serie zählt aufeinanderfolgende Lösungen ohne Fehlerlimit.",
  "La série compte les grilles résolues d’affilée sans atteindre la limite d’erreurs.",
  "Beruntun menghitung penyelesaian berturut-turut tanpa mencapai batas kesalahan.",
  "Chuỗi tính số lần giải liên tiếp không chạm giới hạn lỗi.")
k("recent_title", "Recent games", "최근 기록", "最近の記録", "最近紀錄", "Partidas recientes", "Jogos recentes",
  "Letzte Spiele", "Parties récentes", "Game terbaru", "Ván gần đây")
k("recent_empty", "No games yet. Solve your first puzzle!", "아직 기록이 없어요. 첫 퍼즐을 풀어 보세요!",
  "まだ記録がありません。最初のパズルを解いてみましょう！", "還沒有紀錄，來解第一道題吧！",
  "Aún no hay partidas. ¡Resuelve tu primer puzle!", "Nenhum jogo ainda. Resolva seu primeiro quebra-cabeça!",
  "Noch keine Spiele. Löse dein erstes Rätsel!", "Aucune partie. Résolvez votre première grille !",
  "Belum ada game. Selesaikan teka-teki pertamamu!", "Chưa có ván nào. Hãy giải câu đố đầu tiên!")
k("recent_meta_format", "Mistakes %1$d · Hints %2$d", "실수 %1$d · 힌트 %2$d", "ミス %1$d・ヒント %2$d", "失誤 %1$d · 提示 %2$d",
  "Errores %1$d · Pistas %2$d", "Erros %1$d · Dicas %2$d", "Fehler %1$d · Tipps %2$d", "Erreurs %1$d · Indices %2$d",
  "Kesalahan %1$d · Petunjuk %2$d", "Lỗi %1$d · Gợi ý %2$d")

# 설정 탭
k("settings_subtitle", "Make it comfortable for you.", "편하게 맞춰 쓰세요.", "自分に合う設定にしましょう。",
  "調成最順手的方式。", "Ajusta la app a tu gusto.", "Deixe do seu jeito.", "Stell es dir passend ein.",
  "Adaptez l’app à votre convenance.", "Atur sesuai kenyamananmu.", "Tùy chỉnh cho thoải mái nhất.")
k("section_appearance", "Display", "화면", "表示", "顯示", "Pantalla", "Tela", "Anzeige", "Affichage", "Tampilan", "Hiển thị")
k("theme_label", "Theme", "테마", "テーマ", "主題", "Tema", "Tema", "Design", "Thème", "Tema", "Giao diện")
k("theme_system", "System", "시스템", "システム", "系統", "Sistema", "Sistema", "System", "Système", "Sistem", "Hệ thống")
k("theme_light", "Light", "라이트", "ライト", "淺色", "Claro", "Claro", "Hell", "Clair", "Terang", "Sáng")
k("theme_dark", "Dark", "다크", "ダーク", "深色", "Oscuro", "Escuro", "Dunkel", "Sombre", "Gelap", "Tối")
k("dialog_theme_title", "Theme", "테마", "テーマ", "主題", "Tema", "Tema", "Design", "Thème", "Tema", "Giao diện")
k("section_game", "Gameplay", "게임", "ゲーム", "遊戲", "Juego", "Jogo", "Spiel", "Jeu", "Permainan", "Trò chơi")
k("setting_show_mistakes", "Show mistakes", "실수 표시", "ミスを表示", "顯示失誤",
  "Mostrar errores", "Mostrar erros", "Fehler anzeigen", "Afficher les erreurs",
  "Tampilkan kesalahan", "Hiển thị lỗi")
k("setting_show_mistakes_sub", "Mark wrong numbers in red and count mistakes.",
  "틀린 숫자를 빨갛게 표시하고 실수를 세어요.", "間違った数字を赤く表示し、ミスを数えます。",
  "把錯誤數字標成紅色並計算失誤。",
  "Marca en rojo los números incorrectos y cuenta los errores.",
  "Marca números errados em vermelho e conta os erros.",
  "Falsche Zahlen rot markieren und Fehler zählen.",
  "Signale les chiffres faux en rouge et compte les erreurs.",
  "Tandai angka salah dengan merah dan hitung kesalahan.",
  "Đánh dấu số sai bằng màu đỏ và đếm lỗi.")
k("setting_mistake_limit", "Limit to 3 mistakes", "실수 3회 제한", "ミス3回まで", "失誤3次上限",
  "Límite de 3 errores", "Limite de 3 erros", "Maximal 3 Fehler", "Limite de 3 erreurs",
  "Batas 3 kesalahan", "Giới hạn 3 lỗi")
k("setting_mistake_limit_sub", "The round ends when you reach 3 mistakes.",
  "실수 3번이면 이번 판이 끝나요.", "ミスが3回に達するとこのラウンドは終了します。",
  "失誤達到3次時，這局就結束。", "La partida termina al llegar a 3 errores.",
  "A partida termina ao atingir 3 erros.", "Die Runde endet bei 3 Fehlern.",
  "La partie s’arrête à 3 erreurs.", "Babak berakhir saat kesalahan mencapai 3.",
  "Ván chơi kết thúc khi bạn mắc 3 lỗi.")
k("setting_highlight_same", "Highlight same numbers", "같은 숫자 강조", "同じ数字を強調", "強調相同數字",
  "Resaltar números iguales", "Destacar números iguais", "Gleiche Zahlen hervorheben",
  "Surligner les mêmes chiffres", "Sorot angka yang sama", "Làm nổi số giống nhau")
k("setting_highlight_same_sub", "Light up every cell with the selected number.",
  "고른 숫자와 같은 칸을 밝게 표시해요.", "選んだ数字と同じマスを明るく表示します。",
  "把與選中數字相同的格子標亮。", "Ilumina todas las casillas con el número seleccionado.",
  "Ilumina as células com o número selecionado.", "Hebt alle Felder mit der gewählten Zahl hervor.",
  "Met en évidence les cases du chiffre sélectionné.", "Terangi semua kotak dengan angka yang dipilih.",
  "Làm sáng các ô có số đang chọn.")
k("setting_vibration", "Vibration", "진동", "振動", "震動", "Vibración", "Vibração", "Vibration", "Vibration", "Getaran", "Rung")
k("setting_vibration_sub", "A light buzz when you enter a wrong number.",
  "틀린 숫자를 넣을 때 살짝 울려요.", "間違った数字を入れると軽く振動します。", "輸入錯誤數字時輕輕震動。",
  "Una vibración corta al escribir un número incorrecto.", "Uma vibração leve ao digitar um número errado.",
  "Ein kurzes Brummen bei einer falschen Zahl.", "Une légère vibration en cas de chiffre erroné.",
  "Getar singkat saat memasukkan angka salah.", "Rung nhẹ khi nhập số sai.")
k("section_language", "Language", "언어", "言語", "語言", "Idioma", "Idioma", "Sprache", "Langue", "Bahasa", "Ngôn ngữ")
k("language_label", "App language", "앱 언어", "アプリの言語", "應用程式語言", "Idioma de la app", "Idioma do app",
  "App-Sprache", "Langue de l’app", "Bahasa aplikasi", "Ngôn ngữ ứng dụng")
k("language_system", "System default", "시스템 기본", "システムに従う", "跟隨系統", "Sistema (predeterminado)",
  "Padrão do sistema", "Systemeinstellung", "Langue du système", "Bawaan sistem", "Theo hệ thống")
k("dialog_language_title", "App language", "앱 언어", "アプリの言語", "應用程式語言", "Idioma de la app", "Idioma do app",
  "App-Sprache", "Langue de l’app", "Bahasa aplikasi", "Ngôn ngữ ứng dụng")

k("section_info", "Help & info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
  "Ayuda e información", "Ajuda e informações", "Hilfe & Info", "Aide et infos", "Bantuan & info", "Trợ giúp & thông tin")
k("contact_open", "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
  "Contacto e información", "Contato e informações", "Kontakt & App-Info", "Contact et infos app",
  "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
k("contact_inline_format", "Operator psdus · psdus0331@gmail.com", "운영자 psdus · psdus0331@gmail.com",
  "運営 psdus・psdus0331@gmail.com", "營運者 psdus · psdus0331@gmail.com",
  "Operador psdus · psdus0331@gmail.com", "Operador psdus · psdus0331@gmail.com",
  "Betreiber psdus · psdus0331@gmail.com", "Éditeur psdus · psdus0331@gmail.com",
  "Operator psdus · psdus0331@gmail.com", "Người vận hành psdus · psdus0331@gmail.com")
k("contact_title", "Contact", "문의하기", "お問い合わせ", "聯絡我們", "Contacto", "Contato", "Kontakt", "Contact", "Kontak", "Liên hệ")
k("contact_operator", "Operator", "운영자", "運営者", "營運者", "Operador", "Operador", "Betreiber", "Éditeur", "Operator", "Người vận hành")
k("contact_email_label", "Email", "이메일", "メール", "電子郵件", "Correo", "E-mail", "E-Mail", "E-mail", "Email", "Email")
k("contact_email_value", "psdus0331@gmail.com", "psdus0331@gmail.com", "psdus0331@gmail.com", "psdus0331@gmail.com",
  "psdus0331@gmail.com", "psdus0331@gmail.com", "psdus0331@gmail.com", "psdus0331@gmail.com",
  "psdus0331@gmail.com", "psdus0331@gmail.com")
k("contact_send_mail", "Send email", "메일 보내기", "メールを送る", "寄送郵件", "Enviar correo", "Enviar e-mail",
  "E-Mail senden", "Envoyer un e-mail", "Kirim email", "Gửi email")
k("contact_copy_email", "Copy email", "이메일 복사", "メールをコピー", "複製電子郵件", "Copiar correo", "Copiar e-mail",
  "E-Mail kopieren", "Copier l’e-mail", "Salin email", "Sao chép email")
k("contact_page", "Contact page", "문의 페이지", "お問い合わせページ", "聯絡頁面", "Página de contacto",
  "Página de contato", "Kontaktseite", "Page de contact", "Halaman kontak", "Trang liên hệ")
k("contact_note", "When reporting a bug, please include your app version and device model.",
  "오류를 알려 주실 때는 앱 버전과 기기 모델을 함께 적어 주세요.",
  "不具合の連絡にはアプリのバージョンと機種名をご記入ください。",
  "回報錯誤時請一併附上應用程式版本與裝置型號。",
  "Al informar de un error, incluye la versión de la app y el modelo del dispositivo.",
  "Ao relatar um erro, inclua a versão do app e o modelo do aparelho.",
  "Bitte bei Fehlermeldungen App-Version und Gerätemodell angeben.",
  "Pour signaler un bug, indiquez la version de l’app et le modèle d’appareil.",
  "Saat melaporkan bug, sertakan versi aplikasi dan model perangkat.",
  "Khi báo lỗi, hãy ghi kèm phiên bản ứng dụng và dòng máy.")
k("contact_mail_subject", "Simple Sudoku inquiry", "초간단 스도쿠 문의", "シンプル数独のお問い合わせ", "簡易數獨聯絡",
  "Consulta sobre Sudoku Simple", "Dúvida sobre Sudoku Simples", "Anfrage zu Einfaches Sudoku",
  "Demande — Sudoku Simple", "Pertanyaan Sudoku Sederhana", "Liên hệ về Sudoku Đơn Giản")
k("privacy_policy", "Privacy Policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策",
  "Política de privacidad", "Política de privacidade", "Datenschutzerklärung", "Politique de confidentialité",
  "Kebijakan privasi", "Chính sách quyền riêng tư")
k("app_version", "App version", "앱 버전", "アプリのバージョン", "應用程式版本", "Versión de la app", "Versão do app",
  "App-Version", "Version de l’app", "Versi aplikasi", "Phiên bản ứng dụng")
k("local_only_notice", "Puzzles, records and settings are kept only on this device and never sent to a server.",
  "퍼즐·기록·설정은 이 기기에만 저장하며 서버로 보내지 않아요.",
  "パズル・記録・設定はこの端末にのみ保存され、サーバーには送信されません。",
  "題目、紀錄與設定只儲存在這部裝置，不會傳送到伺服器。",
  "Los puzles, récords y ajustes se guardan solo en este dispositivo y nunca se envían a un servidor.",
  "Quebra-cabeças, recordes e configurações ficam só neste aparelho e nunca são enviados a um servidor.",
  "Rätsel, Statistiken und Einstellungen werden nur auf diesem Gerät gespeichert und nie an einen Server gesendet.",
  "Grilles, statistiques et réglages restent uniquement sur cet appareil et ne sont jamais envoyés à un serveur.",
  "Teka-teki, statistik, dan pengaturan hanya tersimpan di perangkat ini dan tidak pernah dikirim ke server.",
  "Câu đố, kỷ lục và cài đặt chỉ lưu trên thiết bị này, không bao giờ gửi lên máy chủ.")
k("admob_notice", "Ads at the bottom are served by Google AdMob, and your advertising ID may be used for ad personalization.",
  "하단 광고는 Google AdMob이 게재하며, 광고 맞춤설정에 광고 ID가 사용될 수 있습니다.",
  "画面下部の広告はGoogle AdMobが配信し、広告のパーソナライズに広告IDが使用される場合があります。",
  "底部廣告由 Google AdMob 刊登，廣告個人化可能會使用廣告 ID。",
  "Los anuncios de la parte inferior los muestra Google AdMob y tu ID de publicidad puede usarse para personalizarlos.",
  "Os anúncios na parte inferior são exibidos pelo Google AdMob e seu ID de publicidade pode ser usado para personalização.",
  "Die Anzeigen unten werden von Google AdMob geschaltet; deine Werbe-ID kann für die Personalisierung verwendet werden.",
  "Les publicités en bas sont diffusées par Google AdMob et votre identifiant publicitaire peut servir à la personnalisation.",
  "Iklan di bagian bawah ditayangkan oleh Google AdMob dan ID iklan Anda dapat digunakan untuk personalisasi iklan.",
  "Quảng cáo ở cuối do Google AdMob hiển thị và ID quảng cáo của bạn có thể được dùng để cá nhân hóa quảng cáo.")
k("section_data", "Data", "데이터", "データ", "資料", "Datos", "Dados", "Daten", "Données", "Data", "Dữ liệu")
k("reset_stats_title", "Reset records", "기록 초기화", "記録をリセット", "重設紀錄", "Restablecer récords",
  "Redefinir recordes", "Statistiken zurücksetzen", "Réinitialiser les statistiques",
  "Atur ulang statistik", "Đặt lại kỷ lục")
k("reset_stats_sub", "Delete all solved counts, best times and streaks.", "완성 횟수·최고 기록·연승을 모두 지워요.",
  "クリア回数・ベストタイム・連勝をすべて消します。", "清除所有完成次數、最佳紀錄與連勝。",
  "Borra todos los recuentos, mejores tiempos y rachas.", "Apaga todas as contagens, melhores tempos e sequências.",
  "Löscht alle Zähler, Bestzeiten und Serien.", "Supprime tous les compteurs, meilleurs temps et séries.",
  "Hapus semua jumlah selesai, waktu terbaik, dan beruntun.", "Xóa toàn bộ số lần giải, kỷ lục thời gian và chuỗi.")
k("dialog_reset_stats_title", "Reset records", "기록 초기화", "記録をリセット", "重設紀錄", "Restablecer récords",
  "Redefinir recordes", "Statistiken zurücksetzen", "Réinitialiser les statistiques",
  "Atur ulang statistik", "Đặt lại kỷ lục")
k("dialog_reset_stats_msg", "All records and stats on this device will be deleted. This can’t be undone.",
  "이 기기의 모든 기록과 통계가 삭제돼요. 되돌릴 수 없어요.",
  "この端末の記録と統計がすべて削除されます。元に戻せません。",
  "這部裝置上的所有紀錄與統計都會被刪除，且無法復原。",
  "Se eliminarán todos los récords y estadísticas de este dispositivo. No se puede deshacer.",
  "Todos os recordes e estatísticas deste aparelho serão excluídos. Não dá para desfazer.",
  "Alle Statistiken auf diesem Gerät werden gelöscht. Das kann nicht rückgängig gemacht werden.",
  "Tous les scores et statistiques de cet appareil seront supprimés. Action irréversible.",
  "Semua statistik di perangkat ini akan dihapus. Tidak bisa dibatalkan.",
  "Toàn bộ kỷ lục và thống kê trên máy này sẽ bị xóa. Không thể hoàn tác.")


# ───────────────────────── 인앱 결제: 광고 제거 (remove_ads, ₩2,900 · v1.0.1) ─────────────────────────
# key: (en, ko, ja, zh-TW, es, pt-BR, de, fr, id, vi)
k("remove_ads_title",
  "Remove ads", "광고 제거", "広告を削除", "移除廣告", "Quitar anuncios",
  "Remover anúncios", "Werbung entfernen", "Supprimer les publicités",
  "Hapus iklan", "Xóa quảng cáo")
k("remove_ads_sub",
  "One purchase removes ads permanently for this Google account. If you reinstall the app, use Restore purchase to bring it back.",
  "한 번 결제하면 이 Google 계정에서 광고가 영구히 사라져요. 앱을 다시 설치해도 구매 복원으로 되살릴 수 있어요.",
  "1回の購入で、この Google アカウントの広告が永久に非表示になります。アプリを再インストールしても「購入を復元」で戻せます。",
  "一次購買即可讓這個 Google 帳戶永久不再顯示廣告。重新安裝應用程式後，也可用「還原購買」找回。",
  "Con una sola compra los anuncios desaparecen para siempre en esta cuenta de Google. Si reinstalas la app, usa Restaurar compra para recuperarla.",
  "Uma única compra remove os anúncios para sempre nesta conta Google. Se reinstalar o app, use Restaurar compra para recuperá-la.",
  "Ein einmaliger Kauf entfernt die Werbung für dieses Google-Konto dauerhaft. Bei einer Neuinstallation kannst du sie mit „Kauf wiederherstellen“ zurückholen.",
  "Un seul achat supprime définitivement les publicités pour ce compte Google. Si vous réinstallez l'application, utilisez Restaurer l'achat pour les retrouver.",
  "Satu kali pembelian menghapus iklan secara permanen untuk akun Google ini. Jika Anda menginstal ulang aplikasi, gunakan Pulihkan pembelian untuk mengembalikannya.",
  "Chỉ cần mua một lần là quảng cáo biến mất vĩnh viễn cho tài khoản Google này. Nếu cài lại ứng dụng, hãy dùng Khôi phục giao dịch mua để lấy lại.")
k("remove_ads_button",
  "Remove ads · %1$s", "광고 제거 · %1$s", "広告を削除 · %1$s", "移除廣告 · %1$s", "Quitar anuncios · %1$s",
  "Remover anúncios · %1$s", "Werbung entfernen · %1$s", "Supprimer les publicités · %1$s",
  "Hapus iklan · %1$s", "Xóa quảng cáo · %1$s")
k("remove_ads_done_badge",
  "Ads removed ✓", "광고 제거 완료 ✓", "広告削除完了 ✓", "廣告已移除 ✓", "Anuncios quitados ✓",
  "Anúncios removidos ✓", "Werbung entfernt ✓", "Publicités supprimées ✓",
  "Iklan dihapus ✓", "Đã xóa quảng cáo ✓")
k("remove_ads_done_sub",
  "Ads are no longer shown.", "광고가 더 이상 표시되지 않아요.", "広告は表示されなくなりました。", "廣告將不再顯示。",
  "Los anuncios ya no se muestran.", "Os anúncios não são mais exibidos.", "Es werden keine Anzeigen mehr angezeigt.",
  "Les publicités ne s'affichent plus.", "Iklan tidak lagi ditampilkan.", "Quảng cáo không còn hiển thị nữa.")
k("remove_ads_restore",
  "Restore purchase", "구매 복원", "購入を復元", "還原購買", "Restaurar compra",
  "Restaurar compra", "Kauf wiederherstellen", "Restaurer l'achat",
  "Pulihkan pembelian", "Khôi phục giao dịch mua")
k("remove_ads_play_note",
  "Payment is processed through Google Play.", "결제는 Google Play 스토어를 통해 진행돼요.",
  "お支払いは Google Play で処理されます。", "付款由 Google Play 處理。",
  "El pago se procesa a través de Google Play.", "O pagamento é processado pelo Google Play.",
  "Die Zahlung wird über Google Play abgewickelt.", "Le paiement est traité par Google Play.",
  "Pembayaran diproses melalui Google Play.", "Thanh toán được xử lý qua Google Play.")
k("remove_ads_status_connecting",
  "Connecting to Google Play…", "Google Play 스토어에 연결하는 중…", "Google Play に接続中…", "正在連線至 Google Play…",
  "Conectando con Google Play…", "Conectando ao Google Play…", "Verbindung zu Google Play wird hergestellt…",
  "Connexion à Google Play…", "Menghubungkan ke Google Play…", "Đang kết nối Google Play…")
k("remove_ads_status_connected",
  "Connected to Google Play.", "Google Play 스토어에 연결됐어요.", "Google Play に接続しました。", "已連線至 Google Play。",
  "Conectado a Google Play.", "Conectado ao Google Play.", "Mit Google Play verbunden.",
  "Connecté à Google Play.", "Terhubung ke Google Play.", "Đã kết nối Google Play.")
k("remove_ads_status_unavailable",
  "Google Play is not available right now. Please try again shortly.",
  "Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.",
  "現在 Google Play に接続できません。しばらくしてから再度お試しください。",
  "目前無法連線至 Google Play，請稍後再試。",
  "Google Play no está disponible ahora. Inténtalo de nuevo en un momento.",
  "O Google Play não está disponível agora. Tente novamente em instantes.",
  "Google Play ist gerade nicht verfügbar. Bitte versuche es gleich noch einmal.",
  "Google Play n'est pas disponible pour le moment. Réessayez dans un instant.",
  "Google Play tidak tersedia saat ini. Silakan coba lagi sebentar lagi.",
  "Google Play hiện không khả dụng. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_product_unavailable",
  "The remove-ads item could not be loaded. Please try again shortly.",
  "지금은 광고 제거 상품을 불러올 수 없어요. 잠시 후 다시 시도해 주세요.",
  "現在、広告削除の商品を読み込めません。しばらくしてから再度お試しください。",
  "目前無法載入移除廣告商品，請稍後再試。",
  "No se pudo cargar el producto para quitar anuncios. Inténtalo de nuevo en un momento.",
  "Não foi possível carregar o item de remover anúncios. Tente novamente em instantes.",
  "Das Produkt „Werbung entfernen“ konnte nicht geladen werden. Bitte versuche es gleich noch einmal.",
  "Impossible de charger l'article de suppression des publicités. Réessayez dans un instant.",
  "Item hapus iklan tidak dapat dimuat. Silakan coba lagi sebentar lagi.",
  "Không thể tải sản phẩm xóa quảng cáo. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_purchasing",
  "Opening the payment screen…", "결제 화면을 여는 중…", "支払い画面を開いています…", "正在開啟付款畫面…",
  "Abriendo la pantalla de pago…", "Abrindo a tela de pagamento…", "Zahlungsbildschirm wird geöffnet…",
  "Ouverture de l'écran de paiement…", "Membuka layar pembayaran…", "Đang mở màn hình thanh toán…")
k("remove_ads_status_pending",
  "Your payment is pending approval. Ads will disappear once approved.",
  "결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.",
  "支払いを承認中です。承認されると広告が自動的に消えます。",
  "正在等待付款核准，核准後廣告會自動消失。",
  "Tu pago está pendiente de aprobación. Los anuncios desaparecerán cuando se apruebe.",
  "Seu pagamento está aguardando aprovação. Os anúncios desaparecerão quando for aprovado.",
  "Deine Zahlung wartet auf die Freigabe. Nach der Freigabe verschwindet die Werbung automatisch.",
  "Votre paiement est en attente d'approbation. Les publicités disparaîtront dès qu'il sera approuvé.",
  "Pembayaran Anda menunggu persetujuan. Iklan akan hilang setelah disetujui.",
  "Thanh toán của bạn đang chờ duyệt. Quảng cáo sẽ biến mất sau khi được duyệt.")
k("remove_ads_status_purchased",
  "Ads removed.", "광고 제거가 완료됐어요.", "広告の削除が完了しました。", "已移除廣告。",
  "Anuncios quitados.", "Anúncios removidos.", "Werbung entfernt.",
  "Publicités supprimées.", "Iklan dihapus.", "Đã xóa quảng cáo.")
k("remove_ads_status_restored",
  "Purchase restored.", "기존 구매를 복원했어요.", "以前の購入を復元しました。", "已還原先前的購買。",
  "Compra restaurada.", "Compra restaurada.", "Kauf wiederhergestellt.",
  "Achat restauré.", "Pembelian dipulihkan.", "Đã khôi phục giao dịch mua.")
k("remove_ads_status_restore_empty",
  "No purchase to restore was found.", "복원할 구매 내역이 없어요.", "復元できる購入が見つかりません。", "找不到可還原的購買紀錄。",
  "No se encontró ninguna compra para restaurar.", "Nenhuma compra encontrada para restaurar.",
  "Kein Kauf zum Wiederherstellen gefunden.", "Aucun achat à restaurer n'a été trouvé.",
  "Tidak ada pembelian untuk dipulihkan.", "Không tìm thấy giao dịch mua nào để khôi phục.")
k("remove_ads_status_canceled",
  "Purchase canceled.", "결제가 취소됐어요.", "購入がキャンセルされました。", "已取消購買。",
  "Compra cancelada.", "Compra cancelada.", "Kauf abgebrochen.",
  "Achat annulé.", "Pembelian dibatalkan.", "Đã hủy giao dịch mua.")
k("remove_ads_status_failed",
  "The purchase could not be completed. Please try again shortly.",
  "결제를 완료하지 못했어요. 잠시 후 다시 시도해 주세요.",
  "購入を完了できませんでした。しばらくしてから再度お試しください。",
  "無法完成購買，請稍後再試。",
  "No se pudo completar la compra. Inténtalo de nuevo en un momento.",
  "Não foi possível concluir a compra. Tente novamente em instantes.",
  "Der Kauf konnte nicht abgeschlossen werden. Bitte versuche es gleich noch einmal.",
  "L'achat n'a pas pu être finalisé. Réessayez dans un instant.",
  "Pembelian tidak dapat diselesaikan. Silakan coba lagi sebentar lagi.",
  "Không thể hoàn tất giao dịch mua. Vui lòng thử lại sau giây lát.")
k("remove_ads_status_already_owned",
  "You already own this item. Loading your purchase…",
  "이미 구매한 상품이에요. 구매 내역을 불러오는 중…",
  "すでに購入済みの商品です。購入履歴を読み込み中…",
  "您已擁有此商品，正在載入購買紀錄…",
  "Ya tienes este producto. Cargando tu compra…",
  "Você já possui este item. Carregando sua compra…",
  "Du besitzt diesen Artikel bereits. Dein Kauf wird geladen…",
  "Vous possédez déjà cet article. Chargement de votre achat…",
  "Anda sudah memiliki item ini. Memuat pembelian Anda…",
  "Bạn đã sở hữu sản phẩm này. Đang tải giao dịch mua của bạn…")


def esc(s: str) -> str:
    return (s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
             .replace('"', '\\"').replace("'", "\\'"))


def write_locale(dirname: str, idx: int):
    lines = []
    is_en = idx == 0
    lines.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
    lines.append("<!-- %s -->" % ("English (default)" if is_en else dirname))
    lines.append("<resources>")
    if is_en:
        lines.append(f'    <string name="privacy_policy_url" translatable="false">{PRIVACY_URL}</string>')
        lines.append(f'    <string name="contact_url" translatable="false">{CONTACT_URL}</string>')
        lines.append(f'    <string name="admob_banner_unit_id" translatable="false">{ADMOB_BANNER_UNIT_ID}</string>')
        lines.append(f'    <string name="app_version_label" translatable="false">{VERSION_LABEL}</string>')
    for key, tr in S.items():
        lines.append(f'    <string name="{key}">{esc(tr[idx])}</string>')
    lines.append("</resources>")
    lines.append("")
    out_dir = os.path.join(RES, dirname)
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, "strings.xml"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines))


def main():
    for dirname, idx in LANGS:
        write_locale(dirname, idx)
    print(f"wrote {len(LANGS)} locales x {len(S)} strings")


if __name__ == "__main__":
    main()
