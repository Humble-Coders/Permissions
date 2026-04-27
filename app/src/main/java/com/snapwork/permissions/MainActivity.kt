package com.snapwork.permissions

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.snapwork.permissions.ui.theme.PermissionsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PermissionsTheme {
                CameraPermissionScreen()
            }
        }
    }
}

@Composable
fun CameraPermissionScreen() {
    val context = LocalContext.current

    // STEP 1: Check if the camera permission is already granted when the app opens.
    // We store the result in a state variable so the UI updates whenever it changes.
    var hasPermission by remember {
        mutableStateOf(  // boolean
            ContextCompat.checkSelfPermission(     // o or -1
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED  // 0 == 0 or -1 == 0
        )
    }

    // STEP 2: Create a permission launcher.
    // This is what actually shows the "Allow / Deny" dialog to the user.
    // When the user makes a choice, Android calls back with isGranted = true or false.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasPermission = isGranted
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {


            } else {

            }
        }
    )

    // STEP 3: Build a simple UI that reacts to the current permission state.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Camera Permission Demo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Show the current status using a different color for granted vs denied.
        Text(
            text = if (hasPermission) "Status: GRANTED ✓" else "Status: NOT GRANTED ✗",
            fontSize = 16.sp,
            color = if (hasPermission) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (!hasPermission) {
            // Show a button to ask for permission when it has NOT been granted yet.
            Text(
                text = "This app needs camera access to take photos.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                // STEP 4: Launch the permission request dialog when the button is clicked.
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }) {
                Text("Request Camera Permission")
            }

        } else {
            // Show the camera button only after permission is granted.
            Text(
                text = "Great! You can now use the camera.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                cameraLauncher.launch(null)
            }) {
                Text("Open Camera")
            }
        }
    }
}
