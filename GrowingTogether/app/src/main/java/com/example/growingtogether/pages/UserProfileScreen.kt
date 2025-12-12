package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.model.Users
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel

// User Profile Page (View/Layout)
@Composable
fun UserProfileScreen(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    loginViewModel: LoginViewModel
) {
    val username = loginViewModel.loggedInUsername ?: ""

    // Collect user from ViewModel
    val user by userProfileViewModel.user.collectAsState()

    // input fields
    var firstName by remember(user) { mutableStateOf(user?.firstName ?: "") }
    var lastName by remember(user) { mutableStateOf(user?.lastName ?: "") }
    var usernameField by remember(user) { mutableStateOf(user?.username ?: "") }
    var weight by remember(user) { mutableStateOf(user?.weight?.toString() ?: "") }
    var relation by remember(user) { mutableStateOf(user?.relations?.toString() ?: "") }

    // Observe update result and error messages
    val updateResult by userProfileViewModel.updateResult.observeAsState()
    val errorMessage by userProfileViewModel.errorMessage.observeAsState()

    var localMessage by remember { mutableStateOf<String?>(null) }
    var updateSuccess by remember { mutableStateOf(false) }

    // Fetch user data
    LaunchedEffect(username) {
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
        }
    }

    // Show error messages
    errorMessage?.let { msg -> LaunchedEffect(msg) { localMessage = msg } }

    // Show success message
    updateResult?.let {
        LaunchedEffect(it) {
            localMessage = "Profile updated successfully"
            updateSuccess = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = (-16).dp)
                .padding(end = 20.dp)
                .background(MaterialTheme.colorScheme.primary),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = R.drawable.ic_launcher_foreground,
                contentDescription = "Profile Pic",
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 10.dp, start = 10.dp)
                    .height(80.dp)
                    .width(78.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .shadow(8.dp, RoundedCornerShape(50.dp), clip = false),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.no_image),
                error = painterResource(R.drawable.no_image)
            )
            Spacer(modifier = Modifier.width(15.dp))
            Text(
                text = "${username}'s Account",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 10.dp,
            shadowElevation = 5.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.padding(10.dp)
                .shadow(
                    70.dp,
                    shape = RoundedCornerShape(20.dp),
                    clip = false
                )
        ) {
            Column(
                modifier = Modifier

                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    "Update Profile",
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = usernameField,
                    onValueChange = { usernameField = it },
                    label = { Text("Username", style = TextStyle(fontSize = 18.sp)) },
                    textStyle = TextStyle(fontSize = 18.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name", style = TextStyle(fontSize = 18.sp)) },
                    textStyle = TextStyle(fontSize = 18.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name", style = TextStyle(fontSize = 18.sp)) },
                    textStyle = TextStyle(fontSize = 18.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (relation == "mother") {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight", style = TextStyle(fontSize = 18.sp)) },
                        textStyle = TextStyle(fontSize = 18.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val weightFloat = weight.toFloatOrNull()
                        localMessage = when {
                            weight.isNotBlank() && weightFloat == null -> "Weight must be a number"
                            else -> {
                                val updatedUser = firstName.ifBlank { null }?.let {
                                    lastName.ifBlank { null }?.let { it1 ->
                                        usernameField.ifBlank { null }?.let { it2 ->
                                            Users(
                                                firstName = it,
                                                lastName = it1,
                                                username = it2,
                                                weight = weightFloat,
                                                relations = "",
                                                email = "",
                                                password = ""
                                            )
                                        }
                                    }
                                }
                                if (updatedUser != null) {
                                    userProfileViewModel.updateUserProfile(username, updatedUser)
                                }
                                "Updating..."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(0.8f)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Save Changes",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(8.dp))

                localMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = if (msg.contains("successfully")) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Navigate to settings
                if (updateSuccess) {
                    LaunchedEffect(Unit) {
                        navController.navigate("settings") { popUpTo(0) }
                    }
                }
            }
        }
    }
}
