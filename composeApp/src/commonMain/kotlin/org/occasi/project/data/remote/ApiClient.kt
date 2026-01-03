package org.occasi.project.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiClient {
    @PublishedApi
    internal val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    suspend inline fun <reified T> get(endpoint: String): T {
        return client.get("$BASE_URL/$endpoint").body()
    }

    suspend inline fun <reified T, reified R> post(endpoint: String, body: T): R {
        return client.post("$BASE_URL/$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body()
    }
}
