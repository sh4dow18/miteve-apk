package app.miteve.core.auth

import java.util.Base64

object JwtDecoder {
    fun userId(token: String): Long? {
        val payload = decodePayload(token) ?: return null
        readLong(payload, "id")?.let { return it }
        return readString(payload, "sub")?.toLongOrNull()
    }

    fun authorities(token: String): List<String> {
        val payload = decodePayload(token) ?: return emptyList()
        readQuotedString(payload, "authorities")?.let { raw ->
            return raw.split(" ").filter { it.isNotBlank() }
        }
        readQuotedString(payload, "roles")?.let { raw ->
            return raw.split(" ").filter { it.isNotBlank() }
        }
        val arrayBody = readArrayBody(payload, "authorities") ?: readArrayBody(payload, "roles")
        if (arrayBody != null) {
            val fromObjects = Regex("\"authority\"\\s*:\\s*\"([^\"]*)\"")
                .findAll(arrayBody)
                .map { it.groupValues[1] }
                .filter { it.isNotBlank() }
                .toList()
            if (fromObjects.isNotEmpty()) {
                return fromObjects
            }
            return Regex("\"([^\"]+)\"")
                .findAll(arrayBody)
                .map { it.groupValues[1] }
                .filter { it.isNotBlank() }
                .toList()
        }
        return emptyList()
    }

    fun isAdmin(token: String): Boolean = authorities(token).contains("read-admin-page")

    fun isExpired(token: String, leewaySeconds: Long = 30): Boolean {
        val payload = decodePayload(token) ?: return true
        val exp = readLong(payload, "exp") ?: return false
        if (exp <= 0) {
            return false
        }
        return exp * 1000 < System.currentTimeMillis() + leewaySeconds * 1000
    }

    private fun decodePayload(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) {
                return null
            }
            var payload = parts[1]
            repeat((4 - payload.length % 4) % 4) { payload += "=" }
            String(Base64.getUrlDecoder().decode(payload), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    private fun readLong(json: String, key: String): Long? =
        Regex("\"" + Regex.escape(key) + "\"\\s*:\\s*(-?\\d+)")
            .find(json)
            ?.groupValues
            ?.getOrNull(1)
            ?.toLongOrNull()

    private fun readString(json: String, key: String): String? =
        readQuotedString(json, key)

    private fun readQuotedString(json: String, key: String): String? =
        Regex("\"" + Regex.escape(key) + "\"\\s*:\\s*\"([^\"]*)\"")
            .find(json)
            ?.groupValues
            ?.getOrNull(1)

    private fun readArrayBody(json: String, key: String): String? {
        val start = Regex("\"" + Regex.escape(key) + "\"\\s*:\\s*\\[").find(json) ?: return null
        var depth = 0
        for (i in start.range.last + 1..json.length) {
            when (json.getOrNull(i)) {
                '[' -> depth++
                ']' -> if (depth == 0) {
                    return json.substring(start.range.last + 1, i)
                } else {
                    depth--
                }
            }
        }
        return null
    }
}
