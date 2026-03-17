package com.example.myapplication.presentation.screen.photo_detail

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myapplication.data.api.DownloadApi
import com.example.myapplication.domain.entity.Photo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailScreen(
    photoId: String,
    navController: NavController
) {
    val context = LocalContext.current
    val photo = Photo(
        id = photoId,
        author = "Picsum Author",
        width = 800,
        height = 600,
        url = "https://picsum.photos/id/$photoId/200/300",
        downloadUrl = "https://picsum.photos/id/$photoId/800/600"
    )

    val downloadLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri ->
        uri?.let { downloadImage(context, photo.downloadUrl, it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Фото") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            AsyncImage(
                model = photo.downloadUrl,
                contentDescription = photo.author,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.height(16.dp))

            Text("Автор: ${photo.author}")
            Text("Размер: ${photo.width}×${photo.height}")

            Spacer(Modifier.height(32.dp))

            Button(onClick = {
                downloadLauncher.launch("${photo.author.replace(" ", "_")}_${photo.id}.jpg")
            }) {
                Text("Скачать фото")
            }
        }
    }
}


private fun downloadImage(context: Context, url: String, uri: Uri) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val retrofit = Retrofit.Builder()
                .baseUrl("https://picsum.photos/")
                .build()

            val response = retrofit.create(DownloadApi::class.java).downloadImage(url.substringAfter("https://picsum.photos/"))

            response.body()?.byteStream()?.use { input ->
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    input.copyTo(output)
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Фото сохранено", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Ошибка скачивания: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

