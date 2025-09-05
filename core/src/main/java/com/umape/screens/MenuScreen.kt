package com.umape.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.utils.ScreenUtils
import com.umape.UmaPeGame

class MenuScreen(private val game: UmaPeGame, private val playerName: String?) : Screen {
    private var backgroundTexture: Texture? = null
    private var font: BitmapFont? = null

    private var selectedOption = 0
    private val menuOptions = arrayOf<String?>(
        "Historia",
        "Partida Local",
        "Sala de Club",
        "Umamusumes",
        "Tienda",
        "Perfil",
        "Opciones",
        "Salir"
    )

    override fun show() {
        backgroundTexture = Texture("sprites/ui/menu_bg.jpg")
        font = BitmapFont()
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f)

        game.batch.begin()


        // Fondo
        game.batch.draw(backgroundTexture, 0f, 0f, UmaPeGame.SCREEN_WIDTH.toFloat(), UmaPeGame.SCREEN_HEIGHT.toFloat())


        // Título y bienvenida
        font!!.setColor(Color.GOLD)
        font!!.draw(game.batch, "UmaPe - Racing Academy", 300f, 550f)
        font!!.setColor(Color.WHITE)
        font!!.draw(game.batch, "Bienvenido, " + playerName + "!", 300f, 520f)


        // Opciones del menú
        for (i in menuOptions.indices) {
            if (i == selectedOption) {
                font!!.setColor(Color.YELLOW)
                font!!.draw(game.batch, "> " + menuOptions[i] + " <", 350f, (450 - i * 30).toFloat())
            } else {
                font!!.setColor(Color.WHITE)
                font!!.draw(game.batch, menuOptions[i], 350f, (450 - i * 30).toFloat())
            }
        }

        game.batch.end()

        handleInput()
    }

    private fun handleInput() {
        // Navegar menú
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selectedOption = (selectedOption - 1 + menuOptions.size) % menuOptions.size
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedOption = (selectedOption + 1) % menuOptions.size
        }


        // Seleccionar opción
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            when (selectedOption) {
                0 -> game.setScreen(GameScreen(game))
                1 -> {}
                7 -> Gdx.app.exit()
            }
        }
    }

    override fun dispose() {
        if (backgroundTexture != null) backgroundTexture!!.dispose()
        if (font != null) font!!.dispose()
    }

    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

}
