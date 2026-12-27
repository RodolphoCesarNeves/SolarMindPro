package br.com.solarmind.pro.data.remote
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HuaweiSessionStore @Inject constructor() {
    private val token = AtomicReference<String?>(null)
    fun currentToken(): String? = token.get()
    fun update(value: String?) { if (!value.isNullOrBlank()) token.set(value) }
    fun clear() { token.set(null) }
}
class HuaweiSessionInterceptor(private val session: HuaweiSessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            session.currentToken()?.let { header("xsrf-token", it) }
        }.build()
        val response = chain.proceed(request)
        response.header("xsrf-token")?.let(session::update)
        return response
    }
}
