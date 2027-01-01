package com.example.premiumcamera.core

import androidx.lifecycle.ViewModel

class ProModeViewModel : ViewModel() {

    var isoIndex: Int = 1
    val isoValues = intArrayOf(100, 200, 400, 800, 1600, 3200)

    fun getCurrentIso(): Int = isoValues[isoIndex]

    var shutterSpeedIndex: Int = 5
    val shutterValues = intArrayOf(8000, 4000, 2000, 1000, 500, 250, 125, 60, 30, 15, 8, 4, 2, 1)

    fun getCurrentShutterSpeed(): Int = shutterValues[shutterSpeedIndex]

    var wbIndex: Int = 2
    val wbValues = intArrayOf(0, 1, 2, 3, 4, 5, 6)

    fun getCurrentWb(): Int = wbValues[wbIndex]

    var focusDistance: Float = 5f
}
