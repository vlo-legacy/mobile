package com.f19.diler_screen.ui.view.compose

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import android.util.Log
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.f19.call.extensions.getSimInfo
import com.f19.model.SIMInfo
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
    val haptic = LocalHapticFeedback.current
    var simCards by remember { mutableStateOf<List<SIMInfo>>(emptyList()) }
    var hasClipboardNumber by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        simCards = context.getSimInfo()
    }
    var tfv by remember { mutableStateOf(TextFieldValue(current)) }

    fun hasNumberInClipboard(context: Context): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!clipboard.hasPrimaryClip()) return false

        val clipData = clipboard.primaryClip
        val text = clipData?.getItemAt(0)?.text?.toString() ?: return false

        return text.matches(Regex("^[0-9]+$"))
    }

    fun getNumberFromClipboard(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!clipboard.hasPrimaryClip()) return null

        val clipData = clipboard.primaryClip
        val text = clipData?.getItemAt(0)?.text?.toString() ?: return null

        return if (text.matches(Regex("^[0-9]+$"))) text else null
    }

    fun handlePaste() {
        val clipboardNumber = getNumberFromClipboard(context)
        clipboardNumber?.let { number ->
            tfv = tfv.copy(
                text = number,
                selection = TextRange(number.length)
            )
            onTextChange?.invoke(number)
        }
    }


    LaunchedEffect(Unit) {
        hasClipboardNumber = hasNumberInClipboard(context)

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

    val handleKeyPress = { key: String ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (onTextChange != null) {
            val sel = readSelectionFromView()
            tfv = insertAtCursor(tfv.copy(selection = sel), key) // chỉ set state
            onTextChange.invoke(tfv.text)
        } else {
            onKeyPress(key)
        }
    }

    val handleDelete = {
        if (tfv.text.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (onTextChange != null) {
                val sel = readSelectionFromView()
                tfv = backspaceAtCursor(tfv.copy(selection = sel)) // chỉ set state
                onTextChange.invoke(tfv.text)
            } else onDelete()
        }
    }

    val handleClearAll = {
        if (tfv.text.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (onTextChange != null) {
                tfv = TextFieldValue("", TextRange.Zero)
                onTextChange.invoke("")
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

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            if (tfv.text.isEmpty() && hasClipboardNumber) {
                Icon(
                    painter = painterResource(id = R.drawable.copy_01),
                    contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_pasteFromClipboard),
                    modifier = Modifier
                        .clickable { handlePaste() }
                        .size(20.dp),
                    tint = Color.Gray
                )
            } else if (tfv.text.isNotEmpty()) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add_contact_dial_pad),
                    contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_addContact),
                    modifier = Modifier
                        .clickable { onAddContact() }
                        .size(20.dp),
                    tint = Color(0x66000000)
                )
            }

            DisableSoftKeyboard {
                BasicTextField(
                    value = tfv,
                    onValueChange = { newValue ->
                        val filtered = newValue.copy(
                            text = newValue.text.filter { it.isDigit() || it == '*' || it == '#' || it == '+' }
                        )
                        tfv = filtered
                        onTextChange?.invoke(filtered.text)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                        .wrapContentHeight(),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 34.sp,
                        fontFamily = sfPro,
                        lineHeight = 34.sp,
                        color = Color(0xFF24A85D),
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        innerTextField()
                    }
                )
            }

            if (tfv.text.isNotEmpty()) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                    contentDescription = stringResource(com.f19.l10n.R.string.dialPad_contentDescription_deleteNumber),
                    modifier = Modifier
                        .size(20.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { handleDelete() },
                                onLongPress = { handleClearAll() }
                            )
                        },
                    tint = Color(0x66000000)
                )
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
                        .clip(CircleShape)
                        .clickable { handleKeyPress(digit) },
                    contentAlignment = Alignment.Center
                ) {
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

        if (simCards.isNotEmpty()) {
            val sim1 = simCards[0]

            if (simCards.size >= 2) {
                val sim2 = simCards[1]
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