package com.f19.designsystem.components.encode

import java.net.URLDecoder
import java.net.URLEncoder

fun encodeUrl(url: String): String {
    return URLEncoder.encode(url, "UTF-8")
}
fun decodeUrl(url: String): String {
    return URLDecoder.decode(url, "UTF-8")
}