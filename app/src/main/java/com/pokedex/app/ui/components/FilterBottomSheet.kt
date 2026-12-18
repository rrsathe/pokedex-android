package com.pokedex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.domain.model.FilterState
import com.pokedex.app.domain.model.HeightBucket
import com.pokedex.app.domain.model.PokemonType
import com.pokedex.app.domain.model.WeightBucket
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle
import com.pokedex.app.ui.theme.palette
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    initialState: FilterState,
    catalogMaxId: Int,
    onApply: (FilterState) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Draft state: edits mutate only local draft until Apply is tapped
    var draft by remember(initialState) { mutableStateOf(initialState) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Filters",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = PokedexColors.Heading
            )
            Text(
                text = "Use advanced search to explore Pokémon by type, weakness, height and more!",
                fontSize = 15.sp,
                color = PokedexColors.MutedText,
                modifier = Modifier.padding(top = 6.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Types
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Types",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PokedexColors.Heading
                        )
                        if (draft.selectedTypes.size >= 2) {
                            Text(
                                text = "Max 2 types",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = PokedexColors.CoralAccent
                            )
                        }
                    }
                    FlowRow(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PokemonType.entries.forEach { type ->
                            val selected = type in draft.selectedTypes
                            TypeCircleToggle(
                                type = type,
                                selected = selected,
                                onClick = {
                                    draft = if (selected) {
                                        draft.copy(selectedTypes = draft.selectedTypes - type)
                                    } else if (draft.selectedTypes.size < 2) {
                                        draft.copy(selectedTypes = draft.selectedTypes + type)
                                    } else {
                                        draft
                                    }
                                }
                            )
                        }
                    }
                }

                // Weaknesses
                Column {
                    Text(
                        text = "Weaknesses",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.Heading
                    )
                    FlowRow(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PokemonType.entries.forEach { type ->
                            val selected = type in draft.selectedWeaknesses
                            TypeCircleToggle(
                                type = type,
                                selected = selected,
                                onClick = {
                                    draft = if (selected) {
                                        draft.copy(selectedWeaknesses = draft.selectedWeaknesses - type)
                                    } else {
                                        draft.copy(selectedWeaknesses = draft.selectedWeaknesses + type)
                                    }
                                }
                            )
                        }
                    }
                }

                // Heights
                Column {
                    Text(
                        text = "Heights",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.Heading
                    )
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HeightBucket.entries.forEach { bucket ->
                            val selected = bucket in draft.selectedHeights
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) PokedexColors.HeightHighlight
                                            else PokedexColors.SurfaceMuted
                                        )
                                        .clickable {
                                            draft = if (selected) {
                                                draft.copy(selectedHeights = draft.selectedHeights - bucket)
                                            } else {
                                                draft.copy(selectedHeights = draft.selectedHeights + bucket)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconSize = when (bucket) {
                                        HeightBucket.SHORT -> 18.dp
                                        HeightBucket.MEDIUM -> 22.dp
                                        HeightBucket.TALL -> 28.dp
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Height,
                                        contentDescription = bucket.label,
                                        tint = if (selected) Color.White else PokedexColors.MutedText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                }
                                Text(
                                    text = "${bucket.label} (${bucket.hint})",
                                    fontSize = 11.sp,
                                    color = PokedexColors.MutedText,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Weights
                Column {
                    Text(
                        text = "Weights",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.Heading
                    )
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        WeightBucket.entries.forEach { bucket ->
                            val selected = bucket in draft.selectedWeights
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) PokedexColors.WeightHighlight
                                            else PokedexColors.SurfaceMuted
                                        )
                                        .clickable {
                                            draft = if (selected) {
                                                draft.copy(selectedWeights = draft.selectedWeights - bucket)
                                            } else {
                                                draft.copy(selectedWeights = draft.selectedWeights + bucket)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconSize = when (bucket) {
                                        WeightBucket.LIGHT -> 16.dp
                                        WeightBucket.MEDIUM -> 21.dp
                                        WeightBucket.HEAVY -> 26.dp
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.FitnessCenter,
                                        contentDescription = bucket.label,
                                        tint = if (selected) Color.White else PokedexColors.MutedText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                }
                                Text(
                                    text = "${bucket.label} (${bucket.hint})",
                                    fontSize = 11.sp,
                                    color = PokedexColors.MutedText,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Number Range
                Column {
                    Text(
                        text = "Number Range",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.Heading
                    )
                    val safeMax = catalogMaxId.coerceAtLeast(2).toFloat()
                    RangeSlider(
                        value = draft.idRange.first.toFloat()..draft.idRange.last.toFloat(),
                        onValueChange = { range ->
                            val lo = range.start.roundToInt().coerceIn(1, catalogMaxId)
                            val hi = range.endInclusive.roundToInt().coerceIn(lo, catalogMaxId)
                            draft = draft.copy(idRange = lo..hi)
                        },
                        valueRange = 1f..safeMax,
                        colors = SliderDefaults.colors(
                            thumbColor = PokedexColors.CoralAccent,
                            activeTrackColor = PokedexColors.CoralAccent,
                            inactiveTrackColor = PokedexColors.SurfaceMuted
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = draft.idRange.first.toString(),
                            style = TabularNumberStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = PokedexColors.MutedText
                            )
                        )
                        Text(
                            text = draft.idRange.last.toString(),
                            style = TabularNumberStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = PokedexColors.MutedText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Sticky Reset / Apply footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PokedexColors.SurfaceMuted)
                        .clickable {
                            // Reset clears draft only without changing live results
                            draft = FilterState(
                                query = draft.query,
                                sort = draft.sort,
                                idRange = 1..catalogMaxId
                            )
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = PokedexColors.MutedText
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PokedexColors.CoralAccent)
                        .clickable {
                            onApply(draft)
                            onDismiss()
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Apply",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeCircleToggle(
    type: PokemonType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = type.palette()
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (selected) palette.badgeBg else PokedexColors.SurfaceMuted)
            .then(
                if (selected) {
                    Modifier.border(2.dp, PokedexColors.Heading.copy(alpha = 0.20f), CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = type.iconVector(),
            contentDescription = type.displayName,
            tint = if (selected) Color.White else PokedexColors.MutedText,
            modifier = Modifier.size(20.dp)
        )
    }
}
