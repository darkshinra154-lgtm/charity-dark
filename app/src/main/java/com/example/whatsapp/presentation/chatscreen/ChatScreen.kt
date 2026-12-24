package com.example.whatsapp.presentation.chatscreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.models.Message
import com.example.whatsapp.presentation.viewmodels.BaseViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun getProfileImageDrawableForChat(contactName: String): Int {
    return when {
        contactName.contains("Ahmad", ignoreCase = true) || contactName.contains("أحمد") -> R.drawable.bilal
        contactName.contains("Harib", ignoreCase = true) || contactName.contains("حريب") -> R.drawable.harib
        contactName.contains("Taimoor", ignoreCase = true) || contactName.contains("تيمور") -> R.drawable.taimoor
        contactName.contains("Salam", ignoreCase = true) || contactName.contains("سلام") -> R.drawable.abdussalam
        else -> R.drawable.profile_placeholder
    }
}

@Composable
fun ChatScreen(
    phoneNumber: String,
    navHostController: NavHostController,
    baseViewModel: BaseViewModel
) {
    val defaultContactName = stringResource(R.string.chat_default_contact)
    var messageText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<Pair<String, Message>>>(emptyList()) }
    var contactName by remember { mutableStateOf(defaultContactName) }
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }
    var currentUserPhone by remember { mutableStateOf("") }
    var showEmojiPicker by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        baseViewModel.getCurrentUserPhoneNumber { phone ->
            currentUserPhone = phone ?: "demo_user"
        }
    }

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            val demoChatNames = mapOf(
                "+1234567890" to "أحمد محمد",
                "+1234567891" to "محمد حريب",
                "+1234567892" to "تيمور أرشد",
                "+1234567893" to "عبد السلام"
            )
            val demoName = demoChatNames[phoneNumber]
            if (demoName != null) {
                contactName = demoName
            } else if (phoneNumber.startsWith("+") || phoneNumber.length > 10) {
                baseViewModel.getUserNameByPhoneNumber(phoneNumber) { name ->
                    contactName = name ?: phoneNumber
                }
            } else {
                contactName = phoneNumber
            }
        } else {
            contactName = defaultContactName
        }
    }

    LaunchedEffect(phoneNumber, currentUserPhone) {
        if (phoneNumber.isNotEmpty()) {
            val senderPhone = if (currentUserPhone.isNotEmpty()) currentUserPhone else "demo_user"
            baseViewModel.getAllMessages(senderPhone, phoneNumber) { messageList ->
                messages = messageList
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Scaffold(
        topBar = {
            ChatTopBar(
                contactName = contactName,
                phoneNumber = phoneNumber,
                onBackClick = { navHostController.popBackStack() },
                onCallClick = {}
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFECE5DD))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SecurityBanner()

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(messages, key = { it.first }) { (messageId, message) ->
                        MessageBubble(
                            message = message,
                            isSentByMe = message.senderPhoneNumber == currentUserPhone ||
                                (currentUserPhone.isEmpty() && message.senderPhoneNumber == "demo_user"),
                            onLongPress = { showDeleteDialog = messageId }
                        )
                    }
                }

                ChatInputBar(
                    messageText = messageText,
                    onMessageTextChange = { messageText = it },
                    onSendClick = {
                        if (messageText.isNotBlank() && phoneNumber.isNotEmpty()) {
                            val senderPhone = if (currentUserPhone.isNotEmpty()) currentUserPhone else "demo_user"
                            baseViewModel.sendMessage(senderPhone, phoneNumber, messageText)
                            messageText = ""
                        }
                    },
                    onAttachmentClick = {},
                    onCameraClick = {},
                    onMicClick = {},
                    onEmojiClick = { showEmojiPicker = !showEmojiPicker }
                )

                if (showEmojiPicker) {
                    EmojiPicker(
                        onEmojiSelected = { emoji ->
                            messageText += emoji
                            showEmojiPicker = false
                        },
                        onDismiss = { showEmojiPicker = false }
                    )
                }
            }
        }
    }

    showDeleteDialog?.let { messageId ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text(stringResource(R.string.chat_delete_title)) },
            text = { Text(stringResource(R.string.chat_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val senderPhone = if (currentUserPhone.isNotEmpty()) currentUserPhone else "demo_user"
                        baseViewModel.deleteMessage(
                            senderPhone,
                            phoneNumber,
                            messageId,
                            onSuccess = { showDeleteDialog = null },
                            onFailure = { showDeleteDialog = null }
                        )
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun ChatTopBar(
    contactName: String,
    phoneNumber: String,
    onBackClick: () -> Unit,
    onCallClick: () -> Unit
) {
    val profileDrawable = remember(contactName) {
        getProfileImageDrawableForChat(contactName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Gray)
        ) {
            Image(
                painter = painterResource(profileDrawable),
                contentDescription = contactName,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contactName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = phoneNumber,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(onClick = onCallClick) {
            Icon(
                painter = painterResource(R.drawable.outline_phone_24),
                contentDescription = stringResource(R.string.chat_call),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    isSentByMe: Boolean,
    onLongPress: () -> Unit
) {
    val bubbleColor = if (isSentByMe) {
        colorResource(R.color.light_green)
    } else {
        Color(0xFFE5E5E5)
    }

    val alignment = if (isSentByMe) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bubbleColor)
                .clickable { onLongPress() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = message.message,
                color = Color.Black,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatTimestamp(message.timestamp),
                color = if (isSentByMe) Color.DarkGray else Color.Gray,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun SecurityBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0F2F5))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.chat_security_banner),
            fontSize = 12.sp,
            color = Color.DarkGray,
            lineHeight = 18.sp
        )
    }
    HorizontalDivider()
}

@Composable
fun ChatInputBar(
    messageText: String,
    onMessageTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    onCameraClick: () -> Unit,
    onMicClick: () -> Unit,
    onEmojiClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.mint_green))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onEmojiClick) {
            Text(
                text = "😊",
                fontSize = 22.sp
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            TextField(
                value = messageText,
                onValueChange = onMessageTextChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = stringResource(R.string.chat_message_placeholder),
                        color = Color.Gray
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                singleLine = false,
                maxLines = 4,
                trailingIcon = {
                    Row {
                        IconButton(onClick = onAttachmentClick) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_attach_file_24),
                                contentDescription = stringResource(R.string.chat_attachment),
                                tint = Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = onCameraClick) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_photo_camera_24),
                                contentDescription = stringResource(R.string.action_camera),
                                tint = Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        if (messageText.isBlank()) {
            IconButton(
                onClick = onMicClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.light_green))
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_mic_24),
                    contentDescription = stringResource(R.string.chat_voice_message),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        } else {
            IconButton(
                onClick = onSendClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.light_green))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.action_send),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun EmojiPicker(
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val emojis = listOf(
        "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "😊", "😇",
        "🙂", "🙃", "😉", "😌", "😍", "🥰", "😘", "😗", "😙", "😚",
        "😋", "😛", "😝", "😜", "🤪", "🤨", "🧐", "🤓", "😎", "🤩",
        "🥳", "😏", "😒", "😞", "😔", "😟", "😕", "🙁", "☹️", "😣",
        "😖", "😫", "😩", "🥺", "😢", "😭", "😤", "😠", "😡", "🤬",
        "🤯", "😳", "🥵", "🥶", "😱", "😨", "😰", "😥", "😓", "🤗",
        "🤔", "🤭", "🤫", "🤥", "😶", "😐", "😑", "😬", "🙄", "😯",
        "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔",
        "👍", "👎", "👏", "🙌", "🤝", "🙏", "💪", "✨", "🎉", "🔥",
        "🌹", "🌺", "☀️", "🌙", "⭐", "💎", "🎵", "🎶", "✅", "❌"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(8.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            items(emojis.chunked(8)) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 28.sp,
                            modifier = Modifier
                                .clickable { onEmojiSelected(emoji) }
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "الآن"
        diff < 3_600_000 -> "منذ ${diff / 60_000} د"
        diff < 86_400_000 -> "منذ ${diff / 3_600_000} س"
        else -> {
            val arabicLocale = Locale.Builder().setLanguage("ar").build()
            val dateFormat = SimpleDateFormat("d MMM، HH:mm", arabicLocale)
            dateFormat.format(Date(timestamp))
        }
    }
}
