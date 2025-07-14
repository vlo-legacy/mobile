package com.f19.call.model

sealed class Events {
    data object RefreshCallLog : Events()
}