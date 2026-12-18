package com.pokedex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.domain.model.PokemonType
import com.pokedex.app.ui.theme.palette

@Composable
fun TypePillBadge(
    type: PokemonType,
    modifier: Modifier = Modifier
) {
    val palette = type.palette()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(palette.badgeBg)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = type.iconVector(),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = type.displayName,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun TypeSquareBadge(
    type: PokemonType,
    modifier: Modifier = Modifier
) {
    val palette = type.palette()
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(palette.badgeBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = type.iconVector(),
            contentDescription = type.displayName,
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
    }
}
