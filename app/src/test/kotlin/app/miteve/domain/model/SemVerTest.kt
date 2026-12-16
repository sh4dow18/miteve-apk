package app.miteve.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerTest {
    @Test
    fun `compares major minor patch numerically`() {
        assertTrue(SemVer.isNewer("1.10.0", "1.9.9"))
        assertTrue(SemVer.isNewer("2.0.0", "1.99.99"))
        assertTrue(SemVer.isNewer("1.2.4", "1.2.3"))
        assertFalse(SemVer.isNewer("1.2.3", "1.2.3"))
        assertFalse(SemVer.isNewer("1.2.2", "1.2.3"))
    }

    @Test
    fun `strips leading v`() {
        assertTrue(SemVer.isNewer("v1.1.0", "1.0.0"))
        assertEquals("1.1.0", SemVer.versionOrNull("v1.1.0"))
    }

    @Test
    fun `ignores non semver tags`() {
        assertFalse(SemVer.isNewer("latest", "1.0.0"))
        assertFalse(SemVer.isNewer("v1.2", "1.0.0"))
        assertFalse(SemVer.isNewer("1.2.3-beta", "1.0.0"))
        assertNull(SemVer.versionOrNull("release-1"))
    }
}
