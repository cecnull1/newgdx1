package adop

import kotlin.math.abs

data class ClickEvent(
    val timeSeconds: Float,
    val floorIndex: Int,
    val angle: Float,
    val isDoublePress: Boolean = false
)

fun Project.extractTimeline(): List<ClickEvent> {
    val clicks = mutableListOf<ClickEvent>()
    var currentTime = 0f
    var currentBpm = settings.bpm.toFloat()
    var direction = 1f  // 1 = 正向, -1 = 反向
    var pauseRemaining = 0f

    // 预处理 actions 按 floor 索引
    val actionMap = actions.groupBy { it.floor }

    for (floorIndex in angleData.indices) {
        val rawAngle = angleData[floorIndex]

        // 处理该地板上的 actions
        actionMap[floorIndex]?.forEach { action ->
            when (action) {
                is SetSpeedAction -> {
                    currentBpm = when (action.speedType) {
                        "Bpm" -> action.beatsPerMinute
                        else -> currentBpm  // Multiplier 暂不处理
                    }
                }
                is TwirlAction -> direction *= -1f
                is PauseAction -> {
                    // 暂停期间的时间直接累加
                    val pauseBeats = action.duration
                    pauseRemaining = pauseBeats * 60f / currentBpm
                    currentTime += pauseRemaining
                }

                else -> {}
            }
        }

        // 判断是否为双押（角度接近0的连续地板）
        val isDouble = if (floorIndex > 0) {
            abs(angleData[floorIndex] - angleData[floorIndex - 1]) < 1e-4f
        } else false

        // 计算实际时间增量
        val angleDiff = if (floorIndex == 0) 180f
        else (angleData[floorIndex] - angleData[floorIndex - 1]) * direction
        val beatFraction = angleDiff / 180f
        val timeDelta = beatFraction * 60f / currentBpm

        if (!isDouble || floorIndex == 0) {
            currentTime += timeDelta
        }

        clicks.add(ClickEvent(
            timeSeconds = currentTime,
            floorIndex = floorIndex,
            angle = rawAngle,
            isDoublePress = isDouble
        ))
    }

    return clicks
}
