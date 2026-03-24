package com.ohuang.composeapp

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.Ohuang.ilivedata.LiveDataBus
import com.Ohuang.ilivedata.MyLiveData
import com.ohuang.composeapp.db.UserBean
import com.example.util.base_util.ClipboardUtils
import java.util.regex.Pattern

class ShowPsdActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userBean = MyLiveData.getInstance().with("showPsd", UserBean::class.java).value

        setContent {
            BlueAppTheme {
                if (userBean != null) {
                    ShowPsdScreen(
                        userBean = userBean,
                        onBack = { finish() },
                        onGoTo2FA = {
                            Get2FACodeActivity.start(this, userBean.name, userBean.secretKey)
                        },
                        onGoToEdit = {
                            LiveDataBus.get().with("startPsdActivity", UserBean::class.java)
                                .postValue(userBean)
                            val intent = Intent(this, PsdActivity::class.java)
                            intent.putExtra("isAdd", false)
                            startActivity(intent)
                            finish()
                        }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("读取数据失败")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowPsdScreen(
    userBean: UserBean,
    onBack: () -> Unit,
    onGoTo2FA: () -> Unit,
    onGoToEdit: () -> Unit
) {
    val context = LocalContext.current
    var showPassword by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(userBean.name ?: "账号详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        onGoToEdit()
                    }) {
                        Text("编辑", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusManager.clearFocus()
                    }
                },
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DetailItem(
                label = "标题",
                value = userBean.name ?: "",
                copyable = true
            )

            DetailItem(
                label = "账号/邮箱/手机号",
                value = userBean.username ?: "",
                copyable = true
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "密码",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val displayPwd = if (showPassword) userBean.password ?: "" else "********"
                    Text(
                        text = displayPwd,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Image(
                            painter = painterResource(id = if (showPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    TextButton(onClick = {
                        ClipboardUtils.copyText(userBean.password, context)
                        Toast.makeText(context, "已复制密码", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("复制")
                    }
                }
                Divider()
            }

            if (!userBean.url.isNullOrEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "绑定网址",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SelectionContainer {
                            Text(
                                text = userBean.url!!,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        var url = userBean.url!!
                                        if (!url.startsWith("http://") && !url.startsWith("https://")) {
                                            url = "http://$url"
                                        }
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(
                                                context,
                                                "无法打开该链接",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                    Divider()
                }
            }

            if (!userBean.secretKey.isNullOrEmpty()) {
                Button(
                    onClick = onGoTo2FA,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("查看 2FA 验证码")
                }
            }

            if (!userBean.content.isNullOrEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "备注",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SelectionContainer {
                        UrlClickableText(
                            text = userBean.content ?: "",
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Divider()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {

                Spacer(modifier = Modifier.width(4.dp))

            }
        }
    }
}

@Composable
fun UrlClickableText(text: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val annotatedText = buildAnnotatedString {
        append(text)

        // 识别 URL
        val urlPattern = Pattern.compile(
            "((http|https)://)?[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/[\\w\\-./?%&=]*)?"
        )
        val urlMatcher = urlPattern.matcher(text)
        while (urlMatcher.find()) {
            val url = urlMatcher.group()
            if (url.startsWith("http://") || url.startsWith("https://")) {
                addStringAnnotation(
                    tag = "URL",
                    annotation = url,
                    start = urlMatcher.start(),
                    end = urlMatcher.end()
                )
                addStyle(
                    style = SpanStyle(
                        color = BlueSecondary,
                        textDecoration = TextDecoration.Underline
                    ),
                    start = urlMatcher.start(),
                    end = urlMatcher.end()
                )
            }
        }
    }
    ClickableText(
        modifier = modifier,
        text = annotatedText,
        style = MaterialTheme.typography.bodyLarge,
        onClick = { offset ->
            annotatedText.getStringAnnotations("URL", offset, offset)
                .firstOrNull()?.let { annotation ->
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(annotation.item))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "无法打开该链接", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    )


}

@Composable
fun DetailItem(label: String, value: String, copyable: Boolean = true) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (copyable && value.isNotEmpty()) {
                TextButton(onClick = {
                    ClipboardUtils.copyText(value, context)
                    Toast.makeText(context, "已复制 $label", Toast.LENGTH_SHORT).show()
                }) {
                    Text("复制")
                }
            }
        }
        Divider()
    }
}
