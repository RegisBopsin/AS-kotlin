package com.example.pokeapp.data

import com.example.pokeapp.model.Pokemon
import com.google.gson.annotations.SerializedName
data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonResultDto>
)

data class PokemonResultDto(
    val name: String,
    val url: String
)

data class PokemonDetalheResponse(
    val id: Int,
    val name: String,
    val sprites: SpritesResponse
)

data class SpritesResponse(
    @SerializedName("front_default")
    val frontDefault: String?
)
fun PokemonResultDto.toEntidade(): Pokemon {
    val id = extrairIdDaUrl(url)

    return Pokemon(
        id = id,
        nome = name.replaceFirstChar { it.uppercase() },
        imagemUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
    )
}
fun PokemonDetalheResponse.toEntidade(): Pokemon {
    return Pokemon(
        id = id,
        nome = name.replaceFirstChar { it.uppercase() },
        imagemUrl = sprites.frontDefault ?: ""
    )
}

private fun extrairIdDaUrl(url: String): Int {
    return url
        .trimEnd('/')
        .substringAfterLast('/')
        .toIntOrNull() ?: 0
}