package com.black.retrofit.client

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.io.InputStream
import java.nio.charset.Charset

class LocalResponseInterceptor(private val context: Context, private val fileName: String) :
    Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val json = getJsonFromAssets(context, fileName)
        return Response.Builder()
            .code(200)
            .message("OK")
            .request(chain.request())
            .body(json?.toResponseBody("application/json".toMediaTypeOrNull()))
            .build()
    }

    fun getJsonFromAssets(context: Context, fileName: String): String? {
        return try {
            val inputStream: InputStream = context.assets.open(fileName)
            val size: Int = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            String(buffer, Charset.forName("UTF-8"))
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
}
