package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.growingtogether.viewmodel.BabyInfoViewModel
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel

// Name Generator Page (View/Layout)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameGeneratorScreen(
    navController: NavController,
    babyViewModel: BabyViewModel,
    babyInfoViewModel: BabyInfoViewModel,
    loginViewModel: LoginViewModel
) {
    val username = loginViewModel.loggedInUsername ?: ""
    // Fetch baby info on launch
    LaunchedEffect(username) {
        if (username.isNotBlank()) {
            babyViewModel.getBaby(username)
        }
    }

    val babiesList by babyViewModel.babies.collectAsState()
    val babyToUpdate = babiesList.firstOrNull()

    var gender by remember { mutableStateOf("") }
    val randomName by babyInfoViewModel.randomName.collectAsState()
    var localMessage by remember { mutableStateOf<String?>(null) }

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
                ),
        ) {
            Column(
                modifier = Modifier

                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Text("Baby Name Generator",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Gender selection dropdown
                val genderOptions = listOf("boy", "girl")
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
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
                                text = { Text(option) },
                                onClick = {
                                    gender = option
                                    expanded = false
                                    babyInfoViewModel.generateRandomName(option.lowercase())
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Show random name
                OutlinedTextField(
                    value = randomName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Random Name", style = TextStyle(fontSize = 18.sp)) },
                    textStyle = TextStyle(fontSize = 18.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Button to assign this name to the baby
                Button(
                    onClick = {
                        if (babyToUpdate != null && randomName != null) {
                            val updatedBaby = babyToUpdate.copy(name = randomName)
                            babyInfoViewModel.updateBabyInfo(username, updatedBaby)
                            localMessage = "Baby's name updated to $randomName"
                        } else {
                            localMessage = "No baby found or name not generated yet"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Assign Name",
                        style = TextStyle(fontSize = 25.sp),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        // Show messages
        localMessage?.let { msg ->
            Text(
                text = msg,
                color = if (msg.contains("updated")) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 20.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
