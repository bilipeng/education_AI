package com.example.education_ai.navigation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.education_ai.EducationAIApp
import com.example.education_ai.ui.screens.analysis.AnalysisScreen
import com.example.education_ai.ui.screens.home.HomeScreen
import com.example.education_ai.ui.screens.login.LoginScreen
import com.example.education_ai.ui.screens.mistakes.MistakesScreen
import com.example.education_ai.ui.screens.profile.ProfileScreen
import com.example.education_ai.ui.screens.diagnosis.DiagnosisScreen
import com.example.education_ai.ui.screens.mistakes.MistakeDetailScreen
import com.example.education_ai.ui.screens.review.ReviewScreen
import com.example.education_ai.ui.screens.scan.ScanScreen
import com.example.education_ai.ui.screens.settings.AiSettingsScreen

@Composable
fun AppNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val context = LocalContext.current
    val container = (context.applicationContext as EducationAIApp).container
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val hasUser = container.userRepository.restoreSession()
        startDestination = if (hasUser) Screen.Home.route else Screen.Login.route
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action == "com.example.education_ai.SHOW_SCAN") {
                    val uri = intent.getStringExtra("image_uri") ?: return
                    navController.navigate("scan?imageUri=${java.net.URLEncoder.encode(uri, "UTF-8")}")
                }
            }
        }
        val filter = IntentFilter("com.example.education_ai.SHOW_SCAN")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        onDispose { context.unregisterReceiver(receiver) }
    }

    val showBottomBar = Screen.bottomNavItems.any { it.route == currentRoute }

    if (startDestination == null) return

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) 80.dp else 0.dp),
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(onNavigateToScan = { navController.navigate("scan") })
            }
            composable(Screen.Mistakes.route) {
                MistakesScreen(onMistakeClick = { id -> navController.navigate("mistake_detail/$id") })
            }
            composable(Screen.Analysis.route) { AnalysisScreen() }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToAiSettings = { navController.navigate("ai_settings") },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
            composable("scan?imageUri={imageUri}") { backStackEntry ->
                val imageUri = backStackEntry.arguments?.getString("imageUri")?.ifBlank { null }
                ScanScreen(
                    initialImageUri = imageUri,
                    onNavigateToDiagnosis = { questionText, imgUri ->
                        navController.navigate("diagnosis/${java.net.URLEncoder.encode(questionText, "UTF-8")}?imageUri=${imgUri ?: ""}")
                    },
                )
            }
            composable("scan") {
                ScanScreen(
                    onNavigateToDiagnosis = { questionText, imageUri ->
                        navController.navigate("diagnosis/${java.net.URLEncoder.encode(questionText, "UTF-8")}?imageUri=${imageUri ?: ""}")
                    },
                )
            }
            composable(
                "diagnosis/{questionText}?imageUri={imageUri}",
            ) { backStackEntry ->
                val encodedQuestion = backStackEntry.arguments?.getString("questionText") ?: ""
                val questionText = java.net.URLDecoder.decode(encodedQuestion, "UTF-8")
                val imageUri = backStackEntry.arguments?.getString("imageUri")?.ifBlank { null }
                DiagnosisScreen(
                    questionText = questionText,
                    imageUri = imageUri,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("mistake_detail/{mistakeId}") { backStackEntry ->
                val mistakeId = backStackEntry.arguments?.getString("mistakeId")?.toLongOrNull() ?: 0L
                MistakeDetailScreen(
                    mistakeId = mistakeId,
                    onStartReview = { navController.navigate("review/$mistakeId") },
                )
            }
            composable("review/{mistakeId}") { backStackEntry ->
                val mistakeId = backStackEntry.arguments?.getString("mistakeId")?.toLongOrNull() ?: 0L
                ReviewScreen(
                    mistakeId = mistakeId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("review") {
                ReviewScreen(onBack = { navController.popBackStack() })
            }
            composable("ai_settings") {
                AiSettingsScreen(onBack = { navController.popBackStack() })
            }
        }

        if (showBottomBar) {
            BottomNavBar(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
