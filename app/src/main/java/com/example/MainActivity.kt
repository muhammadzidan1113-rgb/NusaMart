package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.NusaMartConstants
import com.example.model.UserRole
import com.example.ui.components.NusaMartToastOverlay
import com.example.ui.screens.AuthModalDialog
import com.example.ui.screens.BuyerWorkspace
import com.example.ui.screens.CourierWorkspace
import com.example.ui.screens.EditorLoginDialog
import com.example.ui.screens.EditorWorkspace
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.SellerWorkspace
import com.example.ui.theme.Forest800
import com.example.ui.theme.NusaMartTheme
import com.example.viewmodel.NusaMartViewModel
import com.example.web.NusaMartLocalWebServer
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureAppCheck(this, intent)
        NusaMartLocalWebServer.ensureStarted(applicationContext)

        enableEdgeToEdge()
        setContent {
            val appViewModel: NusaMartViewModel = viewModel()
            val state by appViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.products, state.orders.size, state.users.size) {
                NusaMartLocalWebServer.liveCatalogJsonProvider = {
                    val productsArr = JSONArray()
                    state.products.forEach { prod ->
                        val safeImage = if (prod.image.startsWith("http", ignoreCase = true)) {
                            prod.image
                        } else {
                            "/bg.jpg"
                        }
                        productsArr.put(
                            JSONObject().apply {
                                put("id", prod.id)
                                put("sellerId", prod.sellerId)
                                put("storeName", prod.storeName)
                                put("name", prod.name)
                                put("category", prod.category)
                                put("price", prod.price)
                                put("stock", prod.stock)
                                put("image", safeImage)
                            }
                        )
                    }
                    JSONObject().apply {
                        put("products", productsArr)
                        put("ordersCount", state.orders.size)
                        put("usersCount", state.users.size)
                    }.toString()
                }
            }

            NusaMartTheme(darkTheme = state.isDarkTheme) {
                NusaMartAppRoot(viewModel = appViewModel)
            }
        }
    }
}

@Composable
fun NusaMartAppRoot(
    viewModel: NusaMartViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showAuthModal by remember { mutableStateOf(false) }
    var authIsRegister by remember { mutableStateOf(false) }
    var authDefaultRole by remember { mutableStateOf(UserRole.BUYER) }
    var showEditorLoginModal by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!state.isLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Forest800)
            }
        } else {
            val user = state.currentUser
            when {
                user == null -> {
                    LandingScreen(
                        onOpenAuth = { isRegister, role ->
                            authIsRegister = isRegister
                            authDefaultRole = role
                            showAuthModal = true
                        },
                        onOpenEditorLogin = { showEditorLoginModal = true }
                    )
                }
                user.role == UserRole.BUYER -> BuyerWorkspace(state = state, viewModel = viewModel)
                user.role == UserRole.SELLER -> SellerWorkspace(state = state, viewModel = viewModel)
                user.role == UserRole.COURIER -> CourierWorkspace(state = state, viewModel = viewModel)
                user.role == UserRole.EDITOR && user.googleLinked == NusaMartConstants.EDITOR_EMAIL -> {
                    EditorWorkspace(state = state, viewModel = viewModel)
                }
                else -> {
                    LandingScreen(
                        onOpenAuth = { isRegister, role ->
                            authIsRegister = isRegister
                            authDefaultRole = role
                            showAuthModal = true
                        },
                        onOpenEditorLogin = { showEditorLoginModal = true }
                    )
                }
            }
        }

        if (showAuthModal) {
            AuthModalDialog(
                initialIsRegister = authIsRegister,
                initialRole = authDefaultRole,
                failedAttempts = state.failedLoginAttempts,
                hasGeneratedOtp = state.generatedOtp != null,
                prefillRecoveryUsername = state.recoveryTargetUsername,
                mapProvider = state.preferredMapProvider,
                onMapProviderChange = { viewModel.setPreferredMapProvider(it) },
                onDismiss = { showAuthModal = false },
                onLogin = { username, password, role, plate, onRoleAdjust, onRedirectForgot ->
                    viewModel.login(username, password, role, plate, onRoleAdjust, onRedirectForgot)
                },
                onGoogleLogin = { role -> viewModel.loginWithGoogle(role) },
                onRegister = { role, fullName, username, day, month, year, p1, p2, gmail, avatar, bWa, bAddr, bLat, bLng, sName, sCat, sWa, sAddr, sLat, sLng, sConsent, cVeh, cPlate, cWa, cConsent ->
                    viewModel.registerUser(
                        role, fullName, username, day, month, year, p1, p2, gmail, avatar,
                        bWa, bAddr, bLat, bLng,
                        sName, sCat, sWa, sAddr, sLat, sLng, sConsent, cVeh, cPlate, cWa, cConsent
                    )
                },
                onSendOtp = { target -> viewModel.sendRecoveryOtp(target) },
                onVerifyOtpReset = { otp, newPass -> viewModel.verifyOtpAndResetPassword(otp, newPass) }
            )
        }

        if (showEditorLoginModal) {
            EditorLoginDialog(
                onDismiss = { showEditorLoginModal = false },
                onSubmit = { email, password -> viewModel.loginEditor(email, password) }
            )
        }

        NusaMartToastOverlay(
            toast = state.activeToast,
            onDismiss = { viewModel.dismissToast() }
        )
    }
}
