package com.example.word_search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

data class GridData(
    val id: Int,
    val letter: String,
)

@Composable
fun GridButton(
    letter: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonColors(Color.White,
            Color.Black,
            Color.White,
            Color.Black),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .background(Color.White)
            .defaultMinSize(1.dp, 1.dp)
            .aspectRatio(1f)
    ){
        Text(
            text = letter,
            //fontSize = with(LocalDensity.current) { (cellSizePx * 0.5f.toSp()) }
        )
    }
}

@Composable
fun GridItem(
    modifier: Modifier = Modifier,
    item: GridData,
    onClick: () -> Unit
) {
    GridButton(item.letter, onClick)
}
