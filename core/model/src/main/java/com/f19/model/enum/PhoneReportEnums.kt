package com.f19.model.enum

enum class AnnoyanceCode(val value: String) {
    NOT_DESIRED("not_desired"),
    TIRED("tired"),
    ANNOYING("annoying"),
    EXTREMELY_UPSET("extremely_upset")
}

enum class ReportType(val value: String) {
    SPAM("spam"),
    SCAM("scam"),
    ADVERTISING("advertising")
} 