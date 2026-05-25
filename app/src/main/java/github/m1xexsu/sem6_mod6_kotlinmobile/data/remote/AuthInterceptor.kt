package github.m1xexsu.sem6_mod6_kotlinmobile.data.remote

import github.m1xexsu.sem6_mod6_kotlinmobile.data.preferences.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.getAccessToken()
        val request = chain.request().newBuilder()
        if (!token.isNullOrEmpty()) {
            request.addHeader(
                "Authorization",
                "Bearer $token"
            )
        }
        return chain.proceed(request.build())
    }
}