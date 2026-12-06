package com.jcjiron.androidsample.fundamentals.presentation.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.jcjiron.androidsample.core.presentation.characters.CharactersContent
import com.jcjiron.androidsample.fundamentals.presentation.detail.CharacterDetailActivity

/** Lista de personajes; al tocar uno se abre su detalle en otra Activity. */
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

    val context = LocalContext.current

    Column(modifier = modifier) {
        CharactersContent(
            characters = characters,
            isRefreshing = isRefreshing,
            isLoadingMore = isLoadingMore,
            errorMessage = errorMessage,
            snackbarHostState = snackbarHostState,
            onRefresh = viewModel::refresh,
            onLoadMore = viewModel::loadMore,
            onErrorShown = viewModel::onErrorShown,
            // Activity: Intent explícito hacia la pantalla de detalle.
            onCharacterClick = { character ->
                context.startActivity(CharacterDetailActivity.intent(context, character.id))
            },
        )
    }
}

