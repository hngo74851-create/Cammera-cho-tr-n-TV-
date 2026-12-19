package com.example.tvcamera

import android.net.wifi.WifiManager
import android.os.Bundle
import android.text.format.Formatter
import android.view.KeyEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.exoplayer.ExoPlayer
import com.example.tvcamera.databinding.ActivityMainBinding
import com.example.tvcamera.databinding.ItemCameraBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storageManager: StorageManager
    private lateinit var playerManager: PlayerManager
    private lateinit var onvifManager: OnvifManager
    private var server: WebConfigServer? = null
    
    private val players = mutableMapOf<Int, ExoPlayer>()
    private val cameraSlots = mutableListOf<ItemCameraBinding>()
    private var currentFocusedSlot: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        storageManager = StorageManager(this)
        playerManager = PlayerManager(this)
        onvifManager = OnvifManager()

        setupSlots()
        loadCameras()
        startServer()
        setupQR()
    }

    private fun setupSlots() {
        cameraSlots.add(ItemCameraBinding.bind(binding.cam1.root))
        cameraSlots.add(ItemCameraBinding.bind(binding.cam2.root))
        cameraSlots.add(ItemCameraBinding.bind(binding.cam3.root))
        cameraSlots.add(ItemCameraBinding.bind(binding.cam4.root))

        cameraSlots.forEachIndexed { index, slot ->
            slot.root.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    currentFocusedSlot = index
                    updateAudioFocus()
                }
            }
        }
    }

    private fun loadCameras() {
        val cameras = storageManager.getCameras()
        cameras.take(4).forEachIndexed { index, camera ->
            val slot = cameraSlots[index]
            slot.cameraName.text = camera.name
            
            // Release old player
            players[index]?.release()
            
            // Create new player with sub-stream
            val player = playerManager.createPlayer(camera.subStreamUrl, slot.playerView)
            players[index] = player
            
            // Mute by default, only focused has sound
            player.volume = 0f
        }
    }

    private fun updateAudioFocus() {
        players.forEach { (index, player) ->
            player.volume = if (index == currentFocusedSlot) 1.0f else 0f
        }
    }

    private fun startServer() {
        server = WebConfigServer(8080, storageManager) {
            runOnUiThread { loadCameras() }
        }
        try {
            server?.start()
            binding.statusText.text = "Server: ${getIpAddress()}:8080"
        } catch (e: Exception) {
            binding.statusText.text = "Server Error: ${e.message}"
        }
    }

    private fun setupQR() {
        val ip = getIpAddress()
        val qrContent = "http://$ip:8080"
        val bitmap = QRGenerator.generateQRCode(qrContent, 300)
        binding.qrCodeView.setImageBitmap(bitmap)
        binding.qrCodeView.visibility = View.VISIBLE
    }

    private fun getIpAddress(): String {
        val wm = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
        return Formatter.formatIpAddress(wm.connectionInfo.ipAddress)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (currentFocusedSlot == -1) return super.onKeyDown(keyCode, event)
        
        val cameras = storageManager.getCameras()
        if (currentFocusedSlot >= cameras.size) return super.onKeyDown(keyCode, event)
        
        val camera = cameras[currentFocusedSlot]

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                lifecycleScope.launch { onvifManager.controlPTZ(camera, 0f, 1f) }
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                lifecycleScope.launch { onvifManager.controlPTZ(camera, 0f, -1f) }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                lifecycleScope.launch { onvifManager.controlPTZ(camera, -1f, 0f) }
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                lifecycleScope.launch { onvifManager.controlPTZ(camera, 1f, 0f) }
                return true
            }
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                // Toggle Main-stream / Sub-stream logic could go here
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (currentFocusedSlot != -1) {
            val cameras = storageManager.getCameras()
            if (currentFocusedSlot < cameras.size) {
                lifecycleScope.launch { onvifManager.stopPTZ(cameras[currentFocusedSlot]) }
            }
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        server?.stop()
        players.values.forEach { it.release() }
    }
}
