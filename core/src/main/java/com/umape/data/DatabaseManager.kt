package com.umape.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.sql.Database
import com.badlogic.gdx.sql.DatabaseCursor
import com.badlogic.gdx.sql.DatabaseFactory
import com.badlogic.gdx.sql.SQLiteGdxException

class DatabaseManager private constructor() {
    private var database: Database? = null
    private val DB_NAME = "umape_users.db"
    private val DB_VERSION = 1

    init {
        initDatabase()
    }

    private fun initDatabase() {
        try {
            database = DatabaseFactory.getNewDatabase(DB_NAME, DB_VERSION, null, null)
            database?.openOrCreateDatabase()
            createTables()
            Gdx.app.log("Database", "Base de datos inicializada correctamente")
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error inicializando base de datos: ${e.message}")
        }
    }

    private fun createTables() {
        try {
            val createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL,
                    trainer_level INTEGER DEFAULT 1,
                    coins INTEGER DEFAULT 1000,
                    tickets INTEGER DEFAULT 10,
                    language TEXT DEFAULT 'es',
                    created_at TEXT,
                    last_login TEXT
                )
            """.trimIndent()

            database?.execSQL(createUsersTable)
            Gdx.app.log("Database", "Tabla 'users' creada/verificada")
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error creando tablas: ${e.message}")
        }
    }

    fun registerUser(username: String, password: String): Boolean {
        try {
            if (userExists(username)) {
                Gdx.app.log("Database", "Usuario ya existe: $username")
                return false
            }

            val newUser = User(username, hashPassword(password))

            val insertSQL = """
                INSERT INTO users
                (username, password, trainer_level, coins, tickets, language, created_at, last_login)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()

            database?.execSQL(
                insertSQL, arrayOf(
                    newUser.username,
                    newUser.password,
                    newUser.trainerLevel,
                    newUser.coins,
                    newUser.tickets,
                    newUser.language,
                    newUser.createdAt,
                    newUser.lastLogin
                )
            )

            Gdx.app.log("Database", "Usuario registrado: $username")
            return true
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error registrando usuario: ${e.message}")
            return false
        }
    }

    fun loginUser(username: String, password: String): User? {
        try {
            val hashedPassword = hashPassword(password)
            val query = "SELECT * FROM users WHERE username = ? AND password = ?"

            val cursor: DatabaseCursor = database!!.rawQuery(query, arrayOf(username, hashedPassword))

            if (cursor.next()) {
                val user = User()
                user.id = cursor.getInt("id")
                user.username = cursor.getString("username")
                user.password = cursor.getString("password")
                user.trainerLevel = cursor.getInt("trainer_level")
                user.coins = cursor.getInt("coins")
                user.tickets = cursor.getInt("tickets")
                user.language = cursor.getString("language")
                user.createdAt = cursor.getString("created_at")
                user.lastLogin = cursor.getString("last_login")

                updateLastLogin(user.id)
                cursor.close()

                Gdx.app.log("Database", "Login exitoso: $username")
                return user
            }

            cursor.close()
            Gdx.app.log("Database", "Login fallido: $username")
            return null
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error en login: ${e.message}")
            return null
        }
    }

    fun userExists(username: String): Boolean {
        try {
            val query = "SELECT COUNT(*) FROM users WHERE username = ?"
            val cursor: DatabaseCursor = database!!.rawQuery(query, arrayOf(username))

            if (cursor.next()) {
                val count = cursor.getInt(0)
                cursor.close()
                return count > 0
            }

            cursor.close()
            return false
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error verificando usuario: ${e.message}")
            return false
        }
    }

    private fun updateLastLogin(userId: Int) {
        try {
            val updateSQL = "UPDATE users SET last_login = ? WHERE id = ?"
            val currentTime = System.currentTimeMillis().toString()
            database?.execSQL(updateSQL, arrayOf(currentTime, userId))
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error actualizando last_login: ${e.message}")
        }
    }

    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }

    fun updateUserCoins(userId: Int, newCoins: Int) {
        try {
            val updateSQL = "UPDATE users SET coins = ? WHERE id = ?"
            database?.execSQL(updateSQL, arrayOf(newCoins, userId))
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error actualizando coins: ${e.message}")
        }
    }

    fun updateUserLevel(userId: Int, newLevel: Int) {
        try {
            val updateSQL = "UPDATE users SET trainer_level = ? WHERE id = ?"
            database?.execSQL(updateSQL, arrayOf(newLevel, userId))
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error actualizando level: ${e.message}")
        }
    }

    fun closeDatabase() {
        try {
            database?.closeDatabase()
            Gdx.app.log("Database", "Base de datos cerrada")
        } catch (e: SQLiteGdxException) {
            Gdx.app.error("Database", "Error cerrando base de datos: ${e.message}")
        }
    }

    companion object {
        private var instance: DatabaseManager? = null

        fun getInstance(): DatabaseManager {
            if (instance == null) {
                instance = DatabaseManager()
            }
            return instance!!
        }
    }
}
