package com.rftoolkit.data.api.interceptors

import android.content.SharedPreferences
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class DynamicBaseUrlInterceptor @Inject constructor(
    private val prefs: SharedPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        
        // Get the current IP from preferences
        val savedIp = prefs.getString("esp_ip", "192.168.4.1:8000") ?: "192.168.4.1:8000"
        
        // Ensure it has a scheme
        val formattedIp = if (!savedIp.startsWith("http://") && !savedIp.startsWith("https://")) {
            "http://$savedIp"
        } else {
            savedIp
        }

        val newUrl = formattedIp.toHttpUrlOrNull()
        
        if (newUrl != null) {
            val newFullUrl = request.url.newBuilder()
                .scheme(newUrl.scheme)
                .host(newUrl.host)
                .port(newUrl.port)
                .build()
            
            request = request.newBuilder()
                .url(newFullUrl)
                .build()
        }
        
        return chain.proceed(request)
    }
}
