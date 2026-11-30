package de.engelcode.orbit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Shader
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * ORBIT – Bildschirme, Menüs, Shop, Level-Karte, Erfolge, Einstellungen.
 * Die eigentliche Spielwelt steckt in World.kt.
 */
class Game(context: Context) : World.Listener, Net.Listener {

    companion object {
        const val VERSION_CODE = 24
        const val VERSION_NAME = "1.6.0"
        const val W = 1000f

        // Knopf-Stile
        private const val S_PRIMARY = 0
        private const val S_GLASS = 1
        private const val S_DANGER = 2
        private const val S_ROUND = 3
        private const val S_BACK = 4
        private const val S_GREEN = 5
        private const val S_INVISIBLE = 6
        private const val S_GOLD = 7

        // Dialoge
        private const val D_NONE = 0
        private const val D_BUY = 1
        private const val D_RESET = 2
        private const val D_DAILY = 3
        private const val D_NEWS = 4
        private const val D_INVITE = 5
        private const val D_REMOVE = 6
        private const val D_PLAYER = 7

        private const val CHALLENGE_GOAL = 15
        private const val CHALLENGE_REWARD = 60
        private const val SPIN_PRICE = 60

        // Glücksrad: 0 = Sterne, 1 = Wiederbelebung, 2 = Start-Schild
        private val WHEEL_KIND = intArrayOf(0, 0, 1, 0, 0, 2, 0, 0)
        private val WHEEL_VAL = intArrayOf(20, 50, 1, 10, 100, 1, 30, 15)
        private val WHEEL_WEIGHT = intArrayOf(20, 10, 8, 22, 4, 10, 14, 12)
        private val WHEEL_COL = intArrayOf(
            0xFF7B61FF.toInt(), 0xFF4CC9F0.toInt(), 0xFF2EE59D.toInt(), 0xFFF15BB5.toInt(),
            0xFFFFD166.toInt(), 0xFF5CC8FF.toInt(), 0xFFFF9F1C.toInt(), 0xFF9B5DE5.toInt()
        )
        private val RANK_AT = intArrayOf(0, 50, 200, 500, 1000, 2500)
    }

    private enum class Screen { MENU, MAP, PLAYING, PAUSED, GAMEOVER, LEVELDONE, SHOP, SETTINGS, STATS, ACHIEVE, WHEEL, MISSIONS, ENDLESS_SEL, ONLINE, LEADER, FRIENDS, QUEUE, VSRESULT, WELCOME, PROFILE, AVATARS, CHAT, DM, SKILLS, CHANGELOG, CLAN }

    private class Btn(val id: Int, var label: String, val style: Int, val icon: Int = -1) {
        var x = 0f; var y = 0f; var w = 0f; var h = 0f
        var visible = true
        var shader: Shader? = null
        fun set(x: Float, y: Float, w: Float, h: Float) { this.x = x; this.y = y; this.w = w; this.h = h }
        fun hit(px: Float, py: Float) = visible && px >= x && px <= x + w && py >= y && py <= y + h
    }

    private val save = Save(context)
    private val sound = Sound(context, save)
    private val gfx = Gfx(context)
    private val world = World(gfx)

    private var scale = 1f
    private var H = 1800f
    private var ready = false

    private var screen = Screen.MENU
    private var screenTime = 0f
    private var time = 0f

    // ---- Knöpfe
    private val bPlay = Btn(1, "", S_INVISIBLE)
    private val bEndless = Btn(2, "", S_GLASS, Gfx.I_INFINITY)
    private val bShop = Btn(3, "", S_ROUND, Gfx.I_SHOP)
    private val bAch = Btn(4, "", S_ROUND, Gfx.I_TROPHY)
    private val bStats = Btn(5, "", S_ROUND, Gfx.I_CHART)
    private val bSettings = Btn(6, "", S_ROUND, Gfx.I_GEAR)
    private val bBack = Btn(7, "", S_BACK)
    private val bPause = Btn(8, "", S_BACK)
    private val bResume = Btn(9, "", S_PRIMARY)
    private val bRestart = Btn(10, "", S_GLASS)
    private val bQuit = Btn(11, "", S_GLASS)
    private val bRevive = Btn(12, "", S_GREEN)
    private val bAgain = Btn(13, "", S_PRIMARY)
    private val bLeave = Btn(14, "", S_GLASS)
    private val bNext = Btn(15, "", S_PRIMARY)
    private val bToMap = Btn(16, "", S_GLASS)
    private val bTab = Array(4) { Btn(if (it < 3) 17 + it else 29, "", S_INVISIBLE) }
    private val bRow = Array(9) { Btn(40 + it, "", S_INVISIBLE) }
    private val bReset = Btn(30, "", S_DANGER)
    private val bDlgA = Btn(31, "OK", S_PRIMARY)
    private val bDlgB = Btn(32, "", S_GLASS)
    private val bBuyRevive = Btn(33, "", S_GOLD)
    private val bBuyShield = Btn(34, "", S_GOLD)
    private val bChallenge = Btn(35, "", S_GLASS, Gfx.I_TARGET)
    private val bWheel = Btn(36, "", S_GLASS, Gfx.I_WHEEL)
    private val bSpin = Btn(37, "", S_GOLD)
    private val bMissions = Btn(38, "", S_ROUND, Gfx.I_LIST)
    private val bChest = Btn(39, "", S_GLASS, Gfx.I_CHEST)

    private val bOnline = Btn(60, "", S_GLASS, Gfx.I_GLOBE)
    private val bLogin = Btn(61, "", S_PRIMARY)
    private val bRegister = Btn(62, "", S_GLASS)
    private val bRename = Btn(63, "", S_GLASS)
    private val bLogout = Btn(64, "", S_GLASS)
    private val bBoard = Btn(65, "", S_GLASS, Gfx.I_TROPHY)
    private val bQuick = Btn(66, "", S_PRIMARY)
    private val bFriendsB = Btn(67, "", S_GLASS, Gfx.I_HEART)
    private val bAddFriend = Btn(68, "", S_PRIMARY)
    private val bVsAgain = Btn(69, "", S_PRIMARY)
    private val bVsBack = Btn(70, "", S_GLASS)
    private val bLb = Array(4) { if (it < 3) Btn(71 + it, "", S_INVISIBLE) else Btn(91, "", S_INVISIBLE) }
    private val bForgot = Btn(74, "", S_INVISIBLE)
    private val bWGuest = Btn(75, "", S_GLASS)
    private val bWLogin = Btn(76, "", S_PRIMARY)
    private val bWReg = Btn(77, "", S_GLASS)
    private val bWLang = Btn(78, "", S_ROUND, Gfx.I_GLOBE)
    private val bWGoogle = Btn(79, "", S_GLASS)
    private val welcomeBtns = arrayOf(bWGuest, bWLogin, bWReg, bWLang, bWGoogle)
    private val bProfile = Btn(80, "", S_ROUND, Gfx.I_CROWN)
    private val bPName = Btn(81, "", S_GLASS)
    private val bPAvatar = Btn(82, "", S_GLASS)
    private val bPPhoto = Btn(83, "", S_GLASS)
    private val bPPub = Btn(84, "", S_GLASS)
    private val bPFriends = Btn(85, "", S_GLASS, Gfx.I_HEART)
    private val bPChat = Btn(86, "", S_GLASS, Gfx.I_GLOBE)
    private val bPStats = Btn(87, "", S_GLASS, Gfx.I_CHART)
    private val bPAccount = Btn(88, "", S_PRIMARY)
    private val bChatB = Btn(89, "", S_GLASS, Gfx.I_GLOBE)
    private val bChatWrite = Btn(90, "", S_PRIMARY)
    private val profileBtns = arrayOf(bBack, bPName, bPAvatar, bPPhoto, bPPub, bPFriends, bPChat, bPStats, bPAccount)
    private val chatBtns = arrayOf(bBack, bChatWrite)
    private val bDmWrite = Btn(92, "", S_PRIMARY)
    private val bDmPhoto = Btn(93, "", S_GLASS)
    private val bDmDuel = Btn(94, "", S_GLASS)
    private val bDmRemove = Btn(95, "", S_INVISIBLE)
    private val dmBtns = arrayOf(bBack, bDmWrite, bDmPhoto, bDmDuel)
    private val dmClanBtns = arrayOf(bBack, bDmWrite, bDmPhoto)
    private val bSkillBuy = Btn(96, "", S_PRIMARY)
    private val skillBtns = arrayOf(bBack, bSkillBuy)
    private val bBgStyle = Btn(97, "", S_INVISIBLE)
    private val bLogSet = Btn(98, "", S_INVISIBLE)
    private val bPcMode = Btn(110, "", S_INVISIBLE)
    private val bSideBoard = Btn(99, "", S_ROUND, Gfx.I_TROPHY)
    private val bSideFriends = Btn(100, "", S_ROUND, Gfx.I_HEART)
    private val bSideChat = Btn(101, "", S_ROUND, Gfx.I_GLOBE)
    private val bSideLog = Btn(102, "", S_ROUND, Gfx.I_LIST)
    private val bSideLang = Btn(111, "", S_INVISIBLE)
    private val bSideClan = Btn(103, "", S_ROUND, Gfx.I_CROWN)
    private val bClanB = Btn(104, "", S_GLASS, Gfx.I_CROWN)
    private val bClanCreate = Btn(105, "", S_PRIMARY)
    private val bClanJoin = Btn(106, "", S_GLASS)
    private val bClanAdd = Btn(107, "", S_PRIMARY)
    private val bClanChat = Btn(108, "", S_GLASS, Gfx.I_GLOBE)
    private val bClanLeave = Btn(109, "", S_GLASS)
    private val clanNoBtns = arrayOf(bBack, bClanCreate, bClanJoin)
    private val clanBtns = arrayOf(bBack, bClanAdd, bClanChat, bClanLeave)
    private var fromSide = false
    private val onlineInBtns = arrayOf(bBack, bRename, bLogout, bBoard, bQuick, bFriendsB, bChatB, bClanB)
    private val onlineOutBtns = arrayOf(bBack, bLogin, bRegister, bBoard, bQuick, bFriendsB, bChatB, bClanB)
    private val leaderBtns = arrayOf(bBack, bLb[0], bLb[1], bLb[2], bLb[3])
    private val friendBtns = arrayOf(bBack, bAddFriend)
    private val vsBtns = arrayOf(bVsAgain, bVsBack)

    private val menuBtns = arrayOf(bSideBoard, bSideFriends, bSideChat, bSideClan, bSideLog, bSideLang, bPlay, bEndless, bOnline, bChallenge, bWheel, bChest, bShop, bMissions, bAch, bProfile, bSettings)
    private val playBtns = arrayOf(bPause)
    private val pauseBtns = arrayOf(bResume, bRestart, bQuit)
    private val overBtns = arrayOf(bRevive, bAgain, bLeave)
    private val doneBtns = arrayOf(bNext, bToMap)
    private val shopBtns = arrayOf(bBack, bTab[0], bTab[1], bTab[2], bTab[3], bBuyRevive, bBuyShield)
    private val setBtns = arrayOf(bBack, bRow[0], bRow[1], bRow[2], bRow[3], bRow[4], bRow[5], bRow[6], bRow[7], bRow[8], bBgStyle, bLogSet, bPcMode, bReset)
    private val wheelBtns = arrayOf(bBack, bSpin)
    private val backBtns = arrayOf(bBack)
    private val dlgBtns = arrayOf(bDlgA, bDlgB)

    // ---- Eingabe
    private var pressed: Btn? = null
    private var downY = 0f
    private var dragging = false
    private var scrollStart = 0f
    private var shopScroll = 0f
    private var mapScroll = 0f
    private var achScroll = 0f

    // ---- Dialog / Toast
    private var dialog = D_NONE
    private var dlgTitle = ""
    private var dlgLines: Array<String> = arrayOf()
    private var dlgTwo = false
    private var dlgTop = 0f
    private var dlgH = 0f
    private var toast = ""
    private var toastT = 0f
    private var pendingTab = 0
    private var pendingItem = 0
    private var pendingDay = 0L
    private var pendingStreak = 0
    private var pendingBonus = 0
    private var newsChecked = false

    // ---- Shop
    private var shopTab = 0
    private val UPG_H = 200f
    private val UPG_STEP = 222f
    private val UPG_PRICE = arrayOf(intArrayOf(300, 900, 2000), intArrayOf(250, 800, 1800), intArrayOf(200, 600, 1400),
        intArrayOf(500, 1500, 3500), intArrayOf(150, 500, 1200))
    private val UPG_COL = intArrayOf(Gfx.ACCENT, Gfx.GREEN, Gfx.ORANGE, Gfx.GOLD, Gfx.SHIELD)
    private val UPG_ICON = intArrayOf(Gfx.I_TARGET, Gfx.I_PLUS, Gfx.I_MAGNET, Gfx.I_CROWN, Gfx.I_EYE)
    private val upgPrice = Array(5) { "" }
    private var redirStr = ""
    private var redirVal = -1

    // Zeitrennen
    private val TT_COURSES = arrayOf(intArrayOf(3, 6, 9), intArrayOf(12, 18, 24, 30, 36), IntArray(10) { (it + 1) * 10 },
        intArrayOf(50, 160, 210, 260, 310, 360))
    private val TT_REWARD = intArrayOf(30, 60, 120, 250)
    private val TT_N = 4
    private var ttCourse = -1
    private var ttIdx = 0
    private var ttTime = 0f
    private var ttStr = ""
    private var ttShown = -1
    private var ttLevelStr = ""
    private val ttBestStr = Array(4) { "" }
    private val ttInfoStr = Array(4) { "" }
    private val skinPrice = Array(Skins.skins.size) { Skins.skins[it].price.toString() }
    private val trailPrice = Array(Skins.trails.size) { Skins.trails[it].price.toString() }
    private val skinReq = Array(Skins.skins.size) { "" }
    private val trailReq = Array(Skins.trails.size) { "" }
    private val prevX = FloatArray(24)
    private val prevY = FloatArray(24)

    // ---- Menü-Deko (Skin kreist um den Spielknopf)
    private val menuTX = FloatArray(24)
    private val menuTY = FloatArray(24)
    private var menuHead = 0
    private var menuCount = 0

    // ---- Lauf
    private var runLevel = 0
    private var runDim = 1
    private var runTime = 0f
    private var cStars = 0; private var cBonus = 0; private var cCaptures = 0; private var cPerfects = 0
    private var runCounted = false
    private var runEarned = 0
    private var runRevives = 0
    private var newRecord = false
    private var winTimer = 0f
    private var levelReward = 0
    private var firstClear = false
    private var crownsWon = 0
    private var crownsNew = 0
    private var crownSounds = 0
    private var perfOk = false

    // ---- Texte (Cache)
    private var fpsAcc = 0f; private var fpsFrames = 0; private var fpsShown = 60
    private var fpsStr = "60 FPS"; private var fpsVal = -1
    private var scoreStr = "0"; private var scoreVal = -1
    private var starsStr = "0"; private var starsVal = -1
    private var crownStr = "0"; private var crownVal = -1
    private var progStr = ""; private var progVal = -1
    private var levelStr = ""
    private var bestStr = ""
    private var earnedStr = ""
    private var perfStr = ""
    private var nextStr = ""
    private var statLabels = arrayOf<String>()
    private var statValues = arrayOf<String>()
    private val levelNum = Array(Levels.COUNT + 1) { it.toString() }
    private val achRewardStr = Array(Achievements.list.size) { Achievements.list[it].reward.toString() }
    private val achProgStr = Array(Achievements.list.size) { "" }
    private val achDescStr = Array(Achievements.list.size) { "" }
    private val achTitleStr = Array(Achievements.list.size) { "" }
    private var achBadge = 0
    private var rankStr = ""
    private val dimTitles = Array(Levels.DIMS) { "" }
    private val DIM_COL = intArrayOf(Gfx.ACCENT, 0xFFF15BB5.toInt(), 0xFF2EE5C8.toInt(), 0xFFFF9F1C.toInt(), 0xFF8FD3FF.toInt(), 0xFFE040FB.toInt(), 0xFF64FFDA.toInt(), 0xFFFF1744.toInt(), 0xFF90A4AE.toInt(), 0xFFFFD54F.toInt(), 0xFF26C6DA.toInt(), 0xFFFF4081.toInt()) + Gfx.DIM_EXTRA_COL
    private val dimBestStr = Array(Levels.DIMS) { "" }
    private val dimLockStr = Array(Levels.DIMS) { "" }
    private var missionBadge = 0
    private var chestLabelMin = -1
    private val missionDescStr = arrayOf("", "", "")
    private val missionProgStr = arrayOf("", "", "")
    private var missionTimerStr = ""
    private var missionTimerMin = -1
    private var rankIdx = 0

    // ---- Tages-Challenge
    private var challengeRun = false
    private var challengeStr = ""
    private var challengeVal = -1

    // ---- Glücksrad
    private var wheelAngle = 0f
    private var spinning = false
    private var spinT = 0f
    private var spinFrom = 0f
    private var spinTo = 0f
    private var spinPrize = 0
    private var spinTick = 0
    private val wheelLabel = Array(8) { if (WHEEL_KIND[it] == 0) WHEEL_VAL[it].toString() else "" }
    private val pointerPath = android.graphics.Path().apply { moveTo(-34f, 0f); lineTo(34f, 0f); lineTo(0f, 58f); close() }
    private var musicTimer = 0f

    init {
        world.listener = this
        world.quality = save.gfx
        world.shakeOn = save.shake
        L.set(if (save.lang < 0) L.systemDefault() else save.lang)
        val np = context.getSharedPreferences("orbitnet", Context.MODE_PRIVATE)
        Net.init({ np.getString(it, "") ?: "" }, { k, v -> np.edit().putString(k, v).apply() })
        Net.listener = this
        applyTexts()
        migrateOldTree()
        Platform.googlePending { rt -> if (!rt.isNullOrEmpty()) Net.googleLogin(rt) { ok -> if (ok) afterLogin() } }
    }

    fun debugInfo(): String = "screen=" + screen + " level=" + runLevel + " dim=" + runDim + " fps=" + fpsShown + " vs=" + versus + " gfx=" + save.gfx

    private fun reqText(lv: Int, cr: Int) = when {
        lv > 0 -> L.f(L.REQ_LEVEL, lv)
        cr > 0 -> L.f(L.REQ_CROWNS, cr, L.crowns(cr))
        else -> ""
    }

    /** Alle festen Texte in der aktuellen Sprache setzen. */
    private fun applyTexts() {
        gfx.applyLanguage(L.cur)
        Platform.setPcMode(save.pcMode, L.cur, false)
        bMissions.label = L.t(L.MISSIONS)
        bShop.label = L.t(L.SHOP); bAch.label = L.t(L.ACHIEVEMENTS); bStats.label = L.t(L.STATS); bSettings.label = L.t(L.OPTIONS)
        bChallenge.label = L.t(L.CHALLENGE); bWheel.label = L.t(L.WHEEL)
        bOnline.label = L.t(L.ONLINE)
        bLogin.label = L.t(L.LOGIN); bRegister.label = L.t(L.REGISTER)
        bRename.label = L.t(L.RENAME); bLogout.label = L.t(L.LOGOUT)
        bBoard.label = L.t(L.LEADERBOARD); bQuick.label = L.t(L.VS_QUICK); bFriendsB.label = L.t(L.FRIENDS)
        bAddFriend.label = L.t(L.ADD_FRIEND); bVsAgain.label = L.t(L.VS_AGAIN); bVsBack.label = L.t(L.ONLINE)
        for (i in 0 until 4) bLb[i].label = L.t(L.LB_TABS[i])
        bForgot.label = L.t(L.FORGOT_PW)
        bWGuest.label = L.t(L.GUEST_PLAY); bWLogin.label = L.t(L.LOGIN); bWReg.label = L.t(L.REGISTER)
        bWGoogle.label = "G  " + L.t(L.NET_GOOGLE_BTN); bWLang.label = L.t(L.SETTINGS_LANG)
        bProfile.label = L.t(L.PROFILE); bPName.label = L.t(L.RENAME); bPAvatar.label = L.t(L.AVATAR)
        bPFriends.label = L.t(L.FRIENDS); bPChat.label = L.t(L.CHAT); bPStats.label = L.t(L.STATS)
        bChatB.label = L.t(L.CHAT); bChatWrite.label = L.t(L.CHAT_WRITE)
        bDmWrite.label = L.t(L.CHAT_WRITE); bDmPhoto.label = L.t(L.DM_PHOTO); bDmDuel.label = L.t(L.DUEL)
        bSkillBuy.label = L.t(L.SKILL_UNLOCK)
        bClanB.label = L.t(L.CLAN); bClanCreate.label = L.t(L.CLAN_CREATE); bClanJoin.label = L.t(L.CLAN_JOIN)
        bClanAdd.label = L.t(L.CLAN_ADD); bClanChat.label = L.t(L.CLAN_CHAT); bClanLeave.label = L.t(L.CLAN_LEAVE)
        refreshProfileLabels()
        bResume.label = L.t(L.RESUME); bRestart.label = L.t(L.RESTART); bQuit.label = L.t(L.MENU)
        bAgain.label = L.t(L.AGAIN); bNext.label = L.t(L.NEXT_LEVEL); bToMap.label = L.t(L.TO_MAP)
        bReset.label = L.t(L.RESET_BTN)
        for (i in 0 until 4) bTab[i].label = L.t(L.TABS[i])
        for (i in 0 until 5) upgPrice[i] = UPG_PRICE[i][min(save.upg[i], 2)].toString()
        redirVal = -1
        for (i in skinReq.indices) skinReq[i] = reqText(Skins.skins[i].reqLevel, Skins.skins[i].reqCrowns)
        for (i in trailReq.indices) trailReq[i] = reqText(Skins.trails[i].reqLevel, Skins.trails[i].reqCrowns)
        starsVal = -1; crownVal = -1; scoreVal = -1; progVal = -1; challengeVal = -1
        refreshMenuTexts()
    }

    // ===================================================================== Von außen

    fun resize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        scale = w / W
        H = h / scale
        world.resize(H)
        if (!ready) {
            world.reset(0)
            ready = true
            refreshMenuTexts()
        }
        layout()
    }

    fun onPause() {
        if (screen == Screen.PLAYING && !world.won) go(Screen.PAUSED)
        sound.pauseAll()
    }

    fun onResume() = sound.resumeAll()

    fun release() = sound.release()

    fun onBack(): Boolean {
        if (dialog != D_NONE) {
            if (dialog == D_DAILY) claimDaily() else closeDialog()
            return true
        }
        when (screen) {
            Screen.MENU, Screen.WELCOME -> return false
            Screen.PLAYING -> if (!world.won) go(Screen.PAUSED)
            Screen.PAUSED -> go(Screen.PLAYING)
            Screen.GAMEOVER, Screen.LEVELDONE -> leaveRun()
            Screen.VSRESULT -> if (vsFinal) go(Screen.ONLINE)
            else -> backFrom()
        }
        sound.play(Sound.CLICK)
        return true
    }

    // ===================================================================== Layout

    private fun grad(b: Btn, c1: Int, c2: Int) {
        b.shader = gfx.gradient(b.x, b.y, b.x + b.w, b.y + b.h, c1, c2)
    }

    private fun place(b: Btn, x: Float, y: Float, w: Float, h: Float) {
        b.set(x, y, w, h)
        when (b.style) {
            S_PRIMARY, S_INVISIBLE -> grad(b, Gfx.ACCENT, Gfx.VIOLET)
            S_GREEN -> grad(b, Gfx.GREEN, 0xFF00B4D8.toInt())
            S_DANGER -> grad(b, Gfx.RED, 0xFFFF8A5B.toInt())
            S_GOLD -> grad(b, Gfx.GOLD, Gfx.ORANGE)
        }
    }

    private fun settingRows() = if (Platform.canInstall()) 9 else 8

    private fun layoutSettings() {
        val n = settingRows()
        val pc = Platform.hasPcMode()
        val extra = if (pc) 3 else 2
        val st = min(112f, (H - 520f) / (n + extra))
        for (i in 0 until 9) place(bRow[i], 40f, 225f + i * st, 920f, st - 12f)
        bRow[8].visible = n == 9
        place(bBgStyle, 40f, 225f + n * st, 920f, st - 12f)
        place(bLogSet, 40f, 225f + (n + 1) * st, 920f, st - 12f)
        place(bPcMode, 40f, 225f + (n + 2) * st, 920f, st - 12f)
        bPcMode.visible = pc
        place(bReset, 80f, 225f + (n + extra) * st + 14f, 840f, 100f)
    }

    private fun playCY() = H * 0.43f
    private fun wheelCY() = H * 0.42f

    private fun layout() {
        val cx = W / 2f
        val pcy = playCY()
        place(bPlay, cx - 160f, pcy - 160f, 320f, 320f)
        place(bEndless, 40f, pcy + 330f, 450f, 110f)
        place(bOnline, 510f, pcy + 330f, 450f, 110f)
        place(bLogin, 70f, 410f, 420f, 110f)
        place(bRegister, 510f, 410f, 420f, 110f)
        place(bRename, 70f, 410f, 420f, 110f)
        place(bLogout, 510f, 410f, 420f, 110f)
        place(bBoard, 70f, 660f, 860f, 150f)
        place(bQuick, 70f, 850f, 860f, 150f)
        place(bFriendsB, 70f, 1040f, 860f, 150f)
        place(bAddFriend, 70f, 230f, 860f, 115f)
        place(bForgot, 250f, 560f, 500f, 70f)
        place(bWLogin, cx - 330f, H * 0.40f, 660f, 135f)
        place(bWReg, cx - 330f, H * 0.40f + 160f, 660f, 120f)
        place(bWGuest, cx - 330f, H * 0.40f + 540f, 660f, 120f)
        place(bVsAgain, cx - 290f, H * 0.64f, 580f, 135f)
        place(bVsBack, cx - 290f, H * 0.64f + 160f, 580f, 120f)
        for (i in 0 until 4) place(bLb[i], 50f + i * 225f, 215f, 225f, 92f)
        place(bChatB, 70f, 1230f, 860f, 150f)
        place(bWLang, W - 150f, 60f, 110f, 110f)
        place(bWGoogle, cx - 330f, H * 0.40f + 300f, 660f, 120f)
        place(bPName, 70f, 690f, 420f, 110f)
        place(bPAvatar, 510f, 690f, 420f, 110f)
        place(bPPhoto, 70f, 820f, 420f, 110f)
        place(bPPub, 510f, 820f, 420f, 110f)
        place(bPFriends, 70f, 1010f, 860f, 125f)
        place(bPChat, 70f, 1155f, 860f, 125f)
        place(bPStats, 70f, 1300f, 860f, 125f)
        place(bPAccount, 70f, 1460f, 860f, 130f)
        place(bChatWrite, 70f, H - 160f, 860f, 120f)
        place(bDmWrite, 70f, H - 160f, 620f, 120f)
        place(bDmPhoto, 710f, H - 160f, 220f, 120f)
        place(bDmDuel, W - 270f, 70f, 230f, 95f)
        place(bSkillBuy, 520f, H - 175f, 410f, 120f)
        for ((k, b) in arrayOf(bSideBoard, bSideFriends, bSideChat, bSideClan, bSideLog).withIndex()) place(b, 30f, playCY() - 360f + k * 122f, 104f, 104f)
        place(bSideLang, W - 134f, playCY() - 360f, 104f, 104f)
        place(bClanB, 70f, 1420f, 860f, 150f)
        place(bClanCreate, 70f, 600f, 860f, 140f)
        place(bClanJoin, 70f, 770f, 860f, 125f)
        place(bClanAdd, 70f, 560f, 420f, 115f)
        place(bClanChat, 510f, 560f, 420f, 115f)
        place(bClanLeave, W - 290f, 70f, 250f, 95f)
        place(bChallenge, 40f, pcy + 465f, 293f, 105f)
        place(bWheel, 353f, pcy + 465f, 293f, 105f)
        place(bChest, 666f, pcy + 465f, 293f, 105f)
        place(bSpin, cx - 290f, wheelCY() + 420f, 580f, 140f)
        val ny = H - 300f
        val nav = arrayOf(bShop, bMissions, bAch, bProfile, bSettings)
        for (i in 0 until 5) place(nav[i], 100f + i * 200f - 65f, ny, 130f, 130f)
        place(bBack, 40f, 60f, 110f, 110f)
        place(bPause, 40f, 60f, 110f, 110f)
        val py = H * 0.42f
        place(bResume, cx - 280f, py, 560f, 140f)
        place(bRestart, cx - 280f, py + 170f, 560f, 125f)
        place(bQuit, cx - 280f, py + 320f, 560f, 125f)
        val gy = H * 0.6f
        place(bRevive, cx - 290f, gy, 580f, 135f)
        place(bAgain, cx - 290f, gy + 160f, 580f, 135f)
        place(bLeave, cx - 290f, gy + 320f, 580f, 120f)
        place(bNext, cx - 300f, H * 0.66f, 600f, 140f)
        place(bToMap, cx - 300f, H * 0.66f + 165f, 600f, 125f)
        for (i in 0 until 4) place(bTab[i], 50f + i * 225f, 215f, 225f, 92f)
        layoutSettings()
    }

    // ===================================================================== Ablauf

    private fun go(s: Screen) {
        screen = s
        screenTime = 0f
        pressed = null
        dragging = false
        when (s) {
            Screen.STATS -> buildStats()
            Screen.ACHIEVE -> { buildAch(); achScroll = 0f }
            Screen.MAP -> {
                val cur = min(save.levelDone + 1, Levels.COUNT)
                mapScroll = clampMap(mapU(cur) - H / 2f + 450f)
            }
            Screen.SHOP -> shopScroll = 0f
            Screen.SETTINGS -> layoutSettings()
            Screen.ENDLESS_SEL -> buildEndlessTexts()
            Screen.MENU -> { fromSide = false; refreshMenuTexts() }
            Screen.LEADER -> { shopScroll = 0f; lbDirty = true; Net.loadBoard(); netT = 0f }
            Screen.FRIENDS -> { shopScroll = 0f; Net.loadFriends(); netT = 0f }
            Screen.CHAT -> { shopScroll = 0f; Net.loadChat(); netT = 0f; chatDirty = true }
            Screen.CLAN -> Net.loadClan()
            Screen.DM -> { shopScroll = 0f; netT = 0f; chatDirty = true }
            else -> {}
        }
    }

    private fun refreshMenuTexts() {
        val next = min(save.levelDone + 1, Levels.COUNT)
        nextStr = L.f(L.LEVEL_N, next)
        for (d in 0 until Levels.DIMS) dimTitles[d] = L.f(L.DIMENSION, d + 1)
        missionsToday()
        buildMissions()
        chestLabelMin = -1
        bEndless.label = L.t(L.MODES_BTN)
        achBadge = Achievements.claimableCount(save)
        var r = 0
        for (i in RANK_AT.indices) if (save.planets >= RANK_AT[i]) r = i
        rankIdx = r
        rankStr = if (r < RANK_AT.size - 1) L.f(L.RANK, L.t(L.RANKS[r]), save.planets, RANK_AT[r + 1]) else L.f(L.RANK_MAX, L.t(L.RANKS[r]))
    }

    private fun startRun(level: Int, seed: Long = 0L, dim: Int = runDim) {
        world.quality = save.gfx
        world.shakeOn = save.shake
        runDim = if (level > 0) Levels.dimension(level) else if (seed != 0L) 1 else dim
        world.reset(level, seed, runDim)
        world.redirects = 1 + save.upg[0]
        world.captureMul = 1f + 0.08f * save.upg[1]
        world.magnetBonus = 4f * save.upg[2]
        world.aimMul = 1f + 0.4f * save.upg[4]
        world.comboBonus = 0f
        val perk = Skins.PERKS[save.skin]
        if (perk != null) when (perk.first) {
            Skins.PK_CAPTURE -> world.captureMul += perk.second / 100f
            Skins.PK_MAGNET -> world.magnetBonus += perk.second
            Skins.PK_REDIRECT -> world.redirects += perk.second
            Skins.PK_AIM -> world.aimMul += perk.second / 100f
            Skins.PK_COMBO -> world.comboBonus = perk.second * 0.1f
            Skins.PK_SHIELD -> if ((!versus || Net.isBot) && kotlin.random.Random.nextInt(100) < perk.second) world.giveShield()
        }
        applySkills()
        world.bgStyle = save.bgStyle
        if (mode != 0 && level > 0) mode = 0
        challengeRun = seed != 0L && !versus
        challengeVal = -1
        runLevel = level
        runTime = 0f
        cStars = 0; cBonus = 0; cCaptures = 0; cPerfects = 0
        runCounted = false; runEarned = 0; runRevives = 0; newRecord = false
        winTimer = 0f
        levelStr = if (level > 0) L.f(L.LEVEL_N, level) else ""
        progVal = -1
        go(Screen.PLAYING)
        when (runDim) {
            2 -> showToast(L.t(L.DIM2_HINT))
            3 -> showToast(L.t(L.DIM3_HINT))
            4 -> showToast(L.t(L.DIM4_HINT))
            5 -> showToast(L.t(L.DIM5_HINT))
            6 -> showToast(L.t(L.DIM6_HINT))
            7 -> showToast(L.t(L.DIM7_HINT))
            8 -> showToast(L.t(L.DIM8_HINT))
            9 -> showToast(L.t(L.DIM9_HINT))
            10 -> showToast(L.t(L.DIM10_HINT))
            11 -> showToast(L.t(L.DIM11_HINT))
            12 -> showToast(L.t(L.DIM12_HINT))
            in 13..18 -> showToast(L.t(L.DIM_EXTRA_HINT[runDim - 13]))
        }
        if (!save.redirectHint && (level == 0 || level >= 2)) {
            save.redirectHint = true; save.flush()
            showToast(L.t(L.T_REDIRECT_HINT))
        }
        if (save.shieldStarts > 0 && !versus) {
            save.shieldStarts--
            save.flush()
            world.shield = true
            showToast(L.t(L.T_START_SHIELD))
        }
    }

    private fun leaveRun() {
        if (versus) { Net.report(world.score, true); go(Screen.VSRESULT); return }
        world.reset(0)
        val tt = ttCourse >= 0 || mode != 0
        ttCourse = -1
        mode = 0
        go(if (tt) Screen.ENDLESS_SEL else if (runLevel > 0) Screen.MAP else Screen.MENU)
    }

    // ===================================================================== Endlos-Auswahl

    private fun dimUnlocked(d: Int) = save.levelDone >= Levels.DIM_UNLOCK[d]

    private fun buildEndlessTexts() {
        for (d in 0 until Levels.DIMS) {
            dimBestStr[d] = L.f(L.RECORD, save.bestDim[d])
            dimLockStr[d] = L.f(L.ENDLESS_LOCKED, Levels.DIM_UNLOCK[d])
        }
        for (k in 0 until TT_N) {
            ttBestStr[k] = if (!ttOpen(k)) L.f(L.ENDLESS_LOCKED, TT_COURSES[k].max())
                else if (save.ttBest[k] > 0L) L.f(L.TT_BEST, fmtTime(save.ttBest[k] / 1000f)) else L.t(L.TT_NONE)
            ttInfoStr[k] = L.f(L.TT_LEVELS, TT_COURSES[k].size, L.levels(TT_COURSES[k].size))
        }
    }

    private fun ttTop() = 245f + ((Levels.DIMS + 1) / 2) * 285f

    private fun ttOpen(k: Int) = save.levelDone >= TT_COURSES[k].max()

    private fun fmtTime(t: Float): String {
        val ds = (t * 10f).toInt()
        val m = ds / 600; val sec = (ds / 10) % 60; val d = ds % 10
        return "$m:" + (if (sec < 10) "0" else "") + "$sec.$d"
    }

    private fun startTrial(k: Int) {
        ttCourse = k; ttIdx = 0; ttTime = 0f; ttShown = -1
        startRun(TT_COURSES[k][0])
        ttCourse = k
        ttLevelStr = L.f(L.LEVEL_OF, 1, TT_COURSES[k].size)
    }

    private fun ttAdvance() {
        val k = ttCourse
        val list = TT_COURSES[k]
        if (ttIdx + 1 < list.size) {
            ttIdx++
            startRun(list[ttIdx])
            ttCourse = k
            ttLevelStr = L.f(L.LEVEL_OF, ttIdx + 1, list.size)
            return
        }
        val ms = (ttTime * 1000f).toLong()
        val first = save.ttBest[k] == 0L
        val best = first || ms < save.ttBest[k]
        if (best) save.ttBest[k] = ms
        save.ttDone++
        if (first) save.stars += TT_REWARD[k]
        save.flush()
        sound.play(Sound.WIN)
        ttCourse = -1
        world.reset(0)
        go(Screen.ENDLESS_SEL)
        showToast(L.t(if (best) L.TT_NEW_BEST else L.TT_DONE) + "  " + fmtTime(ttTime) + if (first) "  +${TT_REWARD[k]}★" else "")
    }

    private fun endlessTap(tx: Float, y: Float) {
        val mm = ttTop() + 330f + 70f
        if (y > mm && y < mm + 260f + 2 * 285f) {
            val row = ((y - mm) / 285f).toInt()
            if ((y - mm) - row * 285f > 260f) return
            val k = ((tx - 40f) / 315f).toInt().coerceIn(0, 2) + row * 3
            sound.play(Sound.CLICK); startMode(k + 1)
            return
        }
        val tt = ttTop() + 70f
        if (y > tt && y < tt + 230f) {
            val k = ((tx - 40f) / 235f).toInt().coerceIn(0, TT_N - 1)
            if (ttOpen(k)) { sound.play(Sound.CLICK); startTrial(k) }
            else { sound.play(Sound.ERROR); showToast(L.f(L.ENDLESS_LOCKED, TT_COURSES[k].max())) }
            return
        }
        for (d in 0 until Levels.DIMS) {
            val top = 245f + (d / 2) * 285f
            val x = 40f + (d % 2) * 470f
            if (y < top || y > top + 260f || tx < x || tx > x + 450f) continue
            if (dimUnlocked(d)) { sound.play(Sound.CLICK); startRun(0, 0L, d + 1) }
            else { sound.play(Sound.ERROR); showToast(dimLockStr[d]) }
            return
        }
    }

    private fun drawEndlessSel(c: Canvas) {
        c.save()
        c.clipRect(0f, 200f, W, H)
        c.translate(0f, -shopScroll)
        drawEndlessContent(c)
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, 200f, 0f, Gfx.BG, 235)
        header(c, L.t(L.ENDLESS_TITLE))
        starPill(c, save.stars)
    }

    private fun drawEndlessContent(c: Canvas) {
        val mm = ttTop() + 330f
        gfx.text(c, L.t(L.MINI_MODES), W / 2f, mm + 45f, 40f, Gfx.ACCENT)
        for (k in 0 until MODE_N) {
            val x = 40f + (k % 3) * 315f; val y = mm + 70f + (k / 3) * 285f
            val col = when (k) { 0, 4, 6 -> Gfx.GOLD; 1 -> Gfx.ORANGE; 2 -> Gfx.GREEN; 3, 8 -> Gfx.RED; else -> Gfx.ACCENT }
            gfx.glass(c, x, y, x + 290f, y + 260f, 36f, border = col)
            gfx.icon(c, when (k) { 0 -> Gfx.I_CROWN; 1, 5 -> Gfx.I_SPEED; 2 -> Gfx.I_HEART; 3, 8 -> Gfx.I_SHIELD; 6 -> Gfx.I_TARGET; 7 -> Gfx.I_GLOBE; else -> Gfx.I_CROWN }, x + 145f, y + 50f, 24f, col)
            if (k >= 6) gfx.text(c, L.t(L.NEW_TAG), x + 250f, y + 40f, 20f, Gfx.GOLD, maxW = 70f)
            gfx.text(c, L.t(L.MODE_NAMES[k]), x + 145f, y + 112f, 32f, Color.WHITE, maxW = 260f)
            for ((li, ln) in wrap(L.t(L.MODE_DESC[k]), 24f, 255f).take(2).withIndex()) gfx.text(c, ln, x + 145f, y + 152f + li * 30f, 24f, Gfx.DIM, false, maxW = 265f)
            val idx = when (k) { 2 -> -1; else -> k }
            if (idx >= 0 && save.modeBest[idx] > 0) gfx.text(c, L.f(L.MODE_RECORD, when (k) { 1, 5 -> fmtTime(save.modeBest[idx] / 1000f); 4 -> "★ " + save.modeBest[idx]; else -> save.modeBest[idx].toString() }), x + 145f, y + 215f, 24f, Gfx.GOLD, false, maxW = 260f)
        }
        for (d in 0 until Levels.DIMS) {
            val top = 245f + (d / 2) * 285f
            val x = 40f + (d % 2) * 470f
            val open = dimUnlocked(d)
            val col = DIM_COL[d]
            gfx.glass(c, x, top, x + 450f, top + 260f, 40f, border = if (open) col else Color.WHITE)
            val cx = x + 75f
            if (!save.lowGfx && open) gfx.glowA(c, gfx.planetGlow[4], cx, top + 95f, 95f, 120)
            gfx.circle(c, cx, top + 95f, 48f, if (open) col else Gfx.PANEL2)
            if (open) gfx.text(c, levelNum[d + 1], cx, top + 113f, 52f, Gfx.BG)
            else gfx.icon(c, Gfx.I_LOCK, cx, top + 95f, 22f, Gfx.DIM)
            gfx.text(c, dimTitles[d], x + 140f, top + 70f, 24f, col, align = Paint.Align.LEFT, maxW = 290f)
            gfx.text(c, L.t(L.DIM_NAMES[d]), x + 140f, top + 118f, 34f, if (open) Color.WHITE else Gfx.DIM, align = Paint.Align.LEFT, maxW = 290f)
            gfx.text(c, L.t(L.DIM_RULES[d]), x + 30f, top + 192f, 26f, Gfx.DIM, false, Paint.Align.LEFT, maxW = 390f)
            gfx.text(c, if (open) dimBestStr[d] else dimLockStr[d], x + 30f, top + 235f, 26f, if (open) Gfx.GOLD else Gfx.DIM, open, Paint.Align.LEFT, maxW = 390f)
        }
        val tt = ttTop()
        gfx.text(c, L.t(L.TIME_TRIAL), W / 2f, tt + 45f, 40f, Gfx.ORANGE)
        for (k in 0 until TT_N) {
            val x = 40f + k * 235f
            val y = tt + 70f
            val open = ttOpen(k)
            gfx.glass(c, x, y, x + 215f, y + 230f, 32f, border = if (open) Gfx.ORANGE else Color.WHITE)
            gfx.icon(c, if (open) Gfx.I_SPEED else Gfx.I_LOCK, x + 107f, y + 48f, 22f, if (open) Gfx.ORANGE else Gfx.DIM)
            gfx.text(c, L.t(L.TT_NAMES[k]), x + 107f, y + 112f, 27f, if (open) Color.WHITE else Gfx.DIM, maxW = 195f)
            gfx.text(c, ttInfoStr[k], x + 107f, y + 155f, 22f, Gfx.DIM, false, maxW = 195f)
            gfx.text(c, ttBestStr[k], x + 107f, y + 198f, 21f, if (open) Gfx.GOLD else Gfx.DIM, false, maxW = 195f)
        }
    }

    // ===================================================================== Mini-Modi & Fähigkeitenbaum

    private var mode = 0          // 0 normal, 1 Sternenjagd, 2 Sprint, 3 Zen, 4 Überleben, 5 Sternenregen, 6 Marathon
    private var modeT = 0f
    private var modeStr = ""
    private var modeShown = -1
    private var survBase = 1f
    private val MODE_N = 9
    private var modeEnd = false

    private fun startMode(m: Int) {
        mode = m
        startRun(0, 0L, 1)
        if (m == 8 || m == 9) {
            // Zufall: eine zufällige freigeschaltete Dimension · Hardcore: die höchste freigeschaltete
            val maxDim = Levels.DIM_UNLOCK.indexOfLast { it <= save.levelDone } + 1
            val d = if (m == 8) kotlin.random.Random.nextInt(1, maxDim + 1) else maxDim
            startRun(0, 0L, d)
            showToast(L.f(L.DIMENSION, d) + ": " + L.t(L.DIM_NAMES[d - 1]))
        }
        mode = m
        modeEnd = false
        modeT = when (m) { 1 -> 60f; 5 -> 45f; else -> 0f }
        modeShown = -1; modeTime = 0f
        // Mini-Modi ohne Sterben – außer Überleben, dort zählt jeder Fehler
        world.zen = m < 4 || m == 5 || m == 6
        world.starRain = m == 5
        if (m == 9) world.shield = false   // Hardcore: kein Schild, kein Pardon
        survBase = world.speedMul
    }

    private fun finishMode() {
        val m = mode
        commitRun()
        val result: String
        val best: Boolean
        val ms = (modeTime * 1000f).toInt()
        when (m) {
            7 -> {
                best = world.perfects > save.modeBest[6]
                if (best) save.modeBest[6] = world.perfects
                result = L.f(L.MODE_RESULT_PERFECT, world.perfects)
            }
            1, 4, 8, 9 -> {
                val k = when (m) { 1 -> 0; 4 -> 3; 8 -> 7; else -> 8 }
                best = world.score > save.modeBest[k]
                if (best) save.modeBest[k] = world.score
                result = L.f(L.MODE_RESULT_RUSH, world.score)
            }
            5 -> {
                best = world.runStars > save.modeBest[4]
                if (best) save.modeBest[4] = world.runStars
                result = L.f(L.MODE_RESULT_STARS, world.runStars)
            }
            else -> {
                val k = if (m == 2) 1 else 5
                best = save.modeBest[k] == 0 || ms < save.modeBest[k]
                if (best) save.modeBest[k] = ms
                result = fmtTime(modeTime)
            }
        }
        save.flush()
        sound.play(Sound.WIN)
        mode = 0
        world.reset(0)
        go(Screen.ENDLESS_SEL)
        showToast(result + if (best) "  ·  " + L.t(L.MODE_NEW) else "")
    }

    private var modeTime = 0f

    private fun updateMode(dt: Float) {
        if (mode == 0) return
        modeTime += dt
        when (mode) {
            1, 5 -> { modeT -= dt; if (modeT <= 0f) finishMode() }
            2 -> if (world.captures >= 25) finishMode()
            6 -> if (world.captures >= 50) finishMode()
            4 -> world.speedMul = survBase * (1f + 0.6f * min(modeTime, 150f) / 150f)
            9 -> world.speedMul = survBase * (1f + 0.8f * min(modeTime, 120f) / 120f)
            7 -> if (modeEnd) finishMode()
        }
    }

    private fun drawModeHud(c: Canvas) {
        if (mode == 0 || mode == 3) return
        val v = if (mode == 1 || mode == 5) modeT.coerceAtLeast(0f) else modeTime
        val ds = (v * 10f).toInt() * 1000 + world.captures + world.runStars * 7 + world.perfects * 13
        if (ds != modeShown) {
            modeShown = ds
            modeStr = when (mode) {
                1 -> fmtTime(v)
                2 -> fmtTime(v) + "  ·  " + world.captures + "/25"
                6 -> fmtTime(v) + "  ·  " + world.captures + "/50"
                5 -> fmtTime(v) + "  ·  ★ " + world.runStars
                7 -> L.f(L.MODE_HUD_PERFECT, world.perfects)
                8 -> fmtTime(v) + "  ·  D" + runDim
                else -> { val m10 = (world.speedMul / survBase * 10f).toInt(); fmtTime(v) + "  ·  x" + (m10 / 10) + "." + (m10 % 10) }
            }
        }
        val col = when (mode) { 1, 5, 7 -> Gfx.GOLD; 4, 9 -> Gfx.RED; 8 -> Gfx.ACCENT; else -> Gfx.ORANGE }
        gfx.glass(c, W / 2f - 210f, 320f, W / 2f + 210f, 410f, 40f, border = col)
        gfx.text(c, modeStr, W / 2f, 380f, 40f, col, maxW = 390f)
    }

    // Fähigkeitenbaum (48 Knoten): x, Eltern, Preis, Typ, Wert – Zeilen ergeben sich aus SK_ROWS
    private val SK_DEF = arrayOf(
        intArrayOf(500, -1, 300, 0, 4),
        intArrayOf(220, 0, 600, 1, 6), intArrayOf(500, 0, 600, 2, 4), intArrayOf(780, 0, 600, 3, 15),
        intArrayOf(120, 1, 1000, 4, 10), intArrayOf(320, 1, 1000, 5, 2), intArrayOf(500, 2, 900, 6, 25), intArrayOf(680, 3, 1000, 7, 4), intArrayOf(880, 3, 1100, 0, 4),
        intArrayOf(220, 4, 1600, 1, 8), intArrayOf(400, 6, 1600, 8, 10), intArrayOf(600, 6, 1600, 9, 15), intArrayOf(780, 8, 1800, 0, 4),
        intArrayOf(120, 9, 2400, 11, 20), intArrayOf(320, 9, 2400, 5, 2), intArrayOf(500, 10, 2600, 10, 1), intArrayOf(680, 12, 2400, 3, 10), intArrayOf(880, 12, 2600, 12, 1),
        intArrayOf(220, 13, 3600, 1, 10), intArrayOf(400, 15, 3600, 2, 5), intArrayOf(600, 11, 3600, 9, 15), intArrayOf(780, 16, 3800, 0, 5),
        intArrayOf(120, 18, 5000, 4, 10), intArrayOf(320, 14, 5000, 5, 3), intArrayOf(500, 19, 5500, 8, 15), intArrayOf(680, 21, 5000, 7, 5), intArrayOf(880, 21, 5000, 6, 25),
        intArrayOf(220, 22, 7000, 1, 12), intArrayOf(500, 24, 7500, 10, 1), intArrayOf(780, 26, 7500, 0, 5),
        intArrayOf(320, 27, 9000, 11, 25), intArrayOf(500, 28, 9500, 2, 6), intArrayOf(680, 29, 9000, 9, 20),
        intArrayOf(500, 31, 15000, 13, 0),
        intArrayOf(300, 33, 20000, 1, 15), intArrayOf(700, 33, 20000, 0, 6),
        intArrayOf(500, 34, 30000, 8, 100),
        // 1.6: neue Spitze des Baums
        intArrayOf(250, 36, 35000, 9, 20), intArrayOf(500, 36, 38000, 11, 25), intArrayOf(750, 36, 35000, 12, 2),
        intArrayOf(150, 37, 45000, 1, 15), intArrayOf(400, 37, 45000, 2, 6), intArrayOf(600, 38, 45000, 7, 6), intArrayOf(850, 39, 45000, 5, 3),
        intArrayOf(280, 40, 55000, 10, 1), intArrayOf(500, 42, 60000, 6, 30), intArrayOf(720, 43, 55000, 1, 20),
        intArrayOf(500, 45, 80000, 13, 0)
    )
    private val SK_ROWS = intArrayOf(1, 3, 5, 4, 5, 4, 5, 3, 3, 1, 2, 1, 3, 4, 3, 1)
    private val SK_ROW = IntArray(SK_DEF.size).also { r -> var i = 0; for ((row, n) in SK_ROWS.withIndex()) repeat(n) { r[i++] = row } }
    private val SK_STEP = 210f
    private var skSel = -1
    private var skScroll = 0f
    private val roman = arrayOf("", " I", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X")

    private fun skMaxScroll() = max(0f, (SK_ROWS.size - 1) * SK_STEP - (H - 700f))
    private fun skY(i: Int) = H - 340f - SK_ROW[i] * SK_STEP + skScroll
    private fun hasSkill(i: Int) = save.skillTreeL and (1L shl i) != 0L
    private fun skillOpen(i: Int) = SK_DEF[i][1] < 0 || hasSkill(SK_DEF[i][1])

    private fun skName(i: Int): String {
        val t = SK_DEF[i][3]
        var n = 0
        for (k in 0..i) if (SK_DEF[k][3] == t) n++
        val total = SK_DEF.count { it[3] == t }
        return L.t(L.SK_TYPE_NAMES[t]) + if (total > 1) roman[min(n, 10)] else ""
    }

    private fun skDesc(i: Int): String {
        val t = SK_DEF[i][3]; val v = SK_DEF[i][4]
        val vs = when (t) { 3, 7 -> (v / 10).toString() + "," + (v % 10); 9 -> "0," + v.toString().padStart(2, '0'); else -> v.toString() }
        return if (t == 13) L.t(L.SK_TYPE_DESC[13]) else L.f(L.SK_TYPE_DESC[t], vs)
    }

    private fun applySkills() {
        var sp = 0f; var stars = 0; var cap = 0f; var boostStart = 0f; var rain = 0f; var mag = 0f; var aim = 0f
        var boostLen = 0f; var shield = 0; var combo = 0f; var redir = 0; var radius = 0f; var skip = 0
        for (i in SK_DEF.indices) {
            if (!hasSkill(i)) continue
            val v = SK_DEF[i][4]
            when (SK_DEF[i][3]) {
                0 -> sp += v / 100f; 1 -> stars += v; 2 -> cap += v / 100f; 3 -> boostStart += v / 10f
                4 -> rain += v / 100f; 5 -> mag += v; 6 -> aim += v / 100f; 7 -> boostLen += v / 10f
                8 -> shield = max(shield, v); 9 -> combo += v / 100f; 10 -> redir += v; 11 -> radius += v / 100f
                12 -> skip += v; 13 -> { sp += 0.05f; stars += 15 }
            }
        }
        world.speedMul = 1f + min(sp, 0.25f)
        world.captureMul += cap
        if (boostStart > 0f) world.boost(boostStart)
        world.starExtra = min(rain, 0.25f)
        world.magnetBonus += mag
        world.aimMul += aim
        world.boostExtra = boostLen
        if (shield > 0 && (!versus || Net.isBot) && kotlin.random.Random.nextInt(100) < shield) world.giveShield()
        world.comboBonus += combo
        world.redirects += redir
        world.starRadius = 1f + radius
        world.skipBonus = skip
        skillStarPct = stars
    }
    private var skillStarPct = 0

    /** Bot bekommt dieselben Fähigkeiten/Extras wie der Spieler (gleicher Stand). */
    private fun startBotMatch(name: String, tier: Int) {
        var n = 0; var sp = 0f; var rain = 0f; var combo = 0f; var shield = 0; var bStart = 0f; var bLen = 0f; var skip = 0
        for (i in SK_DEF.indices) {
            if (!hasSkill(i)) continue
            n++
            val v = SK_DEF[i][4]
            when (SK_DEF[i][3]) {
                0 -> sp += v / 100f; 3 -> bStart += v / 10f; 4 -> rain += v / 100f; 7 -> bLen += v / 10f
                8 -> shield = max(shield, v); 9 -> combo += v / 100f; 12 -> skip += v; 13 -> sp += 0.05f
            }
        }
        val perk = Skins.PERKS[save.skin]
        if (perk != null && perk.first == Skins.PK_SHIELD) shield = max(shield, perk.second)
        Net.startBot(name, tier, n, save.levelDone, save.best, sp, min(rain, 0.25f) + combo * 0.5f, shield, bStart, bLen, skip)
    }

    /** Alter 15-Knoten-Baum: Sterne einmalig erstatten. */
    private fun migrateOldTree() {
        if (save.skillTree == 0) return
        val old = intArrayOf(150, 300, 300, 300, 600, 600, 500, 600, 700, 1200, 1200, 1200, 2500, 2500, 5000)
        var refund = 0
        for (i in old.indices) if (save.skillTree and (1 shl i) != 0) refund += old[i]
        save.skillTree = 0
        save.stars += refund
        save.flush()
        if (refund > 0) showToast(L.f(L.SKILL_REFUND, refund))
    }

    private fun skillTap(x: Float, y: Float) {
        if (y > H - 200f || y < 200f) return
        for (i in SK_DEF.indices) {
            val dx = x - SK_DEF[i][0]; val dy = y - skY(i)
            if (dx * dx + dy * dy < 70f * 70f) { skSel = i; sound.play(Sound.CLICK); return }
        }
    }

    private fun buySkill() {
        val i = skSel
        if (i < 0) { showToast(L.t(L.SKILL_TAP)); return }
        if (hasSkill(i)) return
        val cost = SK_DEF[i][2]
        if (!skillOpen(i)) { sound.play(Sound.ERROR); showToast(L.t(L.SKILL_NEED)); return }
        if (save.stars < cost) { sound.play(Sound.ERROR); showToast(L.f(L.T_MISSING, cost - save.stars, L.stars(cost - save.stars))); return }
        save.stars -= cost
        save.skillTreeL = save.skillTreeL or (1L shl i)
        save.flush()
        sound.play(Sound.BUY)
        celebrate(skName(i), skDesc(i), Gfx.ACCENT, 1.6f)
    }

    private fun drawSkills(c: Canvas) {
        c.save()
        c.clipRect(0f, 200f, W, H - 200f)
        gfx.line.strokeWidth = 6f
        for (i in SK_DEF.indices) {
            val p = SK_DEF[i][1]; if (p < 0) continue
            gfx.line.color = if (hasSkill(i)) Gfx.ACCENT else Gfx.PANEL2
            gfx.line.alpha = 255
            c.drawLine(SK_DEF[p][0].toFloat(), skY(p), SK_DEF[i][0].toFloat(), skY(i), gfx.line)
        }
        for (i in SK_DEF.indices) {
            val x = SK_DEF[i][0].toFloat(); val y = skY(i)
            if (y < 120f || y > H - 120f) continue
            val own = hasSkill(i); val open = skillOpen(i)
            val big = SK_DEF[i][3] == 13 || SK_DEF[i][2] >= 20000
            val r = if (big) 66f else 54f
            val col = when (SK_DEF[i][3]) { 0, 3, 7 -> Gfx.ORANGE; 1, 4, 11 -> Gfx.GOLD; 13 -> 0xFFE040FB.toInt(); else -> Gfx.ACCENT }
            if (own && !save.lowGfx) gfx.glowA(c, gfx.planetGlow[4], x, y, r * 2f, 110)
            gfx.circle(c, x, y, r, if (own) col else Gfx.PANEL)
            gfx.ring(c, x, y, r, if (i == skSel) Color.WHITE else if (open) col else Gfx.PANEL2, if (i == skSel) 7f else 4f, 255)
            if (own) gfx.icon(c, Gfx.I_CHECK, x, y, 22f, Gfx.BG)
            else if (!open) gfx.icon(c, Gfx.I_LOCK, x, y, 18f, Gfx.DIM)
            else gfx.text(c, if (SK_DEF[i][2] >= 1000) (SK_DEF[i][2] / 1000).toString() + "k" else SK_DEF[i][2].toString(), x, y + 10f, 27f, Gfx.GOLD, maxW = 96f)
        }
        c.restore()
        header(c, L.t(L.SKILL_TREE_H))
        starPill(c, save.stars)
        gfx.glass(c, 50f, H - 200f, 950f, H - 30f, 44f)
        if (skSel >= 0) {
            gfx.text(c, skName(skSel), 80f, H - 130f, 34f, Color.WHITE, align = Paint.Align.LEFT, maxW = 420f)
            gfx.text(c, skDesc(skSel), 80f, H - 80f, 24f, Gfx.DIM, false, Paint.Align.LEFT, maxW = 430f)
            if (hasSkill(skSel)) gfx.text(c, L.t(L.SKILL_OWNED), 725f, H - 100f, 32f, Gfx.GREEN, maxW = 380f)
            else drawBtn(c, bSkillBuy)
        } else gfx.text(c, L.t(L.SKILL_TAP), W / 2f, H - 100f, 32f, Gfx.DIM, false)
    }

    // ---- Clan
    private fun drawClan(c: Canvas) {
        header(c, L.t(L.CLAN))
        val cx = W / 2f
        if (!Net.clanLoaded) { gfx.text(c, L.t(L.NET_LOADING), cx, H * 0.4f, 34f, Gfx.DIM); return }
        if (Net.clanId.isEmpty()) {
            gfx.glass(c, 50f, 240f, 950f, 540f, 44f)
            gfx.icon(c, Gfx.I_CROWN, cx, 330f, 44f, Gfx.GOLD)
            gfx.text(c, L.t(L.CLAN_NONE), cx, 440f, 42f, Color.WHITE, maxW = 860f)
            gfx.text(c, L.t(L.CLAN_INFO), cx, 495f, 26f, Gfx.DIM, false, maxW = 860f)
            drawBtn(c, bClanCreate); drawBtn(c, bClanJoin)
            return
        }
        drawBtn(c, bClanLeave)
        gfx.glass(c, 50f, 220f, 950f, 520f, 44f, border = Gfx.GOLD)
        gfx.icon(c, Gfx.I_CROWN, cx, 285f, 34f, Gfx.GOLD)
        gfx.text(c, Net.clanName, cx, 385f, 58f, Color.WHITE, maxW = 860f)
        gfx.text(c, L.f(L.CLAN_CODE, Net.clanId), cx, 445f, 32f, Gfx.GOLD, maxW = 860f)
        gfx.text(c, L.f(L.CLAN_MEMBERS, Net.clanMembers.size), cx, 492f, 26f, Gfx.DIM, false, maxW = 860f)
        drawBtn(c, bClanAdd); drawBtn(c, bClanChat)
        var y = 720f
        for ((uid, n) in Net.clanMembers) {
            if (y > H - 60f) break
            val me = uid == Net.pid
            gfx.glass(c, 50f, y, 950f, y + 96f, 30f, border = if (me) Gfx.ACCENT else Color.WHITE)
            gfx.circle(c, 110f, y + 48f, 30f, Gfx.PANEL2)
            gfx.text(c, n.take(1).uppercase(), 110f, y + 60f, 32f, Gfx.ACCENT)
            gfx.text(c, n, 160f, y + 62f, 34f, if (me) Gfx.ACCENT else Color.WHITE, align = Paint.Align.LEFT, maxW = 560f)
            if (uid == Net.clanOwner) gfx.text(c, L.t(L.CLAN_LEADER), 910f, y + 60f, 26f, Gfx.GOLD, false, Paint.Align.RIGHT, maxW = 220f)
            y += 108f
        }
    }

    // ---- Update-Log
    private var logH = 0f
    private var logLang = -1
    private var logLines: List<Pair<Boolean, String>> = emptyList()

    private fun drawChangelog(c: Canvas) {
        if (logLang != L.cur) {
            logLang = L.cur
            val out = ArrayList<Pair<Boolean, String>>()
            for (e in L.CHANGELOG) {
                out.add(true to ("Version " + L.t(e[0])))
                for (l in wrap(L.t(e[1]), 32f, 820f)) out.add(false to l)
            }
            logLines = out
        }
        c.save()
        c.clipRect(0f, 200f, W, H)
        var y = 280f - shopScroll
        for ((head, t) in logLines) {
            if (head) { y += 30f; if (y > 150f && y < H + 60f) gfx.text(c, t, 70f, y, 44f, Gfx.ACCENT, align = Paint.Align.LEFT); y += 62f }
            else { if (y > 150f && y < H + 60f) gfx.text(c, t, 70f, y, 32f, Color.WHITE, false, Paint.Align.LEFT, maxW = 860f); y += 46f }
        }
        logH = y + shopScroll
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, 200f, 0f, Gfx.BG, 235)
        header(c, L.t(L.UPDATES_TITLE))
    }

    // ---- Feier-Animation (neue Dimension, Fähigkeit, Himmelskörper)
    private var celebT = 0f
    private var celebDur = 0f
    private var celebTitle = ""
    private var celebSub = ""
    private var celebCol = Color.WHITE

    private fun celebrate(title: String, sub: String, col: Int, dur: Float = 3.5f) {
        celebTitle = title; celebSub = sub; celebCol = col; celebT = dur; celebDur = dur
        sound.play(Sound.WIN)
        sound.vibrate(60)
    }

    private fun drawCeleb(c: Canvas) {
        if (celebT <= 0f) return
        val age = celebDur - celebT
        val inF = min(1f, age / 0.3f)
        val outF = min(1f, celebT / 0.4f)
        val a = (255 * min(inF, outF)).toInt()
        val cx = W / 2f; val cy = H * 0.42f
        gfx.roundRect(c, -10f, -10f, W + 10f, H + 10f, 0f, Gfx.BG, (200 * min(inF, outF)).toInt())
        gfx.line.color = celebCol; gfx.line.strokeWidth = 10f
        for (k in 0 until 16) {
            val ang = k * 0.3927f + time * 0.6f
            gfx.line.alpha = (a * 0.35f).toInt()
            c.drawLine(cx + cos(ang) * 120f, cy + sin(ang) * 120f, cx + cos(ang) * (420f + 60f * sin(time * 3f + k)), cy + sin(ang) * (420f + 60f * sin(time * 3f + k)), gfx.line)
        }
        for (k in 0 until 24) {
            val ang = k * 0.2618f
            val r = 140f + age * 420f
            gfx.circle(c, cx + cos(ang) * r, cy + sin(ang) * r, 9f, if (k % 2 == 0) celebCol else Gfx.GOLD, (a * (1f - min(1f, age / 1.6f))).toInt())
        }
        val pop = 1f + 0.25f * (1f - inF)
        if (!save.lowGfx) gfx.glowA(c, gfx.starGlow, cx, cy, 260f * pop, a)
        gfx.starShape(c, cx, cy, 90f * pop, time * 50f, celebCol, a)
        gfx.text(c, celebTitle, cx, cy + 230f, 60f, Color.WHITE, alpha = a, maxW = 900f)
        gfx.text(c, celebSub, cx, cy + 300f, 34f, celebCol, false, alpha = a, maxW = 900f)
    }

    // ===================================================================== Online

    private var versus = false
    private var vsFinal = false
    private var vsTitle = ""
    private var vsReward = 0
    private var vsCol = Color.WHITE
    private var queueInvite = false
    private var invPending = false
    private var invFrom = ""
    private var invMid = ""
    private var invName = ""
    private var remPid = ""
    private var lbTab = 0
    private var lbDirty = true
    private var lbList: List<Net.Entry> = emptyList()
    private var myRank = 0
    private var netT = 0f
    private var cloudT = 0f
    private var cloudSig = ""
    private var oppVal = -1
    private var oppDeadShown = false
    private var oppStr = ""
    private val LB_TOP = 345f
    private val LB_STEP = 112f
    private val FR_TOP = 380f
    private val FR_STEP = 150f

    private fun clampList(v: Float, n: Int, top: Float, step: Float): Float {
        val content = top + n * step + 220f
        return v.coerceIn(0f, max(0f, content - H))
    }

    private fun backFrom() {
        when (screen) {
            Screen.LEADER, Screen.CLAN -> go(if (fromSide) Screen.MENU else Screen.ONLINE)
            Screen.DM -> go(if (Net.dmIsClan) Screen.CLAN else Screen.FRIENDS)
            Screen.SKILLS -> go(Screen.SHOP)
            Screen.CHANGELOG -> go(Screen.MENU)
            Screen.FRIENDS, Screen.CHAT, Screen.AVATARS -> go(if (fromSide) Screen.MENU else if (backToProfile) Screen.PROFILE else Screen.ONLINE)
            Screen.STATS -> go(Screen.PROFILE)
            Screen.QUEUE -> { Net.leaveQueue(); Net.cancelInvite(); go(if (queueInvite) Screen.FRIENDS else Screen.ONLINE) }
            else -> go(Screen.MENU)
        }
    }

    private fun updateOnline(dt: Float) {
        if (invPending && dialog == D_NONE && screen != Screen.PLAYING && screen != Screen.PAUSED &&
            screen != Screen.VSRESULT && screen != Screen.QUEUE) {
            invPending = false
            openDialog(D_INVITE, L.t(L.INVITE_TITLE), arrayOf(L.f(L.INVITE_TEXT, invName)), L.t(L.ACCEPT), L.t(L.DECLINE))
        }
        netT += dt
        if (screen == Screen.LEADER && netT > 5f) { netT = 0f; Net.loadBoard() }
        if (screen == Screen.FRIENDS && netT > 8f) { netT = 0f; Net.loadFriends() }
        if (screen == Screen.CHAT && netT > 3f) { netT = 0f; Net.loadChat() }
        if (screen == Screen.DM && netT > 3f) { netT = 0f; Net.loadDm() }
        if (screen == Screen.QUEUE && !queueInvite) queueWait += dt else queueWait = 0f
        if (screen == Screen.QUEUE && !queueInvite && queueWait > 12f) {
            queueWait = 0f
            Net.leaveQueue()
            val names = arrayOf("Nova", "Comet", "Luna", "Astro", "Pixel", "Orion", "Vega", "Zenit")
            startBotMatch("Bot-" + names[kotlin.random.Random.nextInt(names.size)], kotlin.random.Random.nextInt(3))
            versus = true; vsFinal = false; oppVal = -1
            startRun(0, kotlin.random.Random.nextLong(1, 1_000_000_000L), 1)
            showToast(L.f(L.BOT_INFO, Net.oppName, Net.botLevel, Net.botSkills))
        }
        if (Net.active && screen != Screen.PLAYING) {
            cloudT += dt
            if (cloudT > 20f) {
                cloudT = 0f
                val sig = "${save.stars}_${save.levelDone}_${save.totalCrowns}_${save.best}_${save.games}_${save.ownedSkins}_${save.ownedSkins2}_${save.ownedTrails}_${save.ownedTrails2}"
                if (sig != cloudSig) { cloudSig = sig; Net.pushProfile(); Net.pushSave() }
            }
        }
    }

    private fun botTagText(): String = when (Net.botTag) {
        1 -> L.t(L.BOT_SHIELD); 2 -> L.t(L.BOT_BOOST); 3 -> "+" + Net.botTagVal; else -> ""
    }

    private fun finishVersus() {
        vsFinal = true
        val me = world.score
        val op = Net.oppScore
        val left = !Net.oppDead
        val won = left || me > op
        val draw = !left && me == op
        vsReward = if (draw) 20 else if (won) 40 else 10
        vsTitle = when { draw -> L.t(L.VS_DRAW); won -> L.t(L.VS_WIN); else -> L.t(L.VS_LOSE) }
        vsCol = if (draw) Gfx.GOLD else if (won) Gfx.GREEN else Gfx.RED
        save.stars += vsReward
        save.flush()
        if (!Net.isBot) Net.result(won, draw)
        Net.endMatch()
        versus = false
        sound.play(if (won) Sound.WIN else Sound.ERROR)
        if (left) showToast(L.t(L.VS_LEFT))
        cloudT = 99f
    }

    // Net.Listener
    override fun netToast(msg: String) = showToast(msg)

    override fun netMatch(mid: String, role: String, seed: Long, opp: String) {
        Net.startMatch(mid, role, opp)
        versus = true
        vsFinal = false
        oppVal = -1
        closeDialog()
        startRun(0, seed, 1)
        showToast(L.t(L.VS_RULES))
    }

    override fun netInvite(fromPid: String, name: String, mid: String) {
        invFrom = fromPid; invMid = mid; invName = name; invPending = true
        sound.play(Sound.BONUS)
    }

    override fun netCloudLoaded(data: String) {
        val m = Json.map(Json.parse(data))
        val cloudLevel = Json.str(m["levelDone"]).toIntOrNull() ?: 0
        val cloudStars = Json.str(m["stars"]).toIntOrNull() ?: 0
        if (cloudLevel > save.levelDone || (cloudLevel == save.levelDone && cloudStars >= save.stars)) {
            Platform.prefsImport(data)
            Platform.restart()
        } else { Net.pushProfile(); Net.pushSave() }
    }

    override fun netChanged() { lbDirty = true }

    override fun netProfile(): String {
        val wk = curWeek()
        val wb = if (save.weekId == wk) save.weekBest else 0
        return "\"best\":" + save.best + ",\"level\":" + save.levelDone + ",\"crowns\":" + save.totalCrowns +
            ",\"av\":" + save.avatar + ",\"ph\":" + (Net.hasPhoto && save.photoPub) + ",\"wk\":" + wk + ",\"wb\":" + wb
    }

    override fun netAvatar(): Int = save.avatar
    override fun netPhotoPublic(): Boolean = save.photoPub

    override fun netExport(): String { save.flush(); return Platform.prefsExport() }

    private fun friendTap(x: Float, y: Float) {
        val yy = y + shopScroll - FR_TOP
        if (yy < 0f || y < FR_TOP - 20f) return
        val i = (yy / FR_STEP).toInt()
        if (i !in Net.friends.indices || yy - i * FR_STEP > FR_STEP - 15f) return
        val f = Net.friends[i]
        if (x > 660f) {
            Net.invite(f)
            queueInvite = true
            showToast(L.t(L.INVITE_SENT))
            go(Screen.QUEUE)
        } else if (x < 170f) {
            remPid = f.pid
            openDialog(D_REMOVE, L.t(L.REMOVE_FRIEND), arrayOf(f.name), L.t(L.REMOVE), L.t(L.CANCEL))
        } else {
            Net.openDm(f.pid, f.name)
            go(Screen.DM)
        }
    }

    private fun drawWelcome(c: Canvas) {
        val cx = W / 2f
        dim(c, 120)
        val ty = H * 0.17f
        if (!save.lowGfx) gfx.glowA(c, gfx.planetGlow[4], cx, ty - 60f, 420f, 150)
        gfx.text(c, "ORBIT", cx, ty, 200f, Color.WHITE)
        gfx.spaced(c, "PLANET JUMP", cx, ty + 70f, 36f, Gfx.ACCENT, 0.5f)
        gfx.text(c, L.t(L.WELCOME_Q), cx, H * 0.40f - 60f, 46f, Color.WHITE, maxW = 860f)
        drawBtn(c, bWLogin); drawBtn(c, bWReg); drawBtn(c, bWGoogle); drawBtn(c, bWLang)
        gfx.text(c, L.LANG_NAMES[L.cur], W - 95f, 205f, 22f, Gfx.DIM, false, maxW = 180f)
        gfx.text(c, L.t(L.WELCOME_ACC), cx, H * 0.40f + 460f, 26f, Gfx.DIM, false, maxW = 860f)
        drawBtn(c, bWGuest)
        gfx.text(c, L.t(L.WELCOME_GUEST), cx, H * 0.40f + 685f, 26f, Gfx.DIM, false, maxW = 860f)
        if (Net.busy) gfx.text(c, L.t(L.NET_LOADING), cx, H * 0.40f + 760f, 30f, Gfx.ACCENT)
    }

    // ===================================================================== Profil, Avatare, Chat, Formulare

    private var backToProfile = false
    private var levelTimeStr = ""
    private var levelTimeNew = false
    private var pendingDimCeleb = -1
    private var queueWait = 0f
    private var selPid = ""
    private var selName = ""
    private var photoKey = ""
    private var myPhotoBmp: Bitmap? = null
    private val photoCache = HashMap<String, Bitmap>()
    private val photoReq = HashSet<String>()
    private val avPath = android.graphics.Path()
    private val avRect = RectF()
    private val AV_COUNT = 20

    private fun curWeek(): Int = ((today() + 3) / 7).toInt()

    private fun avatarBody(av: Int) = (av.coerceIn(0, AV_COUNT - 1)) + 1

    private fun myPhoto(): Bitmap? {
        val p = Net.myPhoto
        if (p.isEmpty()) { myPhotoBmp = null; photoKey = ""; return null }
        if (p.length.toString() + p.takeLast(16) != photoKey) {
            photoKey = p.length.toString() + p.takeLast(16)
            val k = photoKey
            Platform.decodeImage(p) { b -> if (k == photoKey) myPhotoBmp = b }
        }
        return myPhotoBmp
    }

    private fun photoFor(uid: String, ph: Boolean): Bitmap? {
        if (!ph) return null
        photoCache[uid]?.let { return it }
        if (photoReq.add(uid)) Net.loadPhoto(uid) { b64 ->
            if (b64.isNotEmpty()) Platform.decodeImage(b64) { b -> if (b != null) photoCache[uid] = b }
        }
        return null
    }

    private fun drawAvatar(c: Canvas, x: Float, y: Float, r: Float, av: Int, photo: Bitmap?) {
        if (photo != null) {
            c.save()
            avPath.reset()
            avPath.addCircle(x, y, r, android.graphics.Path.Direction.CW)
            c.clipPath(avPath)
            avRect.set(x - r, y - r, x + r, y + r)
            c.drawBitmap(photo, null, avRect, null)
            c.restore()
            gfx.ring(c, x, y, r, Color.WHITE, 3f, 140)
            return
        }
        gfx.circle(c, x, y, r, Gfx.PANEL2)
        gfx.drawBody(c, avatarBody(av), x, y, r * 0.78f, time, true)
        gfx.ring(c, x, y, r, Color.WHITE, 3f, 90)
    }

    private fun refreshProfileLabels() {
        bPPhoto.label = L.t(if (Net.hasPhoto) L.PHOTO_DEL else L.PHOTO_UP)
        bPPub.label = L.t(if (save.photoPub) L.PHOTO_PUBLIC else L.PHOTO_PRIVATE)
        bPAccount.label = L.t(if (Net.loggedIn) L.LOGOUT else L.REGISTER)
    }

    private fun afterLogin() {
        showToast(L.f(L.NET_WELCOME, Net.name))
        if (screen == Screen.WELCOME) go(Screen.MENU)
        Net.loadMyPhoto()
    }

    private fun doGoogle() {
        Platform.googleSignIn { rt ->
            if (rt.isNullOrEmpty()) showToast(L.t(L.NET_GOOGLE_FAIL))
            else Net.googleLogin(rt) { ok -> if (ok) afterLogin() }
        }
    }

    private fun loginForm(mail: String = Net.email.takeIf { it.contains('@') } ?: "") {
        Platform.showForm(FormSpec(L.t(L.LOGIN), L.t(L.FORM_LOGIN_SUB),
            listOf(FormField("mail", L.t(L.ASK_EMAIL), FormField.EMAIL, mail, 80), FormField("pw", L.t(L.ASK_PW), FormField.PASSWORD, "", 40)),
            L.t(L.LOGIN), listOf("forgot" to L.t(L.FORGOT_PW), "reg" to L.t(L.FORM_NO_ACC)), L.t(L.NET_GOOGLE_BTN), L.t(L.NET_OR))) { a, v ->
            val m = v["mail"] ?: ""; val pw = v["pw"] ?: ""
            when (a) {
                "submit" -> when {
                    !m.contains('@') || !m.contains('.') -> { showToast(L.t(L.NET_BAD_EMAIL)); loginForm(m) }
                    pw.length < 6 -> { showToast(L.t(L.NET_BAD_PW)); loginForm(m) }
                    else -> Net.login(m, pw) { ok -> if (ok) afterLogin() }
                }
                "google" -> doGoogle()
                "forgot" -> resetForm(m)
                "reg" -> registerForm(m)
            }
        }
    }

    private fun registerForm(mail: String = "", name: String = "") {
        Platform.showForm(FormSpec(L.t(L.REGISTER), L.t(L.FORM_REG_SUB),
            listOf(FormField("mail", L.t(L.ASK_EMAIL), FormField.EMAIL, mail, 80),
                FormField("name", L.t(L.ASK_NAME), FormField.TEXT, name, 16),
                FormField("pw", L.t(L.ASK_PW), FormField.PASSWORD, "", 40)),
            L.t(L.REGISTER), listOf("login" to L.t(L.FORM_HAS_ACC)), L.t(L.NET_GOOGLE_BTN), L.t(L.NET_OR))) { a, v ->
            val m = v["mail"] ?: ""; val n = v["name"] ?: ""; val pw = v["pw"] ?: ""
            when (a) {
                "submit" -> when {
                    !m.contains('@') || !m.contains('.') -> { showToast(L.t(L.NET_BAD_EMAIL)); registerForm(m, n) }
                    !Net.validName(n) -> { showToast(L.t(L.NET_BAD_NAME)); registerForm(m, n) }
                    pw.length < 6 -> { showToast(L.t(L.NET_BAD_PW)); registerForm(m, n) }
                    else -> Net.checkEmail(m) { exists ->
                        if (exists) { showToast(L.t(L.NET_EMAIL_TAKEN)); loginForm(m) }
                        else Net.register(m, n, pw) { ok -> if (ok) afterLogin() }
                    }
                }
                "google" -> doGoogle()
                "login" -> loginForm(m)
            }
        }
    }

    private fun resetForm(mail: String = "") {
        Platform.showForm(FormSpec(L.t(L.FORGOT_PW), L.t(L.FORM_RESET_SUB),
            listOf(FormField("mail", L.t(L.ASK_EMAIL), FormField.EMAIL, mail, 80)), L.t(L.FORM_RESET_BTN))) { a, v ->
            if (a == "submit" && !v["mail"].isNullOrBlank()) Net.resetPassword(v["mail"]!!)
        }
    }

    private fun nameForm() {
        Platform.showForm(FormSpec(L.t(L.RENAME), L.t(L.ASK_NAME), listOf(FormField("n", L.t(L.ASK_NEW_NAME), FormField.TEXT, Net.name, 16)), "OK")) { a, v ->
            if (a != "submit") return@showForm
            val n = v["n"] ?: ""
            if (!Net.validName(n)) { showToast(L.t(L.NET_BAD_NAME)); return@showForm }
            Net.rename(n) { ok -> if (ok) { showToast(L.f(L.NET_RENAMED, Net.name)); Net.loadBoard() } }
        }
    }

    private fun chatForm() {
        Platform.showForm(FormSpec(L.t(L.CHAT_TITLE), "", listOf(FormField("t", L.t(L.CHAT_WRITE), FormField.TEXT, "", 200)), L.t(L.CHAT_SEND))) { a, v ->
            if (a == "submit") { Net.sendChat(v["t"] ?: ""); shopScroll = 0f }
        }
    }

    private fun openPlayer(uid: String, name: String) {
        if (uid == Net.pid || uid.isEmpty()) return
        selPid = uid; selName = name
        openDialog(D_PLAYER, name, arrayOf(L.t(L.PLAYER_WHAT)), L.t(L.ADD), L.t(L.DUEL))
    }

    private fun leaderTap(y: Float) {
        if (y < LB_TOP || y > H - 150f) return
        val i = ((y + shopScroll - LB_TOP) / LB_STEP).toInt()
        if (i in lbList.indices) openPlayer(lbList[i].pid, lbList[i].name)
    }

    // ---- Profil

    private fun drawProfile(c: Canvas) {
        header(c, L.t(L.PROFILE))
        starPill(c, save.stars)
        val cx = W / 2f
        if (!save.lowGfx) gfx.glowA(c, gfx.planetGlow[4], cx, 360f, 260f, 120)
        drawAvatar(c, cx, 360f, 120f, save.avatar, myPhoto())
        gfx.text(c, if (Net.name.isNotEmpty()) Net.name else L.t(L.NET_GUEST), cx, 545f, 50f, Color.WHITE, maxW = 860f)
        val sub = (if (Net.loggedIn) Net.email else L.t(L.PROFILE_GUEST)) + "  ·  " + L.f(L.PROFILE_LEVEL, save.levelDone, Net.board.firstOrNull { it.pid == Net.pid }?.wins ?: 0)
        gfx.text(c, sub, cx, 600f, 26f, Gfx.DIM, false, maxW = 860f)
        for (b in profileBtns) if (b !== bBack) drawBtn(c, b)
        gfx.text(c, L.t(L.PHOTO_INFO), cx, 975f, 24f, Gfx.DIM, false, maxW = 860f)
    }

    private fun drawAvatars(c: Canvas) {
        header(c, L.t(L.AVATAR_PICK))
        for (i in 0 until AV_COUNT) {
            val col = i % 4; val row = i / 4
            val x = 140f + col * 240f; val y = 360f + row * 240f
            val sel = i == save.avatar
            if (sel) gfx.ring(c, x, y, 100f, Gfx.ACCENT, 8f, 255)
            drawAvatar(c, x, y, 88f, i, null)
        }
    }

    private fun avatarTap(x: Float, y: Float) {
        val col = ((x - 20f) / 240f).toInt(); val row = ((y - 240f) / 240f).toInt()
        if (col !in 0..3 || row < 0) return
        val i = row * 4 + col
        if (i !in 0 until AV_COUNT) return
        save.avatar = i; save.flush()
        sound.play(Sound.CLICK)
        Net.pushProfile()
        go(Screen.PROFILE)
    }

    // ---- Chat

    private class ChatLine(val msg: Net.Msg, val lines: List<String>, val h: Float)
    private var chatLines: List<ChatLine> = emptyList()
    private var chatDirty = true
    private var chatSig = ""
    private var chatTotalH = 0f
    private val CHAT_TOP = 330f

    private fun wrap(t: String, size: Float, maxW: Float): List<String> {
        val out = ArrayList<String>()
        var cur = ""
        for (w in t.split(' ')) {
            val test = if (cur.isEmpty()) w else "$cur $w"
            if (gfx.textWidth(test, size) <= maxW || cur.isEmpty()) cur = test
            else { out.add(cur); cur = w }
        }
        if (cur.isNotEmpty()) out.add(cur)
        return out.take(6)
    }

    private fun chatSrc() = if (screen == Screen.DM) Net.dm else Net.chat

    private fun layoutChat() {
        val src = chatSrc()
        val sig = screen.name + src.size + (src.lastOrNull()?.id ?: "")
        if (!chatDirty && sig == chatSig) return
        chatDirty = false; chatSig = sig
        chatLines = src.map { m ->
            val ls = if (m.text.isEmpty()) emptyList() else wrap(m.text, 32f, 700f)
            ChatLine(m, ls, 70f + ls.size * 42f + (if (m.img.isNotEmpty()) 270f else 0f) + 26f)
        }
        chatTotalH = chatLines.sumOf { it.h.toDouble() }.toFloat()
    }

    private fun drawChat(c: Canvas) {
        dim(c, 150)
        layoutChat()
        val bottom = H - 190f
        c.save()
        c.clipRect(0f, CHAT_TOP - 10f, W, bottom)
        var y = bottom + shopScroll
        for (k in chatLines.indices.reversed()) {
            val cl = chatLines[k]
            y -= cl.h
            if (y > bottom || y + cl.h < CHAT_TOP - 10f) continue
            val m = cl.msg
            val me = m.uid == Net.pid
            gfx.glass(c, 140f, y + 6f, 950f, y + cl.h - 14f, 30f, border = if (me) Gfx.ACCENT else Color.WHITE)
            drawAvatar(c, 80f, y + 50f, 40f, m.av, if (me) myPhoto() else photoFor(m.uid, m.ph))
            gfx.text(c, m.name, 170f, y + 50f, 26f, if (me) Gfx.ACCENT else Gfx.GOLD, align = Paint.Align.LEFT, maxW = 600f)
            for ((i, l) in cl.lines.withIndex()) gfx.text(c, l, 170f, y + 96f + i * 42f, 32f, Color.WHITE, false, Paint.Align.LEFT, maxW = 760f)
            if (m.img.isNotEmpty()) {
                val bmp = dmImage(m)
                val iy = y + 76f + cl.lines.size * 42f
                if (bmp != null) { avRect.set(170f, iy, 420f, iy + 250f); c.drawBitmap(bmp, null, avRect, null) }
                else gfx.roundRect(c, 170f, iy, 420f, iy + 250f, 20f, Gfx.PANEL2, 200)
            }
        }
        val dmMode = screen == Screen.DM
        if (chatLines.isEmpty()) gfx.text(c, L.t(if (dmMode) (if (Net.dmLoaded) L.DM_EMPTY else L.NET_LOADING) else if (Net.chatLoaded) L.CHAT_EMPTY else L.NET_LOADING), W / 2f, H * 0.45f, 32f, Gfx.DIM, false, maxW = 860f)
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, CHAT_TOP - 10f, 0f, Gfx.BG, 245)
        drawBtn(c, bBack)
        if (dmMode) {
            gfx.text(c, Net.dmName, W / 2f - 60f, 132f, 44f, Color.WHITE, maxW = 480f)
            if (!Net.dmIsClan) drawBtn(c, bDmDuel)
            drawBtn(c, bDmWrite); drawBtn(c, bDmPhoto)
        } else {
            gfx.text(c, L.t(L.CHAT_TITLE), W / 2f, 132f, 50f, Color.WHITE, maxW = 600f)
            gfx.text(c, L.t(L.CHAT_HINT), W / 2f, 250f, 24f, Gfx.DIM, false, maxW = 880f)
            drawBtn(c, bChatWrite)
        }
    }

    private val dmImgs = HashMap<String, Bitmap>()
    private val dmReq = HashSet<String>()
    private fun dmImage(m: Net.Msg): Bitmap? {
        dmImgs[m.id]?.let { return it }
        if (dmReq.add(m.id)) Platform.decodeImage(m.img) { b -> if (b != null) dmImgs[m.id] = b }
        return null
    }

    private fun chatTap(y: Float) {
        if (screen == Screen.DM) return
        val bottom = H - 190f
        if (y < CHAT_TOP || y > bottom) return
        var yy = bottom + shopScroll
        for (k in chatLines.indices.reversed()) {
            val cl = chatLines[k]
            yy -= cl.h
            if (y >= yy && y < yy + cl.h) { openPlayer(cl.msg.uid, cl.msg.name); return }
        }
    }

    private fun drawOnline(c: Canvas) {
        header(c, L.t(L.ONLINE))
        starPill(c, save.stars)
        val hasName = Net.name.isNotEmpty()
        gfx.glass(c, 50f, 230f, 950f, 550f, 44f, border = if (Net.loggedIn) Gfx.GREEN else Color.WHITE)
        drawAvatar(c, 140f, 320f, 60f, save.avatar, myPhoto())
        gfx.text(c, if (hasName) Net.name else L.t(L.NET_GUEST), 220f, 315f, 46f, Color.WHITE, align = Paint.Align.LEFT, maxW = 700f)
        gfx.text(c, L.t(if (Net.loggedIn) L.NET_CLOUD else if (Net.guest) L.NET_GUEST_ACC else L.NET_GUEST_INFO), 220f, 362f, 25f, Gfx.DIM, false, Paint.Align.LEFT, maxW = 700f)
        for (b in if (Net.loggedIn) onlineInBtns else onlineOutBtns) if (b !== bBack) drawBtn(c, b)
        gfx.text(c, L.t(L.NET_GOOGLE), W / 2f, 1630f, 26f, Gfx.DIM, false, maxW = 860f)
        if (Net.busy) gfx.text(c, L.t(L.NET_LOADING), W / 2f, 1680f, 30f, Gfx.ACCENT)
    }

    private fun lbValue(e: Net.Entry) = when (lbTab) { 0 -> e.level; 1 -> e.best; 2 -> e.wins; else -> if (e.wk == curWeek()) e.wb else 0 }

    private fun drawLeader(c: Canvas) {
        dim(c, 150)
        if (lbDirty) {
            lbDirty = false
            lbList = Net.board.filter { (it.level > 0 || it.best > 0 || it.wins > 0 || it.pid == Net.pid) && (lbTab != 3 || (it.wk == curWeek() && it.wb > 0)) }.sortedWith(compareByDescending<Net.Entry> { lbValue(it) }.thenByDescending { it.crowns })
            myRank = lbList.indexOfFirst { it.pid == Net.pid } + 1
        }
        c.save()
        c.clipRect(0f, LB_TOP - 20f, W, H - 150f)
        for (i in lbList.indices) {
            val y = LB_TOP + i * LB_STEP - shopScroll
            if (y > H || y + LB_STEP < LB_TOP - 20f) continue
            val e = lbList[i]
            val me = e.pid == Net.pid
            gfx.glass(c, 50f, y, 950f, y + LB_STEP - 14f, 32f, border = if (me) Gfx.ACCENT else Color.WHITE)
            val medal = when (i) { 0 -> Gfx.GOLD; 1 -> 0xFFC0C8D2.toInt(); 2 -> 0xFFCD8B4E.toInt(); else -> Gfx.PANEL2 }
            gfx.circle(c, 100f, y + 49f, 28f, medal)
            gfx.text(c, levelNum[min(i + 1, Levels.COUNT)], 100f, y + 59f, if (i < 99) 28f else 21f, if (i < 3) Gfx.BG else Color.WHITE)
            drawAvatar(c, 180f, y + 49f, 38f, e.av, if (me) myPhoto() else photoFor(e.pid, e.ph))
            gfx.text(c, e.name, 235f, y + 63f, 34f, if (me) Gfx.ACCENT else Color.WHITE, align = Paint.Align.LEFT, maxW = 500f)
            gfx.text(c, lbValue(e).toString(), 910f, y + 63f, 38f, Gfx.GOLD, align = Paint.Align.RIGHT)
        }
        if (lbList.isEmpty()) gfx.text(c, L.t(L.NET_LOADING), W / 2f, LB_TOP + 120f, 34f, Gfx.DIM)
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, LB_TOP - 20f, 0f, Gfx.BG, 245)
        drawBtn(c, bBack)
        gfx.text(c, L.t(L.LEADERBOARD), W / 2f, 132f, 50f, Color.WHITE, maxW = 560f)
        gfx.glass(c, 50f, 215f, 950f, 307f, 46f)
        val tb = bLb[lbTab]
        val sh = tb.shader
        if (sh != null) gfx.gradRoundRect(c, tb.x + 6f, tb.y + 6f, tb.x + tb.w - 6f, tb.y + tb.h - 6f, 40f, sh)
        for (i in 0 until 4) gfx.text(c, bLb[i].label, bLb[i].x + 112f, 272f, 26f, if (i == lbTab) Color.WHITE else Gfx.DIM, maxW = 200f)
        if (Net.active && myRank > 0) {
            gfx.glass(c, 50f, H - 140f, 950f, H - 40f, 50f, border = Gfx.ACCENT)
            gfx.text(c, L.f(L.RANK_YOU, myRank), W / 2f, H - 75f, 36f, Color.WHITE)
        }
    }

    private fun drawFriends(c: Canvas) {
        dim(c, 150)
        c.save()
        c.clipRect(0f, FR_TOP - 20f, W, H)
        val fl = Net.friends
        for (i in fl.indices) {
            val y = FR_TOP + i * FR_STEP - shopScroll
            if (y > H || y + FR_STEP < FR_TOP - 20f) continue
            val f = fl[i]
            val on = Net.serverNow > 0L && f.seen > Net.serverNow - 180_000L
            gfx.glass(c, 50f, y, 950f, y + FR_STEP - 18f, 36f)
            gfx.circle(c, 125f, y + 66f, 44f, Gfx.ACCENT)
            gfx.text(c, f.name.take(1).uppercase(), 125f, y + 82f, 44f, Gfx.BG)
            gfx.circle(c, 158f, y + 98f, 13f, if (on) Gfx.GREEN else Gfx.PANEL2)
            gfx.text(c, f.name, 195f, y + 62f, 38f, Color.WHITE, align = Paint.Align.LEFT, maxW = 450f)
            gfx.text(c, L.f(L.LEVEL_N, f.level) + " · " + L.t(if (on) L.NET_ON else L.NET_OFF), 195f, y + 105f, 26f, if (on) Gfx.GREEN else Gfx.DIM, false, Paint.Align.LEFT, maxW = 450f)
            gfx.roundRect(c, 680f, y + 28f, 920f, y + 106f, 39f, Gfx.ORANGE)
            gfx.text(c, L.t(L.DUEL), 800f, y + 79f, 30f, Gfx.BG, maxW = 220f)
        }
        if (fl.isEmpty()) gfx.text(c, L.t(L.NO_FRIENDS), W / 2f, FR_TOP + 120f, 32f, Gfx.DIM, false, maxW = 860f)
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, FR_TOP - 20f, 0f, Gfx.BG, 245)
        drawBtn(c, bBack)
        gfx.text(c, L.t(L.FRIENDS), W / 2f, 132f, 54f, Color.WHITE, maxW = 560f)
        drawBtn(c, bAddFriend)
        gfx.text(c, L.f(L.MY_CODE, Net.myCode) + "  ·  " + L.t(L.DM_TAP), W / 2f, FR_TOP - 25f, 22f, Gfx.DIM, false, maxW = 880f)
    }

    private fun drawQueue(c: Canvas) {
        header(c, if (queueInvite) L.t(L.DUEL) else L.t(L.VS_QUICK))
        val cx = W / 2f; val cy = H * 0.42f
        for (k in 0 until 3) {
            val f = ((time * 0.6f + k / 3f) % 1f)
            gfx.ring(c, cx, cy, 90f + f * 220f, Gfx.ACCENT, 6f, (220 * (1f - f)).toInt())
        }
        gfx.circle(c, cx, cy, 80f, Gfx.ACCENT)
        gfx.icon(c, Gfx.I_TARGET, cx, cy, 36f, Color.WHITE)
        gfx.text(c, L.t(L.QUEUE_SEARCH), cx, cy + 380f, 48f, Color.WHITE, maxW = 860f)
        if (!queueInvite) {
            val sec = queueWait.toInt()
            gfx.text(c, "${sec / 60}:" + (if (sec % 60 < 10) "0" else "") + "${sec % 60}", cx, cy + 450f, 40f, Gfx.GOLD)
            gfx.text(c, L.t(L.QUEUE_HINT), cx, cy + 530f, 28f, Gfx.DIM, false, maxW = 860f)
        } else gfx.text(c, L.t(L.INVITE_SENT), cx, cy + 450f, 32f, Gfx.GOLD, maxW = 860f)
    }

    private fun drawVsResult(c: Canvas) {
        dim(c, 190)
        val cx = W / 2f
        val top = H * 0.16f
        gfx.glass(c, 70f, top, 930f, top + 620f, 50f, border = if (vsFinal) vsCol else Color.WHITE)
        if (vsFinal) gfx.text(c, vsTitle, cx, top + 110f, 64f, vsCol, maxW = 780f)
        else gfx.text(c, L.f(L.VS_WAITING, Net.oppName), cx, top + 105f, 36f, Gfx.DIM, false, maxW = 780f)
        gfx.text(c, L.t(L.VS_YOU), 300f, top + 220f, 32f, Gfx.ACCENT, maxW = 300f)
        gfx.text(c, Net.oppName, 700f, top + 220f, 32f, Gfx.ORANGE, maxW = 330f)
        gfx.text(c, world.score.toString(), 300f, top + 370f, 120f, Color.WHITE)
        gfx.text(c, Net.oppScore.toString(), 700f, top + 370f, 120f, if (Net.oppDead || vsFinal) Color.WHITE else Gfx.DIM)
        gfx.text(c, ":", cx, top + 350f, 90f, Gfx.DIM)
        if (vsFinal) {
            val r = "+$vsReward"
            val tw = gfx.textWidth(r, 46f)
            gfx.starShape(c, cx - tw / 2f - 30f, top + 505f, 22f, 0f, Gfx.GOLD)
            gfx.text(c, r, cx + 10f, top + 522f, 46f, Gfx.GOLD)
            drawBtn(c, bVsAgain); drawBtn(c, bVsBack)
        }
    }

    // ===================================================================== Missionen

    private fun missionsToday() {
        val d = today()
        if (save.missionDay != d) {
            save.missionDay = d
            save.missionClaimed = 0
            for (i in 0 until 3) save.missionProg[i] = 0
            save.flush()
        }
        Missions.prepare(d)
    }

    /** Fortschritt melden. absolute = true: Wert ist ein Höchststand (Endlos-Punkte). */
    private fun mission(type: Int, amount: Int, absolute: Boolean = false) {
        missionsToday()
        for (k in 0 until 3) {
            if (Missions.type[k] != type) continue
            val g = Missions.goal[k]
            val before = save.missionProg[k]
            val now = if (absolute) max(before, amount) else before + amount
            save.missionProg[k] = min(now, g)
            if (before < g && save.missionProg[k] >= g) {
                sound.play(Sound.CROWN)
                showToast(L.t(L.T_MISSION))
            }
        }
        buildMissions()
    }

    private fun buildMissions() {
        var badge = 0
        for (k in 0 until 3) {
            missionDescStr[k] = Missions.desc(k)
            missionProgStr[k] = "${save.missionProg[k]} / ${Missions.goal[k]}"
            if (save.missionProg[k] >= Missions.goal[k] && save.missionClaimed and (1 shl k) == 0) badge++
        }
        missionBadge = badge
    }

    private fun missionTap(y: Float) {
        for (k in 0 until 3) {
            val top = 260f + k * 300f
            if (y < top || y > top + 270f) continue
            if (save.missionProg[k] >= Missions.goal[k] && save.missionClaimed and (1 shl k) == 0) {
                val r = Missions.REWARD[k]
                save.missionClaimed = save.missionClaimed or (1 shl k)
                save.missionsDone++
                save.stars += r
                save.flush()
                buildMissions()
                sound.play(Sound.BONUS)
                sound.vibrate(40)
                showToast(L.f(L.T_PLUS_STARS, r, L.stars(r)))
            }
        }
    }

    // ===================================================================== Truhe

    private fun chestReady() = Platform.now() >= save.chestReady

    private fun updateChestLabel() {
        if (chestReady()) {
            if (chestLabelMin != 0) { chestLabelMin = 0; bChest.label = L.t(L.CHEST) }
            return
        }
        val mins = ((save.chestReady - Platform.now()) / 60000L).toInt() + 1
        if (mins != chestLabelMin) {
            chestLabelMin = mins
            bChest.label = "${mins / 60}:${(mins % 60).toString().padStart(2, '0')} h"
        }
    }

    private fun openChest() {
        if (!chestReady()) {
            val mins = ((save.chestReady - Platform.now()) / 60000L).toInt() + 1
            sound.play(Sound.ERROR)
            showToast(L.f(L.T_CHEST_WAIT, mins / 60, mins % 60))
            return
        }
        val r = 8 + (Random.nextDouble() * 13).toInt()
        save.stars += r
        save.chests++
        save.chestReady = Platform.now() + 4L * 60L * 60L * 1000L
        save.flush()
        chestLabelMin = -1
        sound.play(Sound.BONUS)
        sound.vibrate(40)
        showToast(L.f(L.T_CHEST, r, L.stars(r)))
    }

    // ===================================================================== Glücksrad

    private fun freeSpin() = save.wheelDay != today()

    private fun startSpin() {
        if (spinning) return
        val free = freeSpin()
        if (!free) {
            if (save.stars < SPIN_PRICE) {
                sound.play(Sound.ERROR)
                showToast(L.f(L.T_MISSING, SPIN_PRICE - save.stars, L.stars(SPIN_PRICE - save.stars)))
                return
            }
            save.stars -= SPIN_PRICE
        } else save.wheelDay = today()
        // Gewinn auswürfeln (gewichtet)
        var total = 0
        for (w in WHEEL_WEIGHT) total += w
        var roll = (Random.nextDouble() * total).toInt()
        var prize = 0
        for (i in WHEEL_WEIGHT.indices) { roll -= WHEEL_WEIGHT[i]; if (roll < 0) { prize = i; break } }
        spinPrize = prize
        // Gewinn sofort gutschreiben (sicher, falls man den Bildschirm verlässt)
        when (WHEEL_KIND[prize]) {
            0 -> save.stars += WHEEL_VAL[prize]
            1 -> if (save.revives < Skins.REVIVE_MAX) save.revives++ else save.stars += 40
            else -> if (save.shieldStarts < Skins.SHIELD_MAX) save.shieldStarts++ else save.stars += 30
        }
        save.spins++
        mission(Missions.SPIN, 1)
        save.flush()
        val cur = ((wheelAngle % 360f) + 360f) % 360f
        val desired = ((-prize * 45f) % 360f + 360f) % 360f
        var delta = desired - cur
        if (delta < 0f) delta += 360f
        spinFrom = wheelAngle
        spinTo = wheelAngle + 360f * 5f + delta + ((Random.nextDouble() - 0.5) * 28.0).toFloat()
        spinT = 0f
        spinTick = ((wheelAngle + 22.5f) / 45f).toInt()
        spinning = true
    }

    private fun updateWheel(dt: Float) {
        if (!spinning) return
        spinT += dt
        val d = 3.6f
        val f = min(1f, spinT / d)
        val e = 1f - (1f - f) * (1f - f) * (1f - f)
        wheelAngle = spinFrom + (spinTo - spinFrom) * e
        val tick = ((wheelAngle + 22.5f) / 45f).toInt()
        if (tick != spinTick) { spinTick = tick; sound.play(Sound.CLICK, 1.2f, 0.6f) }
        if (f >= 1f) {
            spinning = false
            sound.play(Sound.BONUS)
            sound.vibrate(50)
            showToast(when (WHEEL_KIND[spinPrize]) {
                0 -> L.f(L.T_WON_STARS, WHEEL_VAL[spinPrize], L.stars(WHEEL_VAL[spinPrize]))
                1 -> L.t(L.T_WON_REVIVE)
                else -> L.t(L.T_WON_SHIELD)
            })
        }
    }

    private fun commitRun() {
        val bonus = if (runLevel == 0) world.score / 8 else 0
        val gained = world.runStars - cStars
        val pk = Skins.PERKS[save.skin]
        val perkPct = if (pk != null && pk.first == Skins.PK_STARS) pk.second else 0
        val add = gained + gained * save.upg[3] / 10 + gained * (perkPct + skillStarPct) / 100 + (bonus - cBonus)
        if (world.bestCombo > save.bestCombo) save.bestCombo = world.bestCombo
        save.stars += add
        save.starsCollected += world.runStars - cStars
        save.planets += world.captures - cCaptures
        save.perfects += world.perfects - cPerfects
        if (world.bestStreak > save.bestStreak) save.bestStreak = world.bestStreak
        if (runLevel == 0) {
            val d = (runDim - 1).coerceIn(0, Levels.DIMS - 1)
            if (world.score > save.bestDim[d]) { save.bestDim[d] = world.score; newRecord = true }
            if (world.score > save.best) save.best = world.score
            val wk = curWeek()
            if (save.weekId != wk) { save.weekId = wk; save.weekBest = 0 }
            if (world.score > save.weekBest) save.weekBest = world.score
        }
        save.playTime += runTime; runTime = 0f
        if (!runCounted) { save.games++; runCounted = true }
        cStars = world.runStars; cBonus = bonus; cCaptures = world.captures; cPerfects = world.perfects
        runEarned += add
        save.flush()
    }

    // ===================================================================== World-Ereignisse

    override fun onLaunch() = sound.play(Sound.LAUNCH, 1f, 0.6f)

    override fun onCapture(perfect: Boolean, streak: Int) {
        if (mode == 7 && !perfect) modeEnd = true   // Präzision: die erste nicht perfekte Landung beendet den Lauf
        sound.play(Sound.CAPTURE, 1f + 0.1f * min(streak, 6))
        mission(Missions.PLANETS, 1)
        if (perfect) mission(Missions.PERFECTS, 1)
        if (runLevel == 0) mission(Missions.ENDLESS, world.score, true)
        if (perfect) sound.play(Sound.PERFECT, 1f, 0.8f)
        sound.vibrate(15)
    }

    override fun onStar() {
        sound.play(Sound.STAR)
        mission(Missions.STARS, 1)
    }

    override fun onPowerup(type: Int) {
        save.powerups++
        mission(Missions.POWERUPS, 1)
        sound.play(Sound.POWER)
        sound.vibrate(30)
        showToast(L.t(if (type == World.P_SHIELD) L.T_SHIELD else L.T_MAGNET))
    }

    override fun onSkip(n: Int) {
        save.skips += n
        sound.play(Sound.BONUS, 1f, 0.6f)
    }

    override fun onRedirect() {
        save.redirects++
        sound.play(Sound.BOOST, 1.3f, 0.8f)
        sound.vibrate(20)
    }

    override fun onBoost() = sound.play(Sound.BOOST)

    override fun onCombo(n: Int) = sound.play(Sound.BONUS, 1f + min(n, 8) * 0.06f, 0.7f)

    override fun onWormhole() {
        save.worms++
        sound.play(Sound.POWER, 0.7f)
        sound.vibrate(30)
    }

    override fun onExplosion() {
        sound.play(Sound.EXPLODE, 0.9f + (time % 0.3f), 0.8f)
        sound.vibrate(35)
    }

    override fun onShieldBreak() {
        sound.play(Sound.SHIELD)
        sound.vibrate(90)
        showToast(L.t(L.T_SAVED))
    }

    override fun onDeath() {
        sound.play(Sound.DEATH)
        sound.vibrate(160)
        commitRun()
        if (versus) { Net.report(world.score, true); go(Screen.VSRESULT); return }
        if (mode == 1 || mode == 4 || mode == 5 || mode >= 7) { finishMode(); return }
        if (mode == 2 || mode == 6) { mode = 0 }
        if (ttCourse >= 0) {
            ttTime += 5f
            showToast(L.t(L.TT_PENALTY))
            val c = ttCourse
            startRun(runLevel)
            ttCourse = c
            return
        }
        earnedStr = "+$runEarned"
        bestStr = L.f(L.RECORD, save.bestDim[(runDim - 1).coerceIn(0, Levels.DIMS - 1)])
        bRevive.label = L.f(L.REVIVE_BTN, save.revives)
        bLeave.label = L.t(if (runLevel > 0) L.TO_MAP else L.MENU)
        go(Screen.GAMEOVER)
    }

    override fun onGoal() {
        sound.play(Sound.WIN)
        sound.vibrate(80)
        mission(Missions.LEVELS, 1)
        commitRun()
        if (ttCourse >= 0) { save.flush(); winTimer = 0.9f; return }
        if (runLevel > 0 && !challengeRun) {
            val di = Levels.DIM_UNLOCK.indexOf(runLevel)
            if (di > 0 && save.levelDone <= runLevel) pendingDimCeleb = di
            val ms = (runTime * 1000f).toInt()
            val best = save.levelTime(runLevel)
            if (best == 0 || ms < best) { save.setLevelTime(runLevel, ms); levelTimeStr = L.f(L.TIME_NEW, fmtTime(ms / 1000f)); levelTimeNew = true }
            else { levelTimeStr = L.f(L.TIME_LINE, fmtTime(ms / 1000f), fmtTime(best / 1000f)); levelTimeNew = false }
        } else levelTimeStr = ""
        firstClear = runLevel > save.levelDone
        levelReward = if (firstClear) Levels.reward(runLevel) * (if (weekend()) 2 else 1) else 0
        if (firstClear) {
            save.levelDone = runLevel
            save.stars += levelReward
        }
        val goal = Levels.perfectGoal(runLevel)
        perfOk = world.perfects >= goal
        crownsWon = 1 + (if (runRevives == 0) 1 else 0) + (if (perfOk) 1 else 0)
        crownsNew = save.setCrowns(runLevel, crownsWon)
        perfStr = L.f(L.CRIT_PERFECT, min(world.perfects, goal), goal)
        save.flush()
        runEarned += levelReward
        earnedStr = "+$runEarned" + if (firstClear && weekend()) "  (×2)" else ""
        crownSounds = 0
        winTimer = 1.3f
    }

    // ===================================================================== Update

    fun update(dt: Float) {
        if (!ready) return
        fpsAcc += dt; fpsFrames++
        if (fpsAcc >= 0.5f) {
            fpsShown = (fpsFrames / fpsAcc + 0.5f).toInt()
            fpsAcc = 0f; fpsFrames = 0
        }
        time += dt
        screenTime += dt
        musicTimer -= dt
        if (musicTimer <= 0f) { musicTimer = 0.5f; sound.syncMusic() }
        if (toastT > 0f) toastT -= dt

        if (celebT > 0f) celebT -= dt
        Net.update(dt, screen != Screen.PLAYING && screen != Screen.PAUSED)
        if (screen == Screen.MENU && !Net.chosen) go(Screen.WELCOME)
        updateOnline(dt)
        when (screen) {
            Screen.PAUSED -> {}
            Screen.PLAYING -> {
                world.update(dt, true)
                runTime += dt
                if (versus) {
                    Net.report(world.score, false)
                    if (Net.isBot && !Net.oppDead) {
                        world.ghostOrder = Net.botCaps; world.ghostName = Net.oppName
                        world.ghostBoost = Net.botBoosting
                        world.ghostTag = if (Net.botTagT > 0f) botTagText() else ""
                    } else world.ghostOrder = -1
                }
                if (ttCourse >= 0 && winTimer <= 0f) ttTime += dt
                if (mode != 0) updateMode(dt)
                if (challengeRun && world.captures >= CHALLENGE_GOAL && save.challengeDay != today()) {
                    save.challengeDay = today()
                    save.challengesDone++
                    save.stars += CHALLENGE_REWARD
                    save.flush()
                    sound.play(Sound.WIN)
                    sound.vibrate(60)
                    showToast(L.f(L.T_CHALLENGE, CHALLENGE_REWARD, L.stars(CHALLENGE_REWARD)))
                }
                if (winTimer > 0f) {
                    winTimer -= dt
                    if (winTimer <= 0f) { if (ttCourse >= 0) ttAdvance() else go(Screen.LEVELDONE) }
                }
            }
            Screen.LEVELDONE -> {
                world.update(dt, false)
                val shown = ((screenTime - 0.35f) / 0.3f).toInt().coerceIn(0, crownsWon)
                if (shown > crownSounds) { crownSounds = shown; sound.play(Sound.CROWN, 0.9f + shown * 0.1f) }
            }
            Screen.WHEEL -> {
                world.update(dt, false)
                updateWheel(dt)
            }
            Screen.VSRESULT -> {
                world.update(dt, false)
                if (!vsFinal && (Net.oppDead || Net.oppSeenAge > 20f)) finishVersus()
            }
            else -> world.update(dt, false)
        }

        if (screen == Screen.WELCOME) world.update(dt, false)
        if (screen == Screen.MENU) {
            val a = time * 1.6f
            menuTX[menuHead] = W / 2f + cos(a) * 215f
            menuTY[menuHead] = playCY() + sin(a) * 215f
            menuHead = (menuHead + 1) % 24
            if (menuCount < 24) menuCount++
            if (dialog == D_NONE) checkPopups()
        }
    }

    private fun checkPopups() {
        if (!newsChecked) {
            newsChecked = true
            if (save.lastVersion < VERSION_CODE) {
                val fresh = save.games == 0 && save.best == 0
                save.lastVersion = VERSION_CODE
                save.flush()
                if (!fresh) {
                    openDialog(D_NEWS, L.f(L.NEWS_TITLE, VERSION_NAME), Array(L.NEWS.size) { L.t(L.NEWS[it]) }, L.t(L.LETS_GO), null)
                    return
                }
            }
        }
        val today = today()
        if (today > save.lastDay && screenTime > 0.4f) {
            pendingDay = today
            pendingStreak = if (today == save.lastDay + 1) save.dayStreak + 1 else 1
            val cd = (pendingStreak - 1) % 7
            pendingBonus = DAILY_R[cd]
            val rew = L.f(L.T_PLUS_STARS, pendingBonus, L.stars(pendingBonus)).removeSuffix("!") + if (cd == 6) "  +  " + L.t(L.DAILY_CHEST) else ""
            openDialog(D_DAILY, L.t(L.DAILY_TITLE), arrayOf(L.f(L.DAILY_DAY, pendingStreak), "", "", "", rew), L.t(L.CLAIM), null)
        }
    }

    /** Samstag oder Sonntag: doppelte Sterne für neu geschaffte Level. */
    private fun weekend(): Boolean { val d = ((today() + 3) % 7).toInt(); return d == 5 || d == 6 }

    private fun today(): Long {
        val now = Platform.now()
        return (now + Platform.tzOffset(now)) / 86_400_000L
    }

    // ===================================================================== Eingabe

    /** Tastatur (PC-Modus): Leertaste/Enter = springen, im Pausenmenü weiterspielen, nach dem Level weiter. */
    fun onKeyJump(): Boolean {
        if (!ready || dialog != D_NONE) return false
        when (screen) {
            Screen.PLAYING -> { if (!world.redirect()) world.launch(); return true }
            Screen.PAUSED -> { onButton(bResume.id); return true }
            Screen.LEVELDONE -> if (screenTime > 0.8f && bNext.visible) { onButton(bNext.id); return true }
            Screen.GAMEOVER -> if (screenTime > 0.8f && bAgain.visible) { onButton(bAgain.id); return true }
            else -> {}
        }
        return false
    }

    fun onTouch(action: Int, px: Float, py: Float) {
        if (!ready) return
        val x = px / scale
        val y = py / scale
        when (action) {
            MotionEvent.ACTION_DOWN -> {
                downY = y; dragging = false
                pressed = null
                if (dialog != D_NONE) {
                    pressed = hit(dlgBtns, x, y)
                    if (pressed == null && (dialog == D_PLAYER || dialog == D_INVITE || dialog == D_REMOVE) && (y < dlgTop || y > dlgTop + dlgH)) closeDialog()
                    return
                }
                if (screen == Screen.PLAYING) {
                    if (bPause.hit(x, y)) { pressed = bPause; return }
                    if (!world.redirect()) world.launch()
                    return
                }
                if ((screen == Screen.GAMEOVER || screen == Screen.LEVELDONE) && screenTime < 0.6f) return
                scrollStart = when (screen) { Screen.MAP -> mapScroll; Screen.ACHIEVE -> achScroll; Screen.SKILLS -> skScroll; else -> shopScroll }
                pressed = hit(activeButtons(), x, y)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (dialog == D_NONE && screen == Screen.PLAYING) world.launch()
            }
            MotionEvent.ACTION_MOVE -> {
                if (dialog != D_NONE) return
                if (screen != Screen.SHOP && screen != Screen.MAP && screen != Screen.ACHIEVE && screen != Screen.LEADER && screen != Screen.FRIENDS && screen != Screen.CHAT && screen != Screen.DM && screen != Screen.ENDLESS_SEL && screen != Screen.CHANGELOG && screen != Screen.SKILLS) return
                if (!dragging && abs(y - downY) > 22f) { dragging = true; pressed = null }
                if (dragging) when (screen) {
                    Screen.MAP -> mapScroll = clampMap(scrollStart + (y - downY))
                    Screen.ACHIEVE -> achScroll = clampAch(scrollStart - (y - downY))
                    Screen.LEADER -> shopScroll = clampList(scrollStart - (y - downY), lbList.size, LB_TOP, LB_STEP)
                    Screen.FRIENDS -> shopScroll = clampList(scrollStart - (y - downY), Net.friends.size, FR_TOP, FR_STEP)
                    Screen.SKILLS -> skScroll = (scrollStart + (y - downY)).coerceIn(0f, skMaxScroll())
                    Screen.CHANGELOG -> shopScroll = (scrollStart - (y - downY)).coerceIn(0f, max(0f, logH - H + 300f))
                    Screen.ENDLESS_SEL -> shopScroll = (scrollStart - (y - downY)).coerceIn(0f, max(0f, ttTop() + 1330f - H))
                    Screen.CHAT, Screen.DM -> shopScroll = (scrollStart + (y - downY)).coerceIn(0f, max(0f, chatTotalH - (H - 330f - 200f)))
                    else -> shopScroll = clampShop(scrollStart - (y - downY))
                }
            }
            MotionEvent.ACTION_UP -> {
                val p = pressed
                pressed = null
                if (p != null) {
                    if (p.hit(x, y)) onButton(p.id)
                    return
                }
                if (dialog != D_NONE || dragging) return
                when (screen) {
                    Screen.SHOP -> shopTap(x, y)
                    Screen.MAP -> mapTap(x, y)
                    Screen.ACHIEVE -> achTap(x, y)
                    Screen.MISSIONS -> missionTap(y)
                    Screen.ENDLESS_SEL -> if (y > 200f) endlessTap(x, y + shopScroll)
                    Screen.FRIENDS -> friendTap(x, y)
                    Screen.LEADER -> leaderTap(y)
                    Screen.CHAT, Screen.DM -> chatTap(y)
                    Screen.SKILLS -> skillTap(x, y)
                    Screen.AVATARS -> avatarTap(x, y)
                    else -> {}
                }
            }
            MotionEvent.ACTION_CANCEL -> { pressed = null; dragging = false }
        }
    }

    private fun hit(btns: Array<Btn>, x: Float, y: Float): Btn? {
        for (b in btns) if (b.hit(x, y)) return b
        return null
    }

    private fun activeButtons(): Array<Btn> = when (screen) {
        Screen.MENU -> menuBtns
        Screen.PLAYING -> playBtns
        Screen.PAUSED -> pauseBtns
        Screen.GAMEOVER -> { bRevive.visible = save.revives > 0; overBtns }
        Screen.LEVELDONE -> { bNext.visible = runLevel < Levels.COUNT; doneBtns }
        Screen.SHOP -> { bBuyRevive.visible = shopTab == 2; bBuyShield.visible = shopTab == 2; shopBtns }
        Screen.SETTINGS -> setBtns
        Screen.MAP, Screen.STATS, Screen.ACHIEVE -> backBtns
        Screen.WHEEL -> wheelBtns
        Screen.MISSIONS, Screen.ENDLESS_SEL, Screen.QUEUE -> backBtns
        Screen.ONLINE -> if (Net.loggedIn) onlineInBtns else onlineOutBtns
        Screen.WELCOME -> welcomeBtns
        Screen.PROFILE -> { refreshProfileLabels(); profileBtns }
        Screen.AVATARS -> backBtns
        Screen.CHAT -> chatBtns
        Screen.DM -> if (Net.dmIsClan) dmClanBtns else dmBtns
        Screen.SKILLS -> skillBtns
        Screen.CHANGELOG -> backBtns
        Screen.CLAN -> if (Net.clanId.isEmpty()) clanNoBtns else clanBtns
        Screen.LEADER -> leaderBtns
        Screen.FRIENDS -> friendBtns
        Screen.VSRESULT -> { bVsAgain.visible = vsFinal; bVsBack.visible = vsFinal; vsBtns }
    }

    private fun onButton(id: Int) {
        sound.play(Sound.CLICK)
        when (id) {
            bPlay.id -> go(Screen.MAP)
            bEndless.id -> go(Screen.ENDLESS_SEL)
            bShop.id -> go(Screen.SHOP)
            bAch.id -> go(Screen.ACHIEVE)
            bStats.id -> go(Screen.STATS)
            bSettings.id -> go(Screen.SETTINGS)
            bBack.id -> backFrom()
            bOnline.id -> { fromSide = false; go(Screen.ONLINE) }
            bLogin.id -> loginForm()
            bRegister.id -> registerForm()
            bRename.id -> nameForm()
            bLogout.id -> { Net.logout(); showToast(L.t(L.NET_LOGGED_OUT)); go(Screen.WELCOME) }
            bWGuest.id -> { Net.chooseGuest(); go(Screen.MENU) }
            bWLogin.id -> loginForm()
            bWReg.id -> registerForm()
            bWGoogle.id -> doGoogle()
            bWLang.id -> {
                save.lang = (L.cur + 1) % 3
                save.flush(); L.set(save.lang); applyTexts(); buildStats(); buildAch()
            }
            bProfile.id -> go(Screen.PROFILE)
            bPName.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else nameForm()
            bPAvatar.id -> { backToProfile = true; go(Screen.AVATARS) }
            bPPhoto.id -> if (Net.hasPhoto) { Net.removePhoto(); photoKey = ""; myPhotoBmp = null } else Platform.pickImage { b64 ->
                if (b64 != null && b64.length < 60000) { Net.setPhoto(b64); showToast(L.t(L.PHOTO_SAVED)) }
            }
            bPPub.id -> { save.photoPub = !save.photoPub; save.flush(); Net.setPhotoPublic(save.photoPub) }
            bPFriends.id -> if (!Net.loggedIn) { sound.play(Sound.ERROR); showToast(L.t(L.NET_FRIENDS_NEED)) } else { backToProfile = true; go(Screen.FRIENDS) }
            bPChat.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else { backToProfile = true; go(Screen.CHAT) }
            bChatB.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else { backToProfile = false; go(Screen.CHAT) }
            bPStats.id -> go(Screen.STATS)
            bPAccount.id -> if (Net.loggedIn) { Net.logout(); showToast(L.t(L.NET_LOGGED_OUT)); go(Screen.WELCOME) } else registerForm()
            bChatWrite.id -> chatForm()
            bDmWrite.id -> Platform.showForm(FormSpec(Net.dmName, "", listOf(FormField("t", L.t(L.CHAT_WRITE), FormField.TEXT, "", 300)), L.t(L.CHAT_SEND))) { a, v ->
                if (a == "submit") { Net.sendDm(v["t"] ?: ""); shopScroll = 0f }
            }
            bDmPhoto.id -> Platform.pickImage { b64 -> if (b64 != null && b64.length < 60000) { Net.sendDm("", b64); shopScroll = 0f } }
            bSkillBuy.id -> buySkill()
            bDmDuel.id -> { Net.inviteAny(Net.dmWith, Net.dmName); queueInvite = true; showToast(L.t(L.INVITE_SENT)); go(Screen.QUEUE) }
            bLb[3].id -> { lbTab = 3; lbDirty = true; shopScroll = 0f }
            bForgot.id -> resetForm()
            bBoard.id -> go(Screen.LEADER)
            bQuick.id, bVsAgain.id -> {
                if (!Net.active) { sound.play(Sound.ERROR); showToast(L.t(L.NET_LOGIN_NEEDED)); go(Screen.ONLINE) }
                else { Net.pushProfile(); Net.joinQueue(); queueInvite = false; go(Screen.QUEUE) }
            }
            bFriendsB.id -> if (!Net.loggedIn) { sound.play(Sound.ERROR); showToast(L.t(L.NET_FRIENDS_NEED)) } else { backToProfile = false; go(Screen.FRIENDS) }
            bAddFriend.id -> Platform.showForm(FormSpec(L.t(L.SEARCH), L.f(L.MY_CODE, Net.myCode), listOf(FormField("n", L.t(L.SEARCH_HINT), max = 16)), "OK")) { a, v ->
                if (a == "submit" && !v["n"].isNullOrBlank()) Net.searchAdd(v["n"]!!)
            }
            bVsBack.id -> go(Screen.ONLINE)
            bLb[0].id -> { lbTab = 0; lbDirty = true; shopScroll = 0f }
            bLb[1].id -> { lbTab = 1; lbDirty = true; shopScroll = 0f }
            bLb[2].id -> { lbTab = 2; lbDirty = true; shopScroll = 0f }
            bPause.id -> go(Screen.PAUSED)
            bResume.id -> go(Screen.PLAYING)
            bRestart.id -> { commitRun(); if (mode != 0 && !versus) startMode(mode) else startRun(runLevel) }
            bQuit.id -> { commitRun(); leaveRun() }
            bRevive.id -> doRevive()
            bAgain.id -> startRun(runLevel)
            bLeave.id -> leaveRun()
            bNext.id -> startRun(min(runLevel + 1, Levels.COUNT))
            bToMap.id -> { world.reset(0); go(Screen.MAP) }
            bTab[0].id -> { shopTab = 0; shopScroll = 0f }
            bTab[1].id -> { shopTab = 1; shopScroll = 0f }
            bTab[2].id -> { shopTab = 2; shopScroll = 0f }
            bTab[3].id -> { shopTab = 3; shopScroll = 0f }
            bBuyRevive.id -> askBuy(2, 0)
            bBuyShield.id -> askBuy(3, 0)
            bRow[0].id -> { save.sound = !save.sound; save.flush() }
            bRow[1].id -> { save.music = !save.music; save.flush(); sound.syncMusic() }
            bRow[2].id -> { save.vibration = !save.vibration; save.flush(); sound.vibrate(40) }
            bRow[3].id -> { save.shake = !save.shake; world.shakeOn = save.shake; save.flush() }
            bRow[4].id -> { save.showFps = !save.showFps; save.flush() }
            bRow[5].id -> { save.gfx = (save.gfx + 1) % 3; world.quality = save.gfx; save.flush() }
            bRow[8].id -> Platform.showInstall()
            bRow[7].id -> { save.musicTrack = (save.musicTrack + 1) % 10; save.flush(); sound.syncMusic() }
            bBgStyle.id -> { save.bgStyle = (save.bgStyle + 1) % 13; save.flush(); world.bgStyle = save.bgStyle }
            bPcMode.id -> { save.pcMode = !save.pcMode; save.flush(); Platform.setPcMode(save.pcMode, L.cur, true); showToast(L.t(if (save.pcMode) L.PC_ON else L.PC_OFF)) }
            bLogSet.id, bSideLog.id -> { shopScroll = 0f; go(Screen.CHANGELOG) }
            bSideBoard.id -> { fromSide = true; go(Screen.LEADER) }
            bSideFriends.id -> if (!Net.loggedIn) { sound.play(Sound.ERROR); showToast(L.t(L.NET_FRIENDS_NEED)) } else { fromSide = true; backToProfile = false; go(Screen.FRIENDS) }
            bSideChat.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else { fromSide = true; backToProfile = false; go(Screen.CHAT) }
            bSideClan.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else { fromSide = true; go(Screen.CLAN) }
            bClanB.id -> if (!Net.active) showToast(L.t(L.NET_OFFLINE)) else { fromSide = false; go(Screen.CLAN) }
            bClanCreate.id -> Platform.showForm(FormSpec(L.t(L.CLAN_CREATE), "", listOf(FormField("n", L.t(L.CLAN_NAME), FormField.TEXT, "", 20)), "OK")) { a, v ->
                val n = v["n"] ?: ""
                if (a == "submit") { if (!Net.validName(n)) showToast(L.t(L.NET_BAD_NAME)) else Net.createClan(n) }
            }
            bClanJoin.id -> Platform.showForm(FormSpec(L.t(L.CLAN_JOIN), "", listOf(FormField("c", L.t(L.CLAN_CODE_HINT), FormField.TEXT, "", 6)), "OK")) { a, v ->
                if (a == "submit" && !v["c"].isNullOrBlank()) Net.joinClan(v["c"]!!)
            }
            bClanAdd.id -> Platform.showForm(FormSpec(L.t(L.CLAN_ADD).removePrefix("+ "), L.f(L.CLAN_CODE, Net.clanId), listOf(FormField("n", L.t(L.SEARCH_HINT), max = 16)), "OK")) { a, v ->
                if (a == "submit" && !v["n"].isNullOrBlank()) Net.addToClan(v["n"]!!)
            }
            bClanChat.id -> { Net.openClanChat(); go(Screen.DM) }
            bClanLeave.id -> Net.leaveClan()
            bRow[6].id -> cycleLang()
            bSideLang.id -> { cycleLang(); showToast(L.f(L.LANG_SWITCHED, L.LANG_NAMES[L.cur])) }
            bChallenge.id -> startRun(0, today() * 7919L + 17L, 1)
            bWheel.id -> go(Screen.WHEEL)
            bSpin.id -> startSpin()
            bMissions.id -> go(Screen.MISSIONS)
            bChest.id -> openChest()
            bReset.id -> openDialog(
                D_RESET, L.t(L.RESET_TITLE),
                arrayOf(L.t(L.RESET_LINE_1), L.t(L.RESET_LINE_2)), L.t(L.DELETE), L.t(L.CANCEL)
            )
            bDlgA.id -> dialogAnswer(true)
            bDlgB.id -> dialogAnswer(false)
        }
    }

    private fun doRevive() {
        if (save.revives <= 0) return
        if (!world.revive()) return
        save.revives--
        save.revivesUsed++
        runRevives++
        save.flush()
        sound.play(Sound.REVIVE)
        sound.vibrate(60)
        go(Screen.PLAYING)
    }

    // ===================================================================== Dialoge

    private fun openDialog(kind: Int, title: String, lines: Array<String>, a: String, b: String?) {
        dialog = kind
        dlgTitle = title
        dlgLines = lines
        dlgTwo = b != null
        bDlgA.label = a
        bDlgB.label = b ?: ""
        dlgH = 160f + lines.size * 62f + 190f
        dlgTop = (H - dlgH) / 2f
        val by = dlgTop + dlgH - 165f
        if (dlgTwo) {
            place(bDlgA, 110f, by, 375f, 120f)
            place(bDlgB, 515f, by, 375f, 120f)
            bDlgB.visible = true
        } else {
            place(bDlgA, 210f, by, 580f, 120f)
            bDlgB.visible = false
        }
        pressed = null
    }

    private fun closeDialog() { dialog = D_NONE; pressed = null }

    private fun dialogAnswer(yes: Boolean) {
        val kind = dialog
        closeDialog()
        when (kind) {
            D_BUY -> if (yes) buy(pendingTab, pendingItem)
            D_RESET -> if (yes) { save.resetProgress(); refreshMenuTexts(); showToast(L.t(L.T_RESET)) }
            D_DAILY -> claimDaily()
            D_INVITE -> if (yes) Net.acceptInvite(invFrom, invMid) else Net.declineInvite(invFrom)
            D_REMOVE -> if (yes) Net.removeFriend(remPid)
            D_PLAYER -> if (yes) {
                if (!Net.loggedIn) showToast(L.t(L.NET_FRIENDS_NEED)) else Net.addFriendId(selPid, selName)
            } else {
                Net.inviteAny(selPid, selName); queueInvite = true; showToast(L.t(L.INVITE_SENT)); go(Screen.QUEUE)
            }
            else -> {}
        }
    }

    /** Belohnungskalender: 7 Tage, danach beginnt die Woche von vorn (die Serie zählt weiter). */
    private val DAILY_R = intArrayOf(50, 100, 150, 250, 350, 500, 1000)
    private val dailyStr = Array(7) { DAILY_R[it].toString() }

    private fun claimDaily() {
        closeDialog()
        if ((pendingStreak - 1) % 7 == 6) save.chestReady = min(save.chestReady, Platform.now())
        save.loginDays++
        save.lastDay = pendingDay
        save.dayStreak = pendingStreak
        if (pendingStreak > save.bestDayStreak) save.bestDayStreak = pendingStreak
        save.stars += pendingBonus
        save.flush()
        refreshMenuTexts()
        sound.play(Sound.BONUS)
        showToast(L.f(L.T_PLUS_STARS, pendingBonus, L.stars(pendingBonus)))
    }

    private fun showToast(msg: String) { toast = msg; toastT = 2.2f }

    // ===================================================================== Shop

    private val cardW = (900f - 48f) / 3f
    private val cardH = 360f
    private val gridTop = 345f

    private fun shopCount() = when (shopTab) { 0 -> Skins.skins.size; 1 -> Skins.trails.size; else -> 0 }

    private fun clampShop(v: Float): Float {
        val rows = (shopCount() + 2) / 3
        val content = gridTop + rows * (cardH + 24f) + 80f
        return v.coerceIn(0f, max(0f, content - H))
    }

    private fun reqMet(lv: Int, cr: Int) = save.levelDone >= lv && save.totalCrowns >= cr

    private fun shopTap(x: Float, y: Float) {
        if (shopTab == 3) {
            if (y > gridTop + 5 * UPG_STEP && y < gridTop + 5 * UPG_STEP + 130f) { sound.play(Sound.CLICK); go(Screen.SKILLS); return }
            val k = ((y - gridTop) / UPG_STEP).toInt()
            if (y >= gridTop && k in 0 until 5 && (y - gridTop) - k * UPG_STEP < UPG_H) askBuy(4, k)
            return
        }
        if (shopTab == 2 || y < gridTop - 10f || x < 50f) return
        val yy = y + shopScroll - gridTop
        if (yy < 0f) return
        val col = ((x - 50f) / (cardW + 24f)).toInt()
        val row = (yy / (cardH + 24f)).toInt()
        if (col !in 0..2) return
        val lx = x - 50f - col * (cardW + 24f)
        val ly = yy - row * (cardH + 24f)
        if (lx > cardW || ly > cardH) return
        val i = row * 3 + col
        if (i >= shopCount()) return
        if (shopTab == 0) {
            if (save.ownsSkin(i)) { save.skin = i; save.flush(); sound.play(Sound.CLICK) } else askBuy(0, i)
        } else {
            if (save.ownsTrail(i)) { save.trail = i; save.flush(); sound.play(Sound.CLICK) } else askBuy(1, i)
        }
    }

    private fun priceOf(tab: Int, i: Int) = when (tab) {
        0 -> Skins.skins[i].price
        1 -> Skins.trails[i].price
        2 -> Skins.REVIVE_PRICE
        4 -> UPG_PRICE[i][min(save.upg[i], 2)]
        else -> Skins.SHIELD_PRICE
    }

    private fun nameOf(tab: Int, i: Int) = when (tab) {
        0 -> L.f(L.ITEM_SKIN, Skins.skins[i].name)
        1 -> L.f(L.ITEM_TRAIL, Skins.trails[i].name)
        2 -> L.t(L.ITEM_REVIVE)
        4 -> L.f(L.ITEM_UPG, L.t(L.UPG_NAMES[i]), save.upg[i] + 1)
        else -> L.t(L.ITEM_SHIELD)
    }

    private fun askBuy(tab: Int, i: Int) {
        if (tab == 0 || tab == 1) {
            val lv = if (tab == 0) Skins.skins[i].reqLevel else Skins.trails[i].reqLevel
            val cr = if (tab == 0) Skins.skins[i].reqCrowns else Skins.trails[i].reqCrowns
            if (!reqMet(lv, cr)) {
                sound.play(Sound.ERROR)
                showToast(if (lv > 0) L.f(L.T_LEVEL_FIRST, lv) else L.f(L.T_NEED_CROWNS, cr, L.crowns(cr)))
                return
            }
        }
        if (tab == 2 && save.revives >= Skins.REVIVE_MAX) { sound.play(Sound.ERROR); showToast(L.f(L.T_MAX_REVIVES, Skins.REVIVE_MAX)); return }
        if (tab == 4 && save.upg[i] >= 3) { sound.play(Sound.ERROR); showToast(L.t(L.MAX)); return }
        if (tab == 3 && save.shieldStarts >= Skins.SHIELD_MAX) { sound.play(Sound.ERROR); showToast(L.f(L.T_MAX_SHIELDS, Skins.SHIELD_MAX)); return }
        val price = priceOf(tab, i)
        if (price == 0) { buy(tab, i); return }
        if (save.stars < price) {
            sound.play(Sound.ERROR)
            showToast(L.f(L.T_MISSING, price - save.stars, L.stars(price - save.stars)))
            return
        }
        pendingTab = tab; pendingItem = i
        openDialog(D_BUY, L.t(L.BUY_TITLE), arrayOf(nameOf(tab, i), L.f(L.BUY_FOR, price, L.stars(price))), L.t(L.BUY), L.t(L.CANCEL))
    }

    private fun buy(tab: Int, i: Int) {
        val price = priceOf(tab, i)
        if (save.stars < price) return
        save.stars -= price
        when (tab) {
            0 -> { save.grantSkin(i); save.skin = i }
            1 -> { save.grantTrail(i); save.trail = i }
            2 -> save.revives = min(Skins.REVIVE_MAX, save.revives + 1)
            4 -> save.upg[i] = min(3, save.upg[i] + 1)
            else -> save.shieldStarts = min(Skins.SHIELD_MAX, save.shieldStarts + 1)
        }
        save.flush()
        sound.play(Sound.BUY)
        sound.vibrate(30)
        showToast(L.t(if (tab >= 2) L.T_BOUGHT else L.T_UNLOCKED))
        if (tab == 4) applyTexts()
    }

    // ===================================================================== Level-Karte

    private fun mapU(level: Int) = (level - 1) * 170f + Levels.section(level) * 300f
    private fun bodyU(s: Int) = if (s == 0) -320f else mapU(s * 10) + 245f
    private fun mapX(level: Int) = W / 2f + sin(level * 0.9f) * 250f
    private fun mapScreenY(u: Float) = H - 450f - u + mapScroll

    private fun clampMap(v: Float): Float {
        val top = bodyU(Levels.COUNT / 10) + 280f
        return v.coerceIn(0f, max(0f, top + 750f - H))
    }

    private fun mapTap(x: Float, y: Float) {
        if (y < 210f) return
        for (i in 1..Levels.COUNT) {
            val dx = x - mapX(i); val dy = y - mapScreenY(mapU(i))
            if (dx * dx + dy * dy < 75f * 75f) {
                if (i <= save.levelDone + 1) { sound.play(Sound.CLICK); startRun(i) }
                else { sound.play(Sound.ERROR); showToast(L.f(L.T_LEVEL_FIRST, save.levelDone + 1)) }
                return
            }
        }
    }

    // ===================================================================== Erfolge

    private val achTop = 240f
    private val achH = 175f

    private fun clampAch(v: Float) = v.coerceIn(0f, max(0f, achTop + Achievements.list.size * (achH + 20f) + 60f - H))

    private fun buildAch() {
        for (i in Achievements.list.indices) {
            val a = Achievements.list[i]
            val v = min(Achievements.value(a, save), a.goal)
            achProgStr[i] = "$v / ${a.goal}"
            achDescStr[i] = Achievements.desc(a)
            achTitleStr[i] = a.title
        }
        achBadge = Achievements.claimableCount(save)
    }

    private fun achTap(x: Float, y: Float) {
        if (y < 210f) return
        val i = ((y + achScroll - achTop) / (achH + 20f)).toInt()
        if (y + achScroll < achTop || i !in Achievements.list.indices || x < 40f || x > 960f) return
        if (Achievements.done(i, save) && !Achievements.claimed(i, save)) {
            val a = Achievements.list[i]
            Achievements.claim(i, save)
            save.stars += a.reward
            save.flush()
            buildAch()
            sound.play(Sound.BONUS)
            sound.vibrate(40)
            showToast(L.f(L.T_PLUS_STARS, a.reward, L.stars(a.reward)))
        }
    }

    // ===================================================================== Statistik

    private fun buildStats() {
        val mins = (save.playTime / 60f).toInt()
        statLabels = Array(L.STAT_LABELS.size) { L.t(L.STAT_LABELS[it]) }
        statValues = arrayOf(
            "${save.levelDone} / ${Levels.COUNT}", "${save.totalCrowns} / ${Levels.COUNT * 3}",
            save.best.toString(), save.games.toString(), save.planets.toString(), save.perfects.toString(),
            save.bestStreak.toString(), save.starsCollected.toString(), save.powerups.toString(),
            save.revivesUsed.toString(), save.challengesDone.toString(), save.spins.toString(),
            save.missionsDone.toString(), save.chests.toString(), save.redirects.toString(), save.skips.toString(), if (mins >= 60) L.f(L.TIME_HM, mins / 60, mins % 60) else L.f(L.TIME_M, mins)
        )
    }

    // ===================================================================== Zeichnen

    fun draw(c: Canvas) {
        c.drawColor(Gfx.BG)
        if (!ready) return
        c.save()
        c.scale(scale, scale)

        when (screen) {
            Screen.PLAYING, Screen.PAUSED, Screen.GAMEOVER, Screen.LEVELDONE, Screen.VSRESULT -> world.draw(c, save.skin, save.trail)
            else -> world.drawBackground(c)
        }

        when (screen) {
            Screen.MENU -> drawMenu(c)
            Screen.MAP -> drawMap(c)
            Screen.PLAYING -> drawHud(c)
            Screen.PAUSED -> { drawHud(c); drawPause(c) }
            Screen.GAMEOVER -> drawGameOver(c)
            Screen.LEVELDONE -> drawLevelDone(c)
            Screen.SHOP -> drawShop(c)
            Screen.SETTINGS -> drawSettings(c)
            Screen.STATS -> drawStats(c)
            Screen.ACHIEVE -> drawAch(c)
            Screen.WHEEL -> drawWheel(c)
            Screen.MISSIONS -> drawMissions(c)
            Screen.ENDLESS_SEL -> drawEndlessSel(c)
            Screen.ONLINE -> drawOnline(c)
            Screen.LEADER -> drawLeader(c)
            Screen.FRIENDS -> drawFriends(c)
            Screen.QUEUE -> drawQueue(c)
            Screen.VSRESULT -> drawVsResult(c)
            Screen.WELCOME -> drawWelcome(c)
            Screen.PROFILE -> drawProfile(c)
            Screen.AVATARS -> drawAvatars(c)
            Screen.CHAT -> drawChat(c)
            Screen.DM -> drawChat(c)
            Screen.SKILLS -> drawSkills(c)
            Screen.CHANGELOG -> drawChangelog(c)
            Screen.CLAN -> drawClan(c)
        }

        if (save.showFps) {
            if (fpsShown != fpsVal) { fpsVal = fpsShown; fpsStr = "$fpsShown FPS" }
            gfx.text(c, fpsStr, 30f, H - 30f, 28f, Color.WHITE, false, Paint.Align.LEFT, 110)
        }
        drawCeleb(c)
        if (dialog != D_NONE) drawDialog(c)
        if (toastT > 0f) drawToast(c)

        if (screenTime < 0.22f && screen != Screen.PLAYING) {
            gfx.fill.color = Gfx.BG; gfx.fill.alpha = ((1f - screenTime / 0.22f) * 200f).toInt()
            c.drawRect(0f, 0f, W, H, gfx.fill)
        }
        c.restore()
    }

    private fun dim(c: Canvas, alpha: Int) {
        gfx.fill.color = Gfx.BG; gfx.fill.alpha = alpha
        c.drawRect(0f, 0f, W, H, gfx.fill)
    }

    private fun starPill(c: Canvas, value: Int) {
        if (value != starsVal) { starsVal = value; starsStr = value.toString() }
        gfx.pill(c, W - 40f, 115f, starsStr, -1, Gfx.GOLD)
    }

    private fun crownPill(c: Canvas, right: Float) {
        val v = save.totalCrowns
        if (v != crownVal) { crownVal = v; crownStr = v.toString() }
        gfx.pill(c, right, 115f, crownStr, Gfx.I_CROWN, Gfx.GOLD)
    }

    private fun drawBtn(c: Canvas, b: Btn) {
        if (!b.visible || b.style == S_INVISIBLE) return
        val p = b === pressed
        val ins = if (p) 6f else 0f
        val l = b.x + ins; val t = b.y + ins; val r = b.x + b.w - ins; val bt = b.y + b.h - ins
        val cx = b.x + b.w / 2f
        val cy = b.y + b.h / 2f
        when (b.style) {
            S_PRIMARY, S_GREEN, S_DANGER, S_GOLD -> {
                val sh = b.shader
                if (sh != null) gfx.gradRoundRect(c, l, t, r, bt, (bt - t) / 2f, sh, if (p) 210 else 255)
                gfx.roundRect(c, l + 14f, t + 5f, r - 14f, t + (bt - t) * 0.42f, (bt - t) / 4f, Color.WHITE, 30)
                val tc = if (b.style == S_GOLD) Gfx.BG else Color.WHITE
                gfx.text(c, b.label, cx, cy + b.h * 0.11f, b.h * 0.3f, tc, maxW = b.w - 60f)
            }
            S_GLASS -> {
                gfx.glass(c, l, t, r, bt, (bt - t) / 2f)
                if (b.icon >= 0) {
                    val tw = min(gfx.textWidth(b.label, b.h * 0.3f), b.w - 130f)
                    gfx.icon(c, b.icon, cx - tw / 2f - 34f, cy, b.h * 0.2f, Gfx.ACCENT)
                    gfx.text(c, b.label, cx + 28f, cy + b.h * 0.11f, b.h * 0.3f, Color.WHITE, maxW = b.w - 130f)
                } else gfx.text(c, b.label, cx, cy + b.h * 0.11f, b.h * 0.3f, Color.WHITE, maxW = b.w - 60f)
            }
            S_ROUND -> {
                val rr = b.w / 2f - 8f - ins
                val ry = b.y + b.w / 2f
                gfx.circle(c, cx, ry, rr, Gfx.PANEL, 225)
                gfx.ring(c, cx, ry, rr, Color.WHITE, 2.5f, 45)
                gfx.icon(c, b.icon, cx, ry, rr * 0.42f, Color.WHITE)
                gfx.text(c, b.label, cx, b.y + b.h + 30f, 26f, Gfx.DIM, maxW = 220f)
            }
            S_BACK -> {
                gfx.glass(c, l, t, r, bt, (bt - t) / 2f)
                if (b === bPause) {
                    gfx.roundRect(c, cx - 19f, cy - 24f, cx - 7f, cy + 24f, 5f, Color.WHITE)
                    gfx.roundRect(c, cx + 7f, cy - 24f, cx + 19f, cy + 24f, 5f, Color.WHITE)
                } else {
                    gfx.line.color = Color.WHITE; gfx.line.alpha = 255; gfx.line.strokeWidth = 8f
                    c.drawLine(cx + 9f, cy - 22f, cx - 13f, cy, gfx.line)
                    c.drawLine(cx - 13f, cy, cx + 9f, cy + 22f, gfx.line)
                }
            }
        }
    }

    private fun header(c: Canvas, title: String) {
        dim(c, 150)
        gfx.roundRect(c, -10f, -10f, W + 10f, 205f, 0f, Gfx.BG, 235)
        drawBtn(c, bBack)
        gfx.text(c, title, W / 2f, 132f, 54f, Color.WHITE, maxW = 430f)
    }

    // ---------------------------------------------------------------- Menü

    private val LANG_CODES = arrayOf("DE", "EN", "RU")

    private fun cycleLang() {
        save.lang = (L.cur + 1) % 3
        save.flush()
        L.set(save.lang)
        applyTexts()
        buildStats(); buildAch()
    }

    /** Sprachknopf rechts im Hauptmenü: zeigt die aktuelle Sprache, Tippen wechselt DE → EN → RU. */
    private fun drawLangBtn(c: Canvas) {
        val b = bSideLang
        val ins = if (b === pressed) 6f else 0f
        val cx = b.x + b.w / 2f; val cy = b.y + b.w / 2f
        val rr = b.w / 2f - 8f - ins
        gfx.circle(c, cx, cy, rr, Gfx.PANEL, 225)
        gfx.ring(c, cx, cy, rr, Gfx.ACCENT, 2.5f, 120)
        gfx.ring(c, cx, cy - rr * 0.05f, rr * 0.62f, Gfx.ACCENT, 1.5f, 70)
        gfx.text(c, LANG_CODES[L.cur], cx, cy + 12f, 34f, Color.WHITE, maxW = rr * 1.6f)
    }

    private fun drawMenu(c: Canvas) {
        val cx = W / 2f
        gfx.drawBody(c, Levels.B_EARTH, cx, H + 440f, 560f, time, save.lowGfx)

        crownPill(c, 300f)
        starPill(c, save.stars)
        for (b in arrayOf(bSideBoard, bSideFriends, bSideChat, bSideClan, bSideLog)) drawBtn(c, b)
        drawLangBtn(c)

        val ty = H * 0.17f
        if (!save.lowGfx) gfx.glowA(c, gfx.planetGlow[4], cx, ty - 60f, 420f, 150)
        gfx.text(c, "ORBIT", cx, ty, 200f, Color.WHITE)
        gfx.spaced(c, "PLANET JUMP", cx, ty + 70f, 36f, Gfx.ACCENT, 0.5f)
        gfx.text(c, rankStr, cx, ty + 130f, 30f, Gfx.DIM, false, maxW = 860f)
        if (weekend() && H > 1500f) gfx.text(c, L.t(L.WEEKEND), cx, ty + 175f, 28f, Gfx.GOLD, alpha = (200 + 55 * sin(time * 3f)).toInt(), maxW = 860f)

        val pcy = playCY()
        val pulse = sin(time * 3f)
        gfx.ring(c, cx, pcy, 215f, Color.WHITE, 2f, 30)
        gfx.ring(c, cx, pcy, 168f + pulse * 6f, Gfx.ACCENT, 4f, 90)
        if (!save.lowGfx) gfx.glowA(c, gfx.planetGlow[4], cx, pcy, 330f, 200)
        val sh = bPlay.shader
        if (sh != null) gfx.gradCircle(c, cx, pcy, if (pressed === bPlay) 140f else 150f, sh)
        gfx.circle(c, cx - 40f, pcy - 50f, 70f, Color.WHITE, 25)
        gfx.icon(c, Gfx.I_PLAY, cx + 8f, pcy, 70f, Color.WHITE)

        val start = (menuHead - menuCount + 24) % 24
        gfx.drawTrail(c, save.trail, menuTX, menuTY, start, menuCount, 24, gfx.skinColor(save.skin, time), time)
        val last = (menuHead + 23) % 24
        gfx.drawSkin(c, save.skin, menuTX[last], menuTY[last], 1.2f, time, save.lowGfx)

        gfx.text(c, nextStr, cx, pcy + 290f, 46f, Color.WHITE, maxW = 700f)
        drawBtn(c, bEndless)
        drawBtn(c, bOnline)
        if (invPending) gfx.circle(c, bOnline.x + bOnline.w - 14f, bOnline.y + 14f, 14f, Gfx.RED)
        drawBtn(c, bChallenge); drawBtn(c, bWheel)
        if (save.challengeDay != today()) gfx.circle(c, bChallenge.x + bChallenge.w - 14f, bChallenge.y + 14f, 14f, Gfx.RED)
        else gfx.icon(c, Gfx.I_CHECK, bChallenge.x + bChallenge.w - 18f, bChallenge.y + 18f, 14f, Gfx.GREEN)
        if (freeSpin()) gfx.circle(c, bWheel.x + bWheel.w - 14f, bWheel.y + 14f, 14f, Gfx.RED)
        updateChestLabel()
        drawBtn(c, bChest)
        if (chestReady()) gfx.circle(c, bChest.x + bChest.w - 14f, bChest.y + 14f, 14f, Gfx.RED)

        drawBtn(c, bShop); drawBtn(c, bMissions); drawBtn(c, bAch); drawBtn(c, bProfile); drawBtn(c, bSettings)
        if (missionBadge > 0) {
            val bx = bMissions.x + bMissions.w - 18f; val by = bMissions.y + 18f
            gfx.circle(c, bx, by, 22f, Gfx.RED)
            gfx.text(c, levelNum[missionBadge], bx, by + 9f, 26f, Color.WHITE)
        }
        if (achBadge > 0) {
            val bx = bAch.x + bAch.w - 18f; val by = bAch.y + 18f
            gfx.circle(c, bx, by, 22f, Gfx.RED)
            gfx.text(c, levelNum[min(achBadge, Levels.COUNT)], bx, by + 9f, 26f, Color.WHITE)
        }
        gfx.text(c, "v$VERSION_NAME · Engelcode", cx, H - 30f, 26f, Gfx.DIM, false, alpha = 150)
    }

    // ---------------------------------------------------------------- Spiel-HUD

    private fun drawHud(c: Canvas) {
        drawBtn(c, bPause)
        drawModeHud(c)
        if (versus) {
            if (Net.oppScore != oppVal || Net.oppDead != oppDeadShown) {
                oppVal = Net.oppScore; oppDeadShown = Net.oppDead
                oppStr = Net.oppName + ": " + oppVal + if (oppDeadShown) " ✕" else ""
            }
            val tw = min(gfx.textWidth(oppStr, 32f), 520f)
            gfx.glass(c, W / 2f - tw / 2f - 40f, 300f, W / 2f + tw / 2f + 40f, 375f, 37f, border = if (oppDeadShown) Gfx.RED else Gfx.ORANGE)
            gfx.text(c, oppStr, W / 2f, 350f, 32f, if (oppDeadShown) Gfx.DIM else Gfx.ORANGE, maxW = 520f)
            if (Net.isBot && !oppDeadShown && Net.botTagT > 0f)
                gfx.text(c, botTagText(), W / 2f, 420f, 30f, Gfx.GOLD, alpha = (min(1f, Net.botTagT) * 255).toInt())
        }
        if (world.redirects != redirVal) { redirVal = world.redirects; redirStr = redirVal.toString() }
        gfx.glass(c, 40f, H - 150f, 200f, H - 50f, 50f, border = if (redirVal > 0) Gfx.ACCENT else Color.WHITE)
        gfx.icon(c, Gfx.I_TARGET, 95f, H - 100f, 22f, if (redirVal > 0) Gfx.ACCENT else Gfx.DIM)
        gfx.text(c, redirStr, 155f, H - 86f, 40f, if (redirVal > 0) Color.WHITE else Gfx.DIM)
        if (ttCourse >= 0) {
            val ds = (ttTime * 10f).toInt()
            if (ds != ttShown) { ttShown = ds; ttStr = fmtTime(ttTime) }
            gfx.glass(c, W / 2f - 170f, 320f, W / 2f + 170f, 420f, 40f, border = Gfx.ORANGE)
            gfx.text(c, ttLevelStr, W / 2f, 352f, 22f, Gfx.DIM, false)
            gfx.text(c, ttStr, W / 2f, 403f, 44f, Gfx.ORANGE)
        }
        starPill(c, save.stars + world.runStars - cStars)
        val cx = W / 2f
        if (runLevel > 0) {
            val prog = min(world.progress, world.target)
            if (prog != progVal) { progVal = prog; progStr = "$prog / ${world.target}" }
            gfx.glass(c, cx - 190f, 62f, cx + 190f, 168f, 40f)
            gfx.text(c, levelStr, cx, 102f, 30f, Gfx.DIM)
            val bw = 300f; val bx = cx - bw / 2f
            gfx.roundRect(c, bx, 122f, bx + bw, 138f, 8f, Gfx.PANEL2)
            gfx.roundRect(c, bx, 122f, bx + max(16f, bw * prog / max(1, world.target)), 138f, 8f, Gfx.GREEN)
            gfx.text(c, progStr, cx, 260f, 70f, Color.WHITE, alpha = 230)
        } else {
            if (world.score != scoreVal) { scoreVal = world.score; scoreStr = world.score.toString() }
            gfx.text(c, scoreStr, cx, 205f, 130f, Color.WHITE, alpha = 235)
            if (challengeRun) {
                val v = min(world.captures, CHALLENGE_GOAL)
                if (v != challengeVal) {
                    challengeVal = v
                    challengeStr = if (save.challengeDay == today() && v >= CHALLENGE_GOAL) L.t(L.CHALLENGE_DONE) else L.f(L.CHALLENGE_PROGRESS, v, CHALLENGE_GOAL)
                }
                val done = save.challengeDay == today()
                val tw = min(gfx.textWidth(challengeStr, 30f), 700f)
                gfx.glass(c, cx - tw / 2f - 50f, 240f, cx + tw / 2f + 50f, 310f, 35f, border = if (done) Gfx.GREEN else Gfx.GOLD)
                gfx.text(c, challengeStr, cx, 286f, 30f, if (done) Gfx.GREEN else Gfx.GOLD, maxW = 700f)
            }
        }
        if (world.dim == 4) {
            val w = world.windX
            gfx.glass(c, W - 230f, 175f, W - 40f, 255f, 40f, border = 0xFFFF9F1C.toInt())
            val cxw = W - 135f
            val len = 70f * (w / 390f)
            gfx.line.color = 0xFFFF9F1C.toInt(); gfx.line.alpha = 255; gfx.line.strokeWidth = 8f
            c.drawLine(cxw - len, 215f, cxw + len, 215f, gfx.line)
            val dir = if (w >= 0f) 1f else -1f
            c.drawLine(cxw + len, 215f, cxw + len - dir * 16f, 202f, gfx.line)
            c.drawLine(cxw + len, 215f, cxw + len - dir * 16f, 228f, gfx.line)
        }
        var iy = 230f
        if (world.shield) {
            gfx.glass(c, 40f, iy, 150f, iy + 110f, 55f, border = Gfx.SHIELD)
            gfx.icon(c, Gfx.I_SHIELD, 95f, iy + 55f, 30f, Gfx.SHIELD)
            iy += 130f
        }
        if (world.magnetT > 0f) {
            gfx.glass(c, 40f, iy, 150f, iy + 110f, 55f, border = Gfx.RED)
            gfx.icon(c, Gfx.I_MAGNET, 95f, iy + 60f, 28f, Gfx.RED)
            gfx.stroke.color = Gfx.RED; gfx.stroke.alpha = 255; gfx.stroke.strokeWidth = 6f
            gfx.rect.set(48f, iy + 8f, 142f, iy + 102f)
            c.drawArc(gfx.rect, -90f, 360f * world.magnetT / World.MAGNET_TIME, false, gfx.stroke)
        }
        if (screen == Screen.PLAYING && save.games == 0 && world.captures == 0 && world.orbiting && runLevel <= 1) {
            val a = (170 + 85 * sin(time * 3f)).toInt().coerceIn(0, 255)
            gfx.glass(c, 90f, H * 0.3f, 910f, H * 0.3f + 150f, 40f, a)
            gfx.text(c, L.t(L.TUTORIAL_1), cx, H * 0.3f + 65f, 42f, Color.WHITE, false, alpha = a, maxW = 780f)
            gfx.text(c, L.t(L.TUTORIAL_2), cx, H * 0.3f + 118f, 42f, Color.WHITE, false, alpha = a, maxW = 780f)
        }
    }

    private fun drawPause(c: Canvas) {
        dim(c, 200)
        gfx.text(c, L.t(L.PAUSE), W / 2f, H * 0.32f, 110f, Color.WHITE, maxW = 860f)
        for (b in pauseBtns) drawBtn(c, b)
    }

    // ---------------------------------------------------------------- Game Over / Level geschafft

    private fun drawGameOver(c: Canvas) {
        val f = min(1f, screenTime / 0.35f)
        dim(c, (180 * f).toInt())
        val a = (255 * f).toInt()
        val top = H * 0.14f
        gfx.glass(c, 70f, top, 930f, top + 560f, 50f, a)
        val cx = W / 2f
        gfx.text(c, if (runLevel > 0) L.f(L.LEVEL_LOST, runLevel) else L.t(if (challengeRun) L.DAILY_CHALLENGE else L.LOST_IN_SPACE), cx, top + 95f, 44f, Gfx.RED, alpha = a, maxW = 780f)
        if (runLevel > 0) {
            gfx.text(c, progStr, cx, top + 280f, 150f, Color.WHITE, alpha = a)
            gfx.text(c, L.t(L.PLANETS_DONE), cx, top + 345f, 38f, Gfx.DIM, false, alpha = a, maxW = 780f)
        } else {
            if (world.score != scoreVal) { scoreVal = world.score; scoreStr = world.score.toString() }
            gfx.text(c, scoreStr, cx, top + 290f, 190f, Color.WHITE, alpha = a)
            if (newRecord) gfx.text(c, L.t(L.NEW_RECORD), cx, top + 360f, 44f, Gfx.GOLD, alpha = a)
            else gfx.text(c, bestStr, cx, top + 360f, 40f, Gfx.DIM, false, alpha = a)
        }
        val tw = gfx.textWidth(earnedStr, 54f)
        gfx.glass(c, cx - tw / 2f - 90f, top + 410f, cx + tw / 2f + 70f, top + 500f, 45f, a)
        gfx.starShape(c, cx - tw / 2f - 40f, top + 455f, 24f, 0f, Gfx.GOLD, a)
        gfx.text(c, earnedStr, cx + 15f, top + 474f, 54f, Gfx.GOLD, alpha = a)
        if (screenTime > 0.6f) {
            bRevive.visible = save.revives > 0
            for (b in overBtns) drawBtn(c, b)
        }
    }

    private fun drawLevelDone(c: Canvas) {
        val f = min(1f, screenTime / 0.35f)
        dim(c, (180 * f).toInt())
        val a = (255 * f).toInt()
        val cx = W / 2f
        val top = H * 0.08f
        gfx.glass(c, 70f, top, 930f, top + 870f, 50f, a)
        val body = Levels.goalBody(runLevel)
        if (body != 0) {
            gfx.line.color = Gfx.GOLD; gfx.line.strokeWidth = 8f
            for (k in 0 until 12) {
                val ang = k * 0.5236f + time * 0.5f
                gfx.line.alpha = (a * 0.25f).toInt()
                c.drawLine(cx + cos(ang) * 110f, top + 150f + sin(ang) * 110f, cx + cos(ang) * 230f, top + 150f + sin(ang) * 230f, gfx.line)
            }
            gfx.drawBody(c, body, cx, top + 150f, 95f, time, save.lowGfx)
            gfx.text(c, Levels.bodyName(body), cx, top + 310f, 54f, Gfx.GREEN, alpha = a, maxW = 780f)
            gfx.text(c, L.t(L.REACHED), cx, top + 365f, 34f, Color.WHITE, alpha = a, maxW = 780f)
        } else {
            gfx.text(c, L.t(L.COMPLETE), cx, top + 200f, 110f, Gfx.GREEN, alpha = a, maxW = 780f)
            gfx.text(c, levelStr, cx, top + 290f, 44f, Gfx.DIM, alpha = a)
        }
        for (k in 0 until 3) {
            val appear = screenTime - 0.35f - k * 0.3f
            val kx = cx + (k - 1) * 150f
            val ky = top + 450f - if (k == 1) 25f else 0f
            if (k < crownsWon && appear > 0f) {
                val s = min(1f, appear / 0.2f)
                val pop = 1f + 0.35f * (1f - s)
                if (!save.lowGfx) gfx.glowA(c, gfx.starGlow, kx, ky, 120f, (255 * s).toInt())
                gfx.icon(c, Gfx.I_CROWN, kx, ky, 55f * pop, Gfx.GOLD, (255 * s).toInt())
            } else {
                gfx.icon(c, Gfx.I_CROWN, kx, ky, 55f, Gfx.PANEL2, a)
            }
        }
        if (levelTimeStr.isNotEmpty()) gfx.text(c, levelTimeStr, cx, top + 528f, 30f, if (levelTimeNew) Gfx.GOLD else Gfx.DIM, false, alpha = a, maxW = 800f)
        val ly = top + 585f
        crit(c, ly, true, L.t(L.CRIT_DONE), a)
        crit(c, ly + 62f, runRevives == 0, L.t(L.CRIT_NO_REVIVE), a)
        crit(c, ly + 124f, perfOk, perfStr, a)
        val tw = gfx.textWidth(earnedStr, 54f)
        gfx.starShape(c, cx - tw / 2f - 40f, top + 780f, 24f, time * 40f, Gfx.GOLD, a)
        gfx.text(c, earnedStr, cx + 15f, top + 799f, 54f, Gfx.GOLD, alpha = a)
        if (!firstClear) gfx.text(c, L.t(if (crownsNew > 0) L.NEW_CROWN else L.REWARD_ONCE), cx, top + 845f, 29f, Gfx.DIM, false, alpha = a, maxW = 780f)
        if (pendingDimCeleb > 0 && screenTime > 1.3f) {
            val d = pendingDimCeleb; pendingDimCeleb = -1
            celebrate(L.t(L.CELEB_DIM), L.f(L.DIMENSION, d + 1) + ": " + L.t(L.DIM_NAMES[d]), DIM_COL[d])
        }
        if (screenTime > 0.6f) {
            bNext.visible = runLevel < Levels.COUNT
            for (b in doneBtns) drawBtn(c, b)
        }
        if (runLevel >= Levels.COUNT) gfx.text(c, L.t(L.JOURNEY_DONE), cx, H * 0.64f, 40f, Gfx.ACCENT, alpha = a, maxW = 860f)
    }

    private val perkCache = HashMap<Pair<Int, Int>, String>()
    private var perkLang = -1
    private fun perkText(pk: Pair<Int, Int>): String {
        if (perkLang != L.cur) { perkCache.clear(); perkLang = L.cur }
        return perkCache.getOrPut(pk) {
            val v = if (pk.first == Skins.PK_COMBO) "0," + pk.second + " s" else pk.second.toString()
            "★ " + L.f(L.PERK_NAMES[pk.first], v)
        }
    }

    private fun crit(c: Canvas, y: Float, ok: Boolean, label: String, a: Int) {
        gfx.circle(c, 190f, y - 12f, 22f, if (ok) Gfx.GREEN else Gfx.PANEL2, a)
        if (ok) gfx.icon(c, Gfx.I_CHECK, 190f, y - 12f, 14f, Gfx.BG, a)
        gfx.text(c, label, 235f, y, 36f, if (ok) Color.WHITE else Gfx.DIM, false, Paint.Align.LEFT, a, maxW = 640f)
    }

    // ---------------------------------------------------------------- Level-Karte

    private fun drawMap(c: Canvas) {
        val cur = min(save.levelDone + 1, Levels.COUNT)
        for (i in 1 until Levels.COUNT) {
            val y1 = mapScreenY(mapU(i)); val y2 = mapScreenY(mapU(i + 1))
            if (max(y1, y2) < 150f || min(y1, y2) > H + 80f) continue
            val done = i < cur
            for (k in 1 until 7) {
                val f = k / 7f
                gfx.circle(c, mapX(i) + (mapX(i + 1) - mapX(i)) * f, y1 + (y2 - y1) * f,
                    if (done) 7f else 5f, if (done) Gfx.ACCENT else Gfx.DIM, if (done) 210 else 80)
            }
        }
        for (s in 0..(Levels.COUNT / 10)) {
            val by = mapScreenY(bodyU(s))
            if (by < -300f || by > H + 300f) continue
            val body = s + 1
            val r = if (s == 0) 120f else 100f
            gfx.drawBody(c, body, W / 2f, by, r, time, save.lowGfx)
            val reached = s == 0 || save.levelDone >= s * 10
            val name = Levels.bodyName(body)
            val tw = min(gfx.textWidth(name, 38f), 760f)
            gfx.glass(c, W / 2f - tw / 2f - 36f, by + r + 30f, W / 2f + tw / 2f + 36f, by + r + 100f, 35f)
            gfx.text(c, name, W / 2f, by + r + 79f, 38f, if (reached) Color.WHITE else Gfx.DIM, maxW = 760f)
            if (s >= 15 && s % 5 == 0 && s <= Levels.COUNT / 10 - 5) {
                // Übergang in die Spiegelwelt
                val dy = by - r - 150f
                val di = s / 5 - 2
                gfx.glass(c, 120f, dy - 70f, 880f, dy + 60f, 50f, border = DIM_COL[di])
                gfx.text(c, dimTitles[di], W / 2f, dy - 12f, 42f, DIM_COL[di], maxW = 720f)
                gfx.text(c, L.t(L.DIM_NAMES[di]), W / 2f, dy + 34f, 32f, Color.WHITE, false, maxW = 720f)
            }
        }
        for (i in 1..Levels.COUNT) {
            val ny = mapScreenY(mapU(i))
            if (ny < 120f || ny > H + 80f) continue
            val nx = mapX(i)
            val r = if (i % 10 == 0) 60f else 50f
            when {
                i <= save.levelDone -> {
                    gfx.circle(c, nx, ny, r, Gfx.VIOLET)
                    gfx.circle(c, nx - 4f, ny - 4f, r - 6f, Gfx.ACCENT)
                    gfx.text(c, levelNum[i], nx, ny + 14f, 40f, Color.WHITE)
                    val cr = save.crownsOf(i)
                    for (k in 0 until 3) gfx.icon(c, Gfx.I_CROWN, nx + (k - 1) * 30f, ny + r + 22f, 13f, if (k < cr) Gfx.GOLD else Gfx.PANEL2)
                }
                i == cur -> {
                    if (!save.lowGfx) gfx.glow(c, gfx.starGlow, nx, ny, 150f)
                    gfx.ring(c, nx, ny, r + 14f + sin(time * 4f) * 6f, Gfx.GOLD, 5f, 180)
                    gfx.circle(c, nx, ny, r, Gfx.ORANGE)
                    gfx.circle(c, nx - 4f, ny - 4f, r - 6f, Gfx.GOLD)
                    gfx.text(c, levelNum[i], nx, ny + 14f, 42f, Gfx.BG)
                }
                else -> {
                    gfx.circle(c, nx, ny, r, Gfx.PANEL, 230)
                    gfx.ring(c, nx, ny, r, Color.WHITE, 2f, 35)
                    gfx.text(c, levelNum[i], nx, ny + 2f, 34f, Gfx.DIM)
                    gfx.icon(c, Gfx.I_LOCK, nx, ny + 26f, 10f, Gfx.DIM)
                }
            }
        }
        gfx.roundRect(c, -10f, -10f, W + 10f, 205f, 0f, Gfx.BG, 235)
        drawBtn(c, bBack)
        gfx.text(c, L.t(L.JOURNEY), W / 2f, 132f, 54f, Color.WHITE, maxW = 440f)
        crownPill(c, W - 40f)
    }

    // ---------------------------------------------------------------- Shop

    private fun drawShop(c: Canvas) {
        dim(c, 150)
        bBuyRevive.visible = shopTab == 2
        bBuyShield.visible = shopTab == 2
        if (shopTab == 2) drawExtras(c)
        else if (shopTab == 3) drawUpgrades(c)
        else {
            c.save()
            c.clipRect(0f, gridTop - 20f, W, H)
            val n = shopCount()
            for (i in 0 until n) {
                val col = i % 3; val row = i / 3
                val x = 50f + col * (cardW + 24f)
                val y = gridTop + row * (cardH + 24f) - shopScroll
                if (y > H || y + cardH < gridTop - 20f) continue
                drawCard(c, i, x, y)
            }
            c.restore()
        }
        gfx.roundRect(c, -10f, -10f, W + 10f, gridTop - 20f, 0f, Gfx.BG, 245)
        drawBtn(c, bBack)
        gfx.text(c, L.t(L.SHOP), W / 2f, 132f, 54f, Color.WHITE, maxW = 440f)
        starPill(c, save.stars)
        gfx.glass(c, 50f, 215f, 950f, 307f, 46f)
        val tb = bTab[shopTab]
        val sh = tb.shader
        if (sh != null) gfx.gradRoundRect(c, tb.x + 6f, tb.y + 6f, tb.x + tb.w - 6f, tb.y + tb.h - 6f, 40f, sh)
        for (i in 0 until 4) gfx.text(c, bTab[i].label, bTab[i].x + 112f, 272f, 30f, if (i == shopTab) Color.WHITE else Gfx.DIM, maxW = 200f)
    }

    private fun drawCard(c: Canvas, i: Int, x: Float, y: Float) {
        val skinsTab = shopTab == 0
        val owned = if (skinsTab) save.ownsSkin(i) else save.ownsTrail(i)
        val selected = if (skinsTab) save.skin == i else save.trail == i
        val lv = if (skinsTab) Skins.skins[i].reqLevel else Skins.trails[i].reqLevel
        val cr = if (skinsTab) Skins.skins[i].reqCrowns else Skins.trails[i].reqCrowns
        val locked = !owned && !reqMet(lv, cr)
        gfx.glass(c, x, y, x + cardW, y + cardH, 36f)
        if (selected) gfx.strokeRoundRect(c, x, y, x + cardW, y + cardH, 36f, Gfx.GREEN, 5f)
        val cx = x + cardW / 2f
        val py = y + 130f
        if (skinsTab) {
            gfx.drawSkin(c, i, cx, py, 2.2f, time, save.lowGfx)
            gfx.text(c, Skins.skins[i].name, cx, y + 262f, 34f, Color.WHITE, maxW = cardW - 24f)
            val pk = Skins.PERKS[i]
            if (pk != null) {
                gfx.roundRect(c, x + 14f, y + 14f, x + cardW - 14f, y + 58f, 22f, Gfx.BG, 170)
                gfx.text(c, perkText(pk), cx, y + 46f, 22f, Gfx.ACCENT, false, maxW = cardW - 40f)
            }
        } else {
            for (k in 0 until 24) {
                prevX[k] = cx - 105f + k * (210f / 23f)
                prevY[k] = py + sin(k * 0.35f + time * 4f) * 28f
            }
            gfx.drawTrail(c, i, prevX, prevY, 0, 24, 24, gfx.skinColor(save.skin, time), time)
            gfx.drawSkin(c, save.skin, prevX[23], prevY[23], 1f, time, true)
            gfx.text(c, Skins.trails[i].name, cx, y + 262f, 34f, Color.WHITE, maxW = cardW - 24f)
        }
        if (locked) {
            gfx.roundRect(c, x + 3f, y + 3f, x + cardW - 3f, y + 215f, 34f, Gfx.BG, 150)
            gfx.circle(c, cx, py, 34f, Gfx.PANEL, 230)
            gfx.icon(c, Gfx.I_LOCK, cx, py, 18f, Gfx.DIM)
        }
        when {
            selected -> {
                gfx.icon(c, Gfx.I_CHECK, cx - 58f, y + 319f, 14f, Gfx.GREEN)
                gfx.text(c, L.t(L.ACTIVE), cx + 12f, y + 330f, 32f, Gfx.GREEN, maxW = 200f)
            }
            owned -> gfx.text(c, L.t(L.SELECT), cx, y + 330f, 32f, Gfx.DIM, false, maxW = cardW - 30f)
            locked -> gfx.text(c, if (skinsTab) skinReq[i] else trailReq[i], cx, y + 330f, 27f, Gfx.DIM, false, maxW = cardW - 24f)
            else -> {
                val pv = if (skinsTab) Skins.skins[i].price else Skins.trails[i].price
                if (pv == 0) gfx.text(c, L.t(L.FREE), cx, y + 330f, 32f, Gfx.GREEN, maxW = cardW - 30f)
                else {
                    val price = if (skinsTab) skinPrice[i] else trailPrice[i]
                    val tw = gfx.textWidth(price, 34f)
                    gfx.starShape(c, cx - tw / 2f - 20f, y + 318f, 15f, 0f, Gfx.GOLD)
                    gfx.text(c, price, cx + 12f, y + 330f, 34f, if (save.stars >= pv) Gfx.GOLD else Gfx.DIM)
                }
            }
        }
    }

    private fun drawUpgrades(c: Canvas) {
        val sy = gridTop + 5 * UPG_STEP
        gfx.gradRoundRect(c, 50f, sy, 950f, sy + 120f, 60f, bQuick.shader ?: return)
        gfx.icon(c, Gfx.I_TARGET, 130f, sy + 60f, 24f, Color.WHITE)
        gfx.text(c, L.t(L.SKILL_TREE), 520f, sy + 76f, 42f, Color.WHITE, maxW = 680f)
        for (i in 0 until 5) {
            val y = gridTop + i * UPG_STEP
            val lv = save.upg[i]
            val col = UPG_COL[i]
            gfx.glass(c, 50f, y, 950f, y + UPG_H, 40f, border = if (lv >= 3) Gfx.GOLD else Color.WHITE)
            gfx.circle(c, 140f, y + UPG_H / 2f, 58f, col)
            gfx.icon(c, UPG_ICON[i], 140f, y + UPG_H / 2f, 28f, Color.WHITE)
            gfx.text(c, L.t(L.UPG_NAMES[i]), 230f, y + 72f, 40f, Color.WHITE, align = Paint.Align.LEFT, maxW = 430f)
            gfx.text(c, L.t(L.UPG_DESC[i]), 230f, y + 122f, 28f, Gfx.DIM, false, Paint.Align.LEFT, maxW = 690f)
            for (k in 0 until 3) {
                val dx = 245f + k * 50f
                if (k < lv) gfx.circle(c, dx, y + 165f, 15f, col) else gfx.ring(c, dx, y + 165f, 15f, Gfx.DIM, 3f)
            }
            if (lv >= 3) gfx.text(c, L.t(L.MAX), 870f, y + 82f, 38f, Gfx.GOLD, maxW = 150f)
            else {
                val pr = upgPrice[i]
                val ok = save.stars >= UPG_PRICE[i][lv]
                val tw = gfx.textWidth(pr, 36f)
                gfx.starShape(c, 900f - tw - 26f, y + 70f, 16f, 0f, Gfx.GOLD)
                gfx.text(c, pr, 900f, y + 82f, 36f, if (ok) Gfx.GOLD else Gfx.DIM, align = Paint.Align.RIGHT)
            }
        }
    }

    private fun drawExtras(c: Canvas) {
        extraCard(c, gridTop, Gfx.I_PLUS, Gfx.GREEN, L.t(L.X_REVIVE),
            L.t(L.X_REVIVE_DESC), save.revives, Skins.REVIVE_MAX, Skins.REVIVE_PRICE, bBuyRevive)
        extraCard(c, gridTop + 560f, Gfx.I_SHIELD, Gfx.SHIELD, L.t(L.X_SHIELD),
            L.t(L.X_SHIELD_DESC), save.shieldStarts, Skins.SHIELD_MAX, Skins.SHIELD_PRICE, bBuyShield)
    }

    private fun extraCard(c: Canvas, y: Float, icon: Int, col: Int, title: String, desc: String,
                          have: Int, maxN: Int, price: Int, b: Btn) {
        val cx = W / 2f
        gfx.glass(c, 50f, y, 950f, y + 530f, 44f)
        if (!save.lowGfx) gfx.glow(c, if (icon == Gfx.I_SHIELD) gfx.shieldGlow else gfx.goalGlow, cx, y + 115f, 140f)
        gfx.circle(c, cx, y + 115f, 62f, col)
        gfx.icon(c, icon, cx, y + 115f, 32f, Color.WHITE)
        gfx.text(c, title, cx, y + 240f, 50f, Color.WHITE, maxW = 820f)
        gfx.text(c, desc, cx, y + 295f, 34f, Gfx.DIM, false, maxW = 820f)
        for (k in 0 until maxN) {
            val dx = cx + (k - (maxN - 1) / 2f) * 62f
            if (k < have) gfx.circle(c, dx, y + 345f, 19f, col) else gfx.ring(c, dx, y + 345f, 19f, Gfx.DIM, 3.5f)
        }
        if (b.y != y + 390f) place(b, cx - 250f, y + 390f, 500f, 115f)
        b.label = if (have >= maxN) L.t(L.FULL) else L.f(L.BUY_PRICE, price)
        b.visible = true
        drawBtn(c, b)
        if (have < maxN) {
            val tw = gfx.textWidth(b.label, b.h * 0.3f)
            gfx.starShape(c, cx + tw / 2f + 28f, b.y + b.h / 2f, 18f, 0f, Gfx.BG)
        }
    }

    // ---------------------------------------------------------------- Erfolge

    private fun drawAch(c: Canvas) {
        dim(c, 150)
        c.save()
        c.clipRect(0f, 205f, W, H)
        for (i in Achievements.list.indices) {
            val y = achTop + i * (achH + 20f) - achScroll
            if (y > H || y + achH < 205f) continue
            val a = Achievements.list[i]
            val done = Achievements.done(i, save)
            val claimed = Achievements.claimed(i, save)
            gfx.glass(c, 40f, y, 960f, y + achH, 36f, border = if (done && !claimed) Gfx.GOLD else Color.WHITE)
            gfx.circle(c, 125f, y + achH / 2f, 52f, if (done) Gfx.GOLD else Gfx.PANEL2)
            gfx.icon(c, Gfx.I_TROPHY, 125f, y + achH / 2f + 4f, 28f, if (done) Gfx.BG else Gfx.DIM)
            gfx.text(c, achTitleStr[i], 205f, y + 62f, 40f, Color.WHITE, align = Paint.Align.LEFT, maxW = 570f)
            gfx.text(c, achDescStr[i], 205f, y + 105f, 30f, Gfx.DIM, false, Paint.Align.LEFT, maxW = 570f)
            val v = min(Achievements.value(a, save), a.goal)
            val bw = 420f
            gfx.roundRect(c, 205f, y + 128f, 205f + bw, y + 144f, 8f, Gfx.PANEL2)
            gfx.roundRect(c, 205f, y + 128f, 205f + max(16f, bw * v / a.goal), y + 144f, 8f, if (done) Gfx.GOLD else Gfx.ACCENT)
            gfx.text(c, achProgStr[i], 645f, y + 144f, 26f, Gfx.DIM, false, Paint.Align.LEFT)
            when {
                claimed -> {
                    gfx.circle(c, 885f, y + achH / 2f, 34f, Gfx.GREEN)
                    gfx.icon(c, Gfx.I_CHECK, 885f, y + achH / 2f, 18f, Gfx.BG)
                }
                done -> {
                    gfx.roundRect(c, 790f, y + 45f, 940f, y + 130f, 42f, Gfx.GOLD)
                    gfx.text(c, "+" + achRewardStr[i], 865f, y + 102f, 36f, Gfx.BG)
                }
                else -> {
                    gfx.starShape(c, 925f - gfx.textWidth(achRewardStr[i], 32f) - 22f, y + 60f, 15f, 0f, Gfx.GOLD)
                    gfx.text(c, achRewardStr[i], 925f, y + 72f, 32f, Gfx.GOLD, align = Paint.Align.RIGHT)
                }
            }
        }
        c.restore()
        gfx.roundRect(c, -10f, -10f, W + 10f, 205f, 0f, Gfx.BG, 245)
        drawBtn(c, bBack)
        gfx.text(c, L.t(L.ACHIEVEMENTS), W / 2f, 132f, 54f, Color.WHITE, maxW = 440f)
        starPill(c, save.stars)
    }

    // ---------------------------------------------------------------- Einstellungen

    private val settingIcons = intArrayOf(Gfx.I_SOUND, Gfx.I_MUSIC, Gfx.I_VIBRATE, Gfx.I_SHAKE, Gfx.I_SPEED, Gfx.I_EYE, Gfx.I_GLOBE, Gfx.I_MUSIC, Gfx.I_PLUS)

    private fun drawSettings(c: Canvas) {
        header(c, L.t(L.OPTIONS))
        for (i in 0 until settingRows()) {
            val b = bRow[i]
            gfx.glass(c, b.x, b.y, b.x + b.w, b.y + b.h, 36f, if (b === pressed) 255 else 235)
            gfx.circle(c, b.x + 70f, b.y + b.h / 2f, 38f, Gfx.PANEL2)
            gfx.icon(c, settingIcons[i], b.x + 70f, b.y + b.h / 2f, 20f, Gfx.ACCENT)
            gfx.text(c, L.t(L.SETTINGS[i]), b.x + 130f, b.y + b.h / 2f + 14f, 40f, Color.WHITE, false, Paint.Align.LEFT, maxW = if (i == 8) 680f else if (i >= 5) 440f else 560f)
            if (i == 8) {
                gfx.line.color = Gfx.ACCENT; gfx.line.alpha = 255; gfx.line.strokeWidth = 7f
                val ax = b.x + b.w - 60f; val ay = b.y + b.h / 2f
                c.drawLine(ax - 12f, ay - 20f, ax + 8f, ay, gfx.line)
                c.drawLine(ax + 8f, ay, ax - 12f, ay + 20f, gfx.line)
            } else if (i >= 5) {
                val v = when (i) {
                    6 -> L.LANG_NAMES[L.cur]
                    7 -> L.t(L.MUSIC_TRACKS[save.musicTrack])
                    else -> L.t(when (save.gfx) { 0 -> L.GFX_HIGH; 1 -> L.GFX_MEDIUM; else -> L.GFX_LOW })
                }
                gfx.roundRect(c, b.x + b.w - 280f, b.y + 24f, b.x + b.w - 30f, b.y + b.h - 24f, 33f, Gfx.PANEL2)
                gfx.text(c, v, b.x + b.w - 155f, b.y + b.h / 2f + 12f, 34f, Gfx.ACCENT, maxW = 220f)
            } else {
                val on = when (i) { 0 -> save.sound; 1 -> save.music; 2 -> save.vibration; 3 -> save.shake; else -> save.showFps }
                toggle(c, b.x + b.w - 175f, b.y + b.h / 2f, on)
            }
        }
        for ((k, b) in arrayOf(bBgStyle, bLogSet).withIndex()) {
            gfx.glass(c, b.x, b.y, b.x + b.w, b.y + b.h, 36f, if (b === pressed) 255 else 235)
            gfx.circle(c, b.x + 70f, b.y + b.h / 2f, 34f, Gfx.PANEL2)
            gfx.icon(c, if (k == 0) Gfx.I_EYE else Gfx.I_LIST, b.x + 70f, b.y + b.h / 2f, 20f, Gfx.ACCENT)
            gfx.text(c, L.t(if (k == 0) L.BG_STYLE else L.UPDATES), b.x + 130f, b.y + b.h / 2f + 14f, 38f, Color.WHITE, false, Paint.Align.LEFT, maxW = 440f)
            if (k == 0) {
                gfx.roundRect(c, b.x + b.w - 280f, b.y + 20f, b.x + b.w - 30f, b.y + b.h - 20f, 30f, Gfx.PANEL2)
                gfx.text(c, L.t(L.BG_NAMES[save.bgStyle]), b.x + b.w - 155f, b.y + b.h / 2f + 12f, 32f, Gfx.ACCENT, maxW = 220f)
            }
        }
        if (bPcMode.visible) {
            val b = bPcMode
            gfx.glass(c, b.x, b.y, b.x + b.w, b.y + b.h, 36f, if (b === pressed) 255 else 235)
            gfx.circle(c, b.x + 70f, b.y + b.h / 2f, 34f, Gfx.PANEL2)
            gfx.icon(c, Gfx.I_TARGET, b.x + 70f, b.y + b.h / 2f, 20f, Gfx.ACCENT)
            gfx.text(c, L.t(L.PC_MODE), b.x + 130f, b.y + b.h / 2f + 14f, 38f, Color.WHITE, false, Paint.Align.LEFT, maxW = 540f)
            toggle(c, b.x + b.w - 175f, b.y + b.h / 2f, save.pcMode)
        }
        drawBtn(c, bReset)
        gfx.text(c, L.t(L.GFX_HINT), W / 2f, bReset.y + bReset.h + 60f, 27f, Gfx.DIM, false, maxW = 900f)
        gfx.text(c, "Orbit v$VERSION_NAME · Engelcode", W / 2f, H - 30f, 26f, Gfx.DIM, false, alpha = 150)
    }

    private fun toggle(c: Canvas, x: Float, cy: Float, on: Boolean) {
        gfx.roundRect(c, x, cy - 36f, x + 140f, cy + 36f, 36f, if (on) Gfx.ACCENT else Gfx.PANEL2)
        gfx.circle(c, if (on) x + 104f else x + 36f, cy, 28f, Color.WHITE)
    }

    // ---------------------------------------------------------------- Statistik

    private fun drawStats(c: Canvas) {
        header(c, L.t(L.STATS))
        val n = min(statLabels.size, statValues.size)
        val step = min(108f, (H - 260f) / n)
        val k = step / 108f
        for (i in 0 until n) {
            val y = 235f + i * step
            gfx.glass(c, 40f, y, 960f, y + 92f * k, 30f * k)
            gfx.text(c, statLabels[i], 80f, y + 60f * k, 36f * k, Gfx.DIM, false, Paint.Align.LEFT, maxW = 560f)
            gfx.text(c, statValues[i], 920f, y + 62f * k, 42f * k, Color.WHITE, align = Paint.Align.RIGHT)
        }
    }

    // ---------------------------------------------------------------- Missionen

    private val missionIcons = intArrayOf(-1, Gfx.I_CHECK, Gfx.I_TARGET, Gfx.I_CROWN, Gfx.I_INFINITY, Gfx.I_SHIELD, Gfx.I_WHEEL)

    private fun drawMissions(c: Canvas) {
        header(c, L.t(L.MISSIONS))
        starPill(c, save.stars)
        var allDone = true
        for (k in 0 until 3) {
            val top = 260f + k * 300f
            val g = Missions.goal[k]
            val p = save.missionProg[k]
            val done = p >= g
            val claimed = save.missionClaimed and (1 shl k) != 0
            if (!claimed) allDone = false
            gfx.glass(c, 40f, top, 960f, top + 270f, 40f, border = if (done && !claimed) Gfx.GOLD else Color.WHITE)
            gfx.circle(c, 135f, top + 105f, 58f, if (done) Gfx.GOLD else Gfx.PANEL2)
            val ic = missionIcons[Missions.type[k]]
            if (ic < 0) gfx.starShape(c, 135f, top + 105f, 30f, 0f, if (done) Gfx.BG else Gfx.GOLD)
            else gfx.icon(c, ic, 135f, top + 105f, 28f, if (done) Gfx.BG else Color.WHITE)
            gfx.text(c, missionDescStr[k], 225f, top + 95f, 40f, Color.WHITE, align = Paint.Align.LEFT, maxW = 700f)
            val bw = 470f
            gfx.roundRect(c, 225f, top + 135f, 225f + bw, top + 155f, 10f, Gfx.PANEL2)
            gfx.roundRect(c, 225f, top + 135f, 225f + max(20f, bw * p / g), top + 155f, 10f, if (done) Gfx.GOLD else Gfx.ACCENT)
            gfx.text(c, missionProgStr[k], 715f, top + 155f, 30f, Gfx.DIM, false, Paint.Align.LEFT)
            when {
                claimed -> {
                    gfx.circle(c, 500f, top + 218f, 30f, Gfx.GREEN)
                    gfx.icon(c, Gfx.I_CHECK, 500f, top + 218f, 16f, Gfx.BG)
                }
                done -> {
                    gfx.roundRect(c, 300f, top + 180f, 700f, top + 252f, 36f, Gfx.GOLD)
                    gfx.text(c, L.t(L.CLAIM) + "  +" + Missions.REWARD[k], 500f, top + 228f, 34f, Gfx.BG, maxW = 360f)
                }
                else -> {
                    gfx.starShape(c, 470f, top + 214f, 16f, 0f, Gfx.GOLD)
                    gfx.text(c, "+" + Missions.REWARD[k], 500f, top + 228f, 34f, Gfx.GOLD, align = Paint.Align.LEFT)
                }
            }
        }
        // Zeit bis zu neuen Missionen
        val now = Platform.now()
        val off = Platform.tzOffset(now)
        val minsLeft = (((today() + 1) * 86_400_000L - (now + off)) / 60000L).toInt()
        if (minsLeft != missionTimerMin) {
            missionTimerMin = minsLeft
            missionTimerStr = L.f(L.MISSION_NEW_IN, minsLeft / 60, minsLeft % 60)
        }
        val y = 260f + 3 * 300f + 40f
        if (allDone) gfx.text(c, L.t(L.MISSION_DONE_ALL), W / 2f, y, 36f, Gfx.GREEN, maxW = 880f)
        gfx.text(c, missionTimerStr, W / 2f, y + 60f, 32f, Gfx.DIM, false, maxW = 880f)
    }

    // ---------------------------------------------------------------- Glücksrad

    private fun drawWheel(c: Canvas) {
        header(c, L.t(L.WHEEL))
        starPill(c, save.stars)
        val cx = W / 2f
        val cy = wheelCY()
        val r = 360f
        if (!save.lowGfx) gfx.glowA(c, gfx.planetGlow[2], cx, cy, r * 1.6f, 200)
        gfx.circle(c, cx, cy, r + 26f, Gfx.PANEL)
        gfx.rect.set(cx - r, cy - r, cx + r, cy + r)
        for (i in 0 until 8) {
            gfx.fill.color = WHEEL_COL[i]; gfx.fill.alpha = 255
            c.drawArc(gfx.rect, wheelAngle + i * 45f - 90f - 22.5f, 45f, true, gfx.fill)
        }
        gfx.circle(c, cx, cy, r, Color.BLACK, 40)
        for (i in 0 until 8) {
            c.save()
            c.translate(cx, cy)
            c.rotate(wheelAngle + i * 45f)
            when (WHEEL_KIND[i]) {
                0 -> {
                    gfx.text(c, wheelLabel[i], 0f, -r * 0.62f, 64f, Color.WHITE)
                    gfx.starShape(c, 0f, -r * 0.42f, 22f, 0f, Color.WHITE)
                }
                1 -> gfx.icon(c, Gfx.I_PLUS, 0f, -r * 0.6f, 40f, Color.WHITE)
                else -> gfx.icon(c, Gfx.I_SHIELD, 0f, -r * 0.6f, 42f, Color.WHITE)
            }
            c.restore()
        }
        // Lichter am Rand
        for (k in 0 until 24) {
            val a = k * 0.2618f
            val on = ((time * 6f).toInt() + k) % 2 == 0
            gfx.circle(c, cx + cos(a) * (r + 13f), cy + sin(a) * (r + 13f), 7f, if (on) Gfx.GOLD else Color.WHITE, if (on) 255 else 90)
        }
        gfx.circle(c, cx, cy, 70f, Gfx.PANEL)
        gfx.ring(c, cx, cy, 70f, Gfx.GOLD, 6f)
        gfx.starShape(c, cx, cy, 34f, time * 30f, Gfx.GOLD)
        // Zeiger oben
        c.save()
        c.translate(cx, cy - r - 40f)
        gfx.fill.color = Color.WHITE; gfx.fill.alpha = 255
        c.drawPath(pointerPath, gfx.fill)
        c.restore()

        bSpin.label = if (freeSpin()) L.t(L.FREE_SPIN) else L.f(L.SPIN_PRICE, SPIN_PRICE)
        bSpin.visible = !spinning
        if (!spinning) {
            drawBtn(c, bSpin)
            if (!freeSpin()) {
                val tw = gfx.textWidth(bSpin.label, bSpin.h * 0.3f)
                gfx.starShape(c, cx + tw / 2f + 28f, bSpin.y + bSpin.h / 2f, 18f, 0f, Gfx.BG)
            }
        }
        gfx.text(c, L.t(if (freeSpin()) L.SPIN_FREE_HINT else L.SPIN_NEXT_HINT), cx, bSpin.y + bSpin.h + 70f, 32f, Gfx.DIM, false, maxW = 880f)
    }

    // ---------------------------------------------------------------- Dialog & Toast

    private fun drawDialog(c: Canvas) {
        dim(c, 190)
        gfx.glass(c, 70f, dlgTop, 930f, dlgTop + dlgH, 48f, border = Gfx.ACCENT)
        gfx.text(c, dlgTitle, W / 2f, dlgTop + 110f, 52f, Color.WHITE, maxW = 780f)
        val news = dialog == D_NEWS
        for (i in dlgLines.indices) {
            val ly = dlgTop + 190f + i * 62f
            if (news) gfx.text(c, dlgLines[i], 120f, ly, 35f, Color.WHITE, false, Paint.Align.LEFT, maxW = 770f)
            else gfx.text(c, dlgLines[i], W / 2f, ly, 42f,
                if (i == dlgLines.size - 1 && dialog == D_DAILY) Gfx.GOLD else Color.WHITE, dialog == D_DAILY, maxW = 780f)
        }
        if (dialog == D_DAILY) drawDailyTiles(c)
        drawBtn(c, bDlgA)
        if (dlgTwo) drawBtn(c, bDlgB)
    }

    private fun drawDailyTiles(c: Canvas) {
        val cur = (pendingStreak - 1) % 7
        val top = dlgTop + 228f
        for (d in 0 until 7) {
            val x = 105f + d * 113f
            val big = d == 6
            val col = when { d < cur -> Gfx.GREEN; d == cur -> Gfx.GOLD; else -> Color.WHITE }
            gfx.glass(c, x, top, x + 103f, top + 150f, 22f, if (d == cur) 255 else 170, border = col)
            gfx.text(c, levelNum[d + 1], x + 51f, top + 36f, 26f, if (d <= cur) col else Gfx.DIM)
            if (d < cur) gfx.icon(c, Gfx.I_CHECK, x + 51f, top + 80f, 18f, Gfx.GREEN)
            else if (big) gfx.icon(c, Gfx.I_CHEST, x + 51f, top + 80f, 20f, if (d == cur) Gfx.GOLD else Gfx.DIM)
            else gfx.starShape(c, x + 51f, top + 80f, 16f, 0f, if (d == cur) Gfx.GOLD else Gfx.DIM)
            gfx.text(c, dailyStr[d], x + 51f, top + 132f, 24f, if (d == cur) Gfx.GOLD else Gfx.DIM, maxW = 95f)
        }
    }

    private fun drawToast(c: Canvas) {
        val a = (min(1f, toastT / 0.4f) * 255f).toInt()
        val tw = min(gfx.textWidth(toast, 38f, false), 860f) + 90f
        val y = H * 0.84f
        gfx.glass(c, W / 2f - tw / 2f, y - 62f, W / 2f + tw / 2f, y + 32f, 47f, a)
        gfx.text(c, toast, W / 2f, y, 38f, Color.WHITE, false, alpha = a, maxW = 860f)
    }
}
