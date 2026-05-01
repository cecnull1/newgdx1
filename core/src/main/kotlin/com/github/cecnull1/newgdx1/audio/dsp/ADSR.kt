package com.github.cecnull1.newgdx1.audio.dsp

class ADSR(
    val attackSpeed: UShort,           // 上升速度
    val decaySpeed: UShort,            // 衰减到 sustain 的速度
    val sustainReleaseSpeed: UShort,   // sustain 阶段继续衰减的速度
    val releaseSpeed: UShort,          // release 阶段衰减速度
    val sustainLevel: UShort           // sustain 目标电平 (0-65535)
) {
    var volume: UShort = 0u
    var clockDiv: UInt = 0u
    var state: ADSRState = ADSRState.Idle
    private var sustainTarget: UShort = sustainLevel

    fun update(globalSpeed: UInt, sampleRate: Int) {
        clockDiv += globalSpeed
        while (clockDiv >= sampleRate.toUInt()) {
            clockDiv -= sampleRate.toUInt()
            when (state) {
                ADSRState.Attack -> {
                    if ((volume.toUInt() + attackSpeed.toUInt()) < UShort.MAX_VALUE.toUInt()) {
                        volume = (volume.toUInt() + attackSpeed.toUInt()).toUShort()
                    } else {
                        volume = UShort.MAX_VALUE
                        state = ADSRState.Decay
                    }
                }

                ADSRState.Decay -> {
                    if (volume > sustainTarget) {
                        val newVolume = volume.toUInt() - decaySpeed.toUInt()
                        if (newVolume <= sustainTarget.toUInt()) {
                            volume = sustainTarget
                            state = ADSRState.Sustain
                        } else {
                            volume = newVolume.toUShort()
                        }
                    } else {
                        volume = sustainTarget
                        state = ADSRState.Sustain
                    }
                }

                ADSRState.Sustain -> {
                    // 继续衰减，直到 0
                    if (volume > 0u) {
                        val newVolume = volume.toUInt() - sustainReleaseSpeed.toUInt()
                        if (newVolume <= 0u) {
                            volume = 0u
                            state = ADSRState.Idle
                        } else {
                            volume = newVolume.toUShort()
                        }
                    } else {
                        state = ADSRState.Idle
                    }
                }

                ADSRState.Release -> {
                    if (volume > 0u) {
                        val newVolume = volume.toUInt() - releaseSpeed.toUInt()
                        if (newVolume <= 0u) {
                            volume = 0u
                            state = ADSRState.Idle
                        } else {
                            volume = newVolume.toUShort()
                        }
                    } else {
                        state = ADSRState.Idle
                    }
                }

                ADSRState.Idle -> {
                    // 什么都不做
                }
            }
        }
    }

    // 触发音符开始
    fun noteOn() {
        state = ADSRState.Attack
    }

    // 触发音符结束
    fun noteOff() {
        if (state != ADSRState.Idle) {
            state = ADSRState.Release
        }
    }

    // 重置包络
    fun reset() {
        volume = 0u
        state = ADSRState.Idle
        clockDiv = 0u
    }

    // 获取当前包络值 (0.0-1.0)
    fun getEnvelope(): Float {
        return volume.toFloat() / UShort.MAX_VALUE.toFloat()
    }

    // 检查是否还在活动状态
    fun isActive(): Boolean = state != ADSRState.Idle
}

enum class ADSRState {
    Attack,   // 上升阶段
    Decay,    // 衰减到 sustain 阶段
    Sustain,  // 保持阶段（继续衰减）
    Release,  // 释放阶段
    Idle      // 空闲
}
