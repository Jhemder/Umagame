package com.umape.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.utils.ScreenUtils
import com.umape.UmaPeGame
import com.umape.data.DatabaseManager
import com.umape.data.User

class LoginScreen(private val game: UmaPeGame) : Screen, InputProcessor {
    private var backgroundTexture: Texture? = null
    private var font: BitmapFont? = null

    private var username = ""
    private var password = ""
    private var isTypingUsername = true
    private var message: String? = "Ingresa tus datos o presiona G para entrar como invitado"
    private var messageColor: Color? = Color.WHITE

    private var isRegistering = false
    private var confirmPassword = ""
    private var isTypingConfirmPassword = false

    override fun show() {
        backgroundTexture = Texture("sprites/ui/login_bg.png")
        font = BitmapFont()
        Gdx.input.setInputProcessor(this)
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(0.1f, 0.1f, 0.3f, 1f)

        game.batch.begin()

        // Fondo
        game.batch.draw(backgroundTexture, 0f, 0f, UmaPeGame.SCREEN_WIDTH.toFloat(), UmaPeGame.SCREEN_HEIGHT.toFloat())

        // Título
        font!!.color = Color.GOLD
        font!!.draw(game.batch, "UmaPe - Pixel Uma Racing Academy", 200f, 550f)

        // Modo actual
        font!!.color = Color.CYAN
        val mode = if (isRegistering) "REGISTRO" else "LOGIN"
        font!!.draw(game.batch, "Modo: $mode", 200f, 500f)

        // Campos de input
        font!!.color = if (isTypingUsername) Color.YELLOW else Color.WHITE
        font!!.draw(game.batch, "Usuario: $username${if (isTypingUsername) "_" else ""}", 200f, 450f)

        font!!.color = if (!isTypingUsername && !isTypingConfirmPassword) Color.YELLOW else Color.WHITE
        font!!.draw(
            game.batch,
            "Password: ${hidePassword(password)}${if (!isTypingUsername && !isTypingConfirmPassword) "_" else ""}",
            200f,
            420f
        )

        // Campo de confirmación solo en registro
        if (isRegistering) {
            font!!.color = if (isTypingConfirmPassword) Color.YELLOW else Color.WHITE
            font!!.draw(
                game.batch,
                "Confirmar: ${hidePassword(confirmPassword)}${if (isTypingConfirmPassword) "_" else ""}",
                200f,
                390f
            )
        }

        // Mensaje
        font!!.color = messageColor
        font!!.draw(game.batch, message, 200f, 320f)

        // Instrucciones
        font!!.color = Color.LIGHT_GRAY
        font!!.draw(game.batch, "TAB - Cambiar campo", 200f, 250f)
        font!!.draw(game.batch, "ENTER - ${if (isRegistering) "Registrarse" else "Ingresar"}", 200f, 230f)
        font!!.draw(game.batch, "R - Cambiar a ${if (isRegistering) "Login" else "Registro"}", 200f, 210f)
        font!!.draw(game.batch, "G - Entrar como invitado", 200f, 190f)

        game.batch.end()
    }

    private fun hidePassword(pass: String): String {
        return "*".repeat(pass.length)
    }

    private fun handleLogin() {
        if (username.trim().isEmpty()) {
            showMessage("El nombre de usuario no puede estar vacío", Color.RED)
            return
        }

        if (password.length < 4) {
            showMessage("La contraseña debe tener al menos 4 caracteres", Color.RED)
            return
        }

        val dbManager = DatabaseManager.getInstance()
        val user = dbManager.loginUser(username.trim(), password)

        if (user != null) {
            showMessage("¡Login exitoso! Bienvenido ${user.username}", Color.GREEN)
            Thread {
                try {
                    Thread.sleep(1000)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
                Gdx.app.postRunnable {
                    game.setScreen(MenuScreen(game, user))
                }
            }.start()
        } else {
            showMessage("Usuario o contraseña incorrectos", Color.RED)
        }
    }

    private fun handleRegister() {
        if (username.trim().isEmpty()) {
            showMessage("El nombre de usuario no puede estar vacío", Color.RED)
            return
        }

        if (password.length < 4) {
            showMessage("La contraseña debe tener al menos 4 caracteres", Color.RED)
            return
        }

        if (password != confirmPassword) {
            showMessage("Las contraseñas no coinciden", Color.RED)
            return
        }

        val dbManager = DatabaseManager.getInstance()

        if (dbManager.registerUser(username.trim(), password)) {
            showMessage("¡Usuario registrado exitosamente! Ahora puedes hacer login", Color.GREEN)
            isRegistering = false
            confirmPassword = ""
        } else {
            showMessage("Error: El usuario ya existe", Color.RED)
        }
    }

    private fun showMessage(msg: String?, color: Color?) {
        message = msg
        messageColor = color
    }

    // InputProcessor methods
    override fun keyDown(keycode: Int): Boolean = false

    override fun keyUp(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.TAB -> if (isRegistering) {
                if (isTypingUsername) {
                    isTypingUsername = false
                    isTypingConfirmPassword = false
                } else if (!isTypingConfirmPassword) {
                    isTypingConfirmPassword = true
                } else {
                    isTypingUsername = true
                    isTypingConfirmPassword = false
                }
            } else {
                isTypingUsername = !isTypingUsername
            }

            Input.Keys.ENTER -> if (isRegistering) handleRegister() else handleLogin()

            Input.Keys.R -> {
                isRegistering = !isRegistering
                confirmPassword = ""
                isTypingConfirmPassword = false
                message = if (isRegistering) "Modo registro activado" else "Modo login activado"
                messageColor = Color.CYAN
            }

            Input.Keys.G -> {
                val guestUser = User("Invitado", "")
                guestUser.id = -1
                game.setScreen(MenuScreen(game, guestUser))
            }
        }
        return true
    }

    override fun keyTyped(character: Char): Boolean {
        if (character == '\b') {
            if (isTypingUsername && username.isNotEmpty()) {
                username = username.dropLast(1)
            } else if (!isTypingUsername && !isTypingConfirmPassword && password.isNotEmpty()) {
                password = password.dropLast(1)
            } else if (isTypingConfirmPassword && confirmPassword.isNotEmpty()) {
                confirmPassword = confirmPassword.dropLast(1)
            }
        } else if (Character.isLetterOrDigit(character) || character == '_' || character == '-') {
            if (isTypingUsername && username.length < 15) {
                username += character
            } else if (!isTypingUsername && !isTypingConfirmPassword && password.length < 20) {
                password += character
            } else if (isTypingConfirmPassword && confirmPassword.length < 20) {
                confirmPassword += character
            }
        }
        return true
    }

    override fun dispose() {
        backgroundTexture?.dispose()
        font?.dispose()
    }

    // Otros métodos de InputProcessor
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean = false
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean = false
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean = false
    override fun scrolled(amountX: Float, amountY: Float): Boolean = false

    // Métodos de Screen
    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {
        Gdx.input.setInputProcessor(null)
    }
}
