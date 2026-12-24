package com.example.data.model

import android.content.Context
import org.json.JSONArray

object AssetsLoader {
    fun loadIntimacyPhrases(context: Context): List<RomancePhrase> {
        val jsonStr = context.assets.open("intimacy_phrases.json")
            .bufferedReader()
            .use { it.readText() }
        val arr = JSONArray(jsonStr)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    RomancePhrase(
                        id = obj.getString("id"),
                        cat = obj.getString("category"),
                        greek = obj.getString("greek"),
                        translit = obj.getString("translit"),
                        arabic = obj.getString("arabic"),
                    )
                )
            }
        }
    }
}
