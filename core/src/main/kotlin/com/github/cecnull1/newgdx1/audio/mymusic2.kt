package com.github.cecnull1.newgdx1.audio

import com.github.cecnull1.newgdx1.audio.dsp.Tracker
import java.lang.Math.random
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

val tracker = Tracker(1, 0x40) { _, row ->
    return@Tracker when (row) {
        0x00 -> Triple(1.0, 1.0, 0b0001) // None / Snare / Hi-hat / Kick
        0x01 -> Triple(1.0, 3.0 / 2, 0b0010)
        0x02 -> Triple(3.0 / 2, 3.0 / 2, 0b0101)
        0x03 -> Triple(3.0 / 2, 16.0 / 9, 0b0010)
        0x04 -> Triple(3.0 / 2, 1.0, 0b0001)
        0x05 -> Triple(3.0 / 2, 3.0 / 2, 0b0010)
        0x06 -> Triple(16.0 / 9, 3.0 / 2, 0b0101)
        0x07 -> Triple(16.0 / 9, 16.0 / 9, 0b0010)
        0x08 -> Triple(1.0, 1.0, 0b0001)
        0x09 -> Triple(1.0, 3.0 / 2, 0b0010)
        0x0A -> Triple(3.0 / 2, 3.0 / 2, 0b0101)
        0x0B -> Triple(3.0 / 2, 16.0 / 9, 0b0010)
        0x0C -> Triple(3.0 / 2, 1.0, 0b0001)
        0x0D -> Triple(3.0 / 2, 3.0 / 2, 0b0010)
        0x0E -> Triple(16.0 / 9, 3.0 / 2, 0b0101)
        0x0F -> Triple(16.0 / 9, 16.0 / 9, 0b0111)
        0x10 -> Triple(1.0, 1.0, 0b0001)
        0x11 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x12 -> Triple(32.0 / 27, 32.0 / 27, 0b0101)
        0x13 -> Triple(32.0 / 27, 3.0 / 2, 0b0010)
        0x14 -> Triple(32.0 / 27, 1.0, 0b0001)
        0x15 -> Triple(32.0 / 27, 32.0 / 27, 0b0010)
        0x16 -> Triple(3.0 / 2, 32.0 / 27, 0b0101)
        0x17 -> Triple(3.0 / 2, 3.0 / 2, 0b0010)
        0x18 -> Triple(1.0, 1.0, 0b0001)
        0x19 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x1A -> Triple(32.0 / 27, 32.0 / 27, 0b0101)
        0x1B -> Triple(32.0 / 27, 3.0 / 2, 0b0010)
        0x1C -> Triple(32.0 / 27, 1.0, 0b0001)
        0x1D -> Triple(32.0 / 27, 32.0 / 27, 0b0010)
        0x1E -> Triple(3.0 / 2, 32.0 / 27, 0b0101)
        0x1F -> Triple(3.0 / 2, 3.0 / 2, 0b0010)
        0x20 -> Triple(1.0, 1.0, 0b0001)
        0x21 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x22 -> Triple(32.0 / 27, 32.0 / 27, 0b0101)
        0x23 -> Triple(32.0 / 27, 4.0 / 3, 0b0010)
        0x24 -> Triple(32.0 / 27, 1.0, 0b0001)
        0x25 -> Triple(32.0 / 27, 32.0 / 27, 0b0010)
        0x26 -> Triple(4.0 / 3, 32.0 / 27, 0b0101)
        0x27 -> Triple(4.0 / 3, 4.0 / 3, 0b0010)
        0x28 -> Triple(1.0, 1.0, 0b0001)
        0x29 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x2A -> Triple(32.0 / 27, 32.0 / 27, 0b0101)
        0x2B -> Triple(32.0 / 27, 4.0 / 3, 0b0010)
        0x2C -> Triple(32.0 / 27, 1.0, 0b0001)
        0x2D -> Triple(32.0 / 27, 32.0 / 27, 0b0010)
        0x2E -> Triple(4.0 / 3, 32.0 / 27, 0b0101)
        0x2F -> Triple(4.0 / 3, 4.0 / 3, 0b0111)
        0x30 -> Triple(16.0 / 18, 16.0 / 18, 0b0001)
        0x31 -> Triple(16.0 / 18, 1.0, 0b0010)
        0x32 -> Triple(1.0, 1.0, 0b0101)
        0x33 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x34 -> Triple(1.0, 16.0 / 18, 0b0001)
        0x35 -> Triple(1.0, 1.0, 0b0010)
        0x36 -> Triple(32.0 / 27, 1.0, 0b0101)
        0x37 -> Triple(32.0 / 27, 32.0 / 27, 0b0010)
        0x38 -> Triple(1.0, 1.0, 0b0001)
        0x39 -> Triple(1.0, 32.0 / 27, 0b0010)
        0x3A -> Triple(32.0 / 27, 32.0 / 27, 0b0101)
        0x3B -> Triple(32.0 / 27, 4.0 / 3, 0b0010)
        0x3C -> Triple(32.0 / 27, 1.0, 0b0101)
        0x3D -> Triple(32.0 / 27, 32.0 / 27, 0b0111)
        0x3E -> Triple(4.0 / 3, 32.0 / 27, 0b0101)
        0x3F -> Triple(4.0 / 3, 4.0 / 3, 0b0111)

        else -> Triple(.0, .0, 0b0000)
    }
}

private var volume1 = 1.0
private var volume2 = 1.0
private var gate = true
private var kickt = 0
private var hihatt = 0
private var snaret = 0
private var kgate = false
private var hgate = false
private var sgate = false
private var randomdiv = Pair(0, false)
private var randomdiv2 = Pair(0, false)
private var kickphase = 5.0
private const val hz = 48000
private const val bits = 12

private var arp1phases = LongArray(31) {
    (random() * 256 * hz * (1L.shl(bits))).toLong()
}
private var arp2phases = LongArray(31) {
    (random() * 256 * hz * (1L.shl(bits))).toLong()
}

@OptIn(ExperimentalAtomicApi::class)
fun funcbeat2(t: Double): Pair<Double, Double> {
    val speed = 100
    val tickRate = 400

    tracker.tick(tickRate, speed, hz)
    val (note1, note2, drums) = tracker.readPatternRow().data

    // 3. 计算频率
    val freq1 = C * note1 //+ sin(tracker.getTime(1).toDouble()*PI/32) * 24
    val freq2 = C * note2 //+ sin(tracker.getTime(1).toDouble()*PI/32) * 24

    // 4. 计算包络
    tracker.onTickRow {
        volume2 = 1.0
        volume1 = if (gate) 1.0 else volume1
        gate = gate.xor(true)
        if (drums.shr(0).and(1) == 1) {
            kgate = true
            kickt = 0
            kickphase = 5.0
        }
        if (drums.shr(1).and(1) == 1) {
            hgate = true
            hihatt = 0
        }
        if (drums.shr(2).and(1) == 1) {
            sgate = true
            snaret = 0
        }
    }

    kickt++
    snaret++
    hihatt++

    volume1 /= 1 + (3.5 / hz)
    volume2 /= 1 + (7.0 / hz)

    kickphase /= 1 + (kickphase * 4 / hz)

    arp1phases.forEachIndexed { index, i ->
        val centsPerVoice = 2.5
        val center = arp1phases.size / 2
        val ratio = 2.0.pow((index - center) * centsPerVoice / 1200.0)  // 音分转比率

        arp1phases[index] += (
            256 * (1L.shl(bits-1)) * freq1 * ratio  // 直接用比率乘基频
            ).toLong()
    }

    arp2phases.forEachIndexed { index, i ->
        val centsPerVoice = 2.5
        val center = arp2phases.size / 2
        val ratio = 2.0.pow((index - center) * centsPerVoice / 1200.0)  // 音分转比率

        arp2phases[index] += (
            128 * (1L.shl(bits-1)) * freq2 * ratio  // 直接用比率乘基频
            ).toLong()
    }
    arp1phases.forEachIndexed { index, i ->
        arp1phases[index] %= 256 * hz * (1L.shl(bits-1))
    }
    arp2phases.forEachIndexed { index, i ->
        arp2phases[index] %= 256 * hz * (1L.shl(bits-1))
    }

    val env1 = volume1
    val env2 = volume2

    var part1 = 0.0
    arp1phases.forEachIndexed { _, i ->
        part1 += (i / (256.0 * hz * (1L.shl(bits-1))) -.5) * env1
    }
    part1 /= arp1phases.size

    var part2 = 0.0
    arp2phases.forEachIndexed { _, i ->
        part2 += (i / (256.0 * hz * (1L.shl(bits-1))) -.5) * env2
    }
    part2 /= arp2phases.size

    val echoed = (part1 + part2) * 4

    randomdiv = randomdiv.copy(first = randomdiv.first.plus(1).and(0b00000001), second = if (randomdiv.first == 0) random() > 0.5 else randomdiv.second)
    randomdiv2 = randomdiv2.copy(first = randomdiv2.first.plus(1).and(0b00001111), second = if (randomdiv2.first == 0) random() > 0.5 else randomdiv2.second)

    val noise1 = (tri(kickphase, 4.0, 1.0).takeUnless { it.isNaN() } ?: 0.0) * exp(-(kickt/hz.toDouble() * 4)) * kgate.compareTo(false)
    val noise2 = (if (randomdiv.second) .5 else -.5) * exp(-((hihatt/hz.toDouble() * 8 + 2))) / 3 * hgate.compareTo(false) * 6
    val noise3 = (if (randomdiv2.second) .5 else -.5) * exp(-((snaret/hz.toDouble() * 4 + 2))) / 2 * sgate.compareTo(false) * 6

    return Pair((echoed + noise1 + noise2 + noise3) / 3, (echoed + noise1 + noise2 + noise3) / 3)
}
