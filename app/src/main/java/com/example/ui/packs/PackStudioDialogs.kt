package com.example.ui.packs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.ui.components.AvailableCategoryIcons
import com.example.ui.theme.JawabBaaziTokens
import com.example.ui.theme.tabular

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, iconKey: String) -> Unit
) {
    val palette = JawabBaaziTokens.palette
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("auto_awesome") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = { Text("Create Custom Group", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Group Name") },
                    placeholder = { Text("e.g. Sharma Family Inside Jokes") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_group_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(120) },
                    label = { Text("Description") },
                    placeholder = { Text("Short theme summary") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "ICON BADGE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvailableCategoryIcons.forEach { (key, vector) ->
                        val selected = selectedIcon == key
                        Surface(
                            onClick = { selectedIcon = key },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) palette.goldContainer else palette.elevatedSurface,
                            border = BorderStroke(1.dp, if (selected) palette.gold else palette.cardBorder)
                        ) {
                            Icon(
                                imageVector = vector,
                                contentDescription = key,
                                tint = if (selected) palette.gold else palette.textSecondary,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onCreate(name, description, selectedIcon)
                    }
                },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = palette.onGold
                ),
                modifier = Modifier.testTag("confirm_create_group_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}

@Composable
fun QuestionEditorDialog(
    initial: QuestionWithAnswers?,
    onDismiss: () -> Unit,
    onSave: (
        questionId: Long,
        type: QuestionType,
        language: AppLanguage,
        promptText: String,
        directAnswer: String,
        basePoints: Int,
        answers: List<Triple<String, Int, String>>
    ) -> Unit
) {
    val palette = JawabBaaziTokens.palette
    var type by remember { mutableStateOf(initial?.question?.type ?: QuestionType.SURVEY) }
    var language by remember { mutableStateOf(initial?.question?.language ?: AppLanguage.HINGLISH) }
    var promptText by remember { mutableStateOf(initial?.question?.promptText ?: "") }
    var directAnswer by remember { mutableStateOf(initial?.question?.directAnswer ?: "") }
    var basePointsText by remember { mutableStateOf((initial?.question?.basePoints ?: 100).toString()) }

    val answerRows = remember {
        mutableStateListOf<Triple<String, String, String>>().apply {
            if (initial != null && initial.sortedAnswers.isNotEmpty()) {
                initial.sortedAnswers.forEach { add(Triple(it.answerText, it.points.toString(), it.synonymHints)) }
            } else {
                add(Triple("", "35", ""))
                add(Triple("", "25", ""))
                add(Triple("", "18", ""))
                add(Triple("", "13", ""))
                add(Triple("", "9", ""))
            }
        }
    }

    val validRankedAnswers = answerRows.mapNotNull { (text, pts, hints) ->
        val clean = text.trim()
        if (clean.isEmpty()) null else Triple(clean, pts.toIntOrNull()?.coerceIn(1, 500) ?: 15, hints.trim())
    }
    val totalSurveyPoints = validRankedAnswers.sumOf { it.second }
    val canSave = promptText.trim().isNotEmpty() && (
        (type == QuestionType.DIRECT_QA && directAnswer.trim().isNotEmpty()) ||
            (type != QuestionType.DIRECT_QA && validRankedAnswers.size >= 3)
        )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Text(
                text = if (initial == null) "Add Question" else "Edit Question",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("FORMAT", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuestionType.entries.forEach { qt ->
                        FilterChip(
                            selected = type == qt,
                            onClick = { type = qt },
                            label = { Text(qt.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldContainer,
                                selectedLabelColor = palette.gold
                            )
                        )
                    }
                }

                Text("LANGUAGE", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.stageCyanContainer,
                                selectedLabelColor = palette.stageCyan
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    label = { Text("Question Prompt") },
                    placeholder = { Text("100 Indians se poocha: ...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_prompt_input")
                )

                if (type == QuestionType.DIRECT_QA) {
                    OutlinedTextField(
                        value = directAnswer,
                        onValueChange = { directAnswer = it },
                        label = { Text("Official Answer (Host Verified)") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_direct_answer_input")
                    )
                    OutlinedTextField(
                        value = basePointsText,
                        onValueChange = { basePointsText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Base Points") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (type == QuestionType.SURVEY) {
                                "ANSWERS (TOTAL: $totalSurveyPoints PTS)"
                            } else {
                                "RANKED OPTIONS (TOP 3 FIRST)"
                            },
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = palette.gold
                        )
                        if (answerRows.size < 7) {
                            TextButton(onClick = { answerRows.add(Triple("", "10", "")) }) {
                                Icon(Icons.Rounded.Add, null, Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Row")
                            }
                        }
                    }

                    answerRows.forEachIndexed { idx, triple ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = triple.first,
                                    onValueChange = { newText ->
                                        answerRows[idx] = Triple(newText, triple.second, triple.third)
                                    },
                                    label = { Text("#${idx + 1} Answer") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("editor_answer_text_$idx")
                                )
                                OutlinedTextField(
                                    value = triple.second,
                                    onValueChange = { newPts ->
                                        answerRows[idx] = Triple(
                                            triple.first,
                                            newPts.filter { it.isDigit() }.take(3),
                                            triple.third
                                        )
                                    },
                                    label = { Text("Pts") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.width(68.dp)
                                )
                                if (answerRows.size > 3) {
                                    IconButton(
                                        onClick = { answerRows.removeAt(idx) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove answer row",
                                            tint = palette.crimson,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = triple.third,
                                onValueChange = { newHint ->
                                    answerRows[idx] = Triple(triple.first, triple.second, newHint)
                                },
                                label = { Text("Host Synonym Hints (optional)") },
                                placeholder = { Text("e.g. Tea / Bed Tea / Morning Chai") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial?.question?.id ?: 0L,
                        type,
                        language,
                        promptText,
                        directAnswer,
                        basePointsText.toIntOrNull()?.coerceIn(10, 500) ?: 100,
                        if (type == QuestionType.DIRECT_QA) emptyList() else validRankedAnswers
                    )
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = palette.onGold
                ),
                modifier = Modifier.testTag("confirm_save_question_button")
            ) {
                Text("Save Question")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}

@Composable
fun ExportJsonDialog(
    groupName: String,
    jsonContent: String,
    onCopy: () -> Unit,
    onSaveFile: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = { Text("Export \"$groupName\"", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Share this offline JSON pack with friends or save it to your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.stageBg,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    Text(
                        text = jsonContent,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopy,
                        border = BorderStroke(1.dp, palette.stageCyan),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = palette.stageCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy", color = palette.stageCyan)
                    }
                    Button(
                        onClick = onSaveFile,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.gold,
                            contentColor = palette.onGold
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save JSON")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = palette.textSecondary)
            }
        }
    )
}

@Composable
fun ImportJsonDialog(
    onPickJsonFile: () -> Unit,
    onImportRawJson: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = JawabBaaziTokens.palette
    var pastedJson by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = { Text("Import Question Pack (JSON)", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onPickJsonFile,
                    border = BorderStroke(1.dp, palette.stageCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.FileUpload, null, tint = palette.stageCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose .json File from Device", color = palette.stageCyan)
                }
                Text(
                    text = "Or paste JawabBaazi pack JSON directly below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = pastedJson,
                    onValueChange = { pastedJson = it },
                    placeholder = { Text("{\"groupName\": \"Family Quiz\", \"questions\": [...]}") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_json_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImportRawJson(pastedJson) },
                enabled = pastedJson.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = palette.onGold
                ),
                modifier = Modifier.testTag("confirm_import_json_button")
            ) {
                Text("Import Pack")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.textSecondary)
            }
        }
    )
}
