package com.github.cecnull1.newgdx1.audio.furdemo

import com.github.cecnull1.newgdx1.audio.C
import com.github.cecnull1.newgdx1.audio.chip.Cecnull1SoundUnit
import com.github.cecnull1.newgdx1.audio.dsp.ADSR
import com.github.cecnull1.newgdx1.audio.dsp.UShortPhaseAddition
import com.github.cecnull1.newgdx1.audio.dsp.sines
import com.github.cecnull1.newgdx1.audio.tracker
import kotlin.math.exp

val phase = UShortPhaseAddition()
val adsr = ADSR(65535u, 256u, 0u, 0u, 0u)
val phase2 = UShortPhaseAddition()
val adsr2 = ADSR(65535u, 256u, 0u, 0u, 0u)
var gate = false

val soundUnit = Cecnull1SoundUnit()

fun exquisiteInvitation(hz: Int): Pair<Double, Double> {
    val speed = 100
    val tickRate = 400

    tracker.tick(tickRate, speed, hz)
    val (note1, note2, drums) = tracker.readPatternRow().data

    // 3. 计算频率
    val freq1 = C * note1 //+ sin(tracker.getTime(1).toDouble()*PI/32) * 24
    val freq2 = C * note2 //+ sin(tracker.getTime(1).toDouble()*PI/32) * 24

    tracker.onTickRow {
        adsr.reset()
        adsr.noteOn()
        phase.reset()
        gate = gate.xor(true)
        if (gate) {
            adsr2.reset()
            adsr2.noteOn()
            phase2.reset()
        }
        println((freq1*64).toInt().ushr(8).toByte())
        println((freq1*64).toInt().toByte())
    }

    soundUnit.memory[0] = (freq1*32).toInt().ushr(8).toByte()
    soundUnit.memory[1] = (freq1*32).toInt().toByte()

    adsr.update(1024u, hz)
    adsr2.update(512u, hz)

    val result = soundUnit.update(hz)
    return Pair(result, result)
}

fun shortSine(i: UShort, p: Short): Short {
    return sines[(i + p.toUInt()).toInt().and(65535)]
}
