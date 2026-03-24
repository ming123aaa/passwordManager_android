package com.ohuang.composeapp.dialog

import android.hardware.fingerprint.FingerprintManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ohuang.composeapp.R
import com.ohuang.composeapp.Util.FingerprintUtil
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun FingerprintVerifyDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    onFailure: () -> Unit
) {
    var message by remember { mutableStateOf("请验证指纹") }
    val context = LocalContext.current
    val fingerprintUtil = remember { FingerprintUtil(context) }
    var isSuccess by remember { mutableStateOf(false) }

    // 启动指纹验证
    LaunchedEffect(Unit) {
        if (!fingerprintUtil.supportFingerprint()) {
            message = "不支持指纹识别"
            delay(1000)
            onDismiss()
            onFailure()
            return@LaunchedEffect
        }

        fingerprintUtil.startListening(object : FingerprintManager.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                super.onAuthenticationError(errorCode, errString)
                message = errString?.toString() ?: "验证错误"
                // 错误时不立即关闭，让用户再试一次
            }

            override fun onAuthenticationHelp(helpCode: Int, helpString: CharSequence?) {
                super.onAuthenticationHelp(helpCode, helpString)
                message = helpString?.toString() ?: "请验证指纹"
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                message = "验证失败，请再试一次"
            }

            override fun onAuthenticationSucceeded(result: FingerprintManager.AuthenticationResult?) {
                super.onAuthenticationSucceeded(result)
                message = "验证成功"
                isSuccess = true
                onDismiss()
                onSuccess()

            }
        })
    }

    // 确保弹窗关闭时停止监听
    DisposableEffect(Unit) {
        onDispose {
            fingerprintUtil.stopListening()
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isSuccess) {
                fingerprintUtil.stopListening()
                onDismiss()
                onFailure()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            modifier = Modifier
                .width(300.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 指纹图标
                Image(
                    painter = painterResource(id = R.mipmap.img_fingerprint),
                    contentDescription = "指纹图标",
                    modifier = Modifier.size(96.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 提示信息
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 取消按钮
                Button(
                    onClick = {
                        fingerprintUtil.stopListening()
                        if (!isSuccess) {
                            onDismiss()
                            onFailure()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("取消")
                }
            }
        }
    }
}
