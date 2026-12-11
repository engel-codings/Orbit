package de.engelcode.orbit


/**
 * Alle Texte des Spiels in drei Sprachen: Deutsch (0), Englisch (1), Russisch (2).
 * Jeder Eintrag ist ein Feld aus drei Texten. {0}, {1}, {2} werden durch Zahlen/Namen ersetzt.
 */
object L {

    const val DE = 0
    const val EN = 1
    const val RU = 2

    var cur = DE
    /** Wird bei jedem Sprachwechsel erhöht, damit zwischengespeicherte Texte neu gebaut werden. */
    var version = 0; private set

    val LANG_NAMES = arrayOf("Deutsch", "English", "Русский")

    fun systemDefault(): Int = when (Platform.systemLanguage()) {
        "de" -> DE
        "ru", "uk", "be", "kk" -> RU
        else -> EN
    }

    fun set(lang: Int) {
        cur = lang.coerceIn(0, 2)
        version++
    }

    fun t(a: Array<String>): String = a[cur]

    fun f(a: Array<String>, vararg args: Any): String {
        var s = a[cur]
        for (i in args.indices) s = s.replace("{$i}", args[i].toString())
        return s
    }

    private fun ruPlural(n: Int, one: String, few: String, many: String): String {
        val m10 = n % 10; val m100 = n % 100
        return when {
            m10 == 1 && m100 != 11 -> one
            m10 in 2..4 && m100 !in 12..14 -> few
            else -> many
        }
    }

    /** „Sterne“ in der richtigen Form für die Zahl n. */
    fun stars(n: Int): String = when (cur) {
        DE -> if (n == 1) "Stern" else "Sterne"
        EN -> if (n == 1) "star" else "stars"
        else -> ruPlural(n, "звезда", "звезды", "звёзд")
    }

    fun levels(n: Int): String = when (cur) {
        DE -> "Level"
        EN -> if (n == 1) "level" else "levels"
        else -> ruPlural(n, "уровень", "уровня", "уровней")
    }

    fun powerups(n: Int): String = when (cur) {
        DE -> if (n == 1) "Power-up" else "Power-ups"
        EN -> if (n == 1) "power-up" else "power-ups"
        else -> ruPlural(n, "бонус", "бонуса", "бонусов")
    }

    fun crowns(n: Int): String = when (cur) {
        DE -> if (n == 1) "Krone" else "Kronen"
        EN -> if (n == 1) "crown" else "crowns"
        else -> ruPlural(n, "корона", "короны", "корон")
    }

    private fun a(de: String, en: String, ru: String) = arrayOf(de, en, ru)

    // ------------------------------------------------------------- Menü
    val ENDLESS = a("ENDLOS", "ENDLESS", "БЕСКОНЕЧНО")
    val ENDLESS_BEST = a("ENDLOS  ·  {0}", "ENDLESS  ·  {0}", "БЕСКОНЕЧНО  ·  {0}")
    val CHALLENGE = a("CHALLENGE", "CHALLENGE", "ИСПЫТАНИЕ")
    val WHEEL = a("GLÜCKSRAD", "LUCKY WHEEL", "КОЛЕСО УДАЧИ")
    val SHOP = a("SHOP", "SHOP", "МАГАЗИН")
    val ACHIEVEMENTS = a("ERFOLGE", "ACHIEVEMENTS", "ДОСТИЖЕНИЯ")
    val STATS = a("STATISTIK", "STATS", "СТАТИСТИКА")
    val OPTIONS = a("OPTIONEN", "OPTIONS", "НАСТРОЙКИ")
    val LEVEL_N = a("LEVEL {0}", "LEVEL {0}", "УРОВЕНЬ {0}")
    val RANK = a("Rang: {0}  ·  {1} / {2}", "Rank: {0}  ·  {1} / {2}", "Ранг: {0}  ·  {1} / {2}")
    val RANK_MAX = a("Rang: {0}", "Rank: {0}", "Ранг: {0}")
    val RANKS = arrayOf(
        a("Kadett", "Cadet", "Кадет"),
        a("Pilot", "Pilot", "Пилот"),
        a("Kapitän", "Captain", "Капитан"),
        a("Kommandant", "Commander", "Командир"),
        a("Admiral", "Admiral", "Адмирал"),
        a("Legende", "Legend", "Легенда")
    )
    val JOURNEY = a("REISE", "JOURNEY", "ПУТЕШЕСТВИЕ")

    // ------------------------------------------------------------- Knöpfe
    val RESUME = a("WEITER", "RESUME", "ПРОДОЛЖИТЬ")
    val RESTART = a("NEUSTART", "RESTART", "ЗАНОВО")
    val MENU = a("MENÜ", "MENU", "МЕНЮ")
    val REVIVE_BTN = a("WIEDERBELEBEN  ({0})", "REVIVE  ({0})", "ВОЗРОДИТЬСЯ  ({0})")
    val AGAIN = a("NOCHMAL", "TRY AGAIN", "ЕЩЁ РАЗ")
    val NEXT_LEVEL = a("NÄCHSTES LEVEL", "NEXT LEVEL", "СЛЕДУЮЩИЙ УРОВЕНЬ")
    val TO_MAP = a("ZUR KARTE", "TO THE MAP", "К КАРТЕ")
    val PAUSE = a("PAUSE", "PAUSED", "ПАУЗА")
    val RESET_BTN = a("FORTSCHRITT ZURÜCKSETZEN", "RESET PROGRESS", "СБРОСИТЬ ПРОГРЕСС")
    val CANCEL = a("ABBRECHEN", "CANCEL", "ОТМЕНА")
    val BUY = a("KAUFEN", "BUY", "КУПИТЬ")
    val BUY_PRICE = a("KAUFEN  ·  {0}", "BUY  ·  {0}", "КУПИТЬ  ·  {0}")
    val FULL = a("VOLL", "FULL", "МАКСИМУМ")
    val FREE_SPIN = a("GRATIS DREHEN", "FREE SPIN", "КРУТИТЬ БЕСПЛАТНО")
    val SPIN_PRICE = a("DREHEN  ·  {0}", "SPIN  ·  {0}", "КРУТИТЬ  ·  {0}")
    val SPIN_FREE_HINT = a("1x täglich gratis", "1 free spin every day", "1 раз в день бесплатно")
    val SPIN_NEXT_HINT = a("Nächste Gratis-Drehung: morgen", "Next free spin: tomorrow", "Следующее бесплатное вращение – завтра")
    val LETS_GO = a("LOS GEHT'S", "LET'S GO", "ВПЕРЁД")
    val CLAIM = a("ABHOLEN", "CLAIM", "ЗАБРАТЬ")
    val DELETE = a("LÖSCHEN", "DELETE", "УДАЛИТЬ")

    // ------------------------------------------------------------- Spiel
    val LEVEL_LOST = a("LEVEL {0} VERLOREN", "LEVEL {0} FAILED", "УРОВЕНЬ {0} ПРОВАЛЕН")
    val DAILY_CHALLENGE = a("TAGES-CHALLENGE", "DAILY CHALLENGE", "ЕЖЕДНЕВНОЕ ИСПЫТАНИЕ")
    val LOST_IN_SPACE = a("VERLOREN IM ALL", "LOST IN SPACE", "ПОТЕРЯН В КОСМОСЕ")
    val PLANETS_DONE = a("Planeten geschafft", "planets reached", "планет пройдено")
    val NEW_RECORD = a("NEUER REKORD!", "NEW RECORD!", "НОВЫЙ РЕКОРД!")
    val RECORD = a("Rekord: {0}", "Best: {0}", "Рекорд: {0}")
    val REACHED = a("ERREICHT!", "REACHED!", "ЦЕЛЬ ДОСТИГНУТА!")
    val COMPLETE = a("GESCHAFFT!", "COMPLETE!", "ПРОЙДЕНО!")
    val CRIT_DONE = a("Level geschafft", "Level complete", "Уровень пройден")
    val CRIT_NO_REVIVE = a("Ohne Wiederbelebung", "No revive used", "Без возрождения")
    val CRIT_PERFECT = a("{0} / {1} perfekte Landungen", "{0} / {1} perfect landings", "{0} / {1} идеальных посадок")
    val NEW_CROWN = a("Neue Krone!", "New crown!", "Новая корона!")
    val REWARD_ONCE = a("Belohnung nur beim ersten Mal", "Reward only the first time", "Награда только за первое прохождение")
    val JOURNEY_DONE = a("Du hast die Reise geschafft!", "You completed the journey!", "Ты завершил путешествие!")
    val TUTORIAL_1 = a("Tippe, wenn die Punkte", "Tap when the dots", "Нажми, когда точки")
    val TUTORIAL_2 = a("zum nächsten Planeten zeigen", "point to the next planet", "указывают на следующую планету")
    val CHALLENGE_PROGRESS = a("CHALLENGE  {0} / {1}", "CHALLENGE  {0} / {1}", "ИСПЫТАНИЕ  {0} / {1}")
    val CHALLENGE_DONE = a("CHALLENGE GESCHAFFT", "CHALLENGE COMPLETE", "ИСПЫТАНИЕ ПРОЙДЕНО")
    val PERFECT_POP = a("PERFEKT +{0}", "PERFECT +{0}", "ИДЕАЛЬНО +{0}")
    val GOAL = a("ZIEL", "GOAL", "ЦЕЛЬ")
    val DIMENSION = a("DIMENSION {0}", "DIMENSION {0}", "ИЗМЕРЕНИЕ {0}")
    val DIM_NAMES = arrayOf(
        a("Unser Universum", "Our universe", "Наша вселенная"),
        a("Spiegelwelt", "Mirror world", "Зеркальный мир"),
        a("Die Leere", "The Void", "Пустота"),
        a("Sonnensturm", "Solar storm", "Солнечная буря"),
        a("Frostwelt", "Frost world", "Ледяной мир"),
        a("Hyperraum", "Hyperspace", "Гиперпространство"),
        a("Pulsar", "Pulsar", "Пульсар"),
        a("Schwarzes Loch", "Black hole", "Чёрная дыра"),
        a("Sturmfront", "Storm front", "Грозовой фронт"),
        a("Urknall", "Big Bang", "Большой взрыв"),
        a("Gezeiten", "Tides", "Приливы"),
        a("Portalwelt", "Portal world", "Мир порталов"),
        a("Kreiselwind", "Whirlwind", "Вихревой ветер"),
        a("Eisleere", "Frozen void", "Ледяная пустота"),
        a("Doppelsonne", "Twin suns", "Двойное солнце"),
        a("Zeitraffer", "Time warp", "Ускоренное время"),
        a("Spiegelsturm", "Mirror storm", "Зеркальная буря"),
        a("Finale", "Finale", "Финал")
    )
    val DIM_EXTRA_HINT = arrayOf(
        a("Kreiselwind: Der Wind dreht sich im Kreis!", "Whirlwind: the wind spins in a circle!", "Вихревой ветер: ветер кружит по кругу!"),
        a("Eisleere: Keine Schwerkraft und die Kälte bremst!", "Frozen void: no gravity and the cold slows you!", "Ледяная пустота: нет гравитации, и холод тормозит!"),
        a("Doppelsonne: Wind und Sog zur Mitte!", "Twin suns: wind and a pull to the center!", "Двойное солнце: ветер и притяжение к центру!"),
        a("Zeitraffer: Alles schneller – und die Fangzone pulsiert!", "Time warp: everything faster – and the zone pulses!", "Ускоренное время: всё быстрее – и зона пульсирует!"),
        a("Spiegelsturm: Planeten stoßen ab und der Wind dreht!", "Mirror storm: planets repel and the wind turns!", "Зеркальная буря: планеты отталкивают, ветер меняется!"),
        a("Finale: Gezeiten, Portale und Sog – alles auf einmal!", "Finale: tides, portals and pull – all at once!", "Финал: приливы, порталы и притяжение – всё сразу!")
    )
    val DIM11_HINT = a("Gezeiten: Die Schwerkraft schwillt an und ab!", "Tides: gravity swells and ebbs!", "Приливы: гравитация то растёт, то слабеет!")
    val DIM12_HINT = a("Portalwelt: Fliegst du seitlich raus, kommst du drüben wieder rein!", "Portal world: fly off one side, come back on the other!", "Мир порталов: вылетел сбоку – влетишь с другой стороны!")
    val DIM9_HINT = a("Sturmfront: Der Wind dreht alle paar Sekunden!", "Storm front: the wind turns every few seconds!", "Грозовой фронт: ветер меняется каждые несколько секунд!")
    val DIM10_HINT = a("Urknall: Pulsierende Fangzone und Sog zur Mitte!", "Big Bang: pulsing capture zone and pull to the center!", "Большой взрыв: пульсирующая зона и притяжение к центру!")
    val DIM7_HINT = a("Pulsar: Die Fangzone pulsiert – triff den richtigen Moment!", "Pulsar: the capture zone pulses – time it right!", "Пульсар: зона захвата пульсирует – лови момент!")
    val DIM8_HINT = a("Schwarzes Loch: Die Mitte zieht dich an!", "Black hole: the center pulls you in!", "Чёрная дыра: центр притягивает тебя!")
    val DIM5_HINT = a("Frostwelt: Die Kälte bremst deinen Flug!", "Frost world: the cold slows your flight!", "Ледяной мир: холод замедляет полёт!")
    val DIM6_HINT = a("Hyperraum: Alles ist schneller!", "Hyperspace: everything is faster!", "Гиперпространство: всё быстрее!")
    val DIM4_HINT = a("Sonnensturm: Der Wind treibt dich ab!", "Solar storm: the wind pushes you!", "Солнечная буря: ветер сносит тебя!")
    val DIM_RULES = arrayOf(
        a("Normale Schwerkraft", "Normal gravity", "Обычная гравитация"),
        a("Planeten stoßen dich ab", "Planets push you away", "Планеты отталкивают тебя"),
        a("Keine Schwerkraft", "No gravity", "Нет гравитации"),
        a("Sonnenwind treibt dich ab", "Solar wind pushes you", "Солнечный ветер сносит тебя"),
        a("Kälte bremst dich", "The cold slows you", "Холод тормозит тебя"),
        a("Alles ist schneller", "Everything is faster", "Всё быстрее"),
        a("Fangzone pulsiert", "Capture zone pulses", "Зона захвата пульсирует"),
        a("Die Mitte zieht dich an", "The center pulls you", "Центр притягивает"),
        a("Wind wechselt die Richtung", "Wind changes direction", "Ветер меняет направление"),
        a("Puls und Sog zugleich", "Pulse and pull at once", "Пульс и притяжение сразу"),
        a("Schwerkraft wie Ebbe und Flut", "Gravity like ebb and flow", "Гравитация как прилив и отлив"),
        a("Seitenränder sind Portale", "Side edges are portals", "Боковые края – порталы"),
        a("Wind dreht sich im Kreis", "Wind spins in a circle", "Ветер кружит по кругу"),
        a("Schwerelos und eisig", "Weightless and icy", "Невесомость и холод"),
        a("Wind und Sog zur Mitte", "Wind and pull to the center", "Ветер и притяжение к центру"),
        a("Schneller und pulsierend", "Faster and pulsing", "Быстрее и с пульсом"),
        a("Abstoßung und Wechselwind", "Repulsion and shifting wind", "Отталкивание и переменный ветер"),
        a("Alles auf einmal", "Everything at once", "Всё сразу")
    )
    val ENDLESS_TITLE = a("SPIELMODI", "GAME MODES", "РЕЖИМЫ ИГРЫ")
    val ONLINE = a("ONLINE", "ONLINE", "ОНЛАЙН")
    val LEADERBOARD = a("BESTENLISTE", "LEADERBOARD", "ТАБЛИЦА ЛИДЕРОВ")
    val LB_TABS = arrayOf(a("LEVEL", "LEVEL", "УРОВЕНЬ"), a("ENDLOS", "ENDLESS", "БЕСКОНЕЧНО"), a("SIEGE", "WINS", "ПОБЕДЫ"), a("WOCHE", "WEEK", "НЕДЕЛЯ"))
    val VS_QUICK = a("1v1 SCHNELLSPIEL", "1v1 QUICK MATCH", "1 НА 1: БЫСТРАЯ ИГРА")
    val FRIENDS = a("FREUNDE", "FRIENDS", "ДРУЗЬЯ")
    val ACCOUNT = a("KONTO", "ACCOUNT", "АККАУНТ")
    val LOGIN = a("ANMELDEN", "LOG IN", "ВОЙТИ")
    val REGISTER = a("REGISTRIEREN", "REGISTER", "РЕГИСТРАЦИЯ")
    val LOGOUT = a("ABMELDEN", "LOG OUT", "ВЫЙТИ")
    val RENAME = a("NAME ÄNDERN", "CHANGE NAME", "СМЕНИТЬ ИМЯ")
    val ASK_NAME = a("Benutzername (3–16 Zeichen)", "Username (3–16 characters)", "Имя пользователя (3–16 символов)")
    val ASK_NEW_NAME = a("Neuer Benutzername", "New username", "Новое имя пользователя")
    val ASK_PW = a("Passwort (mind. 6 Zeichen)", "Password (at least 6 characters)", "Пароль (минимум 6 символов)")
    val ASK_EMAIL = a("E-Mail-Adresse", "Email address", "Адрес электронной почты")
    val FORGOT_PW = a("Passwort vergessen?", "Forgot password?", "Забыли пароль?")
    val NET_EMAIL_TAKEN = a("Diese E-Mail hat schon ein Konto – bitte anmelden", "This email already has an account – please log in", "Для этой почты уже есть аккаунт – войди")
    val NET_BAD_EMAIL = a("Ungültige E-Mail-Adresse", "Invalid email address", "Неверный адрес почты")
    val NET_TOO_MANY = a("Zu viele Versuche – bitte später nochmal", "Too many attempts – please try later", "Слишком много попыток – попробуй позже")
    val NET_RESET_SENT = a("E-Mail zum Zurücksetzen wurde gesendet", "Password reset email sent", "Письмо для сброса пароля отправлено")
    val ASK_FRIEND = a("Benutzername deines Freundes", "Your friend's username", "Имя пользователя друга")
    val NET_NAME_TAKEN = a("Dieser Name ist schon vergeben", "This name is already taken", "Это имя уже занято")
    val NET_OFFLINE = a("Keine Verbindung zum Server", "No connection to the server", "Нет связи с сервером")
    val NET_WRONG = a("E-Mail oder Passwort falsch", "Wrong email or password", "Неверная почта или пароль")
    val NET_NOT_FOUND = a("Spieler nicht gefunden", "Player not found", "Игрок не найден")
    val NET_FRIEND_ADDED = a("{0} ist jetzt dein Freund", "{0} is now your friend", "{0} теперь твой друг")
    val NET_GONE = a("Das Spiel gibt es nicht mehr", "This match no longer exists", "Этой игры больше нет")
    val NET_NO_ANSWER = a("Keine Antwort auf die Einladung", "No answer to the invitation", "Нет ответа на приглашение")
    val NET_BAD_NAME = a("Name: 3–16 Buchstaben oder Zahlen", "Name: 3–16 letters or numbers", "Имя: 3–16 букв или цифр")
    val NET_BAD_PW = a("Passwort: mindestens 6 Zeichen", "Password: at least 6 characters", "Пароль: минимум 6 символов")
    val NET_LOGIN_NEEDED = a("Melde dich zuerst an", "Please log in first", "Сначала войди в аккаунт")
    val NET_WELCOME = a("Willkommen, {0}!", "Welcome, {0}!", "Добро пожаловать, {0}!")
    val NET_RENAMED = a("Neuer Name: {0}", "New name: {0}", "Новое имя: {0}")
    val NET_LOADING = a("Lade…", "Loading…", "Загрузка…")
    val NET_CLOUD = a("Spielstand online gespeichert (iPhone & Android)", "Progress saved online (iPhone & Android)", "Прогресс сохранён онлайн (iPhone и Android)")
    val NET_GUEST = a("Nicht angemeldet", "Not logged in", "Вход не выполнен")
    val NET_GUEST_INFO = a("Melde dich an für Bestenliste, 1v1 und Freunde", "Log in for leaderboard, 1v1 and friends", "Войди для таблицы лидеров, 1 на 1 и друзей")
    val NET_PW_HINT = a("Tipp: Benutze kein wichtiges Passwort", "Tip: don't use an important password", "Совет: не используй важный пароль")
    val NET_LOGGED_OUT = a("Abgemeldet", "Logged out", "Ты вышел из аккаунта")
    val QUEUE_SEARCH = a("Suche Gegner…", "Searching for opponent…", "Поиск соперника…")
    val QUEUE_HINT = a("Sobald ein anderer Spieler 1v1 wählt, geht es los", "As soon as another player picks 1v1, it starts", "Игра начнётся, как только другой игрок выберет 1 на 1")
    val INVITE_WAIT = a("Warte auf {0}…", "Waiting for {0}…", "Ждём {0}…")
    val INVITE_SENT = a("Einladung gesendet", "Invitation sent", "Приглашение отправлено")
    val ADD_FRIEND = a("+ SPIELER SUCHEN", "+ FIND PLAYERS", "+ НАЙТИ ИГРОКОВ")
    val DUEL = a("DUELL", "DUEL", "ДУЭЛЬ")
    val NET_ON = a("online", "online", "в сети")
    val NET_OFF = a("offline", "offline", "не в сети")
    val INVITE_TITLE = a("Duell-Einladung!", "Duel invitation!", "Вызов на дуэль!")
    val INVITE_TEXT = a("{0} fordert dich heraus", "{0} challenges you", "{0} бросает тебе вызов")
    val ACCEPT = a("ANNEHMEN", "ACCEPT", "ПРИНЯТЬ")
    val DECLINE = a("ABLEHNEN", "DECLINE", "ОТКЛОНИТЬ")
    val REMOVE_FRIEND = a("Freund entfernen?", "Remove friend?", "Удалить друга?")
    val REMOVE = a("ENTFERNEN", "REMOVE", "УДАЛИТЬ")
    val VS_YOU = a("DU", "YOU", "ТЫ")
    val VS_WIN = a("GEWONNEN!", "YOU WIN!", "ПОБЕДА!")
    val VS_LOSE = a("VERLOREN", "YOU LOSE", "ПОРАЖЕНИЕ")
    val VS_DRAW = a("UNENTSCHIEDEN", "DRAW", "НИЧЬЯ")
    val VS_WAITING = a("Warte, bis {0} fertig ist…", "Waiting for {0} to finish…", "Ждём, пока {0} закончит…")
    val VS_LEFT = a("Gegner hat das Spiel verlassen", "Opponent left the match", "Соперник покинул игру")
    val BOT_INFO = a("{0} · Level {1} · {2} Fähigkeiten – gleiche Strecke, mehr Punkte gewinnt", "{0} · Level {1} · {2} skills – same course, most points wins", "{0} · Уровень {1} · навыков: {2} – одна трасса, больше очков побеждает")
    val BOT_SHIELD = a("SCHILD!", "SHIELD!", "ЩИТ!")
    val BOT_BOOST = a("BOOST!", "BOOST!", "УСКОРЕНИЕ!")
    val VS_RULES = a("Gleiche Strecke – wer mehr Punkte schafft, gewinnt", "Same course – most points wins", "Одна трасса – побеждает тот, у кого больше очков")
    val VS_AGAIN = a("NOCHMAL", "AGAIN", "ЕЩЁ РАЗ")
    val NO_FRIENDS = a("Noch keine Freunde – füge welche hinzu!", "No friends yet – add some!", "Друзей пока нет – добавь кого-нибудь!")
    val RANK_YOU = a("Dein Platz: {0}", "Your rank: {0}", "Твоё место: {0}")
    val NET_GOOGLE = a("Konto gilt auf iPhone und Android", "Account works on iPhone and Android", "Аккаунт работает на iPhone и Android")
    val GUEST_PLAY = a("ALS GAST SPIELEN", "PLAY AS GUEST", "ИГРАТЬ КАК ГОСТЬ")
    val WELCOME_Q = a("Wie möchtest du spielen?", "How do you want to play?", "Как ты хочешь играть?")
    val WELCOME_GUEST = a("Ein EngelCode-Konto für Orbit, den EngelCode Hub und alle Spiele", "One EngelCode account for Orbit, EngelCode Hub and all games", "Один аккаунт EngelCode для Orbit, EngelCode Hub и всех игр")
    val WELCOME_ACC = a("Konto: Spielstand auf iPhone & Android, Freunde und Duelle", "Account: progress on iPhone & Android, friends and duels", "Аккаунт: прогресс на iPhone и Android, друзья и дуэли")
    val NET_GUEST_ACC = a("Gast-Konto – registriere dich, um alles zu sichern", "Guest account – register to keep everything", "Гостевой аккаунт – зарегистрируйся, чтобы всё сохранить")
    val NET_FRIENDS_NEED = a("Für Freunde brauchst du ein Konto", "You need an account for friends", "Для друзей нужен аккаунт")
    val PROFILE = a("PROFIL", "PROFILE", "ПРОФИЛЬ")
    val CHAT = a("CHAT", "CHAT", "ЧАТ")
    val CHAT_TITLE = a("Öffentlicher Chat", "Public chat", "Общий чат")
    val CHAT_WRITE = a("Nachricht schreiben…", "Write a message…", "Написать сообщение…")
    val CHAT_SEND = a("SENDEN", "SEND", "ОТПРАВИТЬ")
    val CHAT_SLOW = a("Nicht so schnell 😉", "Not so fast 😉", "Не так быстро 😉")
    val CHAT_EMPTY = a("Noch keine Nachrichten – sag Hallo!", "No messages yet – say hi!", "Сообщений пока нет – поздоровайся!")
    val CHAT_HINT = a("Tippe auf einen Spieler zum Hinzufügen oder Herausfordern", "Tap a player to add or challenge them", "Нажми на игрока, чтобы добавить или вызвать его")
    val PLAYER_WHAT = a("Was möchtest du tun?", "What do you want to do?", "Что ты хочешь сделать?")
    val ADD = a("+ FREUND", "+ FRIEND", "+ ДРУГ")
    val AVATAR = a("AVATAR", "AVATAR", "АВАТАР")
    val AVATAR_PICK = a("Avatar wählen", "Choose avatar", "Выбери аватар")
    val PHOTO_UP = a("FOTO HOCHLADEN", "UPLOAD PHOTO", "ЗАГРУЗИТЬ ФОТО")
    val PHOTO_DEL = a("FOTO ENTFERNEN", "REMOVE PHOTO", "УДАЛИТЬ ФОТО")
    val PHOTO_PUBLIC = a("Foto: öffentlich", "Photo: public", "Фото: публичное")
    val PHOTO_PRIVATE = a("Foto: privat", "Photo: private", "Фото: личное")
    val PHOTO_INFO = a("Öffentlich = alle sehen dein Foto in Bestenliste und Chat", "Public = everyone sees your photo in leaderboard and chat", "Публичное = все видят фото в таблице и чате")
    val PHOTO_SAVED = a("Foto gespeichert", "Photo saved", "Фото сохранено")
    val NET_GOOGLE_BTN = a("Mit Google anmelden", "Sign in with Google", "Войти через Google")
    val NET_OR = a("oder", "or", "или")
    val NET_GOOGLE_FAIL = a("Google-Anmeldung abgebrochen", "Google sign-in cancelled", "Вход через Google отменён")
    val FORM_LOGIN_SUB = a("Schön, dass du wieder da bist!", "Good to see you again!", "Рады видеть тебя снова!")
    val FORM_REG_SUB = a("Dein Fortschritt wird übernommen und online gesichert", "Your progress is kept and saved online", "Твой прогресс сохранится онлайн")
    val FORM_NO_ACC = a("Noch kein Konto? Registrieren", "No account yet? Register", "Нет аккаунта? Регистрация")
    val FORM_HAS_ACC = a("Schon ein Konto? Anmelden", "Already have an account? Log in", "Уже есть аккаунт? Войти")
    val FORM_RESET_SUB = a("Wir schicken dir einen Link zum Zurücksetzen", "We'll send you a reset link", "Мы отправим ссылку для сброса")
    val FORM_RESET_BTN = a("LINK SENDEN", "SEND LINK", "ОТПРАВИТЬ ССЫЛКУ")
    val WEEK = a("WOCHE", "WEEK", "НЕДЕЛЯ")
    val PROFILE_LEVEL = a("Level {0} · {1} Siege", "Level {0} · {1} wins", "Уровень {0} · побед: {1}")
    val PROFILE_GUEST = a("Gast", "Guest", "Гость")
    val SETTINGS_LANG = a("Sprache", "Language", "Язык")
    val LANG_SWITCHED = a("Sprache: {0}", "Language: {0}", "Язык: {0}")
    val SEARCH = a("Spieler suchen", "Find players", "Найти игроков")
    val SEARCH_HINT = a("Benutzername oder Freundescode", "Username or friend code", "Имя или код друга")
    val MY_CODE = a("Dein Freundescode: {0}", "Your friend code: {0}", "Твой код друга: {0}")
    val DM_PHOTO = a("BILD", "PHOTO", "ФОТО")
    val DM_EMPTY = a("Schreib die erste Nachricht!", "Write the first message!", "Напиши первое сообщение!")
    val DM_TAP = a("Tippe auf einen Freund, um zu schreiben", "Tap a friend to chat", "Нажми на друга, чтобы написать")
    val COMBO_POP = a("COMBO x{0} +{1}", "COMBO x{0} +{1}", "КОМБО x{0} +{1}")
    val TIME_LINE = a("Zeit {0}  ·  Bestzeit {1}", "Time {0}  ·  Best {1}", "Время {0}  ·  Рекорд {1}")
    val TIME_NEW = a("Zeit {0}  ·  NEUE BESTZEIT!", "Time {0}  ·  NEW BEST!", "Время {0}  ·  НОВЫЙ РЕКОРД!")
    val PERK_NAMES = arrayOf(a("", "", ""),
        a("+{0} % Fangzone", "+{0}% capture zone", "+{0} % зона захвата"),
        a("+{0} s Magnet", "+{0} s magnet", "+{0} с магнит"),
        a("+{0} Umlenkung", "+{0} redirect", "+{0} смена курса"),
        a("+{0} % Sterne", "+{0}% stars", "+{0} % звёзд"),
        a("{0} % Start-Schild", "{0}% start shield", "{0} % щит на старте"),
        a("+{0} % Zielhilfe", "+{0}% aim assist", "+{0} % прицел"),
        a("Combo-Zeit +{0}", "Combo time +{0}", "Время комбо +{0}"))
    val BEST_COMBO = a("Beste Combo", "Best combo", "Лучшее комбо")
    val SKILL_TREE = a("FÄHIGKEITENBAUM", "SKILL TREE", "ДЕРЕВО НАВЫКОВ")
    val SKILL_TREE_H = a("FÄHIGKEITEN", "SKILLS", "НАВЫКИ")
    val SKILL_UNLOCK = a("FREISCHALTEN", "UNLOCK", "ОТКРЫТЬ")
    val SKILL_OWNED = a("Freigeschaltet", "Unlocked", "Открыто")
    val SKILL_NEED = a("Erst den vorherigen Knoten freischalten", "Unlock the previous node first", "Сначала открой предыдущий узел")
    val SKILL_TAP = a("Tippe auf einen Knoten", "Tap a node", "Нажми на узел")
    val SK_TYPE_NAMES = arrayOf(
        a("Tempo", "Speed", "Скорость"), a("Sternensammler", "Star collector", "Собиратель звёзд"), a("Fangnetz", "Catch net", "Ловчая сеть"),
        a("Startschub", "Kickstart", "Стартовый рывок"), a("Sternenregen", "Star rain", "Звёздный дождь"), a("Magnetfeld", "Magnet field", "Магнитное поле"),
        a("Weitblick", "Far sight", "Дальнозоркость"), a("Turbo-Ringe", "Turbo rings", "Турбо-кольца"), a("Schutzengel", "Guardian angel", "Ангел-хранитель"),
        a("Combo-Meister", "Combo master", "Мастер комбо"), a("Doppelsprung", "Double jump", "Двойной прыжок"), a("Sternenmagnet", "Star magnet", "Звёздный магнит"),
        a("Überflieger", "High flyer", "Высокий полёт"), a("Meister des Orbits", "Orbit master", "Мастер орбиты"))
    val SK_TYPE_DESC = arrayOf(
        a("+{0} % Fluggeschwindigkeit", "+{0}% flight speed", "+{0} % скорость полёта"), a("+{0} % Sterne", "+{0}% stars", "+{0} % звёзд"),
        a("+{0} % Fangzone", "+{0}% capture zone", "+{0} % зона захвата"), a("{0} s Boost beim Start", "{0} s boost at start", "{0} с ускорения на старте"),
        a("+{0} % mehr Sterne im Level", "+{0}% more stars in levels", "+{0} % больше звёзд на уровне"), a("+{0} s Magnet", "+{0} s magnet", "+{0} с магнит"),
        a("+{0} % Zielhilfe", "+{0}% aim assist", "+{0} % прицел"), a("Boost-Ringe +{0} s", "Boost rings +{0} s", "Кольца ускорения +{0} с"),
        a("{0} % Chance auf Start-Schild", "{0}% chance of start shield", "{0} % шанс щита на старте"), a("Combo-Zeit +{0} s", "Combo time +{0} s", "Время комбо +{0} с"),
        a("+{0} Umlenkung", "+{0} redirect", "+{0} смена курса"), a("+{0} % Sammelradius für Sterne", "+{0}% star pickup radius", "+{0} % радиус сбора звёзд"),
        a("+{0} Punkt pro übersprungenem Planeten", "+{0} point per skipped planet", "+{0} очко за пропущенную планету"),
        a("+5 % Tempo und +15 % Sterne", "+5% speed and +15% stars", "+5 % скорость и +15 % звёзд"))
    val SKILL_REFUND = a("Neuer Fähigkeitenbaum! {0} Sterne erstattet", "New skill tree! {0} stars refunded", "Новое дерево навыков! Возвращено звёзд: {0}")
    val MINI_MODES = a("MINI-MODI", "MINI MODES", "МИНИ-РЕЖИМЫ")
    val MODE_NAMES = arrayOf(a("Sternenjagd", "Star rush", "Звёздная охота"), a("Sprint 25", "Sprint 25", "Спринт 25"), a("Zen", "Zen", "Дзен"),
        a("Überleben", "Survival", "Выживание"), a("Sternenregen", "Star rain", "Звёздный дождь"), a("Marathon", "Marathon", "Марафон"),
        a("Präzision", "Precision", "Точность"), a("Zufall", "Random", "Случай"), a("Hardcore", "Hardcore", "Хардкор"))
    val MODE_DESC = arrayOf(a("60 Sekunden – so viele Punkte wie möglich", "60 seconds – score as much as you can", "60 секунд – набери максимум очков"),
        a("25 Planeten so schnell wie möglich", "25 planets as fast as possible", "25 планет как можно быстрее"),
        a("Entspannt, ohne Hindernisse und ohne Sterben", "Relaxed, no hazards and no dying", "Спокойно, без препятствий и без смерти"),
        a("Ein Leben – es wird immer schneller", "One life – it keeps getting faster", "Одна жизнь – всё быстрее и быстрее"),
        a("45 Sekunden – Sterne über Sterne sammeln", "45 seconds – collect stars galore", "45 секунд – собирай море звёзд"),
        a("50 Planeten so schnell wie möglich", "50 planets as fast as possible", "50 планет как можно быстрее"),
        a("Nur perfekte Landungen – ein Fehler und Schluss", "Only perfect landings – one miss and it's over", "Только идеальные посадки – одна ошибка и всё"),
        a("Eine zufällige Dimension, ein Leben", "A random dimension, one life", "Случайное измерение, одна жизнь"),
        a("Höchste Dimension, kein Schild, immer schneller", "Highest dimension, no shield, ever faster", "Высшее измерение, без щита, всё быстрее"))
    val MODE_RESULT_PERFECT = a("{0} perfekte Landungen in Folge", "{0} perfect landings in a row", "Идеальных посадок подряд: {0}")
    val MODE_HUD_PERFECT = a("PERFEKT: {0}", "PERFECT: {0}", "ИДЕАЛЬНО: {0}")
    val MODE_RESULT_STARS = a("{0} Sterne gesammelt", "{0} stars collected", "Собрано звёзд: {0}")
    val NEW_TAG = a("NEU", "NEW", "НОВОЕ")
    val MODE_RESULT_RUSH = a("{0} Punkte", "{0} points", "{0} очков")
    val MODE_RECORD = a("Rekord: {0}", "Record: {0}", "Рекорд: {0}")
    val MODE_NEW = a("NEUER REKORD!", "NEW RECORD!", "НОВЫЙ РЕКОРД!")
    val CELEB_DIM = a("NEUE DIMENSION!", "NEW DIMENSION!", "НОВОЕ ИЗМЕРЕНИЕ!")
    val CELEB_TAP = a("Tippen zum Weitermachen", "Tap to continue", "Нажми, чтобы продолжить")
    val BG_STYLE = a("Hintergrund", "Background", "Фон")
    val BG_NAMES = arrayOf(a("Automatisch", "Automatic", "Авто"), a("Kosmos", "Cosmos", "Космос"), a("Spiegel", "Mirror", "Зеркало"),
        a("Nullgrav", "Zero-G", "Невесомость"), a("Sonnensturm", "Solar storm", "Солнечная буря"), a("Frost", "Frost", "Мороз"),
        a("Hyper", "Hyper", "Гипер"), a("Pulsar", "Pulsar", "Пульсар"), a("Abgrund", "Abyss", "Бездна"),
        a("Sturm", "Storm", "Буря"), a("Urknall", "Big Bang", "Большой взрыв"), a("Gezeiten", "Tides", "Приливы"), a("Portal", "Portal", "Портал"))
    val UPDATES = a("Updates", "Updates", "Обновления")
    val UPDATES_TITLE = a("UPDATE-LOG", "UPDATE LOG", "ЖУРНАЛ ОБНОВЛЕНИЙ")
    val CHANGELOG = arrayOf(
        arrayOf(a("1.6", "1.6", "1.6"), a("1000 Level, Dimensionen 11–18 (Gezeiten, Portalwelt, Kreiselwind, Eisleere, Doppelsonne, Zeitraffer, Spiegelsturm, Finale), 40 Himmelskörper, Modi Präzision/Zufall/Hardcore, 48 Fähigkeiten, 10 Skins, 4 Spuren, 2 Songs, 4 Hintergründe, 13 Erfolge", "1000 levels, dimensions 11–18 (Tides, Portal world, Whirlwind, Frozen void, Twin suns, Time warp, Mirror storm, Finale), 40 celestial bodies, modes Precision/Random/Hardcore, 48 skills, 10 skins, 4 trails, 2 songs, 4 backgrounds, 13 achievements", "1000 уровней, измерения 11–18 (Приливы, Мир порталов, Вихревой ветер, Ледяная пустота, Двойное солнце, Ускоренное время, Зеркальная буря, Финал), 40 небесных тел, режимы Точность/Случай/Хардкор, 48 навыков, 10 скинов, 4 следа, 2 песни, 4 фона, 13 достижений")),
        arrayOf(a("1.5.2", "1.5.2", "1.5.2"), a("Sprachknopf im Hauptmenü (rechts oben): Tippen wechselt Deutsch → Englisch → Russisch", "Language button in the main menu (top right): tap to switch German → English → Russian", "Кнопка языка в главном меню (справа вверху): нажми, чтобы переключить немецкий → английский → русский")),
        arrayOf(a("1.5.1", "1.5.1", "1.5.1"), a("Perfekte Landungen repariert (direkt auf den Planeten zielen), dritte Krone wieder erreichbar, Übersetzungen ergänzt", "Perfect landings fixed (aim straight at the planet), third crown reachable again, translations completed", "Идеальные посадки исправлены (целься прямо в планету), третья корона снова доступна, переводы дополнены")),
        arrayOf(a("1.5", "1.5", "1.5"), a("3 neue Modi (Überleben, Sternenregen, Marathon), 7-Tage-Belohnungskalender, Wochenend-Bonus, 10 Skins, 6 Spuren, 2 Songs, 11 Erfolge", "3 new modes (Survival, Star rain, Marathon), 7-day reward calendar, weekend bonus, 10 skins, 6 trails, 2 songs, 11 achievements", "3 новых режима (Выживание, Звёздный дождь, Марафон), календарь наград на 7 дней, бонус выходных, 10 скинов, 6 следов, 2 песни, 11 достижений")),
        arrayOf(a("1.4.1", "1.4.1", "1.4.1"), a("Online-Bots mit Fähigkeiten und Extras (Schild, Boost, Bonuspunkte), immer auf dein Level abgestimmt; Web: PC-Modus mit Vollbild und Tastatur", "Online bots with skills and extras (shield, boost, bonus points), always matched to your level; web: PC mode with fullscreen and keyboard", "Онлайн-боты с навыками и бонусами (щит, ускорение, очки) под твой уровень; веб: режим ПК с полным экраном и клавиатурой")),
        arrayOf(a("1.4", "1.4", "1.4"), a("Riesiger Fähigkeitenbaum mit 37 Knoten, Dimension 9 Sturmfront und 10 Urknall, 600 Level, 10 neue Himmelskörper", "Huge skill tree with 37 nodes, dimension 9 Storm front and 10 Big Bang, 600 levels, 10 new celestial bodies", "Огромное дерево навыков (37 узлов), измерения 9 и 10, 600 уровней, 10 новых небесных тел")),
        arrayOf(a("1.3", "1.3", "1.3"), a("Clans mit Clan-Code, Mitglieder hinzufügen und Clan-Chat, eigener Spielmodi-Knopf, Menü-Zurück direkt zum Hauptmenü", "Clans with clan code, add members and clan chat, separate game modes button, menu back goes straight home", "Кланы с кодом, добавление участников и чат клана, отдельная кнопка режимов, «назад» сразу в главное меню")),
        arrayOf(a("1.2", "1.2", "1.2"), a("Fähigkeitenbaum, Mini-Modi (Sternenjagd, Sprint, Zen), mehr Sterne, neue Effekte, 2 neue Songs, Hintergrund-Stile, Update-Log, Schnellzugriff im Menü", "Skill tree, mini modes (Star rush, Sprint, Zen), more stars, new effects, 2 new songs, background styles, update log, menu shortcuts", "Дерево навыков, мини-режимы, больше звёзд, новые эффекты, 2 новые песни, стили фона, журнал обновлений, быстрый доступ в меню")),
        arrayOf(a("1.1", "1.1", "1.1"), a("Fairere Level, kürzere Runden, Combos, Bestzeiten, Skins mit Fähigkeiten", "Fairer levels, shorter runs, combos, best times, skins with abilities", "Честнее уровни, короче забеги, комбо, рекорды времени, скины со способностями")),
        arrayOf(a("1.0", "1.0", "1.0"), a("500 Level, Dimension 7 & 8, Profil, Avatare, Chat, Freunde-Nachrichten, Bots im 1v1", "500 levels, dimensions 7 & 8, profile, avatars, chat, friend messages, 1v1 bots", "500 уровней, измерения 7 и 8, профиль, аватары, чат, сообщения друзьям, боты в 1 на 1")),
        arrayOf(a("0.9", "0.9", "0.9"), a("Online-Konto, Bestenliste, 1v1, Freunde, Dimension 5 & 6", "Online account, leaderboard, 1v1, friends, dimensions 5 & 6", "Онлайн-аккаунт, таблица лидеров, 1 на 1, друзья, измерения 5 и 6")),
        arrayOf(a("0.8", "0.8", "0.8"), a("Umlenken, Boost-Ringe, Asteroiden, Laser, Wurmlöcher, Zeitrennen", "Redirect, boost rings, asteroids, lasers, wormholes, time trial", "Смена курса, ускорители, астероиды, лазеры, червоточины, гонка на время")),
        arrayOf(a("0.7", "0.7", "0.7"), a("300 Level, Dimensionen 2–4, Endlos-Modus", "300 levels, dimensions 2–4, endless mode", "300 уровней, измерения 2–4, бесконечный режим")),
        arrayOf(a("0.5", "0.5", "0.5"), a("3 Sprachen, Missionen, Glücksrad, Truhen, Erfolge", "3 languages, missions, wheel, chests, achievements", "3 языка, миссии, колесо, сундуки, достижения")),
        arrayOf(a("0.3", "0.3", "0.3"), a("Shop, Skins, Spuren, Level-Karte", "Shop, skins, trails, level map", "Магазин, скины, следы, карта уровней")))
    val CLAN = a("CLAN", "CLAN", "КЛАН")
    val CLAN_NONE = a("Du bist in keinem Clan", "You are not in a clan", "Ты не состоишь в клане")
    val CLAN_INFO = a("Gründe einen Clan oder tritt mit einem Clan-Code bei", "Create a clan or join with a clan code", "Создай клан или вступи по коду клана")
    val CLAN_CREATE = a("CLAN GRÜNDEN", "CREATE CLAN", "СОЗДАТЬ КЛАН")
    val CLAN_JOIN = a("BEITRETEN", "JOIN", "ВСТУПИТЬ")
    val CLAN_NAME = a("Clan-Name", "Clan name", "Название клана")
    val CLAN_CODE_HINT = a("Clan-Code (6 Zeichen)", "Clan code (6 characters)", "Код клана (6 символов)")
    val CLAN_CODE = a("Clan-Code: {0}", "Clan code: {0}", "Код клана: {0}")
    val CLAN_MEMBERS = a("Mitglieder: {0}", "Members: {0}", "Участников: {0}")
    val CLAN_ADD = a("+ MITGLIED", "+ MEMBER", "+ УЧАСТНИК")
    val CLAN_CHAT = a("CLAN-CHAT", "CLAN CHAT", "ЧАТ КЛАНА")
    val CLAN_LEAVE = a("VERLASSEN", "LEAVE", "ПОКИНУТЬ")
    val CLAN_CREATED = a("Clan „{0}“ gegründet!", "Clan \"{0}\" created!", "Клан «{0}» создан!")
    val CLAN_JOINED = a("Willkommen im Clan „{0}“!", "Welcome to clan \"{0}\"!", "Добро пожаловать в клан «{0}»!")
    val CLAN_ADDED = a("{0} ist jetzt im Clan", "{0} is now in the clan", "{0} теперь в клане")
    val CLAN_LEFT = a("Clan „{0}“ verlassen", "Left clan \"{0}\"", "Ты покинул клан «{0}»")
    val CLAN_NOT_FOUND = a("Clan nicht gefunden", "Clan not found", "Клан не найден")
    val CLAN_LEADER = a("Gründer", "Founder", "Основатель")
    val MODES_BTN = a("SPIELMODI", "GAME MODES", "РЕЖИМЫ")
    val SKIP_POP = a("SPRUNG +{0}", "SKIP +{0}", "ПРЫЖОК +{0}")
    val T_REDIRECT_HINT = a("Tipp: Im Flug tippen = Umlenken", "Tip: tap in flight to redirect", "Совет: нажми в полёте, чтобы сменить курс")
    val TIME_TRIAL = a("ZEITRENNEN", "TIME TRIAL", "ГОНКА НА ВРЕМЯ")
    val TT_NAMES = arrayOf(a("Kurze Strecke", "Short course", "Короткая трасса"), a("Mittlere Strecke", "Medium course", "Средняя трасса"),
        a("Lange Strecke", "Long course", "Длинная трасса"), a("Dimensionen-Tour", "Dimension tour", "Тур по измерениям"))
    val TT_LEVELS = a("{0} {1} am Stück", "{0} {1} in a row", "{0} {1} подряд")
    val TT_BEST = a("Bestzeit: {0}", "Best time: {0}", "Лучшее время: {0}")
    val TT_NONE = a("Noch keine Zeit", "No time yet", "Времени пока нет")
    val TT_PENALTY = a("+5 Sekunden", "+5 seconds", "+5 секунд")
    val TT_DONE = a("ZIEL ERREICHT!", "FINISHED!", "ФИНИШ!")
    val TT_NEW_BEST = a("NEUE BESTZEIT!", "NEW BEST TIME!", "НОВЫЙ РЕКОРД!")
    val LEVEL_OF = a("LEVEL {0} / {1}", "LEVEL {0} / {1}", "УРОВЕНЬ {0} / {1}")
    val UPG_NAMES = arrayOf(a("Umlenken", "Redirect", "Смена курса"), a("Fangzone", "Capture zone", "Зона захвата"),
        a("Magnet-Dauer", "Magnet time", "Время магнита"), a("Sternen-Bonus", "Star bonus", "Бонус звёзд"), a("Zielhilfe", "Aim assist", "Прицел"))
    val UPG_DESC = arrayOf(
        a("+1 Umlenkung pro Lauf (im Flug tippen)", "+1 redirect per run (tap in flight)", "+1 смена курса за забег (нажми в полёте)"),
        a("Planeten fangen dich früher", "Planets catch you earlier", "Планеты ловят тебя раньше"),
        a("+4 Sekunden Magnet", "+4 seconds of magnet", "+4 секунды магнита"),
        a("+10 % Sterne pro Stufe", "+10% stars per level", "+10 % звёзд за уровень"),
        a("Längere Ziellinie", "Longer aim line", "Длиннее линия прицела"))
    val ITEM_UPG = a("{0} – Stufe {1}", "{0} – level {1}", "{0} – уровень {1}")
    val MAX = a("MAX", "MAX", "МАКС")
    val ENDLESS_LOCKED = a("Erreiche zuerst Level {0}", "Reach level {0} first", "Сначала дойди до уровня {0}")
    val MUSIC_TRACKS = arrayOf(a("Kosmos", "Cosmos", "Космос"), a("Puls", "Pulse", "Пульс"), a("Nebel", "Nebula", "Туманность"), a("Arcade", "Arcade", "Аркада"), a("Galaxie", "Galaxy", "Галактика"), a("Sternenstaub", "Stardust", "Звёздная пыль"), a("Neonfahrt", "Neon drive", "Неоновая поездка"), a("Sternenwalzer", "Star waltz", "Звёздный вальс"), a("Tiefseeecho", "Deep sea echo", "Эхо глубин"), a("Portalpuls", "Portal pulse", "Пульс портала"))
    val DIM3_HINT = a("Die Leere: keine Schwerkraft – ziele genau!", "The Void: no gravity – aim precisely!", "Пустота: нет гравитации – целься точно!")
    val DIM2_HINT = a("Spiegelwelt: Planeten stoßen dich ab!", "Mirror world: planets push you away!", "Зеркальный мир: планеты отталкивают тебя!")

    // ------------------------------------------------------------- Meldungen
    val T_START_SHIELD = a("Start-Schild aktiv", "Starting shield active", "Стартовый щит активен")
    val T_SHIELD = a("Schild aktiv!", "Shield active!", "Щит активен!")
    val T_MAGNET = a("Sternen-Magnet!", "Star magnet!", "Звёздный магнит!")
    val T_SAVED = a("Der Schild hat dich gerettet!", "The shield saved you!", "Щит спас тебя!")
    val T_CHALLENGE = a("Challenge geschafft! +{0} {1}", "Challenge complete! +{0} {1}", "Испытание пройдено! +{0} {1}")
    val T_PLUS_STARS = a("+{0} {1}!", "+{0} {1}!", "+{0} {1}!")
    val T_RESET = a("Fortschritt gelöscht", "Progress deleted", "Прогресс удалён")
    val T_MISSING = a("Dir fehlen noch {0} {1}", "You need {0} more {1}", "Не хватает ещё {0} {1}")
    val T_LEVEL_FIRST = a("Schaffe zuerst Level {0}", "Complete level {0} first", "Сначала пройди уровень {0}")
    val T_NEED_CROWNS = a("Du brauchst {0} {1}", "You need {0} {1}", "Нужно {0} {1}")
    val T_MAX_REVIVES = a("Maximal {0} Wiederbelebungen", "Maximum of {0} revives", "Максимум {0} возрождения")
    val T_MAX_SHIELDS = a("Maximal {0} Start-Schilde", "Maximum of {0} starting shields", "Максимум {0} стартовых щитов")
    val T_BOUGHT = a("Gekauft!", "Purchased!", "Куплено!")
    val T_UNLOCKED = a("Freigeschaltet!", "Unlocked!", "Открыто!")
    val T_WON_STARS = a("Gewonnen: {0} {1}!", "You won {0} {1}!", "Выигрыш: {0} {1}!")
    val T_WON_REVIVE = a("Gewonnen: 1 Wiederbelebung!", "You won 1 revive!", "Выигрыш: 1 возрождение!")
    val T_WON_SHIELD = a("Gewonnen: 1 Start-Schild!", "You won 1 starting shield!", "Выигрыш: 1 стартовый щит!")

    // ------------------------------------------------------------- Dialoge
    val BUY_TITLE = a("Kaufen?", "Buy?", "Купить?")
    val BUY_FOR = a("für {0} {1}", "for {0} {1}", "за {0} {1}")
    val ITEM_SKIN = a("Skin „{0}“", "Skin “{0}”", "Скин «{0}»")
    val ITEM_TRAIL = a("Spur „{0}“", "Trail “{0}”", "След «{0}»")
    val ITEM_REVIVE = a("1 Wiederbelebung", "1 revive", "1 возрождение")
    val ITEM_SHIELD = a("1 Start-Schild", "1 starting shield", "1 стартовый щит")
    val RESET_TITLE = a("Wirklich zurücksetzen?", "Really reset?", "Точно сбросить?")
    val RESET_LINE_1 = a("Sterne, Skins, Level, Kronen", "Stars, skins, levels, crowns", "Звёзды, скины, уровни, короны")
    val RESET_LINE_2 = a("und Erfolge werden gelöscht.", "and achievements will be deleted.", "и достижения будут удалены.")
    val DAILY_TITLE = a("Täglicher Bonus", "Daily bonus", "Ежедневный бонус")
    val WEEKEND = a("★ Wochenend-Bonus: doppelte Sterne für neue Level", "★ Weekend bonus: double stars for new levels", "★ Бонус выходных: двойные звёзды за новые уровни")
    val DAILY_CHEST = a("Truhe sofort bereit", "chest ready now", "сундук готов сразу")
    val DAILY_DAY = a("Tag {0} in Folge", "Day {0} in a row", "День {0} подряд")
    val NEWS_TITLE = a("Neu in Version {0}", "New in version {0}", "Новое в версии {0}")
    val NEWS = arrayOf(
        a("• 1000 Level! 8 neue Dimensionen (11–18)", "• 1000 levels! 8 new dimensions (11–18)", "• 1000 уровней! 8 новых измерений (11–18)"),
        a("• 3 neue Modi: Präzision, Zufall, Hardcore", "• 3 new modes: Precision, Random, Hardcore", "• 3 новых режима: Точность, Случай, Хардкор"),
        a("• Fähigkeitenbaum: 11 neue Fähigkeiten (48 insgesamt)", "• Skill tree: 11 new skills (48 in total)", "• Дерево навыков: 11 новых навыков (всего 48)"),
        a("• 10 neue Skins mit 3 neuen Formen, 4 neue Spuren", "• 10 new skins with 3 new shapes, 4 new trails", "• 10 новых скинов с 3 новыми формами, 4 новых следа"),
        a("• 2 neue Songs, 4 neue Hintergründe", "• 2 new songs, 4 new backgrounds", "• 2 новые песни, 4 новых фона"),
        a("• 13 neue Erfolge und 40 neue Himmelskörper", "• 13 new achievements and 40 new celestial bodies", "• 13 новых достижений и 40 новых небесных тел")
    )

    // ------------------------------------------------------------- Missionen & Truhe
    val MISSIONS = a("MISSIONEN", "MISSIONS", "МИССИИ")
    val MISSION_DESC = arrayOf(
        a("Sammle {0} {1}", "Collect {0} {1}", "Собери {0} {1}"),
        a("{0} perfekte Landungen", "{0} perfect landings", "{0} идеальных посадок"),
        a("Erreiche {0} Planeten", "Reach {0} planets", "Достигни {0} планет"),
        a("Schaffe {0} {1}", "Complete {0} {1}", "Пройди {0} {1}"),
        a("{0} Punkte in einer Endlos-Runde", "{0} points in one endless run", "{0} очков за одну бесконечную игру"),
        a("Sammle {0} {1}", "Collect {0} {1}", "Собери {0} {1}"),
        a("Drehe am Glücksrad", "Spin the lucky wheel", "Покрути колесо удачи")
    )
    val MISSION_NEW_IN = a("Neue Missionen in {0} h {1} min", "New missions in {0} h {1} min", "Новые миссии через {0} ч {1} мин")
    val MISSION_DONE_ALL = a("Alle Missionen erledigt – stark!", "All missions done – great job!", "Все миссии выполнены – отлично!")
    val T_MISSION = a("Mission erfüllt! Hol dir die Belohnung", "Mission complete! Claim your reward", "Миссия выполнена! Забери награду")
    val CHEST = a("TRUHE", "CHEST", "СУНДУК")
    val T_CHEST_WAIT = a("Truhe bereit in {0} h {1} min", "Chest ready in {0} h {1} min", "Сундук будет готов через {0} ч {1} мин")
    val T_CHEST = a("Truhe geöffnet: +{0} {1}!", "Chest opened: +{0} {1}!", "Сундук открыт: +{0} {1}!")

    // ------------------------------------------------------------- Shop
    val TABS = arrayOf(a("SKINS", "SKINS", "СКИНЫ"), a("SPUREN", "TRAILS", "СЛЕДЫ"), a("EXTRAS", "EXTRAS", "БОНУСЫ"), a("KÖNNEN", "SKILLS", "НАВЫКИ"))
    val REQ_LEVEL = a("Ab Level {0}", "From level {0}", "С уровня {0}")
    val REQ_CROWNS = a("{0} {1} nötig", "{0} {1} needed", "Нужно {0} {1}")
    val ACTIVE = a("AKTIV", "ACTIVE", "ВЫБРАН")
    val SELECT = a("Auswählen", "Select", "Выбрать")
    val FREE = a("GRATIS", "FREE", "БЕСПЛАТНО")
    val X_REVIVE = a("Wiederbelebung", "Revive", "Возрождение")
    val X_REVIVE_DESC = a("Nach einem Absturz weiterspielen", "Keep playing after a crash", "Продолжай игру после крушения")
    val X_SHIELD = a("Start-Schild", "Starting shield", "Стартовый щит")
    val X_SHIELD_DESC = a("Schützt einmal – startet automatisch", "Protects once – activates automatically", "Защищает один раз – включается сам")

    // ------------------------------------------------------------- Einstellungen
    val SETTINGS = arrayOf(
        a("Soundeffekte", "Sound effects", "Звуковые эффекты"),
        a("Musik", "Music", "Музыка"),
        a("Vibration", "Vibration", "Вибрация"),
        a("Bildschirmwackeln", "Screen shake", "Тряска экрана"),
        a("FPS-Anzeige", "FPS counter", "Счётчик FPS"),
        a("Grafik", "Graphics", "Графика"),
        a("Sprache", "Language", "Язык"),
        a("Musikstück", "Music track", "Музыка: трек"),
        a("Als App installieren", "Install as app", "Установить как приложение")
    )
    val PC_MODE = a("PC-Modus (Vollbild, Tastatur)", "PC mode (fullscreen, keyboard)", "Режим ПК (полный экран, клавиатура)")
    val PC_ON = a("PC-Modus an: Leertaste/Enter oder Mausklick = springen · F = Vollbild", "PC mode on: Space/Enter or mouse click = jump · F = fullscreen", "Режим ПК: пробел/Enter или клик = прыжок · F = полный экран")
    val PC_OFF = a("PC-Modus aus", "PC mode off", "Режим ПК выключен")
    val GFX_HIGH = a("Hoch", "High", "Высокая")
    val GFX_MEDIUM = a("Mittel", "Medium", "Средняя")
    val GFX_LOW = a("Sparsam", "Low", "Экономная")
    val GFX_HINT = a("Grafik „Mittel“ oder „Sparsam“ = flüssiger auf alten Handys", "“Medium” or “Low” graphics = smoother on old phones", "Графика «Средняя» или «Экономная» – плавнее на старых телефонах")

    // ------------------------------------------------------------- Statistik
    val STAT_LABELS = arrayOf(
        a("Level geschafft", "Levels completed", "Пройдено уровней"),
        a("Kronen", "Crowns", "Короны"),
        a("Rekord (Endlos)", "Best (endless)", "Рекорд (бесконечно)"),
        a("Spiele", "Games", "Игры"),
        a("Planeten erreicht", "Planets reached", "Достигнуто планет"),
        a("Perfekte Landungen", "Perfect landings", "Идеальные посадки"),
        a("Beste Perfekt-Serie", "Best perfect streak", "Лучшая серия"),
        a("Sterne gesammelt", "Stars collected", "Собрано звёзд"),
        a("Power-ups", "Power-ups", "Бонусы"),
        a("Wiederbelebungen", "Revives", "Возрождения"),
        a("Tages-Challenges", "Daily challenges", "Ежедневные испытания"),
        a("Glücksrad", "Lucky wheel", "Колесо удачи"),
        a("Missionen", "Missions", "Миссии"),
        a("Truhen", "Chests", "Сундуки"),
        a("Umlenkungen", "Redirects", "Смены курса"),
        a("Übersprungene Planeten", "Planets skipped", "Пропущено планет"),
        a("Spielzeit", "Play time", "Время игры")
    )
    val TIME_HM = a("{0} h {1} min", "{0} h {1} min", "{0} ч {1} мин")
    val TIME_M = a("{0} min", "{0} min", "{0} мин")
}
