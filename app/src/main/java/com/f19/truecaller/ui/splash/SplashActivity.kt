package com.f19.truecaller.ui.splash
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.truecaller.AuthActivity
import com.f19.truecaller.MainActivity
import com.f19.truecaller.ui.theme.MyAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: UserSettingLocalRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        window.decorView
        super.onCreate(savedInstanceState)

        installSplashScreen().setKeepOnScreenCondition { true }

        lifecycleScope.launch(Dispatchers.IO) {
            val isLogin = authRepository.isLogin()

            val intent = if (!isLogin) {
                Intent(this@SplashActivity, AuthActivity::class.java)
            } else {
                Intent(this@SplashActivity, MainActivity::class.java).apply {
                    data = this@SplashActivity.intent.data
                }
            }

            withContext(Dispatchers.Main) {
                startActivity(intent)
                finish()
            }
        }
    }
}