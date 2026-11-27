package app.miteve.core.auth

import android.util.Base64
import org.json.JSONObject

object JwtDecoder {
    fun userId(token: String): Long? {
        val payload = decodePayload(token) ?: return null
        val id = payload.opt("id") ?: payload.opt("sub") ?: return null
        return when (id) {
            is Number -> id.toLong()
            is String -> id.toLongOrNull()
            else -> null
        }
    }

    fun authorities(token: String): List<String> {
        val payload = decodePayload(token) ?: return emptyList()
        val raw = payload.opt("authorities") ?: payload.opt("roles") ?: return emptyList()
        return when (raw) {
            is String -> raw.split(" ")
            is org.json.JSONArray -> List(raw.length()) { raw.optString(it) }
            else -> emptyList()
        }
    }

    fun isAdmin(token: String): Boolean = authorities(token).contains("read-admin-page")

    private fun decodePayload(token: String): JSONObject? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) {
                return null
            }
            var payload = parts[1].replace("-", "+").replace("_", "/")
            repeat((4 - payload.length % 4) % 4) { payload += "=" }
            val bytes = Base64.decode(payload, Base64.DEFAULT)
            JSONObject(String(bytes, Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }
}
