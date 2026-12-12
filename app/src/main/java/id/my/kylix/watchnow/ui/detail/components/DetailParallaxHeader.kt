package id.my.kylix.watchnow.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.my.kylix.watchnow.theme.Charcoal
import id.my.kylix.watchnow.theme.Hairline
import id.my.kylix.watchnow.theme.Obsidian
import id.my.kylix.watchnow.theme.WarmPaper
import id.my.kylix.watchnow.util.TmdbImageUrl

val DetailHeroHeight = 320.dp

@Composable
fun DetailParallaxHero(
    backdropPath: String?,
    posterPath: String?,
    title: String?,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    heroHeight: Dp = DetailHeroHeight,
) {
    val heroHeightPx = with(LocalDensity.current) { heroHeight.toPx() }
    val heroImageUrl = TmdbImageUrl.backdrop(backdropPath) ?: TmdbImageUrl.poster(posterPath)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clipToBounds()
            .background(Charcoal),
    ) {
        if (heroImageUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(heroImageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scrollOffset = if (listState.firstVisibleItemIndex == 0) {
                            listState.firstVisibleItemScrollOffset.toFloat()
                        } else {
                            heroHeightPx
                        }
                        val progress = (scrollOffset / heroHeightPx).coerceIn(0f, 1f)
                        translationY = scrollOffset * 0.5f
                        val scale = 1f + (progress * 0.08f)
                        scaleX = scale
                        scaleY = scale
                        alpha = (1f - progress * 0.65f).coerceIn(0.35f, 1f)
                    },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Obsidian.copy(alpha = 0.45f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.42f to Color.Transparent,
                            0.72f to Obsidian.copy(alpha = 0.65f),
                            0.90f to Obsidian.copy(alpha = 0.94f),
                            1.0f to Obsidian,
                        ),
                    ),
                ),
        )
    }
}

@Composable
fun DetailParallaxTopBar(
    title: String,
    collapseProgress: Float,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clampedProgress = collapseProgress.coerceIn(0f, 1f)
    val floatingPillAlpha = 1f - clampedProgress

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Obsidian.copy(alpha = 0.96f * clampedProgress)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(48.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Obsidian.copy(alpha = 0.62f * floatingPillAlpha))
                        .border(
                            width = 1.dp,
                            color = WarmPaper.copy(alpha = 0.08f * floatingPillAlpha),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = WarmPaper,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = WarmPaper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
                    .graphicsLayer { alpha = clampedProgress },
            )
        }

        if (clampedProgress > 0.05f) {
            HorizontalDivider(
                thickness = 1.dp,
                color = Hairline.copy(alpha = clampedProgress),
            )
        }
    }
}
