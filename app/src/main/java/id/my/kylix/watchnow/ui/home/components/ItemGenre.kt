package id.my.kylix.watchnow.ui.home.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.my.kylix.watchnow.model.Genre
import id.my.kylix.watchnow.theme.CinemaAmber

@Composable
fun ItemGenre(
    modifier: Modifier = Modifier,
    item: Genre,
    onClick: (Int) -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = { onClick(item.id ?: 0) }
    ) {
        Row(
            modifier = modifier.fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp)
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = item.name.orEmpty(),
                style = MaterialTheme.typography.bodyMedium
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = CinemaAmber
            )
        }
    }
}