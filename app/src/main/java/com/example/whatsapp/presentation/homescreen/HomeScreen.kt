package com.example.whatsapp.presentation.homescreen

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.bottomnavigation.BottomNavigationBar
import com.example.whatsapp.presentation.chat_box.ChatListBox
import com.example.whatsapp.presentation.chat_box.ChatListModel
import com.example.whatsapp.presentation.navigation.Routes
import com.example.whatsapp.presentation.viewmodels.BaseViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(navHostController: NavHostController, homeBaseViewModel: BaseViewModel) {
    var showPopup by remember { mutableStateOf(false) }
    val chatData by homeBaseViewModel.chatList.collectAsState()
    val userId = remember {
        try {
            FirebaseAuth.getInstance().currentUser?.uid
        } catch (t: Throwable) {
            Log.e("HomeScreen", "Failed to read current user", t)
            null
        }
    }
    var showMenu by remember { mutableStateOf(false) }
    var hasCheckedSampleContacts by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(userId, chatData.size) {
        if (userId != null && !hasCheckedSampleContacts) {
            hasCheckedSampleContacts = true
            homeBaseViewModel.checkAndPreloadSampleContacts(userId)
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPopup = true },
                containerColor = colorResource(id = R.color.light_green),
                modifier = Modifier
                    .size(62.dp)
                    .testTag("add_contact_fab"),
                contentColor = Color.White
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.add_chat_icon),
                    contentDescription = stringResource(R.string.home_add_contact),
                    modifier = Modifier.size(28.dp),
                    tint = Color.White
                )
            }
        },
        bottomBar = {
            BottomNavigationBar(
                navHostController = navHostController,
                selectedItem = 0,
                onClick = { index ->
                    when (index) {
                        0 -> if (navHostController.currentDestination?.route != Routes.HomeScreen.route) {
                            navHostController.navigate(Routes.HomeScreen.route)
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
        }
    ) { paddingValues ->
        var searchText by remember { mutableStateOf("") }

        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontSize = 28.sp,
                            color = colorResource(R.color.light_green),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        Row {
                            IconButton(onClick = {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.home_camera_soon),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.camera),
                                    contentDescription = stringResource(R.string.action_camera),
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { showMenu = !showMenu },
                                    modifier = Modifier.testTag("home_more_menu")
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.more),
                                        contentDescription = stringResource(R.string.action_more_options),
                                        modifier = Modifier.size(24.dp),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    modifier = Modifier.background(color = MaterialTheme.colorScheme.surface)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_new_group)) },
                                        onClick = {
                                            showMenu = false
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.home_new_group_soon),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_new_broadcast)) },
                                        onClick = {
                                            showMenu = false
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.home_new_broadcast_soon),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_linked_devices)) },
                                        onClick = {
                                            showMenu = false
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.home_linked_devices_soon),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_starred_messages)) },
                                        onClick = {
                                            showMenu = false
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.home_starred_soon),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_profile)) },
                                        onClick = {
                                            showMenu = false
                                            navHostController.navigate("${Routes.UserProfileSetScreen.route}/edit")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_settings)) },
                                        onClick = {
                                            showMenu = false
                                            navHostController.navigate(Routes.SettingScreen.route)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(R.string.home_logout),
                                                color = Color.Red
                                            )
                                        },
                                        onClick = {
                                            showMenu = false
                                            try {
                                                FirebaseAuth.getInstance().signOut()
                                            } catch (t: Throwable) {
                                                Log.e("HomeScreen", "Failed to sign out", t)
                                            }
                                            context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                                .edit()
                                                .putBoolean("isSignedIn", false)
                                                .apply()
                                            navHostController.navigate(Routes.WelcomeScreen.route) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    TextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.action_search),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("home_search_input"),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.search),
                                contentDescription = stringResource(R.string.action_search),
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchText.isNotEmpty()) {
                                IconButton(onClick = { searchText = "" }) {
                                    Icon(
                                        painter = painterResource(R.drawable.cross),
                                        contentDescription = stringResource(R.string.action_clear),
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    )
                }

                HorizontalDivider()

                if (showPopup) {
                    AddUserDialog(
                        onDismiss = { showPopup = false },
                        onUserAdd = { newUser: ChatListModel ->
                            homeBaseViewModel.addChat(newUser)
                            showPopup = false
                        },
                        baseViewModel = homeBaseViewModel
                    )
                }

                val filteredChats = if (searchText.isBlank()) {
                    chatData
                } else {
                    chatData.filter {
                        it.name?.contains(searchText, ignoreCase = true) == true ||
                            it.message?.contains(searchText, ignoreCase = true) == true
                    }
                }

                if (filteredChats.isEmpty() && searchText.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.home_no_chats),
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.home_no_chats_hint),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn {
                        items(filteredChats) { chat ->
                            ChatListBox(
                                chatListModel = chat,
                                onClick = {
                                    val phoneNum = chat.phoneNumber ?: chat.name ?: "unknown"
                                    try {
                                        navHostController.navigate(
                                            Routes.ChatScreen.createRoute(phoneNumber = phoneNum)
                                        )
                                    } catch (e: Exception) {
                                        Log.e("HomeScreen", "Navigation error: ${e.message}", e)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.home_open_chat_error),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                baseViewModel = homeBaseViewModel
                            )
                        }
                    }
                }
            }

            // AI Chat FAB
            FloatingActionButton(
                onClick = { navHostController.navigate(Routes.AiChatScreen.route) },
                containerColor = colorResource(id = R.color.light_green),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 92.dp)
                    .size(58.dp)
                    .testTag("meta_ai_fab"),
                contentColor = Color.White
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.meta_ai_icon),
                    contentDescription = stringResource(R.string.home_meta_ai),
                    modifier = Modifier.size(30.dp),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onUserAdd: (ChatListModel) -> Unit,
    baseViewModel: BaseViewModel
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var userFound by remember { mutableStateOf<ChatListModel?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.home_add_contact_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextField(
                    value = query,
                    onValueChange = {
                        query = it
                        errorMessage = null
                        userFound = null
                    },
                    label = { Text(stringResource(R.string.home_add_contact_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSearching,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = colorResource(R.color.light_green),
                        unfocusedIndicatorColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = colorResource(R.color.light_green)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.home_searching),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, color = Color.Red, fontSize = 14.sp)
                }

                userFound?.let { user ->
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(
                            R.string.home_user_found,
                            user.name ?: stringResource(R.string.unknown)
                        ),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = colorResource(R.color.light_green)
                    )
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                ) {
                    Text(stringResource(R.string.action_cancel), color = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (query.isBlank()) {
                            errorMessage = context.getString(R.string.home_enter_query_error)
                            return@Button
                        }
                        isSearching = true
                        errorMessage = null
                        userFound = null
                        baseViewModel.searchUserByPhoneOrEmail(query) { user ->
                            isSearching = false
                            if (user != null) {
                                userFound = user
                            } else {
                                errorMessage = context.getString(R.string.home_user_not_found)
                            }
                        }
                    },
                    enabled = !isSearching && query.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.light_green)
                    )
                ) {
                    Text(stringResource(R.string.action_search), color = Color.White)
                }
            }
        },
        dismissButton = {
            userFound?.let { user ->
                Button(
                    onClick = {
                        onUserAdd(user)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.light_green)
                    )
                ) {
                    Text(stringResource(R.string.home_add_to_chat), color = Color.White)
                }
            }
        }
    )
}
