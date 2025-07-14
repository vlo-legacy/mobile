package com.f19.auth.create_name_screen.ui.event

sealed class CreateNameScreenEvent {
    data class NameChanged(val name: String) : CreateNameScreenEvent()
    object CompleteClicked : CreateNameScreenEvent()
}