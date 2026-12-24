package com.example.whatsapp.presentation.callscreen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whatsapp.R

@Composable
fun FavoritesSection() {
    val simpleFavorites = listOf(
        FavoritesContact(image = R.drawable.waleed, name = "وليد"),
        FavoritesContact(image = R.drawable.bilal, name = "بلال"),
        FavoritesContact(image = R.drawable.jazib_asad, name = "جاذب أسد"),
        FavoritesContact(image = R.drawable.abdussalam, name = "عبد السلام"),
        FavoritesContact(image = R.drawable.salman_khan, name = "سلمان خان"),
        FavoritesContact(image = R.drawable.harib, name = "حريب")
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            text = stringResource(R.string.calls_favorites),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            simpleFavorites.forEach { FavoritesItems(it) }
        }
    }
}

data class FavoritesContact(
    val image: Int,
    val name: String
)