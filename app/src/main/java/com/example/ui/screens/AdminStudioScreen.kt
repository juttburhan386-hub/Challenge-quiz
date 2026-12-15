package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz
import com.example.model.QuizCategories
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.AdminEditorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStudioScreen(
    isAdmin: Boolean,
    allQuizzes: List<Quiz>,
    editorState: AdminEditorState,
    onStartNewQuiz: () -> Unit,
    onEditQuiz: (Quiz) -> Unit,
    onUpdateQuizMeta: ((Quiz) -> Quiz) -> Unit,
    onAddQuestion: (QuestionType) -> Unit,
    onUpdateQuestion: (Int, Question) -> Unit,
    onRemoveQuestion: (Int) -> Unit,
    onSaveQuiz: () -> Unit,
    onTogglePublished: (Quiz) -> Unit,
    onToggleFeatured: (Quiz) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    onPublishAnnouncement: (String, String) -> Unit,
    onSeedCatalog: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    if (!isAdmin) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Restricted Area") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { pad ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .padding(24.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(12.dp))
                Text("Admin Access Required", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Only verified administrators can access Quiz Creator Studio and catalog management.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    var isEditorOpen by remember { mutableStateOf(false) }
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }
    var catMenuExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateQuizMeta { it.copy(thumbnailUrl = uri.toString()) }
        }
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditorOpen) "Quiz & Question Editor" else "Admin Studio",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditorOpen) isEditorOpen = false else onBack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isEditorOpen) {
                FloatingActionButton(
                    onClick = {
                        onStartNewQuiz()
                        isEditorOpen = true
                    },
                    modifier = Modifier.testTag("admin_create_quiz_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create new quiz")
                }
            }
        }
    ) { innerPadding ->
        if (isEditorOpen) {
            val quiz = editorState.editingQuiz
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (editorState.statusMessage != null) {
                    item {
                        Surface(
                            color = if (editorState.isError) MaterialTheme.colorScheme.errorContainer else SuccessGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = editorState.statusMessage,
                                color = if (editorState.isError) MaterialTheme.colorScheme.onErrorContainer else SuccessGreen,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    ElevatedCard(shape = MaterialTheme.shapes.large) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Quiz Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = quiz.title,
                                onValueChange = { val t = it; onUpdateQuizMeta { q -> q.copy(title = t) } },
                                label = { Text("Quiz Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = quiz.description,
                                onValueChange = { val d = it; onUpdateQuizMeta { q -> q.copy(description = d) } },
                                label = { Text("Description") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )

                            ExposedDropdownMenuBox(
                                expanded = catMenuExpanded,
                                onExpandedChange = { catMenuExpanded = !catMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    value = quiz.category,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Category") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenuExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = catMenuExpanded,
                                    onDismissRequest = { catMenuExpanded = false }
                                ) {
                                    QuizCategories.ALL.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat.name) },
                                            onClick = {
                                                onUpdateQuizMeta { it.copy(category = cat.name) }
                                                catMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Difficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = quiz.difficultyEnum() == diff,
                                        onClick = { onUpdateQuizMeta { it.copy(difficulty = diff.name) } },
                                        label = { Text(diff.label) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = quiz.durationMinutes.toString(),
                                onValueChange = { raw ->
                                    val mins = raw.filter { it.isDigit() }.toLongOrNull() ?: 5L
                                    onUpdateQuizMeta { it.copy(durationMinutes = mins.coerceIn(1L, 180L)) }
                                },
                                label = { Text("Duration (minutes)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (quiz.thumbnailUrl.isNullOrBlank()) "Pick Thumbnail Image" else "Thumbnail Selected ✓")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Published")
                                Switch(
                                    checked = quiz.published,
                                    onCheckedChange = { pub -> onUpdateQuizMeta { it.copy(published = pub) } }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Featured on Home")
                                Switch(
                                    checked = quiz.featured,
                                    onCheckedChange = { feat -> onUpdateQuizMeta { it.copy(featured = feat) } }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Daily Challenge")
                                Switch(
                                    checked = quiz.dailyChallenge,
                                    onCheckedChange = { dc -> onUpdateQuizMeta { it.copy(dailyChallenge = dc) } }
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Questions (${editorState.questions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onAddQuestion(QuestionType.MCQ) }) {
                                Text("+ MCQ")
                            }
                            OutlinedButton(onClick = { onAddQuestion(QuestionType.TRUE_FALSE) }) {
                                Text("+ T/F")
                            }
                        }
                    }
                }

                itemsIndexed(editorState.questions, key = { idx, q -> "${q.id}_$idx" }) { idx, question ->
                    AdminQuestionEditorCard(
                        index = idx,
                        question = question,
                        canDelete = editorState.questions.size > 1,
                        onUpdate = { onUpdateQuestion(idx, it) },
                        onDelete = { onRemoveQuestion(idx) }
                    )
                }

                item {
                    Button(
                        onClick = onSaveQuiz,
                        enabled = !editorState.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("admin_save_quiz_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (editorState.isSaving) "Saving..." else "Save Quiz & Questions",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (editorState.statusMessage != null) {
                    item {
                        Surface(
                            color = if (editorState.isError) MaterialTheme.colorScheme.errorContainer else SuccessGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = editorState.statusMessage,
                                color = if (editorState.isError) MaterialTheme.colorScheme.onErrorContainer else SuccessGreen,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Cloud Seed & Announcement Card
                item {
                    ElevatedCard(shape = MaterialTheme.shapes.large) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Platform Operations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            OutlinedButton(
                                onClick = onSeedCatalog,
                                enabled = !editorState.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Sync 15 Curated Quizzes to Cloud Firestore")
                            }

                            OutlinedTextField(
                                value = annTitle,
                                onValueChange = { annTitle = it },
                                label = { Text("Announcement Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = annBody,
                                onValueChange = { annBody = it },
                                label = { Text("Announcement Message") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onPublishAnnouncement(annTitle, annBody)
                                    annTitle = ""
                                    annBody = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Broadcast Announcement")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Manage Catalog (${allQuizzes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(allQuizzes, key = { it.id }) { quiz ->
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(quiz.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${quiz.category} • ${quiz.difficultyEnum().label} • ${quiz.questionCount} Qs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            onEditQuiz(quiz)
                                            isEditorOpen = true
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit quiz")
                                    }
                                    if (!quiz.builtIn) {
                                        IconButton(onClick = { onDeleteQuiz(quiz.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete quiz", tint = ErrorRed)
                                        }
                                    }
                                }
                            }

                            if (!quiz.builtIn) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Published", style = MaterialTheme.typography.labelMedium)
                                        Spacer(Modifier.width(6.dp))
                                        Switch(
                                            checked = quiz.published,
                                            onCheckedChange = { onTogglePublished(quiz) }
                                        )
                                    }
                                    IconButton(onClick = { onToggleFeatured(quiz) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Toggle featured",
                                            tint = if (quiz.featured) WarningAmber else MaterialTheme.colorScheme.outline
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
}

@Composable
private fun AdminQuestionEditorCard(
    index: Int,
    question: Question,
    canDelete: Boolean,
    onUpdate: (Question) -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${index + 1} • ${question.typeEnum().label}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete question", tint = ErrorRed)
                    }
                }
            }

            OutlinedTextField(
                value = question.prompt,
                onValueChange = { onUpdate(question.copy(prompt = it)) },
                label = { Text("Question Prompt") },
                modifier = Modifier.fillMaxWidth()
            )

            question.options.forEachIndexed { optIdx, optText ->
                val isCorrect = optIdx.toLong() in question.correctIndices
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isCorrect,
                        onCheckedChange = { checked ->
                            val updatedCorrect = if (question.typeEnum() == QuestionType.MULTI_SELECT) {
                                val set = question.correctIndices.toMutableSet()
                                if (checked) set.add(optIdx.toLong()) else if (set.size > 1) set.remove(optIdx.toLong())
                                set.toList()
                            } else {
                                listOf(optIdx.toLong())
                            }
                            onUpdate(question.copy(correctIndices = updatedCorrect))
                        }
                    )
                    OutlinedTextField(
                        value = optText,
                        onValueChange = { newVal ->
                            val newOpts = question.options.toMutableList()
                            newOpts[optIdx] = newVal
                            onUpdate(question.copy(options = newOpts))
                        },
                        label = { Text("Option ${'A' + optIdx}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCorrect) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct option", tint = SuccessGreen)
                    }
                }
            }

            OutlinedTextField(
                value = question.explanation,
                onValueChange = { onUpdate(question.copy(explanation = it)) },
                label = { Text("Answer Explanation") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
