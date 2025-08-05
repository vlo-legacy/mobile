package com.f19.common.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import java.util.regex.Pattern

/**
 * Function để tạo AnnotatedString với link có thể click
 * @param text Text gốc có thể chứa URL, email, hoặc website
 * @param onLinkClick Callback khi user click vào link
 * @return AnnotatedString với các link được highlight
 */
fun createClickableText(text: String, onLinkClick: (String) -> Unit): AnnotatedString {
    val urlPattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "(www\\.[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})"
    )
    
    val matcher = urlPattern.matcher(text)
    val annotatedString = buildAnnotatedString {
        var lastEnd = 0
        
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            val url = matcher.group()
            
            // Thêm text trước link
            append(text.substring(lastEnd, start))
            
            // Thêm link với annotation
            pushStringAnnotation("url", url ?: "")
            withStyle(SpanStyle(
                color = Color(0xFF2196F3), // Màu xanh cho link
                textDecoration = TextDecoration.Underline
            )) {
                append(url ?: "")
            }
            pop()
            
            lastEnd = end
        }
        
        // Thêm phần text còn lại
        if (lastEnd < text.length) {
            append(text.substring(lastEnd))
        }
    }
    
    return annotatedString
}

/**
 * Function để tạo AnnotatedString với link có thể click và custom style
 * @param text Text gốc có thể chứa URL, email, hoặc website
 * @param onLinkClick Callback khi user click vào link
 * @param linkColor Màu cho link (mặc định là xanh)
 * @param linkDecoration Decoration cho link (mặc định là underline)
 * @return AnnotatedString với các link được highlight
 */
fun createClickableText(
    text: String, 
    onLinkClick: (String) -> Unit,
    linkColor: Color = Color(0xFF2196F3),
    linkDecoration: TextDecoration = TextDecoration.Underline
): AnnotatedString {
    val urlPattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "(www\\.[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})"
    )
    
    val matcher = urlPattern.matcher(text)
    val annotatedString = buildAnnotatedString {
        var lastEnd = 0
        
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            val url = matcher.group()
            
            // Thêm text trước link
            append(text.substring(lastEnd, start))
            
            // Thêm link với annotation và custom style
            pushStringAnnotation("url", url ?: "")
            withStyle(SpanStyle(
                color = linkColor,
                textDecoration = linkDecoration
            )) {
                append(url ?: "")
            }
            pop()
            
            lastEnd = end
        }
        
        // Thêm phần text còn lại
        if (lastEnd < text.length) {
            append(text.substring(lastEnd))
        }
    }
    
    return annotatedString
}

/**
 * Function để kiểm tra xem text có chứa link không
 * @param text Text cần kiểm tra
 * @return true nếu text chứa URL, email, hoặc website
 */
fun containsLinks(text: String): Boolean {
    val urlPattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "(www\\.[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})"
    )
    return urlPattern.matcher(text).find()
}

/**
 * Function để extract tất cả links từ text
 * @param text Text cần extract links
 * @return List các links tìm thấy
 */
fun extractLinks(text: String): List<String> {
    val urlPattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "(www\\.[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})"
    )
    
    val matcher = urlPattern.matcher(text)
    val links = mutableListOf<String>()
    
    while (matcher.find()) {
        matcher.group()?.let { links.add(it) }
    }
    
    return links
} 