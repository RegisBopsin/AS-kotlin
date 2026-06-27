package com.example.pokeapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.snapshotFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonScreen(viewModel: PokemonViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pokédex") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.carregando -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Carregando Pokémons...",
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                uiState.erro != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.erro ?: "Erro desconhecido",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = { viewModel.carregarPokemons() }) {
                            Text("Tentar novamente")
                        }
                    }
                }

                else -> {

                    val listState = rememberLazyListState()

                    LaunchedEffect(listState, uiState.pesquisa) {
                        snapshotFlow {
                            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                        }.collect { ultimo ->

                            if (
                                uiState.pesquisa.isBlank() &&
                                ultimo != null &&
                                ultimo >= uiState.lista.lastIndex - 3 &&
                                !uiState.carregando &&
                                !uiState.carregandoMais &&
                                !uiState.fimDaLista
                            ) {
                                viewModel.carregarPokemons()
                            }

                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        OutlinedTextField(
                            value = uiState.pesquisa,
                            onValueChange = {
                                viewModel.alterarPesquisa(it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            label = {
                                Text("Pesquisar Pokémon")
                            },
                            singleLine = true
                        )

                        if (uiState.pesquisa.isNotBlank() && uiState.lista.isEmpty()) {
                            Text(
                                text = "Nenhum Pokémon encontrado.",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {

                            items(uiState.lista) { pokemon ->
                                PokemonCard(pokemon)
                            }

                            if (uiState.carregandoMais) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }

                        }

                    }
                }
            }
        }
    }
}
