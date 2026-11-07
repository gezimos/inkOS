package com.github.gezimos.inkos

import android.content.Context
import android.content.SharedPreferences
import androidx.test.platform.app.InstrumentationRegistry
import com.github.gezimos.inkos.data.Prefs
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import java.io.File

abstract class PrefsSafeTest {

    protected val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    protected val prefs = Prefs(context)
    private lateinit var snapshot: Map<String, *>

    private val backupFile get() = File(context.filesDir, "prefs_test_backup.json")

    @Before
    fun snapshotPrefs() {
        if (backupFile.exists()) restore(prefs.sharedPrefs, decode(backupFile.readText()))
        snapshot = HashMap(prefs.sharedPrefs.all)
        backupFile.writeText(encode(snapshot))
    }

    @After
    fun restorePrefs() {
        restore(prefs.sharedPrefs, snapshot)
        backupFile.delete()
    }

    private fun restore(shared: SharedPreferences, target: Map<String, *>) {
        val current = shared.all
        val editor = shared.edit()
        for (key in current.keys - target.keys) editor.remove(key)
        for ((key, value) in target) {
            if (current[key] == value) continue
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        editor.commit()
    }

    private fun encode(map: Map<String, *>): String {
        val json = JSONObject()
        for ((key, value) in map) {
            val entry = JSONObject()
            when (value) {
                is String -> entry.put("t", "s").put("v", value)
                is Boolean -> entry.put("t", "b").put("v", value)
                is Int -> entry.put("t", "i").put("v", value)
                is Long -> entry.put("t", "l").put("v", value)
                is Float -> entry.put("t", "f").put("v", value.toDouble())
                is Set<*> -> entry.put("t", "set").put("v", JSONArray(value.filterIsInstance<String>()))
                else -> continue
            }
            json.put(key, entry)
        }
        return json.toString()
    }

    private fun decode(text: String): Map<String, *> {
        val json = JSONObject(text)
        val out = HashMap<String, Any>()
        for (key in json.keys()) {
            val entry = json.getJSONObject(key)
            out[key] = when (entry.getString("t")) {
                "s" -> entry.getString("v")
                "b" -> entry.getBoolean("v")
                "i" -> entry.getInt("v")
                "l" -> entry.getLong("v")
                "f" -> entry.getDouble("v").toFloat()
                else -> entry.getJSONArray("v").let { arr -> (0 until arr.length()).map { arr.getString(it) }.toSet() }
            }
        }
        return out
    }
}
