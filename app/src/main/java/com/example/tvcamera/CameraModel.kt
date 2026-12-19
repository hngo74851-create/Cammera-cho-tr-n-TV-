package com.example.tvcamera

data class CameraModel(
    val id: String,
    val name: String,
    val brand: String, // Yoosee, EZVIZ, Imou, Dahua
    val ip: String,
    val user: String,
    val pass: String,
    val mainStreamUrl: String,
    val subStreamUrl: String,
    val onvifPort: Int = 80
)
