package com.example.trackable.ui.screens.loadingscreens

/**
 * Represents a User in the system.
 * Converted from Dart model.
 */
data class User(
    val email: String,
    val role: String,
    val token: String
) {
    companion object {
        fun fromJson(json: Map<String, Any?>): User {
            return User(
                email = json["email"] as? String ?: "",
                role = json["role"] as? String ?: "",
                token = json["token"] as? String ?: ""
            )
        }
    }
}
