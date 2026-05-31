package org.occasi.project.data.repository

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.ApiException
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
            trySend(UploadProgress.Failed(AppMessages.Connectivity.NO_INTERNET))
            close()
            awaitClose()
            return@callbackFlow
        }

        try {
            val body: ImageUploadResponseDto = apiClient.postMultipart(
                endpoint = ApiEndpoints.Images.UPLOAD,
                formBuilder = {
                    append("file", imageBytes, io.ktor.http.Headers.build {
                        append(io.ktor.http.HttpHeaders.ContentType, "image/jpeg")
                        append(io.ktor.http.HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
                },
                onUpload = { bytesSentTotal, contentLength ->
                    val total = contentLength ?: 0L
                    val progress = if (total > 0) {
                        ((bytesSentTotal.toFloat() / total) * 100).toInt()
                    } else 0
                    trySend(UploadProgress.InProgress(progress))
                }
            )
            trySend(UploadProgress.Completed(body.imageUrl))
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
