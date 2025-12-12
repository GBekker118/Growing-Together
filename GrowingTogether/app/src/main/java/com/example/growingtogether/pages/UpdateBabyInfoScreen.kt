package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.model.Baby
import com.example.growingtogether.model.Users
import com.example.growingtogether.viewmodel.BabyInfoViewModel
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.SettingsViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel

// Update Baby Info Page (View/Layout)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBabyInfoScreen(
    navController: NavController,
    babyViewModel: BabyViewModel,
    babyInfoViewModel: BabyInfoViewModel,
    loginViewModel: LoginViewModel
) {
    val scope = rememberCoroutineScope()

    // Get currently logged-in username
    val username = loginViewModel.loggedInUsername ?: ""

    // Collect babies from ViewModel
    val babiesList by babyViewModel.babies.collectAsState()
    val babyToUpdate = babiesList.firstOrNull()

    // Local states for inputs
    var name by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.name ?: "") }
    var gender by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.gender ?: "") }
    var weight by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.babyWeight?.toString() ?: "") }
    var length by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.length?.toString() ?: "") }

    // Observe update result and error messages from ViewModel
    val updateResult by babyInfoViewModel.updateBabyResult.observeAsState()
    val errorMessage by babyInfoViewModel.errorBabyMessage.observeAsState()
    var localMessage by remember { mutableStateOf<String?>(null) }
    var updateSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        babyViewModel.getBaby(username)
    }

    // Show a simple alert/log if error occurs
    errorMessage?.let { msg ->
        LaunchedEffect(msg) { localMessage = msg }
    }

    // Show success message
    updateResult?.let {
        LaunchedEffect(it) {
            localMessage = "Baby info updated successfully"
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
                    text = "Update Baby Info",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.
                    align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Do you have a name for the baby?", style = TextStyle(fontSize = 18.sp)) },
                    textStyle = TextStyle(fontSize = 18.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Gender options
                val genderOptions = listOf("boy", "girl")
                var expanded by remember { mutableStateOf(false) }

                // Gender dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Select Gender", style = TextStyle(fontSize = 18.sp)) },
                        textStyle = TextStyle(fontSize = 18.sp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        genderOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, style = TextStyle(fontSize = 18.sp)) },
                                onClick = {
                                    gender = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Weight Input
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight") },
                    textStyle = TextStyle(fontSize = 18.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Length Input
                OutlinedTextField(
                    value = length,
                    onValueChange = { length = it },
                    label = { Text("Length") },
                    textStyle = TextStyle(fontSize = 18.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Save changes button
                Button(
                    onClick = {
                        val weightFloat = weight.toFloatOrNull()
                        val lengthFloat = length.toFloatOrNull()

                        localMessage = when {
                            weight.isNotBlank() && weightFloat == null -> "Weight must be a number"
                            length.isNotBlank() && lengthFloat == null -> "Length must be a number"
                            else -> {
                                // Only update fields that are filled
                                val baby = babyToUpdate?.conceptionDate?.let {
                                    gender.ifBlank { null }?.let { it1 ->
                                        Baby(
                                            babyID = babyToUpdate?.babyID ?: "",
                                            name = name.ifBlank { null },
                                            gender = it1,
                                            babyWeight = if (weight.isNotBlank()) weight.toFloatOrNull() else null,
                                            length = if (length.isNotBlank()) length.toFloatOrNull() else null,
                                            conceptionDate = it,
                                            expectedDate = babyToUpdate?.expectedDate,
                                            username = username
                                        )
                                    }
                                }
                                baby?.let { babyInfoViewModel.updateBabyInfo(username, it) }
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
                    Text("Save Changes",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold)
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

                // Navigate on success
                if (updateSuccess) {
                    LaunchedEffect(Unit) {
                        navController.navigate("settings") {
                            popUpTo(0)
                        }
                    }
                }
            }
        }
    }
}