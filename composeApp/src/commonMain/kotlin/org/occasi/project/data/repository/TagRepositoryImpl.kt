package org.occasi.project.data.repository

import org.occasi.project.data.remote.ApiClient
import org.occasi.project.domain.repository.TagRepository

class TagRepositoryImpl(
    private val apiClient: ApiClient
) : TagRepository {

    override suspend fun getTags(type: String?): Result<List<String>> {
        return try {
            val endpoint = if (type != null) "tags?type=$type" else "tags"
            val tags: List<String> = apiClient.get(endpoint)
            Result.success(tags)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
