package com.example.growingtogether.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.model.Blog
import com.example.growingtogether.utils.TranslationManager
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserBlogsViewModel
import kotlinx.coroutines.launch
import java.util.Date

// Blog Page (View/Layout)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBlogsScreen(
    userBlogsViewModel: UserBlogsViewModel,
    loginViewModel: LoginViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val username = loginViewModel.loggedInUsername ?: "User"
    val blogsList by userBlogsViewModel.blogs.collectAsState()

    var showSheet by remember { mutableStateOf(false) }
    var selectedBlogID by remember { mutableStateOf<String?>(null) }

    // Translation state
    val translationManager = remember { TranslationManager(context) }
    var translatedBlogs by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationEnabled by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { translationManager.close() }
    }

    LaunchedEffect(Unit) { userBlogsViewModel.getUserBlogs(username) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header
            Text(
                text = context.getString(R.string.user_blogs, username),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.navigate("blogs") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = context.getString(R.string.back_to_blogs))
                    Spacer(Modifier.width(8.dp))
                    Text(text = context.getString(R.string.back_to_blogs))
                }

                OutlinedButton(
                    onClick = { navController.navigate("add_blog") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = context.getString(R.string.add_a_blog))
                    Spacer(Modifier.width(8.dp))
                    Text(text = context.getString(R.string.add_a_blog))
                }
            }

            // Translate toggle
            if (blogsList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (translationEnabled) {
                            translationEnabled = false
                            translatedBlogs = emptyMap()
                        } else {
                            isTranslating = true
                            scope.launch {
                                try {
                                    val newTranslations = mutableMapOf<String, Pair<String, String>>()
                                    blogsList.forEach { blog ->
                                        val titleResult = translationManager.translateText(blog.blogTitle)
                                        val contentResult = translationManager.translateText(blog.blogContent)
                                        if (titleResult.isSuccess && contentResult.isSuccess) {
                                            newTranslations[blog.blogID] = Pair(
                                                titleResult.getOrNull() ?: blog.blogTitle,
                                                contentResult.getOrNull() ?: blog.blogContent
                                            )
                                        }
                                    }
                                    translatedBlogs = newTranslations
                                    translationEnabled = true
                                } finally {
                                    isTranslating = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isTranslating,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Translate, contentDescription = context.getString(R.string.translate))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isTranslating) context.getString(R.string.translating)
                        else if (translationEnabled) context.getString(R.string.show_original)
                        else context.getString(R.string.translate),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Blog list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(blogsList) { blog ->
                    val translation = if (translationEnabled) translatedBlogs[blog.blogID] else null
                    UserBlogCard(
                        blog = blog,
                        translatedTitle = translation?.first,
                        translatedContent = translation?.second,
                        navController = navController,
                        onViewComments = { blogID ->
                            selectedBlogID = blogID
                            showSheet = true
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }

        // Bottom sheet for comments
        if (showSheet && selectedBlogID != null) {
            key(selectedBlogID) {
                ModalBottomSheet(onDismissRequest = { showSheet = false }) {
                    ViewCommentsReadOnlyBottomSheet(
                        blogID = selectedBlogID!!,
                        userBlogsViewModel = userBlogsViewModel,
                        onDismiss = { showSheet = false }
                    )
                }
            }
        }
    }
}

// User's Blog Card layout
@Composable
fun UserBlogCard(
    blog: Blog,
    translatedTitle: String? = null,
    translatedContent: String? = null,
    navController: NavController,
    onViewComments: (String) -> Unit
) {
    val formattedDate = runCatching {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date: Date? = parser.parse(blog.datePublished)
        if (date != null) {
            val formatter = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
            formatter.format(date)
        } else blog.datePublished
    }.getOrDefault(blog.datePublished)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .clickable { navController.navigate("view_blog/${blog.blogID}") }
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            val imageModel = if (blog.blogImage == "example.jpg") R.drawable.example else blog.blogImage
            AsyncImage(
                model = imageModel ?: R.drawable.no_image,
                contentDescription = "Blog Image",
                modifier = Modifier
                    .width(120.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.no_image),
                error = painterResource(R.drawable.no_image)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = translatedTitle ?: blog.blogTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = translatedContent ?: blog.blogContent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                    modifier = Modifier.heightIn(min = 36.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "By: ${blog.username}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formattedDate,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Comment",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { onViewComments(blog.blogID) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${blog.comments}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)

                        Spacer(modifier = Modifier.width(12.dp))

                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Like",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${blog.likes}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

// View Comments Bottom Sheet
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewCommentsReadOnlyBottomSheet(
    blogID: String,
    userBlogsViewModel: UserBlogsViewModel,
    onDismiss: () -> Unit
) {
    LaunchedEffect(blogID) {
        userBlogsViewModel.getBlogComments(blogID)
    }

    val comments by userBlogsViewModel.blogComments.collectAsState()

    ModalBottomSheet(onDismissRequest = { onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Comments",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (comments.isEmpty()) {
                Text(
                    text = "No comments yet.",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(comments) { comment ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    comment.author,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(comment.message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(2.dp))

                                val formattedCommentDate = runCatching {
                                    val parser = java.text.SimpleDateFormat(
                                        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                                        java.util.Locale.getDefault()
                                    )
                                    parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
                                    val date: Date? = parser.parse(comment.datePosted)
                                    if (date != null) {
                                        val formatter = java.text.SimpleDateFormat(
                                            "d MMM yyyy",
                                            java.util.Locale.getDefault()
                                        )
                                        formatter.format(date)
                                    } else comment.datePosted
                                }.getOrDefault(comment.datePosted)

                                Text(
                                    formattedCommentDate,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "Close", fontWeight = FontWeight.Bold)
            }
        }
    }
}