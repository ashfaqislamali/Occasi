package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.data.remote.dto.UploadProgress

interface ImageUploadRepository {
    fun uploadImage(imageBytes: ByteArray, fileName: String): Flow<UploadProgress>
}
