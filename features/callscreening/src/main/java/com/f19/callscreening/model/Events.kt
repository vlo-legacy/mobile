package com.f19.callscreening.model

sealed class Events {
    data object RefreshCallLog : Events()
}