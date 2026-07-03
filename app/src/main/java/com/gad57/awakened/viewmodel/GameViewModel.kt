package com.gad57.awakened.viewmodel

import androidx.lifecycle.ViewModel
import com.gad57.awakened.R
import com.gad57.awakened.data.GameResponse
import com.gad57.awakened.data.LoadGameResponse
import com.gad57.awakened.data.RetrofitClient
import com.gad57.awakened.data.SessionManager
import com.gad57.awakened.utils.SoundManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

data class GameState(
    val description: String = "",
    val imageUrl: String? = null,
    val choices: List<String> = emptyList(),
    val isGameOver: Boolean = false,
    val choiceNumber: Int = 0,
    val history: List<String> = emptyList(),
    val isFinal: Boolean = false,
    val ending: String? = null
)

sealed class GameUiState {
    object Loading : GameUiState()
    data class Success(val data: GameState) : GameUiState()
    data class Final(
        val scene: String,
        val imageUrl: String?,
        val ending: String,
        val choiceNumber: Int
    ) : GameUiState()
    data class Error(val message: String) : GameUiState()
}

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var currentSessionId: String? = null
    private var sessionManager: SessionManager? = null
    private var history: MutableList<String> = mutableListOf()
    private var soundManager: SoundManager? = null

    // 🎵 Метод для передачи SoundManager из Activity
    fun setSoundManager(soundManager: SoundManager) {
        this.soundManager = soundManager
    }

    fun setSessionManager(manager: SessionManager) {
        sessionManager = manager
        currentSessionId = manager.getSessionId()
        history = manager.getHistory().toMutableList()
    }

    fun getCurrentSessionId(): String? = currentSessionId

    fun getCurrentTurn(): Int {
        return history.size
    }

    fun hasSavedGame(): Boolean {
        return sessionManager?.hasSession() ?: false
    }

    // 🎵 Обновление музыки в зависимости от хода
    private fun updateMusic(turn: Int) {
        val sm = soundManager ?: return
        when (turn) {
            in 0..20 -> sm.playTrack(R.raw.act1_ambient)
            in 21..45 -> sm.playTrack(R.raw.act2_tension)
            in 46..75 -> sm.playTrack(R.raw.act3_epic)
            else -> sm.playTrack(R.raw.act4_final)
        }
    }

    fun startGame() {
        _uiState.value = GameUiState.Loading
        history.clear()
        sessionManager?.clearHistory()

        // 🎵 Музыка Акта 1
        updateMusic(0)

        RetrofitClient.api.startGame().enqueue(object : Callback<GameResponse> {
            override fun onResponse(call: Call<GameResponse>, response: Response<GameResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let { gameResponse ->
                        currentSessionId = gameResponse.sessionId
                        sessionManager?.saveSessionId(gameResponse.sessionId)
                        sessionManager?.saveHistory(emptyList())

                        _uiState.value = GameUiState.Success(
                            GameState(
                                description = gameResponse.scene,
                                imageUrl = gameResponse.imageUrl,
                                choices = gameResponse.choices,
                                isGameOver = false,
                                choiceNumber = gameResponse.choiceNumber,
                                history = emptyList(),
                                isFinal = gameResponse.isFinal,
                                ending = gameResponse.ending
                            )
                        )
                    }
                } else {
                    _uiState.value = GameUiState.Error("Server error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<GameResponse>, t: Throwable) {
                val errorMessage = when (t) {
                    is UnknownHostException -> "Нет интернета (DNS ошибка)"
                    is SocketTimeoutException -> "Сервер не отвечает (таймаут)"
                    is SSLHandshakeException -> "SSL ошибка: ${t.message}"
                    else -> "Ошибка: ${t.message ?: "Неизвестная ошибка"}"
                }
                _uiState.value = GameUiState.Error(errorMessage)
            }
        })
    }

    fun makeChoice(choiceIndex: Int) {
        val sessionId = currentSessionId
        if (sessionId == null) {
            _uiState.value = GameUiState.Error("Session ID is null")
            return
        }

        _uiState.value = GameUiState.Loading

        RetrofitClient.api.makeChoice(sessionId, choiceIndex)
            .enqueue(object : Callback<GameResponse> {
                override fun onResponse(call: Call<GameResponse>, response: Response<GameResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let { gameResponse ->
                            currentSessionId = gameResponse.sessionId
                            sessionManager?.saveSessionId(gameResponse.sessionId)

                            // 🎵 Обновляем музыку в зависимости от хода
                            val newTurn = gameResponse.choiceNumber
                            updateMusic(newTurn)

                            if (gameResponse.isFinal) {
                                _uiState.value = GameUiState.Final(
                                    scene = gameResponse.scene,
                                    imageUrl = gameResponse.imageUrl,
                                    ending = gameResponse.ending ?: "Равновесие",
                                    choiceNumber = gameResponse.choiceNumber
                                )
                                return
                            }

                            if (gameResponse.choices.isNotEmpty() && choiceIndex < gameResponse.choices.size) {
                                history.add(gameResponse.choices[choiceIndex])
                                sessionManager?.saveHistory(history)
                            }

                            _uiState.value = GameUiState.Success(
                                GameState(
                                    description = gameResponse.scene,
                                    imageUrl = gameResponse.imageUrl,
                                    choices = gameResponse.choices,
                                    isGameOver = false,
                                    choiceNumber = gameResponse.choiceNumber,
                                    history = history.toList(),
                                    isFinal = gameResponse.isFinal,
                                    ending = gameResponse.ending
                                )
                            )
                        }
                    } else {
                        _uiState.value = GameUiState.Error("Server error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<GameResponse>, t: Throwable) {
                    val errorMessage = when (t) {
                        is UnknownHostException -> "Нет интернета (DNS ошибка)"
                        is SocketTimeoutException -> "Сервер не отвечает (таймаут)"
                        is SSLHandshakeException -> "SSL ошибка: ${t.message}"
                        else -> "Ошибка: ${t.message ?: "Неизвестная ошибка"}"
                    }
                    _uiState.value = GameUiState.Error(errorMessage)
                }
            })
    }

    fun loadGame(sessionId: String) {
        _uiState.value = GameUiState.Loading
        history = sessionManager?.getHistory()?.toMutableList() ?: mutableListOf()

        RetrofitClient.api.loadGame(sessionId).enqueue(object : Callback<LoadGameResponse> {
            override fun onResponse(call: Call<LoadGameResponse>, response: Response<LoadGameResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let { gameResponse ->
                        currentSessionId = gameResponse.sessionId
                        sessionManager?.saveSessionId(gameResponse.sessionId)

                        // 🎵 Обновляем музыку при загрузке
                        val turn = gameResponse.choiceNumber
                        updateMusic(turn)

                        if (gameResponse.isFinal) {
                            _uiState.value = GameUiState.Final(
                                scene = gameResponse.scene,
                                imageUrl = gameResponse.imageUrl,
                                ending = gameResponse.ending ?: "Равновесие",
                                choiceNumber = gameResponse.choiceNumber
                            )
                            return
                        }

                        _uiState.value = GameUiState.Success(
                            GameState(
                                description = gameResponse.scene,
                                imageUrl = gameResponse.imageUrl,
                                choices = gameResponse.choices,
                                isGameOver = false,
                                choiceNumber = gameResponse.choiceNumber,
                                history = history.toList(),
                                isFinal = gameResponse.isFinal,
                                ending = gameResponse.ending
                            )
                        )
                    }
                } else {
                    _uiState.value = GameUiState.Error("Server error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<LoadGameResponse>, t: Throwable) {
                val errorMessage = when (t) {
                    is UnknownHostException -> "Нет интернета (DNS ошибка)"
                    is SocketTimeoutException -> "Сервер не отвечает (таймаут)"
                    is SSLHandshakeException -> "SSL ошибка: ${t.message}"
                    else -> "Ошибка: ${t.message ?: "Неизвестная ошибка"}"
                }
                _uiState.value = GameUiState.Error(errorMessage)
            }
        })
    }

    fun resetState() {
        _uiState.value = GameUiState.Loading
        currentSessionId = null
        history.clear()
        sessionManager?.clearSession()
        sessionManager?.clearHistory()
        soundManager?.stop()
    }
}