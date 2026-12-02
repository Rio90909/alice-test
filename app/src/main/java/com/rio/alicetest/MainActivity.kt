package com.rio.alicetest

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Alice Test v1 scaffold.
 *
 * Test-only app, separate from Amelia. Purpose: prove Alice voice replying
 * and the 3D model on Rio's phone, then import proven parts into Amelia.
 *
 * Honest v1 scope:
 * - Test Voice plays the bundled chosen-voice sample if it is in the APK.
 * - Talk/Stop is UI state only; microphone + brain are not wired yet.
 * - Speak is a stub: it checks the saved key and reports plainly that
 *   ElevenLabs streaming is the next step. No fake success anywhere.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AliceTestScreen()
                }
            }
        }
    }
}

@Composable
fun AliceTestScreen() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Ready. Alice Test v1.0 — voice + 3D test only.") }
    var talking by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("Rio, I am here with you. Stay calm and listen to me.") }
    var elevenLabsInput by remember { mutableStateOf("") }
    var geminiInput by remember { mutableStateOf("") }
    var elevenLabsSaved by remember { mutableStateOf(KeyVault.has(context, KeyVault.ELEVENLABS)) }
    var geminiSaved by remember { mutableStateOf(KeyVault.has(context, KeyVault.GEMINI)) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    fun playBundledSample() {
        // Sample is optional in the APK: res/raw/alice_voice_sample.mp3
        val resId = context.resources.getIdentifier(
            "alice_voice_sample", "raw", context.packageName
        )
        if (resId == 0) {
            status = "No bundled voice sample in this APK yet. " +
                "Add res/raw/alice_voice_sample.mp3 (upload via GitHub website) and rebuild."
            return
        }
        try {
            player?.release()
            val mp = MediaPlayer.create(context, resId)
            if (mp == null) {
                status = "Bundled sample found but could not play it."
                return
            }
            player = mp
            mp.setOnCompletionListener { status = "Sample finished. That is Alice chosen Voice 3." }
            mp.start()
            status = "Playing bundled Alice voice sample (chosen Voice 3)..."
        } catch (e: Exception) {
            status = "Could not play sample: ${e.message ?: "unknown error"}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Alice Test", fontSize = 30.sp)
        Text(
            "Test only — voice replying + 3D model. Proven parts move into Amelia later.",
            fontSize = 14.sp,
            color = Color(0xFFB8B8C8)
        )

        Spacer(Modifier.height(18.dp))

        // Big Alice placeholder area: GLB renderer lands here later.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(Color(0xFF1B1026), RoundedCornerShape(20.dp))
                .border(2.dp, Color(0xFFFF5FA2), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ALICE", fontSize = 42.sp, color = Color(0xFFFF8FBE))
                Spacer(Modifier.height(8.dp))
                Text(
                    "3D model placeholder\nReady for GLB import:\nassets/models/alice.glb",
                    textAlign = TextAlign.Center,
                    color = Color(0xFFE8DFF2),
                    fontSize = 15.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Status", fontSize = 16.sp, color = Color(0xFFFF8FBE))
        Text(status, fontSize = 15.sp)

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { playBundledSample() }, modifier = Modifier.weight(1f)) {
                Text("Test Voice")
            }
            Button(
                onClick = {
                    talking = !talking
                    status = if (talking) {
                        "Talk ON (UI test only). Microphone + brain not wired in v1 yet."
                    } else {
                        "Talk OFF. Stopped."
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (talking) "Stop" else "Talk")
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Reply test", fontSize = 18.sp, color = Color(0xFFFF8FBE))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = replyText,
            onValueChange = { replyText = it },
            label = { Text("Text Alice should say") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                status = when {
                    replyText.isBlank() ->
                        "Type some text first, then tap Speak."
                    !elevenLabsSaved ->
                        "No ElevenLabs key saved yet. Paste your key below and tap Save. " +
                            "Nothing was sent, no credits used."
                    else ->
                        "ElevenLabs key is saved (encrypted). Streaming voice is not wired " +
                            "in v1 scaffold yet — that is the next build step. Nothing was sent."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Speak")
        }

        Spacer(Modifier.height(26.dp))
        Text("Settings — API keys", fontSize = 18.sp, color = Color(0xFFFF8FBE))
        Text(
            "Keys are saved encrypted on this phone only (Android Keystore AES-256-GCM). " +
                "Never put keys in GitHub or chat.",
            fontSize = 13.sp,
            color = Color(0xFFB8B8C8)
        )

        Spacer(Modifier.height(14.dp))
        Text(
            "ElevenLabs key: " + if (elevenLabsSaved) "saved ✓" else "not saved",
            fontSize = 15.sp
        )
        OutlinedTextField(
            value = elevenLabsInput,
            onValueChange = { elevenLabsInput = it },
            label = { Text("Paste ElevenLabs key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                if (elevenLabsInput.isBlank()) {
                    status = "Paste the ElevenLabs key first."
                } else {
                    KeyVault.save(context, KeyVault.ELEVENLABS, elevenLabsInput.trim())
                    elevenLabsInput = ""
                    elevenLabsSaved = true
                    status = "ElevenLabs key saved encrypted on this phone."
                }
            }) { Text("Save") }
            OutlinedButton(onClick = {
                KeyVault.clear(context, KeyVault.ELEVENLABS)
                elevenLabsSaved = false
                status = "ElevenLabs key removed from this phone."
            }) { Text("Clear") }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "Gemini key: " + if (geminiSaved) "saved ✓" else "not saved",
            fontSize = 15.sp
        )
        OutlinedTextField(
            value = geminiInput,
            onValueChange = { geminiInput = it },
            label = { Text("Paste Gemini key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                if (geminiInput.isBlank()) {
                    status = "Paste the Gemini key first."
                } else {
                    KeyVault.save(context, KeyVault.GEMINI, geminiInput.trim())
                    geminiInput = ""
                    geminiSaved = true
                    status = "Gemini key saved encrypted on this phone."
                }
            }) { Text("Save") }
            OutlinedButton(onClick = {
                KeyVault.clear(context, KeyVault.GEMINI)
                geminiSaved = false
                status = "Gemini key removed from this phone."
            }) { Text("Clear") }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "Voice cache plan: every sentence Alice speaks is saved in app storage " +
                "(files/voice-cache/, file name = hash of voice + text). Same sentence " +
                "again = play saved audio, zero ElevenLabs credits.",
            fontSize = 13.sp,
            color = Color(0xFFB8B8C8)
        )
        Spacer(Modifier.height(24.dp))
    }
}
