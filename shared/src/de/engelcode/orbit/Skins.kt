package de.engelcode.orbit

/** Alle Spieler-Skins, Spuren und Extras aus dem Shop. */
object Skins {

    // Skin-Stile
    const val PLAIN = 0
    const val PULSE = 1
    const val RING = 2
    const val DIAMOND = 3
    const val STAR = 4
    const val RAINBOW = 5
    const val HOLE = 6
    const val HEART = 7
    const val HEX = 8
    const val ATOM = 9
    const val SAUCER = 10
    const val TWIN = 11
    const val EYE = 12
    const val GALAXY = 13
    const val CROWN = 14
    const val MOON = 15
    const val FIREBALL = 16
    const val SNOWFLAKE = 17
    const val ROCKET = 18
    const val CUBE = 19
    const val SATELLITE = 20
    const val PULSAR = 21
    const val BIGBANG = 22
    const val PRISM = 23
    const val MIRROR = 24
    const val FLOWER = 25
    const val DONUT = 26
    const val SHURIKEN = 27
    const val CLOCK = 28
    const val BEE = 29
    const val GHOST = 30
    const val ORB = 31
    const val VOID = 32
    const val PUMPKIN = 33
    const val DROP = 34
    const val ELECTRIC = 35
    const val YINYANG = 36
    const val ROBOT = 37
    const val BUTTERFLY = 38
    const val RINGPLANET = 39
    const val EMBER = 40
    const val EARTH = 41
    const val SPIRAL = 42
    const val HEXAGRAM = 43
    const val MOONS = 44
    const val SUNBURST = 45
    const val TIDE = 46
    const val PORTAL = 47
    const val INFINITY = 48

    // Spur-Stile
    const val T_LINE = 0
    const val T_FIRE = 1
    const val T_SPARK = 2
    const val T_RAINBOW = 3
    const val T_GOLD = 4
    const val T_GHOST = 5
    const val T_ZIGZAG = 6
    const val T_BUBBLES = 7
    const val T_DOUBLE = 8
    const val T_STARDUST = 9
    const val T_MATRIX = 10
    const val T_HEARTS = 11
    const val T_COMET = 12
    const val T_PIXEL = 13
    const val T_GALAXY = 14
    const val T_WAVES = 15
    const val T_CONFETTI = 16
    const val T_SHADOW = 17
    const val T_LASER = 18
    const val T_ICE = 19
    const val T_DOTS = 20
    const val T_EMBERS = 21
    const val T_AURORA = 22
    const val T_HELIX = 23
    const val T_DIAMONDS = 24
    const val T_RINGS = 25
    const val T_DASH = 26
    const val T_TWISTER = 27
    const val T_ORBS = 28
    const val T_WAVE = 29
    const val T_CHECKER = 30
    const val T_SPARKLE = 31
    const val T_RIBBON = 32

    /**
     * reqLevel / reqCrowns: muss zusätzlich zum Preis erreicht sein.
     */
    class Skin(
        private val names: Array<String>, val price: Int, val color: Int, val glow: Int, val style: Int,
        val color2: Int = color, val reqLevel: Int = 0, val reqCrowns: Int = 0
    ) {
        val name: String get() = names[L.cur]
    }

    class Trail(
        private val names: Array<String>, val price: Int, val color: Int, val style: Int,
        val reqLevel: Int = 0, val reqCrowns: Int = 0
    ) {
        val name: String get() = names[L.cur]
    }

    private fun n(de: String, en: String, ru: String) = arrayOf(de, en, ru)

    private fun c(v: Long) = v.toInt()

    // Fähigkeiten von Skins
    const val PK_NONE = 0
    const val PK_CAPTURE = 1   // +% Fangzone
    const val PK_MAGNET = 2    // +s Magnet
    const val PK_REDIRECT = 3  // +n Umlenkungen
    const val PK_STARS = 4     // +% Sterne
    const val PK_SHIELD = 5    // % Chance auf Schild beim Start
    const val PK_AIM = 6       // +% Zielhilfe
    const val PK_COMBO = 7     // Combo-Zeitfenster +0,1 s je Stufe

    /** Skin-Index -> (Fähigkeit, Wert) */
    val PERKS: Map<Int, Pair<Int, Int>> = mapOf(
        3 to (PK_AIM to 20), 5 to (PK_CAPTURE to 4), 8 to (PK_MAGNET to 2), 10 to (PK_STARS to 5),
        12 to (PK_REDIRECT to 1), 15 to (PK_COMBO to 2), 18 to (PK_SHIELD to 15), 20 to (PK_CAPTURE to 6),
        23 to (PK_STARS to 8), 25 to (PK_MAGNET to 3), 28 to (PK_COMBO to 3), 30 to (PK_SHIELD to 20),
        33 to (PK_REDIRECT to 1), 36 to (PK_STARS to 10), 40 to (PK_CAPTURE to 8), 44 to (PK_AIM to 40),
        48 to (PK_SHIELD to 25), 52 to (PK_STARS to 12), 56 to (PK_COMBO to 4), 59 to (PK_REDIRECT to 2),
        63 to (PK_CAPTURE to 10), 67 to (PK_STARS to 15), 70 to (PK_SHIELD to 30), 74 to (PK_REDIRECT to 2),
        75 to (PK_STARS to 20), 76 to (PK_COMBO to 3), 77 to (PK_CAPTURE to 7), 78 to (PK_MAGNET to 4),
        79 to (PK_SHIELD to 25), 80 to (PK_STARS to 12), 81 to (PK_REDIRECT to 1), 82 to (PK_AIM to 50),
        83 to (PK_COMBO to 5), 84 to (PK_CAPTURE to 12), 85 to (PK_STARS to 25),
        86 to (PK_MAGNET to 3), 88 to (PK_AIM to 30), 89 to (PK_SHIELD to 20), 91 to (PK_STARS to 15),
        93 to (PK_COMBO to 4), 94 to (PK_CAPTURE to 10), 95 to (PK_REDIRECT to 2),
        97 to (PK_MAGNET to 3), 98 to (PK_REDIRECT to 1), 100 to (PK_STARS to 20), 101 to (PK_COMBO to 5),
        103 to (PK_CAPTURE to 8), 104 to (PK_AIM to 25), 105 to (PK_SHIELD to 25)
    )

    val skins = arrayOf(
        Skin(n("Komet", "Comet", "Комета"), 0, c(0xFFE8FBFF), c(0xFF7FE7FF), PLAIN),
        Skin(n("Sonne", "Sun", "Солнце"), 120, c(0xFFFFD166), c(0xFFFFB703), PULSE),
        Skin(n("Rubin", "Ruby", "Рубин"), 250, c(0xFFFF4D6D), c(0xFFFF4D6D), DIAMOND),
        Skin(n("Smaragd", "Emerald", "Изумруд"), 250, c(0xFF2EE59D), c(0xFF2EE59D), DIAMOND),
        Skin(n("Saphir", "Sapphire", "Сапфир"), 300, c(0xFF4C8DFF), c(0xFF4C8DFF), DIAMOND),
        Skin(n("Saturn", "Saturn", "Сатурн"), 400, c(0xFFF4A261), c(0xFFF4A261), RING, c(0xFFFFE5B4), reqLevel = 10),
        Skin(n("Neon", "Neon", "Неон"), 500, c(0xFFF15BB5), c(0xFFF15BB5), STAR),
        Skin(n("Herz", "Heart", "Сердце"), 600, c(0xFFFF5C8A), c(0xFFFF5C8A), HEART),
        Skin(n("Eiskristall", "Ice crystal", "Ледяной кристалл"), 700, c(0xFFBDE8FF), c(0xFF7FD8FF), HEX, reqLevel = 15),
        Skin(n("Atom", "Atom", "Атом"), 900, c(0xFF7FE7FF), c(0xFF4CC9F0), ATOM, c(0xFFB388FF), reqLevel = 20),
        Skin(n("Ufo", "UFO", "НЛО"), 1100, c(0xFFB0BEC5), c(0xFF9BE564), SAUCER, c(0xFF9BE564), reqCrowns = 30),
        Skin(n("Zwilling", "Twins", "Близнецы"), 1300, c(0xFFFFD166), c(0xFFFFD166), TWIN, c(0xFF4CC9F0), reqLevel = 30),
        Skin(n("Plasma", "Plasma", "Плазма"), 1500, c(0xFFB388FF), c(0xFF9B5DE5), PULSE, reqLevel = 35),
        Skin(n("Lava", "Lava", "Лава"), 1700, c(0xFFFF7A00), c(0xFFFF3D00), HEX, reqLevel = 40),
        Skin(n("Auge", "Eye", "Глаз"), 1900, c(0xFFFFFFFF), c(0xFF2EC4B6), EYE, c(0xFF2EC4B6), reqCrowns = 60),
        Skin(n("Regenbogen", "Rainbow", "Радуга"), 2300, c(0xFFFFFFFF), c(0xFFFFFFFF), RAINBOW, reqLevel = 50),
        Skin(n("Schw. Loch", "Black hole", "Чёрная дыра"), 2800, c(0xFF9B5DE5), c(0xFF7B2CBF), HOLE, reqLevel = 60),
        Skin(n("Neutronen", "Neutron", "Нейтрон"), 3200, c(0xFFE0F7FF), c(0xFF00E5FF), ATOM, c(0xFF00E5FF), reqCrowns = 120),
        Skin(n("Galaxie", "Galaxy", "Галактика"), 3600, c(0xFFB388FF), c(0xFF7B2CBF), GALAXY, c(0xFF4CC9F0), reqLevel = 70),
        Skin(n("Phönix", "Phoenix", "Феникс"), 4200, c(0xFFFF7A00), c(0xFFFFB703), STAR, reqLevel = 80),
        Skin(n("Diamant", "Diamond", "Алмаз"), 4800, c(0xFFFFFFFF), c(0xFFBDE8FF), HEX, reqCrowns = 180),
        Skin(n("Goldstern", "Gold star", "Золотая звезда"), 5500, c(0xFFFFD700), c(0xFFFFC300), STAR, reqLevel = 90),
        Skin(n("Kronjuwel", "Crown jewel", "Корона"), 0, c(0xFFFFD166), c(0xFFFFB703), CROWN, reqCrowns = 270),
        Skin(n("Andromeda", "Andromeda", "Андромеда"), 0, c(0xFFF15BB5), c(0xFF9B5DE5), GALAXY, c(0xFFFFD166), reqLevel = 100),
        Skin(n("Mondsichel", "Crescent", "Полумесяц"), 2000, c(0xFFFFF3C4), c(0xFFFFE08A), MOON, reqLevel = 55),
        Skin(n("Feuerball", "Fireball", "Огненный шар"), 2500, c(0xFFFF7A00), c(0xFFFF3D00), FIREBALL, c(0xFFFFD166), reqLevel = 65),
        Skin(n("Schneeflocke", "Snowflake", "Снежинка"), 3000, c(0xFFE0F7FF), c(0xFF7FD8FF), SNOWFLAKE, reqCrowns = 150),
        Skin(n("Rakete", "Rocket", "Ракета"), 3500, c(0xFFECEFF1), c(0xFFFF7A00), ROCKET, c(0xFFFF4D6D), reqLevel = 85),
        Skin(n("Würfel", "Cube", "Куб"), 4000, c(0xFF4CC9F0), c(0xFF7B61FF), CUBE, c(0xFFB388FF), reqCrowns = 210),
        Skin(n("Satellit", "Satellite", "Спутник"), 5000, c(0xFFCFD8DC), c(0xFF4C8DFF), SATELLITE, c(0xFF4C8DFF), reqLevel = 110),
        Skin(n("Pulsar", "Pulsar", "Пульсар"), 6500, c(0xFFFFFFFF), c(0xFF7FE7FF), PULSAR, c(0xFF7FE7FF), reqLevel = 120),
        Skin(n("Urknall", "Big Bang", "Большой взрыв"), 0, c(0xFFFFFFFF), c(0xFFFFD166), BIGBANG, reqLevel = 150),
        Skin(n("Prisma", "Prism", "Призма"), 7500, c(0xFFFFFFFF), c(0xFFF15BB5), PRISM, c(0xFF4CC9F0), reqLevel = 170),
        Skin(n("Spiegel", "Mirror", "Зеркало"), 0, c(0xFFE0F7FF), c(0xFF9BE564), MIRROR, c(0xFF7B61FF), reqLevel = 200),
        Skin(n("Blume", "Flower", "Цветок"), 800, c(0xFFFF8FB1), c(0xFFFF5C8A), FLOWER, c(0xFFFFD166)),
        Skin(n("Donut", "Donut", "Пончик"), 1000, c(0xFFFF8FB1), c(0xFFFFB3C7), DONUT),
        Skin(n("Biene", "Bee", "Пчела"), 1200, c(0xFFFFD166), c(0xFFFFB703), BEE, reqLevel = 25),
        Skin(n("Shuriken", "Shuriken", "Сюрикен"), 1600, c(0xFFCFD8DC), c(0xFF4CC9F0), SHURIKEN, reqLevel = 45),
        Skin(n("Uhr", "Clock", "Часы"), 2400, c(0xFFFFF3C4), c(0xFFFFD166), CLOCK, c(0xFFFFB703), reqCrowns = 100),
        Skin(n("Geist", "Ghost", "Призрак"), 3000, c(0xFFE8FBFF), c(0xFF7FE7FF), GHOST, reqLevel = 140),
        Skin(n("Kristallkugel", "Crystal ball", "Хрустальный шар"), 6000, c(0xFFB388FF), c(0xFF7FE7FF), ORB, c(0xFF4CC9F0), reqCrowns = 300),
        Skin(n("Leere", "Void", "Пустота"), 0, c(0xFF05070D), c(0xFF2EE5C8), VOID, c(0xFF2EE5C8), reqLevel = 250),
        Skin(n("Kürbis", "Pumpkin", "Тыква"), 900, c(0xFFFF8C1A), c(0xFFFF7A00), PUMPKIN, c(0xFF2EE59D)),
        Skin(n("Tropfen", "Drop", "Капля"), 1100, c(0xFF4CC9F0), c(0xFF4C8DFF), DROP),
        Skin(n("Yin-Yang", "Yin-yang", "Инь-ян"), 1800, c(0xFFFFFFFF), c(0xFFB0BEC5), YINYANG, c(0xFF101418), reqLevel = 55),
        Skin(n("Roboter", "Robot", "Робот"), 2600, c(0xFFB0BEC5), c(0xFF4CC9F0), ROBOT, c(0xFF4CC9F0), reqCrowns = 120),
        Skin(n("Blitzkugel", "Ball lightning", "Шаровая молния"), 3400, c(0xFFB388FF), c(0xFF7FE7FF), ELECTRIC, c(0xFFFFFFFF), reqLevel = 160),
        Skin(n("Schmetterling", "Butterfly", "Бабочка"), 4400, c(0xFFF15BB5), c(0xFFF15BB5), BUTTERFLY, c(0xFF4CC9F0), reqLevel = 180),
        Skin(n("Ringplanet", "Ring planet", "Кольцевая планета"), 6800, c(0xFF7B61FF), c(0xFF7B61FF), RINGPLANET, reqCrowns = 360),
        Skin(n("Glut", "Ember", "Уголёк"), 0, c(0xFFFF7A00), c(0xFFFF3D00), EMBER, c(0xFFFFD166), reqLevel = 300),
        Skin(n("Eiskristall", "Ice crystal", "Ледяной кристалл"), 3800, c(0xFFBDE8FF), c(0xFF8FD3FF), SNOWFLAKE, reqLevel = 305),
        Skin(n("Gletscher", "Glacier", "Ледник"), 4200, c(0xFFE0F7FF), c(0xFF4CC9F0), DIAMOND, reqLevel = 315),
        Skin(n("Polarstern", "Pole star", "Полярная звезда"), 5200, c(0xFF2EE59D), c(0xFF7B61FF), STAR, reqLevel = 330),
        Skin(n("Eisring", "Ice ring", "Ледяное кольцо"), 6500, c(0xFF8FD3FF), c(0xFF8FD3FF), RINGPLANET, reqCrowns = 450),
        Skin(n("Frostkrone", "Frost crown", "Морозная корона"), 0, c(0xFFE0F7FF), c(0xFFBDE8FF), CROWN, c(0xFF8FD3FF), reqLevel = 350),
        Skin(n("Hyperwürfel", "Hypercube", "Гиперкуб"), 5600, c(0xFFE040FB), c(0xFF00E5FF), CUBE, c(0xFF00E5FF), reqLevel = 355),
        Skin(n("Quant", "Quantum", "Квант"), 6200, c(0xFF00E5FF), c(0xFFE040FB), ATOM, c(0xFFE040FB), reqLevel = 365),
        Skin(n("Tachyon", "Tachyon", "Тахион"), 7400, c(0xFFE040FB), c(0xFFE040FB), ELECTRIC, c(0xFF00E5FF), reqLevel = 380),
        Skin(n("Neon-Prisma", "Neon prism", "Неоновая призма"), 8500, c(0xFF76FF03), c(0xFF76FF03), PRISM, reqCrowns = 600),
        Skin(n("Unendlichkeit", "Infinity", "Бесконечность"), 0, c(0xFFFFFFFF), c(0xFFE040FB), GALAXY, c(0xFF00E5FF), reqLevel = 400),
        Skin(n("Pulsschlag", "Heartbeat", "Пульс"), 4500, c(0xFF64FFDA), c(0xFF1DE9B6), ATOM, c(0xFFFFFFFF), reqLevel = 405),
        Skin(n("Neutron", "Neutron", "Нейтрон"), 5000, c(0xFFB2EBF2), c(0xFF00B8D4), DIAMOND, reqLevel = 415),
        Skin(n("Magnetar", "Magnetar", "Магнетар"), 5800, c(0xFF00E5FF), c(0xFF64FFDA), ELECTRIC, c(0xFF64FFDA), reqLevel = 425),
        Skin(n("Doppelsonne", "Twin sun", "Двойное солнце"), 6400, c(0xFFFFF59D), c(0xFF64FFDA), STAR, reqLevel = 435),
        Skin(n("Sternentor", "Star gate", "Звёздные врата"), 7000, c(0xFF64FFDA), c(0xFF64FFDA), RINGPLANET, reqLevel = 445),
        Skin(n("Pulsar-Krone", "Pulsar crown", "Корона пульсара"), 0, c(0xFF1DE9B6), c(0xFF64FFDA), CROWN, c(0xFFFFFFFF), reqLevel = 450),
        Skin(n("Ereignis", "Event", "Событие"), 6000, c(0xFFFF6E40), c(0xFFFF1744), EMBER, c(0xFFFFD166), reqLevel = 455),
        Skin(n("Singularität", "Singularity", "Сингулярность"), 7200, c(0xFF7C4DFF), c(0xFF311B92), GALAXY, c(0xFFFF1744), reqLevel = 465),
        Skin(n("Dunkelstern", "Dark star", "Тёмная звезда"), 8000, c(0xFFD500F9), c(0xFF1A0033), STAR, reqLevel = 475),
        Skin(n("Abgrund", "Abyss", "Бездна"), 9000, c(0xFF311B92), c(0xFFFF1744), CUBE, c(0xFFFF1744), reqLevel = 485),
        Skin(n("Omega", "Omega", "Омега"), 0, c(0xFFFFD54F), c(0xFFFF1744), PRISM, reqLevel = 500),
        Skin(n("Blutrubin", "Blood ruby", "Кровавый рубин"), 2200, c(0xFFE53935), c(0xFFB71C1C), DIAMOND, reqLevel = 60),
        Skin(n("Waldsmaragd", "Forest emerald", "Лесной изумруд"), 2600, c(0xFF2E7D32), c(0xFF66BB6A), DIAMOND, reqLevel = 90),
        Skin(n("Tiefsaphir", "Deep sapphire", "Глубокий сапфир"), 3000, c(0xFF1565C0), c(0xFF64B5F6), DIAMOND, reqLevel = 120),
        Skin(n("Goldkrone", "Gold crown", "Золотая корона"), 12000, c(0xFFFFD54F), c(0xFFFFB300), CROWN, c(0xFFFFFFFF), reqCrowns = 900),
        Skin(n("Legende", "Legend", "Легенда"), 15000, c(0xFFFFFFFF), c(0xFFFFD54F), GALAXY, c(0xFFFF1744), reqCrowns = 1200),
        Skin(n("Sprinter", "Sprinter", "Спринтер"), 1800, c(0xFF00E676), c(0xFF00C853), ELECTRIC, c(0xFFFFFFFF), reqLevel = 25),
        Skin(n("Fänger", "Catcher", "Ловец"), 2400, c(0xFF29B6F6), c(0xFF0288D1), RINGPLANET, reqLevel = 40),
        Skin(n("Magnetkern", "Magnet core", "Магнитное ядро"), 2800, c(0xFFFF5252), c(0xFF448AFF), ATOM, c(0xFF448AFF), reqLevel = 55),
        Skin(n("Schildwächter", "Shield guard", "Страж щита"), 3400, c(0xFF7C4DFF), c(0xFFB388FF), DIAMOND, reqLevel = 70),
        Skin(n("Glücksstern", "Lucky star", "Счастливая звезда"), 4200, c(0xFFFFD740), c(0xFFFFAB00), STAR, reqLevel = 85),
        Skin(n("Lenker", "Steerer", "Рулевой"), 4800, c(0xFF18FFFF), c(0xFF00B8D4), CUBE, c(0xFFFFFFFF), reqLevel = 100),
        Skin(n("Adlerauge", "Eagle eye", "Орлиный глаз"), 5200, c(0xFFFFAB40), c(0xFFFF6D00), PRISM, reqLevel = 120),
        Skin(n("Turbo", "Turbo", "Турбо"), 6500, c(0xFFFF1744), c(0xFFFFEA00), EMBER, c(0xFFFFEA00), reqLevel = 150),
        Skin(n("Riesenfang", "Giant catch", "Большой улов"), 8000, c(0xFF64FFDA), c(0xFF1DE9B6), GALAXY, c(0xFF00B8D4), reqCrowns = 500),
        Skin(n("Sternenkönig", "Star king", "Звёздный король"), 11000, c(0xFFFFD54F), c(0xFFFFFFFF), CROWN, c(0xFFFFD54F), reqCrowns = 800),
        Skin(n("Erde", "Earth", "Земля"), 1500, c(0xFF2F80ED), c(0xFF4CC9F0), EARTH, c(0xFF2EE59D)),
        Skin(n("Mars", "Mars", "Марс"), 2200, c(0xFFD9542B), c(0xFFFF7A00), EARTH, c(0xFF8A2A00), reqLevel = 35),
        Skin(n("Spirale", "Spiral", "Спираль"), 2600, c(0xFF7B61FF), c(0xFF7B61FF), SPIRAL, c(0xFF4CC9F0), reqLevel = 50),
        Skin(n("Giftspirale", "Toxic spiral", "Ядовитая спираль"), 4600, c(0xFF76FF03), c(0xFF00E676), SPIRAL, c(0xFFFFEA00), reqLevel = 140),
        Skin(n("Sternsiegel", "Star seal", "Звёздная печать"), 3200, c(0xFFFFD166), c(0xFFFFB703), HEXAGRAM, c(0xFF4CC9F0), reqLevel = 75),
        Skin(n("Mondtanz", "Moon dance", "Танец лун"), 3800, c(0xFFE8FBFF), c(0xFF7FE7FF), MOONS, c(0xFFFFD166), reqLevel = 95),
        Skin(n("Trabanten", "Satellites", "Спутники"), 5600, c(0xFFF15BB5), c(0xFFF15BB5), MOONS, c(0xFF2EE59D), reqCrowns = 350),
        Skin(n("Sonnenstrahl", "Sunbeam", "Солнечный луч"), 4400, c(0xFFFFD54F), c(0xFFFFB300), SUNBURST, c(0xFFFF7A00), reqLevel = 160),
        Skin(n("Supernova", "Supernova", "Сверхновая"), 9500, c(0xFFFFFFFF), c(0xFFFF1744), SUNBURST, c(0xFFE040FB), reqLevel = 520),
        Skin(n("Ursprung", "Origin", "Начало"), 0, c(0xFFFFFFFF), c(0xFF64FFDA), HEXAGRAM, c(0xFFE040FB), reqLevel = 600),
        Skin(n("Gezeiten", "Tides", "Приливы"), 3000, c(0xFF4DD0E1), c(0xFF00838F), TIDE, c(0xFF26C6DA), reqLevel = 610),
        Skin(n("Tiefsee", "Deep sea", "Глубина"), 5200, c(0xFF006978), c(0xFF26C6DA), TIDE, c(0xFF00E5FF), reqLevel = 640),
        Skin(n("Portal", "Portal", "Портал"), 4000, c(0xFFFF4081), c(0xFF7C4DFF), PORTAL, c(0xFFFF4081), reqLevel = 660),
        Skin(n("Zwillingsportal", "Twin portal", "Двойной портал"), 7000, c(0xFF7C4DFF), c(0xFF00E5FF), PORTAL, c(0xFF7C4DFF), reqLevel = 690),
        Skin(n("Unendlich", "Infinite", "Бесконечность"), 6000, c(0xFFFFD54F), c(0xFFFF4081), INFINITY, c(0xFFFFD54F), reqCrowns = 500),
        Skin(n("Möbius", "Möbius", "Мёбиус"), 8500, c(0xFFE1BEE7), c(0xFF26C6DA), INFINITY, c(0xFFE040FB), reqLevel = 700),
        Skin(n("Ozeanwelt", "Ocean world", "Мир океана"), 2800, c(0xFF1565C0), c(0xFF4DD0E1), EARTH, c(0xFF80DEEA), reqLevel = 120),
        Skin(n("Lavaspirale", "Lava spiral", "Лавовая спираль"), 3600, c(0xFFFF3D00), c(0xFFFFB300), SPIRAL, c(0xFFFF6E40), reqLevel = 260),
        Skin(n("Polarstern", "Pole star", "Полярная звезда"), 5000, c(0xFFE0F7FF), c(0xFF8FD3FF), SUNBURST, c(0xFFBDE8FF), reqLevel = 380),
        Skin(n("Zenit", "Zenith", "Зенит"), 0, c(0xFFFFFFFF), c(0xFFFF4081), HEXAGRAM, c(0xFF26C6DA), reqLevel = 700)
    )

    val trails = arrayOf(
        Trail(n("Standard", "Standard", "Стандарт"), 0, 0, T_LINE),
        Trail(n("Plasma", "Plasma", "Плазма"), 150, c(0xFFB388FF), T_LINE),
        Trail(n("Feuer", "Fire", "Огонь"), 300, 0, T_FIRE),
        Trail(n("Funken", "Sparks", "Искры"), 400, 0, T_SPARK),
        Trail(n("Geist", "Ghost", "Призрак"), 600, c(0xFF7FE7FF), T_GHOST),
        Trail(n("Blitz", "Lightning", "Молния"), 800, c(0xFFFFF176), T_ZIGZAG, reqLevel = 15),
        Trail(n("Blasen", "Bubbles", "Пузыри"), 900, c(0xFF7FE7FF), T_BUBBLES, reqLevel = 25),
        Trail(n("Doppel", "Double", "Двойной"), 1000, c(0xFFF15BB5), T_DOUBLE, reqCrowns = 40),
        Trail(n("Sternenstaub", "Stardust", "Звёздная пыль"), 1300, 0, T_STARDUST, reqLevel = 35),
        Trail(n("Regenbogen", "Rainbow", "Радуга"), 1800, 0, T_RAINBOW, reqLevel = 45),
        Trail(n("Matrix", "Matrix", "Матрица"), 2200, c(0xFF2EE59D), T_MATRIX, reqCrowns = 100),
        Trail(n("Gold", "Gold", "Золото"), 3500, 0, T_GOLD, reqLevel = 75),
        Trail(n("Herzen", "Hearts", "Сердечки"), 1600, c(0xFFFF5C8A), T_HEARTS, reqLevel = 60),
        Trail(n("Kometenschweif", "Comet tail", "Хвост кометы"), 2000, c(0xFF7FE7FF), T_COMET, reqCrowns = 160),
        Trail(n("Pixel", "Pixels", "Пиксели"), 2700, 0, T_PIXEL, reqLevel = 95),
        Trail(n("Galaxie", "Galaxy", "Галактика"), 4500, c(0xFFB388FF), T_GALAXY, reqLevel = 130),
        Trail(n("Wellen", "Waves", "Волны"), 1200, c(0xFF4CC9F0), T_WAVES),
        Trail(n("Konfetti", "Confetti", "Конфетти"), 1500, 0, T_CONFETTI, reqLevel = 30),
        Trail(n("Schatten", "Shadow", "Тень"), 2500, c(0xFF2EE5C8), T_SHADOW, reqLevel = 205),
        Trail(n("Laser", "Laser", "Лазер"), 3000, c(0xFFFF1744), T_LASER, reqCrowns = 250),
        Trail(n("Eis", "Ice", "Лёд"), 1400, c(0xFFBDE8FF), T_ICE, reqLevel = 65),
        Trail(n("Punkte", "Dots", "Точки"), 700, c(0xFFFFFFFF), T_DOTS),
        Trail(n("Glut", "Embers", "Угли"), 3200, c(0xFFFF7A00), T_EMBERS, reqLevel = 260),
        Trail(n("Aurora", "Aurora", "Сияние"), 5000, 0, T_AURORA, reqCrowns = 400),
        Trail(n("Schneesturm", "Blizzard", "Метель"), 3600, c(0xFFE0F7FF), T_ICE, reqLevel = 310),
        Trail(n("Frostfunken", "Frost sparks", "Морозные искры"), 4000, c(0xFFBDE8FF), T_SPARK, reqLevel = 325),
        Trail(n("Nordlicht", "Northern lights", "Северное сияние"), 4800, c(0xFF2EE59D), T_WAVES, reqLevel = 340),
        Trail(n("Hyperlaser", "Hyper laser", "Гиперлазер"), 5400, c(0xFFE040FB), T_LASER, reqLevel = 360),
        Trail(n("Quantenstaub", "Quantum dust", "Квантовая пыль"), 6000, c(0xFF00E5FF), T_STARDUST, reqLevel = 375),
        Trail(n("Lichtspur", "Light trail", "Световой след"), 7500, c(0xFF76FF03), T_COMET, reqCrowns = 700),
        Trail(n("Pulswelle", "Pulse wave", "Пульсовая волна"), 5500, c(0xFF64FFDA), T_WAVES, reqLevel = 420),
        Trail(n("Ereignisspur", "Event trail", "След событий"), 7000, c(0xFFFF1744), T_LASER, reqLevel = 470),
        Trail(n("Doppelhelix", "Double helix", "Двойная спираль"), 1900, c(0xFF4CC9F0), T_HELIX, reqLevel = 40),
        Trail(n("Diamanten", "Diamonds", "Бриллианты"), 2600, c(0xFFBDE8FF), T_DIAMONDS, reqLevel = 80),
        Trail(n("Ringe", "Rings", "Кольца"), 2100, c(0xFFF15BB5), T_RINGS, reqCrowns = 200),
        Trail(n("Morse", "Morse", "Морзе"), 900, c(0xFFFFD166), T_DASH),
        Trail(n("Wirbelsturm", "Twister", "Вихрь"), 5200, 0, T_TWISTER, reqLevel = 230),
        Trail(n("Lichtkugeln", "Light orbs", "Световые шары"), 6200, c(0xFF64FFDA), T_ORBS, reqLevel = 510),
        Trail(n("Welle", "Wave", "Волна"), 1600, c(0xFF26C6DA), T_WAVE, reqLevel = 60),
        Trail(n("Schachbrett", "Checkerboard", "Шахматка"), 1200, c(0xFFFF4081), T_CHECKER),
        Trail(n("Funkeln", "Sparkle", "Мерцание"), 3400, c(0xFFFFF59D), T_SPARKLE, reqLevel = 300),
        Trail(n("Seidenband", "Silk ribbon", "Шёлковая лента"), 7500, c(0xFFE040FB), T_RIBBON, reqLevel = 650)
    )

    const val REVIVE_PRICE = 120
    const val REVIVE_MAX = 3
    const val SHIELD_PRICE = 60
    const val SHIELD_MAX = 5
}
