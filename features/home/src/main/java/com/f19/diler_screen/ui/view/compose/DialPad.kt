package com.f19.diler_screen.ui.view.compose

import android.content.Context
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.res.stringResource
import com.f19.resource.R
import com.f19.call.helpers.SimInfoHelper
import com.f19.call.helpers.SimCardInfo
import com.f19.call.helpers.CallUtils
//import fzPoppins
import com.f19.designsystem.constants.DeviceUtils.screenWidth
import android.content.ClipboardManager
import sfPro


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

    // Lấy thông tin SIM khi component được tạo
    LaunchedEffect(Unit) {
        simCards = SimInfoHelper.getSimCardInfo(context)
    }
    var tfv by remember { mutableStateOf(TextFieldValue(current)) }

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
            // Cập nhật state local với text mới và đặt con trỏ ở cuối
            tfv = tfv.copy(
                text = number,
                selection = TextRange(number.length)
            )
            // Gọi callback để thông báo thay đổi
            onTextChange?.invoke(number)
        }
    }


    LaunchedEffect(Unit) {
        hasClipboardNumber = hasNumberInClipboard(context)

        // Lắng nghe thay đổi clipboard
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.addPrimaryClipChangedListener {
            hasClipboardNumber = hasNumberInClipboard(context)
        }
    }

    LaunchedEffect(current) {
        if (current != tfv.text) {
            val s = tfv.selection.start.coerceIn(0, current.length)
            val e = tfv.selection.end.coerceIn(0, current.length)
            tfv = tfv.copy(text = current, selection = TextRange(s, e))
        }
    }

    var editRef by remember { mutableStateOf<NoImeEditText?>(null) }

    fun readSelectionFromView(): TextRange {
        val et = editRef
        return if (et != null) {
            TextRange(
                et.selectionStart.coerceIn(0, tfv.text.length),
                et.selectionEnd.coerceIn(0, tfv.text.length)
            )
        } else tfv.selection
    }

// Bấm số:
    val handleKeyPress = { key: String ->
        if (onTextChange != null) {
            val sel = readSelectionFromView()
            tfv = insertAtCursor(tfv.copy(selection = sel), key) // chỉ set state
            onTextChange.invoke(tfv.text)
        } else {
            onKeyPress(key)
        }
    }

// Xoá:
    val handleDelete = {
        if (tfv.text.isNotEmpty()) {
            if (onTextChange != null) {
                val sel = readSelectionFromView()
                tfv = backspaceAtCursor(tfv.copy(selection = sel)) // chỉ set state
                onTextChange.invoke(tfv.text)
            } else onDelete()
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
                if (tfv.text.isEmpty() && hasClipboardNumber) {
                    Icon(
                        painter = painterResource(id = R.drawable.copy_01),
                        contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_pasteFromClipboard),
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .clickable { handlePaste() }
                            .size(20.dp),
                        tint = Color.Gray
                    )
                }

                if (tfv.text.isNotEmpty()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add_contact_dial_pad),
                        contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_addContact),
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .clickable { onAddContact() }
                            .size(20.dp),
                        tint = Color.Gray
                    )
                } else {
                    Spacer(modifier = Modifier.size(20.dp))
                }
                DialerEditTextNoIme(
                    state = tfv,
                    onStateChange = {tfv = it; onTextChange?.invoke(it.text)},
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    onViewReady = { et -> editRef = et }
                )
                // Bên phải: Delete
                if (tfv.text.isNotEmpty()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                        contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_deleteNumber),
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .clickable {
                                handleDelete()
                            }
                            .size(20.dp),
                        tint = Color.Gray
                    )
                } else {
                    Spacer(modifier = Modifier.size(20.dp))
                }
            }
            HorizontalDivider(
                color = Color(0xfff4f4f4)
            )
            Spacer(Modifier.height(8.dp))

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
                                        fontFamily = sfPro,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x66000000),


                                        textAlign = TextAlign.Center,
                                    )
                                } else {
                                    TextStyle(
                                        fontSize = 34.sp,
                                        fontFamily = sfPro,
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
                                        fontFamily = sfPro,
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
                val sim1 = simCards.getOrNull(0) ?: SimCardInfo(0, context.getString(com.f19.l10n.R.string.dialPad_sim1_defaultName), context.getString(com.f19.l10n.R.string.dialPad_carrier_unknown), "", false)
                val sim2 = simCards.getOrNull(1) ?: SimCardInfo(1, context.getString(com.f19.l10n.R.string.dialPad_sim2_defaultName), context.getString(com.f19.l10n.R.string.dialPad_carrier_unknown), "", false)

                if (simCards.size >= 2) {
                    // Hiển thị SimSelector khi có 2 SIM trở lên
                    SimSelector(
                        onSim1Click = {
                            if (tfv.text.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    tfv.text.replace(" ", ""),
                                    sim1
                                )
                            }
                        },
                        onSim2Click = {
                            if (tfv.text.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    tfv.text.replace(" ", ""),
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
                            if (tfv.text.isNotEmpty()) {
                                CallUtils.handleCallWithSim(
                                    context,
                                    tfv.text.replace(" ", ""),
                                    sim1
                                )
                            }
                        }
                    )
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }
}

