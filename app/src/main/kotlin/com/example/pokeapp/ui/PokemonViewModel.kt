package com.example.pokeapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapp.data.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class PokemonViewModel(
    private val repository: PokemonRepository = PokemonRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonUiState())
    val uiState: StateFlow<PokemonUiState> = _uiState.asStateFlow()

    private var offset = 0
    private val limit = 1025

    init {
        carregarPokemons()
    }

    fun carregarPokemons() {

        if (_uiState.value.carregando || _uiState.value.carregandoMais)
            return

        if (_uiState.value.fimDaLista)
            return

        viewModelScope.launch {

            val primeiroCarregamento = offset == 0

            _uiState.value = _uiState.value.copy(
                carregando = primeiroCarregamento,
                carregandoMais = !primeiroCarregamento,
                erro = null
            )

            try {

                val novosPokemons = repository.buscarPokemons(
                    offset = offset,
                    limit = limit
                )

                val novaLista = _uiState.value.listaCompleta + novosPokemons

                _uiState.value = _uiState.value.copy(
                    lista = novaLista,
                    listaCompleta = novaLista,
                    carregando = false,
                    carregandoMais = false,
                    fimDaLista = novosPokemons.isEmpty()
                )

                offset += limit

            } catch (e: IOException) {

                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    carregandoMais = false,
                    erro = "Falha de conexão."
                )

            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
                    carregando = false,
                    carregandoMais = false,
                    erro = e.message
                )

            }

        }

    }

    fun alterarPesquisa(texto: String) {

        val listaFiltrada =
            if (texto.isBlank()) {
                _uiState.value.listaCompleta
            } else {
                _uiState.value.listaCompleta.filter {
                    it.nome.contains(texto, ignoreCase = true)
                }
            }

        _uiState.value = _uiState.value.copy(
            pesquisa = texto,
            lista = listaFiltrada,
            erro = null
        )
    }
    fun pesquisar() {

        if (_uiState.value.lista.isNotEmpty()) {
            return
        }

        viewModelScope.launch {

            try {

                val pokemon = repository.buscarPokemonPorNome(
                    _uiState.value.pesquisa
                )

                _uiState.value = _uiState.value.copy(
                    lista = listOf(pokemon),
                    erro = null
                )

            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
                    erro = "Pokémon não encontrado."
                )

            }

        }

    }

}