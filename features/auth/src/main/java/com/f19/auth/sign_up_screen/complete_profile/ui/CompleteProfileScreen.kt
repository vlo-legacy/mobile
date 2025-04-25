package com.f19.auth.sign_up_screen.complete_profile.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.designsystem.R as R
import java.util.*
import androidx.compose.material3.OutlinedTextField
import com.f19.auth.sign_up_screen.complete_profile.ui.viewmodel.CompleteProfileViewModel
import com.f19.auth.sign_up_screen.sign_up.ui.viewmodel.SignUpViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteProfileScreen(
    navController: NavController,
    viewModel: CompleteProfileViewModel,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var expandedGender by remember { mutableStateOf(false) }
    val genders = listOf("Nam", "Nữ", "Khác")
    var selectedGender by remember { mutableStateOf(genders.first()) }

    // DatePickerDialog
    val calendar = Calendar.getInstance()
    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day ->
            birthDate = "%02d/%02d/%04d".format(day, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hoàn thiện hồ sơ", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(com.f19.resource.R.drawable.ic_arrow_left),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E2A)
                )
            )
        },
        containerColor = Color(0xFF1E1E2A)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(16.dp))
                // Avatar
                Box(contentAlignment = Alignment.BottomEnd) {
                    Image(
                        painter = painterResource(com.f19.resource.R.drawable.ic_ava),
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Icon(
                        painter = painterResource(com.f19.resource.R.drawable.ic_edit),
                        contentDescription = "Edit",
                        tint = Color(0xFF8E24AA),
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White, CircleShape)
                            .clickable { /* open image picker */ }
                    )
                }
                Spacer(Modifier.height(24.dp))

                // Name field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Họ và tên", color = Color(0xFFCCCCCC)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE040FB),
                        unfocusedBorderColor = Color(0xFF444454)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )
                Spacer(Modifier.height(16.dp))

                // Email field
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    leadingIcon = {
                        Icon(painter = painterResource(com.f19.resource.R.drawable.ic_mail), contentDescription = null)
                    },
                    placeholder = { Text("Email", color = Color(0xFFCCCCCC)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE040FB),
                        unfocusedBorderColor = Color(0xFF444454)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )
                Spacer(Modifier.height(16.dp))

                // Birthdate field
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = {},
                    leadingIcon = {
                        Icon(painter = painterResource(com.f19.resource.R.drawable.ic_calendar), contentDescription = null)
                    },
                    placeholder = { Text("Ngày sinh", color = Color(0xFFCCCCCC)) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable { datePicker.show() },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE040FB),
                        unfocusedBorderColor = Color(0xFF444454)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))

                // Gender dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedGender,
                    onExpandedChange = { expandedGender = !expandedGender }
                ) {
                    OutlinedTextField(
                        value = selectedGender,
                        onValueChange = {},
//                        leadingIcon = {
//                            Icon(painter = painterResource(R.drawable.ic_gender), contentDescription = null)
//                        },
                        placeholder = { Text("Giới tính", color = Color(0xFFCCCCCC)) },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGender)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE040FB),
                            unfocusedBorderColor = Color(0xFF444454)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .menuAnchor()
                    )
                    DropdownMenu(
                        expanded = expandedGender,
                        onDismissRequest = { expandedGender = false }
                    ) {
                        genders.forEach { gender ->
                            DropdownMenuItem(text = { Text(gender) }, onClick = {
                                selectedGender = gender
                                expandedGender = false
                            })
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))

                // Complete button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFE040FB), Color(0xFF9C27B0))
                            )
                        )
                        .clickable { /* onComplete */ },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Hoàn tất",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}