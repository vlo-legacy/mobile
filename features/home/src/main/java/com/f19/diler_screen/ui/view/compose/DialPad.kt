package com.f19.diler_screen.ui.view.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.f19.resource.R
import com.f19.designsystem.components.button.GradientButton
import com.f19.call.helpers.SimInfoHelper
import com.f19.call.helpers.SimCardInfo
import com.f19.call.helpers.CallUtils
import fzPoppins
import android.content.Context
import android.content.ClipboardManager
import android.widget.Toast
import com.f19.designsystem.constants.DeviceUtils.screenWidth


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPad(
    current: String,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onAddContact: () -> Unit,
    onTextChange: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    var simCards by remember { mutableStateOf<List<SimCardInfo>>(emptyList()) }
    var hasClipboardNumber by remember { mutableStateOf(false) }

    // Helper functions để kiểm tra clipboard
    fun hasNumberInClipboard(context: Context): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!clipboard.hasPrimaryClip()) return false

        val clipData = clipboard.primaryClip
        val text = clipData?.getItemAt(0)?.text?.toString() ?: return false

        // Kiểm tra text có phải là dãy số thuần túy không (chỉ chứa số, không có chữ cái hay ký tự khác)
        return text.matches(Regex("^[0-9]+$"))
    }

    fun getNumberFromClipboard(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!clipboard.hasPrimaryClip()) return null

        val clipData = clipboard.primaryClip
        val text = clipData?.getItemAt(0)?.text?.toString() ?: return null

        // Kiểm tra text có phải là dãy số thuần túy không
        return if (text.matches(Regex("^[0-9]+$"))) text else null
    }

    fun handlePaste() {
        val clipboardNumber = getNumberFromClipboard(context)
        clipboardNumber?.let { number ->
            onTextChange?.invoke(number)
        }
    }

    // Kiểm tra clipboard khi component được tạo và lắng nghe thay đổi
    LaunchedEffect(Unit) {
        hasClipboardNumber = hasNumberInClipboard(context)

        // Lắng nghe thay đổi clipboard
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.addPrimaryClipChangedListener {
            hasClipboardNumber = hasNumberInClipboard(context)
        }
    }

    // Lấy thông tin SIM khi component được tạo
    LaunchedEffect(Unit) {
        simCards = SimInfoHelper.getSimCardInfo(context)
    }

    // Helper function to calculate cursor position in formatted text
    val calculateFormattedCursorPosition = { cleanText: String, cleanCursorPos: Int ->
        if (cleanText.isEmpty() || cleanCursorPos == 0) {
            0
        } else {
            val beforeCursor = cleanText.substring(0, cleanCursorPos.coerceAtMost(cleanText.length))
            val formattedBeforeCursor = beforeCursor.chunked(3).joinToString(" ")
            formattedBeforeCursor.length
        }
    }

    // State for managing cursor position and text
    var textValue by remember { mutableStateOf(current) }
    var cursorPosition by remember { mutableIntStateOf(current.length) }
    var pendingCleanCursorPos by remember { mutableIntStateOf(-1) }

    // Update text when current changes
    LaunchedEffect(current) {
        if (current != textValue) {
            textValue = current

            // If we have a pending cursor position from a recent operation, use it
            if (pendingCleanCursorPos >= 0) {
                val newCleanText = current.replace(" ", "")
                cursorPosition =
                    calculateFormattedCursorPosition(newCleanText, pendingCleanCursorPos)
                pendingCleanCursorPos = -1 // Reset pending position
            } else {
                // Otherwise, try to maintain relative cursor position
                val newCleanText = current.replace(" ", "")
                val oldCleanCursorPos =
                    textValue.replace(" ", "").length.coerceAtMost(newCleanText.length)
                cursorPosition = calculateFormattedCursorPosition(newCleanText, oldCleanCursorPos)
            }
        }
    }

    // Function to handle text and cursor updates
    val handleTextChange: (String, Int) -> Unit = { newText: String, newCursorPos: Int ->
        textValue = newText
        cursorPosition = newCursorPos
        // Notify parent about text change if callback is provided
        onTextChange?.invoke(newText)
    }

    // Function to handle key press with cursor position
    val handleKeyPress = { key: String ->
        if (onTextChange != null) {
            // If we have onTextChange callback, handle text internally
            val cleanText = textValue.replace(" ", "")
            val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length

            // Insert the new digit at the clean cursor position
            val newCleanText =
                cleanText.substring(0, cleanCursorPos) + key + cleanText.substring(cleanCursorPos)

            // Format the new text
            val formattedText = newCleanText.chunked(3).joinToString(" ")

            // Calculate new cursor position in formatted text
            val newCleanCursorPos = cleanCursorPos + 1
            val newFormattedCursorPos =
                calculateFormattedCursorPosition(newCleanText, newCleanCursorPos)

            // Update text and cursor
            handleTextChange(formattedText, newFormattedCursorPos)
        } else {
            // Old behavior - let parent handle the text
            val cleanText = textValue.replace(" ", "")
            val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length
            val newCleanCursorPos = cleanCursorPos + 1

            pendingCleanCursorPos = newCleanCursorPos
            onKeyPress(key)
        }
    }

    // Function to handle delete with cursor position
    val handleDelete = {
        if (cursorPosition > 0) {
            if (onTextChange != null) {
                // If we have onTextChange callback, handle text internally
                val cleanText = textValue.replace(" ", "")
                val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length

                if (cleanCursorPos > 0) {
                    // Remove the character before cursor in clean text
                    val newCleanText =
                        cleanText.substring(0, cleanCursorPos - 1) + cleanText.substring(
                            cleanCursorPos
                        )

                    // Format the new text
                    val formattedText = if (newCleanText.isEmpty()) "" else newCleanText.chunked(3)
                        .joinToString(" ")

                    // Calculate new cursor position in formatted text
                    val newCleanCursorPos = cleanCursorPos - 1
                    val newFormattedCursorPos =
                        calculateFormattedCursorPosition(newCleanText, newCleanCursorPos)

                    // Update text and cursor
                    handleTextChange(formattedText, newFormattedCursorPos)
                }
            } else {
                // Old behavior - let parent handle the text
                val cleanText = textValue.replace(" ", "")
                val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length

                if (cleanCursorPos > 0) {
                    val newCleanCursorPos = cleanCursorPos - 1
                    pendingCleanCursorPos = newCleanCursorPos
                    onDelete()
                }
            }
        }
    }

    val keys = listOf(
        "1" to "",
        "2" to "ABC",
        "3" to "DEF",
        "4" to "GHI",
        "5" to "JKL",
        "6" to "MNO",
        "7" to "PQRS",
        "8" to "TUV",
        "9" to "WXYZ",
        "*" to " ",
        "0" to "+",
        "#" to " "
    )
    Box(
        modifier = Modifier.height(500.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(13.dp))
            Row(
                modifier = Modifier.width(screenWidth()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Bên trái: Paste + Add Contact
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon Paste (chỉ hiện khi chưa có số và có số trong clipboard)
                    if (textValue.isEmpty() && hasClipboardNumber) {
                        Icon(
                            painter = painterResource(id = R.drawable.copy_01),
                            contentDescription = "Paste số từ clipboard",
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .clickable { handlePaste() }
                                .size(20.dp),
                            tint = Color(0x66000000)
                        )
                    }

                    // Icon Add Contact (chỉ hiện khi có text)
                    if (textValue.isNotEmpty()) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add_contact_dial_pad),
                            contentDescription = "Add Contact",
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .clickable { onAddContact() }
                                .size(20.dp),
                            tint = Color(0x66000000)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(20.dp))
                    }
                }

                // Giữa: TextField
                CustomTextFieldWithCursor(
                    text = textValue,
                    cursorPosition = cursorPosition,
                    onTextChange = handleTextChange,
                    onCursorPositionChange = { newPos ->
                        cursorPosition = newPos
                    },
                    modifier =  Modifier.width(screenWidth()-80.dp)
                        .padding(horizontal = 16.dp),
                    textStyle = TextStyle(
                        fontSize = 34.09.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF24A85D),
                        letterSpacing = 2.05.sp
                    )
                )

                // Bên phải: Delete
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                    contentDescription = "Xóa số",
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .clickable {
                            if (textValue.isNotEmpty()) {
                                handleDelete()
                            }
                        }
                        .size(20.dp),
                    tint = if (textValue.isNotEmpty()) Color(0x66000000) else Color(0x33000000)
                )
            }
            HorizontalDivider(
                color = Color(0xfff4f4f4)
            )
            Spacer(Modifier.height(30.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 35.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                userScrollEnabled = false
            ) {
                items(keys) { (digit, letters) ->
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clickable { handleKeyPress(digit) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = digit,
                                style = if (digit == "*" || digit == "#") {
                                    TextStyle(
                                        fontSize = 34.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x66000000),


                                        textAlign = TextAlign.Center,
                                    )
                                } else {
                                    TextStyle(
                                        fontSize = 34.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF000000),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            )
                            if (letters.isNotEmpty()) {
                                Text(
                                    text = letters,
                                    style = TextStyle(
                                        fontSize = 9.35.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(590),
                                        color = Color(0x66000000),

                                        textAlign = TextAlign.Center,
                                        letterSpacing = 0.06.sp,
                                    )
                                )
                            } else if (digit == "1") {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_for_1),
                                    contentDescription = null,
                                    tint = Color(0x66000000)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // SIM Selection Buttons
            if (simCards.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                val sim1 = simCards.getOrNull(0) ?: SimCardInfo(0, "SIM 1", "Unknown", "", false)
                val sim2 = simCards.getOrNull(1) ?: SimCardInfo(1, "SIM 2", "Unknown", "", false)

                if (simCards.size >= 2) {
                    // Hiển thị SimSelector khi có 2 SIM trở lên
                    SimSelector(
                        onSim1Click = {
                            if (textValue.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    textValue.replace(" ", ""),
                                    sim1
                                )
                            }
                        },
                        onSim2Click = {
                            if (textValue.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    textValue.replace(" ", ""),
                                    sim2
                                )
                            }
                        }
                    )
                } else {
                    // Hiển thị icon gọi điện khi chỉ có 1 SIM
                    Icon(
                        painter = painterResource(id = R.drawable.ic_call_dial_pad),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.clickable {
                            if (textValue.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    textValue.replace(" ", ""),
                                    sim1
                                )
                            }
                        }
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}