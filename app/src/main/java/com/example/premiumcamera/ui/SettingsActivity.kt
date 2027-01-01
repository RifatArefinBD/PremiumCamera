package com.example.premiumcamera.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.CheckBoxPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.example.premiumcamera.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportFragmentManager
            .beginTransaction()
            .replace(android.R.id.content, SettingsFragment())
            .commit()
    }

    class SettingsFragment : PreferenceFragmentCompat(), SharedPreferences.OnSharedPreferenceChangeListener {

        private lateinit var prefs: SharedPreferences

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.prefs, rootKey)
            prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

            // Volume key shutter
            findPreference<CheckBoxPreference>("volume_key_shutter")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "Volume key shutter: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            // Haptic feedback
            findPreference<CheckBoxPreference>("haptic_feedback")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "Haptic feedback: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            // Location tagging
            findPreference<CheckBoxPreference>("location_tagging")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                if (enabled) {
                    Toast.makeText(context, "Location tagging enabled", Toast.LENGTH_SHORT).show()
                }
                true
            }

            // 100x zoom
            findPreference<CheckBoxPreference>("zoom_100x_enabled")?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                Toast.makeText(context, "100x Super Zoom: $enabled", Toast.LENGTH_SHORT).show()
                true
            }

            // Default max zoom
            findPreference<ListPreference>("default_max_zoom")?.setOnPreferenceChangeListener { _, newValue ->
                val value = newValue as String
                Toast.makeText(context, "Default max zoom: $value x", Toast.LENGTH_SHORT).show()
                true
            }
        }

        override fun onResume() {
            super.onResume()
            prefs.registerOnSharedPreferenceChangeListener(this)
        }

        override fun onPause() {
            super.onPause()
            prefs.unregisterOnSharedPreferenceChangeListener(this)
        }

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences, key: String) {
            // React to changes if needed
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }
    }
}
