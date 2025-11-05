package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.firstlab.ui.theme.FirstLabTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {
        const val TAG = "MainActivity"
        const val SCORE_KEY = "score"
        const val LEVEL_KEY = "level"
        const val NAME_KEY = "name"
        const val END_BY_BUTTON = "endByButton"
    }

    private var name: String = ""
    private var score: Int = 0
    private var level: Int = 0

    private val incrementScoreAndLevel: () -> Map<String, Int> = {
        val increment = if (level <= 0) 1 else (1..level).random()
        score += increment
        level = score / 10
        mapOf(SCORE_KEY to score, LEVEL_KEY to level)
    }

    private val decrementScoreAndLevel: () -> Map<String, Int> = {
        val decrement = if (level <= 0) 2 else 2 * level
        score -= decrement
        if (score < 0) score = 0
        level = score / 10
        mapOf(SCORE_KEY to score, LEVEL_KEY to level)
    }

    private fun goToEndGameActivity(endByButton: Boolean = false) {
        val intent = Intent(this, EndGameActivity::class.java)
        intent.putExtra(SCORE_KEY, score)
        intent.putExtra(LEVEL_KEY, level)
        intent.putExtra(NAME_KEY, name)
        intent.putExtra(END_BY_BUTTON, endByButton)
        startActivity(intent)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        name = intent.getStringExtra(NAME_KEY) ?: getString(R.string.default_username)

        enableEdgeToEdge()
        setContent {
            FirstLabTheme {
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(stringResource(R.string.app_name)) }
                        )
                    }
                ) { innerPadding ->
                    GameStateDisplay(
                        name = name,
                        initScore = score,
                        initLevel = level,
                        modifier = Modifier.padding(innerPadding),
                        onIncButtonClick = incrementScoreAndLevel,
                        onDecButtonClick = decrementScoreAndLevel,
                        onEndGameButtonClick = { goToEndGameActivity(true) },
                        onLevel10Reached = { goToEndGameActivity(false) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameStateDisplay(
    name: String,
    initScore: Int,
    initLevel: Int,
    modifier: Modifier = Modifier,
    onIncButtonClick: () -> Map<String, Int>,
    onDecButtonClick: () -> Map<String, Int>,
    onEndGameButtonClick: () -> Unit,
    onLevel10Reached: () -> Unit
) {
    var score by remember { mutableIntStateOf(initScore) }
    var level by remember { mutableIntStateOf(initLevel) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) { Text(text = stringResource(R.string.hello_user, name)) }

            val bgColor = when (level) {
                in 0..2 -> colorResource(R.color.level_low)
                in 3..6 -> colorResource(R.color.level_medium)
                else -> colorResource(R.color.level_high)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(bgColor)
                        .padding(8.dp)
                ) {
                    Text("${stringResource(R.string.score_label)}: $score")
                    Text("${stringResource(R.string.level_label)}: $level")
                }

                Column(
                    modifier = Modifier
                        .weight(2f)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StandardButton(stringResource(R.string.increase_score)) {
                        val result = onIncButtonClick()
                        score = result[MainActivity.SCORE_KEY]!!
                        level = result[MainActivity.LEVEL_KEY]!!

                        if (level == 5) {
                            Toast.makeText(context, "¡Vas en buen camino!", Toast.LENGTH_SHORT).show()
                        }
                        if (level >= 10) onLevel10Reached()
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    StandardButton(stringResource(R.string.decrease_score)) {
                        val result = onDecButtonClick()
                        score = result[MainActivity.SCORE_KEY]!!
                        level = result[MainActivity.LEVEL_KEY]!!
                        if (score == 0) scope.launch {
                            snackbarHostState.showSnackbar("Tu puntuación ha llegado a 0 😢")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                StandardButton(stringResource(R.string.end_game)) { showDialog = true }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirmación") },
            text = { Text("¿Seguro que quieres terminar el juego?") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onEndGameButtonClick()
                }) { Text("Sí") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("No") }
            }
        )
    }
}

@Composable
fun StandardButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick) { Text(label, modifier = modifier) }
}
