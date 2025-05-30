package com.f19.home.home_screen.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.ImageLoader
//import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import com.f19.home.home_screen.ui.ContactItem
import com.f19.home.home_screen.ui.viewmodel.HomeScreenViewModel
import java.util.Locale
import android.Manifest
import android.content.ContentResolver
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

import com.f19.resource.R
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeScreenViewModel
) {
    var search by remember { mutableStateOf("") }
    var tabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Tất cả", "Đã chặn", "Yêu thích")

    // 1. Launcher xin permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.loadContacts()  // chỉ load khi đã có quyền
        }
    }

    // 2. Khi lần đầu vào screen, tự động launch xin quyền
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    Scaffold(
        topBar = {
            Column {
                Spacer(modifier = Modifier.height(50.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Tìm kiếm số điện thoại, liên hệ…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = CircleShape,
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
//                        containerColor = Color(0xFFF2F3F5),
//                        unfocusedBorderColor = Color.Transparent,
//                        focusedBorderColor = Color.Green
                    )
                )
                // Tabs
                TabRow(selectedTabIndex = tabIndex) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = tabIndex == i,
                            onClick = { tabIndex = i },
                            text = { Text(title) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* mở dial pad */ }) {
                Icon(Icons.Default.Phone, contentDescription = "Dial")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true, onClick = { /* Calls */ },
                    icon = { Icon(painterResource(id = R.drawable.call), null) }, label = { Text("Cuộc gọi") }
                )
                NavigationBarItem(
                    selected = false, onClick = { /* Messages */ },
                    icon = { Icon(painterResource(id = R.drawable.chat), null) }, label = { Text("Tin nhắn") }
                )
                NavigationBarItem(
                    selected = false, onClick = { /* Contacts */ },
                    icon = { Icon(painterResource(id = R.drawable.contacts), null) }, label = { Text("Danh bạ") }
                )
                NavigationBarItem(
                    selected = false, onClick = { /* Account */ },
                    icon = { Icon(painterResource(id = R.drawable.user), null) }, label = { Text("Tài khoản") }
                )
                NavigationBarItem(
                    selected = false, onClick = { /* Settings */ },
                    icon = { Icon(painterResource(id = R.drawable.setting), null) }, label = { Text("Cài đặt") }
                )
            }
        }
    ) { padding ->
        // Filter + search
        val filtered = viewModel.contacts
            .filter {
                it.name.contains(search, true) ||
                        it.phone.contains(search)
            }
            .filter {
                when (tabIndex) {
                    1 -> it.isBlocked
                    2 -> it.isFavorite
                    else -> true
                }
            }

        LazyColumn(
            contentPadding = padding,
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { c ->
                ContactListItem(c)
                Divider()
            }
        }
    }
}

@Composable
fun ContactListItem(c: ContactItem) {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* gọi điện */ }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar placeholder
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Gray)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(c.name, fontWeight = FontWeight.Medium)
                if (c.isBlocked) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Block, contentDescription = "Blocked", tint = Color.Red)
                }
                if (c.isFavorite) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Favorite, contentDescription = "Fav", tint = Color.Magenta)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(c.phone, style = MaterialTheme.typography.bodySmall)
        }
        c.lastCall?.let {
            Text(sdf.format(it), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Default.Phone, contentDescription = "Call", tint = Color.Green)
    }
}