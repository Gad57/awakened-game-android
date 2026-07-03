package com.gad57.awakened.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gad57.awakened.ui.components.AnimatedBackground
import com.gad57.awakened.ui.theme.DarkBackground
import com.gad57.awakened.ui.theme.DarkSurface
import com.gad57.awakened.ui.theme.Gold
import com.gad57.awakened.viewmodel.GameUiState
import com.gad57.awakened.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.gad57.awakened.ui.FinalScreen

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showHistory by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 🎨 АНИМИРОВАННЫЙ ФОН (немного тише, чем в меню)
        AnimatedBackground(
            particleCount = 40,
            color = Gold.copy(alpha = 0.3f),
            speedMultiplier = 0.8f
        )

        when (uiState) {
            is GameUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Gold,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        var dots by remember { mutableStateOf("") }
                        LaunchedEffect(Unit) {
                            while (true) {
                                delay(500)
                                dots = when (dots.length) {
                                    0 -> "."
                                    1 -> ".."
                                    2 -> "..."
                                    else -> ""
                                }
                            }
                        }
                        Text(
                            text = "Генерация мира$dots",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            is GameUiState.Success -> {
                val state = (uiState as GameUiState.Success).data
                GameContent(
                    description = state.description,
                    imageUrl = state.imageUrl,
                    choices = state.choices,
                    isGameOver = state.isGameOver,
                    choiceNumber = state.choiceNumber,
                    isLoading = isLoading,
                    progress = progress,
                    onChoiceClick = { index ->
                        scope.launch {
                            isLoading = true
                            progress = 0f
                            while (progress < 1f) {
                                delay(50)
                                progress += 0.02f
                            }
                            isLoading = false
                        }
                        viewModel.makeChoice(index)
                    },
                    onBack = onBack,
                    onHistoryClick = { showHistory = true }
                )

                if (showHistory) {
                    HistoryDialog(
                        history = state.history,
                        onDismiss = { showHistory = false }
                    )
                }
            }

            is GameUiState.Final -> {
                val state = uiState as GameUiState.Final
                FinalScreen(
                    scene = state.scene,
                    imageUrl = state.imageUrl,
                    ending = state.ending,
                    choiceNumber = state.choiceNumber,
                    onNewGame = {
                        viewModel.resetState()
                        viewModel.startGame()
                    },
                    onMenu = onBack
                )
            }

            is GameUiState.Error -> {
                ErrorScreen(
                    message = (uiState as GameUiState.Error).message,
                    onRetry = {
                        viewModel.startGame()
                    },
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
fun GameContent(
    description: String,
    imageUrl: String?,
    choices: List<String>,
    isGameOver: Boolean,
    choiceNumber: Int,
    isLoading: Boolean = false,
    progress: Float = 0f,
    onChoiceClick: (Int) -> Unit,
    onBack: () -> Unit,
    onHistoryClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ход $choiceNumber",
                    color = Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onHistoryClick) {
                    Text(
                        text = "📜 История",
                        color = Gold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        if (imageUrl != null && imageUrl.isNotEmpty()) {
            item {
                val fullImageUrl = if (imageUrl.startsWith("/")) {
                    "https://awakened-game.onrender.com$imageUrl"
                } else {
                    imageUrl
                }

                AsyncImage(
                    model = fullImageUrl,
                    contentDescription = "Scene image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface.copy(alpha = 0.85f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                AnimatedText(
                    text = description,
                    color = Color.White,
                    fontSize = 16,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (isLoading) {
            item {
                LoadingBar(
                    progress = progress,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        if (!isGameOver) {
            items(choices.indices.toList()) { index ->
                Button(
                    onClick = { onChoiceClick(index) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold.copy(alpha = 0.15f),
                        contentColor = Gold
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = choices[index],
                        fontSize = 15.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏁",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Игра окончена",
                            color = Gold,
                            fontSize = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold,
                                contentColor = DarkBackground
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "В главное меню",
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ===================== КОМПОНЕНТЫ =====================

@Composable
fun AnimatedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: Int = 16,
    delayBetweenChars: Long = 30,
    onAnimationComplete: () -> Unit = {}
) {
    var displayedText by remember { mutableStateOf("") }

    LaunchedEffect(text) {
        displayedText = ""
        text.forEachIndexed { index, char ->
            delay(delayBetweenChars)
            displayedText += char
        }
        onAnimationComplete()
    }

    Text(
        text = displayedText,
        color = color,
        fontSize = fontSize.sp,
        modifier = modifier,
        textAlign = TextAlign.Justify,
        lineHeight = 24.sp
    )
}

@Composable
fun LoadingBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Загрузка... ${(progress * 100).toInt()}%",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(Gold)
                    .clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
fun HistoryDialog(
    history: List<String>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "📜 История выборов",
                color = Gold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (history.isEmpty()) {
                Text(
                    text = "Вы ещё не сделали ни одного выбора",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history.indices.toList()) { index ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = DarkSurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${index + 1}. ${history[index]}",
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = DarkBackground
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Закрыть")
            }
        },
        containerColor = DarkBackground,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠️",
            fontSize = 48.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Ошибка",
            color = Gold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = DarkBackground
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Повторить")
            }
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurface,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Назад")
            }
        }
    }
}
