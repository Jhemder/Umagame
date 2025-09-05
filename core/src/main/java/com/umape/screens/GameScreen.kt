package com.umape.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.ScreenUtils
import com.umape.UmaPeGame

class GameScreen(private val game: UmaPeGame) : Screen {
    private var umaSprite: Texture? = null

    private var umaX = 300f
    private var umaY = 200f
    private val speed = 200f

    override fun show() {
        umaSprite = Texture("sprites/umas/special_week.png")
    }

    override fun render(delta: Float) {
        // Tu código de movimiento anterior
        if (Gdx.input.isKeyPressed(Input.Keys.W)) umaY += speed * delta
        if (Gdx.input.isKeyPressed(Input.Keys.S)) umaY -= speed * delta
        if (Gdx.input.isKeyPressed(Input.Keys.A)) umaX -= speed * delta
        if (Gdx.input.isKeyPressed(Input.Keys.D)) umaX += speed * delta


        // Volver al menú con ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(MenuScreen(game, "Jugador"))
        }

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f)
        game.batch.begin()
        game.batch.draw(umaSprite, umaX, umaY)
        game.batch.end()
    }

    override fun dispose() {
        if (umaSprite != null) umaSprite!!.dispose()
    }

    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
}
