package com.matchly.predictions

import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.matchly.predictions.R
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.matchly.predictions.data.PredictionRepository
import com.matchly.predictions.ui.MatchlyApp
import com.matchly.predictions.viewmodel.MatchViewModel
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel

class MainActivity : ComponentActivity() {
    
    private val oneSignalAppId = "09a76635-b5ee-42bf-9c6a-1c05641217a4"
    private val viewModel: MatchViewModel by viewModels()

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { idToken ->
                viewModel.signInWithGoogle(idToken)
            } ?: run {
                Log.e("LOGIN_DEBUG", "Google Sign-In failed: idToken is null")
                android.widget.Toast.makeText(this, "Giriş Hatası: idToken alınamadı.", android.widget.Toast.LENGTH_LONG).show()
            }
        } catch (e: ApiException) {
            Log.e("LOGIN_DEBUG", "Google Sign-In ApiException: statusCode=${e.statusCode}, message=${e.message}")
            android.widget.Toast.makeText(this, "Google Giriş Hatası (${e.statusCode}): ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // TEST İÇİN EKRAN GÖRÜNTÜSÜ ALMAK İSTERSENİZ: 'ALLOW_SCREENSHOTS_FOR_TESTING' değerini true yapabilirsiniz.
        val allowScreenshotsForTesting = false 
        if (!allowScreenshotsForTesting) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        
        PredictionRepository.initialize(this)
        try {
            OneSignal.Debug.logLevel = LogLevel.VERBOSE
            OneSignal.initWithContext(this, oneSignalAppId)
        } catch (e: Exception) {
            Log.e("MainActivity", "OneSignal Init Error", e)
        }

        setContent {
            val screenshotAllowed by viewModel.isScreenshotAllowed.collectAsState()
            
            DisposableEffect(screenshotAllowed) {
                if (screenshotAllowed) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose {}
            }

            MatchlyApp(
                viewModel = viewModel, 
                onGoogleLogin = { startGoogleLogin() },
            )
        }
    }

    private fun startGoogleLogin() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(this, gso)
        googleSignInLauncher.launch(client.signInIntent)
    }

    fun launchInAppReview() {
        try {
            val manager = com.google.android.play.core.review.ReviewManagerFactory.create(this)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result
                    manager.launchReviewFlow(this, reviewInfo)
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "In-App Review Error", e)
        }
    }
}
