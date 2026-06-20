package com.secureshare.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.secureshare.auth.AuthManager
import com.secureshare.data.AppDatabase
import com.secureshare.data.SecureFile
import com.secureshare.utils.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.*

class MainActivity : ComponentActivity() {

    private val authManager = AuthManager()
    private val cryptoManager = CryptoManager()
    
    // Initialize DB lazily
    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "secure-share-db"
        ).build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colors.background) {
                    SecureShareApp()
                }
            }
        }
    }

    @Composable
    fun SecureShareApp() {
        var user by remember { mutableStateOf(authManager.currentUser) }

        if (user == null) {
            LoginScreen(onLoginSuccess = { user = authManager.currentUser })
        } else {
            FileListScreen(
                userUid = user!!.uid,
                onLogout = {
                    authManager.signOut()
                    user = null
                }
            )
        }
    }

    @Composable
    fun LoginScreen(onLoginSuccess: () -> Unit) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        var isLoading by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("SecureShare Login", style = MaterialTheme.typography.h4)
            Spacer(modifier = Modifier.height(32.dp))
            
            OutlinedTextField(
                value = email, 
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = password, 
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (error != null) {
                Text(error!!, color = MaterialTheme.colors.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        isLoading = true
                        lifecycleScope.launch {
                            val result = authManager.signIn(email, password)
                            isLoading = false
                            if (result.isSuccess) onLoginSuccess()
                            else error = result.exceptionOrNull()?.message
                        }
                    }) {
                        Text("Login")
                    }
                    
                    OutlinedButton(onClick = {
                        isLoading = true
                        lifecycleScope.launch {
                            val result = authManager.signUp(email, password)
                            isLoading = false
                            if (result.isSuccess) onLoginSuccess()
                            else error = result.exceptionOrNull()?.message
                        }
                    }) {
                        Text("Sign Up")
                    }
                }
            }
        }
    }

    @Composable
    fun FileListScreen(userUid: String, onLogout: () -> Unit) {
        val context = LocalContext.current
        // Collect flow as state
        val filesState = db.secureFileDao().getFilesByUser(userUid).collectAsState(initial = emptyList())
        val files = filesState.value

        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { 
                lifecycleScope.launch(Dispatchers.IO) {
                    importAndEncryptFile(it, userUid)
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My Secure Files") },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.ExitToApp, "Logout")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { launcher.launch("*/*") }) {
                    Icon(Icons.Default.Add, "Add File")
                }
            }
        ) { padding ->
            if (files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No files yet. Tap + to add one.")
                }
            } else {
                LazyColumn(modifier = Modifier.padding(padding)) {
                    items(files) { file ->
                        FileItem(file) {
                            lifecycleScope.launch(Dispatchers.IO) {
                                decryptAndOpenFile(file)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun FileItem(file: SecureFile, onClick: () -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clickable { onClick() },
            elevation = 4.dp
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, "Encrypted")
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(file.originalName, style = MaterialTheme.typography.subtitle1)
                    Text(Date(file.uploadTime).toString(), style = MaterialTheme.typography.caption)
                }
            }
        }
    }

    private suspend fun importAndEncryptFile(uri: Uri, userUid: String) {
        withContext(Dispatchers.IO) {
            try {
                // 1. Read input stream
                val inputStream = contentResolver.openInputStream(uri) ?: return@withContext
                val bytes = inputStream.readBytes()
                inputStream.close()

                // 2. Encrypt
                val fileName = "enc_${UUID.randomUUID()}"
                val file = File(filesDir, fileName)
                val fos = FileOutputStream(file)
                
                // CryptoManager writes IV + Encrypted Data
                cryptoManager.encrypt(bytes, fos)
                fos.close()

                // 3. Save metadata to Room
                val originalName = getFileName(uri) ?: "Unknown"
                val secureFile = SecureFile(
                    originalName = originalName,
                    localPath = file.absolutePath,
                    ownerUid = userUid,
                    uploadTime = System.currentTimeMillis(),
                    mimeType = contentResolver.getType(uri) ?: "*/*"
                )
                db.secureFileDao().insertFile(secureFile)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "File encrypted & saved!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun decryptAndOpenFile(file: SecureFile) {
        withContext(Dispatchers.IO) {
            try {
                // 1. Read encrypted file
                val encryptedFile = File(file.localPath)
                if (!encryptedFile.exists()) return@withContext

                val fis = encryptedFile.inputStream()
                // 2. Decrypt
                val decryptedBytes = cryptoManager.decrypt(fis)
                fis.close()

                // 3. Write to a temporary cache file to view
                val tempFile = File(cacheDir, file.originalName)
                val fos = FileOutputStream(tempFile)
                fos.write(decryptedBytes)
                fos.close()

                // 4. Open with intent (Main Thread)
                withContext(Dispatchers.Main) {
                    openFileIntent(tempFile, file.mimeType)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Decryption failed!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun openFileIntent(file: File, mimeType: String) {
        // NOTE: In a real app, use FileProvider.
        // For simplicity here, we assume user knows how to add FileProvider to Manifest.
        Toast.makeText(this, "Decrypted to: ${file.name}", Toast.LENGTH_LONG).show()
        // Intent logic would go here
    }

    private fun getFileName(uri: Uri): String? {
        // Simplified file name extraction
        return uri.path?.substringAfterLast("/")
    }
}
