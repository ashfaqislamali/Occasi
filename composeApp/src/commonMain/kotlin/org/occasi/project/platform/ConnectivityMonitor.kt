package org.occasi.project.platform

import kotlinx.coroutines.flow.StateFlow

/**
 * Platform-specific network connectivity monitor.
 *
 * Observes the device network state and exposes a [StateFlow] indicating
 * whether the device currently has network connectivity. Platform implementations
 * use Android [ConnectivityManager] and iOS [NWPathMonitor] respectively.
 *
 * Requirements: 9.1, 9.2, 9.3, 9.4
 */
expect class ConnectivityMonitor {
    val isOnline: StateFlow<Boolean>
}
