
package org.arkikeskus.launcher.feature.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun FunaVoiceScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    var message by remember {
        mutableStateOf("Ngikulalele. Cindezela inkinobho.")
    }

    var recognizedText by remember {
        mutableStateOf("")
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val recognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    val recognitionIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zu-ZA")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "zu-ZA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    DisposableEffect(recognizer) {
        if (recognizer != null) {
            recognizer.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {
                        message = "Ngikulalele..."
                    }

                    override fun onBeginningOfSpeech() {
                        message = "Ngiyalalela..."
                    }

                    override fun onRmsChanged(rmsdB: Float) {}

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        message = "Ngicubungula lokho okushilo..."
                    }

                    override fun onError(error: Int) {
                        message = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH ->
                                "Angikuzwanga kahle. Zama futhi."

                            SpeechRecognizer.ERROR_NETWORK ->
                                "Inkinga yenethiwekhi. Hlola uxhumano."

                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                "Imvume yemakrofoni iyadingeka."

                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                                "Ngisasebenza. Zama futhi."

                            else ->
                                "Kube nenkinga. Zama futhi."
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        recognizedText = matches?.firstOrNull().orEmpty()

                        message = if (recognizedText.isNotBlank()) {
                            "Ngikuzwile:"
                        } else {
                            "Angikuzwanga kahle. Zama futhi."
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                        matches?.firstOrNull()?.let {
                            recognizedText = it
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                }
            )
        }

        onDispose {
            recognizer?.destroy()
        }
    }

    fun startListening() {
        if (recognizer == null) {
            message = "Le divayisi ayinayo isevisi yokubona inkulumo."
            return
        }

        recognizedText = ""
        message = "Ilungiselela ukulalela..."

        try {
            recognizer.startListening(recognitionIntent)
        } catch (exception: Exception) {
            message = "Ayikwazanga ukuqala ukulalela. Zama futhi."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted

        if (granted) {
            startListening()
        } else {
            message = "Sicela uvumele ukusebenzisa imakrofoni."
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("FUNA")

        Spacer(modifier = Modifier.height(16.dp))

        Text(message)

        Spacer(modifier = Modifier.height(16.dp))

        if (recognizedText.isNotBlank()) {
            Text(recognizedText)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (!hasPermission) {
                    permissionLauncher.launch(
                        Manifest.permission.RECORD_AUDIO
                    )
                } else {
                    startListening()
                }
            }
        ) {
            Text("FUNA - Khuluma")
        }
    }
}
