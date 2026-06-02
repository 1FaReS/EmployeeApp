package com.company.directory.data.remote

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import java.io.IOException
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockEmployeeServer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val server: MockWebServer = MockWebServer()
    private var isStarted = false

    fun start(): String {
        synchronized(this) {
            if (isStarted) return url()

            val executor = Executors.newSingleThreadExecutor()
            return try {
                val baseUrl = executor.submit<String> {
                    val json = try {
                        context.assets.open("employees.json")
                            .bufferedReader()
                            .use { it.readText() }
                    } catch (e: IOException) {
                        throw IllegalStateException("Failed to load employees.json from assets", e)
                    }

                    server.dispatcher = object : Dispatcher() {
                        override fun dispatch(request: RecordedRequest): MockResponse {
                            return MockResponse()
                                .setResponseCode(200)
                                .setHeader("Content-Type", "application/json")
                                .setBody(json)
                                .setBodyDelay(800, TimeUnit.MILLISECONDS)
                        }
                    }

                    server.start()
                    server.url("/").toString()
                }.get()
                isStarted = true
                baseUrl
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IllegalStateException("Interrupted while starting mock employee server", e)
            } catch (e: ExecutionException) {
                val cause = e.cause ?: e
                if (cause is RuntimeException) throw cause
                throw IllegalStateException("Failed to start mock employee server", cause)
            } finally {
                executor.shutdown()
            }
        }
    }

    fun stop() {
        synchronized(this) {
            if (isStarted) {
                server.shutdown()
                isStarted = false
            }
        }
    }

    fun url(): String = server.url("/").toString()
}
