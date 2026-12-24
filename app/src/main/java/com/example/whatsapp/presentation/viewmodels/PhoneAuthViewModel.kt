package com.example.whatsapp.presentation.viewmodels

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.util.Patterns
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.whatsapp.BuildConfig
import com.example.whatsapp.R
import com.example.whatsapp.models.PhoneAuthUser
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class PhoneAuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val database: FirebaseDatabase
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Ideal)
    val authState = _authState.asStateFlow()

    private val userRef = database.reference.child("users")

    // -------------------- Email & Password --------------------

    fun signInWithEmail(email: String, password: String, context: Context) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_empty_email))
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_invalid_email))
            return
        }
        if (password.isEmpty()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_empty_password))
            return
        }

        _authState.value = AuthState.Loading
        firebaseAuth.signInWithEmailAndPassword(trimmedEmail, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val authUser = PhoneAuthUser(
                        userId = user?.uid ?: "",
                        phoneNumber = user?.phoneNumber ?: "",
                        email = user?.email ?: trimmedEmail,
                        authProvider = "email",
                        name = user?.displayName ?: ""
                    )
                    markUserAsSignedIn(context)
                    ensureUserDocumentExists(authUser)
                    _authState.value = AuthState.Success(authUser)
                } else {
                    _authState.value = AuthState.Error(localizeAuthError(task.exception, context))
                }
            }
    }

    fun signUpWithEmail(
        email: String,
        password: String,
        confirmPassword: String,
        context: Context
    ) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_empty_email))
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_invalid_email))
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_short_password))
            return
        }
        if (password != confirmPassword) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_password_mismatch))
            return
        }

        _authState.value = AuthState.Loading
        firebaseAuth.createUserWithEmailAndPassword(trimmedEmail, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val authUser = PhoneAuthUser(
                        userId = user?.uid ?: "",
                        phoneNumber = user?.phoneNumber ?: "",
                        email = user?.email ?: trimmedEmail,
                        authProvider = "email",
                        name = user?.displayName ?: ""
                    )
                    markUserAsSignedIn(context)
                    ensureUserDocumentExists(authUser)
                    _authState.value = AuthState.Success(authUser)
                } else {
                    _authState.value = AuthState.Error(localizeAuthError(task.exception, context))
                }
            }
    }

    fun sendPasswordResetEmail(email: String, context: Context) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_invalid_email))
            return
        }

        _authState.value = AuthState.Loading
        firebaseAuth.sendPasswordResetEmail(trimmedEmail)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = AuthState.ResetPasswordSent(
                        context.getString(R.string.auth_reset_email_sent)
                    )
                } else {
                    _authState.value = AuthState.Error(localizeAuthError(task.exception, context))
                }
            }
    }

    // -------------------- Google Sign-In (Credential Manager) --------------------

    private fun resolveGoogleWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId != 0) {
            val fromRes = context.getString(resId)
            if (fromRes.isNotBlank()) return fromRes
        }

        val fromBuildConfig = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (fromBuildConfig.isNotBlank() && fromBuildConfig != "your_google_web_client_id_here") {
            return fromBuildConfig
        }
        return null
    }

    fun signInWithGoogle(context: Context) {
        val webClientId = resolveGoogleWebClientId(context)
        if (webClientId == null) {
            _authState.value = AuthState.Error(
                context.getString(R.string.auth_error_google_not_configured)
            )
            return
        }

        val activity = context.findActivity()
        if (activity == null) {
            _authState.value = AuthState.Error(context.getString(R.string.auth_error_google_failed))
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()

                val result = credentialManager.getCredential(activity, request)
                val credential = result.credential

                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(
                        googleIdTokenCredential.idToken,
                        null
                    )
                    signWithFirebaseCredential(
                        credential = firebaseCredential,
                        context = context,
                        provider = "google",
                        fallbackEmail = googleIdTokenCredential.id,
                        fallbackName = googleIdTokenCredential.displayName ?: ""
                    )
                } else {
                    _authState.value = AuthState.Error(
                        context.getString(R.string.auth_error_google_failed)
                    )
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google sign-in cancelled by user", e)
                _authState.value = AuthState.Error(
                    context.getString(R.string.auth_error_google_cancelled)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialException) {
                Log.e("Auth", "CredentialManager error: ${e.message}", e)
                _authState.value = AuthState.Error(
                    context.getString(R.string.auth_error_google_failed) +
                        (e.message?.let { "\n$it" } ?: "")
                )
            } catch (e: Exception) {
                Log.e("Auth", "Unexpected Google sign-in error: ${e.message}", e)
                _authState.value = AuthState.Error(localizeAuthError(e, context))
            }
        }
    }

    // -------------------- Optional Phone / SMS Auth --------------------

    fun sendVerificationCode(phoneNumber: String, activity: Activity) {
        _authState.value = AuthState.Loading

        val option = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                super.onCodeSent(id, token)
                Log.d("PhoneAuth", "onCodeSent triggered. verification ID: $id")
                _authState.value = AuthState.CodeSent(verificationId = id)
            }

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signWithFirebaseCredential(
                    credential = credential,
                    context = activity,
                    provider = "phone"
                )
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.e("PhoneAuth", "Verification Failed: ${exception.message}")
                _authState.value = AuthState.Error(localizeAuthError(exception, activity))
            }
        }

        val phoneAuthOptions = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(option)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(phoneAuthOptions)
    }

    fun verifyCode(otp: String, context: Context) {
        val currentAuthState = _authState.value
        if (currentAuthState !is AuthState.CodeSent || currentAuthState.verificationId.isEmpty()) {
            Log.e("PhoneAuth", "Attempting to verify OTP without a valid Verification ID")
            _authState.value = AuthState.Error(
                context.getString(R.string.auth_error_verification_not_started)
            )
            return
        }

        val credential = PhoneAuthProvider.getCredential(currentAuthState.verificationId, otp)
        signWithFirebaseCredential(
            credential = credential,
            context = context,
            provider = "phone"
        )
    }

    private fun signWithFirebaseCredential(
        credential: com.google.firebase.auth.AuthCredential,
        context: Context,
        provider: String,
        fallbackEmail: String = "",
        fallbackName: String = ""
    ) {
        _authState.value = AuthState.Loading

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val authUser = PhoneAuthUser(
                        userId = user?.uid ?: "",
                        phoneNumber = user?.phoneNumber ?: "",
                        email = user?.email ?: fallbackEmail,
                        authProvider = provider,
                        name = user?.displayName ?: fallbackName
                    )

                    markUserAsSignedIn(context)
                    ensureUserDocumentExists(authUser)
                    _authState.value = AuthState.Success(authUser)
                    fetchUserProfile(user?.uid ?: "")
                } else {
                    _authState.value = AuthState.Error(localizeAuthError(task.exception, context))
                }
            }
    }

    private fun ensureUserDocumentExists(authUser: PhoneAuthUser) {
        if (authUser.userId.isEmpty()) return
        val ref = userRef.child(authUser.userId)
        ref.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                ref.setValue(authUser)
            }
        }
    }

    private fun localizeAuthError(error: Throwable?, context: Context): String {
        return when (error) {
            is FirebaseAuthWeakPasswordException ->
                "كلمة المرور ضعيفة جداً. يجب أن تكون 6 أحرف على الأقل."
            is FirebaseAuthInvalidCredentialsException ->
                "البريد الإلكتروني أو كلمة المرور أو رمز التحقق غير صحيح."
            is FirebaseAuthUserCollisionException ->
                "هذا البريد الإلكتروني مسجل مسبقاً. حاول تسجيل الدخول بدلاً من ذلك."
            is FirebaseAuthInvalidUserException ->
                "لا يوجد حساب مسجل بهذه البيانات."
            else -> {
                val msg = error?.message.orEmpty()
                when {
                    msg.contains("network", ignoreCase = true) ->
                        "لا يوجد اتصال بالإنترنت. تحقق من الشبكة وحاول مجدداً."
                    msg.contains("operation is not allowed", ignoreCase = true) ->
                        "طريقة الدخول هذه غير مفعّلة بعد في Firebase Console."
                    msg.contains("too many requests", ignoreCase = true) ->
                        "تم إرسال طلبات كثيرة جداً. يرجى المحاولة لاحقاً."
                    msg.contains("billing", ignoreCase = true) ||
                        msg.contains("SMS", ignoreCase = true) ->
                        "خدمة SMS تتطلب تفعيلها في Firebase. يمكنك التسجيل بالبريد الإلكتروني أو Google بدلاً من ذلك."
                    else -> context.getString(R.string.auth_error_generic)
                }
            }
        }
    }

    private fun markUserAsSignedIn(context: Context) {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isSignedIn", true).apply()
    }

    private fun fetchUserProfile(userId: String) {
        if (userId.isEmpty()) return
        userRef.child(userId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val userProfile = snapshot.getValue(PhoneAuthUser::class.java)
                if (userProfile != null) {
                    Log.d("PhoneAuth", "User profile found: ${userProfile.name}")
                }
            }
        }.addOnFailureListener { error ->
            Log.e("PhoneAuth", "Profile fetch failed: ${error.message}")
        }
    }

    fun getUserProfile(userId: String, callback: (PhoneAuthUser?) -> Unit) {
        if (userId.isEmpty()) {
            callback(null)
            return
        }
        database.reference.child("users").child(userId).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    callback(snapshot.getValue(PhoneAuthUser::class.java))
                } else {
                    callback(null)
                }
            }.addOnFailureListener { error ->
                Log.e("PhoneAuth", "Profile fetch failed: ${error.message}")
                callback(null)
            }
    }

    fun saveUserProfile(
        userId: String,
        name: String,
        status: String,
        profileImage: Bitmap?,
        optionalPhoneNumber: String = ""
    ) {
        if (userId.isEmpty()) return
        val currentUser = Firebase.auth.currentUser
        val encodedImage = profileImage?.let { convertBitmapToBase64(it) }
        val resolvedPhone = currentUser?.phoneNumber?.takeIf { it.isNotBlank() }
            ?: optionalPhoneNumber.trim()

        val userProfile = PhoneAuthUser(
            userId = userId,
            name = name.trim(),
            status = status.trim(),
            phoneNumber = resolvedPhone,
            email = currentUser?.email ?: "",
            authProvider = when {
                !currentUser?.phoneNumber.isNullOrBlank() -> "phone"
                currentUser?.providerData?.any { it.providerId == "google.com" } == true -> "google"
                else -> "email"
            },
            profileImage = encodedImage
        )

        database.reference.child("users").child(userId).setValue(userProfile)
    }

    private fun convertBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            val decodedByte = Base64.decode(base64String, Base64.DEFAULT)
            val inputStream: InputStream = ByteArrayInputStream(decodedByte)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            Log.e("PhoneAuthViewModel", "Error converting base64 to bitmap: ${e.message}")
            null
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Ideal
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                try {
                    CredentialManager.create(context)
                        .clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Could not clear credential state: ${e.message}")
                }
                firebaseAuth.signOut()
                val sharedPreferences =
                    context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                sharedPreferences.edit().putBoolean("isSignedIn", false).apply()
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

sealed class AuthState {
    object Ideal : AuthState()
    object Loading : AuthState()
    data class CodeSent(val verificationId: String) : AuthState()
    data class ResetPasswordSent(val message: String) : AuthState()
    data class Success(val user: PhoneAuthUser) : AuthState()
    data class Error(val message: String) : AuthState()
}
