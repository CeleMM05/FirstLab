package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.firstlab.ui.theme.FirstLabTheme

class EndGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra(MainActivity.NAME_KEY) ?: "Jugador"
        val score = intent.getIntExtra(MainActivity.SCORE_KEY, 0)
        val level = intent.getIntExtra(MainActivity.LEVEL_KEY, 0)
        val endedByButton = intent.getBooleanExtra(MainActivity.END_BY_BUTTON, false)

        setContent {
            FirstLabTheme {
                EndGameScreen(name, score, level, endedByButton)
            }
        }
    }
}

@Composable
fun EndGameScreen(name: String, score: Int, level: Int, endedByButton: Boolean) {
    val message = if (!endedByButton)
        stringResource(R.string.level10_congrats)
    else
        stringResource(R.string.end_button_message)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))
        Image(
            painter = painterResource(id = R.drawable.trophy),
            contentDescription = "End Image",
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Puntuación del jugador $name")
                putExtra(Intent.EXTRA_TEXT, "El jugador $name ha obtenido una puntuación de $score puntos y ha alcanzado el nivel $level.")
            }
            it.context.startActivity(Intent.createChooser(sendIntent, "Enviar datos..."))
        }) {
            Text(stringResource(R.string.send_data_button))
        }
    }
}
