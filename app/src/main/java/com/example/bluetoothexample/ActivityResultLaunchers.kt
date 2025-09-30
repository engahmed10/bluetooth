package com.example.bluetoothexample

import android.app.Activity.RESULT_OK
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.example.bluetoothexample.presentation.BlueToothDeviceCard


@Composable
fun activityResultLaunchers(
    bluetoothAdapter: BluetoothAdapter?,
    callBack:(List<BlueToothDeviceCard>?) -> Unit
): Triple<ManagedActivityResultLauncher<Intent, ActivityResult>,
        ManagedActivityResultLauncher<Array<String>, Map<String, @JvmSuppressWildcards Boolean>>,
        ManagedActivityResultLauncher<Array<String>, Map<String, @JvmSuppressWildcards Boolean>>> {
    val requestBluetooth =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter?.bondedDevices
                val deviceList = pairedDevices?.map { device ->
                    val deviceName = device.name
                    val deviceType = device.type
                    val hardWareAddress = device.address
                    BlueToothDeviceCard(
                        deviceName, deviceType, hardWareAddress
                    )
                }
                callBack.invoke(deviceList)
            } else {
                ///denied
            }

        }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            permissionMap ->
            if (permissionMap.size == permissionMap.count { it.value }) {
                //check bluetooth is enabled or not
                if (bluetoothAdapter?.isEnabled == false) {
                    //enable bluetooth
                    val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                    requestBluetooth.launch(enableIntent)
                }else{
                    val pairedDevices: Set<BluetoothDevice>? =
                        bluetoothAdapter?.bondedDevices
                    val deviceList = pairedDevices?.map { device ->
                        val deviceName = device.name
                        val deviceType = device.type
                        val hardWareAddress = device.address
                        BlueToothDeviceCard(
                            deviceName, deviceType, hardWareAddress
                        )
                    }
                    callBack.invoke(deviceList)
                }
            } else {
                false
            }
        }
    val permissionLauncherForDiscovery =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                permissionMap ->

            if (permissionMap.size == permissionMap.count { it.value }) {
                //check bluetooth is enabled or not
                if (bluetoothAdapter?.isEnabled == false) {
                    //enable bluetooth
                    val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                    requestBluetooth.launch(enableIntent)
                }else{
                    bluetoothAdapter?.startDiscovery()
                }
            } else {
                false
            }
        }
    return Triple(requestBluetooth, permissionLauncher, permissionLauncherForDiscovery)
}