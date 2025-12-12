package com.example.growingtogether.pages

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.model.Baby
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import android.app.DatePickerDialog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.growingtogether.notifications.PregnancyPrefs
import com.example.growingtogether.notifications.PregnancyUtils
import com.example.growingtogether.notifications.WeeklyPregnancyNotifications
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
// Class for displaying multiple attributes for fruits and veg comparisons
data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

// Baby Page (View/Layout)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BabyScreen(babyViewModel: BabyViewModel, loginViewModel: LoginViewModel, navController: NavController) {

    val username = loginViewModel.loggedInUsername ?: "User"
    val isLoading by babyViewModel.isLoading.collectAsState()
    val babiesList by babyViewModel.babies.collectAsState()

    var showAddBabyPopup by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        babyViewModel.getBaby(username)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ⭐ Title with gradient
        Text(
            text = stringResource(R.string.babys_baby, username),
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (!isLoading && babiesList.isEmpty()) {
            Text(
                text = stringResource(R.string.no_baby_added),
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { showAddBabyPopup = true },
                modifier = Modifier.fillMaxWidth(0.6f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(30.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(stringResource(R.string.add_baby), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(babiesList) { baby ->
                BabyCard(baby = baby, navController = navController)
            }
        }
    }

    if (showAddBabyPopup) {
        AlertDialog(
            onDismissRequest = { showAddBabyPopup = false },
            text = {
                AddBabyScreenContent(
                    babyViewModel = babyViewModel,
                    loginViewModel = loginViewModel,
                    onDismiss = { showAddBabyPopup = false }
                )
            },
            confirmButton = {},
            dismissButton = {}
        )
    }
}

@SuppressLint("SuspiciousIndentation")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BabyCard(baby: Baby, navController: NavController) {

    val conceptionDays = remember(baby.conceptionDate) {
        if (!baby.conceptionDate.isNullOrEmpty()) {
            runCatching {
                val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
                val conceptionDate = LocalDate.parse(baby.conceptionDate, formatter)
                ChronoUnit.DAYS.between(conceptionDate, LocalDate.now())
            }.getOrDefault(0L)
        } else 0L
    }

    val weeks = conceptionDays / 7

    val context = LocalContext.current
    val (fruitImage, fruitName, babySize, babyWeight) = when (weeks) {
        in 0..4 -> Quadruple(
            R.drawable.icon,
            context.getString(R.string.no_size_comparison),
            context.getString(R.string.too_small_to_measure),
            context.getString(R.string.too_light_to_weigh)
        )
        5L -> Quadruple(R.drawable.poppyseed, context.getString(R.string.poppy_seed), "~1–2 mm", "< 1 g")
        6L -> Quadruple(R.drawable.sesameseed, context.getString(R.string.sesame_seed), "~2–4 mm", "< 1 g")
        7L -> Quadruple(R.drawable.blueberry, context.getString(R.string.blueberry), "~1 cm", "< 1 g")
        8L -> Quadruple(R.drawable.kidneybean, context.getString(R.string.kidney_bean), "~1.5 cm", "< 1 g")
        9L -> Quadruple(R.drawable.grape, context.getString(R.string.grape), "~2.3 cm", "1 g")
        10L -> Quadruple(R.drawable.kumquat, context.getString(R.string.kumquat), "~3.5 cm", "4 g")
        11L -> Quadruple(R.drawable.fig, context.getString(R.string.fig), "~4.5 cm", "7 g")
        12L -> Quadruple(R.drawable.lime, context.getString(R.string.lime), "~5.5 cm", "14 g")
        13L -> Quadruple(R.drawable.peapod, context.getString(R.string.pea_pod), "~7.5 cm", "23 g")
        14L -> Quadruple(R.drawable.lemon, context.getString(R.string.lemon), "~8.7 cm", "43 g")
        15L -> Quadruple(R.drawable.apple, context.getString(R.string.apple), "~10 cm", "70 g")
        16L -> Quadruple(R.drawable.avo, context.getString(R.string.avocado), "~11–12 cm", "100 g")
        17L -> Quadruple(R.drawable.turnip, context.getString(R.string.turnip), "~13 cm", "140 g")
        18L -> Quadruple(R.drawable.bellpepper, context.getString(R.string.bell_pepper), "~14 cm", "190 g")
        19L -> Quadruple(R.drawable.mango, context.getString(R.string.mango), "~15 cm", "240 g")
        20L -> Quadruple(R.drawable.banana, context.getString(R.string.banana), "~16 cm", "300 g")
        21L -> Quadruple(R.drawable.carrot, context.getString(R.string.carrot), "~26 cm", "360 g")
        22L -> Quadruple(R.drawable.spaghettisquash, context.getString(R.string.spaghetti_squash), "~27–28 cm", "430 g")
        23L -> Quadruple(R.drawable.grapefruit, context.getString(R.string.grapefruit), "~28–29 cm", "500 g")
        24L -> Quadruple(R.drawable.corncob, context.getString(R.string.corn_cob), "~30 cm", "600 g")
        25L -> Quadruple(R.drawable.rutabaga, context.getString(R.string.rutabaga), "~34 cm", "660 g")
        26L -> Quadruple(R.drawable.scallion, context.getString(R.string.scallion), "~35 cm", "760 g")
        27L -> Quadruple(R.drawable.cauliflower, context.getString(R.string.cauliflower), "~36 cm", "875 g")
        28L -> Quadruple(R.drawable.eggplant, context.getString(R.string.eggplant), "~37–38 cm", "1 kg")
        29L -> Quadruple(R.drawable.butternut, context.getString(R.string.butternut_squash), "~39 cm", "1.15 kg")
        30L -> Quadruple(R.drawable.cabbage, context.getString(R.string.cabbage), "~40 cm", "1.3 kg")
        31L -> Quadruple(R.drawable.coconut, context.getString(R.string.coconut), "~41 cm", "1.5 kg")
        32L -> Quadruple(R.drawable.jicama, context.getString(R.string.jicama), "~42–43 cm", "1.7 kg")
        33L -> Quadruple(R.drawable.pineapple, context.getString(R.string.pineapple), "~44–45 cm", "1.9 kg")
        34L -> Quadruple(R.drawable.canteloupe, context.getString(R.string.cantaloupe), "~45 cm", "2.1 kg")
        35L -> Quadruple(R.drawable.honeydew, context.getString(R.string.honeydew), "~46 cm", "2.4 kg")
        36L -> Quadruple(R.drawable.lettuce, context.getString(R.string.romaine_lettuce), "~47 cm", "2.6 kg")
        37L -> Quadruple(R.drawable.swisschard, context.getString(R.string.swiss_chard), "~48 cm", "2.9 kg")
        38L -> Quadruple(R.drawable.leek, context.getString(R.string.leek), "~49 cm", "3.1 kg")
        39L -> Quadruple(R.drawable.watermelon, context.getString(R.string.mini_watermelon), "~50 cm", "3.3 kg")
        40L -> Quadruple(R.drawable.pumpkin, context.getString(R.string.pumpkin), "~51 cm", "3.5 kg")
        else -> Quadruple(R.drawable.no_image, context.getString(R.string.beyond_full_term), context.getString(R.string.full_grown_baby), "≈ 3.6 kg")
    }

    val babyUniqueId = baby.babyID.takeIf { it.isNotEmpty() } ?: (baby.username + "_local")

    LaunchedEffect(weeks) {
        try {
            val last = PregnancyPrefs.getLastNotifiedWeek(context, babyUniqueId)
            if (weeks in 0..40 && weeks.toInt() != last) {
                WeeklyPregnancyNotifications.sendWeeklyUpdate(
                    context, babyUniqueId, baby.name, weeks.toInt()
                )
                PregnancyPrefs.setLastNotifiedWeek(context, babyUniqueId, weeks.toInt())
            }
        } catch (_: Exception) {}
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .shadow(
                elevation = 12.dp,
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Baby name
            if (!baby.name.isNullOrEmpty()) {
                Text(
                    text = baby.name,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Week counter
            Text(
                text = stringResource(R.string.baby_card_weeks, weeks.coerceAtLeast(0)),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = fruitImage,
                    contentDescription = "Baby Size",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp)),
                    placeholder = painterResource(R.drawable.no_image),
                    error = painterResource(R.drawable.no_image)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = fruitName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "${stringResource(R.string.approx_size, babySize)}   |   ${stringResource(R.string.weight_label, babyWeight)}",
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Weight & Length Section (PREMIUM BOXES)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PremiumInfoBox(title = stringResource(R.string.baby_weight_title), value = "${baby.babyWeight ?: "N/A"} kg")
                PremiumInfoBox(title = stringResource(R.string.baby_length_title), value = "${baby.length ?: "N/A"} cm")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Progress Bar
            if (weeks in 1..40) {
                LinearProgressIndicator(
                    progress = weeks.toFloat() / 40f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.through_pregnancy, (weeks / 40f * 100).toInt()),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 6.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PremiumInfoBox(title: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(vertical = 10.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(value, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    }
}


// Add Baby Form content for popup (kept original comments)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddBabyScreenContent(
    babyViewModel: BabyViewModel,
    loginViewModel: LoginViewModel,
    onDismiss: () -> Unit
) {

    val username = loginViewModel.loggedInUsername ?: "User"

    var name by remember { mutableStateOf("") }
    var conceptionDate by remember { mutableStateOf("") }
    var babyWeight by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }

    val babyMessage by babyViewModel.babyMessage.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {

        // Screen heading
        Text(
            text = "New Baby Profile",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Baby Name (Optional)", fontWeight = FontWeight.Bold) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        DatePickerField1(
            label = "Date of Conception",
            selectedDate = conceptionDate,
            onDateSelected = { conceptionDate = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = babyWeight,
            onValueChange = { babyWeight = it },
            label = { Text("Baby's Weight (Optional)", fontWeight = FontWeight.Bold) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = length,
            onValueChange = { length = it },
            label = { Text("Baby's Length (Optional)", fontWeight = FontWeight.Bold) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (inputError.isNotEmpty()) {
            Text(
                inputError,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                val weightFloat = babyWeight.toFloatOrNull()
                val lengthFloat = length.toFloatOrNull()

                when {
                    conceptionDate.isEmpty() -> inputError = "Conception date is required"
                    babyWeight.isNotEmpty() && weightFloat == null -> inputError =
                        "Weight must be a number"
                    length.isNotEmpty() && lengthFloat == null -> inputError =
                        "Length must be a number"
                    else -> {
                        inputError = ""

                        // Calculate expected date from conception ISO
                        val expectedIso = try {
                            PregnancyUtils.calculateDueDateIsoFromConception(conceptionDate)
                        } catch (e: Exception) {
                            null
                        }

                        val baby = Baby(
                            babyID = "",
                            name = name,
                            conceptionDate = conceptionDate,
                            expectedDate = null,
                            babyWeight = weightFloat ?: 0f,
                            length = lengthFloat ?: 0f,
                            gender = "",
                            username = username
                        )
                        babyViewModel.addBaby(baby)
                        onDismiss()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Baby", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Show API response message
        babyMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DatePickerField1(
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = selectedDate,
        onValueChange = {},
        readOnly = true,
        label = { Text(label, fontWeight = FontWeight.Bold) },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select date")
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (showPicker) {
        val context = LocalContext.current
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            context,
            { _, year, month, day ->
                calendar.set(year, month, day, 0, 0, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                val isoString = SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    Locale.getDefault()
                ).apply { timeZone = TimeZone.getTimeZone("UTC") }
                    .format(calendar.time)

                onDateSelected(isoString)
                showPicker = false
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}