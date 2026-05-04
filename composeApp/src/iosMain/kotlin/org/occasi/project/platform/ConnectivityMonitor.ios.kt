package org.occasi.project.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.darwin.dispatch_get_main_queue

/**
 * iOS implementation of [ConnectivityMonitor] using `NWPathMonitor`.
 *
 * Creates a network path monitor that observes connectivity changes and
 * updates the [isOnline] state flow accordingly. The monitor runs on the
 * main dispatch queue.
 *
 * Requirements: 9.1, 9.2, 9.3, 9.4
 */
actual class ConnectivityMonitor {

    private val _isOnline = MutableStateFlow(true)

    actual val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val monitor = nw_path_monitor_create()

    init {
        nw_path_monitor_set_queue(monitor, dispatch_get_main_queue())
        nw_path_monitor_set_update_handler(monitor) { path ->
            _isOnline.value = nw_path_get_status(path) == nw_path_status_satisfied
        }
        nw_path_monitor_start(monitor)
    }
}
