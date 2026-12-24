package com.example.whatsapp.presentation.profile

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.rememberImagePainter
import com.example.whatsapp.R
import com.example.whatsapp.presentation.navigation.Routes
import com.example.whatsapp.presentation.viewmodels.PhoneAuthViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun userProfilesetScreen(
    phoneAuthViewModel: PhoneAuthViewModel = hiltViewModel(),
    navHostController: NavHostController,
    isSetupMode: Boolean = false
) {
    val firebaseAuth = Firebase.auth
    val currentUser = firebaseAuth.currentUser
    val verifiedPhone = currentUser?.phoneNumber ?: ""
    val userEmail = currentUser?.email ?: ""
    val userid = currentUser?.uid ?: ""
    val context = LocalContext.current

    var name by remember { mutableStateOf(if (isSetupMode) currentUser?.displayName ?: "" else "") }
    var status by remember { mutableStateOf("") }
    var optionalPhone by remember { mutableStateOf(verifiedPhone) }
    var profileImageUri by remember { mutableStateOf<Uri?>(null) }
    var bitmapImage by remember { mutableStateOf<Bitmap?>(null) }
    var isEditing by remember { mutableStateOf(isSetupMode) }

    val lightGreen = colorResource(R.color.light_green)
    val darkGreen = colorResource(R.color.dark_green)

    LaunchedEffect(userid, isSetupMode) {
        if (userid.isNotEmpty()) {
            phoneAuthViewModel.getUserProfile(userid) { userProfile ->
                if (userProfile != null) {
                    if (userProfile.name.isNotBlank()) name = userProfile.name
                    if (userProfile.status.isNotBlank()) status = userProfile.status
                    if (userProfile.phoneNumber.isNotBlank()) optionalPhone = userProfile.phoneNumber
                    userProfile.profileImage?.let { base64Image ->
                        val bitmap = phoneAuthViewModel.base64ToBitmap(base64Image)
                        if (bitmap != null) {
                            bitmapImage = bitmap
                        }
                    }
                }
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            profileImageUri = uri
            uri?.let {
                bitmapImage = if (Build.VERSION.SDK_INT < 28) {
                    @Suppress("DEPRECATION")
                    android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
            }
        }
    )

    Scaffold(
        topBar = {
            if (!isSetupMode) {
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
                                tint = lightGreen
                            )
                        }
                        Text(
                            text = stringResource(R.string.profile_title),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        if (!isEditing) {
                            TextButton(onClick = { isEditing = true }) {
                                Text(stringResource(R.string.action_edit), color = lightGreen)
                            }
                        } else {
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(if (isSetupMode) 36.dp else 16.dp))

            if (isSetupMode) {
                Text(
                    text = stringResource(R.string.profile_setup_title),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.profile_setup_subtitle),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(CircleShape)
                    .border(2.dp, color = lightGreen, shape = CircleShape)
                    .clickable(enabled = isEditing || isSetupMode) {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
            ) {
                when {
                    bitmapImage != null -> Image(
                        bitmap = bitmapImage!!.asImageBitmap(),
                        contentDescription = stringResource(R.string.profile_photo_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    profileImageUri != null -> Image(
                        painter = rememberImagePainter(profileImageUri),
                        contentDescription = stringResource(R.string.profile_photo_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    else -> Image(
                        painter = painterResource(R.drawable.profile_placeholder),
                        contentDescription = stringResource(R.string.profile_photo_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Show Email or Phone identity
            if (userEmail.isNotBlank()) {
                Text(
                    text = userEmail,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (verifiedPhone.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = verifiedPhone,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.profile_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = isEditing || isSetupMode,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = lightGreen,
                    focusedLabelColor = darkGreen,
                    cursorColor = lightGreen
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = {
                    Text(
                        stringResource(
                            if (isSetupMode) R.string.profile_status_label
                            else R.string.profile_about_label
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = isEditing || isSetupMode,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = lightGreen,
                    focusedLabelColor = darkGreen,
                    cursorColor = lightGreen
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Optional phone number field (locked if verified by SMS, optional otherwise)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = optionalPhone,
                    onValueChange = { if (verifiedPhone.isBlank()) optionalPhone = it },
                    label = {
                        Text(
                            if (verifiedPhone.isBlank()) {
                                stringResource(R.string.profile_phone_optional_label)
                            } else {
                                stringResource(R.string.auth_phone_number_label)
                            }
                        )
                    },
                    placeholder = { Text("+20 100 000 0000") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = (isEditing || isSetupMode) && verifiedPhone.isBlank(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = lightGreen,
                        focusedLabelColor = darkGreen,
                        cursorColor = lightGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (isEditing || isSetupMode) {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            phoneAuthViewModel.saveUserProfile(
                                userId = userid,
                                name = name,
                                status = status,
                                profileImage = bitmapImage,
                                optionalPhoneNumber = optionalPhone
                            )
                            Toast.makeText(
                                context,
                                context.getString(R.string.profile_saved),
                                Toast.LENGTH_SHORT
                            ).show()
                            if (isSetupMode) {
                                navHostController.navigate(Routes.HomeScreen.route) {
                                    popUpTo(Routes.UserProfileSetScreen.route) { inclusive = true }
                                }
                            } else {
                                isEditing = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
                ) {
                    Text(
                        text = stringResource(
                            if (isSetupMode) R.string.action_continue else R.string.action_save
                        ),
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
