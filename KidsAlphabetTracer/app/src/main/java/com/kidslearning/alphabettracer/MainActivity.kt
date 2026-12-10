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
    const val SIGN_UP = "signup"
    const val LANGUAGES = "languages"
    const val TRACING = "tracing/{languageId}"
    fun tracingRoute(language: LearningLanguage): String = "tracing/${language.id}"
}

@Composable
private fun AlphabetTracerApp() {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val navController = rememberNavController()
    val startDestination = remember {
        if (userPreferences.isLoggedIn()) Routes.LANGUAGES else Routes.SIGN_UP
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                userPreferences = userPreferences,
                onAuthSuccess = {
                    navController.navigate(Routes.LANGUAGES) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LANGUAGES) {
            LanguageSelectionScreen(
                userPreferences = userPreferences,
                onSelectLanguage = { language ->
                    navController.navigate(Routes.tracingRoute(language))
                },
                onLogout = {
                    navController.navigate(Routes.SIGN_UP) {
                        popUpTo(Routes.LANGUAGES) { inclusive = true }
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
