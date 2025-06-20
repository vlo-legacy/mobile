package com.f19.callscreening.model

import android.telecom.CallAudioState
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.f19.l10n.R
import com.f19.resource.R as AppImages

enum class AudioRoute(val route: Int, @StringRes val stringRes: Int, @DrawableRes val iconRes: Int) {
    SPEAKER(CallAudioState.ROUTE_SPEAKER, R.string.audio_route_speaker, AppImages.drawable.ic_volume_up_vector),
    EARPIECE(CallAudioState.ROUTE_EARPIECE, R.string.audio_route_earpiece, AppImages.drawable.ic_volume_down_vector),
    BLUETOOTH(CallAudioState.ROUTE_BLUETOOTH, R.string.audio_route_bluetooth, AppImages.drawable.ic_bluetooth_audio_vector),
    WIRED_HEADSET(CallAudioState.ROUTE_WIRED_HEADSET, R.string.audio_route_wired_headset, AppImages.drawable.ic_headset_vector),
    WIRED_OR_EARPIECE(CallAudioState.ROUTE_WIRED_OR_EARPIECE, R.string.audio_route_wired_or_earpiece, AppImages.drawable.ic_volume_down_vector);

    companion object {
        fun fromRoute(route: Int?) = values().firstOrNull { it.route == route }
    }
}