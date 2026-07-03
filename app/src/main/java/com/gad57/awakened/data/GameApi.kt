package com.gad57.awakened.data

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GameApi {
    @GET("start-game")
    fun startGame(): Call<GameResponse>

    @POST("make-choice")
    fun makeChoice(
        @Query("session_id") sessionId: String,
        @Query("choice") choiceIndex: Int
    ): Call<GameResponse>

    @GET("load-game")
    fun loadGame(
        @Query("session_id") sessionId: String
    ): Call<LoadGameResponse>
}