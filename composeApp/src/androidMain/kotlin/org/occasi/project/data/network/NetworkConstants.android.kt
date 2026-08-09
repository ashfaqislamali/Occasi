package org.occasi.project.data.remote

// Local development options (require android:usesCleartextTraffic="true" in the
// manifest — re-add it temporarily for local http testing, never in a release):
//   emulator:            "http://10.0.2.2:8080"
//   device on same LAN:  "http://<laptop-ip>:8080"
actual val BASE_URL: String = "https://api.occasi.app"
