package com.f19.home_container.update

sealed class UpdateState {
    object Idle : UpdateState()
    object Checking : UpdateState()
    object Downloaded : UpdateState()
    object Installing : UpdateState()
    object Completed : UpdateState()
    object Failed : UpdateState()
    object Cancelled : UpdateState()
    data class Downloading(val bytesDownloaded: Long, val totalBytes: Long) : UpdateState()
    data class UpdateAvailable(val isImmediate: Boolean, val stalenessDays: Int?, val priority: Int) : UpdateState()
} 