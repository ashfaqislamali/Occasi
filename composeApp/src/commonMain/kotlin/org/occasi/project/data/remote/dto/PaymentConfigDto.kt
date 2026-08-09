package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PaymentConfigDto(
    val razorpayKeyId: String
)
