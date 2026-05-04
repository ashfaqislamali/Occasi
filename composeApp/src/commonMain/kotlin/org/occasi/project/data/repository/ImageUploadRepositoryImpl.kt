package org.occasi.project.data.repository

import io.ktor.client.call.body
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.BASE_URL
import org.occasi.project.data.remote.dto.ImageUploadResponseDto
import org.occasi.project.data.remote.dto.UploadProgress
import org.occasi.project.domain.repository.ImageUploadRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class ImageUploadRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : ImageUploadRepository {

    override fun uploadImage(imageBytes: ByteArray, fileName: String): Flow<UploadProgress> = callbackFlow {
        if (!connectivityMonitor.isOnline.value) {
            trySend(UploadProgress.Failed("No internet connection. Please check your network settings."))
            close()
            awaitClose()
            return@callbackFlow
        }

        try {
            val response = apiClient.client.post("$BASE_URL/api/images/upload") {
                setBody(MultiPartFormDataContent(
                    formData {
                        append("file", imageBytes, Headers.build {
                            append(HttpHeaders.ContentType, "image/jpeg")
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        })
                    }
                ))
                onUpload { bytesSentTotal, contentLength ->
                    val total = contentLength ?: 0L
                    val progress = if (total > 0) {
                        ((bytesSentTotal.toFloat() / total) * 100).toInt()
                    } else 0
                    trySend(UploadProgress.InProgress(progress))
                }
            }

            if (response.status == HttpStatusCode.OK) {
                val body: ImageUploadResponseDto = response.body()
                trySend(UploadProgress.Completed(body.imageUrl))
            } else {
                val errorBody: Map<String, String> = response.body()
                trySend(UploadProgress.Failed(errorBody["error"] ?: "Upload failed"))
            }
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            trySend(UploadProgress.Failed(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            trySend(UploadProgress.Failed(ErrorMapper.mapException(e)))
        }
        close()
        awaitClose()
    }
}
