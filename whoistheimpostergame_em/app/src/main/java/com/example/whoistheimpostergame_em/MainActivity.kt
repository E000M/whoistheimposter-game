package com.example.whoistheimpostergame_em

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ImposterApp() }
    }
}

@Composable
fun ImposterApp() {
    var screen by remember { mutableStateOf("start") }
    var playersCount by remember { mutableStateOf(3) }
    var playerNames by remember { mutableStateOf(listOf<String>()) }
    var currentNameIndex by remember { mutableStateOf(0) }
    var selectedCategory by remember { mutableStateOf("Animals") }
    var timer by remember { mutableStateOf(2) }
    var imposterIndex by remember { mutableStateOf(0) }

    val bgColor = when (screen) {
        "start", "names", "settings" -> Color(0xFFFFD600)
        "game" -> Color(0xFFD50000)
        "end" -> Color(0xFFFFD600)
        else -> Color.White
    }

    Box(
        modifier = Modifier.fillMaxSize().background(bgColor)
    ) {

        when (screen) {

            "start" -> StartScreen {
                playersCount = it
                playerNames = List(it) { "" }
                currentNameIndex = 0
                screen = "names"
            }

            "names" -> NameInputScreen(
                index = currentNameIndex,
                total = playersCount,
                onNext = { name ->
                    val updated = playerNames.toMutableList()
                    updated[currentNameIndex] = name
                    playerNames = updated

                    if (currentNameIndex < playersCount - 1) {
                        currentNameIndex++
                    } else {
                        screen = "settings"
                    }
                }
            )

            "settings" -> SettingsScreen(
                selectedCategory = selectedCategory,
                timer = timer,
                onCategorySelect = { selectedCategory = it },
                onTimerChange = { timer = it },
                onStart = {
                    imposterIndex = playerNames.indices.random()
                    screen = "game"
                }
            )

            "game" -> GameScreen(
                players = playerNames,
                imposter = imposterIndex,
                selectedCategory = selectedCategory,
                onFinish = { screen = "end" }
            )

            "end" -> EndScreen {
                screen = "start"
            }
        }
    }
}

@Composable
fun StartScreen(onStart: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(id = R.drawable.elsa_martina),
            contentDescription = null,
            modifier = Modifier.size(240.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            "WHO IS THE IMPOSTER",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Players", fontWeight = FontWeight.Bold) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val num = input.toIntOrNull()
                if (num != null && num > 2) onStart(num)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("NEXT", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NameInputScreen(index: Int, total: Int, onNext: (String) -> Unit) {
    var name by remember(index) { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(34.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Enter name for Player ${index + 1}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (name.isNotBlank()) onNext(name)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("NEXT", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsScreen(
    selectedCategory: String,
    timer: Int,
    onCategorySelect: (String) -> Unit,
    onTimerChange: (Int) -> Unit,
    onStart: () -> Unit
) {

    val categories = listOf("Animals", "Food")

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "GAME SETTINGS",
            fontSize = 30.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Choose Category",
            fontSize = 20.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            categories.forEach { category ->
                val isSelected = category == selectedCategory

                Card(
                    onClick = { onCategorySelect(category) },
                    modifier = Modifier.weight(1f).height(60.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color.Black else Color.White
                    )
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            category,
                            color = if (isSelected) Color.White else Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            "Round Duration",
            fontSize = 20.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Text(
            "$timer min",
            fontSize = 28.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Button(onClick = { if (timer > 1) onTimerChange(timer - 1) }) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Button(onClick = { onTimerChange(timer + 1) }) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(60.dp))

        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("START GAME", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GameScreen(
    players: List<String>,
    imposter: Int,
    selectedCategory: String,
    onFinish: () -> Unit
) {

    var currentPlayer by remember { mutableStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var hiddenAgain by remember { mutableStateOf(false) }

    val words = when (selectedCategory) {
        "Animals" -> listOf("Dog", "Cat", "Lion", "Tiger")
        "Food" -> listOf("Pizza", "Burger", "Pasta", "Sushi")
        else -> listOf("Random")
    }

    val word = remember { words.random() }

    val mascotImage = if (currentPlayer % 2 == 0)
        R.drawable.elsa else R.drawable.martina

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            players[currentPlayer],
            fontSize = 30.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Image(
            painter = painterResource(id = mascotImage),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

                if (!revealed) {
                    Text("TAP TO REVEAL", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    if (currentPlayer == imposter) {
                        Text("IMPOSTER", color = Color.Red, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text(word, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            onClick = {
                when {
                    !revealed && !hiddenAgain -> revealed = true
                    revealed && !hiddenAgain -> {
                        revealed = false
                        hiddenAgain = true
                    }
                    hiddenAgain -> {
                        if (currentPlayer == players.lastIndex) {
                            onFinish()
                        } else {
                            currentPlayer++
                            hiddenAgain = false
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text(
                when {
                    !revealed && !hiddenAgain -> "REVEAL"
                    revealed -> "HIDE"
                    hiddenAgain && currentPlayer == players.lastIndex -> "START"
                    else -> "NEXT PLAYER"
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EndScreen(onRestart: () -> Unit) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFD600)),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.endscreen),
                contentDescription = null,
                modifier = Modifier.size(240.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "DISCUSSION TIME",
                color = Color.Black,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(55.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "PLAY AGAIN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
