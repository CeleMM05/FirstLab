package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.firstlab.ui.theme.FirstLabTheme

class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirstLabTheme {
                LauncherScreen { userName ->
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra(MainActivity.NAME_KEY, userName)
                    startActivity(intent)
                }
            }
        }
    }
}

@Composable
fun LauncherScreen(onPlayClick: (String) -> Unit) {
    var username by remember { mutableStateOf(TextFieldValue("")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(24.dp))
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.enter_username)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onPlayClick(username.text.ifEmpty { "Jugador" }) }
        ) {
            Text(text = stringResource(id = R.string.play_button))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLauncher() {
    FirstLabTheme {
        LauncherScreen {}
    }
}
