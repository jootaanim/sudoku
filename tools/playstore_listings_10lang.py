#!/usr/bin/env python3
"""초간단 스도쿠 Play Store 등록 문구 10개 언어 생성·검증.

출력: /workspace/downloads/sudoku-store-v1.0.0/playstore_listings_10lang.json, .md
"""
import json
import os

OUT_DIR = "/workspace/downloads/sudoku-store-v1.0.0"
PRIVACY_URL = "https://jootaanim.github.io/sudoku/privacy-policy.html"
CONTACT_URL = "https://jootaanim.github.io/sudoku/contact.html"
EMAIL = "psdus0331@gmail.com"
# 금지 브랜드명 (검사용 — 코드에 낱말 그대로 남지 않게 조합)
FORBIDDEN = ["\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle"]

LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}

L = []

# ───────────────────────── 한국어 ─────────────────────────
L.append(dict(
    locale="ko-KR", language="ko",
    title="초간단 스도쿠",
    short_description="4가지 난이도 클래식 스도쿠. 메모·힌트·실행 취소, 이어하기 자동 저장, 광고 최소.",
    full_description="""머리 쓰는 시간의 가장 편한 습관 — 초간단 스도쿠.
군더더기 없이 깔끔한 화면에서 클래식 9×9 스도쿠를 매일 풀어 보세요. 쉬움부터 전문가까지 4가지 난이도, 모든 퍼즐은 답이 정확히 하나뿐인 새 문제로 만들어집니다.

■ 4가지 난이도 · 항상 유일해
• 쉬움(숫자 42개) · 보통(33개) · 어려움(28개) · 전문가(24개)
• 난이도를 고를 때마다 새 퍼즐을 새로 만들고, 답이 정확히 하나인 문제만 출제합니다
• 실력에 맞는 난이도로 시작해 차근차근 올려 보세요

■ 풀기 편한 보드
• 3×3 박스를 굵은 선으로 구분한 선명한 9×9 보드
• 선택한 칸의 행·열·박스와 같은 숫자를 한눈에 밝게 표시(설정에서 끄기 가능)
• 채워 넣은 숫자는 파랑, 주어진 숫자는 검정으로 구분
• 틀린 숫자는 빨간색으로 표시하고 실수를 세어 줍니다(설정에서 끄기 가능)
• 실수 3회 제한 옵션 — 3번 틀리면 이번 판이 끝나고, ‘이 퍼즐 다시 하기’ 또는 새 퍼즐로 이어서 풀 수 있어요
• 숫자 패드에서 9개를 모두 채운 숫자는 자동으로 흐려집니다

■ 메모(연필) 모드 · 실행 취소 · 힌트
• 메모 모드에서 한 칸에 후보 숫자를 3×3 작은 글씨로 적어 둘 수 있어요
• 숫자를 맞게 넣으면 같은 행·열·박스의 메모에서 그 숫자가 저절로 지워집니다
• 실행 취소(Undo)로 몇 수든 되돌리기, 지우기로 칸 비우기
• 막힐 때는 힌트 한 번 — 선택한 빈 칸에 정답을 채워 줍니다

■ 끊겨도 이어서 풀기
• 타이머와 진행 상태를 자동 저장 — 전화가 오거나 앱을 껐다 켜도 풀던 판이 그대로 남아 있어요
• 앱을 떠나면 자동으로 일시정지되어 시간이 흐르지 않습니다
• ‘계속하기’를 누르면 그 자리에서 이어 풀 수 있어요

■ 기록과 통계
• 난이도별 완성 횟수 · 최고 기록 · 평균 시간 · 연승과 최고 연승
• 최근 완성 기록 20판(난이도·시간·실수·힌트 수)
• 기록은 기기에만 저장되며 언제든 초기화할 수 있어요

■ 깔끔한 설정
• 테마: 시스템 · 라이트 · 다크
• 실수 표시 · 실수 3회 제한 · 같은 숫자 강조 · 진동 켜기/끄기
• 앱 언어: 한국어·영어·일본어·중국어 번체·스페인어·포르투갈어(브라질)·독일어·프랑스어·인도네시아어·베트남어 (10개 언어)
• 문의하기(운영자 psdus · psdus0331@gmail.com 열기/복사) · 개인정보처리방침 · 앱 버전

■ 개인정보와 저장
• 퍼즐·기록·설정은 기기 안에만 저장되며 외부 서버로 전송하지 않습니다
• 회원가입·로그인·계정이 없습니다
• 하단에는 Google AdMob 배너 광고가 표시되며, 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다
• 개인정보처리방침: {privacy}
• 문의: {email} · {contact}

※ 초간단 스도쿠는 숫자 퍼즐 게임으로, 점수·순위가 없는 혼자 즐기는 오프라인 게임입니다.""",
    release_notes="v1.0.0 첫 출시 — 4가지 난이도 클래식 스도쿠(유일해 보장), 메모·실행 취소·힌트, 실수 3회 제한, 자동 저장 이어하기, 난이도별 기록·통계, 10개 언어",
))

# ───────────────────────── English ─────────────────────────
L.append(dict(
    locale="en-US", language="en",
    title="Simple Sudoku",
    short_description="Classic 9x9 Sudoku with 4 difficulties, notes, hints, undo, auto-save and stats.",
    full_description="""The most comfortable way to keep a daily Sudoku habit — Simple Sudoku.
Play classic 9x9 Sudoku on a clean, clutter-free board. Four difficulties from Easy to Expert, and every puzzle is freshly made with exactly one answer.

■ Four difficulties · always one unique answer
• Easy (42 givens) · Medium (33) · Hard (28) · Expert (24)
• A new puzzle is generated every time you pick a difficulty, and only puzzles with exactly one solution are used
• Start where you are comfortable and climb up

■ A board that helps you think
• Crisp 9x9 grid with bold 3x3 box borders
• Highlight the selected row, column and box, plus every cell with the same number (can be turned off)
• Numbers you enter are blue; givens are black so they never get mixed up
• Wrong numbers turn red and are counted (can be turned off)
• Optional 3-mistake limit — when you hit 3, the round ends and you can retry the same puzzle or start a new one
• Digits you have placed all 9 times are dimmed on the number pad

■ Pencil notes · undo · hint
• Notes mode lets you pencil candidate digits as a small 3x3 grid inside a cell
• Entering a correct number automatically removes it from notes in the same row, column and box
• Undo as many moves as you like, erase a cell with one tap
• Stuck? A hint fills the correct number into the selected empty cell

■ Pick up where you left off
• Timer and progress are saved automatically — close the app or take a call, and your puzzle is still there
• Leaving the app pauses the game automatically so the timer stops
• Tap Resume and keep solving right where you were

■ Records and stats
• Per difficulty: puzzles solved, best time, average time, current streak and best streak
• Your last 20 solved games (difficulty, time, mistakes, hints)
• Records are stored on your device and can be reset anytime

■ Clean settings
• Theme: System · Light · Dark
• Show mistakes · 3-mistake limit · Highlight same numbers · Vibration
• App language: English, Korean, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese (10 languages)
• Contact (operator psdus · psdus0331@gmail.com — send mail or copy) · Privacy Policy · app version

■ Privacy and storage
• Puzzles, records and settings are kept only on your device and never sent to a server
• No sign-up, no login, no account
• A Google AdMob banner appears at the bottom; internet access and advertising ID are used to serve ads
• Privacy Policy: {privacy}
• Contact: {email} · {contact}

Note: Simple Sudoku is a single-player offline number puzzle game with no scores or leaderboards.""",
    release_notes="v1.0.0 first release — classic 9x9 Sudoku with 4 difficulties (unique solution), notes, undo, hint, 3-mistake limit, auto-save resume, per-difficulty stats, 10 languages",
))

# ───────────────────────── 日本語 ─────────────────────────
L.append(dict(
    locale="ja-JP", language="ja",
    title="シンプル数独",
    short_description="4つの難易度のクラシック数独。メモ・ヒント・元に戻す、自動保存で続きから、統計つき。",
    full_description="""毎日の数独習慣をいちばん気楽に — シンプル数独。
すっきりした画面でクラシックな9×9数独を遊べます。やさしいからエキスパートまで4つの難易度、すべての問題は答えが1つだけの新しい問題です。

■ 4つの難易度・答えは常に1つ
• やさしい（数字42個）・ふつう（33個）・むずかしい（28個）・エキスパート（24個）
• 難易度を選ぶたびに新しい問題を作成し、答えが1つだけの問題だけを出題します
• 実力に合った難易度から始めて、少しずつ上げていけます

■ 考えやすいボード
• 3×3ブロックを太線で区切った見やすい9×9ボード
• 選んだマスの行・列・ブロックと、同じ数字のマスを明るく強調（設定でオフ可）
• 入力した数字は青、最初からある数字は黒で区別
• 間違った数字は赤く表示してミスを数えます（設定でオフ可）
• ミス3回までのオプション — 3回でそのラウンド終了、「このパズルをやり直す」か新しい問題に進めます
• 9個すべて入れた数字は数字パッドで自動的に薄くなります

■ メモ（鉛筆）モード・元に戻す・ヒント
• メモモードでは1マスに候補の数字を3×3の小さな文字で書き込めます
• 正しい数字を入れると、同じ行・列・ブロックのメモからその数字が自動で消えます
• 元に戻すで何手でも戻せ、消すでマスを空に
• 詰まったらヒントを1回 — 選んだ空きマスに正解を入れます

■ 途中でやめても続きから
• タイマーと進行状況を自動保存 — アプリを閉じても続きから解けます
• アプリを離れると自動で一時停止し、時間が止まります
• 「続ける」を押せばそのまま再開

■ 記録と統計
• 難易度ごとのクリア回数・ベストタイム・平均タイム・連勝と最高連勝
• 最近のクリア記録20件（難易度・時間・ミス・ヒント）
• 記録は端末内だけに保存され、いつでもリセットできます

■ すっきりした設定
• テーマ：システム・ライト・ダーク
• ミスを表示・ミス3回まで・同じ数字を強調・振動
• アプリ言語：日本語・英語・韓国語・繁体字中国語・スペイン語・ポルトガル語（ブラジル）・ドイツ語・フランス語・インドネシア語・ベトナム語（10言語）
• お問い合わせ（運営 psdus・psdus0331@gmail.com 送信/コピー）・プライバシーポリシー・バージョン

■ プライバシーと保存
• パズル・記録・設定は端末内にのみ保存され、サーバーには送信されません
• 会員登録・ログイン・アカウント不要
• 画面下部にGoogle AdMobのバナー広告が表示され、広告の配信にインターネット権限と広告IDを使用します
• プライバシーポリシー: {privacy}
• お問い合わせ: {email} · {contact}

※ シンプル数独はスコアやランキングのない、ひとりで楽しむオフライン数字パズルゲームです。""",
    release_notes="v1.0.0 初回リリース — 4難易度のクラシック数独（唯一解保証）、メモ・元に戻す・ヒント、ミス3回制限、自動保存で続きから、難易度別記録・統計、10言語",
))

# ───────────────────────── 繁體中文 ─────────────────────────
L.append(dict(
    locale="zh-TW", language="zh",
    title="簡易數獨",
    short_description="四種難度的經典數獨。筆記、提示、復原，自動儲存可續玩，還有成績統計。",
    full_description="""讓每天的數獨習慣更輕鬆 — 簡易數獨。
在乾淨俐落的畫面中玩經典 9×9 數獨。從簡單到專家共四種難度，每道題目都是全新製作、只有唯一解答。

■ 四種難度・永遠只有一個答案
• 簡單（42 個數字）・中等（33 個）・困難（28 個）・專家（24 個）
• 每次選擇難度都會重新產生題目，只出題答案唯一的題目
• 從適合自己的難度開始，再慢慢往上挑戰

■ 好思考的棋盤
• 以粗線分隔 3×3 宮格的清晰 9×9 棋盤
• 選取的格子會高亮同列、同行、同宮與相同數字（可在設定中關閉）
• 自己填入的數字是藍色，題目原本的數字是黑色，一眼就能分辨
• 錯誤數字會標成紅色並計算失誤次數（可在設定中關閉）
• 可選「失誤 3 次上限」— 滿 3 次這一局就結束，可重玩同一題或開始新題目
• 在數字鍵盤上，九個都已填好的數字會自動變淡

■ 筆記（鉛筆）模式・復原・提示
• 筆記模式可在格子裡用 3×3 小字寫下候選數字
• 填入正確數字後，同行、同列、同宮的筆記會自動刪除該數字
• 復原可退回任意多步，清除可一次清空格子
• 卡住時用一次提示 — 在選取的空白格填入正確答案

■ 中斷也能繼續
• 計時與進度自動儲存 — 關掉 App 再打開，剛才的題目還在
• 離開 App 會自動暫停，時間不會繼續走
• 按「繼續」就能從原位接著解

■ 成績與統計
• 各難度的完成次數・最佳紀錄・平均時間・連勝與最高連勝
• 最近 20 場完成紀錄（難度・時間・失誤・提示）
• 紀錄只儲存在裝置內，可隨時重設

■ 清爽的設定
• 主題：跟隨系統・淺色・深色
• 顯示失誤・失誤 3 次上限・強調相同數字・震動
• 應用程式語言：繁體中文・英文・韓文・日文・西班牙文・葡萄牙文（巴西）・德文・法文・印尼文・越南文（10 種語言）
• 聯絡我們（營運者 psdus・psdus0331@gmail.com 寄信／複製）・隱私權政策・版本

■ 隱私與儲存
• 題目、紀錄與設定只儲存在這部裝置，不會傳送到伺服器
• 不需註冊、登入或帳號
• 畫面底部有 Google AdMob 橫幅廣告，會使用網路權限與廣告 ID 來顯示廣告
• 隱私權政策：{privacy}
• 聯絡：{email} · {contact}

※ 簡易數獨是沒有分數與排行榜的單人離線數字益智遊戲。""",
    release_notes="v1.0.0 首次推出 — 四種難度經典數獨（唯一解保證）、筆記・復原・提示、失誤 3 次上限、自動儲存續玩、各難度成績統計、10 種語言",
))

# ───────────────────────── Español ─────────────────────────
L.append(dict(
    locale="es-ES", language="es",
    title="Sudoku Simple",
    short_description="Sudoku clásico 9x9: 4 niveles, notas, pistas, deshacer y estadísticas.",
    full_description="""La forma más cómoda de mantener tu hábito diario de sudoku — Sudoku Simple.
Juega al sudoku clásico 9x9 en un tablero limpio y sin distracciones. Cuatro dificultades, de Fácil a Experto, y cada puzle se crea al momento con una única solución.

■ Cuatro dificultades · siempre una única solución
• Fácil (42 números) · Normal (33) · Difícil (28) · Experto (24)
• Cada vez que eliges una dificultad se genera un puzle nuevo, y solo se usan los que tienen exactamente una solución
• Empieza en tu nivel y sube poco a poco

■ Un tablero que ayuda a pensar
• Cuadrícula 9x9 nítida con bordes gruesos en las cajas de 3x3
• Se resaltan la fila, la columna y la caja seleccionadas, y todas las casillas del mismo número (se puede desactivar)
• Los números que escribes son azules y los dados son negros, para no confundirlos
• Los números incorrectos se marcan en rojo y cuentan como errores (se puede desactivar)
• Límite opcional de 3 errores: al tercero termina la ronda y puedes reintentar el puzle o empezar otro
• En el teclado, los números ya colocados las 9 veces se ven atenuados

■ Modo notas · deshacer · pista
• El modo notas permite apuntar candidatos como una mini cuadrícula 3x3 dentro de la casilla
• Al poner un número correcto se borra solo de las notas de su fila, columna y caja
• Deshaz tantas jugadas como quieras; borra una casilla con un toque
• ¿Atascado? Una pista coloca la solución en la casilla vacía seleccionada

■ Sigue donde lo dejaste
• El cronómetro y el progreso se guardan solos: cierra la app o atiende una llamada y tu puzle sigue ahí
• Al salir de la app se pausa automáticamente y el tiempo se detiene
• Pulsa Continuar y sigue resolviendo

■ Récords y estadísticas
• Por dificultad: puzles resueltos, mejor tiempo, tiempo medio, racha actual y mejor racha
• Tus últimos 20 puzles resueltos (dificultad, tiempo, errores, pistas)
• Los récords se guardan en tu dispositivo y puedes restablecerlos cuando quieras

■ Ajustes claros
• Tema: Sistema · Claro · Oscuro
• Mostrar errores · Límite de 3 errores · Resaltar números iguales · Vibración
• Idioma de la app: español, inglés, coreano, japonés, chino tradicional, portugués (Brasil), alemán, francés, indonesio, vietnamita (10 idiomas)
• Contacto (operador psdus · psdus0331@gmail.com ― enviar o copiar) · Política de privacidad · versión

■ Privacidad y almacenamiento
• Puzles, récords y ajustes se guardan solo en este dispositivo y nunca se envían a un servidor
• Sin registro, sin inicio de sesión y sin cuenta
• En la parte inferior aparece un anuncio de Google AdMob; se usan el acceso a internet y el ID de publicidad para mostrarlo
• Política de privacidad: {privacy}
• Contacto: {email} · {contact}

Nota: Sudoku Simple es un juego de lógica individual sin conexión, sin puntuaciones ni clasificaciones.""",
    release_notes="v1.0.0 primera versión — sudoku clásico 9x9 con 4 dificultades (solución única), notas, deshacer, pista, límite de 3 errores, autoguardado, estadísticas por dificultad y 10 idiomas",
))

# ───────────────────────── Português (Brasil) ─────────────────────────
L.append(dict(
    locale="pt-BR", language="pt",
    title="Sudoku Simples",
    short_description="Sudoku clássico 9x9: 4 níveis, notas, dica, desfazer e estatísticas.",
    full_description="""O jeito mais confortável de manter seu hábito diário de sudoku — Sudoku Simples.
Jogue sudoku clássico 9x9 em um tabuleiro limpo e sem distrações. Quatro dificuldades, de Fácil a Especialista, e cada quebra-cabeça é criado na hora com uma única solução.

■ Quatro dificuldades · sempre uma única solução
• Fácil (42 números) · Médio (33) · Difícil (28) · Especialista (24)
• Um novo quebra-cabeça é gerado sempre que você escolhe a dificuldade, e só são usados os que têm exatamente uma solução
• Comece no seu nível e avance aos poucos

■ Um tabuleiro que ajuda a pensar
• Grade 9x9 nítida com bordas grossas nas caixas 3x3
• Destaca a linha, a coluna e a caixa selecionadas, além de todas as células com o mesmo número (pode ser desativado)
• Os números que você digita são azuis e os fixos são pretos, para não confundir
• Números errados ficam vermelhos e contam erros (pode ser desativado)
• Limite opcional de 3 erros: ao terceiro, a rodada termina e você pode tentar o mesmo ou começar outro
• No teclado, os números já colocados 9 vezes ficam esmaecidos

■ Modo notas · desfazer · dica
• O modo notas permite anotar candidatos em uma mini grade 3x3 dentro da célula
• Ao inserir um número correto, ele sai sozinho das notas da linha, coluna e caixa
• Desfaça quantas jogadas quiser; apague uma célula com um toque
• Travou? Uma dica preenche a solução na célula vazia selecionada

■ Continue de onde parou
• Cronômetro e progresso são salvos automaticamente: feche o app ou atenda uma ligação e seu quebra-cabeça continua lá
• Ao sair do app o jogo pausa sozinho e o tempo para
• Toque em Continuar e siga de onde estava

■ Recordes e estatísticas
• Por dificuldade: quebra-cabeças resolvidos, melhor tempo, tempo médio, sequência atual e melhor sequência
• Os últimos 20 jogos resolvidos (dificuldade, tempo, erros, dicas)
• Os recordes ficam só neste aparelho e podem ser redefinidos quando quiser

■ Configurações claras
• Tema: Sistema · Claro · Escuro
• Mostrar erros · Limite de 3 erros · Destacar números iguais · Vibração
• Idioma do app: português (Brasil), inglês, coreano, japonês, chinês tradicional, espanhol, alemão, francês, indonésio, vietnamita (10 idiomas)
• Contato (operador psdus · psdus0331@gmail.com — enviar ou copiar) · Política de privacidade · versão

■ Privacidade e armazenamento
• Quebra-cabeças, recordes e configurações ficam só neste aparelho e nunca são enviados a um servidor
• Sem cadastro, sem login e sem conta
• Na parte inferior há um anúncio do Google AdMob; acesso à internet e ID de publicidade são usados para exibi-lo
• Política de privacidade: {privacy}
• Contato: {email} · {contact}

Observação: Sudoku Simples é um jogo de lógica individual e off-line, sem pontuação nem ranking.""",
    release_notes="v1.0.0 lançamento — sudoku clássico 9x9 com 4 dificuldades (solução única), notas, desfazer, dica, limite de 3 erros, salvamento automático, estatísticas por dificuldade e 10 idiomas",
))

# ───────────────────────── Deutsch ─────────────────────────
L.append(dict(
    locale="de-DE", language="de",
    title="Einfaches Sudoku",
    short_description="Klassisches 9x9-Sudoku mit 4 Stufen, Notizen, Tipp, Undo, Statistik.",
    full_description="""Die bequemste Art, täglich Sudoku zu spielen — Einfaches Sudoku.
Spiele klassisches 9x9-Sudoku auf einem klaren Brett ohne Ablenkung. Vier Schwierigkeitsgrade von Leicht bis Experte, und jedes Rätsel wird neu erstellt und hat genau eine Lösung.

■ Vier Schwierigkeitsgrade · immer eine eindeutige Lösung
• Leicht (42 Zahlen) · Mittel (33) · Schwer (28) · Experte (24)
• Bei jeder Wahl eines Schwierigkeitsgrades entsteht ein neues Rätsel, und nur Rätsel mit genau einer Lösung werden verwendet
• Starte passend zu deinem Niveau und steigere dich langsam

■ Ein Brett, das beim Denken hilft
• Klarer 9x9-Raster mit dicken Linien um die 3x3-Blöcke
• Zeile, Spalte und Block der gewählten Zelle sowie alle Felder mit derselben Zahl werden hervorgehoben (abschaltbar)
• Eingetragene Zahlen sind blau, vorgegebene schwarz – so verwechselst du sie nie
• Falsche Zahlen werden rot markiert und als Fehler gezählt (abschaltbar)
• Optionale Grenze von 3 Fehlern: Beim dritten endet die Runde, du kannst das Rätsel neu versuchen oder ein neues starten
• Zahlentasten werden ausgegraut, sobald eine Zahl 9-mal platziert ist

■ Notizmodus · Rückgängig · Tipp
• Im Notizmodus notierst du Kandidaten als kleines 3x3-Raster in der Zelle
• Eine korrekte Zahl wird automatisch aus den Notizen ihrer Zeile, Spalte und ihres Blocks gelöscht
• Rückgängig beliebig oft, Zelle mit einem Tippen löschen
• Hängst du fest? Ein Tipp trägt die Lösung in die gewählte leere Zelle ein

■ Weitermachen, wo du aufgehört hast
• Zeit und Fortschritt werden automatisch gespeichert – App schließen oder Anruf annehmen, dein Rätsel bleibt
• Beim Verlassen der App pausiert das Spiel automatisch und die Zeit stoppt
• Tippe auf Weiter und löse an derselben Stelle weiter

■ Statistiken und Rekorde
• Pro Schwierigkeit: gelöste Rätsel, Bestzeit, Durchschnitt, aktuelle Serie und beste Serie
• Deine letzten 20 gelösten Spiele (Stufe, Zeit, Fehler, Tipps)
• Rekorde werden nur auf dem Gerät gespeichert und lassen sich jederzeit zurücksetzen

■ Klare Einstellungen
• Design: System · Hell · Dunkel
• Fehler anzeigen · Maximal 3 Fehler · Gleiche Zahlen hervorheben · Vibration
• App-Sprache: Deutsch, Englisch, Koreanisch, Japanisch, Chinesisch (traditionell), Spanisch, Portugiesisch (Brasilien), Französisch, Indonesisch, Vietnamesisch (10 Sprachen)
• Kontakt (Betreiber psdus · psdus0331@gmail.com – senden oder kopieren) · Datenschutzerklärung · Version

■ Datenschutz und Speicherung
• Rätsel, Rekorde und Einstellungen liegen nur auf diesem Gerät und werden nie an einen Server gesendet
• Keine Registrierung, kein Login, kein Konto
• Unten erscheint eine Google AdMob-Banneranzeige; Internetzugriff und Werbe-ID werden dafür verwendet
• Datenschutzerklärung: {privacy}
• Kontakt: {email} · {contact}

Hinweis: Einfaches Sudoku ist ein Offline-Zahlenrätsel für eine Person, ohne Punkte oder Ranglisten.""",
    release_notes="v1.0.0 erste Veröffentlichung — klassisches 9x9-Sudoku mit 4 Stufen (eindeutige Lösung), Notizen, Rückgängig, Tipp, 3-Fehler-Grenze, Auto-Speichern, Statistik pro Stufe und 10 Sprachen",
))

# ───────────────────────── Français ─────────────────────────
L.append(dict(
    locale="fr-FR", language="fr",
    title="Sudoku Simple",
    short_description="Sudoku classique 9x9 : 4 niveaux, notes, indice, annuler, statistiques.",
    full_description="""La façon la plus confortable de garder votre habitude quotidienne du sudoku — Sudoku Simple.
Jouez au sudoku classique 9x9 sur une grille claire et sans distraction. Quatre niveaux, de Facile à Expert, et chaque grille est créée à la demande avec une seule solution.

■ Quatre niveaux · toujours une solution unique
• Facile (42 chiffres) · Moyen (33) · Difficile (28) · Expert (24)
• Une nouvelle grille est générée à chaque choix de niveau, et seules les grilles à solution unique sont proposées
• Commencez à votre niveau et progressez petit à petit

■ Une grille qui aide à réfléchir
• Grille 9x9 nette avec bordures épaisses autour des blocs 3x3
• La ligne, la colonne et le bloc sélectionnés ainsi que toutes les cases du même chiffre sont surlignés (désactivable)
• Vos chiffres sont en bleu, ceux donnés en noir pour ne jamais les confondre
• Les chiffres faux passent en rouge et comptent comme erreurs (désactivable)
• Limite optionnelle de 3 erreurs : à la troisième, la partie s’arrête et vous pouvez refaire la grille ou en commencer une autre
• Sur le pavé, les chiffres placés 9 fois sont grisés

■ Mode notes · annuler · indice
• Le mode notes permet d’écrire les candidats dans une mini grille 3x3 à l’intérieur de la case
• Un chiffre correct efface automatiquement ce chiffre des notes de sa ligne, colonne et bloc
• Annulez autant de coups que vous voulez ; effacez une case d’un geste
• Bloqué ? Un indice place la solution dans la case vide sélectionnée

■ Reprenez où vous en étiez
• Chrono et progression sont sauvegardés automatiquement : fermez l’app ou prenez un appel, votre grille reste là
• Quitter l’app met la partie en pause automatiquement et arrête le chrono
• Appuyez sur Reprendre et continuez

■ Statistiques et records
• Par niveau : grilles résolues, meilleur temps, temps moyen, série en cours et meilleure série
• Vos 20 dernières parties résolues (niveau, temps, erreurs, indices)
• Les records restent sur cet appareil et peuvent être réinitialisés à tout moment

■ Réglages clairs
• Thème : Système · Clair · Sombre
• Afficher les erreurs · Limite de 3 erreurs · Surligner les mêmes chiffres · Vibration
• Langue de l’app : français, anglais, coréen, japonais, chinois traditionnel, espagnol, portugais (Brésil), allemand, indonésien, vietnamien (10 langues)
• Contact (éditeur psdus · psdus0331@gmail.com — envoyer ou copier) · Politique de confidentialité · version

■ Confidentialité et stockage
• Grilles, records et réglages restent uniquement sur cet appareil et ne sont jamais envoyés à un serveur
• Sans inscription, sans connexion, sans compte
• Une bannière Google AdMob s’affiche en bas ; l’accès internet et l’identifiant publicitaire servent à l’afficher
• Politique de confidentialité : {privacy}
• Contact : {email} · {contact}

Remarque : Sudoku Simple est un jeu de logique hors ligne pour une personne, sans score ni classement.""",
    release_notes="v1.0.0 première sortie — sudoku classique 9x9 avec 4 niveaux (solution unique), notes, annuler, indice, limite de 3 erreurs, sauvegarde auto, statistiques par niveau et 10 langues",
))

# ───────────────────────── Bahasa Indonesia ─────────────────────────
L.append(dict(
    locale="id-ID", language="id",
    title="Sudoku Sederhana",
    short_description="Sudoku klasik 9x9: 4 tingkat, catatan, petunjuk, urungkan, statistik.",
    full_description="""Cara paling nyaman menjaga kebiasaan sudoku harian — Sudoku Sederhana.
Mainkan sudoku klasik 9x9 di papan yang bersih tanpa gangguan. Empat tingkat dari Mudah hingga Ahli, dan setiap teka-teki dibuat baru dengan tepat satu jawaban.

■ Empat tingkat · selalu satu jawaban
• Mudah (42 angka) · Sedang (33) · Sulit (28) · Ahli (24)
• Teka-teki baru dibuat setiap kali kamu memilih tingkat, dan hanya teka-teki dengan satu jawaban yang dipakai
• Mulai dari tingkat yang nyaman lalu naik perlahan

■ Papan yang membantu berpikir
• Kisi 9x9 tajam dengan garis tebal pemisah kotak 3x3
• Baris, kolom, dan kotak terpilih serta semua kotak dengan angka yang sama disorot (bisa dimatikan)
• Angka yang kamu isi berwarna biru, angka bawaan hitam, jadi tidak tertukar
• Angka salah ditandai merah dan dihitung sebagai kesalahan (bisa dimatikan)
• Batas opsional 3 kesalahan: saat mencapai 3, babak berakhir dan kamu bisa mengulang teka-teki ini atau mulai baru
• Tombol angka yang sudah terpasang 9 kali otomatis diredupkan

■ Mode catatan · urungkan · petunjuk
• Mode catatan memungkinkan menulis angka kemungkinan dalam kisi kecil 3x3 di dalam kotak
• Angka benar otomatis menghapus angka itu dari catatan di baris, kolom, dan kotaknya
• Urungkan sebanyak apa pun; hapus kotak dengan sekali ketuk
• Buntu? Petunjuk mengisi jawaban ke kotak kosong yang dipilih

■ Lanjutkan dari tempat berhenti
• Timer dan progres tersimpan otomatis — tutup aplikasi atau terima panggilan, teka-tekimu tetap ada
• Meninggalkan aplikasi otomatis menjeda permainan dan menghentikan timer
• Ketuk Lanjutkan untuk bermain lagi

■ Statistik dan rekor
• Per tingkat: jumlah selesai, waktu terbaik, rata-rata, beruntun saat ini, dan rekor beruntun
• 20 permainan terakhir yang selesai (tingkat, waktu, kesalahan, petunjuk)
• Rekor hanya tersimpan di perangkat dan bisa diatur ulang kapan saja

■ Pengaturan yang bersih
• Tema: Sistem · Terang · Gelap
• Tampilkan kesalahan · Batas 3 kesalahan · Sorot angka sama · Getaran
• Bahasa aplikasi: Indonesia, Inggris, Korea, Jepang, Mandarin Tradisional, Spanyol, Portugis (Brasil), Jerman, Prancis, Vietnam (10 bahasa)
• Kontak (operator psdus · psdus0331@gmail.com — kirim atau salin) · Kebijakan privasi · versi

■ Privasi dan penyimpanan
• Teka-teki, rekor, dan pengaturan hanya tersimpan di perangkat ini dan tidak pernah dikirim ke server
• Tanpa pendaftaran, tanpa login, tanpa akun
• Iklan banner Google AdMob tampil di bagian bawah; akses internet dan ID iklan digunakan untuk menayangkannya
• Kebijakan privasi: {privacy}
• Kontak: {email} · {contact}

Catatan: Sudoku Sederhana adalah game teka-teki logika offline untuk satu pemain tanpa skor atau peringkat.""",
    release_notes="v1.0.0 rilis pertama — sudoku klasik 9x9 dengan 4 tingkat (satu jawaban), catatan, urungkan, petunjuk, batas 3 kesalahan, simpan otomatis, statistik per tingkat, 10 bahasa",
))

# ───────────────────────── Tiếng Việt ─────────────────────────
L.append(dict(
    locale="vi-VN", language="vi",
    title="Sudoku Đơn Giản",
    short_description="Sudoku cổ điển 9x9: 4 độ khó, ghi chú, gợi ý, hoàn tác, tự lưu và thống kê.",
    full_description="""Cách thoải mái nhất để duy trì thói quen chơi sudoku mỗi ngày — Sudoku Đơn Giản.
Chơi sudoku cổ điển 9x9 trên bàn chơi gọn gàng, không rối mắt. Bốn độ khó từ Dễ đến Chuyên gia, và mỗi câu đố đều được tạo mới với đúng một đáp án.

■ Bốn độ khó · luôn chỉ có một đáp án
• Dễ (42 số) · Trung bình (33) · Khó (28) · Chuyên gia (24)
• Mỗi lần chọn độ khó đều tạo câu đố mới, và chỉ dùng câu có đúng một lời giải
• Bắt đầu ở độ khó vừa sức rồi tăng dần

■ Bàn chơi giúp tập trung
• Lưới 9x9 sắc nét với đường kẻ đậm ngăn ô 3x3
• Tô sáng hàng, cột, ô 3x3 của ô đang chọn và mọi ô cùng số (có thể tắt)
• Số bạn điền màu xanh, số có sẵn màu đen để không nhầm lẫn
• Số sai hiện màu đỏ và được đếm là lỗi (có thể tắt)
• Tùy chọn giới hạn 3 lỗi: đến lỗi thứ 3 thì ván kết thúc, bạn có thể thử lại câu này hoặc bắt đầu câu mới
• Trên bàn số, chữ số đã điền đủ 9 lần sẽ tự mờ đi

■ Chế độ ghi chú · hoàn tác · gợi ý
• Chế độ ghi chú cho phép ghi các số ứng viên dạng lưới 3x3 nhỏ trong ô
• Khi điền đúng số, số đó tự xóa khỏi ghi chú cùng hàng, cột và ô
• Hoàn tác bao nhiêu bước cũng được; xóa ô chỉ bằng một chạm
• Bí? Gợi ý sẽ điền đáp án vào ô trống đang chọn

■ Nghỉ giữa chừng vẫn chơi tiếp
• Đồng hồ và tiến độ được tự lưu — đóng ứng dụng hay nhận cuộc gọi, câu đố vẫn còn đó
• Rời ứng dụng sẽ tự tạm dừng và đồng hồ ngừng chạy
• Chạm Tiếp tục để chơi tiếp từ chỗ dừng

■ Kỷ lục và thống kê
• Theo độ khó: số câu đã giải, thời gian tốt nhất, trung bình, chuỗi hiện tại và chuỗi tốt nhất
• 20 ván gần nhất đã giải (độ khó, thời gian, lỗi, gợi ý)
• Kỷ lục chỉ lưu trên thiết bị và có thể đặt lại bất cứ lúc nào

■ Cài đặt gọn gàng
• Giao diện: Hệ thống · Sáng · Tối
• Hiển thị lỗi · Giới hạn 3 lỗi · Làm nổi số giống nhau · Rung
• Ngôn ngữ ứng dụng: Tiếng Việt, Anh, Hàn, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brazil), Đức, Pháp, Indonesia (10 ngôn ngữ)
• Liên hệ (người vận hành psdus · psdus0331@gmail.com — gửi hoặc sao chép) · Chính sách quyền riêng tư · phiên bản

■ Quyền riêng tư và lưu trữ
• Câu đố, kỷ lục và cài đặt chỉ lưu trên thiết bị này, không bao giờ gửi lên máy chủ
• Không cần đăng ký, đăng nhập hay tài khoản
• Ở cuối màn hình có quảng cáo biểu ngữ Google AdMob; quyền truy cập internet và ID quảng cáo được dùng để hiển thị
• Chính sách quyền riêng tư: {privacy}
• Liên hệ: {email} · {contact}

Lưu ý: Sudoku Đơn Giản là trò chơi giải đố số học ngoại tuyến một người, không có điểm hay bảng xếp hạng.""",
    release_notes="v1.0.0 phát hành đầu tiên — sudoku cổ điển 9x9 với 4 độ khó (một đáp án), ghi chú, hoàn tác, gợi ý, giới hạn 3 lỗi, tự lưu, thống kê theo độ khó, 10 ngôn ngữ",
))


def check():
    errors = []
    for item in L:
        for field in ("title", "short_description", "full_description", "release_notes"):
            limit = LIMITS[field]
            text = item[field]
            if len(text) > limit:
                errors.append(f"{item['locale']} {field} too long: {len(text)} > {limit}")
            if not text.strip():
                errors.append(f"{item['locale']} {field} empty")
        for field in ("title", "short_description", "full_description", "release_notes"):
            low = item[field].lower()
            for w in FORBIDDEN:
                if (w in item[field]) if not w.isascii() else (w in low):
                    errors.append(f"{item['locale']} {field} forbidden: {w}")
    assert len(L) == 10, len(L)
    return errors


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    errors = check()
    if errors:
        for e in errors:
            print("ERROR:", e)
        raise SystemExit(1)
    listings = []
    for item in L:
        full = item["full_description"].format(privacy=PRIVACY_URL, email=EMAIL, contact=CONTACT_URL)
        listings.append({
            "locale": item["locale"],
            "language": item["language"],
            "title": item["title"],
            "short_description": item["short_description"],
            "full_description": full,
            "release_notes": item["release_notes"],
        })
    doc = {
        "app": "초간단 스도쿠 (Simple Sudoku)",
        "package": "com.jootaanim.sudoku",
        "version_name": "1.0.0",
        "version_code": 1,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY_URL,
        "contact_email": EMAIL,
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in listings],
        "listings": listings,
    }
    jpath = os.path.join(OUT_DIR, "playstore_listings_10lang.json")
    with open(jpath, "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)

    lines = []
    lines.append("# 초간단 스도쿠 v1.0.0 — Play Store 등록 문구 (10개 언어)\n")
    lines.append(f"- 패키지명: `com.jootaanim.sudoku` · 버전 `1.0.0` (versionCode 1)")
    lines.append(f"- 개인정보처리방침: {PRIVACY_URL}")
    lines.append(f"- 문의 페이지: {CONTACT_URL}")
    lines.append(f"- 문의: {EMAIL}\n")
    for x in listings:
        lines.append(f"## {x['locale']} ({x['language']})\n")
        lines.append(f"**제목** ({len(x['title'])}/{LIMITS['title']}): {x['title']}\n")
        lines.append(f"**간단 설명** ({len(x['short_description'])}/{LIMITS['short_description']}): {x['short_description']}\n")
        lines.append(f"**출시 노트** ({len(x['release_notes'])}/{LIMITS['release_notes']}): {x['release_notes']}\n")
        lines.append(f"**전체 설명** ({len(x['full_description'])}/{LIMITS['full_description']}):\n")
        lines.append("```")
        lines.append(x["full_description"])
        lines.append("```\n")
    mpath = os.path.join(OUT_DIR, "playstore_listings_10lang.md")
    with open(mpath, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    print("wrote", jpath, "and", mpath)
    for x in listings:
        print(f"{x['locale']}: title {len(x['title'])} short {len(x['short_description'])} full {len(x['full_description'])} notes {len(x['release_notes'])}")


if __name__ == "__main__":
    main()
