package com.krelinnbios.neodblite.data

import okhttp3.Call
import okhttp3.Callback
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLPeerUnverifiedException

class RetryInterceptorTest {

    @Test
    fun canceledGetDoesNotRetryOrWaitOnIoException() {
        val interceptor = RetryInterceptor(maxRetries = 2)
        val call = FakeCall(canceled = true)
        val chain = FakeChain(
            request = getRequest(),
            call = call,
            handler = { _, _ -> throw IOException("socket closed") }
        )

        val startMs = System.nanoTime() / 1_000_000
        try {
            interceptor.intercept(chain)
            fail("Expected IOException")
        } catch (_: IOException) {
            // expected
        }
        val elapsedMs = System.nanoTime() / 1_000_000 - startMs
        assertEquals(1, chain.attempts)
        assertTrue("Expected no backoff sleep, took ${elapsedMs}ms", elapsedMs < 200L)
    }

    @Test
    fun canceledGetDoesNotRetryOn5xxResponse() {
        val interceptor = RetryInterceptor(maxRetries = 2)
        val call = FakeCall(canceled = false)
        val chain = FakeChain(
            request = getRequest(),
            call = call,
            handler = { req, _ ->
                call.canceled = true
                response(req, 503)
            }
        )

        val startMs = System.nanoTime() / 1_000_000
        try {
            interceptor.intercept(chain)
            fail("Expected IOException")
        } catch (_: IOException) {
            // expected
        }
        val elapsedMs = System.nanoTime() / 1_000_000 - startMs
        assertEquals(1, chain.attempts)
        assertTrue("Expected no backoff sleep, took ${elapsedMs}ms", elapsedMs < 200L)
    }

    @Test
    fun nonGetDoesNotRetryOn5xxOrIoException() {
        val interceptor = RetryInterceptor(maxRetries = 2)

        val serverErrorChain = FakeChain(
            request = postRequest(),
            call = FakeCall(),
            handler = { req, _ -> response(req, 503) }
        )
        assertEquals(503, interceptor.intercept(serverErrorChain).code)
        assertEquals(1, serverErrorChain.attempts)

        val ioErrorChain = FakeChain(
            request = postRequest(),
            call = FakeCall(),
            handler = { _, _ -> throw IOException("timeout") }
        )
        try {
            interceptor.intercept(ioErrorChain)
            fail("Expected IOException")
        } catch (_: IOException) {
            // expected
        }
        assertEquals(1, ioErrorChain.attempts)
    }

    @Test
    fun sslPeerUnverifiedDoesNotRetry() {
        val interceptor = RetryInterceptor(maxRetries = 2)
        val chain = FakeChain(
            request = getRequest(),
            call = FakeCall(),
            handler = { _, _ -> throw SSLPeerUnverifiedException("pin mismatch") }
        )
        try {
            interceptor.intercept(chain)
            fail("Expected SSLPeerUnverifiedException")
        } catch (_: SSLPeerUnverifiedException) {
            // expected
        }
        assertEquals(1, chain.attempts)
    }

    @Test
    fun getRetriesOn5xxAndIoExceptionUntilSuccess() {
        val interceptor = RetryInterceptor(maxRetries = 2)
        val chain = FakeChain(
            request = getRequest(),
            call = FakeCall(),
            handler = { req, attempt ->
                when (attempt) {
                    1 -> response(req, 502)
                    2 -> throw IOException("transient reset")
                    else -> response(req, 200)
                }
            }
        )

        val result = interceptor.intercept(chain)
        assertEquals(200, result.code)
        assertEquals(3, chain.attempts)
        result.close()
    }

    private fun getRequest(): Request = Request.Builder()
        .url("https://neodb.social/api/me")
        .get()
        .build()

    private fun postRequest(): Request = Request.Builder()
        .url("https://neodb.social/api/me/shelf/item/123")
        .post("{}".toRequestBody("application/json".toMediaType()))
        .build()

    private fun response(request: Request, code: Int): Response = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("status $code")
        .body("".toResponseBody("application/json".toMediaType()))
        .build()

    private class FakeChain(
        private val request: Request,
        private val call: Call,
        private val handler: (Request, Int) -> Response
    ) : Interceptor.Chain {
        var attempts = 0
            private set

        override fun request(): Request = request
        override fun proceed(request: Request): Response {
            attempts++
            return handler(request, attempts)
        }

        override fun connection(): Connection? = null
        override fun call(): Call = call
        override fun connectTimeoutMillis(): Int = 15_000
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun readTimeoutMillis(): Int = 25_000
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 25_000
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
    }

    private class FakeCall(var canceled: Boolean = false) : Call {
        override fun request(): Request = throw UnsupportedOperationException()
        override fun execute(): Response = throw UnsupportedOperationException()
        override fun enqueue(responseCallback: Callback) = throw UnsupportedOperationException()
        override fun cancel() { canceled = true }
        override fun isExecuted(): Boolean = false
        override fun isCanceled(): Boolean = canceled
        override fun timeout(): Timeout = Timeout.NONE
        override fun clone(): Call = FakeCall(canceled)
    }
}
