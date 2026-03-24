package com.ohuang.composeapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ohuang.composeapp.Util.FingerprintUtil
import com.ohuang.composeapp.Util.Sys
import com.ohuang.composeapp.dialog.FingerprintVerifyDialog
import com.example.util.base_util.SPUtil

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlueAppTheme {
                AuthAppNavigation(
                    onLoginSuccess = {
                        startActivity(Intent(this, ListActivity::class.java))
                        finish()
                    },
                    onForgetPassword = {
                        val time = System.currentTimeMillis()
                        SPUtil.put(this, "time", time)
                        SPUtil.put(this, "isLock", true)
                        finish()
                    }

                )
            }
        }
    }
}

@Composable
fun AuthAppNavigation(
    onLoginSuccess: () -> Unit,
    onForgetPassword: () -> Unit

) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(getInitialScreen(context)) }

    when (currentScreen) {
        "SetPassword" -> {
            SetPasswordScreen(
                onPasswordSet = { password ->
                    SPUtil.put(context, "password", password)
                    currentScreen = "Login"
                }
            )
        }
        "Login" -> {
            LoginScreen(
                onLoginSuccess = onLoginSuccess,
                onForgetPassword = onForgetPassword

            )
        }
        "Lock" -> {
            LockScreen(
                onUnlock = {
                    SPUtil.put(context, "isLock", false)
                    onLoginSuccess()
                }
            )
        }
    }
}

fun getInitialScreen(context: Context): String {
    val password = SPUtil.get(context, "password", "") as String
    if (password.isEmpty()) {
        return "SetPassword"
    } else {
        val isLock = SPUtil.get(context, "isLock", false) as Boolean
        if (!isLock) {
            return "Login"
        } else {
            val time = SPUtil.get(context, "time", 0L) as Long
            if (System.currentTimeMillis() > time + 3600 * 1000 * 24) {
                SPUtil.put(context, "password", "")
                SPUtil.put(context, "isLock", false)
                return "SetPassword"
            } else {
                return "Lock"
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgetPassword: () -> Unit

) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showForgetDialog by remember { mutableStateOf(false) }
    var showFingerprintDialog by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("登录") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.mipmap.icon_hj),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (Sys.fingerprintType == 0) {
                            showFingerprintDialog = true
                        } else {
                            Toast.makeText(context, "指纹登录未开启", Toast.LENGTH_SHORT).show()
                        }
                    }
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    error = null
                },
                label = { Text("密码") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Image(
                            painter = painterResource(id = if (showPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                isError = error != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (password.isEmpty()) {
                        error = "密码不能为空"
                        return@Button
                    }
                    val savedPassword = SPUtil.get(context, "password", "") as String
                    if (password != savedPassword) {
                        error = "密码错误"
                        return@Button
                    }
                    onLoginSuccess()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("登录")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { showForgetDialog = true }) {
                    Text("忘记密码")
                }
                TextButton(onClick = {
                    if (Sys.fingerprintType == 0) {
                        showFingerprintDialog = true
                    } else {
                        Toast.makeText(context, "指纹登录未开启", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("指纹登录")
                }
            }
        }
    }

    // 显示指纹验证弹窗
    if (showFingerprintDialog) {
        FingerprintVerifyDialog(
            onDismiss = { 
                showFingerprintDialog = false
            },
            onSuccess = {
                Toast.makeText(context, "指纹验证成功", Toast.LENGTH_SHORT).show()
                onLoginSuccess()
            },
            onFailure = {
                Toast.makeText(context, "指纹验证失败", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showForgetDialog) {
        AlertDialog(
            onDismissRequest = { showForgetDialog = false },
            title = { Text("忘记密码") },
            text = { Text("本应用将在24小时内进行锁定状态,锁定期结束才可以重新设定密码，是否开始锁定?") },
            confirmButton = {
                TextButton(onClick = { 
                    showForgetDialog = false
                    onForgetPassword()
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgetDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetPasswordScreen(onPasswordSet: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("设置密码") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.mipmap.icon_hj),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    error = null
                },
                label = { Text("密码") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Image(
                            painter = painterResource(id = if (showPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { 
                    confirmPassword = it
                    error = null
                },
                label = { Text("确认密码") },
                visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                        Image(
                            painter = painterResource(id = if (showConfirmPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                            contentDescription = if (showConfirmPassword) "隐藏密码" else "显示密码",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                isError = error != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (password.isEmpty()) {
                        error = "密码不能为空"
                        return@Button
                    }
                    if (password != confirmPassword) {
                        error = "两次密码输入不一致"
                        return@Button
                    }
                    onPasswordSet(password)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("确定")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    onUnlock: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var remainingTimeText by remember { mutableStateOf("") }
    var showFingerprintDialog by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val time = SPUtil.get(context, "time", 0L) as Long
        val t = System.currentTimeMillis()
        if (time + 3600 * 1000 * 24 > t) {
            val l = (time + 3600 * 1000 * 24 - t) / 1000
            remainingTimeText = "${l / 3600}小时${(l % 3600) / 60}分钟后可重置密码"
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("锁定中") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(remainingTimeText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(16.dp))
            
            Image(
                painter = painterResource(id = R.mipmap.icon_hj),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (Sys.fingerprintType == 0) {
                            showFingerprintDialog = true
                        } else {
                            Toast.makeText(context, "指纹登录未开启", Toast.LENGTH_SHORT).show()
                        }
                    }
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    error = null
                },
                label = { Text("密码") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Image(
                            painter = painterResource(id = if (showPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                isError = error != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (password.isEmpty()) {
                        error = "密码不能为空"
                        return@Button
                    }
                    val savedPassword = SPUtil.get(context, "password", "") as String
                    if (password != savedPassword) {
                        error = "密码错误"
                        return@Button
                    }
                    onUnlock()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("解除锁定")
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = {
                if (Sys.fingerprintType == 0) {
                    showFingerprintDialog = true
                } else {
                    Toast.makeText(context, "指纹登录未开启", Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("使用指纹解除锁定")
            }
        }
    }

    // 显示指纹验证弹窗
    if (showFingerprintDialog) {
        FingerprintVerifyDialog(
            onDismiss = {
                showFingerprintDialog = false
            },
            onSuccess = {
                Toast.makeText(context, "已解除锁定", Toast.LENGTH_SHORT).show()
                onUnlock()
            },
            onFailure = {
                Toast.makeText(context, "指纹验证失败", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
