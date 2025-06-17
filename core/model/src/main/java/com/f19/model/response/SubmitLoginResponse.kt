package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SubmitLoginResponse(
    val id: String? = null,
    val state: String? = null,
    val ui: Ui? = null,
) : Parcelable {
    val messages: List<Message>? get() = ui?.messages
}

@Parcelize
data class Ui(
    val messages: List<Message>? = null,
    val action: String? = null,
    val method: String? = null,
    val nodes: List<Node>? = null
) : Parcelable

@Parcelize
data class Message(
    val id: Int,
    val text: String,
    val type: String? = null
) : Parcelable

@Parcelize
data class Node(
    val type: String? = null,
    val group: String? = null,
    val attributes: Attributes? = null,
    val messages: List<Message>? = null,
    val meta: Meta? = null
) : Parcelable

@Parcelize
data class Attributes(
    val name: String? = null,
    val type: String? = null,
    val value: String? = null,
    val required: Boolean? = null,
    val disabled: Boolean? = null,
    val node_type: String? = null
) : Parcelable

@Parcelize
data class Meta(
    val label: Label? = null
) : Parcelable

@Parcelize
data class Label(
    val id: Int? = null,
    val text: String? = null,
    val type: String? = null,
    val context: Map<String, String>? = null
) : Parcelable