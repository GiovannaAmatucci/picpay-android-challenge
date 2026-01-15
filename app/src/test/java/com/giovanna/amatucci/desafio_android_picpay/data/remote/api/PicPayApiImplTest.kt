package com.giovanna.amatucci.desafio_android_picpay.data.remote.api

import com.giovanna.amatucci.desafio_android_picpay.data.remote.network.PicPayHttpClient
import com.giovanna.amatucci.desafio_android_picpay.util.LogWriter
import com.giovanna.amatucci.desafio_android_picpay.util.ResultWrapper
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException

class PicPayApiImplTest {

    private val logWriter: LogWriter = mockk(relaxed = true)
    private val mockPicPayClientWrapper: PicPayHttpClient = mockk()
    private fun createMockHttpClient(engine: MockEngine): HttpClient {
        return HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    @Test
    fun `getUsers - WHEN API returns 200 OK - THEN return Success with list`() = runTest {
        // GIVEN
        val jsonResponse = """
            [
                {"id": 1, "name": "Giovanna", "img": "url1", "username": "gio"},
                {"id": 2, "name": "PicPay", "img": "url2", "username": "picpay"}
            ]
        """.trimIndent()

        val mockEngine = MockEngine { _ ->
            respond(
                content = jsonResponse,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        every { mockPicPayClientWrapper() } returns createMockHttpClient(mockEngine)

        val api = PicPayApiImpl(mockPicPayClientWrapper, logWriter)

        // WHEN
        val result = api.getUsers()

        // THEN
        assertTrue(result is ResultWrapper.Success)
        val data = (result as ResultWrapper.Success).value
        assertEquals(2, data.size)
        assertEquals("Giovanna", data[0].name)
    }

    @Test
    fun `getUsers - WHEN API returns 500 Server Error - THEN returns GenericError`() = runTest {
        // GIVEN
        val mockEngine = MockEngine { _ ->
            respondError(HttpStatusCode.InternalServerError)
        }

        every { mockPicPayClientWrapper() } returns createMockHttpClient(mockEngine)
        val api = PicPayApiImpl(mockPicPayClientWrapper, logWriter)

        // WHEN
        val result = api.getUsers()

        // THEN
        assertTrue(result is ResultWrapper.GenericError)
        assertEquals(500, (result as ResultWrapper.GenericError).code)
    }

    @Test
    fun `getUsers - WHEN a connection error occurs - THEN return NetworkError`() = runTest {
        // GIVEN
        val mockEngine = MockEngine { _ ->
            throw ConnectException("Connection refused")
        }

        every { mockPicPayClientWrapper() } returns createMockHttpClient(mockEngine)
        val api = PicPayApiImpl(mockPicPayClientWrapper, logWriter)

        // WHEN
        val result = api.getUsers()

        // THEN
        assertTrue(result is ResultWrapper.NetworkError)
    }
}