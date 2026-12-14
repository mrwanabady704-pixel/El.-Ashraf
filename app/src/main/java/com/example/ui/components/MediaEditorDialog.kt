package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.MediaType
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage

@Composable
fun MediaEditorDialog(
    initialItem: StopMediaItem,
    language: TourLanguage,
    onDismiss: () -> Unit,
    onSave: (StopMediaItem) -> Unit
) {
    var titleEn by remember { mutableStateOf(initialItem.titleEn) }
    var titleAr by remember { mutableStateOf(initialItem.titleAr) }
    var captionEn by remember { mutableStateOf(initialItem.captionEn) }
    var captionAr by remember { mutableStateOf(initialItem.captionAr) }
    var uri by remember { mutableStateOf(initialItem.uri) }
    var languageCode by remember { mutableStateOf(initialItem.languageCode) }
    var textContent by remember { mutableStateOf(initialItem.textContent) }

    val mediaType = initialItem.resolvedType()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (language == TourLanguage.AR) {
                    "تعديل ${mediaType.labelAr}"
                } else {
                    "Edit ${mediaType.labelEn}"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it.take(160) },
                    label = { Text("Title (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it.take(160) },
                    label = { Text("العنوان (بالعربية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = captionEn,
                    onValueChange = { captionEn = it.take(500) },
                    label = { Text("Caption / Notes (English)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = captionAr,
                    onValueChange = { captionAr = it.take(500) },
                    label = { Text("الوصف (بالعربية)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (language == TourLanguage.AR) "اللغة:" else "Language Track:",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("en" to "EN", "ar" to "AR", "bilingual" to "EN+AR").forEach { (code, label) ->
                        FilterChip(
                            selected = languageCode == code,
                            onClick = { languageCode = code },
                            label = { Text(label) }
                        )
                    }
                }

                if (mediaType != MediaType.LANGUAGE_FILE) {
                    OutlinedTextField(
                        value = uri,
                        onValueChange = { uri = it.take(2000) },
                        label = { Text(if (language == TourLanguage.AR) "رابط أو مسار الملف" else "File URI or HTTPS URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = textContent,
                        onValueChange = { textContent = it.take(30000) },
                        label = { Text(if (language == TourLanguage.AR) "محتوى ملف اللغة / النص" else "Language Input / Transcript Content") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initialItem.copy(
                            titleEn = titleEn.ifBlank { titleAr }.ifBlank { mediaType.labelEn },
                            titleAr = titleAr.ifBlank { titleEn }.ifBlank { mediaType.labelAr },
                            captionEn = captionEn,
                            captionAr = captionAr,
                            uri = uri,
                            languageCode = languageCode,
                            textContent = textContent
                        )
                    )
                },
                modifier = Modifier.testTag("save_media_dialog_button")
            ) {
                Text(if (language == TourLanguage.AR) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == TourLanguage.AR) "إلغاء" else "Cancel")
            }
        }
    )
}
