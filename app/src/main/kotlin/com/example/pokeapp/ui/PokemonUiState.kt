package com.example.pokeapp.ui

import com.example.pokeapp.model.Pokemon

data class PokemonUiState(
    val lista: List<Pokemon> = emptyList(),
    val listaCompleta: List<Pokemon> = emptyList(),
    val carregando: Boolean = false,
    val carregandoMais: Boolean = false,
    val erro: String? = null,
    val pesquisa: String = "",
    val fimDaLista: Boolean = false
)