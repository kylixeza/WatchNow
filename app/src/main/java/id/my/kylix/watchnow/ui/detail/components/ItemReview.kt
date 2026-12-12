package id.my.kylix.watchnow.ui.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.my.kylix.watchnow.model.Review
import id.my.kylix.watchnow.theme.Charcoal
import id.my.kylix.watchnow.theme.CinemaAmber
import id.my.kylix.watchnow.theme.Hairline
import id.my.kylix.watchnow.theme.WarmPaper

@Composable
internal fun ItemReview(
    review: Review,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Charcoal),
        border = BorderStroke(width = 1.dp, color = Hairline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = review.authorDetails?.username.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmPaper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = review.authorDetails?.rating.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(color = CinemaAmber),
                )

            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = review.content?.trim().orEmpty(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = WarmPaper.copy(alpha = 0.9f),
                ),
            )
        }
    }
}
