package com.ohuang.composeapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ohuang.composeapp.Util.TOTP

class Get2FACodeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val name = intent.getStringExtra("name") ?: "Unknown"
        val secretKey = intent.getStringExtra("secretKey") ?: ""

        setContent {
            BlueAppTheme {
                Get2FAScreen(
                    name = name,
                    secretKey = secretKey,
                    onBack = { finish() }
                )
            }
        }
    }

    companion object {
        fun start(context: Context, name: String?, secretKey: String?) {
            val intent = Intent(context, Get2FACodeActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("secretKey", secretKey)
            context.startActivity(intent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Get2FAScreen(
    name: String,
    secretKey: String,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("------") }
    var progress by remember { mutableStateOf(1f) }
    val context = LocalContext.current

    LaunchedEffect(secretKey) {
        val handler = Handler(Looper.getMainLooper())
        val updateRunnable = object : Runnable {
            override fun run() {
                val time = System.currentTimeMillis()
                val remainingSeconds = 30 - ((time / 1000) % 30)
                progress = remainingSeconds / 30f

                if (secretKey.isNotEmpty()) {
                    try {
                        val generatedCode = TOTP.generateTOTP(secretKey)
                        // Pad with leading zeros if necessary
                        code = generatedCode.toString().padStart(6, '0')
                    } catch (e: Exception) {
                        code = "Error"
                    }
                }

                handler.postDelayed(this, 1000)
            }
        }
        handler.post(updateRunnable)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("两步验证 (2FA)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = code,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 8.sp,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (code != "------" && code != "Error") {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("2FA Code", code)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "验证码已复制", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(48.dp)
            ) {
                Image(
                    painter = painterResource(R.mipmap.icon_copy),
                    contentDescription = "复制",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "复制验证码",
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "这组验证码会自动刷新并生效",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
