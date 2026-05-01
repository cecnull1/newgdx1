import adop.Project
import adop.SetSpeedAction
import kotlinx.serialization.json.Json
import java.io.File
import javax.sound.sampled.AudioSystem

fun main() {
    val w = File("D:\\AAAAAAAAAAAAAAAA2.wav")
    val audioInputStream = AudioSystem.getAudioInputStream(w)
    val format = audioInputStream.format
    val audioData = audioInputStream.readAllBytes()

    val oneBitAudioData = audioData.map { if (it >= 0) 1.toByte() else (-1).toByte() }.toByteArray()
//    val result = mutableListOf<Int>()
//    oneBitAudioData.toMutableList().zipWithNext().forEachIndexed { index, pair ->
//        if (pair.first == pair.second) {
//            if (result.isEmpty()) result.add(0)
//            result[result.size-1]++
//        } else {
//            result.add(1)
//        }
//    }
//    println(result.size)

    val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    val project = Project.builder()
        .apply {
            val l = mutableListOf<Float>()

            var ind = 0

            oneBitAudioData.forEach { a ->
                l.add(0f)
                addAction(SetSpeedAction(ind + 1, beatsPerMinute = ((1.0 / (a).toDouble()) * 60 * 12000).toFloat()))
                ind++
            }

            setAngleData(l)
        }
        .settings {
            song("My Awesome Song")
            artist("Cool Artist")
            bpm(3000)
            difficulty(5)
            trackColor("ff6600")
            backgroundColor("1a1a2e")
        }
        .build()

    val jsonString = json.encodeToString(project)
//    println(jsonString)
    File("D:\\adofai\\4\\aha2.adofai").outputStream().use {
        it.write(jsonString.toByteArray())
    }
}
