package github.m1xexsu.sem6_mod6_kotlinmobile.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import coil3.compose.AsyncImage
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import github.m1xexsu.sem6_mod6_kotlinmobile.domain.model.NobelPrize
import github.m1xexsu.sem6_mod6_kotlinmobile.presentation.viewmodel.LaureateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navHostController: NavHostController,
    viewModel: LaureateViewModel,
    item: NobelPrize
) {
    val snackbarHostState = remember { SnackbarHostState() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Детали премии") },
                navigationIcon = {
                    IconButton(onClick = { navHostController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(text = "${item.year} • ${item.category}", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(12.dp))
                Text(text = "Лауреаты:")
                Spacer(Modifier.height(12.dp))
            }
            itemsIndexed(item.laureates, key = { _, laureate -> laureate.id }) { index, laureate ->
                Text(text = "Лауреат ${index + 1}) ${laureate.fullName}", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Вклад: ${laureate.portion}", style = MaterialTheme.typography.bodyLarge)
                AsyncImage(
                    model = laureate.portraitUrl ?: "https://placehold.co/",
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentScale = Crop
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Мотивация: " + (laureate.motivation.ifEmpty { "Не указана" }),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}


