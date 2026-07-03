package com.gad57.awakened.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gad57.awakened.ui.components.AnimatedBackground
import com.gad57.awakened.ui.theme.DarkBackground
import com.gad57.awakened.ui.theme.Gold
import androidx.compose.animation.core.*
import androidx.compose.animation.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    onStartGame: () -> Unit,
    onLoadGame: (String) -> Unit,
    onContinueGame: () -> Unit,
    hasSavedGame: Boolean
) {
    var sessionIdInput by remember { mutableStateOf("") }
    var showLoadDialog by remember { mutableStateOf(false) }

    // 🎬 Анимация пульсации
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // 🎬 Анимация появления элементов
    var showContent by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        showContent = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 🎨 Фон с частицами
        AnimatedBackground(
            particleCount = 60,
            color = Gold.copy(alpha = 0.5f),
            speedMultiplier = 1.0f
        )

        // Основное содержимое
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 🎬 Заголовок с пульсацией и задержкой
            if (showContent) {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(animationSpec = tween(1000)) + slideInVertically(
                        initialOffsetY = { -it / 2 },
                        animationSpec = tween(1000)
                    )
                ) {
                    Text(
                        text = "ПРОБУЖДЁННЫЙ",
                        color = Gold,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale)  // ← ПУЛЬСАЦИЯ
                            .padding(bottom = 8.dp)
                    )
                }
            }

            // 🎬 Подзаголовок с задержкой
            if (showContent) {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(animationSpec = tween(1000, delayMillis = 300)) +
                            slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(1000, delayMillis = 300)
                            )
                ) {
                    Text(
                        text = "The Awakened",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 48.dp)
                    )
                }
            }

            // 🎬 Кнопки с задержкой
            if (showContent) {
                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(animationSpec = tween(1000, delayMillis = 600)) +
                            slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = tween(1000, delayMillis = 600)
                            )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (hasSavedGame) {
                            Button(
                                onClick = onContinueGame,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold.copy(alpha = 0.3f),
                                    contentColor = Gold
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "▶ Продолжить",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Button(
                            onClick = onStartGame,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = DarkBackground
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Начать игру",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showLoadDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkBackground,
                                contentColor = Gold
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Загрузить игру",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            text = "v1.0 • powered by Yandex AI",
                            color = Color.White.copy(alpha = 0.3f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Диалог загрузки (без изменений)
        if (showLoadDialog) {
            AlertDialog(
                onDismissRequest = { showLoadDialog = false },
                title = {
                    Text(
                        text = "Загрузить игру",
                        color = Gold
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Введите ID сессии:",
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = sessionIdInput,
                            onValueChange = { sessionIdInput = it },
                            placeholder = {
                                Text(
                                    text = "Session ID",
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Gold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (sessionIdInput.isNotBlank()) {
                                onLoadGame(sessionIdInput)
                                showLoadDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = DarkBackground
                        )
                    ) {
                        Text("Загрузить")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showLoadDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkBackground,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Отмена")
                    }
                },
                containerColor = DarkBackground
            )
        }
    }
}