package com.gad57.awakened.data

import com.google.gson.annotations.SerializedName

data class GameResponse(
    @SerializedName("session_id")
    val sessionId: String,
    val scene: String,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val choices: List<String>,
    @SerializedName("choice_number")
    val choiceNumber: Int = 0,
    @SerializedName("next_image_in")
    val nextImageIn: Int = 0,
    val message: String? = null,
    @SerializedName("is_game_over")
    val isGameOver: Boolean = false,
    // ✅ НОВЫЕ ПОЛЯ ДЛЯ ФИНАЛА
    @SerializedName("is_final")
    val isFinal: Boolean = false,
    val ending: String? = null
)

data class LoadGameResponse(
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("scene_id")
    val sceneId: String,
    val scene: String,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val choices: List<String>,
    @SerializedName("choice_number")
    val choiceNumber: Int = 0,
    @SerializedName("is_game_over")
    val isGameOver: Boolean = false,
    @SerializedName("is_final")
    val isFinal: Boolean = false,
    val ending: String? = null
)