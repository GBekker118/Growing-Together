package com.example.growingtogether.pages


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.navigation.Routes
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import android.content.Intent
import android.provider.Settings
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext

// Settings Page (View/Layout)
@Composable
fun SettingsScreen(viewModel: LoginViewModel, navController: NavController, babyViewModel: BabyViewModel) {
    val username = viewModel.loggedInUsername ?: "User"

    val context = LocalContext.current

    val sectionIconColor = MaterialTheme.colorScheme.onBackground
    val sectionTextColor = MaterialTheme.colorScheme.onBackground
    val dividerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(10.dp))
            // Profile Image + Username
            Row(
                modifier = Modifier.padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = R.drawable.ic_launcher_foreground,
                    contentDescription = "Profile Pic",
                    modifier = Modifier
                        .height(80.dp)
                        .fillMaxWidth(0.2f)
                        .clip(RoundedCornerShape(50.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .shadow(8.dp, RoundedCornerShape(50.dp), clip = false),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.no_image),
                    error = painterResource(R.drawable.no_image)
                )
                Spacer(modifier = Modifier.width(15.dp))
                Text(
                    text = stringResource(R.string.account_settings, username),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Profile Settings
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 30.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.profile_settings),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))

                    // Profile items
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("user_profile") }
                        .padding(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.account_info),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate("user_password_change") }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.Key,
                            contentDescription = "Password",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.change_password),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("invite_user") }
                        .padding(10.dp)
                        ) {
                        Icon(
                            Icons.Default.Mail,
                            contentDescription = "Invite",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.invite_user),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
            // App Preferences
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 30.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_preferences),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("theme_selection") }
                            .padding(10.dp)
                    ) {
                        Icon(
                            Icons.Default.ColorLens,
                            contentDescription = "Themes",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.themes),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Routes.LANGUAGE_SELECTION) }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = "Languages",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.languages),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                context.startActivity(intent)
                            }
                            .padding(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.notifications),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("biometric_settings") }
                            .padding(10.dp))
                    {
                        Icon(
                            Icons.Default.Fingerprint,
                            contentDescription = "Biometrics",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Biometrics",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
            }

            // Baby Settings
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 30.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.baby_settings),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))

                    val scope = rememberCoroutineScope()
                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable {
                            scope.launch {
                                babyViewModel.getBaby(viewModel.loggedInUsername ?: "")
                            }
                            navController.navigate("update_baby_info") }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.Face,
                            contentDescription = "Update Baby Info",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.update_baby_info),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate("name_generator") }
                        .padding(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Autorenew,
                            contentDescription = "Name Generator",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.name_generator),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
            }

            // Help & Support
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 30.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.help_support),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate(Routes.CHATBOT) }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.SupportAgent,
                            contentDescription = "Contact support",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.contact_support),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate(Routes.FAQ) }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.QuestionMark,
                            contentDescription = "FAQ",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.faq),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
            }

            // About
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 30.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(10.dp)
                    .background(MaterialTheme.colorScheme.background),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.about),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate(Routes.TERMS) }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.Assignment,
                            contentDescription = "Terms & Conditions",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.terms_conditions),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor
                        )
                    }
                    Divider(color = dividerColor, thickness = 2.dp)

                    Row(modifier = Modifier.fillMaxWidth()
                        .clickable { navController.navigate(Routes.PRIVACY) }
                        .padding(10.dp)) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = "Privacy Policy",
                            tint = sectionIconColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    BorderStroke(3.dp, sectionIconColor),
                                    RoundedCornerShape(30.dp)
                                )
                                .padding(10.dp)
                                .size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.privacy_policy),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = sectionTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .align(Alignment.CenterHorizontally),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(R.string.logout),
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}