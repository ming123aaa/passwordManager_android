package com.ohuang.composeapp

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.Ohuang.ilivedata.LiveDataBus
import com.ohuang.composeapp.db.AppDatabase
import com.ohuang.composeapp.db.UserBean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PsdActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val isAdd = intent.getBooleanExtra("isAdd", false)

        // If editing, the UserBean is passed via LiveDataBus
        var editUserBean: UserBean? = null
        if (!isAdd) {
            editUserBean = LiveDataBus.get().with("startPsdActivity", UserBean::class.java).value
        }

        setContent {
            BlueAppTheme {
                PsdScreen(
                    isAdd = isAdd,
                    initialUserBean = editUserBean,
                    onSave = { user ->
                        saveUser(user, isAdd)
                    },
                    onDelete = { user ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            val dao = AppDatabase.getInstance(this@PsdActivity).userDao
                            dao.deleteUserBean(UserBean(user.id))
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@PsdActivity, "删除成功", Toast.LENGTH_SHORT)
                                    .show()
                                finish()
                            }
                        }
                    },
                    onBack = { finish() }
                )
            }
        }
    }

    private fun saveUser(user: UserBean, isAdd: Boolean) {


        lifecycleScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(this@PsdActivity).userDao
            if (isAdd) {
                dao.insertUserBean(user)
            } else {
                dao.updateUserBean(user)
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(this@PsdActivity, "保存成功", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PsdScreen(
    isAdd: Boolean,
    initialUserBean: UserBean?,
    onSave: (UserBean) -> Unit,
    onDelete: (UserBean) -> Unit,
    onBack: () -> Unit
) {

    var name by remember { mutableStateOf(initialUserBean?.name ?: "") }
    var username by remember { mutableStateOf(initialUserBean?.username ?: "") }
    var password by remember { mutableStateOf(initialUserBean?.password ?: "") }
    var url by remember { mutableStateOf(initialUserBean?.url ?: "") }
    var content by remember { mutableStateOf(initialUserBean?.content ?: "") }
    var secretKey by remember { mutableStateOf(initialUserBean?.secretKey ?: "") }

    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAdd) "添加密码" else "编辑密码") },
                navigationIcon = {
                    Row {

                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (!isAdd) {
                        TextButton(onClick = {
                            showDeleteConfirm = true
                        }) {
                            Text("删除", color = Color.Red)
                        }
                    }
                    TextButton(onClick = {
                        if (name.isBlank()) {
                            errorMessage = "标题不能为空"
                            showErrorDialog = true
                            return@TextButton
                        }

                        val user = initialUserBean ?: UserBean()
                        user.name = name.ifEmpty { "标题" }
                        user.username = username
                        user.password = password
                        user.url = url
                        user.content = content
                        user.secretKey = secretKey
                        onSave(user)
                    }) {
                        Text("保存", color = MaterialTheme.colorScheme.primary)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("标题 (如: 某某银行)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("账号/邮箱/手机号 *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码 *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("网址 (可选)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = secretKey,
                onValueChange = { secretKey = it },
                label = { Text("2FA Auth Key (可选)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("备注信息 (可选)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                maxLines = Int.MAX_VALUE,
                minLines = 3
            )
        }
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
            title = { Text("提示") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("确定")
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除") },
            text = { Text("是否删除该账号？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    initialUserBean?.let { onDelete(it) }
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
}
