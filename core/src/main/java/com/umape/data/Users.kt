package com.umape.data

class User {
    // Getters y Setters
    var id: Int = 0
    var username: String? = null
    var password: String? = null
    var trainerLevel: Int = 0
    var coins: Int = 0
    var tickets: Int = 0
    var language: String? = null
    var createdAt: String? = null
    var lastLogin: String? = null

    // Constructor vacío
    constructor()

    // Constructor completo
    constructor(username: String?, password: String?) {
        this.username = username
        this.password = password
        this.trainerLevel = 1
        this.coins = 1000 // Coins iniciales
        this.tickets = 10 // Tickets iniciales
        this.language = "es" // Español por defecto
        this.createdAt = this.currentTimestamp
        this.lastLogin = this.currentTimestamp
    }

    private val currentTimestamp: String
        get() = System.currentTimeMillis().toString()

    override fun toString(): String {
        return "User{" +
            "username='" + username + '\'' +
            ", trainerLevel=" + trainerLevel +
            ", coins=" + coins +
            ", tickets=" + tickets +
            '}'
    }
}
