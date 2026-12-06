package com.jcjiron.androidsample.presentation.characters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.jcjiron.androidsample.R
import com.jcjiron.androidsample.presentation.theme.AppTheme

/** MVVM: la pantalla observa los LiveData del ViewModel y le avisa de los eventos. */
@Composable
fun CharactersScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = hiltViewModel(),
) {
    // observeAsState convierte cada LiveData en estado de Compose.
    val characters by viewModel.characters.observeAsState(emptyList())
    val isRefreshing by viewModel.isRefreshing.observeAsState(false)
    val isLoadingMore by viewModel.isLoadingMore.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    // Un error se muestra una sola vez: al terminar el snackbar, le avisamos al ViewModel.
    val errorText = errorMessage?.let { stringResource(it) }
    LaunchedEffect(errorText) {
        if (errorText != null) {
            snackbarHostState.showSnackbar(errorText)
            viewModel.onErrorShown()
        }
    }

    Column(modifier.fillMaxSize()) {
        if (isRefreshing || isLoadingMore) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        LazyColumn(contentPadding = PaddingValues(AppTheme.dimens.spaceMedium)) {
            items(characters, key = { it.id }) { character ->
                Text(
                    text = "${character.id}. ${character.name}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth().padding(vertical = AppTheme.dimens.spaceSmall),
                )
                HorizontalDivider()
            }
            item {
                TextButton(onClick = viewModel::loadMore, enabled = !isLoadingMore) {
                    Text(stringResource(R.string.load_more))
                }
            }
        }
    }
}
