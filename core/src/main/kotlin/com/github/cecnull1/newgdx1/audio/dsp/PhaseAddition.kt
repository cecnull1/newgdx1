package com.github.cecnull1.newgdx1.audio.dsp

class UShortPhaseAddition {
    var clockDiv: Int = 0
    var phase: UShort = 0u
    fun update(step: Int, sampleRate: Int) {
        clockDiv += step
        while (clockDiv >= sampleRate) {
            clockDiv -= sampleRate
            phase++
        }
    }

    fun reset() {
        phase = 0u
        clockDiv = 0
    }
}

class UIntPhaseAddition {
    var clockDiv: Int = 0
    var phase: UInt = 0u
    fun update(step: Int, sampleRate: Int) {
        clockDiv += step
        while (clockDiv >= sampleRate) {
            clockDiv -= sampleRate
            phase++
        }
    }

    fun reset() {
        phase = 0u
        clockDiv = 0
    }
}

class ULongPhaseAddition {
    var clockDiv: Long = 0
    var phase: ULong = 0u
    fun update(step: Long, sampleRate: Int) {
        clockDiv += step
        while (clockDiv >= sampleRate) {
            clockDiv -= sampleRate
            phase++
        }
    }

    fun reset() {
        phase = 0u
        clockDiv = 0
    }
}
