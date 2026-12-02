package com.example.ui.packs

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppLanguage
import com.example.data.local.GroupWithCount
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.ui.components.BroadcastPillBadge
import com.example.ui.components.StageCard
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackStudioScreen(
    viewModel: PackStudioViewModel,
    onNavigateBack: () -> Unit
) {
    val groups by viewModel.groupsWithCounts.collectAsStateWithLifecycle()
    val selectedGroupId by viewModel.selectedGroupId.collectAsStateWithLifecycle()
    val selectedQuestions by viewModel.selectedGroupQuestions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val languageFilter by viewModel.languageFilter.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJson.collectAsStateWithLifecycle()

    val palette = JawabBaaziTokens.palette
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showNewGroupDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showResetHistoryConfirm by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<QuestionWithAnswers?>(null) }
    var showAddQuestionDialog by remember { mutableStateOf(false) }

    val selectedGroup = remember(groups, selectedGroupId) {
        groups.firstOrNull { it.group.id == selectedGroupId }
    }

    // SAF zero-permission JSON Export & Import launchers
    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = exportedJson?.second ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
            }
            viewModel.clearExportedJson()
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                showImportDialog = false
                viewModel.importPackJson(content)
            }
        }
    }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.clearFeedback()
        }
    }

    BackHandler(enabled = selectedGroup != null) {
        viewModel.selectGroup(null)
    }

    Scaffold(
        containerColor = palette.stageBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.stageBg,
                    titleContentColor = palette.textPrimary
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedGroup != null) viewModel.selectGroup(null) else onNavigateBack()
                        },
                        modifier = Modifier.testTag("pack_studio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = selectedGroup?.group?.name ?: "Question Groups & Studio",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (selectedGroup != null) {
                                "Unplayed: ${selectedGroup.unplayedCount} / ${selectedGroup.questionCount}"
                            } else {
                                "${groups.size} offline packs • Non-repeating deck"
                            },
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = palette.textSecondary
                        )
                    }
                },
                actions = {
                    if (selectedGroup != null) {
                        IconButton(
                            onClick = { viewModel.resetGroupHistory(selectedGroup.group) },
                            modifier = Modifier.testTag("reset_group_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset played history for this group",
                                tint = palette.stageCyan
                            )
                        }
                        IconButton(
                            onClick = { viewModel.exportGroup(selectedGroup.group) },
                            modifier = Modifier.testTag("export_group_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = "Export group as JSON",
                                tint = palette.gold
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { showResetHistoryConfirm = true },
                            modifier = Modifier.testTag("reset_all_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset Question History",
                                tint = palette.gold
                            )
                        }
                        IconButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.testTag("import_pack_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileUpload,
                                contentDescription = "Import JSON pack",
                                tint = palette.stageCyan
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedGroup != null) {
                        editingQuestion = null
                        showAddQuestionDialog = true
                    } else {
                        showNewGroupDialog = true
                    }
                },
                containerColor = palette.gold,
                contentColor = palette.onGold,
                modifier = Modifier.testTag(
                    if (selectedGroup != null) "add_question_fab" else "add_group_fab"
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (selectedGroup != null) "Add Question" else "New Category Group"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedGroup == null) {
                val filteredGroups = remember(groups, searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    if (q.isEmpty()) groups
                    else groups.filter {
                        it.group.name.lowercase().contains(q) ||
                            it.group.description.lowercase().contains(q)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            placeholder = { Text("Search category groups...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pack_search_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showNewGroupDialog = true },
                                border = BorderStroke(1.dp, palette.gold),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("new_group_button")
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = palette.gold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Group", color = palette.gold, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { showImportDialog = true },
                                border = BorderStroke(1.dp, palette.stageCyan),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("import_json_button")
                            ) {
                                Icon(Icons.Rounded.FileUpload, null, tint = palette.stageCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Import JSON", color = palette.stageCyan, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { showResetHistoryConfirm = true },
                                border = BorderStroke(1.dp, palette.cardBorder),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("reset_history_cta")
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = palette.textPrimary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    items(filteredGroups, key = { it.group.id }) { gwc ->
                        GroupStudioCard(
                            groupWithCount = gwc,
                            onOpen = { viewModel.selectGroup(gwc.group.id) },
                            onExport = { viewModel.exportGroup(gwc.group) },
                            onDelete = { viewModel.deleteCustomGroup(gwc.group) }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            } else {
                val filteredQuestions = remember(selectedQuestions, searchQuery, languageFilter) {
                    val q = searchQuery.trim().lowercase()
                    selectedQuestions.filter { qwa ->
                        val matchesLang = languageFilter == null || qwa.question.language == languageFilter
                        val matchesQuery = q.isEmpty() ||
                            qwa.question.promptText.lowercase().contains(q) ||
                            qwa.question.directAnswer.lowercase().contains(q) ||
                            qwa.answers.any { it.answerText.lowercase().contains(q) }
                        matchesLang && matchesQuery
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = languageFilter == null,
                                onClick = { viewModel.setLanguageFilter(null) },
                                label = { Text("All (${selectedQuestions.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldContainer,
                                    selectedLabelColor = palette.gold
                                )
                            )
                            AppLanguage.entries.forEach { lang ->
                                val count = selectedQuestions.count { it.question.language == lang }
                                FilterChip(
                                    selected = languageFilter == lang,
                                    onClick = { viewModel.setLanguageFilter(lang) },
                                    label = { Text("${lang.label} ($count)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.stageCyanContainer,
                                        selectedLabelColor = palette.stageCyan
                                    )
                                )
                            }
                        }
                    }

                    if (filteredQuestions.isEmpty()) {
                        item {
                            StageCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "No questions in this view yet. Tap + to create your first custom Survey, Direct Q&A, or Top-3 question.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    } else {
                        items(filteredQuestions, key = { it.question.id }) { qwa ->
                            QuestionStudioCard(
                                qwa = qwa,
                                onEdit = {
                                    editingQuestion = qwa
                                    showAddQuestionDialog = true
                                },
                                onDelete = { viewModel.deleteQuestion(qwa.question.id) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showResetHistoryConfirm) {
        AlertDialog(
            onDismissRequest = { showResetHistoryConfirm = false },
            containerColor = palette.cardSurface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textPrimary,
            title = { Text("Reset Question History?") },
            text = {
                Text(
                    "This marks all questions across every category as unplayed so they enter a fresh non-repeating cycle.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetHistoryConfirm = false
                        viewModel.resetAllHistory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = palette.onGold
                    )
                ) {
                    Text("Reset All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetHistoryConfirm = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    if (showNewGroupDialog) {
        NewGroupDialog(
            onDismiss = { showNewGroupDialog = false },
            onCreate = { name, desc, icon ->
                showNewGroupDialog = false
                viewModel.createGroup(name, desc, icon)
            }
        )
    }

    if (showAddQuestionDialog && selectedGroup != null) {
        QuestionEditorDialog(
            initial = editingQuestion,
            onDismiss = {
                showAddQuestionDialog = false
                editingQuestion = null
            },
            onSave = { qId, type, lang, prompt, directAns, pts, answers ->
                showAddQuestionDialog = false
                editingQuestion = null
                viewModel.saveQuestion(
                    questionId = qId,
                    groupId = selectedGroup.group.id,
                    type = type,
                    language = lang,
                    promptText = prompt,
                    directAnswer = directAns,
                    basePoints = pts,
                    answers = answers
                )
            }
        )
    }

    exportedJson?.let { (name, payload) ->
        ExportJsonDialog(
            groupName = name,
            jsonContent = payload,
            onCopy = {
                clipboard.setText(AnnotatedString(payload))
                viewModel.clearExportedJson()
            },
            onSaveFile = {
                val safeName = name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                saveJsonLauncher.launch("${safeName.ifEmpty { "jawabbaazi_pack" }}.json")
            },
            onDismiss = viewModel::clearExportedJson
        )
    }

    if (showImportDialog) {
        ImportJsonDialog(
            onPickJsonFile = { openJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
            onImportRawJson = { raw ->
                showImportDialog = false
                viewModel.importPackJson(raw)
            },
            onDismiss = { showImportDialog = false }
        )
    }
}

@Composable
private fun GroupStudioCard(
    groupWithCount: GroupWithCount,
    onOpen: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val group = groupWithCount.group

    StageCard(
        onClick = onOpen,
        borderColor = if (group.isCustom) palette.gold.copy(alpha = 0.7f) else palette.cardBorder,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_group_card_${group.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = categoryIconForKey(group.iconKey),
                contentDescription = null,
                tint = if (group.isCustom) palette.gold else palette.stageCyan,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    if (group.isCustom) {
                        BroadcastPillBadge(
                            text = "CUSTOM",
                            containerColor = palette.goldContainer,
                            contentColor = palette.gold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = group.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BroadcastPillBadge(
                        text = "REMAINING UNPLAYED: ${groupWithCount.unplayedCount} / ${groupWithCount.questionCount}",
                        containerColor = if (groupWithCount.unplayedCount > 0) palette.emeraldContainer else palette.goldContainer,
                        contentColor = if (groupWithCount.unplayedCount > 0) palette.emerald else palette.gold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BroadcastPillBadge(
                        text = "${groupWithCount.hinglishCount} HINGLISH",
                        containerColor = palette.stageCyanContainer,
                        contentColor = palette.stageCyan
                    )
                    BroadcastPillBadge(
                        text = "${groupWithCount.englishCount} ENG",
                        containerColor = palette.elevatedSurface,
                        contentColor = palette.textPrimary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onExport, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.FileDownload,
                        contentDescription = "Export ${group.name}",
                        tint = palette.gold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (group.isCustom) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete ${group.name}",
                            tint = palette.crimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionStudioCard(
    qwa: QuestionWithAnswers,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    val q = qwa.question

    StageCard(
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BroadcastPillBadge(
                    text = q.type.label.uppercase(),
                    containerColor = palette.goldContainer,
                    contentColor = palette.gold
                )
                BroadcastPillBadge(
                    text = q.language.label.uppercase(),
                    containerColor = palette.stageCyanContainer,
                    contentColor = palette.stageCyan
                )
                BroadcastPillBadge(
                    text = if (q.timesPlayed == 0) "UNPLAYED" else "PLAYED ${q.timesPlayed}X",
                    containerColor = if (q.timesPlayed == 0) palette.emeraldContainer else palette.elevatedSurface,
                    contentColor = if (q.timesPlayed == 0) palette.emerald else palette.textSecondary
                )
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit question",
                        tint = palette.stageCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete question",
                        tint = palette.crimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = q.promptText,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (q.type == QuestionType.DIRECT_QA) {
            Text(
                text = "Answer: ${q.directAnswer}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.emerald
            )
        } else {
            val preview = qwa.sortedAnswers.take(4).joinToString(" • ") {
                "${it.rank}. ${it.answerText} (${it.points})"
            }
            Text(
                text = preview,
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = palette.textSecondary
            )
        }
    }
}
