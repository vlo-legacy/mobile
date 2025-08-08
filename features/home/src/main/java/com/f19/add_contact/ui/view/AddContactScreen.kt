package com.f19.add_contact.ui.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import com.f19.add_contact.ui.event.AddContactScreenEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.add_contact.ui.viewmodel.AddContactScreenViewModel

@Composable
fun AddContactScreen(
    navController: NavController,
    viewModel: AddContactScreenViewModel
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top Bar
        TopBar(
            onBackClick = {},
            onSaveClick = {
                viewModel.handleEvent(AddContactScreenEvent.SaveContact)

            }
        )

        // Profile Picture Section
        ProfilePictureSection()

        // Input Fields
        InputFields(
            firstName = state.firstName,
            onFirstNameChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateFirstName(it)) },
            lastName = state.lastName,
            onLastNameChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateLastName(it)) },
            phoneNumber = state.phoneNumber,
            onPhoneNumberChange = { viewModel.handleEvent(AddContactScreenEvent.UpdatePhoneNumber(it)) },
            countryCode = state.countryCode,
            onCountryCodeChange = { viewModel.handleEvent(AddContactScreenEvent.UpdateCountryCode(it)) }
        )

        // Error message
        state.error?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Loading indicator
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF24A85D)
                )
            }
        }
    }
}

@Composable
fun TopBar(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier
                .size(24.dp)
                .clickable { onBackClick() },
            tint = Color.Black
        )

        // Title
        Text(
            text = "Người liên hệ mới",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )

        // Save button
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Save",
            modifier = Modifier
                .size(24.dp)
                .clickable { onSaveClick() },
            tint = Color(0xFF24A85D) // Green color
        )
    }
}

@Composable
fun ProfilePictureSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        // Main profile picture
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5))
                .border(2.dp, Color(0xFFE0E0E0), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile Picture",
                modifier = Modifier.size(60.dp),
                tint = Color(0xFF9E9E9E)
            )
        }

        // Camera icon overlay
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF24A85D))
                .border(3.dp, Color.White, CircleShape)
                .align(Alignment.BottomEnd)
                .offset(x = (-8).dp, y = (-8).dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Add Photo",
                modifier = Modifier.size(20.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
fun InputFields(
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // First Name Field
        InputField(
            label = "Tên",
            value = firstName,
            onValueChange = onFirstNameChange,
            isRequired = true,
            isFocused = true
        )

        // Last Name Field
        InputField(
            label = "Họ",
            value = lastName,
            onValueChange = onLastNameChange,
            isRequired = false,
            isFocused = false
        )

        // Phone Number Field
        PhoneNumberField(
            label = "Số điện thoại",
            phoneNumber = phoneNumber,
            onPhoneNumberChange = onPhoneNumberChange,
            countryCode = countryCode,
            onCountryCodeChange = onCountryCodeChange
        )
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isRequired: Boolean,
    isFocused: Boolean
) {
    Column {
        // Label
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            if (isRequired) {
                Text(
                    text = " *",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Red
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input field
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(
                    width = if (isFocused) 2.dp else 1.dp,
                    color = if (isFocused) Color(0xFF24A85D) else Color(0xFFE0E0E0),
                    shape = RoundedCornerShape(8.dp)
                )
                .background(Color(0xFFFAFAFA))
                .padding(horizontal = 16.dp),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 16.sp,
                color = Color.Black
            ),
            singleLine = true
        )
    }
}

@Composable
fun PhoneNumberField(
    label: String,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit
) {
    Column {
        // Label
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = " *",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Red
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Phone number input field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                .background(Color(0xFFFAFAFA))
        ) {
            // Country code section
            Row(
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxHeight()
                    .background(Color(0xFFF5F5F5))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = countryCode,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select Country Code",
                    modifier = Modifier.size(16.dp),
                    tint = Color.Gray
                )
            }

            // Vertical separator
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFE0E0E0))
            )

            // Phone number input
            BasicTextField(
                value = phoneNumber,
                onValueChange = onPhoneNumberChange,
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                )
            )
        }
    }
} 