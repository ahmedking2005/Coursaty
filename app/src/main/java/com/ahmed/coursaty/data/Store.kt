package com.ahmed.coursaty.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Local-only persistence: SharedPreferences holding JSON. No account, no server. */
class Store(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---------- courses ----------

    fun loadCourses(): MutableList<Course> {
        val raw = prefs.getString(KEY_COURSES, null) ?: return mutableListOf()
        return parseCourses(raw)
    }

    fun saveCourses(courses: List<Course>) {
        prefs.edit().putString(KEY_COURSES, coursesToJson(courses)).apply()
    }

    fun addCourse(course: Course): Course {
        val courses = loadCourses()
        courses.add(0, course)
        saveCourses(courses)
        return course
    }

    fun updateCourse(course: Course) {
        val courses = loadCourses()
        val idx = courses.indexOfFirst { it.id == course.id }
        if (idx >= 0) {
            course.updatedAt = System.currentTimeMillis()
            courses[idx] = course
            saveCourses(courses)
        }
    }

    fun deleteCourse(id: String) {
        saveCourses(loadCourses().filter { it.id != id })
    }

    // ---------- roadmap checklist state ----------

    fun checkedSteps(roadmapId: String): Set<Int> {
        val all = prefs.getString(KEY_ROADMAPS, null) ?: return emptySet()
        return try {
            val obj = JSONObject(all)
            Progress.decodeChecked(obj.optString(roadmapId, ""))
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun setStepChecked(roadmapId: String, stepIndex: Int, checked: Boolean) {
        val current = checkedSteps(roadmapId).toMutableSet()
        if (checked) current.add(stepIndex) else current.remove(stepIndex)
        val obj = try {
            JSONObject(prefs.getString(KEY_ROADMAPS, null) ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }
        obj.put(roadmapId, Progress.encodeChecked(current))
        prefs.edit().putString(KEY_ROADMAPS, obj.toString()).apply()
    }

    // ---------- theme ----------

    /** 0 = follow system, 1 = light, 2 = dark. */
    var themeMode: Int
        get() = prefs.getInt(KEY_THEME, 0)
        set(value) = prefs.edit().putInt(KEY_THEME, value).apply()

    companion object {
        private const val PREFS = "coursaty_store"
        private const val KEY_COURSES = "courses_json"
        private const val KEY_ROADMAPS = "roadmaps_checked"
        private const val KEY_THEME = "theme_mode"

        fun newId(): String = UUID.randomUUID().toString()

        // Pure (de)serialization — unit-tested round-trip.
        fun courseToJson(c: Course): JSONObject = JSONObject().apply {
            put("id", c.id)
            put("title", c.title)
            put("platform", c.platform)
            put("link", c.link)
            put("total", c.totalLessons)
            put("done", c.doneLessons)
            put("notes", c.notes)
            put("fav", c.favourite)
            put("completed", c.completed)
            put("updated", c.updatedAt)
        }

        fun courseFromJson(o: JSONObject): Course = Course(
            id = o.optString("id", newId()),
            title = o.optString("title", ""),
            platform = o.optString("platform", Platforms.OTHER),
            link = o.optString("link", ""),
            totalLessons = o.optInt("total", 0),
            doneLessons = o.optInt("done", 0),
            notes = o.optString("notes", ""),
            favourite = o.optBoolean("fav", false),
            completed = o.optBoolean("completed", false),
            updatedAt = o.optLong("updated", 0L)
        )

        fun coursesToJson(courses: List<Course>): String {
            val arr = JSONArray()
            courses.forEach { arr.put(courseToJson(it)) }
            return arr.toString()
        }

        fun parseCourses(raw: String): MutableList<Course> {
            val out = mutableListOf<Course>()
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    out.add(courseFromJson(arr.getJSONObject(i)))
                }
            } catch (e: Exception) {
                // Corrupt storage must never crash the app; start clean.
                return mutableListOf()
            }
            return out
        }
    }
}
