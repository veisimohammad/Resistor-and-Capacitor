package com.example.feature.education

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningTopic
import com.example.domain.tables.CapacitorReference
import com.example.domain.tables.Eia96Table
import com.example.ui.components.LtrText
import com.example.ui.components.SectionCard
import com.example.ui.theme.EngineeringMonoMedium
import com.example.ui.theme.EngineeringMonoSmall
import com.example.ui.theme.LocalAppLanguage

@Composable
fun EducationScreen(
    onTryExample: (code: String, isResistor: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    var selectedCategory by remember { mutableStateOf<LearningCategory?>(null) }
    var showEiaTable by remember { mutableStateOf(false) }

    val topics = remember(selectedCategory) {
        if (selectedCategory == null) {
            CapacitorReference.learningTopics
        } else {
            CapacitorReference.learningTopics.filter { it.category == selectedCategory }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.learn_banner_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = stringResource(R.string.learn_banner_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(if (lang.isRtl) "همه" else "All") }
                        )
                    }
                    items(LearningCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label.get(lang)) }
                        )
                    }
                }
            }

            items(topics, key = { it.id }) { topic ->
                LearningTopicCard(
                    topic = topic,
                    onTryExample = onTryExample
                )
            }

            // Expandable Complete EIA-96 Reference Table
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang.isRtl) "جدول کامل مرجع EIA-96 (۰۱ تا ۹۶)" else "Complete EIA-96 Lookup Table (01–96)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (lang.isRtl) "استاندارد IEC 60063 سری E96 با ضریب‌های حرفی" else "IEC 60063 E96 1% significant digits & multipliers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { showEiaTable = !showEiaTable }) {
                            Text(if (showEiaTable) (if (lang.isRtl) "بستن" else "Hide") else (if (lang.isRtl) "نمایش" else "Show"))
                            Icon(
                                imageVector = if (showEiaTable) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null
                            )
                        }
                    }

                    AnimatedVisibility(visible = showEiaTable) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider()
                            // Multipliers summary
                            Text(
                                text = if (lang.isRtl) "ضریب‌های حرفی:" else "Multiplier Letters:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Eia96Table.multiplierDisplayList.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { (letter, desc) ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.small,
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                LtrText(letter, EngineeringMonoMedium.copy(fontWeight = FontWeight.Bold), MaterialTheme.colorScheme.primary)
                                                LtrText(desc, EngineeringMonoSmall)
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            HorizontalDivider()
                            // 96 Base Codes grid (4 per row)
                            Eia96Table.baseValues.entries.toList().chunked(4).forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chunk.forEach { (code, value) ->
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.extraSmall,
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                LtrText(code, EngineeringMonoSmall.copy(fontWeight = FontWeight.Bold), MaterialTheme.colorScheme.primary)
                                                LtrText("$value", EngineeringMonoSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LearningTopicCard(
    topic: LearningTopic,
    onTryExample: (String, Boolean) -> Unit
) {
    val lang = LocalAppLanguage.current
    SectionCard {
        Text(
            text = topic.category.label.get(lang),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = topic.title.get(lang),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = topic.summary.get(lang),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        topic.formula?.let { formula ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                LtrText(
                    text = formula,
                    style = EngineeringMonoMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            topic.keyPoints.forEach { point ->
                Text(
                    text = "• ${point.get(lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        topic.exampleCode?.let { code ->
            TextButton(
                onClick = { onTryExample(code, topic.exampleIsResistor) },
                contentPadding = ButtonDefaults.TextButtonContentPadding
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null
                )
                Text(topic.exampleCaption?.get(lang) ?: stringResource(R.string.action_try_in_decoder))
            }
        }
    }
}
