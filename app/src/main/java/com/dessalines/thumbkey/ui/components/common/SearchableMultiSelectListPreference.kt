package com.dessalines.thumbkey.ui.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.ui.components.keyboard.readableOn
import com.dessalines.thumbkey.ui.components.settings.settingsSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SearchableMultiSelectDialog(
    title: String,
    value: Set<T>,
    values: List<T>,
    searchPlaceholder: String,
    emptySearchText: String,
    valueToText: (T) -> AnnotatedString = { AnnotatedString(it.toString()) },
    searchFilter: (value: T, text: String, query: String) -> Boolean = { _, text, query ->
        text.contains(query, ignoreCase = true)
    },
    onDismiss: () -> Unit,
    onConfirm: (Set<T>) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.settingsSurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)

    var dialogValue by rememberSaveable { mutableStateOf(value) }
    var query by rememberSaveable { mutableStateOf("") }
    val pinnedValues = rememberSaveable { values.filter { it in value } }
    val filteredPinnedValues =
        remember(pinnedValues, query) {
            pinnedValues.filter { searchFilter(it, valueToText(it).text, query) }
        }
    val filteredValues =
        remember(values, query) {
            values.filter { searchFilter(it, valueToText(it).text, query) }
        }
    val onToggle: (T, Boolean) -> Unit = { itemValue, checked ->
        dialogValue = if (checked) dialogValue + itemValue else dialogValue - itemValue
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = surface.color,
            contentColor = ink,
            border = surface.border?.let { BorderStroke(1.dp, it) },
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 14.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(18.dp),
                    placeholder = { Text(searchPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                        )
                    },
                    trailingIcon =
                        if (query.isNotEmpty()) {
                            {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = stringResource(R.string.clear_search),
                                    )
                                }
                            }
                        } else {
                            null
                        },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 8.dp),
                ) {
                    if (filteredValues.isEmpty()) {
                        item {
                            Text(
                                text = emptySearchText,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                                color = muted,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                    items(filteredPinnedValues) { itemValue ->
                        SearchableMultiSelectItem(
                            text = valueToText(itemValue),
                            checked = itemValue in dialogValue,
                            ink = ink,
                            onToggle = { onToggle(itemValue, it) },
                        )
                    }
                    if (filteredPinnedValues.isNotEmpty()) {
                        item {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
                        }
                    }
                    items(filteredValues) { itemValue ->
                        SearchableMultiSelectItem(
                            text = valueToText(itemValue),
                            checked = itemValue in dialogValue,
                            ink = ink,
                            onToggle = { onToggle(itemValue, it) },
                        )
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = stringResource(android.R.string.cancel))
                    }
                    TextButton(
                        onClick = {
                            onConfirm(dialogValue)
                            onDismiss()
                        },
                    ) {
                        Text(text = stringResource(android.R.string.ok))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchableMultiSelectItem(
    text: AnnotatedString,
    checked: Boolean,
    ink: Color,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .heightIn(min = 48.dp)
                .toggleable(
                    value = checked,
                    role = Role.Checkbox,
                    onValueChange = onToggle,
                ).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = ink,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
