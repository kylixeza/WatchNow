package id.my.kylix.watchnow.ui.detail.components

import android.content.Intent
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import id.my.kylix.watchnow.model.Video
import id.my.kylix.watchnow.theme.AmberInk
import id.my.kylix.watchnow.theme.Charcoal
import id.my.kylix.watchnow.theme.CinemaAmber
import id.my.kylix.watchnow.theme.Hairline
import id.my.kylix.watchnow.theme.MutedSlate
import id.my.kylix.watchnow.theme.Obsidian
import id.my.kylix.watchnow.util.youtubeThumbnailUrl
import id.my.kylix.watchnow.util.TmdbImageUrl

@Composable
internal fun DetailTrailerSection(
    trailer: Video,
    fallbackBackdropPath: String?,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val videoKey = trailer.key?.takeIf { it.isNotBlank() } ?: return
    val cardShape = RoundedCornerShape(14.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "TRAILER",
            style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(cardShape)
                .background(Charcoal)
                .border(width = 1.dp, color = Hairline, shape = cardShape),
            contentAlignment = Alignment.Center,
        ) {
            if (isPlaying) {
                YouTubeTrailerPlayer(
                    videoId = videoKey,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                TrailerThumbnailPreview(
                    videoKey = videoKey,
                    trailerName = trailer.name,
                    fallbackBackdropPath = fallbackBackdropPath,
                    onPlayClick = onPlayClick,
                )
            }
        }
    }
}

@Composable
private fun TrailerThumbnailPreview(
    videoKey: String,
    trailerName: String?,
    fallbackBackdropPath: String?,
    onPlayClick: () -> Unit,
) {
    val context = LocalContext.current
    val fallbackUrl = TmdbImageUrl.backdrop(fallbackBackdropPath)
    val thumbnailUrl = youtubeThumbnailUrl(videoKey)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                role = Role.Button,
                onClickLabel = "Play trailer",
                onClick = onPlayClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (fallbackUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(fallbackUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(thumbnailUrl)
                .crossfade(true)
                .build(),
            contentDescription = trailerName?.takeIf { it.isNotBlank() } ?: "Movie trailer preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian.copy(alpha = 0.25f)),
        )

        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = CinemaAmber,
            contentColor = AmberInk,
            shadowElevation = 6.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play trailer",
                    tint = AmberInk,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
private fun YouTubeTrailerPlayer(
    videoId: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var activePlayer by remember { mutableStateOf<YouTubePlayer?>(null) }
    var loadedVideoId by remember { mutableStateOf<String?>(null) }
    var playbackError by remember(videoId) { mutableStateOf<PlayerConstants.PlayerError?>(null) }

    LaunchedEffect(activePlayer, videoId) {
        val player = activePlayer
        if (player != null && loadedVideoId != videoId) {
            playbackError = null
            loadedVideoId = videoId
            player.loadVideo(videoId, 0f)
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                YouTubePlayerView(viewContext).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    enableAutomaticInitialization = false
                    lifecycleOwner.lifecycle.addObserver(this)

                    val options = IFramePlayerOptions.Builder(viewContext)
                        .controls(1)
                        .rel(0)
                        .build()

                    initialize(
                        object : AbstractYouTubePlayerListener() {
                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                activePlayer = youTubePlayer
                                loadedVideoId = videoId
                                youTubePlayer.loadVideo(videoId, 0f)
                            }

                            override fun onError(
                                youTubePlayer: YouTubePlayer,
                                error: PlayerConstants.PlayerError,
                            ) {
                                playbackError = error
                            }
                        },
                        options,
                    )
                }
            },
            onRelease = { view ->
                activePlayer = null
                loadedVideoId = null
                lifecycleOwner.lifecycle.removeObserver(view)
                view.release()
            },
        )

        if (playbackError != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Charcoal.copy(alpha = 0.94f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Unable to play this trailer inline.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val watchIntent = Intent(
                            Intent.ACTION_VIEW,
                            "https://www.youtube.com/watch?v=$videoId".toUri(),
                        )
                        runCatching { context.startActivity(watchIntent) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaAmber,
                        contentColor = AmberInk,
                    ),
                ) {
                    Text(
                        text = "Watch on YouTube",
                        style = MaterialTheme.typography.labelMedium.copy(color = AmberInk),
                    )
                }
            }
        }
    }
}
