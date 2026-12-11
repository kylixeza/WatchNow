package id.my.kylix.watchnow.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.kylix.watchnow.base.BaseScreenContent
import id.my.kylix.watchnow.theme.MutedSlate
import id.my.kylix.watchnow.ui.home.components.ItemGenre
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
    onGenreClick: (Int) -> Unit = {},
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()

    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) {
        viewModel.fetchGenres()
    }

    BaseScreenContent {
        Column(
            modifier = modifier.padding(it)
                .padding(16.dp)
        ) {
            Text(
                modifier = Modifier.padding(4.dp),
                text = "Genres",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                modifier = Modifier.padding(4.dp),
                text = "Browse by official category",
                style = MaterialTheme.typography.titleSmall.copy(color = MutedSlate)
            )
            Box(modifier = Modifier.height(20.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                state.genres.forEach { genre ->
                    item {
                        ItemGenre(
                            item = genre,
                            onClick = onGenreClick
                        )
                    }
                }
            }
        }
    }
}