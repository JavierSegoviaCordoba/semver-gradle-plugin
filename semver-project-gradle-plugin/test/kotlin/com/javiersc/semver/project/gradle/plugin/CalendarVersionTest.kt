package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.project.gradle.plugin.internal.calculatedVersion
import io.kotest.matchers.shouldBe
import java.time.YearMonth
import kotlin.test.Test

internal class CalendarVersionTest {

    private val december: YearMonth = YearMonth.of(2026, 12)
    private val january: YearMonth = YearMonth.of(2027, 1)

    @Test
    fun `last tag is a pre-release`() {
        val last = "2026.12.0-alpha.1"

        calver(last, "alpha", december).shouldBe("2026.12.0-alpha.2")
        calver(last, "beta", december).shouldBe("2026.12.0-beta.1")
        calver(last, "rc", december).shouldBe("2026.12.0-rc.1")
        calver(last, "snapshot", december).shouldBe("2026.12.0-SNAPSHOT")
        calver(last, "final", december).shouldBe("2026.12.0")
        calver(last, "auto", december).shouldBe("2026.12.0-alpha.2")

        calver(last, "alpha", january).shouldBe("2027.1.0-alpha.1")
        calver(last, "beta", january).shouldBe("2027.1.0-beta.1")
        calver(last, "rc", january).shouldBe("2027.1.0-rc.1")
        calver(last, "snapshot", january).shouldBe("2027.1.0-SNAPSHOT")
        calver(last, "final", january).shouldBe("2027.1.0")
        calver(last, "auto", january).shouldBe("2027.1.0-alpha.1")
    }

    @Test
    fun `last tag is final`() {
        val last = "2026.12.0"

        calver(last, "alpha", december).shouldBe("2026.12.1-alpha.1")
        calver(last, "beta", december).shouldBe("2026.12.1-beta.1")
        calver(last, "rc", december).shouldBe("2026.12.1-rc.1")
        calver(last, "snapshot", december).shouldBe("2026.12.1-SNAPSHOT")
        calver(last, "final", december).shouldBe("2026.12.1")
        calver(last, "auto", december).shouldBe("2026.12.1")

        calver(last, "alpha", january).shouldBe("2027.1.0-alpha.1")
        calver(last, "beta", january).shouldBe("2027.1.0-beta.1")
        calver(last, "rc", january).shouldBe("2027.1.0-rc.1")
        calver(last, "snapshot", january).shouldBe("2027.1.0-SNAPSHOT")
        calver(last, "final", january).shouldBe("2027.1.0")
        calver(last, "auto", january).shouldBe("2027.1.0")
    }

    @Test
    fun `head month is before the last tag month`() {
        val last = "2027.1.0"

        calver(last, "alpha", december).shouldBe("2027.1.1-alpha.1")
        calver(last, "final", december).shouldBe("2027.1.1")
        calver(last, "auto", december).shouldBe("2027.1.1")
        calver(last, null, december, isCreatingTag = true).shouldBe("2027.1.1")
    }

    @Test
    fun `no stage`() {
        calver("2026.12.0", null, december).shouldBe("2026.12.0.1+b")
        calver("2026.12.0", null, january).shouldBe("2026.12.0.1+b")
        calver("2026.12.0", null, january, isCreatingTag = true).shouldBe("2027.1.0")
    }

    @Test
    fun `no tags`() {
        calver(null, null, december).shouldBe("2026.12.0.0+b")
        calver(null, null, december, isCreatingTag = true).shouldBe("2026.12.0")
        calver(null, "alpha", december).shouldBe("2026.12.0-alpha.1")
        calver(null, "snapshot", december).shouldBe("2026.12.0-SNAPSHOT")
        calver(null, "final", december).shouldBe("2026.12.0")
    }

    private fun calver(
        lastTag: String?,
        stage: String?,
        calendar: YearMonth,
        isCreatingTag: Boolean = false,
    ): String {
        val last: GradleVersion =
            GradleVersion(lastTag ?: "${calendar.year}.${calendar.monthValue}.0")
        return calculatedVersion(
            stageProperty = stage,
            scopeProperty = null,
            isCreatingSemverTag = isCreatingTag,
            lastSemverMajorInCurrentBranch = last.major,
            lastSemverMinorInCurrentBranch = last.minor,
            lastSemverPatchInCurrentBranch = last.patch,
            lastSemverStageInCurrentBranch = last.stage?.name,
            lastSemverNumInCurrentBranch = last.stage?.num,
            versionTagsInCurrentBranch = listOfNotNull(lastTag),
            clean = true,
            checkClean = true,
            lastCommitInCurrentBranch = "b",
            commitsInCurrentBranch = listOf("b", "a"),
            headCommit = "b",
            lastVersionCommitInCurrentBranch = if (lastTag != null) "a" else null,
            calendar = calendar,
        )
    }
}
