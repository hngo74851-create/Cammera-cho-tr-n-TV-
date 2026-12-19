package com.example.tvcamera

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StorageManager(context: Context) {
    private val prefs = context.getSharedPreferences("CameraPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveCameras(cameras: List<CameraModel>) {
        val limited = if (cameras.size > 15) cameras.take(15) else cameras
        prefs.edit().putString("cameras_list", gson.toJson(limited)).apply()
    }

    fun getCameras(): MutableList<CameraModel> {
        val json = prefs.getString("cameras_list", null) ?: return mutableListOf()
        val type = object : TypeToken<List<CameraModel>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addCamera(camera: CameraModel) {
        val current = getCameras()
        if (current.size < 15) {
            current.add(camera)
            saveCameras(current)
        }
    }
}
