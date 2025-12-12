package com.example.growingtogether.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.viewmodel.UserProfileViewModel
import kotlin.math.sin

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel
) {
    var identifier by remember { mutableStateOf("") }
    var userExists by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var localMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Top image with heading
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.6f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.loginscreen),
                contentDescription = "Top Wave Image",
                modifier = Modifier
                    .fillMaxHeight(0.9f)
                    .clip(GenericShape { size, _ ->
                        val amplitude = 40f
                        moveTo(0f, 0f)
                        lineTo(0f, size.height - amplitude)
                        val waveLength = size.width
                        var x = 0f
                        while (x <= size.width) {
                            val y = amplitude * sin(2 * Math.PI * x / waveLength).toFloat()
                            lineTo(x, size.height - amplitude + y)
                            x += 1f
                        }
                        lineTo(size.width, size.height - amplitude)
                        lineTo(size.width, 0f)
                        close()
                    }),
                contentScale = ContentScale.Crop
            )

            Text(
                text = stringResource(R.string.forgot_password_title),
                color = Color.White,
                fontSize = 50.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 20.dp)
            )
        }

        // Form fields with padding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val foundUser by userProfileViewModel.foundUser.collectAsState()
            val userError by userProfileViewModel.userErrorMessage.collectAsState()

            LaunchedEffect(foundUser, userError) {
                when {
                    foundUser != null -> {
                        userExists = true
                        localMessage = context.getString(R.string.user_found)
                    }
                    userError != null -> {
                        localMessage = userError
                    }
                }
            }

            // Enter email or username to check if user exists in database
            if (!userExists) {
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text(stringResource(R.string.enter_username_or_email), fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (identifier.isBlank()) {
                            localMessage = context.getString(R.string.please_enter_username_or_email)
                        } else {
                            userProfileViewModel.checkUserExists(identifier)
                            localMessage = context.getString(R.string.checking_user)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text(stringResource(R.string.next), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                localMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    if (it == context.getString(R.string.checking_user)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator(modifier = Modifier.size(30.dp))
                    }
                }
            }
            // If user exists, allow them to change their password
            else {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.new_password), fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        Icon(
                            imageVector = image,
                            contentDescription = if (passwordVisible) stringResource(R.string.hide_password) else stringResource(R.string.show_password),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Confirm New Password
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text(stringResource(R.string.confirm_password), fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        Icon(
                            imageVector = image,
                            contentDescription = if (confirmPasswordVisible) stringResource(R.string.hide_password) else stringResource(R.string.show_password),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { confirmPasswordVisible = !confirmPasswordVisible }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        when {
                            password.isBlank() || confirmPassword.isBlank() -> {
                                localMessage = context.getString(R.string.please_enter_all_fields)
                            }
                            password != confirmPassword -> {
                                localMessage = context.getString(R.string.password_mismatch)
                            }
                            password.length < 6 -> {
                                localMessage = context.getString(R.string.password_min_length)
                            }
                            else -> {
                                foundUser?.let {
                                    userProfileViewModel.updateUserPassword(it.username, password)
                                }
                                localMessage = context.getString(R.string.password_updated_success)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text(stringResource(R.string.update_password), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                localMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = if (msg.contains(context.getString(R.string.password_updated_success)))
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
