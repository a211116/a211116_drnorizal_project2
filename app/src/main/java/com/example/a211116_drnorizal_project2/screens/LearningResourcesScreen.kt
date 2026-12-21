
package com.example.a211116_drnorizal_project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LearningResource(
    val title: String,
    val author: String,
    val year: String
)

private suspend fun searchOpenLibrary(
    query: String
): List<LearningResource> = withContext(Dispatchers.IO) {

    val encodedQuery = URLEncoder.encode(query, "UTF-8")

    val url = URL(
        "https://openlibrary.org/search.json" +
                "?q=$encodedQuery&limit=20" +
                "&fields=title,author_name,first_publish_year"
    )

    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        val response = connection.inputStream
            .bufferedReader()
            .use { it.readText() }

        val json = JSONObject(response)
        val documents = json.getJSONArray("docs")

        val results = mutableListOf<LearningResource>()

        for (i in 0 until documents.length()) {
            val book = documents.getJSONObject(i)

            val title = book.optString("title", "Unknown Title")

            val authors = book.optJSONArray("author_name")
            val author = if (authors != null && authors.length() > 0) {
                authors.optString(0, "Unknown Author")
            } else {
                "Unknown Author"
            }

            val year = book.optInt("first_publish_year", 0)
                .let { if (it > 0) it.toString() else "Not available" }

            results.add(
                LearningResource(
                    title = title,
                    author = author,
                    year = year
                )
            )
        }

        results

    } finally {
        connection.disconnect()
    }
}

@Composable
fun LearningResourcesScreen(
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("computer science") }
    var resources by remember { mutableStateOf<List<LearningResource>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedResource by remember {
        mutableStateOf<LearningResource?>(null)
    }

    val scope = rememberCoroutineScope()

    fun loadResources() {
        if (query.isBlank()) {
            errorMessage = "Please enter a search keyword."
            return
        }

        scope.launch {
            isLoading = true
            errorMessage = null

            try {
                resources = searchOpenLibrary(query)

                if (resources.isEmpty()) {
                    errorMessage = "No books found. Try another keyword."
                }
            } catch (e: Exception) {
                errorMessage = "Unable to load books. Please check your internet connection."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadResources()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Learning Resources",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Discover real books and study materials.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search learning materials") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { loadResources() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Search Books")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Books from Open Library (${resources.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(resources) { resource ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "OPEN LIBRARY",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = resource.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("Author: ${resource.author}")
                        Text("First published: ${resource.year}")

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                selectedResource = resource
                            }
                        ) {
                            Text("View Details")
                        }
                    }
                }
            }
        }

        Text(
            text = "Powered by Open Library Search API",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }

    selectedResource?.let { resource ->
        AlertDialog(
            onDismissRequest = {
                selectedResource = null
            },
            title = {
                Text(resource.title)
            },
            text = {
                Text(
                    "Author: ${resource.author}\n\n" +
                            "First published: ${resource.year}\n\n" +
                            "Source: Open Library"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedResource = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}
