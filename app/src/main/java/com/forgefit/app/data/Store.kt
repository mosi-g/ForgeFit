package com.forgefit.app.data

import android.content.Context
import com.forgefit.app.domain.ActivityLevel
import com.forgefit.app.domain.Equipment
import com.forgefit.app.domain.Experience
import com.forgefit.app.domain.Goal
import com.forgefit.app.domain.HistoryEntry
import com.forgefit.app.domain.Profile
import com.forgefit.app.domain.Sex
import org.json.JSONArray
import org.json.JSONObject

/** Local storage only: SharedPreferences + JSON, no account, no cloud. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("forgefit", Context.MODE_PRIVATE)

    fun loadProfile(): Profile? {
        val raw = prefs.getString("profile", null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            Profile(
                name = o.optString("name"),
                age = o.optInt("age", 25),
                sex = enumOr(o.optString("sex"), Sex.MALE),
                heightCm = o.optInt("heightCm", 175),
                weightKg = o.optDouble("weightKg", 75.0),
                activity = enumOr(o.optString("activity"), ActivityLevel.MODERATE),
                experience = enumOr(o.optString("experience"), Experience.BEGINNER),
                goal = enumOr(o.optString("goal"), Goal.MUSCLE),
                daysPerWeek = o.optInt("daysPerWeek", 3),
                sessionMinutes = o.optInt("sessionMinutes", 60),
                equipment = enumOr(o.optString("equipment"), Equipment.GYM),
                limitations = o.optString("limitations"),
            )
        }.getOrNull()
    }

    fun saveProfile(p: Profile) {
        val o = JSONObject()
            .put("name", p.name).put("age", p.age).put("sex", p.sex.name)
            .put("heightCm", p.heightCm).put("weightKg", p.weightKg)
            .put("activity", p.activity.name).put("experience", p.experience.name)
            .put("goal", p.goal.name).put("daysPerWeek", p.daysPerWeek)
            .put("sessionMinutes", p.sessionMinutes).put("equipment", p.equipment.name)
            .put("limitations", p.limitations)
        prefs.edit().putString("profile", o.toString()).apply()
    }

    fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString("history", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                HistoryEntry(
                    o.optString("date"), o.optString("title"),
                    o.optInt("exercises"), o.optInt("sets"), o.optInt("minutes"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun addHistory(entry: HistoryEntry) {
        val list = loadHistory() + entry
        val arr = JSONArray()
        list.takeLast(365).forEach { e ->
            arr.put(
                JSONObject().put("date", e.dateIso).put("title", e.title)
                    .put("exercises", e.exercisesDone).put("sets", e.setsDone)
                    .put("minutes", e.minutes),
            )
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    private inline fun <reified T : Enum<T>> enumOr(name: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
