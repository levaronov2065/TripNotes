package com.example.tripnotes.ui.screens.auth

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.tripnotes.R
import com.example.tripnotes.data.reps.AuthRepository
import com.example.tripnotes.ui.screens.auth.AuthErrorMapper
import com.example.tripnotes.util.AppLinks
import kotlinx.coroutines.launch

private enum class AuthMode { SignIn, SignUp }

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { AuthRepository(context) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    var mode by remember { mutableStateOf(AuthMode.SignIn) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var consentChecked by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val isSignUp = mode == AuthMode.SignUp
    val canSubmit = email.isNotBlank() &&
            password.isNotBlank() &&
            (!isSignUp || consentChecked) &&
            !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Логотип",
            modifier = Modifier
                .size(96.dp)
                .padding(bottom = 24.dp)
        )

        Text(
            text = "Добро пожаловать",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = if (isSignUp) "Создайте аккаунт, чтобы планировать поездки"
            else "Войдите, чтобы продолжить",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        TabRow(
            selectedTabIndex = if (isSignUp) 1 else 0,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Tab(
                selected = !isSignUp,
                onClick = {
                    mode = AuthMode.SignIn
                    errorMessage = null
                    infoMessage = null
                },
                text = { Text("Вход") }
            )
            Tab(
                selected = isSignUp,
                onClick = {
                    mode = AuthMode.SignUp
                    errorMessage = null
                    infoMessage = null
                },
                text = { Text("Регистрация") }
            )
        }

        OutlinedTextField(
            value = email,
            onValueChange = { if (it.length <= 254) email = it.replace("\n", "") },
            label = { Text("Email") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility
                        else Icons.Default.VisibilityOff,
                        contentDescription = if (isPasswordVisible) "Скрыть пароль"
                        else "Показать пароль"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )

        if (isSignUp) {
            ConsentRow(
                checked = consentChecked,
                onCheckedChange = { consentChecked = it },
                onPolicyClick = { uriHandler.openUri(AppLinks.PRIVACY_POLICY_URL) }
            )
        }

        infoMessage?.let { msg ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        errorMessage?.let { msg ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    infoMessage = null
                    try {
                        if (isSignUp) {
                            repository.signUp(email.trim(), password)
                            repository.currentUserId()?.let { uid ->
                                runCatching {
                                    repository.recordConsent(
                                        uid,
                                        AppLinks.PRIVACY_POLICY_VERSION
                                    )
                                }.onFailure {
                                    Log.w("AUTH", "recordConsent failed", it)
                                }
                            }
                            infoMessage =
                                "Регистрация выполнена. Теперь войдите с этими данными."
                        } else {
                            repository.signIn(email.trim(), password)
                            onAuthSuccess()
                        }
                    } catch (e: Exception) {
                        Log.e(
                            "AUTH_ERROR",
                            if (isSignUp) "SignUp failed" else "SignIn failed",
                            e
                        )
                        errorMessage = AuthErrorMapper.toUserMessage(e)
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = canSubmit,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
//                .height(100.dp)
                .padding(top = 16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (isSignUp) "Зарегистрироваться" else "Войти")
            }
        }
    }
}

@Composable
private fun ConsentRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPolicyClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        ClickableText(
            text = buildAnnotatedString {
                append("Согласен на обработку персональных данных и принимаю ")
                pushStringAnnotation(tag = "policy", annotation = "privacy")
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                ) { append("политику конфиденциальности") }
                pop()
            },
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.padding(start = 8.dp, top = 12.dp),
            onClick = { offset ->
                val text = buildAnnotatedString {
                    append("Согласен на обработку персональных данных и принимаю ")
                    pushStringAnnotation(tag = "policy", annotation = "privacy")
                    withStyle(SpanStyle()) { append("политику конфиденциальности") }
                    pop()
                }
                text.getStringAnnotations("policy", offset, offset)
                    .firstOrNull()?.let { onPolicyClick() }
            }
        )
    }
}