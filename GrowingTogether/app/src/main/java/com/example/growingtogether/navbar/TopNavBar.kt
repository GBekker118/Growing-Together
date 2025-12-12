package com.example.growingtogether.navbar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.growingtogether.R
import com.example.growingtogether.viewmodel.UserProfileViewModel

// Top Navbar / Hamburger Menu
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopNavBar(
    navController: NavHostController,
    username: String,
    userProfileViewModel: UserProfileViewModel
) {
    var menuOpen by remember { mutableStateOf(false) }
    val user by userProfileViewModel.user.collectAsState()
    var relation by remember(user) { mutableStateOf(user?.relations ?: "") }

    LaunchedEffect(username) {
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
        }
    }
    Box {
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            navigationIcon = {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu))
                }
            }
        )

        // Side menu display
        if (menuOpen) {
            // Semi-transparent overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
                    .clickable { menuOpen = false }
            )

            // Side menu (left half)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.6f)
                    .verticalScroll(rememberScrollState())
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Username + Image
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Menu Header",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = username,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f), thickness = 2.dp, modifier = Modifier.padding(top = 10.dp, start = 20.dp, end = 20.dp, bottom = 10.dp))
                Spacer(modifier = Modifier.height(10.dp))

                val menuTextStyle =
                    MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("dashboard") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = stringResource(R.string.dashboard),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.dashboard),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("diary") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = stringResource(R.string.diary),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.diary),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("blogs") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.ChatBubble,
                        contentDescription = stringResource(R.string.blogs),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.blogs),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("user_blogs") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.your_blogs),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.your_blogs),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("baby_overview") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = stringResource(R.string.baby),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.baby),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))


                if (relation == "mother") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("kick_counter") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.kicks),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.kicks),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                            .clickable {
                                navController.navigate("contraction_tracker") {
                                    launchSingleTop = true
                                }
                                menuOpen = false
                            }
                    ) {
                        Spacer(modifier = Modifier.width(10.dp))

                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.contractions),
                            tint = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(25.dp))
                                .border(
                                    BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                    RoundedCornerShape(25.dp)
                                )
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(10.dp)
                                .size(25.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = stringResource(R.string.contractions),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("event_calender") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.calendar),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.calendar),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .clickable {
                            navController.navigate("settings") { launchSingleTop = true }
                            menuOpen = false
                        }
                ) {
                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(25.dp))
                            .border(
                                BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(25.dp)
                            )
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                            .size(25.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.settings),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}
