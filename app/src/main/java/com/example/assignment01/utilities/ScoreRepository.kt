package com.example.assignment01.utilities

import android.content.Context
import com.example.assignment01.model.Score
import org.json.JSONArray
import org.json.JSONObject

// Reads and writes the top 10 table: a JSON list in one SharedPreferences string.
class ScoreRepository(context: Context) {
    private val sharedPreferences = context.getSharedPreferences(
        Constants.SP_KEYS.DATA_FILE,
        Context.MODE_PRIVATE
    )

    // sorted, the best score first:
    fun getAll(): List<Score> {
        val json = sharedPreferences.getString(Constants.SP_KEYS.SCORES_KEY, null)
            ?: return emptyList()
        val array = JSONArray(json)
        return (0 until array.length()).map { i -> fromJson(array.getJSONObject(i)) }
    }

    fun add(score: Score) {
        val top = (getAll() + score)
            .sortedByDescending { it.score }
            .take(Constants.HighScores.MAX_SCORES)

        val array = JSONArray()
        top.forEach { array.put(toJson(it)) }
        with(sharedPreferences.edit()) {
            putString(Constants.SP_KEYS.SCORES_KEY, array.toString())
            apply()
        }
    }

    private fun toJson(score: Score) = JSONObject().apply {
        put("name", score.name)
        put("score", score.score)
        put("timestamp", score.timestamp)
        // written only if there is a value:
        score.lat?.let { put("lat", it) }
        score.lng?.let { put("lng", it) }
    }

    private fun fromJson(json: JSONObject) = Score(
        name = json.getString("name"),
        score = json.getInt("score"),
        timestamp = json.getLong("timestamp"),
        lat = if (json.has("lat")) json.getDouble("lat") else null,
        lng = if (json.has("lng")) json.getDouble("lng") else null
    )
}
