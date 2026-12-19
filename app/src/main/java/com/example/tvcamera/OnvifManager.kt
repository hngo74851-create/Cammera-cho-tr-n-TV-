package com.example.tvcamera

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class OnvifManager {

    suspend fun controlPTZ(camera: CameraModel, x: Float, y: Float) {
        withContext(Dispatchers.IO) {
            try {
                val ptzUrl = "http://${camera.ip}:${camera.onvifPort}/onvif/ptz_service"
                val auth = Base64.encodeToString("${camera.user}:${camera.pass}".toByteArray(), Base64.NO_WRAP)

                val soapBody = """
                    <s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope" xmlns:tptz="http://www.onvif.org/ver20/ptz/wsdl" xmlns:tt="http://www.onvif.org/ver10/schema">
                       <s:Body>
                          <tptz:ContinuousMove>
                             <tptz:ProfileToken>Profile_1</tptz:ProfileToken>
                             <tptz:Velocity>
                                <tt:PanTilt x="$x" y="$y"/>
                             </tptz:Velocity>
                          </tptz:ContinuousMove>
                       </s:Body>
                    </s:Envelope>
                """.trimIndent()

                val url = URL(ptzUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/soap+xml; charset=utf-8")
                conn.setRequestProperty("Authorization", "Basic $auth")
                conn.doOutput = true
                conn.outputStream.write(soapBody.toByteArray())
                conn.responseCode
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun stopPTZ(camera: CameraModel) {
        withContext(Dispatchers.IO) {
            try {
                val ptzUrl = "http://${camera.ip}:${camera.onvifPort}/onvif/ptz_service"
                val auth = Base64.encodeToString("${camera.user}:${camera.pass}".toByteArray(), Base64.NO_WRAP)

                val soapBody = """
                    <s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope" xmlns:tptz="http://www.onvif.org/ver20/ptz/wsdl">
                       <s:Body>
                          <tptz:Stop>
                             <tptz:ProfileToken>Profile_1</tptz:ProfileToken>
                             <tptz:PanTilt>true</tptz:PanTilt>
                             <tptz:Zoom>true</tptz:Zoom>
                          </tptz:Stop>
                       </s:Body>
                    </s:Envelope>
                """.trimIndent()

                val url = URL(ptzUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/soap+xml; charset=utf-8")
                conn.setRequestProperty("Authorization", "Basic $auth")
                conn.doOutput = true
                conn.outputStream.write(soapBody.toByteArray())
                conn.responseCode
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
