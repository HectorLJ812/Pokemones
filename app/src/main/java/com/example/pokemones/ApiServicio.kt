package com.example.pokemones

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiServicio {
    @GET("pokemones")
    suspend fun obtenerPokemones(): List<Pokemon>

    @GET("pokemones/{id}")
    suspend fun obtenerPokemon(@Path("id") id: Int): Pokemon

    @POST("pokemones")
    suspend fun guardarPokemon(@Body pokemon: Pokemon): Pokemon

    @PUT("pokemones/{id}")
    suspend fun actualizarPokemon(@Path("id") id: Int, @Body pokemon: Pokemon): Pokemon

    @DELETE("pokemones/{id}")
    suspend fun eliminarPokemon(@Path("id") id: Int)
}