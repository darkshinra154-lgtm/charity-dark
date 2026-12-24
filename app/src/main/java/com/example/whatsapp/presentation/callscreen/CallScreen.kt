package com.example.whatsapp.presentation.callscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.bottomnavigation.BottomNavigationBar
import com.example.whatsapp.presentation.navigation.Routes

@Composable
fun CallScreen(navHostController: NavHostController) {
    val sampleCall = listOf(
        Call(R.drawable.talal, "طلال أشرف", "اليوم، 7:45 م", false),
        Call(R.drawable.mrbeast, "مستر بيست", "الخميس، 7:45 م", true),
        Call(R.drawable.shahyan, "شايان أحمد", "الأربعاء، 7:45 م", false),
        Call(R.drawable.hannan_ahmad, "حنان أحمد", "الثلاثاء، 7:45 م", true),
        Call(R.drawable.harib, "حريب", "الإثنين، 7:45 م", false),
        Call(R.drawable.salleh, "صالح حياة", "الأحد، 7:45 م", true),
        Call(R.drawable.haider, "حيدر علي", "6 نوفمبر، 7:45 م", false),
        Call(R.drawable.jazib_asad, "جاذب أسد", "5 نوفمبر، 7:45 م", true),
        Call(R.drawable.taimoor, "تيمور أرشد", "4 نوفمبر، 7:45 م", false),
        Call(R.drawable.abdussalam, "عبد السلام", "3 نوفمبر، 7:45 م", true)
    )

    var inSearching by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val filtered = if (search.isBlank()) {
        sampleCall
    } else {
        sampleCall.filter { it.name.contains(search, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (inSearching) {
                            TextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text(text = stringResource(R.string.action_search)) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.calls_title),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (inSearching) {
                            IconButton(onClick = {
                                inSearching = false
                                search = ""
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.cross),
                                    contentDescription = stringResource(R.string.action_clear),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            IconButton(onClick = { inSearching = true }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.search),
                                    contentDescription = stringResource(R.string.action_search),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Box(modifier = Modifier.zIndex(1f)) {
                                IconButton(onClick = { showMenu = !showMenu }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.more),
                                        contentDescription = stringResource(R.string.action_more_options),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_settings)) },
                                        onClick = {
                                            showMenu = false
                                            navHostController.navigate(Routes.SettingScreen.route)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(
                navHostController = navHostController,
                selectedItem = 3,
                onClick = { index ->
                    when (index) {
                        0 -> if (navHostController.currentDestination?.route != Routes.HomeScreen.route) {
                            navHostController.navigate(Routes.HomeScreen.route) {
                                popUpTo(Routes.HomeScreen.route) { inclusive = true }
                            }
                        }
                        1 -> if (navHostController.currentDestination?.route != Routes.UpdateScreen.route) {
                            navHostController.navigate(Routes.UpdateScreen.route)
                        }
                        2 -> if (navHostController.currentDestination?.route != Routes.CommunitiesScreen.route) {
                            navHostController.navigate(Routes.CommunitiesScreen.route)
                        }
                        3 -> if (navHostController.currentDestination?.route != Routes.CallScreen.route) {
                            navHostController.navigate(Routes.CallScreen.route)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                containerColor = colorResource(id = R.color.light_green),
                modifier = Modifier.size(60.dp),
                contentColor = Color.White
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.add_call),
                    contentDescription = stringResource(R.string.calls_start_new),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            FavoritesSection()

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.light_green)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.calls_start_new),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.calls_recent),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn {
                items(filtered) { CallItemsDesign(it) }
            }
        }
    }
}
