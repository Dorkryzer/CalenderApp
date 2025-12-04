package com.example.calenderapp.api

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class DayInterceptor: Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val  originalRequest: Request = chain.request()
        val newUrl: HttpUrl = originalRequest.url.newBuilder()
            .addQueryParameter("cfg","json")
            .addQueryParameter("maj","on")
            .addQueryParameter("nx","on")
            .addQueryParameter("s","on")
            .build()
        val newRequest: Request = originalRequest.newBuilder()
            .url(newUrl)
            .build()
        return chain.proceed(newRequest)
    }
}