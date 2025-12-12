package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.viewmodel.SettingsViewModel
import com.example.growingtogether.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.example.growingtogether.ui.theme.AppTheme
import com.example.growingtogether.viewmodel.ThemeViewModel

// Theme Page (View/Layout)
@Composable
fun ThemeScreen(navController: NavController, themeViewModel: ThemeViewModel) {
    val themes = AppTheme.values()
    val currentTheme by themeViewModel.currentTheme.collectAsState()
    var navigateBack by remember { mutableStateOf(false) }

    // Navigation Effect after selection
    if (navigateBack) {
        LaunchedEffect(currentTheme) {
            kotlinx.coroutines.delay(200)
            navController.popBackStack()
        }
    }

    // Wrap everything in a Surface to apply theme colors
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp, start = 16.dp, end = 16.dp)
        ) {
            // Screen title
            Text(
                text = stringResource(R.string.themes_title),
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 16.dp)
            )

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
                    // Display all themes as cards
                    themes.forEach { theme ->
                        val isSelected = currentTheme == theme

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    themeViewModel.setTheme(theme)
                                    navigateBack = true
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .shadow(
                                    4.dp,
                                    shape = RoundedCornerShape(30.dp)
                                )
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.2f
                                    )
                                    else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(30.dp)
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Color preview circle
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = when (theme) {
                                            AppTheme.LIGHT -> MaterialTheme.colorScheme.primary
                                            AppTheme.DARK -> MaterialTheme.colorScheme.primary
                                            AppTheme.MINT -> MaterialTheme.colorScheme.primary
                                            AppTheme.PINK -> MaterialTheme.colorScheme.primary
                                            AppTheme.LAVENDER -> MaterialTheme.colorScheme.primary
                                            AppTheme.SUNRISE -> MaterialTheme.colorScheme.primary
                                            AppTheme.CORAL -> MaterialTheme.colorScheme.primary
                                        },
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            // Theme name
                            Text(
                                text = when (theme) {
                                    AppTheme.LIGHT -> stringResource(R.string.theme_light)
                                    AppTheme.DARK -> stringResource(R.string.theme_dark)
                                    AppTheme.MINT -> stringResource(R.string.theme_mint)
                                    AppTheme.PINK -> stringResource(R.string.theme_pink)
                                    AppTheme.LAVENDER -> stringResource(R.string.theme_lavender)
                                    AppTheme.SUNRISE -> stringResource(R.string.theme_sunrise)
                                    AppTheme.CORAL -> stringResource(R.string.theme_coral)
                                },
                                fontSize = 22.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Checkmark if selected
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(R.string.theme_selected),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}