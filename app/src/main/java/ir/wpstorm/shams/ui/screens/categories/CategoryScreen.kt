package ir.wpstorm.shams.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.wpstorm.shams.ShamsApplication
import ir.wpstorm.shams.ui.components.CourseCard
import ir.wpstorm.shams.ui.components.EmptyState
import ir.wpstorm.shams.ui.components.GlobalError
import ir.wpstorm.shams.ui.components.GlobalLoading
import ir.wpstorm.shams.ui.components.IslamicPattern
import ir.wpstorm.shams.ui.theme.AppSpacing
import ir.wpstorm.shams.util.toPersianDigits
import ir.wpstorm.shams.viewmodel.CategoryViewModel
import ir.wpstorm.shams.viewmodel.CategoryViewModelFactory

@Composable
fun CategoryScreen(
    onCategoryClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as ShamsApplication
    val factory = CategoryViewModelFactory(application.categoryRepository)
    val viewModel: CategoryViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()
    val courseProgress by application.progressRepository
        .getAllCourseProgress()
        .collectAsState(initial = emptyList())
    val progressByCategory = remember(courseProgress) {
        courseProgress.associateBy { it.categoryId }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                uiState.error != null -> {
                    GlobalError(
                        type = "network",
                        message = uiState.error,
                        onRetry = { viewModel.retryLoading() }
                    )
                }

                uiState.isLoading -> {
                    GlobalLoading(message = "در حال آماده‌سازی برنامه")
                }

                uiState.categories.isEmpty() -> {
                    EmptyState(
                        message = "هیچ دوره‌ای یافت نشد",
                        onRetry = { viewModel.retryLoading() }
                    )
                }

                else -> {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = AppSpacing.page,
                            vertical = AppSpacing.large
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                    ) {
                        item {
                            LearningWelcomeCard(
                                courseCount = uiState.categories.size,
                                completedLessons = courseProgress.sumOf { it.completedLessons }
                            )
                        }

                        item {
                            Column(
                                modifier = Modifier.padding(
                                    top = AppSpacing.medium,
                                    bottom = AppSpacing.xSmall
                                )
                            ) {
                                Text(
                                    text = "دوره‌های آموزشی",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "برای دیدن جلسات، یک دوره را انتخاب کنید",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(uiState.categories) { category ->
                            CourseCard(
                                course = category,
                                progress = progressByCategory[category.id],
                                onClick = { onCategoryClick(category.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningWelcomeCard(
    courseCount: Int,
    completedLessons: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = AppSpacing.xSmall)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
        ) {
            IslamicPattern(
                modifier = Modifier.matchParentSize(),
                color = MaterialTheme.colorScheme.onPrimary,
                alpha = 0.13f
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.xLarge),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                Text(
                    text = "السلام علیکم",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "گامی آرام و پیوسته در مسیر یادگیری معارف اسلامی",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )
                Text(
                    text = "دروس آیت‌الله سید محمدرضا حسینی آملی (حفظه‌الله)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.small),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                ) {
                    WelcomeStatistic(
                        value = courseCount.toString().toPersianDigits(),
                        label = "دوره",
                        modifier = Modifier.weight(1f)
                    )
                    WelcomeStatistic(
                        value = completedLessons.toString().toPersianDigits(),
                        label = "درس تکمیل‌شده",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStatistic(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f))
            .padding(horizontal = AppSpacing.medium, vertical = AppSpacing.small),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Right
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
        )
    }
}
