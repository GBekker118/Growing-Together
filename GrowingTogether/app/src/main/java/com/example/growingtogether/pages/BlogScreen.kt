package com.example.growingtogether.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Search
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
import com.example.growingtogether.viewmodel.BlogViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import java.util.Date

// Blog Page (View/Layout)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlogScreen(
    blogViewModel: BlogViewModel,
    loginViewModel: LoginViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Get logged in user's username
    val username = loginViewModel.loggedInUsername ?: "User"
    var search by remember { mutableStateOf("") }
    val blogsList by blogViewModel.blogs.collectAsState()

    // State for bottom sheet
    var showSheet by remember { mutableStateOf(false) }
    var selectedBlogID by remember { mutableStateOf<String?>(null) }

    // Translation state
    val translationManager = remember { TranslationManager(context) }
    var translatedBlogs by remember { mutableStateOf<Map<String, Pair<String, String>>>(emptyMap()) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationEnabled by remember { mutableStateOf(false) }

    // Cleanup translation manager
    DisposableEffect(Unit) {
        onDispose {
            translationManager.close()
        }
    }

    // Fetch blogs when screen is first loaded
    LaunchedEffect(Unit) {
        blogViewModel.getAllBlog()
    }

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
                text = context.getString(R.string.blogs_posted),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text(context.getString(R.string.search)) },
                trailingIcon = {
                    IconButton(onClick = { blogViewModel.blogSearch(search) }) {
                        Icon(Icons.Default.Search, contentDescription = context.getString(R.string.search))
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons row (Add blog / Your blogs)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.navigate("add_blog") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = context.getString(R.string.add_blog))
                    Spacer(Modifier.width(8.dp))
                    Text(text = context.getString(R.string.add_blog))
                }

                OutlinedButton(
                    onClick = { navController.navigate("user_blogs") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.DriveFileRenameOutline, contentDescription = context.getString(R.string.your_blogs))
                    Spacer(Modifier.width(8.dp))
                    Text(text = context.getString(R.string.your_blogs))
                }
            }

            // Translate toggle button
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
                                } catch (e: Exception) {
                                    // Handle error silently or show a toast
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
                        text = if (isTranslating) {
                            context.getString(R.string.translating)
                        } else if (translationEnabled) {
                            context.getString(R.string.show_original)
                        } else {
                            context.getString(R.string.translate)
                        },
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
                    BlogCard(
                        blog = blog,
                        translatedTitle = translation?.first,
                        translatedContent = translation?.second,
                        onLikeClick = { blogID -> blogViewModel.likeBlog(blogID) },
                        onCommentClick = { blogID ->
                            blogViewModel.clearBlogComments()
                            selectedBlogID = blogID
                            showSheet = true
                        },
                        onCardClick = { navController.navigate("view_blog/${blog.blogID}") }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Bottom sheet for comments
        if (showSheet && selectedBlogID != null) {
            key(selectedBlogID) {
                ModalBottomSheet(onDismissRequest = { showSheet = false }) {
                    ViewCommentsBottomSheet(
                        blogID = selectedBlogID!!,
                        blogViewModel = blogViewModel,
                        loginViewModel = loginViewModel,
                        navController = navController
                    )
                }
            }
        }
    }
}

// Blog Card layout
@Composable
fun BlogCard(
    blog: Blog,
    translatedTitle: String? = null,
    translatedContent: String? = null,
    onLikeClick: (String) -> Unit,
    onCommentClick: (String) -> Unit,
    onCardClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    // Format date published
    val formattedDate = runCatching {
        val parser = java.text.SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            java.util.Locale.getDefault()
        )
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date: Date? = parser.parse(blog.datePublished)
        if (date != null) {
            val formatter = java.text.SimpleDateFormat(
                "d MMM yyyy",
                java.util.Locale.getDefault()
            )
            formatter.format(date)
        } else blog.datePublished
    }.getOrDefault(blog.datePublished)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onCardClick != null) { onCardClick?.invoke() }
            .padding(horizontal = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {

            AsyncImage(
                model = if (blog.blogImage == "example.jpg") R.drawable.example else blog.blogImage,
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
                            context.getString(R.string.by_author, blog.username),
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
                        IconButton(onClick = { onCommentClick(blog.blogID) }) {
                            Icon(Icons.Default.Chat, contentDescription = "Comment")
                        }
                        Text("${blog.comments}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)

                        Spacer(modifier = Modifier.width(12.dp))

                        IconButton(onClick = { onLikeClick(blog.blogID) }) {
                            Icon(Icons.Default.ThumbUp, contentDescription = "Like")
                        }
                        Text("${blog.likes}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

// Adding a comment Function (design improved, same logic)
@Composable
fun AddCommentBottomSheet(
    blogID: String,
    loginViewModel: LoginViewModel,
    blogViewModel: BlogViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val username = loginViewModel.loggedInUsername ?: "User"
    var message by remember { mutableStateOf("") }
    var localMessage by remember { mutableStateOf<String?>(null) }
    val commentMessage by blogViewModel.commentMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text(text = context.getString(R.string.your_comment)) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                if (message.isBlank()) {
                    localMessage = context.getString(R.string.please_enter_comment)
                } else {
                    localMessage = null
                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                    sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                    val currentDate = sdf.format(System.currentTimeMillis())

                    val commentAdded = com.example.growingtogether.model.AddComment(
                        username = username,
                        blogID = blogID,
                        comment = com.example.growingtogether.model.Comment(
                            commentID = "",
                            message = message,
                            author = "",
                            datePosted = currentDate,
                            blogID = ""
                        )
                    )
                    blogViewModel.addComment(commentAdded)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = context.getString(R.string.post), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        localMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        LaunchedEffect(commentMessage) {
            commentMessage?.let {
                if (it.contains("added to blog", ignoreCase = true)) {
                    // Redirect to BlogScreen to refresh
                    navController.navigate("blogs") {
                        popUpTo("blogs") { inclusive = true }
                    }
                }
            }
        }
    }
}

// View Comments Bottom Sheet (design improved, same behaviour)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewCommentsBottomSheet(
    blogID: String,
    loginViewModel: LoginViewModel,
    blogViewModel: BlogViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddComment by remember { mutableStateOf(false) }

    // Translation state
    val translationManager = remember { TranslationManager(context) }
    var translatedComments by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isTranslating by remember { mutableStateOf(false) }
    var translationEnabled by remember { mutableStateOf(false) }

    // Cleanup translation manager
    DisposableEffect(Unit) {
        onDispose {
            translationManager.close()
        }
    }

    LaunchedEffect(blogID) {
        blogViewModel.getBlogComments(blogID)
    }

    val comments by blogViewModel.blogComments.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = context.getString(R.string.comments).replace(":", ""),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { showAddComment = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = context.getString(R.string.add_comment), fontWeight = FontWeight.Bold)
            }

            if (comments.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        if (translationEnabled) {
                            translationEnabled = false
                            translatedComments = emptyMap()
                        } else {
                            isTranslating = true
                            scope.launch {
                                try {
                                    val newTranslations = mutableMapOf<String, String>()
                                    comments.forEach { comment ->
                                        val result = translationManager.translateText(comment.message)
                                        if (result.isSuccess) {
                                            newTranslations[comment.commentID] = result.getOrNull() ?: comment.message
                                        }
                                    }
                                    translatedComments = newTranslations
                                    translationEnabled = true
                                } catch (e: Exception) {
                                    // Handle error
                                } finally {
                                    isTranslating = false
                                }
                            }
                        }
                    },
                    enabled = !isTranslating,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Translate, contentDescription = context.getString(R.string.translate))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTranslating) {
                            context.getString(R.string.translating)
                        } else if (translationEnabled) {
                            context.getString(R.string.show_original)
                        } else {
                            context.getString(R.string.translate)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (comments.isEmpty()) {
            Text(
                text = context.getString(R.string.no_comments_yet),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(comments) { comment ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                comment.author,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (translationEnabled && translatedComments.containsKey(comment.commentID)) {
                                    translatedComments[comment.commentID] ?: comment.message
                                } else {
                                    comment.message
                                },
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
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

                            Text(formattedCommentDate, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("blogs") { popUpTo("blogs") { inclusive = true } } },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = context.getString(R.string.close), fontWeight = FontWeight.Bold)
        }
    }

    if (showAddComment) {
        ModalBottomSheet(onDismissRequest = { showAddComment = false }) {
            AddCommentBottomSheet(
                blogID = blogID,
                blogViewModel = blogViewModel,
                loginViewModel = loginViewModel,
                navController = navController
            )
        }
    }
}
