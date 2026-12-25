package com.example.whatsapp.presentation.splashscreen

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.navigation.Routes
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navHostController: NavHostController) {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    val hasValidSession = try {
        val currentProjectId = try {
            FirebaseApp.getInstance().options.projectId
        } catch (_: Throwable) {
            null
        }
        val storedProjectId = sharedPreferences.getString("firebase_project_id", null)
        if (!currentProjectId.isNullOrEmpty() && storedProjectId != currentProjectId) {
            // Firebase project switched (e.g. during migration); reset stale local session.
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Throwable) {
            }
            sharedPreferences.edit()
                .putString("firebase_project_id", currentProjectId)
                .putBoolean("isSignedIn", false)
                .apply()
            false
        } else {
            val isSignedIn = sharedPreferences.getBoolean("isSignedIn", false)
            val currentUser = FirebaseAuth.getInstance().currentUser
            isSignedIn && currentUser != null
        }
    } catch (t: Throwable) {
        Log.e("SplashScreen", "Failed to verify auth session", t)
        false
    }

    LaunchedEffect(Unit) {
        delay(1000)

        val targetRoute = if (hasValidSession) {
            Routes.HomeScreen.route
        } else {
            Routes.WelcomeScreen.route
        }
        navHostController.navigate(targetRoute) {
            popUpTo(Routes.SplashScreen.route) {
                inclusive = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Image(
            painter = painterResource(id = R.drawable.whatsapp_icon),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.Center)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.from_label),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.meta),
                    contentDescription = stringResource(R.string.meta_label),
                    modifier = Modifier.size(24.dp),
                    tint = colorResource(id = R.color.light_green)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.meta_label),
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.padding(bottom = 32.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    val navController = rememberNavController()
    SplashScreen(navHostController = navController)
}