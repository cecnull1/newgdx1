package adop

import com.github.cecnull1.newgdx1.audio.C
import com.github.cecnull1.newgdx1.audio.tracker
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@Serializable
data class Project(
    val angleData: MutableList<Float>,
    val settings: Settings,
    val actions: List<Action> = emptyList(),
    val decorations: List<Decoration> = emptyList()
) {
    class Builder {
        private var angleData: MutableList<Float> = MutableList(10) { 0f }
        private var settingsBuilder = Settings.Builder()
        private var actions: List<Action> = emptyList()
        private var decorations: List<Decoration> = emptyList()

        // 角度数据操作
        fun setAngleData(data: MutableList<Float>): Builder = apply {
            this.angleData = data.toMutableList()
        }

        fun addAngle(angle: Float): Builder = apply {
            angleData.add(angle)
        }

        fun removeAngleAt(index: Int): Builder = apply {
            if (index in angleData.indices) angleData.removeAt(index)
        }

        fun updateAngle(index: Int, angle: Float): Builder = apply {
            if (index in angleData.indices) angleData[index] = angle
        }

        fun clearAngles(): Builder = apply {
            angleData.clear()
        }

        // Actions 操作
        fun setActions(actions: List<Action>): Builder = apply {
            this.actions = actions.toList()
        }

        fun addAction(action: Action): Builder = apply {
            this.actions = this.actions + action
        }

        fun addActions(vararg actions: Action): Builder = apply {
            this.actions = this.actions + actions.toList()
        }

        fun clearActions(): Builder = apply {
            this.actions = emptyList()
        }

        // Decorations 操作
        fun setDecorations(decorations: List<Decoration>): Builder = apply {
            this.decorations = decorations.toList()
        }

        fun addDecoration(decoration: Decoration): Builder = apply {
            this.decorations = this.decorations + decoration
        }

        fun addDecorations(vararg decorations: Decoration): Builder = apply {
            this.decorations = this.decorations + decorations.toList()
        }

        fun clearDecorations(): Builder = apply {
            this.decorations = emptyList()
        }

        // adop.Settings 操作
        fun settings(block: Settings.Builder.() -> Unit): Builder = apply {
            settingsBuilder.block()
        }

        fun build(): Project = Project(
            angleData = angleData,
            settings = settingsBuilder.build(),
            actions = actions,
            decorations = decorations
        )
    }

    companion object {
        fun builder() = Builder()
    }
}

@Serializable
data class Settings(
    val version: Int = 15,
    val artist: String = "",
    val specialArtistType: String = "None",
    val artistPermission: String = "",
    val song: String = "",
    val author: String = "",
    val separateCountdownTime: Boolean = true,
    val previewImage: String = "",
    val previewIcon: String = "",
    val previewIconColor: String = "003f52",
    val previewSongStart: Int = 0,
    val previewSongDuration: Int = 10,
    val seizureWarning: Boolean = false,
    val levelDesc: String = "",
    val levelTags: String = "",
    val artistLinks: String = "",
    val speedTrialAim: Int = 0,
    val difficulty: Int = 1,
    val requiredMods: List<String> = emptyList(),
    val songFilename: String = "",
    val bpm: Int = 100,
    val volume: Int = 100,
    val offset: Int = 0,
    val pitch: Int = 100,
    val hitsound: String = "Kick",
    val hitsoundVolume: Int = 100,
    val countdownTicks: Int = 4,
    val trackColorType: String = "Single",
    val trackColor: String = "debb7b",
    val secondaryTrackColor: String = "ffffff",
    val trackColorAnimDuration: Int = 2,
    val trackColorPulse: String = "None",
    val trackPulseLength: Int = 10,
    val trackStyle: String = "Standard",
    val trackTexture: String = "",
    val trackTextureScale: Int = 1,
    val trackGlowIntensity: Int = 100,
    val trackAnimation: String = "None",
    val beatsAhead: Int = 3,
    val trackDisappearAnimation: String = "None",
    val beatsBehind: Int = 4,
    val backgroundColor: String = "000000",
    val showDefaultBGIfNoImage: Boolean = true,
    val showDefaultBGTile: Boolean = true,
    val defaultBGTileColor: String = "101121",
    val defaultBGShapeType: String = "Default",
    val defaultBGShapeColor: String = "ffffff",
    val bgImage: String = "",
    val bgImageColor: String = "ffffff",
    val parallax: List<Int> = listOf(100, 100),
    val bgDisplayMode: String = "FitToScreen",
    val imageSmoothing: Boolean = true,
    val lockRot: Boolean = false,
    val loopBG: Boolean = false,
    val scalingRatio: Int = 100,
    val relativeTo: String = "Player",
    val position: List<Int> = listOf(0, 0),
    val rotation: Int = 0,
    val zoom: Int = 100,
    val pulseOnFloor: Boolean = true,
    val startCamLowVFX: Boolean = false,
    val bgVideo: String = "",
    val loopVideo: Boolean = false,
    val vidOffset: Int = 0,
    val floorIconOutlines: Boolean = false,
    val stickToFloors: Boolean = true,
    val planetEase: String = "Linear",
    val planetEaseParts: Int = 1,
    val planetEasePartBehavior: String = "Mirror",
    val customClass: String = "",
    val defaultTextColor: String = "ffffff",
    val defaultTextShadowColor: String = "00000050",
    val congratsText: String = "",
    val perfectText: String = "",
    val legacyFlash: Boolean = false,
    val legacyCamRelativeTo: Boolean = false,
    val legacySpriteTiles: Boolean = false,
    val legacyTween: Boolean = false,
    val disableV15Features: Boolean = false
) {
    class Builder {
        private var version: Int = 15
        private var artist: String = ""
        private var specialArtistType: String = "None"
        private var artistPermission: String = ""
        private var song: String = ""
        private var author: String = ""
        private var separateCountdownTime: Boolean = true
        private var previewImage: String = ""
        private var previewIcon: String = ""
        private var previewIconColor: String = "003f52"
        private var previewSongStart: Int = 0
        private var previewSongDuration: Int = 10
        private var seizureWarning: Boolean = false
        private var levelDesc: String = ""
        private var levelTags: String = ""
        private var artistLinks: String = ""
        private var speedTrialAim: Int = 0
        private var difficulty: Int = 1
        private var requiredMods: List<String> = emptyList()
        private var songFilename: String = ""
        private var bpm: Int = 100
        private var volume: Int = 100
        private var offset: Int = 0
        private var pitch: Int = 100
        private var hitsound: String = "Kick"
        private var hitsoundVolume: Int = 100
        private var countdownTicks: Int = 4
        private var trackColorType: String = "Single"
        private var trackColor: String = "debb7b"
        private var secondaryTrackColor: String = "ffffff"
        private var trackColorAnimDuration: Int = 2
        private var trackColorPulse: String = "None"
        private var trackPulseLength: Int = 10
        private var trackStyle: String = "Standard"
        private var trackTexture: String = ""
        private var trackTextureScale: Int = 1
        private var trackGlowIntensity: Int = 100
        private var trackAnimation: String = "None"
        private var beatsAhead: Int = 3
        private var trackDisappearAnimation: String = "None"
        private var beatsBehind: Int = 4
        private var backgroundColor: String = "000000"
        private var showDefaultBGIfNoImage: Boolean = true
        private var showDefaultBGTile: Boolean = true
        private var defaultBGTileColor: String = "101121"
        private var defaultBGShapeType: String = "Default"
        private var defaultBGShapeColor: String = "ffffff"
        private var bgImage: String = ""
        private var bgImageColor: String = "ffffff"
        private var parallax: List<Int> = listOf(100, 100)
        private var bgDisplayMode: String = "FitToScreen"
        private var imageSmoothing: Boolean = true
        private var lockRot: Boolean = false
        private var loopBG: Boolean = false
        private var scalingRatio: Int = 100
        private var relativeTo: String = "Player"
        private var position: List<Int> = listOf(0, 0)
        private var rotation: Int = 0
        private var zoom: Int = 100
        private var pulseOnFloor: Boolean = true
        private var startCamLowVFX: Boolean = false
        private var bgVideo: String = ""
        private var loopVideo: Boolean = false
        private var vidOffset: Int = 0
        private var floorIconOutlines: Boolean = false
        private var stickToFloors: Boolean = true
        private var planetEase: String = "Linear"
        private var planetEaseParts: Int = 1
        private var planetEasePartBehavior: String = "Mirror"
        private var customClass: String = ""
        private var defaultTextColor: String = "ffffff"
        private var defaultTextShadowColor: String = "00000050"
        private var congratsText: String = ""
        private var perfectText: String = ""
        private var legacyFlash: Boolean = false
        private var legacyCamRelativeTo: Boolean = false
        private var legacySpriteTiles: Boolean = false
        private var legacyTween: Boolean = false
        private var disableV15Features: Boolean = false

        // 为每个属性提供 setter 方法
        fun version(version: Int) = apply { this.version = version }
        fun artist(artist: String) = apply { this.artist = artist }
        fun specialArtistType(type: String) = apply { this.specialArtistType = type }
        fun artistPermission(permission: String) = apply { this.artistPermission = permission }
        fun song(song: String) = apply { this.song = song }
        fun author(author: String) = apply { this.author = author }
        fun separateCountdownTime(separate: Boolean) = apply { this.separateCountdownTime = separate }
        fun previewImage(image: String) = apply { this.previewImage = image }
        fun previewIcon(icon: String) = apply { this.previewIcon = icon }
        fun previewIconColor(color: String) = apply { this.previewIconColor = color }
        fun previewSongStart(start: Int) = apply { this.previewSongStart = start }
        fun previewSongDuration(duration: Int) = apply { this.previewSongDuration = duration }
        fun seizureWarning(warning: Boolean) = apply { this.seizureWarning = warning }
        fun levelDesc(desc: String) = apply { this.levelDesc = desc }
        fun levelTags(tags: String) = apply { this.levelTags = tags }
        fun artistLinks(links: String) = apply { this.artistLinks = links }
        fun speedTrialAim(aim: Int) = apply { this.speedTrialAim = aim }
        fun difficulty(difficulty: Int) = apply { this.difficulty = difficulty }
        fun requiredMods(mods: List<String>) = apply { this.requiredMods = mods }
        fun songFilename(filename: String) = apply { this.songFilename = filename }
        fun bpm(bpm: Int) = apply { this.bpm = bpm }
        fun volume(volume: Int) = apply { this.volume = volume }
        fun offset(offset: Int) = apply { this.offset = offset }
        fun pitch(pitch: Int) = apply { this.pitch = pitch }
        fun hitsound(hitsound: String) = apply { this.hitsound = hitsound }
        fun hitsoundVolume(volume: Int) = apply { this.hitsoundVolume = volume }
        fun countdownTicks(ticks: Int) = apply { this.countdownTicks = ticks }
        fun trackColorType(type: String) = apply { this.trackColorType = type }
        fun trackColor(color: String) = apply { this.trackColor = color }
        fun secondaryTrackColor(color: String) = apply { this.secondaryTrackColor = color }
        fun trackColorAnimDuration(duration: Int) = apply { this.trackColorAnimDuration = duration }
        fun trackColorPulse(pulse: String) = apply { this.trackColorPulse = pulse }
        fun trackPulseLength(length: Int) = apply { this.trackPulseLength = length }
        fun trackStyle(style: String) = apply { this.trackStyle = style }
        fun trackTexture(texture: String) = apply { this.trackTexture = texture }
        fun trackTextureScale(scale: Int) = apply { this.trackTextureScale = scale }
        fun trackGlowIntensity(intensity: Int) = apply { this.trackGlowIntensity = intensity }
        fun trackAnimation(animation: String) = apply { this.trackAnimation = animation }
        fun beatsAhead(beats: Int) = apply { this.beatsAhead = beats }
        fun trackDisappearAnimation(animation: String) = apply { this.trackDisappearAnimation = animation }
        fun beatsBehind(beats: Int) = apply { this.beatsBehind = beats }
        fun backgroundColor(color: String) = apply { this.backgroundColor = color }
        fun showDefaultBGIfNoImage(show: Boolean) = apply { this.showDefaultBGIfNoImage = show }
        fun showDefaultBGTile(show: Boolean) = apply { this.showDefaultBGTile = show }
        fun defaultBGTileColor(color: String) = apply { this.defaultBGTileColor = color }
        fun defaultBGShapeType(type: String) = apply { this.defaultBGShapeType = type }
        fun defaultBGShapeColor(color: String) = apply { this.defaultBGShapeColor = color }
        fun bgImage(image: String) = apply { this.bgImage = image }
        fun bgImageColor(color: String) = apply { this.bgImageColor = color }
        fun parallax(x: Int, y: Int) = apply { this.parallax = listOf(x, y) }
        fun bgDisplayMode(mode: String) = apply { this.bgDisplayMode = mode }
        fun imageSmoothing(smoothing: Boolean) = apply { this.imageSmoothing = smoothing }
        fun lockRot(lock: Boolean) = apply { this.lockRot = lock }
        fun loopBG(loop: Boolean) = apply { this.loopBG = loop }
        fun scalingRatio(ratio: Int) = apply { this.scalingRatio = ratio }
        fun relativeTo(relative: String) = apply { this.relativeTo = relative }
        fun position(x: Int, y: Int) = apply { this.position = listOf(x, y) }
        fun rotation(rotation: Int) = apply { this.rotation = rotation }
        fun zoom(zoom: Int) = apply { this.zoom = zoom }
        fun pulseOnFloor(pulse: Boolean) = apply { this.pulseOnFloor = pulse }
        fun startCamLowVFX(low: Boolean) = apply { this.startCamLowVFX = low }
        fun bgVideo(video: String) = apply { this.bgVideo = video }
        fun loopVideo(loop: Boolean) = apply { this.loopVideo = loop }
        fun vidOffset(offset: Int) = apply { this.vidOffset = offset }
        fun floorIconOutlines(outlines: Boolean) = apply { this.floorIconOutlines = outlines }
        fun stickToFloors(stick: Boolean) = apply { this.stickToFloors = stick }
        fun planetEase(ease: String) = apply { this.planetEase = ease }
        fun planetEaseParts(parts: Int) = apply { this.planetEaseParts = parts }
        fun planetEasePartBehavior(behavior: String) = apply { this.planetEasePartBehavior = behavior }
        fun customClass(className: String) = apply { this.customClass = className }
        fun defaultTextColor(color: String) = apply { this.defaultTextColor = color }
        fun defaultTextShadowColor(color: String) = apply { this.defaultTextShadowColor = color }
        fun congratsText(text: String) = apply { this.congratsText = text }
        fun perfectText(text: String) = apply { this.perfectText = text }
        fun legacyFlash(flash: Boolean) = apply { this.legacyFlash = flash }
        fun legacyCamRelativeTo(relative: Boolean) = apply { this.legacyCamRelativeTo = relative }
        fun legacySpriteTiles(tiles: Boolean) = apply { this.legacySpriteTiles = tiles }
        fun legacyTween(tween: Boolean) = apply { this.legacyTween = tween }
        fun disableV15Features(disable: Boolean) = apply { this.disableV15Features = disable }

        fun build(): Settings = Settings(
            version, artist, specialArtistType, artistPermission, song, author,
            separateCountdownTime, previewImage, previewIcon, previewIconColor,
            previewSongStart, previewSongDuration, seizureWarning, levelDesc, levelTags,
            artistLinks, speedTrialAim, difficulty, requiredMods, songFilename, bpm,
            volume, offset, pitch, hitsound, hitsoundVolume, countdownTicks, trackColorType,
            trackColor, secondaryTrackColor, trackColorAnimDuration, trackColorPulse,
            trackPulseLength, trackStyle, trackTexture, trackTextureScale, trackGlowIntensity,
            trackAnimation, beatsAhead, trackDisappearAnimation, beatsBehind, backgroundColor,
            showDefaultBGIfNoImage, showDefaultBGTile, defaultBGTileColor, defaultBGShapeType,
            defaultBGShapeColor, bgImage, bgImageColor, parallax, bgDisplayMode, imageSmoothing,
            lockRot, loopBG, scalingRatio, relativeTo, position, rotation, zoom, pulseOnFloor,
            startCamLowVFX, bgVideo, loopVideo, vidOffset, floorIconOutlines, stickToFloors,
            planetEase, planetEaseParts, planetEasePartBehavior, customClass, defaultTextColor,
            defaultTextShadowColor, congratsText, perfectText, legacyFlash, legacyCamRelativeTo,
            legacySpriteTiles, legacyTween, disableV15Features
        )
    }
}


// 使用多态序列化，根据 "eventType" 自动匹配子类
@OptIn(ExperimentalSerializationApi::class)
@Serializable
sealed class Action {
    abstract val floor: Int
    abstract val eventType: String
}

// 变速事件
@Serializable
data class SetSpeedAction(
    override val floor: Int,
    override val eventType: String = "SetSpeed",
    val speedType: String = "Bpm",  // "Bpm" 或 "Multiplier"
    val beatsPerMinute: Float = 100f,  // 当 speedType = "Bpm" 时使用
//    val bpmMultiplier: Float = 1f,    // 当 speedType = "Multiplier" 时使用
    val angleOffset: Float = 0f       // 角度偏移（单位：度）
) : Action()

// 转向事件（轨道方向反转）
@Serializable
data class TwirlAction(
    override val floor: Int,
    override val eventType: String = "Twirl"
) : Action()

// 切换打击音事件
@Serializable
data class SetHitsoundAction(
    override val floor: Int,
    override val eventType: String = "SetHitsound",
    val gameSound: String = "Hitsound",  // "Hitsound" 或 "GameSound"
    val hitsound: String = "Kick",       // 打击音名称
    val hitsoundVolume: Int = 100        // 音量 0-100
) : Action()

// 暂停事件
@Serializable
data class PauseAction(
    override val floor: Int,
    override val eventType: String = "Pause",
    val duration: Float = 1f,            // 暂停时长（单位：拍）
    val countdownTicks: Int = 0,         // 倒计时滴答数
    val angleCorrectionDir: Int = -1     // 角度校正方向：-1=无, 0=正向, 1=反向
) : Action()
// 占位类，暂时不管
@Serializable
data class Decoration(val type: String = "", val data: Map<String, Dummy> = emptyMap())

@Serializable
data object Dummy

// 使用示例
fun main() {
    val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    val project = Project.builder()
        .apply {
            val l = mutableListOf<Float>()

            val bpm = 3000
            val T = 60f / 240
            var angle = 0f
            var x = false
            var ind = 0

            melody.forEach { (f1, f2) ->
                val merged = mutableListOf<Float>()
                val times1 = (0..(f1 * T).toInt()).map { Pair(it / f1, 0.0) }
                val times2 = (0..(f2 * T / 2 * 1.005).toInt()).map { Pair(it / f2 * 2 * 1.005f, 0.0) }
                val all = (times1 + times2).sortedWith { pair, pair1 -> pair.first.compareTo(pair1.first) }

                var idx = 0
                while (idx < all.size) {
                    val cur = all[idx].first
                    var nextIdx = idx + 1
                    while (nextIdx < all.size && all[nextIdx].first - cur < 1e-5f) nextIdx++
                    val repeat = nextIdx - idx
                    if (repeat == 1) {
                        merged.add(cur)
                    } else {
                        merged.add(cur)
                        merged.add(cur + 1e-4f)  // 模拟双押
                    }
                    idx = nextIdx
                }

//                merged.zipWithNext { t1, t2 ->
//                    val dt = t2 - t1
//                    val deltaTheta = 180 - 180f * dt * bpm / 60f
//                    angle = (angle + deltaTheta * (if (x) -1 else 1)) % 360f
//                    l.add(angle)
//                    x = x.xor(true)
//                }

                merged.zipWithNext { a, b ->
                    l.add(0f)
                    addAction(SetSpeedAction(ind+1, beatsPerMinute = 1f/(b-a)*60f))
                    ind++
                }
            }

            l.forEachIndexed { index, f ->
//                addAction(adop.TwirlAction(index+1))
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
    println(jsonString)
    File("D:\\adofai\\4\\aha.adofai").outputStream().use {
        it.write(jsonString.toByteArray())
    }
}

fun generateMusicalNote(note: Float, bpm: Int): Float {
    val freq = note
    return 180 - 180f * (bpm / 60f) / freq
}

@OptIn(ExperimentalAtomicApi::class)
val melody = tracker.patterns.loadAt(0).let {
    Array(it.rows.size) { index ->
        Pair((C*it.rows.loadAt(index).data.first).toFloat(), (C*it.rows.loadAt(index).data.second).toFloat())
    }
}
