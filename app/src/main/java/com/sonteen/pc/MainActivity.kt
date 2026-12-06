
package com.sonteen.pc

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonteen.pc.ui.theme.*
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PurpleDarkBg
                ) {
                    AppScreen()
                }
            }
        }
    }
}

@SuppressLint("HardwareIds")
@Composable
fun AppScreen() {
    val context = LocalContext.current
    val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN"
    
    var isAuthenticated by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var isRooted by remember { mutableStateOf(false) }
    var isSpoofed by remember { mutableStateOf(false) }
    
    // Handler สำหรับอัปเดต UI จาก Background Thread
    val mainHandler = Handler(Looper.getMainLooper())

    LaunchedEffect(Unit) {
        isRooted = RootManager.isRooted()
        isSpoofed = RootManager.checkSpoofStatus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo / Header
        Image(
            painter = painterResource(id = context.resources.getIdentifier("logo", "drawable", context.packageName)),
            contentDescription = "SONTEEN Logo",
            modifier = Modifier
                .size(150.dp)
                .padding(top = 32.dp)
        )
        
        Text(
            text = "SONTEEN PC",
            color = PurpleNeon,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        if (!isAuthenticated) {
            // --- LOGIN UI ---
            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("License Key", color = TextGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleNeon,
                    unfocusedBorderColor = PurpleAccent,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Device ID: $deviceId", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (keyInput.isNotBlank()) {
                        isLoading = true
                        statusMessage = "Verifying..."
                        NetworkClient.verifyKey(keyInput, deviceId) { success, msg ->
                            // อัปเดต UI บน Main Thread เสมอ
                            mainHandler.post {
                                isLoading = false
                                statusMessage = msg
                                if (success) {
                                    isAuthenticated = true
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Checking..." else "Verify Key", color = TextWhite)
            }
        } else {
            // --- MAIN UI ---
            // Status Cards
            StatusCard(title = "ROOT STATUS", isActive = isRooted)
            Spacer(modifier = Modifier.height(12.dp))
            StatusCard(title = "DEVICE PROPERTIES", isActive = isSpoofed)
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (isRooted) {
                        isLoading = true
                        Thread {
                            val success = RootManager.applyEmulatorSpoof()
                            val newSpoofStatus = RootManager.checkSpoofStatus()
                            mainHandler.post {
                                isSpoofed = newSpoofStatus
                                isLoading = false
                                statusMessage = if (success) "Spoof Applied!" else "Failed to apply spoof."
                            }
                        }.start()
                    } else {
                        statusMessage = "Root required to spoof"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleNeon),
                enabled = !isLoading && isRooted
            ) {
                Text(if (isSpoofed) "RESTORE / RE-APPLY" else "SPOOF TO EMULATOR", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        }

        if (statusMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = statusMessage, 
                color = if (isAuthenticated) SuccessGreen else ErrorRed, 
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Credits
        Text(
            text = "t.me/SONTEEN_1",
            color = PurpleAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

@Composable
fun StatusCard(title: String, isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(PurpleSurface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = TextWhite, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isActive) SuccessGreen else ErrorRed)
        )
    }
}
