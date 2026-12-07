package com.bignerdranch.android.criminalintentt

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

data class Crime(
    var title: String = "",
    var date: Date = Date(),
    var isSolved: Boolean = false,
    var suspect: String = "",
    var suspectPhone: String = "",
    var categoryIndex: Int = 0
)

data class RecipientRecord(
    val surname: String,
    val category: String,
    val title: String,
    val date: String,
    val suspect: String,
    val phone: String,
    val responsible: String,
    val isSolved: Boolean
)

object CrimeStorage {
    private var prefs: SharedPreferences? = null
    val recipients = mutableListOf<RecipientRecord>()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences("crime_prefs", Context.MODE_PRIVATE)
        val arr = JSONArray(prefs?.getString("list", "[]"))
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            recipients.add(
                RecipientRecord(
                    o.optString("s"), o.optString("c"), o.optString("t"), o.optString("d"),
                    o.optString("sup"), o.optString("ph"), o.optString("r"), o.optBoolean("sol")
                )
            )
        }
    }

    fun addRecord(r: RecipientRecord) {
        recipients.add(r)
        val arr = JSONArray()
        recipients.forEach {
            arr.put(JSONObject().apply {
                put("s", it.surname); put("c", it.category); put("t", it.title); put("d", it.date)
                put("sup", it.suspect); put("ph", it.phone); put("r", it.responsible); put("sol", it.isSolved)
            })
        }
        prefs?.edit()?.putString("list", arr.toString())?.apply()
    }
}