package de.engelcode.orbit

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * Erzeugt alle Sounds und die Musik per Code (keine Audiodateien nötig).
 * Wird einmal beim ersten Start berechnet und als WAV im Cache gespeichert.
 */
object Synth {

    const val SR = 22050
    private const val TAU = 2.0 * PI

    fun create(id: Int): FloatArray = when (id) {
        Sound.LAUNCH -> launch()
        Sound.CAPTURE -> capture()
        Sound.PERFECT -> perfect()
        Sound.STAR -> star()
        Sound.DEATH -> death()
        Sound.CLICK -> click()
        Sound.BUY -> buy()
        Sound.ERROR -> error()
        Sound.BONUS -> bonus()
        Sound.WIN -> win()
        Sound.REVIVE -> revive()
        Sound.POWER -> power()
        Sound.CROWN -> crown()
        Sound.SHIELD -> shield()
        Sound.MUSIC2 -> music2()
        Sound.MUSIC3 -> music3()
        Sound.MUSIC4 -> music4()
        Sound.MUSIC5 -> music5()
        Sound.MUSIC6 -> music6()
        Sound.MUSIC7 -> music7()
        Sound.MUSIC8 -> music8()
        Sound.MUSIC9 -> music9()
        Sound.MUSIC10 -> music10()
        Sound.EXPLODE -> explode()
        Sound.BOOST -> boost()
        else -> music()
    }

    private fun buf(sec: Double) = FloatArray((sec * SR).toInt())
    private fun att(t: Double, a: Double = 0.004) = min(1.0, t / a)

    private fun launch(): FloatArray {
        val d = 0.14; val b = buf(d); var ph = 0.0
        val rnd = kotlin.random.Random(1)
        for (i in b.indices) {
            val t = i / SR.toDouble(); val k = t / d
            ph += TAU * (260 + 1100 * k) / SR
            val env = (1 - k) * (1 - k) * att(t)
            b[i] = ((sin(ph) * 0.5 + (rnd.nextDouble() * 2 - 1) * 0.12 * (1 - k)) * env * 0.6).toFloat()
        }
        return b
    }

    private fun capture(): FloatArray {
        val b = buf(0.2)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val s = sin(TAU * 880 * t) * 0.6 + sin(TAU * 1320 * t) * 0.25 + sin(TAU * 1760 * t) * 0.15 * exp(-t * 30)
            b[i] = (s * exp(-t * 22) * att(t, 0.003) * 0.7).toFloat()
        }
        return b
    }

    private fun notes(d: Double, freqs: DoubleArray, step: Double, decay: Double, vol: Double, harm: Double = 0.0): FloatArray {
        val b = buf(d)
        for (i in b.indices) {
            val t = i / SR.toDouble(); var s = 0.0
            for (n in freqs.indices) {
                val st = n * step
                if (t >= st) {
                    val dt = t - st
                    s += (sin(TAU * freqs[n] * dt) + harm * sin(TAU * freqs[n] * 3 * dt)) * exp(-dt * decay) * att(dt, 0.003)
                }
            }
            b[i] = (s * vol).toFloat()
        }
        return b
    }

    private fun perfect() = notes(0.6, doubleArrayOf(1047.0, 1319.0, 1568.0, 2093.0), 0.06, 9.0, 0.26)
    private fun bonus() = notes(0.9, doubleArrayOf(784.0, 988.0, 1175.0, 1568.0, 1976.0), 0.08, 7.0, 0.24)
    private fun win() = notes(1.3, doubleArrayOf(523.0, 659.0, 784.0, 1047.0, 1319.0, 1568.0), 0.1, 4.5, 0.2, 0.2)
    private fun revive() = notes(0.7, doubleArrayOf(392.0, 523.0, 659.0, 784.0), 0.07, 6.0, 0.25, 0.15)

    private fun power(): FloatArray {
        val d = 0.45; val b = buf(d); var ph = 0.0
        for (i in b.indices) {
            val t = i / SR.toDouble(); val k = t / d
            ph += TAU * (500 + 1500 * k * k) / SR
            val trem = 0.75 + 0.25 * sin(TAU * 18 * t)
            b[i] = ((sin(ph) + 0.3 * sin(2 * ph)) * trem * (1 - k) * att(t) * 0.35).toFloat()
        }
        return b
    }

    private fun crown(): FloatArray {
        val b = buf(0.9)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val s = sin(TAU * 1568 * t) * 0.5 + sin(TAU * 2093 * t) * 0.3 + sin(TAU * 3136 * t) * 0.15
            b[i] = (s * exp(-t * 5) * att(t, 0.002) * 0.5).toFloat()
        }
        return b
    }

    private fun shield(): FloatArray {
        val b = buf(0.5); var lp = 0.0
        val rnd = kotlin.random.Random(3)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            lp += ((rnd.nextDouble() * 2 - 1) - lp) * 0.5
            val s = sin(TAU * 2637 * t) * 0.4 + sin(TAU * 3520 * t) * 0.25 + lp * 0.4 * exp(-t * 20)
            b[i] = (s * exp(-t * 7) * att(t, 0.002) * 0.45).toFloat()
        }
        return b
    }

    private fun star(): FloatArray {
        val b = buf(0.32)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val trem = 0.7 + 0.3 * sin(TAU * 28 * t)
            val s = sin(TAU * 1568 * t) * 0.5 + sin(TAU * 2349 * t) * 0.35
            b[i] = (s * exp(-t * 9) * trem * att(t) * 0.6).toFloat()
        }
        return b
    }

    private fun death(): FloatArray {
        val b = buf(0.8); var ph = 0.0; var lp = 0.0
        val rnd = kotlin.random.Random(2)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            ph += TAU * (170 * exp(-t * 2.2) + 30) / SR
            lp += ((rnd.nextDouble() * 2 - 1) - lp) * 0.08
            b[i] = ((sin(ph) * 0.7 + lp * 0.9) * exp(-t * 3.5) * att(t) * 0.8).toFloat()
        }
        return b
    }

    private fun click(): FloatArray {
        val b = buf(0.06)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            b[i] = (sin(TAU * 1400 * t) * exp(-t * 90) * 0.45).toFloat()
        }
        return b
    }

    private fun buy(): FloatArray {
        val b = buf(0.45)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val s = if (t < 0.09) {
                val x = TAU * 988 * t
                (sin(x) + 0.25 * sin(3 * x)) * att(t)
            } else {
                val dt = t - 0.09; val x = TAU * 1319 * dt
                (sin(x) + 0.25 * sin(3 * x)) * exp(-dt * 7) * att(dt)
            }
            b[i] = (s * 0.3).toFloat()
        }
        return b
    }

    private fun error(): FloatArray {
        val d = 0.28; val b = buf(d)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val gate = if ((t % 0.14) < 0.1) 1.0 else 0.0
            val x = TAU * 150 * t
            b[i] = ((sin(x) + 0.3 * sin(3 * x) + 0.2 * sin(5 * x)) * gate * (1 - t / d) * 0.3).toFloat()
        }
        return b
    }

    /** Ruhige 16-Sekunden-Weltraum-Musik, nahtlos loopbar (Am – F – C – G). */
    private fun music(): FloatArray {
        val len = 16.0
        val b = buf(len)
        val chords = arrayOf(
            doubleArrayOf(220.0, 261.63, 329.63),
            doubleArrayOf(174.61, 220.0, 261.63),
            doubleArrayOf(261.63, 329.63, 392.0),
            doubleArrayOf(196.0, 246.94, 293.66)
        )
        val roots = doubleArrayOf(110.0, 87.31, 130.81, 98.0)
        fun q(f: Double) = kotlin.math.round(f * len) / len   // nahtloser Loop
        val padA = Array(4) { k -> DoubleArray(3) { q(chords[k][it]) } }
        val padB = Array(4) { k -> DoubleArray(3) { q(chords[k][it] * 1.004) } }
        val rootQ = DoubleArray(4) { q(roots[it]) }
        val pattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2)
        val pluck = DoubleArray(32) { j -> chords[j / 8][pattern[j % 8]] * 2.0 }

        for (i in b.indices) {
            val t = i / SR.toDouble()
            var s = 0.0
            for (k in 0 until 4) {
                val local = ((t - k * 4 + 1 + len) % len)
                if (local < 6.0) {
                    val env = when {
                        local < 2.0 -> (1 - kotlin.math.cos(PI * local / 2)) / 2
                        local > 4.0 -> (1 - kotlin.math.cos(PI * (6 - local) / 2)) / 2
                        else -> 1.0
                    }
                    var p = 0.0
                    for (n in 0 until 3) p += sin(TAU * padA[k][n] * t) + sin(TAU * padB[k][n] * t)
                    s += (p * 0.045 + sin(TAU * rootQ[k] * t) * 0.10) * env
                }
            }
            val jc = floor(t / 0.5).toInt()
            for (o in 0..1) {
                val j = ((jc - o) % 32 + 32) % 32
                val dt = ((t - j * 0.5) % len + len) % len
                if (dt < 1.0) s += sin(TAU * pluck[j] * dt) * exp(-dt * 5) * att(dt, 0.005) * 0.06
            }
            b[i] = s.toFloat()
        }
        return b
    }

    /** Zweites Musikstück „Puls“: 16 s, Dm – B – F – C, schnellere Arpeggios und Bass-Puls. */
    private fun music2(): FloatArray {
        val len = 16.0
        val b = buf(len)
        val chords = arrayOf(
            doubleArrayOf(293.66, 349.23, 440.0),
            doubleArrayOf(233.08, 293.66, 349.23),
            doubleArrayOf(349.23, 440.0, 523.25),
            doubleArrayOf(261.63, 329.63, 392.0)
        )
        val roots = doubleArrayOf(73.42, 58.27, 87.31, 65.41)
        fun q(f: Double) = kotlin.math.round(f * len) / len
        val padA = Array(4) { k -> DoubleArray(3) { q(chords[k][it]) } }
        val rootQ = DoubleArray(4) { q(roots[it]) }
        val pattern = intArrayOf(0, 1, 2, 1, 2, 0, 1, 2)
        val arp = DoubleArray(64) { j -> chords[(j / 16) % 4][pattern[j % 8]] * 2.0 }
        for (i in b.indices) {
            val t = i / SR.toDouble()
            var s = 0.0
            for (k in 0 until 4) {
                val local = ((t - k * 4 + 1 + len) % len)
                if (local < 6.0) {
                    val env = when {
                        local < 2.0 -> (1 - kotlin.math.cos(PI * local / 2)) / 2
                        local > 4.0 -> (1 - kotlin.math.cos(PI * (6 - local) / 2)) / 2
                        else -> 1.0
                    }
                    var p = 0.0
                    for (n in 0 until 3) p += sin(TAU * padA[k][n] * t)
                    s += p * 0.035 * env
                }
            }
            // Bass-Puls auf jeder Viertel
            val sec = ((t / 4.0).toInt()) % 4
            val bt = t % 0.5
            s += sin(TAU * rootQ[sec] * t) * exp(-bt * 6) * 0.16
            // Arpeggio auf jeder Achtel
            val jc = floor(t / 0.25).toInt()
            for (o in 0..1) {
                val j = ((jc - o) % 64 + 64) % 64
                val dt = ((t - j * 0.25) % len + len) % len
                if (dt < 0.6) s += sin(TAU * arp[j] * dt) * exp(-dt * 7) * att(dt, 0.004) * 0.055
            }
            b[i] = s.toFloat()
        }
        return b
    }

    private fun explode(): FloatArray {
        val d = 0.7; val b = buf(d)
        val rnd = kotlin.random.Random(7)
        var lp = 0.0
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val n = rnd.nextDouble() * 2 - 1
            lp += (n - lp) * (0.08 + 0.3 * exp(-t * 8))
            val boom = sin(TAU * (90 - 50 * t) * t) * exp(-t * 6)
            b[i] = ((lp * 1.6 + boom * 0.7) * exp(-t * 5) * att(t, 0.002) * 0.6).toFloat()
        }
        return b
    }

    private fun boost(): FloatArray {
        val d = 0.35; val b = buf(d); var ph = 0.0
        for (i in b.indices) {
            val t = i / SR.toDouble(); val k = t / d
            ph += TAU * (400 + 1400 * k * k) / SR
            b[i] = ((sin(ph) + 0.3 * sin(ph * 2)) * (1 - k) * att(t) * 0.35).toFloat()
        }
        return b
    }

    /** Ruhige, schwebende Flächen („Nebel“). */
    private fun music3(): FloatArray {
        val len = 16.0
        val b = buf(len)
        fun q(f: Double) = kotlin.math.round(f * len) / len
        val chords = arrayOf(
            doubleArrayOf(220.0, 261.63, 329.63, 392.0),
            doubleArrayOf(174.61, 220.0, 261.63, 329.63),
            doubleArrayOf(196.0, 246.94, 293.66, 369.99),
            doubleArrayOf(164.81, 207.65, 246.94, 329.63)
        ).map { c -> DoubleArray(4) { q(c[it]) } }
        val bell = doubleArrayOf(659.25, 783.99, 880.0, 987.77, 1174.66, 987.77, 880.0, 783.99)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            var s = 0.0
            for (k in 0 until 4) {
                val local = ((t - k * 4 + 1 + len) % len)
                if (local < 6.0) {
                    val env = when {
                        local < 2.0 -> (1 - kotlin.math.cos(PI * local / 2)) / 2
                        local > 4.0 -> (1 - kotlin.math.cos(PI * (6 - local) / 2)) / 2
                        else -> 1.0
                    }
                    var p = 0.0
                    for (n in 0 until 4) p += sin(TAU * chords[k][n] * t + sin(TAU * 0.25 * t) * 0.3)
                    s += p * 0.03 * env
                }
            }
            val jc = floor(t / 1.0).toInt()
            for (o in 0..1) {
                val j = ((jc - o) % 16 + 16) % 16
                val dt = ((t - j * 1.0) % len + len) % len
                if (dt < 2.0 && j % 2 == 0) s += sin(TAU * bell[(j / 2) % 8] * dt) * exp(-dt * 2.5) * att(dt, 0.005) * 0.05
            }
            b[i] = s.toFloat()
        }
        return b
    }

    /** Schnelles Chiptune-Stück („Arcade“). */
    private fun music4(): FloatArray {
        val len = 12.8
        val b = buf(len)
        val step = 0.2 // 16tel bei 75 BPM-Viertel ≈ schnelles Gefühl
        val lead = intArrayOf(0, 4, 7, 12, 7, 4, 0, 4, 5, 9, 12, 9, 7, 4, 2, 4)
        val roots = doubleArrayOf(130.81, 110.0, 87.31, 98.0)
        fun sq(x: Double) = if (sin(x) >= 0) 1.0 else -1.0
        val rnd = kotlin.random.Random(3)
        val noise = DoubleArray(2000) { rnd.nextDouble() * 2 - 1 }
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val j = floor(t / step).toInt()
            val dt = t - j * step
            val bar = (j / 16) % 4
            val r = roots[bar]
            var s = 0.0
            val f = r * 2 * 2.0.pow(lead[j % 16] / 12.0)
            s += sq(TAU * f * dt) * exp(-dt * 9) * att(dt, 0.002) * 0.045
            val bf = if (j % 2 == 0) r else r * 2
            s += sq(TAU * bf / 2 * dt) * exp(-dt * 5) * att(dt, 0.002) * 0.06
            if (j % 4 == 0) s += sin(TAU * (120 - 300 * dt) * dt) * exp(-dt * 18) * 0.25
            if (j % 4 == 2) s += noise[(dt * SR).toInt() % 2000] * exp(-dt * 30) * 0.08
            b[i] = s.toFloat()
        }
        return b
    }

    /** Synthwave-Arpeggio („Galaxie“). */
    private fun music5(): FloatArray {
        val len = 12.8
        val b = buf(len)
        val step = 0.2
        val roots = doubleArrayOf(110.0, 87.31, 130.81, 98.0)
        val arp = intArrayOf(0, 7, 12, 15, 12, 7, 3, 7)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val j = floor(t / step).toInt()
            val dt = t - j * step
            val r = roots[(j / 16) % 4]
            var s = 0.0
            val f = r * 2 * 2.0.pow(arp[j % 8] / 12.0)
            s += (sin(TAU * f * dt) + 0.4 * sin(TAU * f * 2.01 * dt)) * exp(-dt * 7) * att(dt, 0.003) * 0.06
            val pad = sin(TAU * r * t) + sin(TAU * r * 1.5 * t) * 0.6 + sin(TAU * r * 2.0 * t) * 0.4
            s += pad * 0.025
            if (j % 4 == 0) s += sin(TAU * (110 - 260 * dt) * dt) * exp(-dt * 16) * 0.22
            b[i] = s.toFloat()
        }
        return b
    }

    /** Ruhiges Klavier („Sternenstaub“). */
    private fun music6(): FloatArray {
        val len = 16.0
        val b = buf(len)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 698.46, 880.0, 698.46, 493.88, 587.33, 783.99, 587.33, 523.25, 659.25, 783.99, 1046.5)
        val bass = doubleArrayOf(130.81, 146.83, 123.47, 130.81)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            var s = 0.0
            val j = floor(t).toInt()
            for (o in 0..1) {
                val k = ((j - o) % 16 + 16) % 16
                val dt = ((t - (j - o)) % len + len) % len
                if (dt < 3.0) s += (sin(TAU * notes[k] * dt) + 0.3 * sin(TAU * notes[k] * 2 * dt)) * exp(-dt * 1.8) * att(dt, 0.004) * 0.05
            }
            val bi = (floor(t / 4.0).toInt()) % 4
            val bt = t % 4.0
            s += sin(TAU * bass[bi] * t) * exp(-bt * 0.6) * 0.05
            b[i] = s.toFloat()
        }
        return b
    }

    /** Treibender Synthwave („Neonfahrt“). */
    private fun music7(): FloatArray {
        val len = 12.8
        val b = buf(len)
        val step = 0.2
        val chords = arrayOf(doubleArrayOf(220.0, 261.63, 329.63), doubleArrayOf(174.61, 220.0, 261.63), doubleArrayOf(261.63, 329.63, 392.0), doubleArrayOf(196.0, 246.94, 293.66))
        val bassN = doubleArrayOf(55.0, 43.65, 65.41, 49.0)
        val lead = intArrayOf(0, 2, 4, 2, 7, 4, 2, 0)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val j = floor(t / step).toInt()
            val dt = t - j * step
            val bar = (j / 16) % 4
            var s = 0.0
            // Bass in Achteln, oktaviert
            val bf = bassN[bar] * (if (j % 2 == 0) 2.0 else 4.0)
            s += (sin(TAU * bf * dt) + 0.5 * sin(TAU * bf * 2 * dt)) * exp(-dt * 9) * att(dt, 0.003) * 0.09
            // weiche Akkordfläche
            for (f in chords[bar]) s += sin(TAU * f * t) * 0.012 + sin(TAU * f * 1.003 * t) * 0.012
            // Melodie alle zwei Schritte
            if (j % 2 == 0) {
                val ch = chords[bar]
                val f = ch[lead[(j / 2) % 8] % 3] * (if (lead[(j / 2) % 8] >= 4) 4.0 else 2.0)
                val d2 = t - j * step
                s += (sin(TAU * f * d2) + 0.25 * sin(TAU * f * 3 * d2)) * exp(-d2 * 4.5) * att(d2, 0.006) * 0.045
            }
            // Kick und Hi-Hat
            if (j % 4 == 0) s += sin(TAU * (120 - 300 * dt) * dt) * exp(-dt * 14) * 0.24
            if (j % 2 == 1) s += sin(TAU * 7000 * dt + sin(TAU * 3100 * dt) * 4) * exp(-dt * 60) * 0.025
            b[i] = s.toFloat()
        }
        return b
    }

    /** Sanfter Walzer im Dreivierteltakt („Sternenwalzer“). */
    private fun music8(): FloatArray {
        val beat = 0.5
        val len = 24 * beat  // 8 Takte à 3 Schläge = 12 s
        val b = buf(len)
        val roots = doubleArrayOf(130.81, 110.0, 87.31, 98.0, 130.81, 110.0, 87.31, 98.0)
        val mel = doubleArrayOf(659.25, 783.99, 880.0, 783.99, 659.25, 587.33, 523.25, 587.33, 659.25, 698.46, 659.25, 587.33,
            523.25, 659.25, 783.99, 880.0, 1046.5, 880.0, 783.99, 698.46, 659.25, 587.33, 523.25, 523.25)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val j = floor(t / beat).toInt()
            val dt = t - j * beat
            val bar = (j / 3) % 8
            var s = 0.0
            val r = roots[bar]
            if (j % 3 == 0) s += (sin(TAU * r * dt) + 0.3 * sin(TAU * r * 2 * dt)) * exp(-dt * 3) * att(dt, 0.004) * 0.11
            else for (m in doubleArrayOf(2.0, 2.52, 3.0)) s += sin(TAU * r * m * dt) * exp(-dt * 6) * att(dt, 0.004) * 0.028
            val f = mel[j % 24]
            s += (sin(TAU * f * dt) + 0.35 * sin(TAU * f * 2 * dt) + 0.1 * sin(TAU * f * 3 * dt)) * exp(-dt * 3.2) * att(dt, 0.005) * 0.05
            b[i] = s.toFloat()
        }
        return b
    }

    /** Ruhige Tiefsee-Klangfläche mit Echo-Glocken („Tiefseeecho“). */
    private fun music9(): FloatArray {
        val len = 16.0
        val b = buf(len)
        val pads = arrayOf(doubleArrayOf(146.83, 220.0, 293.66), doubleArrayOf(130.81, 196.0, 261.63), doubleArrayOf(110.0, 164.81, 220.0), doubleArrayOf(123.47, 185.0, 246.94))
        val bells = doubleArrayOf(587.33, 880.0, 659.25, 783.99, 587.33, 739.99, 659.25, 493.88)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val bar = (t / 4.0).toInt() % 4
            val inBar = t - floor(t / 4.0) * 4.0
            var s = 0.0
            // weiche Fläche mit langsamem Ein- und Ausblenden je Takt
            val env = min(1.0, inBar / 0.8) * min(1.0, (4.0 - inBar) / 0.8)
            for (f in pads[bar]) s += (sin(TAU * f * t) + 0.5 * sin(TAU * f * 1.004 * t)) * 0.022 * env
            // Glocke alle 2 Sekunden, mit Echo
            for (echo in 0 until 3) {
                val te = t - echo * 0.375
                if (te < 0) continue
                val j = floor(te / 2.0).toInt()
                val dt = te - j * 2.0
                val f = bells[j % 8]
                s += (sin(TAU * f * dt) + 0.3 * sin(TAU * f * 2.76 * dt)) * exp(-dt * 2.5) * att(dt, 0.004) * 0.05 * (1.0 / (1 + echo * 1.8))
            }
            b[i] = s.toFloat()
        }
        return b
    }

    /** Schnelles Arpeggio mit Bass-Puls („Portalpuls“). */
    private fun music10(): FloatArray {
        val step = 0.125
        val len = 128 * step  // 16 s
        val b = buf(len)
        val roots = doubleArrayOf(146.83, 116.54, 174.61, 130.81)
        val arp = doubleArrayOf(1.0, 1.5, 2.0, 2.52, 3.0, 2.52, 2.0, 1.5)
        for (i in b.indices) {
            val t = i / SR.toDouble()
            val j = floor(t / step).toInt()
            val dt = t - j * step
            val bar = (j / 32) % 4
            val r = roots[bar]
            var s = 0.0
            val f = r * 2 * arp[j % 8]
            s += (sin(TAU * f * dt) + 0.4 * sin(TAU * f * 2 * dt + 0.5)) * exp(-dt * 10) * att(dt, 0.002) * 0.05
            if (j % 2 == 0) s += sin(TAU * r * 0.5 * dt) * exp(-dt * 6) * att(dt, 0.003) * 0.12
            if (j % 8 == 0) s += sin(TAU * (110 - 260 * dt) * dt) * exp(-dt * 12) * 0.22
            if (j % 8 == 4) s += sin(TAU * 1800 * dt + sin(TAU * 900 * dt) * 6) * exp(-dt * 30) * 0.05
            b[i] = s.toFloat()
        }
        return b
    }
}
