package org.occasi.project.data.repository

import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.platform.ConnectivityMonitor

class TagRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : TagRepository {

    override suspend fun getTags(type: String?): Result<List<String>> = safeApiCall(connectivityMonitor) {
        val endpoint = if (type != null) ApiEndpoints.Tags.byType(type) else ApiEndpoints.Tags.BASE
        val tags: List<String> = apiClient.get(endpoint)
        tags
    }
}
