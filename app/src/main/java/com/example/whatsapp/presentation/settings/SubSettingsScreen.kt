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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.viewmodels.ThemeViewModel

@Composable
fun SubSettingsScreen(
    title: String,
    items: List<SettingsItem>,
    navHostController: NavHostController
) {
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
                        text = title,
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AccountSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_account),
        items = listOf(
            SettingsItem(R.drawable.outline_phone_24, "رقم الهاتف (اختياري)", {}),
            SettingsItem(R.drawable.outline_security_24, "إشعارات الأمان", {}),
            SettingsItem(R.drawable.outline_key_24, "التحقق بخطوتين", {}),
            SettingsItem(R.drawable.outline_phone_24, "تغيير رقم الهاتف", {}),
            SettingsItem(R.drawable.outline_file_download_24, "طلب معلومات الحساب", {}),
            SettingsItem(R.drawable.baseline_stop_24, "حذف حسابي", {}, isDestructive = true)
        ),
        navHostController = navHostController
    )
}

@Composable
fun PrivacySettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_privacy),
        items = listOf(
            SettingsItem(R.drawable.outline_visibility_24, "آخر ظهور ومتصل الآن", {}),
            SettingsItem(R.drawable.outline_image_24, "الصورة الشخصية", {}),
            SettingsItem(R.drawable.outline_account_circle_24, "الأخبار", {}),
            SettingsItem(R.drawable.outline_verified_user_24, "الحالة", {}),
            SettingsItem(R.drawable.outline_verified_user_24, "مؤشرات قراءة الرسائل", {}),
            SettingsItem(R.drawable.baseline_groups_24, "المجموعات", {}),
            SettingsItem(R.drawable.outline_network_cell_24, "الموقع المباشر", {}),
            SettingsItem(R.drawable.outline_phone_24, "المكالمات", {}),
            SettingsItem(R.drawable.outline_lock_24, "جهات الاتصال المحظورة", {}),
            SettingsItem(R.drawable.outline_security_24, "القفل ببصمة الإصبع", {})
        ),
        navHostController = navHostController
    )
}

@Composable
fun ChatsSettingsScreen(navHostController: NavHostController) {
    var showThemeDialog by remember { mutableStateOf(false) }
    val themeViewModel: ThemeViewModel = hiltViewModel()
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()
    var selectedTheme by remember { mutableStateOf(if (isDarkMode) "Dark" else "Light") }

    LaunchedEffect(isDarkMode) {
        selectedTheme = if (isDarkMode) "Dark" else "Light"
    }

    SubSettingsScreen(
        title = stringResource(R.string.settings_chats),
        items = listOf(
            SettingsItem(
                icon = R.drawable.outline_light_mode_24,
                title = stringResource(R.string.settings_theme),
                onClick = { showThemeDialog = true }
            ),
            SettingsItem(R.drawable.outline_image_24, "خلفية الشاشة", {}),
            SettingsItem(R.drawable.baseline_history_24, "سجل الدردشات", {}),
            SettingsItem(R.drawable.outline_backup_24, "نسخ احتياطي للدردشات", {}),
            SettingsItem(R.drawable.outline_file_download_24, "نقل الدردشات", {}),
            SettingsItem(R.drawable.baseline_tune_24, "حجم الخط", {})
        ),
        navHostController = navHostController
    )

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
fun NotificationsSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_notifications),
        items = listOf(
            SettingsItem(R.drawable.baseline_notifications_none_24, "إشعارات الرسائل", {}),
            SettingsItem(R.drawable.baseline_notifications_none_24, "إشعارات المجموعات", {}),
            SettingsItem(R.drawable.outline_phone_24, "إشعارات المكالمات", {}),
            SettingsItem(R.drawable.baseline_volume_up_24, "نغمة الإشعارات", {}),
            SettingsItem(R.drawable.baseline_vibration_24, "الاهتزاز", {}),
            SettingsItem(R.drawable.baseline_notifications_none_24, "الإشعارات المنبثقة", {})
        ),
        navHostController = navHostController
    )
}

@Composable
fun StorageSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_storage),
        items = listOf(
            SettingsItem(R.drawable.outline_storage_24, "استخدام التخزين", {}),
            SettingsItem(R.drawable.outline_storage_24, "إدارة التخزين", {}),
            SettingsItem(R.drawable.baseline_data_usage_24, "استخدام الشبكة", {}),
            SettingsItem(R.drawable.outline_file_download_24, "التنزيل التلقائي للوسائط", {}),
            SettingsItem(R.drawable.outline_image_24, "جودة تحميل الوسائط", {})
        ),
        navHostController = navHostController
    )
}

@Composable
fun HelpSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_help),
        items = listOf(
            SettingsItem(R.drawable.baseline_help_outline_24, "مركز المساعدة", {}),
            SettingsItem(R.drawable.outline_account_circle_24, "تواصل معنا", {}),
            SettingsItem(R.drawable.outline_verified_user_24, "الشروط وسياسة الخصوصية", {}),
            SettingsItem(R.drawable.baseline_info_outline_24, "معلومات التطبيق", {})
        ),
        navHostController = navHostController
    )
}

@Composable
fun InviteSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_invite),
        items = listOf(
            SettingsItem(R.drawable.outline_share_24, "مشاركة رابط التطبيق", {}),
            SettingsItem(R.drawable.baseline_phone_iphone_24, "دعوة عبر رسالة SMS", {}),
            SettingsItem(R.drawable.outline_account_circle_24, "دعوة عبر البريد الإلكتروني", {}),
            SettingsItem(R.drawable.outline_share_24, "دعوة عبر تطبيقات أخرى", {})
        ),
        navHostController = navHostController
    )
}

@Composable
fun AccountCenterSettingsScreen(navHostController: NavHostController) {
    SubSettingsScreen(
        title = stringResource(R.string.settings_account_center),
        items = listOf(
            SettingsItem(R.drawable.outline_account_circle_24, "الحسابات المرتبطة", {}),
            SettingsItem(R.drawable.outline_account_circle_24, "معلومات الملف الشخصي", {}),
            SettingsItem(R.drawable.outline_key_24, "كلمة المرور والأمان", {}),
            SettingsItem(R.drawable.baseline_tune_24, "تفضيلات الإعلانات", {})
        ),
        navHostController = navHostController
    )
}
