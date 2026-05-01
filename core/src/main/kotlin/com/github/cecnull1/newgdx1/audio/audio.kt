package com.github.cecnull1.newgdx1.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.AudioDevice
import com.github.cecnull1.newgdx1.audio.furdemo.exquisiteInvitation
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Duration.Companion.milliseconds

class TripleBufferAudioOutput {
    private val synthScope = CoroutineScope(Dispatchers.Default)
    private val audioScope = CoroutineScope(Dispatchers.Default)

    private val sampleRate = 48000
    private val bufferSize = 4096  // 每个缓冲区大小
    private val chunkSize = 1024    // 每次处理块大小

    // 三重缓冲区
    private val buffers = Array(3) { FloatArray(bufferSize) }

    // 缓冲区状态
    // 0: empty, 1: filling, 2: full, 3: playing
    private val bufferStates = Array(3) { AtomicInteger(0) }

    // 当前写入缓冲区索引
    private val writeBufferIndex = AtomicInteger(0)
    // 当前读取缓冲区索引
    private val readBufferIndex = AtomicInteger(0)
    // 当前缓冲区写入位置
    private val writePositions = Array(3) { AtomicInteger(0) }
    // 当前缓冲区读取位置
    private val readPositions = Array(3) { AtomicInteger(0) }

    private lateinit var audioDevice: AudioDevice
    private val isPlaying = AtomicBoolean(false)

    // 性能监控（可选）
    private val underrunCount = AtomicInteger(0)
    private val overrunCount = AtomicInteger(0)

    fun start() {
        audioDevice = Gdx.audio.newAudioDevice(sampleRate, false)
        isPlaying.set(true)

        // 初始化所有缓冲区为空闲状态
        repeat(3) { bufferStates[it].set(0) }

        // 生产者：合成协程
        synthScope.launch {
            var t = 0L

            try {
                while (isPlaying.get() && !Thread.currentThread().isInterrupted) {
                    // 找到一个可用的写入缓冲区
                    val writeIdx = findAvailableWriteBuffer()
                    if (writeIdx == -1) {
                        // 所有缓冲区都在使用中，短暂等待
                        overrunCount.incrementAndGet()
                        delay(1.microseconds)
                        continue
                    }

                    // 标记为填充中
                    bufferStates[writeIdx].set(1)
                    val writePos = writePositions[writeIdx]

                    // 填充缓冲区
                    var filled = 0
                    while (filled < bufferSize && isPlaying.get()) {
                        val currentPos = writePos.get()
                        val remaining = bufferSize - currentPos
                        val toFill = minOf(remaining, chunkSize)

                        // 合成数据
                        for (i in 0 until toFill step 2) {
                            val result = synthesize(t++)
                            buffers[writeIdx][currentPos + i] = result.first.toFloat()
                            if (i + 1 < toFill) {
                                buffers[writeIdx][currentPos + i + 1] = result.second.toFloat()
                            }
                        }

                        writePos.set(currentPos + toFill)
                        filled += toFill

                        // 让出CPU时间，避免阻塞
                        if (filled < bufferSize) {
                            yield()
                        }
                    }

                    // 缓冲区填满，标记为可用
                    if (filled >= bufferSize) {
                        writePos.set(0) // 重置写入位置
                        bufferStates[writeIdx].set(2) // 标记为full
                    } else {
                        // 异常情况，重置缓冲区
                        writePos.set(0)
                        bufferStates[writeIdx].set(0)
                    }
                }
            } catch (e: Exception) {
                println("Synth thread error: ${e.message}")
            } finally {
                println("Synth thread exited")
            }
        }

        // 消费者：播放协程
        audioScope.launch {
            val tempBuffer = FloatArray(chunkSize)

            try {
                while (isPlaying.get() && !Thread.currentThread().isInterrupted) {
                    // 找到一个可读取的缓冲区
                    val readIdx = findAvailableReadBuffer()
                    if (readIdx == -1) {
                        // 没有可用缓冲区，输出静音并计数
                        underrunCount.incrementAndGet()
                        tempBuffer.fill(0f)
                        audioDevice.writeSamples(tempBuffer, 0, tempBuffer.size)
                        delay(1.microseconds)
                        continue
                    }

                    // 标记为播放中
                    bufferStates[readIdx].set(3)
                    val readPos = readPositions[readIdx]

                    // 播放缓冲区数据
                    var played = 0
                    while (played < bufferSize && isPlaying.get()) {
                        val currentPos = readPos.get()
                        val remaining = bufferSize - currentPos
                        val toPlay = minOf(remaining, chunkSize)

                        // 复制数据到临时缓冲区
                        System.arraycopy(buffers[readIdx], currentPos, tempBuffer, 0, toPlay)

                        // 播放
                        audioDevice.writeSamples(tempBuffer, 0, toPlay)

                        readPos.set(currentPos + toPlay)
                        played += toPlay

                        // 如果需要，让出CPU
                        if (played < bufferSize) {
                            yield()
                        }
                    }

                    // 播放完成，重置并标记为空闲
                    if (played >= bufferSize) {
                        readPos.set(0)
                        bufferStates[readIdx].set(0)
                    } else {
                        // 异常情况
                        readPos.set(0)
                        bufferStates[readIdx].set(0)
                    }
                }
            } catch (e: Exception) {
                println("Audio thread error: ${e.message}")
            } finally {
                println("Audio thread exited")
            }
        }
    }

    // 查找可用的写入缓冲区
    private fun findAvailableWriteBuffer(): Int {
        // 优先使用空闲缓冲区
        for (i in 0..2) {
            if (bufferStates[i].get() == 0) {
                return i
            }
        }

        // 没有空闲的，检查是否有完成但未播放的（应该不会发生）
        return -1
    }

    // 查找可用的读取缓冲区
    private fun findAvailableReadBuffer(): Int {
        for (i in 0..2) {
            if (bufferStates[i].get() == 2) { // full状态
                return i
            }
        }
        return -1
    }

    private fun synthesize(t: Long): Pair<Double, Double> = exquisiteInvitation(sampleRate)

    suspend fun stop() {
        isPlaying.set(false)

        // 取消所有协程
        synthScope.coroutineContext.job.cancelAndJoin()
        audioScope.coroutineContext.job.cancelAndJoin()

        // 清理资源
        audioDevice.dispose()

        // 输出统计信息
        println("TripleBuffer stats - Underruns: ${underrunCount.get()}, Overruns: ${overrunCount.get()}")
    }

    // 获取统计信息
    fun getStats(): Pair<Int, Int> = Pair(underrunCount.get(), overrunCount.get())
}
