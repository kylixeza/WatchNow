package id.my.kylix.watchnow.ui.movies.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.my.kylix.watchnow.model.Movie
import id.my.kylix.watchnow.theme.AmberInk
import id.my.kylix.watchnow.theme.Charcoal
import id.my.kylix.watchnow.theme.CinemaAmber
import id.my.kylix.watchnow.theme.Hairline
import id.my.kylix.watchnow.theme.MutedSlate
import id.my.kylix.watchnow.util.TmdbImageUrl
import java.util.Locale

private fun formatRating(voteAverage: Double?): String? {
    if (voteAverage == null || !voteAverage.isFinite() || voteAverage <= 0.0) return null
    return String.format(Locale.US, "%.1f", voteAverage)
}

private fun formatReleaseYear(releaseDate: String?): String? {
    val candidate = releaseDate?.trim()?.takeIf { it.length >= 4 }?.take(4) ?: return null
    return candidate.takeIf { it.all(Char::isDigit) }
}

@Composable
fun ItemMovie(
    item: Movie,
    modifier: Modifier = Modifier,
    onClick: (Int) -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick(item.id ?: 0) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(Charcoal)
                .border(width = 1.dp, color = Hairline, shape = RoundedCornerShape(12.dp)),
        ) {
            val posterUrl = TmdbImageUrl.poster(item.posterPath)
            if (posterUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            val ratingText = formatRating(item.voteAverage)
            if (ratingText != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = CinemaAmber,
                    contentColor = AmberInk,
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        text = ratingText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = AmberInk,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        val releaseYear = formatReleaseYear(item.releaseDate)
        if (releaseYear != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "· $releaseYear",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
