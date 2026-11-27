package app.miteve.core.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class JwtDecoderTest {
    private fun b64(s: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray())

    private fun token(payloadJson: String): String =
        b64("{\"alg\":\"none\"}") + "." + b64(payloadJson) + "."

    @Test
    fun `expirado en el pasado`() {
        val past = System.currentTimeMillis() / 1000 - 3600
        assertTrue(JwtDecoder.isExpired(token("{\"exp\":" + past + "}")))
    }

    @Test
    fun `valido en el futuro`() {
        val future = System.currentTimeMillis() / 1000 + 3600
        assertEquals(false, JwtDecoder.isExpired(token("{\"exp\":" + future + "}")))
    }

    @Test
    fun `sin exp no expira`() {
        assertEquals(false, JwtDecoder.isExpired(token("{}")))
    }

    @Test
    fun `token roto se trata como expirado`() {
        assertTrue(JwtDecoder.isExpired("no-es-un-jwt"))
        assertNull(JwtDecoder.userId("no-es-un-jwt"))
    }

    @Test
    fun `lee userId numerico y string`() {
        assertEquals(7L, JwtDecoder.userId(token("{\"id\":7,\"exp\":9999999999}")))
        assertEquals(7L, JwtDecoder.userId(token("{\"sub\":\"7\",\"exp\":9999999999}")))
    }

    @Test
    fun `lee authorities de objetos y de string`() {
        assertEquals(
            listOf("read-admin-page"),
            JwtDecoder.authorities(token("{\"authorities\":[{\"authority\":\"read-admin-page\"}]}")),
        )
        assertEquals(
            listOf("a", "b"),
            JwtDecoder.authorities(token("{\"roles\":\"a b\"}")),
        )
    }
}
