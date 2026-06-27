package com.example.pokeapp.data

import com.example.pokeapp.model.Pokemon
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PokemonRepository {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(PokemonApi::class.java)

    suspend fun buscarPokemons(
        offset: Int,
        limit: Int = 1025
    ): List<Pokemon> {

        val resposta = api.listarPokemons(
            offset = offset,
            limit = limit
        )

        return resposta.results.map { it.toEntidade() }
    }

    suspend fun buscarPokemonPorNome(nome: String): Pokemon {
        return api.buscarPokemon(nome.lowercase()).toEntidade()
    }
}