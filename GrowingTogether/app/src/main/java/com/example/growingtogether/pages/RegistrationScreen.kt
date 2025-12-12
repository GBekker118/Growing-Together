package com.example.growingtogether.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.model.Users
import com.example.growingtogether.viewmodel.RegistrationViewModel
import kotlin.math.sin

// Registration Page (View/Layout)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var localMessage by remember { mutableStateOf<String?>(null) }

    var role by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    val registrationMessage by viewModel.registrationMessage.collectAsState()

    val roles = listOf(
        stringResource(R.string.role_mother),
        stringResource(R.string.role_father),
        stringResource(R.string.role_family)
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top image with heading over it
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.3f)
        ) {
            // Background image
            Image(
                painter = painterResource(id = R.drawable.loginscreen),
                contentDescription = "Top Wave Image",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(GenericShape { size, _ ->
                        val amplitude = 40f
                        moveTo(0f, 0f)
                        lineTo(0f, size.height - amplitude)
                        val waveLength = size.width / 1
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

            // Login Heading
            Text(
                text = stringResource(R.string.sign_up),
                color = Color.White,
                fontSize = 50.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(25.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(15.dp)
        ) {
            val textFieldColors = TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(text = stringResource(R.string.username), fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text(text = stringResource(R.string.first_name), fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text(text = stringResource(R.string.last_name), fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(text = stringResource(R.string.email), fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(text = stringResource(R.string.password), fontWeight = FontWeight.Bold) },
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
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text(text = stringResource(R.string.confirm_password), fontWeight = FontWeight.Bold) },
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
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors
            )
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = role.replaceFirstChar { it.uppercase() },
                    onValueChange = { },
                    readOnly = true,
                    label = {
                        Text(
                            text = stringResource(R.string.role),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    roles.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    selectionOption.replaceFirstChar { it.uppercase() },
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 20.sp
                                )
                            },
                            onClick = {
                                role = selectionOption
                                expanded = false
                            }
                        )
                    }
                }
            }

            if (role == stringResource(R.string.role_mother)) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text(text = stringResource(R.string.weight), fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val weightFloat = weight.toFloatOrNull()
                    val user = Users(username, email, password, role, firstName, lastName, weightFloat)
                    localMessage = when {
                        username.isBlank() && firstName.isBlank() && lastName.isBlank() && email.isBlank() && password.isBlank() && confirmPassword.isBlank() && role.isBlank()-> context.getString(R.string.please_enter_all_fields)
                        username.isBlank() -> context.getString(R.string.please_enter_username)
                        firstName.isBlank() -> context.getString(R.string.please_enter_firstname)
                        lastName.isBlank() -> context.getString(R.string.please_enter_lastname)
                        email.isBlank() -> context.getString(R.string.please_enter_email)
                        !email.contains("@") -> context.getString(R.string.invalid_email)
                        password.isBlank() -> context.getString(R.string.please_enter_password)
                        confirmPassword.isBlank() -> context.getString(R.string.please_confirm_password)
                        password != confirmPassword -> context.getString(R.string.passwords_not_match)
                        role.isBlank() -> context.getString(R.string.please_select_role)
                        else -> {
                            viewModel.register(user)
                            null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.5f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                Text(text = stringResource(R.string.register), fontWeight = FontWeight.Bold, fontSize = 25.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            val messageToShow = localMessage
                ?: registrationMessage?.let { msg ->
                    when {
                        msg.lowercase().contains("username") -> context.getString(R.string.username_taken)
                        msg.lowercase().contains("email") -> context.getString(R.string.email_taken)
                        else -> null
                    }
                }

            messageToShow?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (registrationMessage?.contains("added successfully") == true) {
                LaunchedEffect(Unit) {
                    navController.navigate("login") { popUpTo(0) }
                }
            }
        }
    }
}