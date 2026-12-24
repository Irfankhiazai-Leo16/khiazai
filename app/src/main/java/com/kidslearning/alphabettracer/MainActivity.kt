package com.kidslearning.alphabettracer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kidslearning.alphabettracer.data.UserPreferences
import com.kidslearning.alphabettracer.model.LearningLanguage
import com.kidslearning.alphabettracer.ui.screens.LanguageSelectionScreen
import com.kidslearning.alphabettracer.ui.screens.SignUpScreen
import com.kidslearning.alphabettracer.ui.screens.TracingScreen
import com.kidslearning.alphabettracer.ui.theme.CreamBackground
import com.kidslearning.alphabettracer.ui.theme.KidsAlphabetTracerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KidsAlphabetTracerTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding(),
                    color = CreamBackground
                ) {
                    AlphabetTracerApp()
                }
            }
        }
    }
}

private object Routes {
    const val LANGUAGES = "languages"
    const val SIGN_UP = "signup/{languageId}"
    const val TRACING = "tracing/{languageId}"
    fun signUpRoute(language: LearningLanguage): String = "signup/${language.id}"
    fun tracingRoute(language: LearningLanguage): String = "tracing/${language.id}"
}

@Composable
private fun AlphabetTracerApp() {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LANGUAGES
    ) {
        composable(Routes.LANGUAGES) {
            LanguageSelectionScreen(
                userPreferences = userPreferences,
                onSelectLanguage = { language ->
                    if (userPreferences.isLoggedIn()) {
                        navController.navigate(Routes.tracingRoute(language))
                    } else {
                        navController.navigate(Routes.signUpRoute(language))
                    }
                },
                onLogout = {
                    // Stay on clean welcome page after logout
                }
            )
        }

        composable(
            route = Routes.SIGN_UP,
            arguments = listOf(navArgument("languageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val language = LearningLanguage.fromId(backStackEntry.arguments?.getString("languageId"))
            SignUpScreen(
                language = language,
                userPreferences = userPreferences,
                onBack = { navController.popBackStack() },
                onAuthSuccess = {
                    navController.navigate(Routes.tracingRoute(language)) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.TRACING,
            arguments = listOf(navArgument("languageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val languageId = backStackEntry.arguments?.getString("languageId")
            val language = LearningLanguage.fromId(languageId)
            TracingScreen(
                language = language,
                userPreferences = userPreferences,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
