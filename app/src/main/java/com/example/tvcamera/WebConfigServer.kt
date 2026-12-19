package com.example.tvcamera

import com.google.gson.Gson
import fi.iki.elonen.NanoHTTPD

class WebConfigServer(port: Int, private val storageManager: StorageManager, private val onNewCamera: (CameraModel) -> Unit) : NanoHTTPD(port) {
    private val gson = Gson()

    override fun serve(session: IHTTPSession): Response {
        if (session.method == Method.POST) {
            try {
                val files = HashMap<String, String>()
                session.parseBody(files)
                val postData = files["postData"]
                val camera = gson.fromJson(postData, CameraModel::class.java)
                storageManager.addCamera(camera)
                onNewCamera(camera)
                return newFixedLengthResponse(Response.Status.OK, "application/json", "{\"status\":\"success\"}")
            } catch (e: Exception) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", e.message)
            }
        }
        return newFixedLengthResponse("Máy chủ Camera TV đang chạy...")
    }
}
