package io.github.bodyaant.expressivebypass

import io.github.bodyaant.expressivebypass.data.manager.GitHubAsset
import io.github.bodyaant.expressivebypass.data.manager.GitHubRelease
import io.github.bodyaant.expressivebypass.ui.components.UpdateDownloadHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateDownloadHelperTest {

    @Test
    fun allowsOfficialGitHubHttpsHosts() {
        assertTrue(
            UpdateDownloadHelper.isAllowedUpdateUrl(
                "https://github.com/bodyaant/Expressive-Bypass/releases/download/v1.1.0/app.apk",
            ),
        )
        assertTrue(
            UpdateDownloadHelper.isAllowedUpdateUrl(
                "https://api.github.com/repos/bodyaant/Expressive-Bypass/releases/latest",
            ),
        )
        assertTrue(
            UpdateDownloadHelper.isAllowedUpdateUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/app.apk",
            ),
        )
        assertTrue(
            UpdateDownloadHelper.isAllowedUpdateUrl(
                "https://githubusercontent.com/bodyaant/Expressive-Bypass/main/app.apk",
            ),
        )
    }

    @Test
    fun rejectsUnsafeOrLookalikeUrls() {
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("http://github.com/bodyaant/Expressive-Bypass"))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("javascript:alert(1)"))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("file:///etc/passwd"))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("https://evilgithub.com/app.apk"))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("https://github.com.evil.com/app.apk"))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl(null))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl(""))
        assertFalse(UpdateDownloadHelper.isAllowedUpdateUrl("   "))
    }

    @Test
    fun prefersApkAssetOverHtmlUrl() {
        val apkAsset = GitHubAsset(
            name = "ExpressiveBypass-v1.1.0.APK",
            browserDownloadUrl = "https://github.com/bodyaant/Expressive-Bypass/releases/download/v1.1.0/ExpressiveBypass-v1.1.0.APK",
            size = 1024L,
        )
        val checksumAsset = GitHubAsset(
            name = "sha256sums.txt",
            browserDownloadUrl = "https://github.com/bodyaant/Expressive-Bypass/releases/download/v1.1.0/sha256sums.txt",
            size = 64L,
        )
        val release = GitHubRelease(
            tagName = "v1.1.0",
            name = "v1.1.0",
            body = null,
            htmlUrl = "https://github.com/bodyaant/Expressive-Bypass/releases/tag/v1.1.0",
            assets = listOf(checksumAsset, apkAsset),
        )

        assertEquals(apkAsset, UpdateDownloadHelper.findApkAsset(release))
        assertEquals(apkAsset.browserDownloadUrl, UpdateDownloadHelper.getDownloadUrl(release))
    }

    @Test
    fun fallsBackToHtmlUrlWhenNoApkAsset() {
        val release = GitHubRelease(
            tagName = "v1.1.0",
            name = "v1.1.0",
            body = null,
            htmlUrl = "https://github.com/bodyaant/Expressive-Bypass/releases/tag/v1.1.0",
            assets = listOf(
                GitHubAsset(
                    name = "notes.txt",
                    browserDownloadUrl = "https://github.com/bodyaant/Expressive-Bypass/releases/download/v1.1.0/notes.txt",
                    size = 12L,
                ),
            ),
        )

        assertNull(UpdateDownloadHelper.findApkAsset(release))
        assertEquals(release.htmlUrl, UpdateDownloadHelper.getDownloadUrl(release))
    }
}
