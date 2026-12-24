package com.example.whatsapp.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.navigation.Routes
import com.example.whatsapp.presentation.viewmodels.ThemeViewModel

@Composable
fun SettingsScreen(
    navHostController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()
    var selectedTheme by remember { mutableStateOf(if (isDarkMode) "Dark" else "Light") }

    LaunchedEffect(isDarkMode) {
        selectedTheme = if (isDarkMode) "Dark" else "Light"
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navHostController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
                HorizontalDivider()
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_account),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_phone_24,
                        title = stringResource(R.string.settings_account),
                        onClick = { navHostController.navigate(Routes.AccountSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_privacy),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_visibility_24,
                        title = stringResource(R.string.settings_privacy),
                        onClick = { navHostController.navigate(Routes.PrivacySettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_chats),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_light_mode_24,
                        title = stringResource(R.string.settings_chats),
                        onClick = { navHostController.navigate(Routes.ChatsSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_notifications),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.baseline_notifications_none_24,
                        title = stringResource(R.string.settings_notifications),
                        onClick = { navHostController.navigate(Routes.NotificationsSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_storage),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_storage_24,
                        title = stringResource(R.string.settings_storage),
                        onClick = { navHostController.navigate(Routes.StorageSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_help),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.baseline_help_outline_24,
                        title = stringResource(R.string.settings_help),
                        onClick = { navHostController.navigate(Routes.HelpSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_invite),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_share_24,
                        title = stringResource(R.string.settings_invite),
                        onClick = { navHostController.navigate(Routes.InviteSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSection(
                title = stringResource(R.string.settings_account_center),
                items = listOf(
                    SettingsItem(
                        icon = R.drawable.outline_account_circle_24,
                        title = stringResource(R.string.settings_account_center),
                        onClick = { navHostController.navigate(Routes.AccountCenterSettingsScreen.route) }
                    )
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.settings_theme), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedTheme = "Light"
                                themeViewModel.setDarkMode(false)
                                showThemeDialog = false
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.settings_theme_light),
                            modifier = Modifier.weight(1f),
                            fontSize = 16.sp
                        )
                        RadioButton(
                            selected = selectedTheme == "Light",
                            onClick = {
                                selectedTheme = "Light"
                                themeViewModel.setDarkMode(false)
                                showThemeDialog = false
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colorResource(R.color.light_green)
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedTheme = "Dark"
                                themeViewModel.setDarkMode(true)
                                showThemeDialog = false
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.settings_theme_dark),
                            modifier = Modifier.weight(1f),
                            fontSize = 16.sp
                        )
                        RadioButton(
                            selected = selectedTheme == "Dark",
                            onClick = {
                                selectedTheme = "Dark"
                                themeViewModel.setDarkMode(true)
                                showThemeDialog = false
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colorResource(R.color.light_green)
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    items: List<SettingsItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
            items.forEachIndexed { index, item ->
                SettingsOptionItem(item = item)
                if (index < items.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 56.dp),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsOptionItem(item: SettingsItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { item.onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = item.title,
            tint = if (item.isDestructive) Color.Red else colorResource(R.color.light_green),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = item.title,
            fontSize = 16.sp,
            color = if (item.isDestructive) Color.Red else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class SettingsItem(
    @androidx.annotation.DrawableRes val icon: Int,
    val title: String,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)
