package com.jzheng.timer.tools

import android.content.Context
import android.content.SharedPreferences

object MyPreferenceManager {

    private fun getSharedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            "MySharedPrefs",
            Context.MODE_PRIVATE
        )
    }

    fun getInt(context: Context, key: String, defaultValue: Int = 0): Int =
        getSharedPreferences(context).getInt(key, defaultValue)

    fun getString(context: Context, key: String, defaultValue: String = ""): String =
        getSharedPreferences(context).getString(key, defaultValue) ?: ""

    fun getBoolean(context: Context, key: String): Boolean =
        getSharedPreferences(context).getBoolean(key, false)

    fun setInt(context: Context, key: String, value: Int) {
        getSharedPreferences(context).edit().apply {
            putInt(key, value)
            apply()
        }
    }

    fun setString(context: Context, key: String, value: String) {
        getSharedPreferences(context).edit().apply {
            putString(key, value)
            apply()
        }
    }

    fun setBoolean(context: Context, key: String, value: Boolean) {
        getSharedPreferences(context).edit().apply {
            putBoolean(key, value)
            apply()
        }
    }

    fun getLong(context: Context, key: String): Long =
        getSharedPreferences(context).getLong(key, 0L)

    fun setLong(context: Context, key: String, value: Long) {
        getSharedPreferences(context).edit().apply {
            putLong(key, value)
            apply()
        }
    }
}