package com.giovanna.amatucci.desafio_android_picpay.data.remote.api


import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import io.ktor.client.statement.HttpResponse
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException

class BaseApiTest {
    class TestApi(logWriter: LogWriter) : BaseApi(logWriter) {
        suspend fun executeCall(shouldThrow: Throwable? = null): ResultWrapper<String> {
            return safeApiCall(
                call = {
                    if (shouldThrow != null) throw shouldThrow
                    mockk<HttpResponse>(relaxed = true)
                },
                mapping = { "Success" }
            )
        }
    }

    @Test
    fun `safeApiCall - WHEN UnknownHostException - THEN returns NetworkError`() = runTest {
        // GIVEN
        val api = TestApi(mockk(relaxed = true))
        val exception = UnknownHostException("Unable to resolve host...")

        // WHEN
        val result = api.executeCall(shouldThrow = exception)

        // THEN
        assertTrue(result is ResultWrapper.NetworkError)
    }
}