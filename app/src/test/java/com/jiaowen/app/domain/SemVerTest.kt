package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerTest {

    @Test
    fun `parses standard and prefixed versions`() {
        assertEquals(SemVer(1, 2, 3), VersionComparator.parse("1.2.3"))
        assertEquals(SemVer(1, 2, 3), VersionComparator.parse("v1.2.3"))
        assertEquals(SemVer(1, 2, 3), VersionComparator.parse(" V1.2.3 "))
        assertEquals(SemVer(1, 2, 0), VersionComparator.parse("1.2"))
        assertEquals(SemVer(2, 0, 0), VersionComparator.parse("v2"))
    }

    @Test
    fun `parses pre-release and ignores build metadata`() {
        val parsed = VersionComparator.parse("1.2.3-rc.1+build.20261221")
        assertEquals(SemVer(1, 2, 3, "rc.1"), parsed)
        assertEquals(SemVer(1, 2, 3), VersionComparator.parse("1.2.3+meta"))
        assertEquals(SemVer(1, 0, 0, "debug"), VersionComparator.parse("1.0.0-debug"))
    }

    @Test
    fun `rejects invalid versions`() {
        assertNull(VersionComparator.parse(""))
        assertNull(VersionComparator.parse("abc"))
        assertNull(VersionComparator.parse("v"))
        assertNull(VersionComparator.parse("1.2.3.4"))
        assertNull(VersionComparator.parse("1..2"))
        assertNull(VersionComparator.parse("1.2.3-"))
        assertNull(VersionComparator.parse("99999999999999999999.0.0"))
        assertNull(VersionComparator.parse("1.2.3 beta"))
    }

    @Test
    fun `orders numeric components`() {
        assertTrue(SemVer(1, 0, 0) < SemVer(1, 0, 1))
        assertTrue(SemVer(1, 0, 1) < SemVer(1, 1, 0))
        assertTrue(SemVer(1, 1, 0) < SemVer(2, 0, 0))
        assertTrue(SemVer(1, 2, 3) < SemVer(1, 10, 0))
        assertEquals(0, SemVer(1, 2, 3).compareTo(SemVer(1, 2, 3)))
    }

    @Test
    fun `orders pre-release identifiers per semver precedence`() {
        val ordered = listOf(
            "1.0.0-alpha",
            "1.0.0-alpha.1",
            "1.0.0-alpha.beta",
            "1.0.0-beta",
            "1.0.0-beta.2",
            "1.0.0-beta.11",
            "1.0.0-rc.1",
            "1.0.0",
        ).map { requireNotNull(VersionComparator.parse(it)) }
        for (index in 0 until ordered.lastIndex) {
            assertTrue("${ordered[index]} < ${ordered[index + 1]}", ordered[index] < ordered[index + 1])
        }
    }

    @Test
    fun `isNewer compares latest tag against current version`() {
        assertTrue(VersionComparator.isNewer("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewer("v1.2.0", "1.1.9"))
        assertTrue(VersionComparator.isNewer("2.0.0", "1.99.99"))
        // debug 构建带 -debug 预发布后缀：同版本正式版应被视为更新
        assertTrue(VersionComparator.isNewer("v1.0.0", "1.0.0-debug"))
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v0.9.9", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.0.1"))
        assertFalse(VersionComparator.isNewer("not-a-version", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v1.0.1", "not-a-version"))
    }
}
