package app.miteve.core.analytics

import org.junit.Assert.assertEquals
import org.junit.Test

class CrashReporterTest {
    @Test
    fun `opt-out desactiva sin reventar sin firebase`() {
        val reporter = LogcatCrashReporter()
        assertEquals(true, reporter.enabled)
        reporter.enabled = false
        assertEquals(false, reporter.enabled)
        reporter.enabled = true
        assertEquals(true, reporter.enabled)
    }
}
