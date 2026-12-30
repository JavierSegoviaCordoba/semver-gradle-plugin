package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.declarative.dsl.VersionPart
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class VersionConditionTest {

    private val version = GradleVersion("1.2.3-alpha.4+meta")

    @Test
    fun `GIVEN the text of the version WHEN matching THEN every check must match`() {
        VersionCondition.Version(TextMatcher(startsWith = "1.", endsWith = "meta"))
            .matches(version) shouldBe true
        VersionCondition.Version(TextMatcher(startsWith = "1.", endsWith = "other"))
            .matches(version) shouldBe false
        VersionCondition.Version(TextMatcher(equalTo = "1.2.3")).matches(version) shouldBe false
        VersionCondition.Version(TextMatcher(contains = "alpha")).matches(version) shouldBe true
    }

    @Test
    fun `GIVEN a regular expression WHEN matching THEN it matches the whole text`() {
        TextMatcher(regex = Regex("dev")).matches("2.4.0-dev") shouldBe false
        TextMatcher(regex = Regex(".*-(?i)DEV")).matches("2.4.0-dev") shouldBe true
    }

    @Test
    fun `GIVEN the parts of the version WHEN matching THEN they are compared`() {
        VersionCondition.PartEqualTo(VersionPart.major, "1").matches(version) shouldBe true
        VersionCondition.PartEqualTo(VersionPart.minor, "1").matches(version) shouldBe false
        VersionCondition.PartEqualTo(VersionPart.patch, "3").matches(version) shouldBe true
        VersionCondition.StageName("alpha").matches(version) shouldBe true
        VersionCondition.StageNumber(5).matches(version) shouldBe false
    }

    @Test
    fun `GIVEN the parts that the version has WHEN matching THEN the missing ones do not match`() {
        VersionCondition.HasPart(VersionPart.stage).matches(version) shouldBe true
        VersionCondition.HasPart(VersionPart.metadata).matches(version) shouldBe true
        VersionCondition.HasPart(VersionPart.commits).matches(version) shouldBe false
        VersionCondition.HasPart(VersionPart.hash).matches(version) shouldBe false
    }

    @Test
    fun `GIVEN an external value WHEN matching THEN it has to exist`() {
        VersionCondition.ExternalValue("true", TextMatcher()).matches(version) shouldBe true
        VersionCondition.ExternalValue(null, TextMatcher()).matches(version) shouldBe false
        VersionCondition.ExternalValue("true", TextMatcher(equalTo = "false"))
            .matches(version) shouldBe false
    }
}
