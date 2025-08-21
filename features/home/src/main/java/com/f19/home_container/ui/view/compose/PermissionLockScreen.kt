package com.f19.home_container.ui.view.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.resource.R
import fzPoppins
import com.f19.l10n.R as L10nR

@Composable
fun PermissionLockScreen(
    modifier: Modifier = Modifier,
    onContinue: () -> Unit,
    privacyPolicyUrl: String,
    eulaUrl: String,
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.White),
    ) {
        Column(
            modifier = modifier.padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(72.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_lock),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Cho phép truy cập",
                style = TextStyle(
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333),
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "VLO cần quyền truy cập vào điện thoại, lịch sử cuộc gọi và danh bạ để cung cấp tính năng gọi điện, hiển thị số gọi đến, quản lý nhật ký cuộc gọi và cải thiện trải nghiệm của bạn. Danh bạ của bạn sẽ được giữ an toàn và không công khai.",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    color = Color(0xFF333333),
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            OutlinedCommonButton(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                borderColor = Color.Transparent,
                text = "Tiếp tục",
                enabled = true,
                height = 48.dp,
                buttonColor = Color(0xFF24A85D),
                contentStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color(0xFFFFFFFF),
                )
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Dòng cuối với clickable spans
            TermsAndPolicyText(
                onEulaClick = {
                    try {
                        uriHandler.openUri(eulaUrl)
                    } catch (_: IllegalArgumentException) {
                    }
                },
                onPrivacyClick = {
                    try {
                        uriHandler.openUri(privacyPolicyUrl)
                    } catch (_: IllegalArgumentException) {
                    }
                }
            )

            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun TermsAndPolicyText(
    onEulaClick: () -> Unit,
    onPrivacyClick: () -> Unit,
) {
    val eulaString = stringResource(id = L10nR.string.all_eula)
    val privacyPolicyString = stringResource(id = L10nR.string.all_privacy_policy)
    val baseString = stringResource(
        id = L10nR.string.permission_lock_term_text,
        privacyPolicyString,
        eulaString
    )

    val firstIndexOfEula = remember(baseString, eulaString) { baseString.indexOf(eulaString) }
    val lastIndexOfEula = remember(firstIndexOfEula, eulaString) { firstIndexOfEula + eulaString.length }

    val firstIndexOfPrivacy = remember(baseString, privacyPolicyString) { baseString.indexOf(privacyPolicyString) }
    val lastIndexOfPrivacy = remember(firstIndexOfPrivacy, privacyPolicyString) { firstIndexOfPrivacy + privacyPolicyString.length }

    Text(
        text = buildAnnotatedString {
            append(baseString)

            addLink(
                LinkAnnotation.Clickable(
                    tag = "PRIVACY",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color(0xFF595959),
                            textDecoration = TextDecoration.Underline
                        )
                    ),
                ) { onPrivacyClick() },
                start = firstIndexOfPrivacy,
                end = lastIndexOfPrivacy
            )

            addLink(
                LinkAnnotation.Clickable(
                    tag = "EULA",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color(0xFF595959),
                            textDecoration = TextDecoration.Underline
                        )
                    )
                ) { onEulaClick() },
                start = firstIndexOfEula,
                end = lastIndexOfEula
            )
        },
        style = TextStyle(
            fontWeight = FontWeight.Normal,
            color = Color(0xFF9A9A9A),
            textAlign = TextAlign.Center,
            fontFamily = fzPoppins,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    )
}
