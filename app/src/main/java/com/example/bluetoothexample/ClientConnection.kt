package com.example.bluetoothexample

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.bluetoothexample.presentation.BlueToothDeviceCard
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.withContext


@Composable
fun ClientSocket(
    device: BlueToothDeviceCard?,
    adapter: BluetoothAdapter?,
    discoveredDevice: BluetoothDevice?,
    deviceConnected: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val mmSocket: BluetoothSocket? by lazy (LazyThreadSafetyMode.NONE) {
        try {
            if (discoveredDevice != null) {
                val uuid = discoveredDevice.uuids?.find {
                    it.uuid != null
                }
                discoveredDevice.createRfcommSocketToServiceRecord(
                    uuid?.uuid
                )
            } else {
                val foundedDevice = adapter?.bondedDevices?.find {
                    device?.name == it.name
                }
                if (foundedDevice == null) {
                    Toast.makeText(context, "Device not found ", Toast.LENGTH_SHORT).show()
                    null
                }
                foundedDevice?.createRfcommSocketToServiceRecord(foundedDevice?.uuids?.get(0)?.uuid)
            }
        } catch (e: Exception) {
            Log.d("Bluetooth socket creation failed ", e.toString())
            Toast.makeText(context, "Bluetooth socket creation failed: ${e}", Toast.LENGTH_SHORT)
                .show()
            deviceConnected.invoke(false)
            return@lazy null
        }
    }
    LaunchedEffect(mmSocket) {
        adapter?.cancelDiscovery()
         if(mmSocket?.isConnected == true){
            mmSocket?.close()
        }
        withContext(IO) {
            try {
                mmSocket?.connect() ?: throw Exception("Error not able to Check out device")
                //connection attempt succeeded
                withContext(Main) {
                    Toast.makeText(context, "Connected To the device ", Toast.LENGTH_SHORT).show()
                }
                deviceConnected.invoke(true)

            } catch (e: Exception) {
                Log.d("BluetoothConnection", "Error connecting: ${e.message}")
                withContext(Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                deviceConnected.invoke(false)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            try {
                mmSocket?.close()
            } catch (e: Exception) {
                Log.d("TAG", "could not close client socket: ${e}")
            }
        }
    }

}