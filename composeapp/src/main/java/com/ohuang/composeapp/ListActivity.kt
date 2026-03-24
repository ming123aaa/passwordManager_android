@file:OptIn(ExperimentalFoundationApi::class)

package com.ohuang.composeapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Ohuang.ilivedata.LiveDataBus
import com.Ohuang.ilivedata.MyLiveData
import com.ohuang.composeapp.db.AppDatabase
import com.ohuang.composeapp.db.UserBean
import com.example.util.base_util.ClipboardUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UserListViewModel : ViewModel() {
    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private var currentSource: LiveData<List<UserBean>>? = null
    val userList = MediatorLiveDataCompat<List<UserBean>>()

    private val handler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    fun setSearchQuery(query: String, context: Context) {
        _searchQuery.value = query
        searchRunnable?.let { handler.removeCallbacks(it) }
        
        searchRunnable = Runnable {
            val dao = AppDatabase.getInstance(context).userDao
            val newSource = if (query.isEmpty()) {
                dao.loadLiveDataOfAllUser()
            } else {
                dao.vagueSearchForName(query)
            }
            
            viewModelScope.launch(Dispatchers.Main) {
                currentSource?.let { userList.removeSource(it) }
                currentSource = newSource
                userList.addSource(newSource) { list ->
                    userList.value = list
                }
            }
        }
        handler.postDelayed(searchRunnable!!, if (query.isEmpty()) 0L else 500L)
    }

    fun deleteUser(userBean: UserBean, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            AppDatabase.getInstance(context).userDao.deleteUserBean(UserBean(userBean.id))
        }
    }

    fun getUserById(id: Int, context: Context, onResult: (UserBean?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = AppDatabase.getInstance(context).userDao.getUserById(id)
            viewModelScope.launch(Dispatchers.Main) {
                onResult(user)
            }
        }
    }
}

class MediatorLiveDataCompat<T> : MutableLiveData<T>() {
    private val sources = mutableMapOf<LiveData<*>, androidx.lifecycle.Observer<Any?>>()

    fun <S> addSource(source: LiveData<S>, onChanged: (S) -> Unit) {
        val observer = androidx.lifecycle.Observer<S> { onChanged(it) }
        sources[source] = observer as androidx.lifecycle.Observer<Any?>
        source.observeForever(observer)
    }

    fun <S> removeSource(source: LiveData<S>) {
        sources.remove(source)?.let { source.removeObserver(it) }
    }
}

class ListActivity : AppCompatActivity() {
    private val viewModel: UserListViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlueAppTheme {
                val context = LocalContext.current
                var backPressedTime by remember { mutableStateOf(0L) }

                BackHandler {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - backPressedTime < 2000) {
                        finish()
                    } else {
                        backPressedTime = currentTime
                        Toast.makeText(context, "再按一下退出程序", Toast.LENGTH_SHORT).show()
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.setSearchQuery("", context)
                }

                ListScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(viewModel: UserListViewModel) {
    val context = LocalContext.current
    val userList by viewModel.userList.observeAsState(emptyList())
    val searchQuery by viewModel.searchQuery
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it, context) },
                        placeholder = { Text("输入标题搜索...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showBottomSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        if (userList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("你还没有数据", style = MaterialTheme.typography.titleLarge)
                    Text("点击右下角按钮添加", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(userList, key = { it.id }) { user ->
                    UserListItem(
                        user = user,
                        onDelete = { viewModel.deleteUser(user, context) },
                        onEdit = {
                            viewModel.getUserById(user.id, context) { fullUser ->
                                fullUser?.let {
                                    LiveDataBus.get().with("startPsdActivity", UserBean::class.java).postValue(it)
                                    val intent = Intent(context, PsdActivity::class.java)
                                    intent.putExtra("isAdd", false)
                                    context.startActivity(intent)
                                }
                            }
                        },
                        onClick = {
                            viewModel.getUserById(user.id, context) { fullUser ->
                                fullUser?.let {
                                    MyLiveData.getInstance().with("showPsd", UserBean::class.java).postValue(it)
                                    val intent = Intent(context, ShowPsdActivity::class.java)
                                    context.startActivity(intent)
                                }
                            }
                        }
                    )
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(onDismissRequest = { showBottomSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text("添加数据") },
                        leadingContent = { Icon(Icons.Default.Add, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            val intent = Intent(context, PsdActivity::class.java)
                            intent.putExtra("isAdd", true)
                            context.startActivity(intent)
                        }
                    )
                    ListItem(
                        headlineContent = { Text("随机密码") },
                        leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            val intent = Intent(context, RandomPasswordActivity::class.java)
                            context.startActivity(intent)

                        }
                    )
                    ListItem(
                        headlineContent = { Text("设置") },
                        leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                        modifier = Modifier.clickable {
                            showBottomSheet = false
                            context.startActivity(Intent(context, SetActivity::class.java))
                        }
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListItem(
    user: UserBean,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var showPassword by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showActionMenu by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除") },
            text = { Text("是否删除该账号？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }
    
    if (showActionMenu) {
        ModalBottomSheet(onDismissRequest = { showActionMenu = false }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("编辑") },
                    leadingContent = { Icon(Icons.Default.Edit, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showActionMenu = false
                        onEdit()
                    }
                )
                ListItem(
                    headlineContent = { Text("删除") },
                    leadingContent = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    modifier = Modifier.clickable {
                        showActionMenu = false
                        showDeleteConfirm = true
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { showActionMenu = true }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(user.name ?: "", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (!user.secretKey.isNullOrEmpty()) {
                    TextButton(onClick = {
                        val intent = Intent(context, Get2FACodeActivity::class.java)
                        intent.putExtra("name", user.name)
                        intent.putExtra("secretKey", user.secretKey)
                        context.startActivity(intent)
                    }) {
                        Text("2FA验证码")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("账号：${user.username}", modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    ClipboardUtils.copyText(user.username, context)
                    Toast.makeText(context, "已复制到粘贴板", Toast.LENGTH_SHORT).show()
                }) {
                    Text("复制")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val pwdText = if (showPassword) user.password else "********"
                Text("密码：$pwdText", modifier = Modifier.weight(1f))

                IconButton(onClick = { showPassword = !showPassword }) {
                    Image(
                        painter = painterResource(id = if (showPassword) R.mipmap.icon_hide else R.mipmap.icon_show),
                        contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = {
                    ClipboardUtils.copyText(user.password, context)
                    Toast.makeText(context, "已复制到粘贴板", Toast.LENGTH_SHORT).show()
                }) {
                    Text("复制")
                }
            }
        }
    }
}
