package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.declarative.dsl.VersionPart
import com.javiersc.semver.declarative.gradle.plugin.internal.rules.VersionValue.Literal
import com.javiersc.semver.declarative.gradle.plugin.internal.rules.VersionValue.Property
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test
import org.gradle.api.GradleException

internal class RulesVersionMapperTest {

    private val scope: Set<VersionPart> =
        setOf(VersionPart.major, VersionPart.minor, VersionPart.patch)

    private val matching: VersionCondition = VersionCondition.HasPart(VersionPart.major)

    private val notMatching: VersionCondition = VersionCondition.HasPart(VersionPart.metadata)

    @Test
    fun `GIVEN no rules WHEN mapping THEN the version is the same`() {
        map("1.2.3-alpha.1") shouldBe "1.2.3-alpha.1"
    }

    @Test
    fun `GIVEN a rule without conditions WHEN mapping THEN it is applied`() {
        map("1.2.3", VersionRule(change = metadata("a"))) shouldBe "1.2.3+a"
    }

    @Test
    fun `GIVEN several rules that match WHEN mapping THEN only the first one is applied`() {
        map(
            "1.2.3",
            VersionRule(all = listOf(notMatching), change = metadata("a")),
            VersionRule(all = listOf(matching), change = metadata("b")),
            VersionRule(change = metadata("c")),
        ) shouldBe "1.2.3+b"
    }

    @Test
    fun `GIVEN all, any and none WHEN matching THEN every group must match`() {
        val version = GradleVersion("1.2.3")
        val rule = VersionRule(change = VersionChange())

        rule.copy(all = listOf(matching, notMatching)).matches(version) shouldBe false
        rule.copy(any = listOf(matching, notMatching)).matches(version) shouldBe true
        rule.copy(any = listOf(notMatching)).matches(version) shouldBe false
        rule.copy(none = listOf(notMatching)).matches(version) shouldBe true
        rule.copy(all = listOf(matching), none = listOf(matching)).matches(version) shouldBe false
        rule.copy(all = listOf(notMatching), any = listOf(matching)).matches(version) shouldBe false
    }

    @Test
    fun `GIVEN the parts to keep WHEN mapping THEN the rest are removed`() {
        map("1.2.3-alpha.4", VersionRule(change = VersionChange(keep = scope))) shouldBe "1.2.3"
        map("1.2.3-SNAPSHOT", VersionRule(change = metadata("a", "SNAPSHOT").copy(keep = scope)))
            .shouldBe("1.2.3+a-SNAPSHOT")
        map("1.2.3.5+1a2b3c4", VersionRule(change = VersionChange(keep = scope))) shouldBe "1.2.3"
    }

    @Test
    fun `GIVEN a new stage WHEN mapping THEN its number is the calculated one by default`() {
        val beta = VersionChange(stageName = Literal("beta"))

        map("1.2.3-alpha.4", VersionRule(change = beta)) shouldBe "1.2.3-beta.4"
        map("1.2.3-alpha.4", VersionRule(change = beta.copy(stageNumber = Literal("7"))))
            .shouldBe("1.2.3-beta.7")
        map(
                "1.2.3-alpha.4",
                VersionRule(change = VersionChange(stageName = Literal("SNAPSHOT"))),
            )
            .shouldBe("1.2.3-SNAPSHOT")
    }

    @Test
    fun `GIVEN a required part that is not kept WHEN mapping THEN it fails`() {
        val change = VersionChange(keep = scope - VersionPart.minor)

        shouldThrow<GradleException> { map("1.2.3", VersionRule(change = change)) }
            .message
            .shouldContain("'minor' is required in a version")
        map("1.2.3", VersionRule(change = change.copy(minor = Literal("8")))) shouldBe "1.8.3"
    }

    @Test
    fun `GIVEN a Gradle property that does not exist WHEN mapping THEN it fails`() {
        val change = VersionChange(metadata = listOf(Property("kotlinVersion", null)))

        shouldThrow<GradleException> { map("1.2.3", VersionRule(change = change)) }
            .message
            .shouldContain("'kotlinVersion' is used in 'mapVersions' but it does not exist")
    }

    @Test
    fun `GIVEN a Gradle property that is not a number WHEN mapping THEN it fails`() {
        val change = VersionChange(major = Property("newMajor", "one"))

        shouldThrow<GradleException> { map("1.2.3", VersionRule(change = change)) }
            .message
            .shouldContain("'newMajor' is used as a number")
    }

    private fun metadata(vararg values: String): VersionChange =
        VersionChange(metadata = values.map(::Literal))

    private fun map(version: String, vararg rules: VersionRule): String =
        RulesVersionMapper(rules.toList()).map(GradleVersion(version))
}
