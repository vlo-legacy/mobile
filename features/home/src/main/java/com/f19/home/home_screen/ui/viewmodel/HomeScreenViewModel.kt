package com.f19.home.home_screen.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.f19.home.home_screen.ui.ContactItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

import android.Manifest
import android.content.ContentResolver
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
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
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

//@HiltViewModel
//class HomeScreenViewModel @Inject constructor(
////    private val checkPhoneUseCase: CheckPhoneUseCase
//) : ViewModel(){
//
//
//}

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    var contacts by mutableStateOf<List<ContactItem>>(emptyList())
        private set

//    init {
//        loadContacts()
//    }

     fun loadContacts() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                val resolver = context.contentResolver
                val cols = arrayOf(
                    ContactsContract.CommonDataKinds.Phone._ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                val cursor = resolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    cols, null, null,
                    "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
                ) ?: return@withContext emptyList<ContactItem>()

                val temp = mutableListOf<ContactItem>()
                while (cursor.moveToNext()) {
                    val id    = cursor.getString(0)
                    val name  = cursor.getString(1)
                    val phone = cursor.getString(2)
                    val lastCall = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -(0..30).random())
                    }.time
                    temp += ContactItem(id, name, phone, lastCall)
                }
                cursor.close()
                temp
            }
            contacts = list
        }
    }
}