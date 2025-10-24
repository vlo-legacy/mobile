package com.f19.truecaller

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.f19.auth.check_otp_screen.ui.view.OtpCheckScreen
import com.f19.auth.check_phone.ui.view.CheckPhoneScreen
import com.f19.auth.create_name_screen.ui.view.CreateNameScreen
import com.f19.auth.otp_spam_screen.OtpSpamScreen
import com.f19.common.constants.CallGraph
import com.f19.common.constants.CheckPhone
import com.f19.common.constants.CreateName
import com.f19.common.constants.OtpCheck
import com.f19.common.constants.OtpSpamScreen
import com.f19.common.constants.PermissionLockScreen
import com.f19.common.constants.PrivacyPolicy
import com.f19.common.constants.TermsOfService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val layoutDirection = LocalLayoutDirection.current

            Scaffold(
                containerColor = Color.White,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = CheckPhone,
                    modifier = Modifier
                        .padding(
                            start = it.calculateStartPadding(layoutDirection),
                            end = it.calculateEndPadding(layoutDirection),
                        ),
                    enterTransition = {
                        fadeIn(animationSpec = tween(0))
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(0))
                    },
                    popExitTransition = {
                        fadeOut(animationSpec = tween(0))
                    },
                    popEnterTransition = {
                        fadeIn(animationSpec = tween(0))
                    }
                ) {
                    composable<CheckPhone> {
                        CheckPhoneScreen(
                            navigateToOtpCheck = { otpVerificationArgs ->
                                navController.navigate(
                                    OtpCheck(
                                        otpVerificationArgs.phoneNumber,
                                        otpVerificationArgs.flowId,
                                        otpVerificationArgs.authType.name
                                    )
                                )
                            },
                            navigateToOtpSpam = { expiredAt ->
                                navController.navigate(OtpSpamScreen(expiredAt))
                            },
                            navigateToTerms = {
                                navController.navigate(TermsOfService)
                            },
                            navigateToPolicy = {
                                navController.navigate(PrivacyPolicy)
                            }
                        )
                    }

                    composable<OtpCheck> { backStackEntry ->
                        val otpVerificationArgs = backStackEntry.toRoute<OtpCheck>()

                        OtpCheckScreen(
                            phoneNumber = otpVerificationArgs.phoneNumber,
                            flow = otpVerificationArgs.flow,
                            step = otpVerificationArgs.step,
                            navigateRegister = { registerArgs ->
                                navController.navigate(
                                    CreateName(
                                        registerArgs.phoneNumber,
                                        registerArgs.otp,
                                        registerArgs.flowId
                                    )
                                ) {
                                    popUpTo<OtpCheck> { inclusive = true }
                                }
                            },
                            onBackPressed = navController::navigateUp,
                            navigateToHomeScreen = {
                                val intent = Intent(this@AuthActivity, MainActivity::class.java)

                                startActivity(intent)
                                finish()
                            },
                            navigateToOtpSpam = { expiredAt ->
                                navController.navigate(OtpSpamScreen(expiredAt))
                            },
                        )
                    }

                    composable<CreateName> {
                        val args = it.toRoute<CreateName>()

                        CreateNameScreen(
                            phoneNumber = args.phoneNum,
                            otp = args.otp,
                            flow = args.flow,
                            navigateToHomeScreen = {
                                val intent = Intent(this@AuthActivity, MainActivity::class.java)

                                startActivity(intent)
                                finish()
                            },
                            onBackPressed = navController::navigateUp,
                        )
                    }

                    composable<OtpSpamScreen> {
                        val args = it.toRoute<OtpSpamScreen>()

                        OtpSpamScreen(
                            expiredAt = args.expiredAt,
                            onBackPress = navController::navigateUp
                        )
                    }
                }
            }
        }
    }
}