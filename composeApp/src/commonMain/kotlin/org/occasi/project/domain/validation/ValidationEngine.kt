package org.occasi.project.domain.validation

object ValidationEngine {

    fun validatePhone(input: String): String? {
        val trimmed = input.trim()
        return if (trimmed.matches(Regex("^\\d{10}$"))) null
        else "Phone number must be exactly 10 digits"
    }

    fun validateEmail(input: String): String? {
        val trimmed = input.trim()
        val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")
        return if (trimmed.matches(emailRegex)) null
        else "Please enter a valid email address"
    }

    fun validateName(input: String): String? {
        val trimmed = input.trim()
        return when {
            trimmed.length < 2 -> "Name must be at least 2 characters"
            trimmed.length > 100 -> "Name must be at most 100 characters"
            else -> null
        }
    }

    fun validateAddress(input: String): String? {
        val trimmed = input.trim()
        return when {
            trimmed.length < 5 -> "Address must be at least 5 characters"
            trimmed.length > 500 -> "Address must be at most 500 characters"
            else -> null
        }
    }

    fun validateOtp(input: String): String? {
        val trimmed = input.trim()
        return if (trimmed.matches(Regex("^\\d{6}$"))) null
        else "OTP must be exactly 6 digits"
    }

    fun validatePrice(input: String): String? {
        val trimmed = input.trim()
        val value = trimmed.toIntOrNull()
        return if (value != null && value > 0) null
        else "Price must be a positive number"
    }

    fun validateQuantity(input: String, min: Int, max: Int): String? {
        val trimmed = input.trim()
        val value = trimmed.toIntOrNull()
        return if (value != null && value in min..max) null
        else "Quantity must be between $min and $max"
    }
}
