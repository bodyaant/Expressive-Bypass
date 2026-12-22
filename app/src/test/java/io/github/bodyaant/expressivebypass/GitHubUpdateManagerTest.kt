package io.github.bodyaant.expressivebypass

import io.github.bodyaant.expressivebypass.data.manager.GitHubUpdateManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateManagerTest {

    private val manager = GitHubUpdateManager()

    @Test
    fun comparesCoreSemVerAndPrefixes() {
        assertTrue(manager.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(manager.isNewerVersion("1.1.0", "v1.0.9"))
        assertTrue(manager.isNewerVersion("2.0", "1.9.9"))
        assertTrue(manager.isNewerVersion("vv1.2.0", "1.1.9"))
        assertFalse(manager.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(manager.isNewerVersion("1.0", "1.0.0"))
        assertFalse(manager.isNewerVersion("0.9.9", "1.0.0"))
    }

    @Test
    fun comparesPreReleaseAndDebugVersions() {
        assertTrue(manager.isNewerVersion("1.0.0", "1.0.0-debug"))
        assertTrue(manager.isNewerVersion("1.0.0-beta.1", "1.0.0-alpha.2"))
        assertTrue(manager.isNewerVersion("1.0.0-alpha.10", "1.0.0-alpha.2"))
        assertTrue(manager.isNewerVersion("1.0.0-alpha.1", "1.0.0-1"))
        assertFalse(manager.isNewerVersion("1.0.0-rc.1", "1.0.0"))
        assertFalse(manager.isNewerVersion("1.0.0-alpha.1", "1.0.0-beta.1"))
    }

    @Test
    fun rejectsMalformedVersions() {
        assertFalse(manager.isNewerVersion("", "1.0.0"))
        assertFalse(manager.isNewerVersion("v", "1.0.0"))
        assertFalse(manager.isNewerVersion("latest", "1.0.0"))
        assertFalse(manager.isNewerVersion("1.2.0", "invalid"))
    }
}
