package com.example.bluetoothexample.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.bluetoothexample.presentation.screen.BlueToothDevicesScreen
import com.example.bluetoothexample.ui.theme.BluetoothexampleTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            BluetoothexampleTheme {
                Scaffold(modifier = Modifier.Companion.fillMaxSize()) { innerPadding ->
                    val viewModel by viewModels<BluetoothViewModel>()
                    BlueToothDevicesScreen(
                        context = applicationContext, viewModel, Modifier.Companion
                            .padding(innerPadding)
                    )
                }
            }
        }
    }

}