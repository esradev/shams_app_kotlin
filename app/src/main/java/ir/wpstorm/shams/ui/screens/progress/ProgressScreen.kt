package ir.wpstorm.shams.ui.screens.progress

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.wpstorm.shams.ui.components.EmptyState
import ir.wpstorm.shams.ui.components.GlobalError
import ir.wpstorm.shams.ui.components.GlobalLoading
import ir.wpstorm.shams.viewmodel.CourseProgressWithCategory
import ir.wpstorm.shams.viewmodel.ProgressViewModel
import ir.wpstorm.shams.viewmodel.ProgressViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ir.wpstorm.shams.ui.theme.AppSpacing
import ir.wpstorm.shams.util.toPersianDigits

@Composable
fun ProgressScreen(
    onCategoryClick: (Int) -> Unit,
    onContinueLearning: (categoryId: Int, lessonId: Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as ir.wpstorm.shams.ShamsApplication

    val progressRepository = application.progressRepository
    val categoryRepository = application.categoryRepository

    val progressFactory = ProgressViewModelFactory(progressRepository, categoryRepository)
    val progressViewModel: ProgressViewModel = viewModel(factory = progressFactory)
    val progressUiState by progressViewModel.uiState.collectAsState()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                progressUiState.error != null -> {
                    GlobalError(
                        type = "network",
                        message = progressUiState.error,
                        onRetry = { progressViewModel.retryLoading() }
                    )
                }

                progressUiState.isLoading -> {
                    GlobalLoading(
                        message = "در حال بارگذاری پیشرفت..."
                    )
                }

                progressUiState.courseProgress.isEmpty() -> {
                    EmptyState(
                        message = "شما هنوز هیچ درسی را شروع نکرده‌اید",
                        onRetry = null
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = AppSpacing.xLarge)
                    ) {
                        item {
                            val completedCourses = progressUiState.courseProgress.count {
                                it.progress.totalLessons > 0 &&
                                    it.progress.completedLessons >= it.progress.totalLessons
                            }
                            val activeCourses = progressUiState.courseProgress.size - completedCourses
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = AppSpacing.page,
                                        vertical = AppSpacing.large
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = MaterialTheme.shapes.extraLarge
                            ) {
                                Column(
                                    modifier = Modifier.padding(AppSpacing.xLarge),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                                ) {
                                    Text(
                                        text = "مسیر یادگیری شما",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(
                                        text = "ادامه دهید؛ هر جلسه گامی در مسیر دانش است",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "$activeCourses دوره در حال یادگیری • $completedCourses دوره تکمیل‌شده"
                                            .toPersianDigits(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        items(progressUiState.courseProgress) { progressItem ->
                            ProgressCard(
                                progressItem = progressItem,
                                onClick = { onCategoryClick(progressItem.progress.categoryId) },
                                onContinueLearning = {
                                    val isComplete = progressItem.progress.totalLessons > 0 &&
                                        progressItem.progress.completedLessons >=
                                        progressItem.progress.totalLessons
                                    if (isComplete) {
                                        onCategoryClick(progressItem.progress.categoryId)
                                    } else {
                                        val lessonId = progressItem.nextUncompletedLessonId
                                            ?: progressItem.progress.lastLessonId
                                        onContinueLearning(progressItem.progress.categoryId, lessonId)
                                    }
                                },
                                modifier = Modifier.padding(horizontal = AppSpacing.page, vertical = AppSpacing.xSmall)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(
    progressItem: CourseProgressWithCategory,
    onClick: () -> Unit,
    onContinueLearning: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isComplete = progressItem.progress.totalLessons > 0 &&
        progressItem.progress.completedLessons >= progressItem.progress.totalLessons
    val progressValue = (progressItem.progressPercentage.coerceIn(0, 100)) / 100f
    val completedLessons = progressItem.progress.completedLessons.coerceIn(
        0,
        progressItem.progress.totalLessons.coerceAtLeast(0)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = progressItem.categoryName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.weight(1f)
                )
                if (isComplete) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "دوره تکمیل شده",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xSmall))

            // Progress stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isComplete) "تکمیل‌شده" else "${progressItem.progressPercentage}٪".toPersianDigits(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "$completedLessons از ${progressItem.progress.totalLessons} درس".toPersianDigits(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Last accessed info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Continue button
                Row(
                    modifier = Modifier
                        .clickable { onContinueLearning() }
                        .background(
                            color = if (isComplete) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            shape = MaterialTheme.shapes.small
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isComplete) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = if (isComplete) "مرور دوره" else "ادامه",
                        modifier = Modifier.size(18.dp),
                        tint = if (isComplete) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isComplete) "مرور دوره" else "ادامه یادگیری",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (isComplete) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = formatDate(progressItem.progress.lastAccessedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Left
                )
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val minutes = diff / (1000 * 60)
    val hours = diff / (1000 * 60 * 60)
    val days = diff / (1000 * 60 * 60 * 24)

    return when {
        minutes < 1 -> "الان"
        minutes < 60 -> "$minutes دقیقه پیش".toPersianDigits()
        hours < 24 -> "$hours ساعت پیش".toPersianDigits()
        days < 7 -> "$days روز پیش".toPersianDigits()
        else -> {
            val formatter = SimpleDateFormat("yyyy/MM/dd", Locale("fa", "IR"))
            formatter.format(Date(timestamp))
        }
    }
}
