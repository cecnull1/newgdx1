@file:OptIn(ExperimentalAtomicApi::class)
package com.github.cecnull1.newgdx1.audio.dsp

import kotlin.concurrent.atomics.AtomicArray
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch
import kotlin.concurrent.atomics.minusAssign

class Tracker<T>(
    val songLength: Int,
    val patternLength: Int,
    initData: (pattern: Int, row: Int) -> T
) {
    val isStart: AtomicBoolean = AtomicBoolean(false)
    val onTickDiv : AtomicBoolean = AtomicBoolean(false)
    val onRowDiv : AtomicBoolean = AtomicBoolean(false)
    val onPatternDiv : AtomicBoolean = AtomicBoolean(false)

    val tickdiv = AtomicInt(0)
    val tick = AtomicInt(0)
    val patternIndex = AtomicInt(0)
    val rowIndex = AtomicInt(0)

    val patterns: AtomicArray<Pattern<T>> = AtomicArray(songLength) { pattern ->
        Pattern(AtomicArray(patternLength) { row ->
            PatternRow(initData(pattern, row))
        })
    }

    @JvmInline
    value class Pattern<T>(val rows: AtomicArray<PatternRow<T>>)

    @JvmInline
    value class PatternRow<T>(val data: T)

    fun readPattern(): Pattern<T> {
        return patterns.loadAt(patternIndex.load())
    }

    fun readPatternRow(): PatternRow<T> {
        return readPattern().rows.loadAt(rowIndex.load())
    }

    fun getTime(speed: Int): Long {
        return tick.load().toLong() + rowIndex.load().toLong()*speed + patternIndex.load().toLong()*patternLength
    }

    fun reset() {
        tickdiv.store(0)
        tick.store(0)
        rowIndex.store(0)
        patternIndex.store(0)
    }

    fun tick(tickRate: Int, speed: Int, sampleRate: Int) {
        onTickDiv.store(false)
        onRowDiv.store(false)
        onPatternDiv.store(false)
        if (isStart.load()) {
            if (tickdiv.addAndFetch(tickRate) >= sampleRate) {
                tickdiv.minusAssign(sampleRate)
                tick.incrementAndFetch()
                onTickDiv.store(true)
            }
            if (tick.load() >= speed) {
                tick.minusAssign(speed)
                rowIndex.incrementAndFetch()
                onRowDiv.store(true)
            }
            if (rowIndex.load() >= patternLength) {
                rowIndex.minusAssign(patternLength)
                patternIndex.incrementAndFetch()
                onPatternDiv.store(true)
            }
            if (patternIndex.load() >= songLength) {
                patternIndex.minusAssign(songLength)
            }
        } else {
            onTickDiv.store(true)
            onRowDiv.store(true)
            onPatternDiv.store(true)
            isStart.store(true)
        }
    }

    inline fun onTick(block: () -> Unit) {
        if (onTickDiv.load()) block()
    }

    inline fun onTickRow(block: () -> Unit) {
        if (onRowDiv.load()) block()
    }

    inline fun onPattern(block: () -> Unit) {
        if (onPatternDiv.load()) block()
    }
}
