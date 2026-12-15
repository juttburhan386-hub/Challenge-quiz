package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Difficulty
import com.example.model.Quiz
import com.example.model.QuizCategories
import com.example.model.QuizCategoryMeta
import com.example.model.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.QuizCard
import com.example.ui.components.RoyalCard
import com.example.ui.components.RoyalCosmicBackground
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.RoyalCardBorder

@Composable
fun CategoriesScreen(
    allQuizzes: List<Quiz>,
    filteredQuizzes: List<Quiz>,
    searchQuery: String,
    selectedDifficulty: Difficulty?,
    selectedSort: SortOption,
    initialCategory: String? = null,
    onConsumeInitialCategory: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onSearchQueryChange: (String) -> Unit,
    onToggleDifficulty: (Difficulty?) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onStartQuiz: (Quiz) -> Unit
) {
    var activeCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialCategory) {
        if (!initialCategory.isNullOrBlank()) {
            activeCategoryName = initialCategory
            onConsumeInitialCategory()
        }
    }

    RoyalCosmicBackground {
        if (activeCategoryName != null) {
            BackHandler { activeCategoryName = null }
            val categoryMeta = QuizCategories.metaFor(activeCategoryName!!)
            val categoryQuizzes = filteredQuizzes.filter {
                it.category.equals(activeCategoryName, ignoreCase = true)
            }

            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(categoryMeta.accentColor, categoryMeta.secondaryColor)
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { activeCategoryName = null },
                            modifier = Modifier.testTag("category_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to categories",
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = categoryMeta.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = categoryMeta.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = categoryMeta.icon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                FilterBarSection(
                    searchQuery = searchQuery,
                    selectedDifficulty = selectedDifficulty,
                    selectedSort = selectedSort,
                    onSearchQueryChange = onSearchQueryChange,
                    onToggleDifficulty = onToggleDifficulty,
                    onSelectSort = onSelectSort
                )

                if (categoryQuizzes.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matching quizzes",
                        subtitle = "Adjust difficulty filters or try another keyword."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(categoryQuizzes, key = { it.id }) { quiz ->
                            QuizCard(quiz = quiz, startLabel = "Start Quiz", onStartQuiz = onStartQuiz)
                        }
                    }
                }
            }
            return@RoyalCosmicBackground
        }

        if (onBack != null) {
            BackHandler { onBack() }
        }

        val matchingCategories = QuizCategories.ALL.filter { meta ->
            searchQuery.isBlank() ||
                meta.name.contains(searchQuery, ignoreCase = true) ||
                meta.description.contains(searchQuery, ignoreCase = true)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar matching Mockup Screen 3: [<-] Categories [Search]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("categories_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }

                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = {
                        searchExpanded = !searchExpanded
                        if (!searchExpanded && searchQuery.isNotBlank()) onSearchQueryChange("")
                    },
                    modifier = Modifier.testTag("categories_toggle_search")
                ) {
                    Icon(
                        imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search categories",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            AnimatedVisibility(visible = searchExpanded || searchQuery.isNotBlank()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search 15 categories or quizzes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandSecondary,
                        unfocusedBorderColor = RoyalCardBorder.copy(alpha = 0.7f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("category_search_input")
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("categories_list")
            ) {
                items(matchingCategories, key = { it.name }) { meta ->
                    val count = allQuizzes.count { it.published && it.category.equals(meta.name, ignoreCase = true) }
                    CategoryListRow(
                        meta = meta,
                        quizCount = count,
                        onClick = { activeCategoryName = meta.name }
                    )
                }

                if (searchQuery.isNotBlank() && filteredQuizzes.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Matching Quizzes (${filteredQuizzes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(filteredQuizzes.take(8), key = { "match_${it.id}" }) { quiz ->
                        QuizCard(quiz = quiz, startLabel = "Start Quiz", onStartQuiz = onStartQuiz)
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun CategoryListRow(
    meta: QuizCategoryMeta,
    quizCount: Int,
    onClick: () -> Unit
) {
    RoyalCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_card_${meta.name.lowercase().replace(" ", "_")}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(meta.accentColor, meta.secondaryColor)))
            ) {
                Icon(
                    imageVector = meta.icon,
                    contentDescription = meta.name,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meta.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = meta.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "$quizCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FilterBarSection(
    searchQuery: String,
    selectedDifficulty: Difficulty?,
    selectedSort: SortOption,
    onSearchQueryChange: (String) -> Unit,
    onToggleDifficulty: (Difficulty?) -> Unit,
    onSelectSort: (SortOption) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search within category...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { onToggleDifficulty(null) },
                    label = { Text("All Levels") }
                )
            }
            items(Difficulty.entries) { diff ->
                FilterChip(
                    selected = selectedDifficulty == diff,
                    onClick = { onToggleDifficulty(diff) },
                    label = { Text(diff.label) }
                )
            }
            items(SortOption.entries) { sort ->
                FilterChip(
                    selected = selectedSort == sort,
                    onClick = { onSelectSort(sort) },
                    label = { Text(sort.label) }
                )
            }
        }
    }
}
