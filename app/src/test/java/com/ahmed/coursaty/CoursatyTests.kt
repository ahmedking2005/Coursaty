package com.ahmed.coursaty

import com.ahmed.coursaty.data.Catalog
import com.ahmed.coursaty.data.Course
import com.ahmed.coursaty.data.Platforms
import com.ahmed.coursaty.data.Progress
import com.ahmed.coursaty.data.Store
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class ProgressTest {

    private fun course(total: Int, done: Int, completed: Boolean = false) = Course(
        id = "t", title = "x", platform = Platforms.YOUTUBE, link = "",
        totalLessons = total, doneLessons = done, completed = completed
    )

    @Test
    fun percent_basic() {
        assertEquals(25, Progress.percent(course(20, 5)))
        assertEquals(100, Progress.percent(course(20, 20)))
        assertEquals(0, Progress.percent(course(20, 0)))
    }

    @Test
    fun percent_clampsAndZeroTotal() {
        assertEquals(100, Progress.percent(course(10, 15)))
        assertEquals(0, Progress.percent(course(0, 7)))
        assertEquals(100, Progress.percent(course(0, 0, completed = true)))
    }

    @Test
    fun status_flow() {
        assertEquals(0, Progress.status(course(10, 0)))
        assertEquals(1, Progress.status(course(10, 3)))
        assertEquals(2, Progress.status(course(10, 10)))
        assertEquals(2, Progress.status(course(0, 0, completed = true)))
        assertTrue(Progress.isCompleted(course(5, 5)))
        assertFalse(Progress.isCompleted(course(5, 4)))
    }

    @Test
    fun roadmapPercent_math() {
        assertEquals(50, Progress.roadmapPercent(5, 10))
        assertEquals(0, Progress.roadmapPercent(0, 10))
        assertEquals(100, Progress.roadmapPercent(10, 10))
        assertEquals(0, Progress.roadmapPercent(3, 0))
    }
}

class ChecklistStateTest {

    @Test
    fun encodeDecode_roundTrip() {
        val original = setOf(0, 3, 7, 12)
        assertEquals(original, Progress.decodeChecked(Progress.encodeChecked(original)))
    }

    @Test
    fun decode_toleratesGarbage() {
        assertEquals(emptySet<Int>(), Progress.decodeChecked(null))
        assertEquals(emptySet<Int>(), Progress.decodeChecked(""))
        assertEquals(setOf(2, 5), Progress.decodeChecked("2, x, 5,"))
    }

    @Test
    fun encode_isSortedStable() {
        assertEquals("1,4,9", Progress.encodeChecked(setOf(9, 1, 4)))
        assertEquals("", Progress.encodeChecked(emptySet()))
    }
}

class CourseSerializationTest {

    @Test
    fun roundTrip_preservesAllFields() {
        val c = Course(
            id = "abc-123", title = "كورس JavaScript", platform = Platforms.FREECODECAMP,
            link = "https://www.freecodecamp.org/learn", totalLessons = 40, doneLessons = 13,
            notes = "ملاحظة مهمة: راجع الدوال", favourite = true, completed = false,
            updatedAt = 123456789L
        )
        val back = Store.courseFromJson(Store.courseToJson(c))
        assertEquals(c, back)
    }

    @Test
    fun listRoundTrip() {
        val list = listOf(
            Course("1", "أ", Platforms.YOUTUBE, "https://www.youtube.com/@freecodecamp", 0, 3),
            Course("2", "ب", Platforms.ROADMAP, "https://roadmap.sh/frontend", 10, 10, completed = true)
        )
        val back = Store.parseCourses(Store.coursesToJson(list))
        assertEquals(list, back)
    }

    @Test
    fun parse_toleratesCorruptJson() {
        assertTrue(Store.parseCourses("not json at all").isEmpty())
        assertTrue(Store.parseCourses("").isEmpty())
    }
}

class CatalogIntegrityTest {

    @Test
    fun roadmaps_complete() {
        assertTrue("at least 8 roadmaps", Catalog.ROADMAPS.size >= 8)
        val ids = Catalog.ROADMAPS.map { it.id }
        assertEquals("unique ids", ids.size, ids.toSet().size)
        for (rm in Catalog.ROADMAPS) {
            assertTrue("${rm.id} has 8..14 steps", rm.steps.size in 8..14)
            assertTrue("${rm.id} steps non-blank", rm.steps.all { it.isNotBlank() })
            assertTrue("${rm.id} title non-blank", rm.titleAr.isNotBlank())
        }
    }

    @Test
    fun roadmapLinks_areOfficialHttps() {
        for (rm in Catalog.ROADMAPS) {
            val uri = URI(rm.link)
            assertEquals("https", uri.scheme)
            assertEquals("roadmap.sh", uri.host)
        }
    }

    @Test
    fun suggestions_complete() {
        assertTrue("at least 20 suggestions", Catalog.SUGGESTIONS.size >= 20)
        val sources = Catalog.SUGGESTIONS.map { it.source }.toSet()
        assertTrue(sources.contains(Platforms.ROADMAP))
        assertTrue(sources.contains(Platforms.FREECODECAMP))
        assertTrue(sources.contains(Platforms.YOUTUBE))
        for (s in Catalog.SUGGESTIONS) {
            val uri = URI(s.link)
            assertEquals("${s.id} is https", "https", uri.scheme)
            assertTrue("${s.id} has a host", !uri.host.isNullOrBlank())
            assertTrue("${s.id} title non-blank", s.title.isNotBlank())
            assertTrue("${s.id} level non-blank", s.level.isNotBlank())
        }
    }

    @Test
    fun suggestionHosts_areOfficialOnly() {
        val allowed = setOf("roadmap.sh", "www.freecodecamp.org", "www.youtube.com")
        for (s in Catalog.SUGGESTIONS) {
            assertTrue("${s.id} host ${URI(s.link).host} allowed", allowed.contains(URI(s.link).host))
        }
    }
}
