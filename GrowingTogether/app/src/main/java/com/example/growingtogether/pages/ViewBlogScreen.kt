package com.example.growingtogether.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.utils.TranslationManager
import com.example.growingtogether.viewmodel.ViewBlogViewModel
import kotlinx.coroutines.launch
import java.util.Date

@Composable
fun ViewBlogScreen(viewBlogViewModel: ViewBlogViewModel, blogID: String) {

    val context = LocalContext.current
    val blogData by viewBlogViewModel.viewBlog.collectAsState()
    val errorMessage by viewBlogViewModel.errorMessage.collectAsState()

    // Translation state
    var isTranslated by remember { mutableStateOf(false) }
    var translatedTitle by remember { mutableStateOf<String?>(null) }
    var translatedContent by remember { mutableStateOf<String?>(null) }
    var translatedComments by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val translationManager = remember { TranslationManager(context) }

    LaunchedEffect(blogID) {
        viewBlogViewModel.viewBlog(blogID)
    }

    DisposableEffect(Unit) {
        onDispose { translationManager.close() }
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
            )
        }

        blogData?.let { data ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Translate button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            if (isTranslated) {
                                // revert back
                                isTranslated = false
                                translatedTitle = null
                                translatedContent = null
                                translatedComments = emptyMap()

                            } else {
                                isTranslating = true
                                translationError = null
                                scope.launch {
                                    try {

                                        val titleResult = translationManager.translateText(data.Blog.blogTitle ?: "")
                                        if (titleResult.isFailure) {
                                            translationError =
                                                "Title translation failed: ${titleResult.exceptionOrNull()?.message}"
                                            isTranslating = false
                                            return@launch
                                        }
                                        translatedTitle = titleResult.getOrNull()

                                        val contentResult = translationManager.translateText(data.Blog.blogContent ?: "")
                                        if (contentResult.isFailure) {
                                            translationError =
                                                "Content translation failed: ${contentResult.exceptionOrNull()?.message}"
                                            isTranslating = false
                                            return@launch
                                        }
                                        translatedContent = contentResult.getOrNull()

                                        val commentsMap = mutableMapOf<String, String>()
                                        data.Comments.forEach { comment ->
                                            val r = translationManager.translateText(comment.message)
                                            if (r.isSuccess)
                                                commentsMap[comment.commentID] = r.getOrNull() ?: comment.message
                                        }
                                        translatedComments = commentsMap

                                        if (translatedTitle != null && translatedContent != null) {
                                            isTranslated = true
                                        } else {
                                            translationError = context.getString(R.string.translation_failed)
                                        }

                                    } catch (e: Exception) {
                                        translationError = "Translation error: ${e.message}"
                                    } finally {
                                        isTranslating = false
                                    }
                                }
                            }
                        },
                        enabled = !isTranslating,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isTranslating -> context.getString(R.string.translating)
                                isTranslated -> context.getString(R.string.show_original)
                                else -> context.getString(R.string.translate)
                            }
                        )
                    }
                }

                translationError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }

                // Title
                Text(
                    text = translatedTitle ?: data.Blog.blogTitle.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Image
                val imageModel =
                    if (data.Blog.blogImage == "example.jpg") R.drawable.example else data.Blog.blogImage

                AsyncImage(
                    model = imageModel ?: R.drawable.no_image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .size(240.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            RoundedCornerShape(18.dp)
                        ),
                    placeholder = painterResource(R.drawable.no_image),
                    error = painterResource(R.drawable.no_image)
                )

                // Content
                Text(
                    text = translatedContent ?: data.Blog.blogContent.orEmpty(),
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(16.dp)
                )

                // Likes + Comments row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "${data.Blog.comments}", fontSize = 18.sp)

                    Spacer(modifier = Modifier.width(18.dp))

                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "${data.Blog.likes}", fontSize = 18.sp)
                }

                // Comments header
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = context.getString(R.string.comments),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Comments list
                if (data.Comments.isEmpty()) {
                    Text(
                        text = context.getString(R.string.no_comments_yet),
                        modifier = Modifier.padding(8.dp)
                    )

                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        data.Comments.forEach { comment ->

                            val formattedDate = runCatching {
                                val parser = java.text.SimpleDateFormat(
                                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                                    java.util.Locale.getDefault()
                                )
                                parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
                                val date: Date? = parser.parse(comment.datePosted)
                                if (date != null) {
                                    val formatter =
                                        java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                                    formatter.format(date)
                                } else comment.datePosted
                            }.getOrDefault(comment.datePosted)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {

                                    Text(
                                        text = comment.author,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = translatedComments[comment.commentID] ?: comment.message,
                                        fontSize = 16.sp,
                                        lineHeight = 22.sp
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = formattedDate,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
