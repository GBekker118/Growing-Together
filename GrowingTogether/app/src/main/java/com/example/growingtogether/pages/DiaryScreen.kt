package com.example.growingtogether.pages

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.model.DiaryEntry
import com.example.growingtogether.utils.TranslationManager
import com.example.growingtogether.viewmodel.DiaryViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(diaryViewModel: DiaryViewModel, loginViewModel: LoginViewModel, navController: NavController) {

    val context = LocalContext.current
    // Get logged in user's username
    val username = loginViewModel.loggedInUsername ?: "User"

    val diaryEntriesList by diaryViewModel.diaryEntries.collectAsState()
    val isLoading by diaryViewModel.isLoading.collectAsState()
    val errorMessage by diaryViewModel.errorMessage.collectAsState()
    val isOperationSuccess by diaryViewModel.isOperationSuccess.collectAsState()

    // States for the bottom sheet
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var selectedEntry by remember { mutableStateOf<DiaryEntry?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    // Translation state
    val translationManager = remember { TranslationManager(context) }
    var translatedEntries by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationEnabled by remember { mutableStateOf(false) }

    // Cleanup translation manager
    DisposableEffect(Unit) {
        onDispose {
            translationManager.close()
        }
    }

    // Fetch diary entries when screen is first loaded
    LaunchedEffect(Unit) {
        diaryViewModel.getDiaryEntries(username)
    }

    // Handle success state - close bottom sheet when operation succeeds
    LaunchedEffect(isOperationSuccess) {
        if (isOperationSuccess) {
            showBottomSheet = false
            diaryViewModel.clearSuccessState()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top image with heading - similar to LoginScreen design
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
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

                        val waveLength = size.width / 1 // 1 wave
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

            // Header content
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = stringResource(R.string.diary),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.diary_title, username),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Content area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Translate Button
            if (diaryEntriesList.isNotEmpty()) {
                Button(
                    onClick = {
                        if (translationEnabled) {
                            // Disable translation
                            translationEnabled = false
                            translatedEntries = emptyMap()
                        } else {
                            // Enable translation
                            isTranslating = true
                            scope.launch {
                                try {
                                    val newTranslations = mutableMapOf<String, Pair<String, String>>()
                                    diaryEntriesList.forEach { entry ->
                                        val titleResult = translationManager.translateText(entry.title ?: "")
                                        val contentResult = translationManager.translateText(entry.content ?: "")

                                        if (titleResult.isSuccess && contentResult.isSuccess) {
                                            newTranslations[entry.id ?: ""] = Pair(
                                                titleResult.getOrNull() ?: entry.title ?: "",
                                                contentResult.getOrNull() ?: entry.content ?: ""
                                            )
                                        }
                                    }
                                    translatedEntries = newTranslations
                                    translationEnabled = true
                                } catch (e: Exception) {
                                    // Handle error silently or show a toast
                                } finally {
                                    isTranslating = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isTranslating && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = stringResource(R.string.translate),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isTranslating) {
                            stringResource(R.string.translating)
                        } else if (translationEnabled) {
                            stringResource(R.string.show_original)
                        } else {
                            stringResource(R.string.translate)
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Add Entry Button - modern floating action style
            Button(
                onClick = {
                    selectedEntry = null
                    isEditing = true
                    showBottomSheet = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_entry),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.add_new_entry),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Error message card
            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            color = Color.Red,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { diaryViewModel.clearErrorMessage() }
                        ) {
                            Text(
                                stringResource(R.string.dismiss),
                                fontSize = 12.sp,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Loading indicator
            if (isLoading) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.loading_entries),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Diary entries list
            if (diaryEntriesList.isEmpty() && !isLoading) {
                // Empty state with better design
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = stringResource(R.string.diary_empty),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.diary_empty),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.diary_empty_subtitle),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(diaryEntriesList) { entry ->
                        val translation = if (translationEnabled) translatedEntries[entry.id] else null
                        DiaryCard(
                            entry = entry,
                            translatedTitle = translation?.first,
                            translatedContent = translation?.second,
                            onClick = {
                                selectedEntry = entry
                                isEditing = false
                                showBottomSheet = true
                            }
                        )
                    }
                    // Add bottom padding for better scrolling
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Bottom sheet for viewing/editing entries
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            DiaryEntryPopup(
                loginViewModel = loginViewModel,
                entry = selectedEntry,
                isEditing = isEditing,
                onSave = { updatedEntry ->
                    scope.launch {
                        if (selectedEntry == null) {
                            // Add new
                            diaryViewModel.addDiaryEntry(updatedEntry)
                        } else {
                            // Update
                            diaryViewModel.updateDiaryEntry(updatedEntry, selectedEntry!!.id!!, username)
                        }
                        sheetState.hide()
                    }.invokeOnCompletion {
                        showBottomSheet = false
                    }
                },
                onDelete = {
                    scope.launch {
                        diaryViewModel.deleteDiaryEntry(selectedEntry!!.id!!, username)
                        sheetState.hide()
                    }.invokeOnCompletion {
                        showBottomSheet = false
                    }
                },
                onEdit = { isEditing = true },
                onClose = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        showBottomSheet = false
                    }
                }
            )
        }
    }
}

@Composable
fun DiaryCard(
    entry: DiaryEntry,
    translatedTitle: String? = null,
    translatedContent: String? = null,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header row with title and date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = translatedTitle ?: entry.title.orEmpty().ifEmpty { "Untitled Entry" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = entry.date?.let { formatDate(it) } ?: "No date",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (!entry.content.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = translatedContent ?: entry.content,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 22.sp
                )
            }

            // Metadata row for symptoms and mood
            val hasMetadata = !entry.symptoms.isNullOrEmpty() || !entry.mood.isNullOrEmpty()
            if (hasMetadata) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!entry.symptoms.isNullOrEmpty()) {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = entry.symptoms,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFD32F2F),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!entry.mood.isNullOrEmpty()) {
                        Surface(
                            color = Color(0xFFF3E5F5),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = entry.mood,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF7B1FA2),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DiaryEntryPopup(
    loginViewModel: LoginViewModel,
    entry: DiaryEntry?,
    isEditing: Boolean,
    onSave: (DiaryEntry) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onClose: () -> Unit
) {
    val username = loginViewModel.loggedInUsername ?: "User"
    // Get current date in yyyy-MM-dd format for new entries
    val currentDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // States for editable fields
    var title by remember { mutableStateOf(entry?.title.orEmpty()) }
    var content by remember { mutableStateOf(entry?.content.orEmpty()) }
    var symptoms by remember { mutableStateOf(entry?.symptoms.orEmpty()) }
    var mood by remember { mutableStateOf(entry?.mood.orEmpty()) }
    var date by remember { mutableStateOf(entry?.date ?: if (entry == null) currentDate else "") }

    // Validation states
    var titleError by remember { mutableStateOf(false) }
    var contentError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (entry == null) "Add Diary Entry" else if (isEditing) "Edit Diary Entry" else "View Diary Entry",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF7D4F7D)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isEditing || entry == null) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Title") },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("Title is required", color = Color.Red) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    contentError = false
                },
                label = { Text("Content") },
                isError = contentError,
                supportingText = if (contentError) {
                    { Text("Content is required", color = Color.Red) }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Symptoms (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = mood,
                onValueChange = { mood = it },
                label = { Text("Mood (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = date,
                onValueChange = {
                    date = it
                    dateError = false
                },
                label = { Text("Date (yyyy-MM-dd)") },
                isError = dateError,
                supportingText = if (dateError) {
                    { Text("Please enter a valid date in yyyy-MM-dd format", color = Color.Red) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // View mode - display actual entry data directly
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Title:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = entry?.title?.ifEmpty { "No title" } ?: "No title",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Content:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = entry?.content?.ifEmpty { "No content" } ?: "No content",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (!entry?.symptoms.isNullOrEmpty()) {
                        Text(
                            text = "Symptoms:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = entry?.symptoms ?: "",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    if (!entry?.mood.isNullOrEmpty()) {
                        Text(
                            text = "Mood:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = entry?.mood ?: "",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    Text(
                        text = "Date:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = entry?.date?.let { formatDate(it) } ?: "No date",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isEditing || entry == null) {
                Button(
                    onClick = {
                        // Validate required fields
                        titleError = title.trim().isEmpty()
                        contentError = content.trim().isEmpty()
                        dateError = !isValidDate(date)

                        if (!titleError && !contentError && !dateError) {
                            // Create diary entry with proper formatting
                            val currentTimestamp = java.time.LocalDateTime.now().toString()
                            val updatedEntry = DiaryEntry(
                                id = "",
                                username = username,
                                title = title,
                                content = content,
                                symptoms = symptoms,
                                mood = mood,
                                date = date,
                                createdAt = "",

                                )
                            onSave(updatedEntry)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7D4F7D)
                    )
                ) {
                    Text("Save", color = Color.White)
                }

                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
                ) {
                    Text("Cancel")
                }
            } else {
                IconButton(
                    onClick = onEdit,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color(0xFF7D4F7D),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }

                if (entry?.id != null) {
                    IconButton(
                        onClick = onDelete,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Red,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }

                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Close")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Helper function to validate date format
fun isValidDate(dateString: String): Boolean {
    if (dateString.trim().isEmpty()) return false
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(dateString.trim())
        true
    } catch (e: Exception) {
        false
    }
}

fun formatDate(dateString: String, currentFormat: String = "yyyy-MM-dd", desiredFormat: String = "dd MMMM yyyy"): String {
    return try {
        val sdf = SimpleDateFormat(currentFormat, Locale.getDefault())
        val date: Date = sdf.parse(dateString) ?: return dateString
        sdf.applyPattern(desiredFormat)
        sdf.format(date)
    } catch (e: Exception) {
        dateString
    }
}