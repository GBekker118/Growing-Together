package com.example.growingtogether.pages

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.model.DailyUpdate
import com.example.growingtogether.utils.TranslationManager
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdateMomViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdatePartnerViewModel
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: LoginViewModel,
    navController: NavController,
    weeklyUpdateMomViewModel: WeeklyUpdateMomViewModel,
    userProfileViewModel: UserProfileViewModel,
    weeklyUpdatePartnerViewModel: WeeklyUpdatePartnerViewModel,
    babyViewModel: BabyViewModel // 👶 Added this
) {
    val username = viewModel.loggedInUsername ?: "User"
    val updateState = weeklyUpdateMomViewModel.updateDaily.collectAsState()

    val user by userProfileViewModel.user.collectAsState()
    var relation by remember(user) { mutableStateOf(user?.relations ?: "") }

    // 👶 Collect baby data
    val babiesList by babyViewModel.babies.collectAsState()
    val isLoading by babyViewModel.isLoading.collectAsState()
    var showAddBabyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(username) {
        weeklyUpdateMomViewModel.fetchDailyUpdates(username)
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
            weeklyUpdateMomViewModel.getWeeksPregnant(username)
            babyViewModel.getBaby(username) // 👶 Fetch baby info
        }
    }

    val weeksPregnant by weeklyUpdateMomViewModel.weeksPregnant.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Greeting Header
            Text(
                text = stringResource(R.string.welcome_back, username),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            )

            Text(
                text = stringResource(R.string.dashboard_subtitle),
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                ),
                modifier = Modifier.padding(bottom = 24.dp),
                textAlign = TextAlign.Center
            )

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (babiesList.isNotEmpty()) {
                DailyUpdateCard(update = updateState.value)
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No baby profile found",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "Add your baby to view personalized daily updates 💕",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ✅ Navigation handler with baby existence check
            fun handleNavigation(destination: String) {
                if (!isLoading && babiesList.isEmpty()) {
                    showAddBabyDialog = true
                } else {
                    navController.navigate(destination)
                }
            }

            // 📦 Dashboard Blocks
            DashboardCard(
                title = stringResource(R.string.pregnancy_updates),
                emoji = "🤰",
                description = stringResource(R.string.pregnancy_updates_desc),
                onClick = { handleNavigation("weekly_update_mom") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DashboardCard(
                title = stringResource(R.string.baby_growth_tracker),
                emoji = "👶",
                description = stringResource(R.string.baby_growth_desc),
                onClick = { handleNavigation("weekly_update_baby") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DashboardCard(
                title = stringResource(R.string.partner_updates),
                emoji = "💑",
                description = stringResource(R.string.partner_updates_desc),
                onClick = { handleNavigation("weekly_update_partner") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column (
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.weight_tracker),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .padding(bottom = 15.dp)
                )
                // 🌿 Themed Weight Tracker Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (relation == "mother") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Mother section
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { navController.navigate("mom_weight_tracker") }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.momweight),
                                        contentDescription = stringResource(R.string.mom_weight),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(20.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(R.string.track_your_weight),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Divider
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                                )

                                // Baby section
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { navController.navigate("baby_weight_tracker") }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.babyweight),
                                        contentDescription = stringResource(R.string.baby_weight),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(20.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(R.string.track_baby_weight),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            // Partner view (Baby only)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { navController.navigate("baby_weight_tracker") }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.babyweight),
                                    contentDescription = stringResource(R.string.baby_weight),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(20.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = stringResource(R.string.track_baby_weight),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (babiesList.isNotEmpty()) {
                weeksPregnant?.let {
                    TrimesterGuideSection(it)
                } ?: Text(
                    text = stringResource(R.string.loading_trimester_info),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No trimester information available",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "Please add your baby profile to view trimester progress 🍼",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        if (showAddBabyDialog) {
            AlertDialog(
                onDismissRequest = { showAddBabyDialog = false },
                confirmButton = {
                    Button(
                        onClick = {
                            showAddBabyDialog = false
                            navController.navigate("baby_screen")
                        }
                    ) {
                        Text("Add Baby")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddBabyDialog = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("No Baby Profile Found") },
                text = {
                    Text("Please add your baby profile to access pregnancy and partner updates.")
                }
            )
        }
    }
}
@Composable
fun WeightTrackerSection(
    modifier: Modifier = Modifier,
    currentWeight: Double?,
    previousWeight: Double?,
    onAddWeightClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    val weightChange = if (currentWeight != null && previousWeight != null) {
        val diff = currentWeight - previousWeight
        when {
            diff > 0 -> stringResource(R.string.weight_gained, "%.1f".format(diff))
            diff < 0 -> stringResource(R.string.weight_lost, "%.1f".format(-diff))
            else -> stringResource(R.string.no_weight_change)
        }
    } else stringResource(R.string.track_progress)

    Card(
        modifier = modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title
            Text(
                text = stringResource(R.string.weight_tracker),
                style = MaterialTheme.typography.titleLarge.copy(
                    color = colorScheme.primary
                )
            )

            HorizontalDivider(
                color = colorScheme.primary.copy(alpha = 0.3f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Weight display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.current_weight_label),
                        style = MaterialTheme.typography.bodyMedium.copy(color = colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = currentWeight?.let { "${"%.1f".format(it)} kg" } ?: "--",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.progress),
                        style = MaterialTheme.typography.bodyMedium.copy(color = colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = weightChange,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = when {
                                weightChange.contains("Gained") || weightChange.contains("Opgetel") || weightChange.contains("Nyuke") -> colorScheme.tertiary
                                weightChange.contains("Lost") || weightChange.contains("Verloor") || weightChange.contains("Lahl") -> colorScheme.secondary
                                else -> colorScheme.onSurface
                            }
                        )
                    )
                }
            }

            // Button
            Button(
                onClick = onAddWeightClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
            ) {
                Text(
                    text = stringResource(R.string.add_new_weight),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colorScheme.onPrimary
                    )
                )
            }
        }
    }
}

@Composable
fun TrimesterGuideSection(currentWeek: Int) {
    val colorScheme = MaterialTheme.colorScheme

    data class MonthInfo(val name: String, val startWeek: Int, val endWeek: Int)
    data class TrimesterInfo(val title: String, val months: List<MonthInfo>)

    val trimesters = listOf(
        TrimesterInfo(
            title = stringResource(R.string.trimester_1),
            months = listOf(
                MonthInfo(stringResource(R.string.month_1), 1, 4),
                MonthInfo(stringResource(R.string.month_2), 5, 8),
                MonthInfo(stringResource(R.string.month_3), 9, 12)
            )
        ),
        TrimesterInfo(
            title = stringResource(R.string.trimester_2),
            months = listOf(
                MonthInfo(stringResource(R.string.month_4), 13, 17),
                MonthInfo(stringResource(R.string.month_5), 18, 22),
                MonthInfo(stringResource(R.string.month_6), 23, 28)
            )
        ),
        TrimesterInfo(
            title = stringResource(R.string.trimester_3),
            months = listOf(
                MonthInfo(stringResource(R.string.month_7), 29, 32),
                MonthInfo(stringResource(R.string.month_8), 33, 36),
                MonthInfo(stringResource(R.string.month_9), 37, 40)
            )
        )
    )

    // Main Card
    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .height(300.dp)
            .padding(vertical = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.pregnancy_trimester_guide),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Loop through trimesters
            trimesters.forEach { trimester ->
                Text(
                    text = trimester.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    ),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Loop through months
                trimester.months.forEach { month ->
                    val isCurrentMonth = currentWeek in month.startWeek..month.endWeek

                    val animatedScale by animateFloatAsState(
                        targetValue = if (isCurrentMonth) 1.05f else 1f,
                        animationSpec = tween(durationMillis = 600),
                        label = "scaleAnim"
                    )

                    val animatedColor by animateColorAsState(
                        targetValue = if (isCurrentMonth)
                            colorScheme.primary.copy(alpha = 0.25f)
                        else
                            colorScheme.surface,
                        animationSpec = tween(durationMillis = 600),
                        label = "colorAnim"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .scale(animatedScale)
                            .background(
                                color = animatedColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                BorderStroke(
                                    width = 1.dp,
                                    color = if (isCurrentMonth)
                                        colorScheme.primary
                                    else
                                        Color.Gray.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = month.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )
                        )
                        Text(
                            text = stringResource(R.string.weeks_range, month.startWeek, month.endWeek),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helper function to get current app locale outside of Compose context
 * This avoids lint warnings about accessing configuration in Composables
 */
private fun getAppLocale(context: Context): String {
    return runCatching {
        context.resources.configuration.locales[0].language
    }.getOrDefault("en")
}

@SuppressLint("LocaleAccessInCompose")
@Composable
fun DailyUpdateCard(update: DailyUpdate?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Translation state
    val translationManager = remember { TranslationManager(context) }
    var translatedMessage by remember { mutableStateOf<String?>(null) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationTried by remember { mutableStateOf(false) }
    var translationError by remember { mutableStateOf<String?>(null) }

    // Get current app locale (not system locale) - use app's configured language
    // Safe to access configuration here as it's wrapped in remember and only used for translation detection
    @SuppressLint("LocaleAccessInCompose")
    val currentLocale = remember { getAppLocale(context) }
    val needsTranslation = currentLocale != "en"

    LaunchedEffect(update?.message, needsTranslation) {
        if (update != null && needsTranslation && !translationTried) {
            translationTried = true
            isTranslating = true
            translationError = null
            scope.launch {
                // Explicitly specify English as source since daily updates come from API in English
                // This prevents incorrect language detection (e.g., English words like "is", "en", "van"
                // being detected as Afrikaans)
                val result = translationManager.translateText(
                    text = update.message,
                    sourceLanguage = com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH
                )
                if (result.isSuccess) {
                    translatedMessage = result.getOrNull()
                } else {
                    translationError = result.exceptionOrNull()?.message ?: "Translation unavailable"
                }
                isTranslating = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { translationManager.close() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.daily_update),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            when {
                update == null -> {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.fetching_daily_update),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                else -> {
                    Text(
                        text = stringResource(R.string.day_number, update.day),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    if (isTranslating) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.translating),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Text(
                        text = when {
                            translatedMessage != null -> translatedMessage!!
                            needsTranslation && translationError != null -> update.message
                            else -> update.message
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    )
                    if (needsTranslation && translationError != null && !isTranslating) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.translation_failed) + ": " + translationError!!.substringBefore('\n'),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        )
                        Text(
                            text = stringResource(R.string.showing_original_english),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    emoji: String,
    description: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji
            Text(
                text = emoji,
                style = MaterialTheme.typography.displayLarge.copy(
                    color = colorScheme.primary,
                    lineHeight = 32.sp
                ),
                modifier = Modifier.padding(end = 12.dp)
            )

            // Text content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colorScheme.onSurfaceVariant
                    )
                )
            }

            // Arrow icon
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterVertically),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
