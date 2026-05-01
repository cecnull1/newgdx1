@file:OptIn(ExperimentalAtomicApi::class)
package com.github.cecnull1.newgdx1.audio

import java.lang.Math.fma
import java.lang.Math.random
import java.util.concurrent.ConcurrentLinkedDeque
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.decrementAndFetch
import kotlin.concurrent.atomics.incrementAndFetch
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin

fun interface Oscillator: (Double, Double, Double) -> Double

class Echo {
    private val e = ConcurrentLinkedDeque<Double>()
    private val len = AtomicInt(0) // 自己维护Length，防止使用for检查长度
    fun echo(input: Double, delay: Double, decay: Double): Double {
        if (len.incrementAndFetch() > delay) {
            len.decrementAndFetch()
            e.addLast(fma(e.removeFirst(), decay, input))
        } else {
            e.addLast(input)
        }
        return e.peekLast()
    }
}

class LightDetune {
    @JvmRecord
    private data class Layer(
        val ratio: Double,
        val gain: Double
    )

    private val layers = mutableListOf<Layer>()

    fun addLayer(detuneCents: Int, gain: Double = 1.0): LightDetune = apply {
        layers.add(Layer(
            ratio = 2.0.pow(detuneCents / 1200.0),
            gain = gain
        ))
    }

    fun process(
        oscillator: Oscillator,
        t: Double,
        baseHz: Double,
        amp: Double,
    ): Double {
        if (layers.isEmpty()) return 0.0

        var output = 0.0
        var totalGain = 0.0

        layers.forEach { layer ->
            val layerHz = baseHz * layer.ratio
            output += oscillator(t, layerHz, amp * layer.gain)
            totalGain += layer.gain
        }

        return output / totalGain
    }

    fun addESFMLayers(): LightDetune = apply {
        addLayer(0, 0.3)
        addLayer(12 * 2, 0.3)   // OP1 +12分
        addLayer(-8 * 2, 0.3)   // OP2 -8分
        addLayer(-3 * 2, 0.3)   // OP3 -3分
        addLayer(5 * 2, 0.3)    // OP4 +5分


        addLayer(7 * 2, 0.3)    // OP1 (-3+10)
        addLayer(35 * 2, 0.3)   // OP2 (25+10)
        addLayer(5 * 2, 0.3)    // OP3 (-5+10)
        addLayer(8 * 2, 0.3)    // OP4 (-2+10)


        addLayer(17 * 2, 0.3)   // OP1 (27-10)
        addLayer(-11 * 2, 0.3)  // OP2 (-1-10)
        addLayer(4 * 2, 0.3)    // OP3 (14-10)
//        addLayer(-14 * 2, 0.3)  // OP4 (-4-10)
    }

    fun addESFMLayersOld(): LightDetune = apply {
        addLayer(0, 0.3)
        addLayer(12, 0.3)   // OP1 +12分
        addLayer(-8, 0.3)   // OP2 -8分
        addLayer(-3, 0.3)   // OP3 -3分
        addLayer(5, 0.3)    // OP4 +5分


        addLayer(7, 0.3)    // OP1 (-3+10)
        addLayer(35, 0.3)   // OP2 (25+10)
        addLayer(5, 0.3)    // OP3 (-5+10)
        addLayer(8, 0.3)    // OP4 (-2+10)


        addLayer(17, 0.3)   // OP1 (27-10)
        addLayer(-11, 0.3)  // OP2 (-1-10)
        addLayer(4, 0.3)    // OP3 (14-10)
//        addLayer(-14, 0.3)  // OP4 (-4-10)
    }
}

val echo = Echo()
val detune = LightDetune().addESFMLayers()

val notes4 = arrayOf(
    doubleArrayOf(1.0, 3.0/2, 3.0/2, 16.0/9),
    doubleArrayOf(1.0, 3.0/2, 3.0/2, 16.0/9),
    doubleArrayOf(1.0, 32.0/27, 32.0/27, 3.0/2),
    doubleArrayOf(1.0, 32.0/27, 32.0/27, 3.0/2),
    doubleArrayOf(1.0, 32.0/27, 32.0/27, 4.0/3),
    doubleArrayOf(1.0, 32.0/27, 32.0/27, 4.0/3),
    doubleArrayOf(16.0/18, 1.0, 1.0, 32.0/27),
    doubleArrayOf(1.0, 32.0/27, 32.0/27, 4.0/3)
)

val saw = Oscillator { t, hz, amp ->
    t.times(255)
        .times(hz)
        .toInt()
        .and(255)
        .toDouble()
        .div(255)
        .times(2)
        .minus(1)
        .times(amp)
}

val tri = Oscillator { t, hz, amp ->
    t.times(127)
        .times(hz)
        .toInt()
        .and(127)
        .xor(if (t.times(127).times(hz).toInt().and(128) != 0) 127 else 0)
        .toDouble()
        .div(127)
        .times(2)
        .minus(1)
        .times(amp)
}

val eq = Oscillator { t, hz, amp ->
    t.times(255)
        .times(hz)
        .toInt()
        .and(128)
        .toDouble()
        .div(128.0)
        .minus(.5)
        .times(amp)
}

val superSaw = Oscillator { t, hz, amp ->
    detune.process(saw, t, hz, amp)
}

val C = 440*(2.0.pow((-9).toDouble()/12))

fun funcbeat(ot: Double): Pair<Double, Double> {
    val t=ot%16

// 1. 计算音符索引
    val noteRowIndex = (t / 2).toInt() % 8
    val noteColIndex1 = (t * 2).toInt() % 4
    val noteColIndex2 = (t * 4).toInt() % 4

// 2. 获取音符值
    val note1 = notes4[noteRowIndex][noteColIndex1]
    val note2 = notes4[noteRowIndex][noteColIndex2]

// 3. 计算频率
    val freq1 = C * note1 / 16
    val freq2 = C * note2 / 16

// 4. 计算包络
    val env1 = exp(-(t * 4 % 2))
    val env2 = exp(-(t * 8 % 2))

// 5. 处理 detune
    val part1 = detune.process(superSaw, t * 16 + 48000, freq1, env1)
    val part2 = detune.process(superSaw, t * 16 + 24000, freq2/2, env2)

// 6. 通过 echo
    val echoed = echo.echo(part1 + part2, 48000.0 / 4, 1.0 / 3)*3

// 7. 噪声部分
    val noise1 = (sin(-ln(t * 32 % 16) * 16).takeUnless { it.isNaN() } ?: 0.0) / 2 * exp(-(t * 4 % 2))
    val noise2 = random() * exp(-((t * 8 + 2) % 4)) / 3
    val noise3 = random() * exp(-((t * 4 + 2) % 4)) / 2

// 8. 最终结果
    return Pair(echoed + noise1 + noise2 + noise3, echoed + noise1 + noise2 + noise3)
}
