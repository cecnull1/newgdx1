package com.github.cecnull1.newgdx1.audio.dsp

import kotlin.math.PI
import kotlin.math.sin

val sines: ShortArray = ShortArray(65536) {
    (sin(it * PI * 2 / 65536)*32767).toInt().toShort()
}
