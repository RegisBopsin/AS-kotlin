package com.example.pokeapp.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApi {

    @GET("pokemon")
    suspend fun listarPokemons(
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20
    ): PokemonListResponse

    @GET("pokemon/{name}")
    suspend fun buscarPokemon(
        @Path("name") nome: String
    ): PokemonDetalheResponse
}