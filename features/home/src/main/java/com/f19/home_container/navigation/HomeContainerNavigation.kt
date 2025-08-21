package com.f19.home_container.navigation

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

@RequiresApi(Build.VERSION_CODES.Q)
fun NavGraphBuilder.homeContainer(
    navController: NavHostController,
    snackbarViewModel: AppSnackbarViewModel,
) {

    composable(route = Destination.HomeContainer.path) {
        val activity = LocalActivity.current
        LaunchedEffect(Unit) {
            activity?.let {
                val params = ConsentRequestParameters
                    .Builder()
                    .setConsentDebugSettings(
                        ConsentDebugSettings.Builder(activity)
                            .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                            .build()
                    )
                    .build()

                val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
                consentInformation.requestConsentInfoUpdate(
                    activity,
                    params,
                    {
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { }
                    },
                    {}
                )
            }
        }
        HomeContainerRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
        )
    }

}