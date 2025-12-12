package com.example.growingtogether.navbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Face
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.growingtogether.R

// Bottom Navbar
@Composable
fun BottomNavBar(navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            label = stringResource(R.string.home),
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.home), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp)) },
            onClick = { navController.navigate("dashboard") { launchSingleTop = true } }
        )
        BottomNavItem(
            label = stringResource(R.string.diary),
            icon = { Icon(Icons.Default.Book, contentDescription = stringResource(R.string.diary), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp)) },
            onClick = { navController.navigate("diary") { launchSingleTop = true } }
        )
        BottomNavItem(
            label = stringResource(R.string.baby),
            icon = { Icon(Icons.Default.Face, contentDescription = stringResource(R.string.baby), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp)) },
            onClick = { navController.navigate("baby_overview") { launchSingleTop = true } }
        )
        BottomNavItem(
            label = stringResource(R.string.blogs),
            icon = { Icon(Icons.Default.ChatBubble, contentDescription = stringResource(R.string.blogs), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp)) },
            onClick = { navController.navigate("blogs") { launchSingleTop = true } }
        )
        BottomNavItem(
            label = stringResource(R.string.settings),
            icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp)) },
            onClick = { navController.navigate("settings") { launchSingleTop = true } }
        )
    }
}

// Bottom Navbar Item layout
@Composable
fun BottomNavItem(label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
