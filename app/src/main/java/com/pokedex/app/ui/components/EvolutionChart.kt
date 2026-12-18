package com.pokedex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.pokedex.app.domain.logic.EvolutionFormatter
import com.pokedex.app.domain.logic.StatCalculator
import com.pokedex.app.domain.model.EvolutionNode
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle

@Composable
fun EvolutionChart(
    chain: EvolutionNode,
    currentId: Int,
    accentColor: Color,
    onSelectPokemon: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val singleStage = EvolutionFormatter.isSingleStage(chain)
    val edges = EvolutionFormatter.flattenEvolutionEdges(chain)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Evolution Chart",
            color = accentColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        if (singleStage) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PokedexColors.SurfaceMuted.copy(alpha = 0.55f))
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StageNodeCard(
                    node = chain,
                    isCurrent = chain.dexNumber == currentId,
                    onClick = { onSelectPokemon(chain.dexNumber) }
                )
                Text(
                    text = "Does not evolve.",
                    fontSize = 14.sp,
                    color = PokedexColors.MutedText,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                edges.forEach { edge ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StageNodeCard(
                            node = edge.from,
                            isCurrent = edge.from.dexNumber == currentId,
                            onClick = { onSelectPokemon(edge.from.dexNumber) },
                            modifier = Modifier.weight(1f)
                        )

                        Column(
                            modifier = Modifier
                                .weight(0.85f)
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PokedexColors.MutedText,
                                modifier = Modifier.size(20.dp)
                            )
                            val labels = edge.conditions.ifEmpty {
                                listOf(com.pokedex.app.domain.model.EvolutionCondition("Level up", "level-up"))
                            }
                            labels.forEach { cond ->
                                Text(
                                    text = "(${cond.label})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PokedexColors.Heading,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                        }

                        StageNodeCard(
                            node = edge.to,
                            isCurrent = edge.to.dexNumber == currentId,
                            onClick = { onSelectPokemon(edge.to.dexNumber) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageNodeCard(
    node: EvolutionNode,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isCurrent) PokedexColors.SurfaceMuted.copy(alpha = 0.85f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(78.dp),
            contentAlignment = Alignment.Center
        ) {
            PokeballWatermark(
                color = PokedexColors.SurfaceMuted,
                modifier = Modifier.size(78.dp)
            )
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(node.spriteUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = node.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(66.dp)
            )
        }
        Text(
            text = StatCalculator.formatDexNumber(node.dexNumber),
            style = TabularNumberStyle.copy(
                fontSize = 11.sp,
                color = PokedexColors.MutedText
            ),
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = node.name,
            fontSize = 13.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
            color = PokedexColors.Heading,
            textAlign = TextAlign.Center
        )
    }
}
