package jp.linkserver.beastlocator

import jp.linkserver.goldy.*
import org.junit.Assert.*
import org.junit.Test

/** Host configuration tests. Gold's signature/rotation protocol tests are reused at the pinned SHA. */
class AppUpdateManagerTest {
    @Test fun appProfileUsesCommonCorePolicyAndOneApk() {
        assertEquals(GitHubRepository("Link2011-Act2", "BeastLocator"), ApkUpdateProfile.repository)
        assertEquals(UpdatePolicies.Standard, ApkUpdateProfile.policy)
        assertEquals(ChannelPolicy.InstalledTrack, ApkUpdateProfile.policy.channels)
        assertSame(VersionPolicies.Common, ApkUpdateProfile.policy.versions)
        assertSame(ApkSelectionPolicies.Single, ApkUpdateProfile.selection)
        assertEquals(ReleaseFeed.ListReleases(), ApkUpdateProfile.policy.feed)
    }
    @Test fun downloadConfigurationKeepsStrictBindingAndSizeLimit() {
        val config = ApkUpdateProfile.downloadConfig("1.0.0-RC1")
        assertSame(ApkSelectionPolicies.Single, config.selection)
        assertSame(ApkVersionBindings.Published, config.versionBinding)
        assertEquals(256L * 1024 * 1024, config.maxBytes)
    }
    @Test fun developerOptionsAreGatedByActualInstalledChannel() {
        for (name in listOf(
            "1.0.0-Release", "1.0.0-RC1", "1.0.0-Beta2", "invalid",
            "1.0-Release+intdev", "2.0-Stable-IntDev", "2.0-Release-beta"
        ))
            assertEquals(DeveloperOptions(), updateOptions(name, true, "0.1.0-IntDev", ignoreCheckInterval = true, ignoreIgnoredVersions = true).developer)
    }
    @Test fun intDevPreviewPreservesAllFourIndependentOptionsWithoutChangingApkBinding() {
        val options = updateOptions("1.0.0-IntDev_rev3", true, " 0.1.0-IntDev ", ignoreCheckInterval = true, ignoreIgnoredVersions = true)
        assertTrue(options.developer.ignoreVersionComparison)
        assertTrue(options.developer.ignoreCheckInterval)
        assertTrue(options.developer.ignoreIgnoredVersions)
        assertEquals("0.1.0-IntDev", options.developer.currentVersionOverride)
        assertSame(ApkVersionBindings.Published, ApkUpdateProfile.downloadConfig("1.0.0-IntDev_rev3").versionBinding)
    }
    @Test fun emptyOverrideDoesNotReplaceInstalledVersion() {
        assertNull(updateOptions("1.0.0-IntDev", false, "  ").developer.currentVersionOverride)
        assertFalse(updateOptions("1.0.0-IntDev", false, null).developer.ignoreVersionComparison)
    }
    @Test fun transferExecutionIsSeparateFromLocationAndSound() {
        assertEquals("beast-apk-update-transfer-v1", ApkUpdateProfile.WORK_NAME)
        assertEquals("beast-apk-updates", ApkUpdateProfile.JOB_NAMESPACE)
        assertNotEquals("destination_channel", ApkUpdateProfile.CHANNEL)
        assertNotEquals("sound_monitor_channel", ApkUpdateProfile.CHANNEL)
        assertTrue(ApkUpdateProfile.NOTIFICATION_ID !in setOf(1001, 1514, 1515))
    }
}
