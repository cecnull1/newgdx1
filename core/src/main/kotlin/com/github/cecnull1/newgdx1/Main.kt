package com.github.cecnull1.newgdx1

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.Texture.TextureFilter.Linear
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.github.cecnull1.newgdx1.Main.Companion.isLogo
import com.github.cecnull1.newgdx1.audio.TripleBufferAudioOutput
import com.kotcrab.vis.ui.VisUI
import com.kotcrab.vis.ui.widget.VisTextButton
import kotlinx.coroutines.launch
import ktx.app.KtxGame
import ktx.app.KtxScreen
import ktx.app.clearScreen
import ktx.assets.disposeSafely
import ktx.assets.toInternalFile
import ktx.async.KtxAsync
import ktx.graphics.use


class Main : KtxGame<KtxScreen>() {
    override fun create() {
        

        KtxAsync.initiate()

        addScreen(LogoScreen())
        addScreen(MainScreen())

        setScreen<LogoScreen>()
    }

    override fun dispose() {
        super.dispose()
    }

    override fun render() {
        super.render()
        if (shownScreen is LogoScreen && isLogo > 60) {
            setScreen<MainScreen>()
        }
    }

    companion object {
        var isLogo = 0
    }
}

class LogoScreen : KtxScreen {
    private val image = Texture("logo.png".toInternalFile(), true).apply { setFilter(Linear, Linear) }
    private val batch = SpriteBatch()

    override fun render(delta: Float) {
        clearScreen(red = 0.7f, green = 0.7f, blue = 0.7f)
        batch.use {
            it.draw(image, 100f, 160f)
        }
        isLogo++
    }

    override fun dispose() {
        image.disposeSafely()
        batch.disposeSafely()
    }
}

class MainScreen : KtxScreen {
    private val batch = SpriteBatch()
    private val simple = TripleBufferAudioOutput()
    private val stage = Stage(ScreenViewport())
    override fun show() {
        VisUI.load(VisUI.SkinScale.X2)
        super.show()
        simple.start()
        Gdx.input.inputProcessor = stage
        val root = Table()
        root.setFillParent(true)

        // 添加控件
        val button = VisTextButton("ABC")
        button.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent, x: Float, y: Float) {
                super.clicked(event, x, y)
                Gdx.app.exit()
            }
        })
        root.add(button)
        root.setPosition(-120f, -100f)

        stage.addActor(root)
    }

    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        stage.viewport.update(width, height, true)
    }

    override fun render(delta: Float) {
        clearScreen(red = 0x7f/255.0f, green = 0xdf/255.0f, blue = 0x7f/255.0f)
        batch.use {
        }
        stage.act(delta); // 更新舞台
        stage.draw();     // 绘制舞台
    }

    override fun dispose() {
        super.dispose()
        KtxAsync.launch {
            simple.stop()
        }
        VisUI.dispose()
    }
}
