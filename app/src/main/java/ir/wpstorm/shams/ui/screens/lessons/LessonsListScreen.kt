package ir.wpstorm.shams.ui.screens.lessons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.wpstorm.shams.ui.components.GlobalError
import ir.wpstorm.shams.ui.components.GlobalLoading
import ir.wpstorm.shams.ui.components.LessonCard
import ir.wpstorm.shams.viewmodel.CategoryViewModel
import ir.wpstorm.shams.viewmodel.CategoryViewModelFactory
import ir.wpstorm.shams.viewmodel.LessonsListViewModel
import ir.wpstorm.shams.viewmodel.LessonsListViewModelFactory
import ir.wpstorm.shams.ui.theme.AppSpacing
import ir.wpstorm.shams.util.toPersianDigits
import java.io.File

@Composable
fun LessonsListScreen(
    categoryId: Int,
    onLessonClick: (Int) -> Unit,
    onBack: () -> Unit,
    onNavigateToCourses: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as ir.wpstorm.shams.ShamsApplication

    // Lessons ViewModel
    val lessonRepository = application.lessonRepository
    val lessonFactory = LessonsListViewModelFactory(lessonRepository)
    val lessonViewModel: LessonsListViewModel = viewModel(factory = lessonFactory)
    val lessonUiState by lessonViewModel.uiState.collectAsState()

    // Category ViewModel
    val categoryRepository = application.categoryRepository
    val categoryFactory = CategoryViewModelFactory(categoryRepository)
    val categoryViewModel: CategoryViewModel = viewModel(factory = categoryFactory)
    val categoryUiState by categoryViewModel.uiState.collectAsState()

    // Progress Repository
    val progressRepository = application.progressRepository
    val completedLessons by progressRepository.getCompletedLessonsByCategory(categoryId).collectAsState(initial = emptyList())
    val downloadedAudios by application.downloadedAudioRepository
        .getAllDownloadedAudios()
        .collectAsState(initial = emptyList())
    val downloadedLessonIds = remember(downloadedAudios) {
        downloadedAudios
            .filter { File(it.filePath).exists() }
            .mapTo(mutableSetOf()) { it.lessonId }
    }

    // Expandable description state
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    // Filter state
    var showFilterDialog by remember { mutableStateOf(false) }

    // Posts per page selector state
    var showPostsPerPageDropdown by remember { mutableStateOf(false) }

    // Pagination state
    val listState = rememberLazyListState()


    // Get the current category
    val currentCategory = categoryUiState.categories.find { it.id == categoryId }

    // Validate categoryId
    if (categoryId <= 0) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                GlobalError(
                    type = "general",
                    message = "شناسه دسته‌بندی نامعتبر است",
                    onRetry = { onBack() }
                )
            }
        }
        return
    }

    LaunchedEffect(categoryId) {
        lessonViewModel.loadLessonsForCategory(categoryId, 1)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                lessonUiState.error != null -> {
                    GlobalError(
                        type = "network",
                        message = lessonUiState.error,
                        onRetry = { lessonViewModel.retryLoading() }
                    )
                }

                lessonUiState.isLoading -> {
                    GlobalLoading(
                        message = "در حال بارگذاری درس‌ها..."
                    )
                }

                else -> {
                    // Main content with sticky bottom pagination
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Main scrollable content
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            state = listState
                        ) {
                        // Category header section
                        item {
                            Column(
                                modifier = Modifier.padding(horizontal = AppSpacing.page, vertical = AppSpacing.large)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = AppSpacing.small),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    TextButton(onClick = onNavigateToCourses) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(AppSpacing.xSmall))
                                        Text(text = "بازگشت به همه دوره‌ها")
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.extraLarge,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(AppSpacing.large),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                                    ) {
                                        Text(
                                            text = "دوره آموزشی",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = currentCategory?.name ?: "نام درس",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "آیت الله سید محمدرضا حسینی آملی (حفظه الله)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Right,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${currentCategory?.count ?: 0} جلسه".toPersianDigits(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier
                                                    .background(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        shape = MaterialTheme.shapes.small
                                                    )
                                                    .padding(
                                                        horizontal = AppSpacing.small,
                                                        vertical = AppSpacing.xSmall
                                                    )
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                if (currentCategory?.description?.isNotEmpty() == true) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isDescriptionExpanded = !isDescriptionExpanded
                                            },
                                        shape = MaterialTheme.shapes.large,
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(AppSpacing.medium),
                                            verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (isDescriptionExpanded) {
                                                        Icons.Default.KeyboardArrowUp
                                                    } else {
                                                        Icons.Default.KeyboardArrowDown
                                                    },
                                                    contentDescription = if (isDescriptionExpanded) "بستن" else "باز کردن",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                Text(
                                                    text = "درباره این دوره",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Right
                                                )
                                            }

                                            if (isDescriptionExpanded) {
                                                Text(
                                                    text = currentCategory.description
                                                        .replace(Regex("<[^>]+>"), "")
                                                        .trim(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(24.dp))
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(AppSpacing.medium),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "جلسات دوره",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${lessonUiState.totalPosts} جلسه".toPersianDigits(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier
                                                    .background(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        shape = MaterialTheme.shapes.small
                                                    )
                                                    .padding(
                                                        horizontal = AppSpacing.small,
                                                        vertical = AppSpacing.xSmall
                                                    )
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                                            ) {
                                                Text(
                                                    text = "ترتیب نمایش",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                OutlinedButton(
                                                    onClick = { showFilterDialog = true },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    contentPadding = PaddingValues(
                                                        horizontal = AppSpacing.small,
                                                        vertical = AppSpacing.small
                                                    )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.FilterList,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(AppSpacing.xSmall))
                                                    Text(
                                                        text = if (lessonUiState.order == "desc") "جدیدترین" else "قدیمی‌ترین",
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                                            ) {
                                                Text(
                                                    text = "تعداد در هر صفحه",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Box {
                                                    OutlinedButton(
                                                        onClick = { showPostsPerPageDropdown = true },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        contentPadding = PaddingValues(
                                                            horizontal = AppSpacing.small,
                                                            vertical = AppSpacing.small
                                                        )
                                                    ) {
                                                        Text(
                                                            text = "${lessonUiState.postsPerPage} درس".toPersianDigits(),
                                                            maxLines = 1
                                                        )
                                                        Spacer(modifier = Modifier.width(AppSpacing.xSmall))
                                                        Icon(
                                                            imageVector = Icons.Default.ArrowDropDown,
                                                            contentDescription = "انتخاب تعداد در هر صفحه",
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }

                                                    DropdownMenu(
                                                        expanded = showPostsPerPageDropdown,
                                                        onDismissRequest = { showPostsPerPageDropdown = false }
                                                    ) {
                                                        listOf(10, 20, 30, 40, 50, 75, 100).forEach { count ->
                                                            DropdownMenuItem(
                                                                text = {
                                                                    Text(
                                                                        text = "$count درس در هر صفحه".toPersianDigits(),
                                                                        style = MaterialTheme.typography.bodyMedium
                                                                    )
                                                                },
                                                                onClick = {
                                                                    lessonViewModel.changePostsPerPage(count)
                                                                    showPostsPerPageDropdown = false
                                                                }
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

                        // Lessons list
                        if (lessonUiState.lessons.isNotEmpty()) {
                            itemsIndexed(lessonUiState.lessons) { index, lesson ->
                                val isCompleted = completedLessons.any { it.lessonId == lesson.id }
                                LessonCard(
                                    lesson = lesson,
                                    lessonNumber = (lessonUiState.currentPage - 1) *
                                        lessonUiState.postsPerPage + index + 1,
                                    onClick = { onLessonClick(lesson.id) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    isCompleted = isCompleted,
                                    isDownloaded = lesson.id in downloadedLessonIds
                                )
                            }
                        } else {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "هیچ درسی در این دسته یافت نشد",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Bottom spacing for sticky pagination
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    // Minimal eye-catching pagination
                    if (lessonUiState.lessons.isNotEmpty() && lessonUiState.totalPages > 1) {
                        val canGoBack = lessonUiState.currentPage > 1
                        val canGoForward = lessonUiState.currentPage < lessonUiState.totalPages

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Previous button
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = if (canGoBack) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        },
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .clickable(enabled = canGoBack) { lessonViewModel.goToPreviousPage() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "صفحه قبل",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (canGoBack) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    }
                                )
                            }

                            // Page info with badge style
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${lessonUiState.currentPage}".toPersianDigits(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "/",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = "${lessonUiState.totalPages}".toPersianDigits(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Next button
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = if (canGoForward) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        },
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .clickable(enabled = canGoForward) { lessonViewModel.goToNextPage() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "صفحه بعد",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (canGoForward) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Filter Dialog
        if (showFilterDialog) {
            Dialog(onDismissRequest = { showFilterDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "ترتیب نمایش جلسات",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "جلسات را بر اساس تاریخ مرتب کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.medium))

                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                            val newestSelected =
                                lessonUiState.orderBy == "date" && lessonUiState.order == "desc"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .background(
                                        if (newestSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    )
                                    .selectable(
                                        selected = newestSelected,
                                        onClick = {
                                            lessonViewModel.changeOrder("date", "desc")
                                            showFilterDialog = false
                                        },
                                        role = Role.RadioButton
                                    )
                                    .padding(AppSpacing.small),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "جدیدترین",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (newestSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textAlign = TextAlign.Right
                                    )
                                    Text(
                                        text = "از جدیدترین به قدیمی‌ترین",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Right
                                    )
                                }
                                RadioButton(
                                    selected = newestSelected,
                                    onClick = null
                                )
                            }

                            val oldestSelected =
                                lessonUiState.orderBy == "date" && lessonUiState.order == "asc"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.large)
                                    .background(
                                        if (oldestSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    )
                                    .selectable(
                                        selected = oldestSelected,
                                        onClick = {
                                            lessonViewModel.changeOrder("date", "asc")
                                            showFilterDialog = false
                                        },
                                        role = Role.RadioButton
                                    )
                                    .padding(AppSpacing.small),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "قدیمی‌ترین",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (oldestSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textAlign = TextAlign.Right
                                    )
                                    Text(
                                        text = "از قدیمی‌ترین به جدیدترین",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Right
                                    )
                                }
                                RadioButton(
                                    selected = oldestSelected,
                                    onClick = null
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showFilterDialog = false }
                            ) {
                                Text(
                                    text = "انصراف",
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
