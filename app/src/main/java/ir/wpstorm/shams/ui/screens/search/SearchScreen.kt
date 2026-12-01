package ir.wpstorm.shams.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.wpstorm.shams.data.db.LessonEntity
import ir.wpstorm.shams.ui.components.EmptyState
import ir.wpstorm.shams.ui.components.GlobalError
import ir.wpstorm.shams.ui.components.GlobalLoading
import ir.wpstorm.shams.ui.components.LessonCard
import ir.wpstorm.shams.ui.theme.AppSpacing
import ir.wpstorm.shams.util.toPersianDigits
import ir.wpstorm.shams.viewmodel.SearchViewModel
import ir.wpstorm.shams.viewmodel.SearchViewModelFactory
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onLessonClick: (Int, String) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as ir.wpstorm.shams.ShamsApplication
    val repository = application.lessonRepository
    val factory = SearchViewModelFactory(repository)
    val viewModel: SearchViewModel = viewModel(factory = factory)

    val uiState by viewModel.uiState.collectAsState()
    val downloadedAudios by application.downloadedAudioRepository
        .getAllDownloadedAudios()
        .collectAsState(initial = emptyList())
    val downloadedLessonIds = remember(downloadedAudios) {
        downloadedAudios
            .filter { File(it.filePath).exists() }
            .mapTo(mutableSetOf()) { it.lessonId }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.page, vertical = AppSpacing.small)
            ) {
                Text(
                    text = "در میان درس‌ها جستجو کنید",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "عنوان درس یا واژه‌ای از محتوای آن را بنویسید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = {
                    Text(
                        "عنوان درس، محتوا یا کلمه کلیدی را جستجو کنید...",
                        textAlign = TextAlign.Right
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "جستجو"
                    )
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "پاک کردن عبارت جستجو"
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.page, vertical = AppSpacing.small),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading -> {
                        GlobalLoading(message = "در حال جستجو...")
                    }

                    uiState.error != null -> {
                        GlobalError(
                            type = "general",
                            message = uiState.error,
                            onRetry = { viewModel.onQueryChange(uiState.query) }
                        )
                    }

                    uiState.query.isBlank() -> {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = AppSpacing.page)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "برای نتیجه بهتر",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Right,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = AppSpacing.small)
                            )

                            val tips = listOf(
                                "عنوان کامل یا بخشی از عنوان درس را وارد کنید",
                                "از واژه‌های کلیدی مرتبط با موضوع استفاده کنید"
                            )

                            tips.forEach { tip ->
                                Text(
                                    text = "ـ $tip",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = AppSpacing.xSmall)
                                )
                            }
                        }
                    }

                    uiState.results.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = AppSpacing.page),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            EmptyState(
                                modifier = Modifier.height(220.dp),
                                message = "نتیجه‌ای برای «${uiState.query}» یافت نشد"
                            )
                            Text(
                                text = "عبارت کوتاه‌تری را امتحان کنید یا جستجو را پاک کنید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            TextButton(onClick = { viewModel.onQueryChange("") }) {
                                Text("پاک کردن جستجو")
                            }
                        }
                    }

                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.page, vertical = AppSpacing.small),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${uiState.results.size} نتیجه".toPersianDigits(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "برای «${uiState.query}»",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(
                                    horizontal = AppSpacing.page,
                                    vertical = AppSpacing.small
                                ),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                            ) {
                                itemsIndexed(uiState.results) { index, result ->
                                    val lessonEntity = LessonEntity(
                                        id = result.id,
                                        title = result.title,
                                        content = result.excerpt ?: "",
                                        audioUrl = null,
                                        categoryId = null
                                    )

                                    LessonCard(
                                        lesson = lessonEntity,
                                        lessonNumber = index + 1,
                                        onClick = { onLessonClick(result.id, uiState.query) },
                                        isDownloaded = result.id in downloadedLessonIds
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

