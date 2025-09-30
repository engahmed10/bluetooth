package com.example.bluetoothexample.presentation.screen

import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DiscoveredDeviceScreen(
    discoveredDevice: List<BluetoothDevice?>,
    i: Int,
    deviceClicked: () -> Unit
) {
        Card(
            modifier = Modifier
                .padding(2.dp)
                .wrapContentWidth(), onClick = {
                deviceClicked.invoke()
            }) {
            discoveredDevice[i]?.name?.let {
                Text(it)
            }
            discoveredDevice[i]?.address?.let { Text(it) }
        }
}