package com.example.bluetoothexample.broadcast

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.RequiresPermission

class DiscoverBluetoothDevicesBroadCast(val onDeviceReceived: (devices:List<BluetoothDevice>) -> Unit) :
    BroadcastReceiver() {

    val devices = mutableListOf<BluetoothDevice>()
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun onReceive(p0: Context?, p1: Intent?) {
        val action: String? = p1?.action
        when (action) {
            BluetoothDevice.ACTION_FOUND -> {
                val device = p1.getParcelableExtra<BluetoothDevice>(
                    BluetoothDevice.EXTRA_DEVICE
                )
                device?.let {
                    devices.add(
                        it
                    )
                }
            }
            BluetoothDevice.ACTION_UUID ->{
              /*  val device: BluetoothDevice? = p1.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                val uuidArray = p1.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_UUID)
                if (uuidArray != null) {
                    Log.d("UUID14", "Services for ${device?.name}: $uuidArray")
                } else {
                    Log.d("UUID15", "No UUIDs found or service discovery failed for ${device?.name}")
                }*/
            }

            BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                Log.d("TAG", "Discovery started - this will be called")
            }
            BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                onDeviceReceived(devices.toSet().toList())
                Log.d("TAG", "Discovery finished - this WILL be called even with no devices")
            }
        }
    }


}