package com.example.growingtogether.pages

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.growingtogether.R
import com.example.growingtogether.model.Blog
import com.example.growingtogether.viewmodel.AddBlogViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun AddBlogScreen(
    navController: NavController,
    addBlogViewModel: AddBlogViewModel,
    loginViewModel: LoginViewModel
) {
    val context = LocalContext.current

    val username = loginViewModel.loggedInUsername ?: "User"

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var imageFile by remember { mutableStateOf<File?>(null) }
    var localMessage by remember { mutableStateOf<String?>(null) }

    val blogMessage by addBlogViewModel.blogMessage.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(uri)
            val tempFile = File(context.cacheDir, "temp_image.jpg")

            inputStream?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            imageFile = tempFile
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {

            Text(
                text = stringResource(R.string.create_blog_post),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.blog_title)) },
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Multi-line content field
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(stringResource(R.string.blog_message)) },
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp), // fixed multi-line size
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .height(180.dp)
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageFile != null) {
                    AsyncImage(
                        model = imageFile!!.toUri(),
                        contentDescription = "Blog Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = stringResource(R.string.select_image),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    val currentDate = sdf.format(System.currentTimeMillis())

                    localMessage = when {
                        title.isBlank() && content.isBlank() && imageFile == null ->
                            context.getString(R.string.please_enter_all_fields)

                        title.isBlank() ->
                            context.getString(R.string.please_enter_blog_title)

                        content.isBlank() ->
                            context.getString(R.string.please_enter_blog_message)

                        imageFile == null ->
                            context.getString(R.string.please_select_image)

                        else -> {
                            val blog = Blog(
                                blogID = "",
                                blogTitle = title,
                                blogContent = content,
                                blogImage = "",
                                likes = 0,
                                comments = 0,
                                username = username,
                                datePublished = currentDate
                            )
                            addBlogViewModel.addBlog(blog, imageFile!!)
                            null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.5f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.post),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val messageToShow = localMessage ?: blogMessage
            messageToShow?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            LaunchedEffect(blogMessage) {
                if (!blogMessage.isNullOrBlank() &&
                    blogMessage!!.contains("was added successfully", ignoreCase = true)
                ) {
                    navController.navigate("blogs") {
                        popUpTo("add_blogs") { inclusive = true }
                    }
                }
            }
        }
    }
}
