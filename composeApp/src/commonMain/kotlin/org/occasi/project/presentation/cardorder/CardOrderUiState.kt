package org.occasi.project.presentation.cardorder

import org.occasi.project.domain.validation.ValidationEngine

enum class CardPaymentMethod { ONLINE, PAY_AFTER_DELIVERY }

data class CardOrderUiState(
    // Step tracking: 0 = Review Order, 1 = Your Details, 2 = Payment
    val currentStep: Int = 0,
    // Card context
    val cardId: Long = 0,
    val cardName: String = "",
    val unitPrice: Int = 0,
    val minQty: Int = 1,
    val isSample: Boolean = false,
    // Order config
    val quantity: Int = 1,
    val totalPrice: Int = 0,
    val availableSizes: List<String> = emptyList(),
    val selectedSize: String = "",
    // Customer details (pre-populated from profile)
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val deliveryAddress: String = "",
    // Quantity as text for validation (user-typed value)
    val quantityText: String = "",
    // Which fields are editable (missing from profile)
    val nameEditable: Boolean = true,
    val phoneEditable: Boolean = false,
    val emailEditable: Boolean = false,
    // Email OTP verification
    val emailOtpSent: Boolean = false,
    val emailOtpSending: Boolean = false,
    val emailOtpVerifying: Boolean = false,
    val emailVerified: Boolean = false,
    val emailVerifyError: String? = null,
    // Phone OTP verification
    val phoneOtpSent: Boolean = false,
    val phoneOtpSending: Boolean = false,
    val phoneOtpVerifying: Boolean = false,
    val phoneVerified: Boolean = false,
    val phoneVerifyError: String? = null,
    // Payment
    val paymentMethod: CardPaymentMethod = CardPaymentMethod.ONLINE,
    // Validation & state
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val orderSuccess: Boolean = false,
    val orderId: Long? = null
) {
    /**
     * Form is valid when all required fields (name, phone, address) pass validation,
     * are non-empty, and quantity is within bounds.
     * Quantity bounds default to minQty..10000.
     */
    val isFormValid: Boolean
        get() {
            if (customerName.isEmpty() || customerPhone.isEmpty() || deliveryAddress.isEmpty()) {
                return false
            }
            if (ValidationEngine.validateName(customerName) != null) return false
            if (ValidationEngine.validatePhone(customerPhone) != null) return false
            if (ValidationEngine.validateAddress(deliveryAddress) != null) return false
            // Quantity validation: use quantityText if available, otherwise use quantity int
            val qtyStr = quantityText.ifEmpty { quantity.toString() }
            if (ValidationEngine.validateQuantity(qtyStr, minQty, 10000) != null) return false
            return true
        }
}
