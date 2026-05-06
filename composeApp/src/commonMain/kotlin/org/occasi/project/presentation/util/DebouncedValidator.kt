package org.occasi.project.presentation.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DebouncedValidator(
    private val scope: CoroutineScope,
    private val delayMs: Long = 300L
) {
    private val jobs = mutableMapOf<String, Job>()

    fun validate(
        fieldKey: String,
        value: String,
        validator: (String) -> String?,
        onResult: (String?) -> Unit
    ) {
        jobs[fieldKey]?.cancel()
        jobs[fieldKey] = scope.launch {
            delay(delayMs)
            onResult(validator(value))
        }
    }

    fun validateImmediate(
        fieldKey: String,
        value: String,
        validator: (String) -> String?,
        onResult: (String?) -> Unit
    ) {
        jobs[fieldKey]?.cancel()
        onResult(validator(value))
    }

    fun cancel(fieldKey: String) {
        jobs[fieldKey]?.cancel()
    }
}
