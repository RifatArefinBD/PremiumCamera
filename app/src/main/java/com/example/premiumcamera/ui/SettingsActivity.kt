package com.example.premiumcamera.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.Preference
import android.preference.PreferenceFragmentCompat
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.premiumcamera.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        supportFragmentManager
            .beginTransaction()
            .replace(android.R.id.content, SettingsFragment())
            .commit()
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: android.os.Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.prefs, rootKey)

            findPreference<Preference>("volume_key_shutter")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "Volume key shutter: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            findPreference<Preference>("haptic_feedback")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "Haptic feedback: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            findPreference<Preference>("location_tagging")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                if (enabled) {
                    Toast.makeText(context, "Location tagging enabled", Toast.LENGTH_SHORT).show()
                }
                true
            }

            findPreference<Preference>("zoom_100x_enabled")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "100x Super Zoom: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            findPreference<Preference>("default_max_zoom")?.setOnPreferenceChangeListener { _, newValue ->
                val value = newValue as String
                Toast.makeText(context, "Default max zoom: $value x", Toast.LENGTH_SHORT).show()
                true
            }
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }
    }
}
