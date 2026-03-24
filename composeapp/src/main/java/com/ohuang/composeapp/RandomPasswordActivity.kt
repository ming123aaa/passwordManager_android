package com.ohuang.composeapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.base_util.ClipboardUtils
import kotlin.random.Random

class RandomPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlueAppTheme {
                RandomPasswordScreen({
                    finish()
                })
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomPasswordScreen(goBack: () -> Unit) {
    val context = LocalContext.current
    var passwordLength by remember { mutableStateOf(12) }
    var includeUppercase by remember { mutableStateOf(true) }
    var includeLowercase by remember { mutableStateOf(true) }
    var includeNumbers by remember { mutableStateOf(true) }
    var includeSymbols by remember { mutableStateOf(true) }
    var generatedPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("随机密码生成") },
                navigationIcon = {
                    IconButton(onClick = { goBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 密码长度设置
            Column {
                Text("密码长度: $passwordLength", fontWeight = FontWeight.Bold)
                Slider(
                    value = passwordLength.toFloat(),
                    onValueChange = { passwordLength = it.toInt() },
                    valueRange = 4f..20f,
                    steps = 16,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 密码选项设置
            Column {
                Text("密码选项", fontWeight = FontWeight.Bold)
                CheckboxRow("包含大写字母", includeUppercase) { includeUppercase = it }
                CheckboxRow("包含小写字母", includeLowercase) { includeLowercase = it }
                CheckboxRow("包含数字", includeNumbers) { includeNumbers = it }
                CheckboxRow("包含特殊符号", includeSymbols) { includeSymbols = it }
            }

            // 生成密码按钮
            Button(
                onClick = {
                    if (!includeUppercase && !includeLowercase && !includeNumbers && !includeSymbols) {
                        Toast.makeText(context, "请至少选择一种字符类型", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    generatedPassword = generatePassword(
                        passwordLength,
                        includeUppercase,
                        includeLowercase,
                        includeNumbers,
                        includeSymbols
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("生成密码")
            }

            // 生成的密码显示
            if (generatedPassword.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable {
                                ClipboardUtils.copyText(generatedPassword, context)
                                Toast.makeText(context, "已复制到粘贴板", Toast.LENGTH_SHORT).show()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = generatedPassword,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Medium
                        )

                        Image(
                            painter = painterResource(R.mipmap.icon_copy),
                            modifier = Modifier.size(25.dp), contentDescription = "复制"
                        )


                    }
                }
            }
        }
    }
}

@Composable
fun CheckboxRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

fun generatePassword(
    length: Int,
    includeUppercase: Boolean,
    includeLowercase: Boolean,
    includeNumbers: Boolean,
    includeSymbols: Boolean
): String {
    val uppercaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lowercaseChars = "abcdefghijklmnopqrstuvwxyz"
    val numberChars = "0123456789"
    val symbolChars = "!@#$%^&*()_-+=[]{}|;:,.<>?"

    var charSet = ""
    if (includeUppercase) charSet += uppercaseChars
    if (includeLowercase) charSet += lowercaseChars
    if (includeNumbers) charSet += numberChars
    if (includeSymbols) charSet += symbolChars

    val random = Random
    return (1..length)
        .map { charSet[random.nextInt(charSet.length)] }
        .joinToString("")
}