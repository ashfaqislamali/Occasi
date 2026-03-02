package org.occasi.project.domain.repository

interface TagRepository {
    suspend fun getTags(type: String? = null): Result<List<String>>
}
