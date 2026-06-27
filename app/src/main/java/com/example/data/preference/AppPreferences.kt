package com.example.data.preference

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("summitberber_preferences", Context.MODE_PRIVATE)

    var useKilometers: Boolean
        get() = prefs.getBoolean("use_kilometers", true)
        set(value) = prefs.edit().putBoolean("use_kilometers", value).apply()

    var useMeters: Boolean
        get() = prefs.getBoolean("use_meters", true)
        set(value) = prefs.edit().putBoolean("use_meters", value).apply()
}
