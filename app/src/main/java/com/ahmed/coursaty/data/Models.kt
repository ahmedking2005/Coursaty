package com.ahmed.coursaty.data

/** A course the user follows. [totalLessons] == 0 means "no fixed lesson count". */
data class Course(
    var id: String,
    var title: String,
    var platform: String,
    var link: String,
    var totalLessons: Int,
    var doneLessons: Int,
    var notes: String = "",
    var favourite: Boolean = false,
    var completed: Boolean = false,
    var updatedAt: Long = 0L
)

object Platforms {
    const val YOUTUBE = "youtube"
    const val FREECODECAMP = "freecodecamp"
    const val ROADMAP = "roadmap"
    const val OTHER = "other"

    val ALL = listOf(YOUTUBE, FREECODECAMP, ROADMAP, OTHER)

    fun label(platform: String): String = when (platform) {
        YOUTUBE -> "يوتيوب"
        FREECODECAMP -> "freeCodeCamp"
        ROADMAP -> "roadmap.sh"
        else -> "أخرى"
    }

    fun fromLabel(label: String): String = when (label) {
        "يوتيوب" -> YOUTUBE
        "freeCodeCamp" -> FREECODECAMP
        "roadmap.sh" -> ROADMAP
        else -> OTHER
    }

    fun labels(): List<String> = ALL.map { label(it) }
}

/** One ordered learning path, structure following roadmap.sh. */
data class Roadmap(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val description: String,
    val link: String,
    val accent: Int,
    val steps: List<String>
)

/** One curated catalog entry from roadmap.sh / freeCodeCamp / YouTube. */
data class Suggestion(
    val id: String,
    val title: String,
    val source: String, // Platforms.YOUTUBE / FREECODECAMP / ROADMAP
    val level: String,
    val hours: Int, // 0 = not a fixed-length course (e.g. a channel)
    val link: String,
    val description: String,
    val suggestedLessons: Int = 0
)

/** Pure progress math — kept free of Android APIs so it is unit-testable. */
object Progress {
    fun percent(course: Course): Int {
        if (course.completed) return 100
        if (course.totalLessons <= 0) return 0
        val raw = course.doneLessons * 100 / course.totalLessons
        return raw.coerceIn(0, 100)
    }

    fun isCompleted(course: Course): Boolean =
        course.completed || (course.totalLessons > 0 && course.doneLessons >= course.totalLessons)

    /** 0 = not started, 1 = in progress, 2 = completed. */
    fun status(course: Course): Int = when {
        isCompleted(course) -> 2
        course.doneLessons > 0 -> 1
        else -> 0
    }

    fun statusLabel(course: Course): String = when (status(course)) {
        2 -> "مكتمل"
        1 -> "قيد التعلم"
        else -> "لم يبدأ"
    }

    fun roadmapPercent(doneCount: Int, totalSteps: Int): Int {
        if (totalSteps <= 0) return 0
        return (doneCount * 100 / totalSteps).coerceIn(0, 100)
    }

    /** Checked-step sets persist as "1,4,7" — pure encode/decode, unit-tested. */
    fun encodeChecked(checked: Set<Int>): String =
        checked.sorted().joinToString(",")

    fun decodeChecked(raw: String?): Set<Int> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }
}
