package com.f19.view_profile.ui.view

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.f19.call.extensions.baseConfig
import com.f19.common.constants.AddContact
import com.f19.common.constants.CallLogAll
import com.f19.common.constants.EditContact
import com.f19.common.constants.MessageDetail
import com.f19.common.constants.ReportPhone
import com.f19.common.constants.ReportPhoneLog
import com.f19.common.constants.ViewProfile
import com.f19.designsystem.theme.TrueCallerAppTheme
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale


@AndroidEntryPoint
class ViewProfileActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_PHONE_NUMBER = "EXTRA_PHONE_NUMBER"
        private const val EXTRA_PHONE_CONTACT_ID = "EXTRA_PHONE_CONTACT_ID"

        fun start(context: Context, phoneNumber: String, contactId: String) {
            val intent = Intent(context, ViewProfileActivity::class.java).apply {
                putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(EXTRA_PHONE_CONTACT_ID, contactId)
            }
            context.startActivity(intent)
        }
    }

    private lateinit var navController: NavHostController // Lưu NavController để tái sử dụng

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TaskCheck", "${this::class.java.simpleName} taskId=$taskId")
        val phoneNumber = getPhoneNumberFromIntent(intent)
        val contactId = getContactIdFromIntent(intent)
        Log.d("ViewProfileActivity", "onCreate: phoneNumber=$phoneNumber, contactId=$contactId")

        setContent {
            TrueCallerAppTheme {
                navController = rememberNavController()
                val viewModel: ViewProfileScreenViewModel = hiltViewModel()

                ViewProfileNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    phoneNumber = phoneNumber,
                    contactId = contactId
                )
            }
        }
    }

    private fun getPhoneNumberFromIntent(intent: Intent): String {
        // Thử lấy từ extras với các key khác nhau
        return intent.getStringExtra("phone_number")
            ?: ""
    }

    private fun getContactIdFromIntent(intent: Intent): String {
        // Thử lấy từ extras với các key khác nhau
        return intent.getStringExtra("contact_id")
            ?: ""
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.baseConfig.userSetLanguage
        val config = Configuration(newBase.resources.configuration)
        lang?.let {
            config.setLocale(Locale(lang))
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val phoneNumber = getPhoneNumberFromIntent(intent)
        val contactId = getContactIdFromIntent(intent)
        Log.d("ViewProfileActivity", "onNewIntent: phoneNumber=$phoneNumber, contactId=$contactId")

        if (phoneNumber.isNotEmpty()) {
            // Điều hướng đến ViewProfileScreen với params mới
            navController.navigate("view_profile?phoneNumber=$phoneNumber&contactId=$contactId") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            Log.e("ViewProfileActivity", "phoneNumber rỗng, đóng Activity")
            finish()
        }
    }
}

@Composable
fun ViewProfileNavHost(
    navController: NavHostController,
    viewModel: ViewProfileScreenViewModel,
    phoneNumber: String,
    contactId: String
) {
    NavHost(navController, startDestination = "entry") {
        composable("entry") {
            if (phoneNumber.isNotEmpty()) {
                navController.navigate("view_profile?phoneNumber=$phoneNumber&contactId=$contactId") {
                    popUpTo("entry") { inclusive = true }
                    launchSingleTop = true
                }
            } else {
                Log.e("ViewProfileNavHost", "phoneNumber rỗng, đóng Activity")
                navController.navigateUp()
            }
        }
        composable(
            route = "${ViewProfile}?phoneNumber={phoneNumber}&contactId={contactId}",
            arguments = listOf(
                navArgument("phoneNumber") {
                    type = NavType.StringType
                    nullable = false
                    defaultValue = ""
                },
                navArgument("contactId") {
                    type = NavType.StringType
                    nullable = false
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val phoneNumberArg = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            val contactIdArg = backStackEntry.arguments?.getString("contactId") ?: ""
            if (phoneNumberArg.isNotEmpty()) {
                ViewProfileScreen(
                    phoneNumber = phoneNumberArg,
                    contactId = contactIdArg,
                    fromDialog = true,
                    isInActivity = true,
                    onBackPressed = navController::navigateUp,
                    navigateToAddContact = { phoneNumber ->
                        navController.navigate(AddContact(phoneNumber, false))
                    },
                    navigateToEditContact = { phoneNumber ->
                        navController.navigate(EditContact(phoneNumber))
                    },
                    navigateToDetailMessage = { threadId, address, name ->
                        navController.navigate(
                            MessageDetail(
                                threadId,
                                name,
                                address
                            )
                        ) {
                            popUpTo<MessageDetail> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    navigateToReportPhone = { phoneNumber ->
                        navController.navigate(ReportPhone(phoneNumber))
                    },
                    navigateToReportPhoneLog = { phoneNumber ->
                        navController.navigate(ReportPhoneLog(phoneNumber))

                    },
                    navigateToCallLog = { phoneNumber ->
                        navController.navigate(CallLogAll(phoneNumber))
                    }
                )
            } else {
                Log.e("ViewProfileNavHost", "phoneNumber không hợp lệ, quay lại")
                navController.navigateUp()
            }
        }
        
        // Thêm các routes cần thiết cho navigation
//        addContact(navController = navController,)
//        reportPhone(navController = navController, )
//        reportPhoneLog(navController = navController, )
//        callLogAll(navController = navController)
//        editContact(navController = navController,)
    }
}