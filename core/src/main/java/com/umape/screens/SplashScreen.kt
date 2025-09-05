package com.umape.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.utils.Array
import com.badlogic.gdx.utils.ScreenUtils
import com.umape.UmaPeGame

class SplashScreen(private val game: UmaPeGame) : Screen {
    private var animationFrames: Array<Texture>? = null
    private var timer = 0f
    private var animationTimer = 0f
    private var currentFrame = 0

    // Configuración de la animación
    private val FRAME_DURATION = 0.15f // 150ms por frame
    private val SPLASH_TIME = 4.0f // 4 segundos total
    private val TOTAL_FRAMES = 5 // Número de frames de tu animación

    override fun show() {
        // Cargar todos los frames de la animación
        animationFrames = Array<Texture>()

        try {
            // Cargar frames numerados: splash_01.png, splash_02.png, etc.
            for (i in 1..TOTAL_FRAMES) {
                val frameName = String.format("sprites/ui/splash_%02d.png", i)
                animationFrames!!.add(Texture(frameName))
            }
        } catch (e: Exception) {
            // Si no encuentra los frames, usar una imagen estática
            Gdx.app.log("SplashScreen", "No se pudieron cargar frames animados, usando imagen estática")
            animationFrames!!.add(Texture("sprites/ui/splash_logo.png"))
        }
    }

    override fun render(delta: Float) {
        timer += delta
        animationTimer += delta

        // Cambiar frame de animación
        if (animationTimer >= FRAME_DURATION && animationFrames!!.size > 1) {
            animationTimer = 0f
            currentFrame = (currentFrame + 1) % animationFrames!!.size
        }

        // Limpiar pantalla con color negro
        ScreenUtils.clear(0f, 0f, 0f, 1f)

        game.batch.begin()


        // Obtener el frame actual
        val currentTexture = animationFrames!!.get(currentFrame % animationFrames!!.size)


        // Centrar la animación
        val x = ((UmaPeGame.SCREEN_WIDTH - currentTexture.getWidth()) / 2).toFloat()
        val y = ((UmaPeGame.SCREEN_HEIGHT - currentTexture.getHeight()) / 2).toFloat()

        game.batch.draw(currentTexture, x, y)
        game.batch.end()

        // Después del tiempo establecido, ir al login
        if (timer >= SPLASH_TIME) {
            game.setScreen(LoginScreen(game))
        }


        // Saltar splash con cualquier tecla
        if (Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            game.setScreen(LoginScreen(game))
        }
    }

    override fun dispose() {
        if (animationFrames != null) {
            for (frame in animationFrames) {
                frame.dispose()
            }
            animationFrames!!.clear()
        }
    }

    // Métodos obligatorios pero vacíos
    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
}
