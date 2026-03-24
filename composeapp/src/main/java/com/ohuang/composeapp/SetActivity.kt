package com.ohuang.composeapp

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ohuang.composeapp.Util.DESUtil
import com.ohuang.composeapp.Util.Sys
import com.ohuang.composeapp.Util.TimeUtil
import com.ohuang.composeapp.db.AppDatabase
import com.ohuang.composeapp.db.UserBean
import com.example.util.base_util.SPUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class SetActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlueAppTheme {
                SetScreen(
                    onBack = { finish() },
                    onChangePassword = {
                        SPUtil.put(this, "password", "")
                        Toast.makeText(this, "已重置主密码，下次启动需重新设置", Toast.LENGTH_LONG).show()
                    },
                    exportData = { password ->
                        exportDataTask(password)
                    },
                    exportHtml = {
                        exportHtmlTask()
                    },
                    exportCsv = {
                        exportCsvTask()
                    },
                    importData = { uri, password ->
                        importDataTask(uri, password)
                    }
                )
            }
        }
    }

    private fun getKey(s: String?): String {
        val key0 = "ohuangyyds"
        if (s.isNullOrEmpty()) return key0
        if (s.length >= 8) return s.substring(0, 8)
        val l = s.length
        return s.substring(0, l) + key0.substring(0, 8 - l)
    }

    private fun exportDataTask(inputPassword: String?) {
        val key = getKey(inputPassword)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val list = AppDatabase.getInstance(this@SetActivity).userDao.loadAllUserBean()
                if (list.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "没有数据可导出", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                val json = Gson().toJson(list)
                val writeByte = DESUtil.DESEncrypt(key, json)
                
                val timeStamp = System.currentTimeMillis()
                val date = TimeUtil.stampToDate(timeStamp.toString()).replace(Regex("[^0-9a-zA-Z]"), "")
                val fileName = "psd_$date.txt"

                val success = saveFileToDownload(fileName, writeByte, "text/plain")
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(this@SetActivity, "导出成功: Download/passwordManager/$fileName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@SetActivity, "导出失败", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SetActivity, "导出发生错误: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportHtmlTask() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val list = AppDatabase.getInstance(this@SetActivity).userDao.loadAllUserBean()
                if (list.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "没有数据可导出", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                val html = StringBuilder()
                html.append("<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"utf-8\">\n<title>Password Manager</title>\n</head>\n<body>\n<table border=\"1\" cellspacing=\"0\" align=\"center\">\n")
                html.append("<tr><td>名称</td><td>账号</td><td>密码</td><td>地址</td><td>内容</td><td>SecretKey</td></tr>\n")
                
                for (user in list) {
                    html.append("<tr>\n")
                    html.append("<td>${user.name?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("<td>${user.username?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("<td>${user.password?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("<td>${user.url?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("<td>${user.content?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("<td>${user.secretKey?.replace("\n", "<br/>") ?: ""}</td>\n")
                    html.append("</tr>\n")
                }
                html.append("</table>\n</body>\n</html>")

                val writeByte = html.toString().toByteArray()
                val timeStamp = System.currentTimeMillis()
                val date = TimeUtil.stampToDate(timeStamp.toString()).replace(Regex("[^0-9a-zA-Z]"), "")
                val fileName = "psd_$date.html"

                val success = saveFileToDownload(fileName, writeByte, "text/html")
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(this@SetActivity, "HTML导出成功: Download/passwordManager/$fileName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@SetActivity, "导出失败", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SetActivity, "导出错误: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun exportCsvTask() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val list = AppDatabase.getInstance(this@SetActivity).userDao.loadAllUserBean()
                if (list.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "没有数据可导出", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                val csv = StringBuilder()
                // Append BOM so Excel reads UTF-8 correctly
                csv.append("\uFEFF")
                csv.append("名称,账号,密码,网址,内容,secretKey\n")
                
                for (user in list) {
                    val name = escapeCsv(user.name)
                    val username = escapeCsv(user.username)
                    val password = escapeCsv(user.password)
                    val url = escapeCsv(user.url)
                    val content = escapeCsv(user.content)
                    val secretKey = escapeCsv(user.secretKey)
                    csv.append("$name,$username,$password,$url,$content,$secretKey\n")
                }

                val writeByte = csv.toString().toByteArray(Charsets.UTF_8)
                val timeStamp = System.currentTimeMillis()
                val date = TimeUtil.stampToDate(timeStamp.toString()).replace(Regex("[^0-9a-zA-Z]"), "")
                val fileName = "psd_$date.csv"

                val success = saveFileToDownload(fileName, writeByte, "text/csv")
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(this@SetActivity, "CSV表格导出成功: Download/passwordManager/$fileName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@SetActivity, "导出失败", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SetActivity, "导出错误: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun escapeCsv(value: String?): String {
        if (value.isNullOrEmpty()) return ""
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun importDataTask(uri: Uri, inputPassword: String?) {
        val key = getKey(inputPassword)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val inputStream = contentResolver.openInputStream(uri) ?: return@launch
                val baos = ByteArrayOutputStream()
                val buffer = ByteArray(1024)
                var len: Int
                while (inputStream.read(buffer).also { len = it } != -1) {
                    baos.write(buffer, 0, len)
                }
                inputStream.close()
                val encryptedBytes = baos.toByteArray()

                val decryptedBytes = DESUtil.DESDecrypt(key, encryptedBytes)
                if (decryptedBytes == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "密码错误或文件损坏", Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }
                
                val json = String(decryptedBytes)
                var listBean: List<UserBean>? = null
                try {
                    val listType = object : TypeToken<List<UserBean>>() {}.type
                    listBean = Gson().fromJson(json, listType)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                if (listBean.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "密码错误或数据为空", Toast.LENGTH_LONG).show()
                    }
                } else {
                    val dao = AppDatabase.getInstance(this@SetActivity).userDao
                    for (bean in listBean) {
                        bean.id = 0 // Auto-generate new IDs to avoid conflicts
                        dao.insertUserBean(bean)
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SetActivity, "导入成功！恢复了 ${listBean.size} 条数据", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SetActivity, "导入发生异常: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveFileToDownload(fileName: String, writeByte: ByteArray, mimeType: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/passwordManager")
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(writeByte)
                    }
                    true
                } else false
            } else {
                val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path + "/passwordManager/"
                val dir = File(path)
                if (!dir.exists()) dir.mkdirs()
                val file = File(path, fileName)
                FileOutputStream(file).use { os ->
                    os.write(writeByte)
                }
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    exportData: (String?) -> Unit,
    exportHtml: () -> Unit,
    exportCsv: () -> Unit,
    importData: (Uri, String?) -> Unit
) {
    val context = LocalContext.current
    var useFingerprint by remember { mutableStateOf(Sys.fingerprintType == 0) }

    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            passwordInput = ""
            showImportDialog = true
        } else {
            Toast.makeText(context, "未选择文件", Toast.LENGTH_SHORT).show()
        }
    }

    var pendingExportAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            pendingExportAction?.invoke()
            pendingExportAction = null
        } else {
            Toast.makeText(context, "需要存储权限来导出文件", Toast.LENGTH_SHORT).show()
        }
    }

    val runWithPermission = { action: () -> Unit ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            action()
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                action()
            } else {
                pendingExportAction = action
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置与备份") },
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
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "显示与安全", 
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            ListItem(
                headlineContent = { Text("启用指纹识别") },
                supportingContent = { Text("使用指纹解锁或进入应用") },
                leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingContent = {
                    Switch(
                        checked = useFingerprint,
                        onCheckedChange = { 
                            useFingerprint = it
                            Sys.fingerprintType = if (it) 0 else 1
                            SPUtil.put(context, "fingerprintType", Sys.fingerprintType)
                        }
                    )
                },
                modifier = Modifier.clickable {
                    useFingerprint = !useFingerprint
                    Sys.fingerprintType = if (useFingerprint) 0 else 1
                    SPUtil.put(context, "fingerprintType", Sys.fingerprintType)
                }
            )
            Divider()

            ListItem(
                headlineContent = { Text("重置主密码") },
                supportingContent = { Text("清除进入应用的主密码") },
                leadingContent = { Icon(Icons.Default.Refresh, contentDescription = null) },
                modifier = Modifier.clickable { onChangePassword() }
            )
            Divider()

            Text(
                "数据备份与恢复", 
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
            )

            ListItem(
                headlineContent = { Text("选择文件导入") },
                supportingContent = { Text("导入以 .txt 备份的加密加密配置") },
                leadingContent = { Icon(Icons.Default.Add, contentDescription = null) },
                modifier = Modifier.clickable {
                    filePickerLauncher.launch(arrayOf("text/*", "text/plain"))
                }
            )
            Divider()

            ListItem(
                headlineContent = { Text("数据加密导出 (TXT)") },
                supportingContent = { Text("使用密码对数据执行 DES 加密并保存") },
                leadingContent = { Icon(Icons.Default.Share, contentDescription = null) },
                modifier = Modifier.clickable {
                    runWithPermission {
                        passwordInput = ""
                        showExportDialog = true
                    }
                }
            )
            Divider()

            ListItem(
                headlineContent = { Text("导出为网页 (HTML)") },
                supportingContent = { Text("明文导出为方便查看的表格（不支持导入）") },
                leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
                modifier = Modifier.clickable { 
                    runWithPermission {
                        exportHtml() 
                    }
                }
            )
            Divider()

            ListItem(
                headlineContent = { Text("导出为 CSV 表格 (Excel可打开)") },
                supportingContent = { Text("标准逗号分隔表格文档，可以直接用所有表格软件查看编辑") },
                leadingContent = { Icon(Icons.Default.List, contentDescription = null) },
                modifier = Modifier.clickable { 
                    runWithPermission {
                        exportCsv() 
                    }
                }
            )
            Divider()

            Text(
                "备份文件将保存在 Download/passwordManager 目录下",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("设置加密密码") },
            text = {
                Column {
                    Text("请为本次导出的数据设置一个密码。导入时需输入该密码（若留空则使用默认配置）。")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("备份密码") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    exportData(passwordInput)
                }) { Text("导出") }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("取消") }
            }
        )
    }

    if (showImportDialog && selectedUri != null) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("输入解密密码") },
            text = {
                Column {
                    Text("请输入当初导出此文件时设置的密码。")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("解密密码") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showImportDialog = false
                    importData(selectedUri!!, passwordInput)
                }) { Text("导入") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("取消") }
            }
        )
    }
}
