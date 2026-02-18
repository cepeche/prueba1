package com.cepeche.prueba1

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

/**
 * Manages a Classic Bluetooth SPP connection to the BeeWi Mini Cooper S toy car.
 *
 * All public methods except [sendCommand] must be called from a background thread.
 * [sendCommand] is thread-safe.
 */
class BeeWiBluetoothService {

    companion object {
        private const val TAG = "BeeWiBluetoothService"

        /** Standard SPP (Serial Port Profile) UUID used by the BeeWi car. */
        private val SPP_UUID: UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        /**
         * Handshake bytes sent immediately after the RFCOMM socket connects.
         * Purpose unclear from the original source (labelled "get device id").
         */
        private val INIT_SEQUENCE = byteArrayOf(0xFF.toByte(), 0xFF.toByte())
        private const val INIT_DELAY_MS = 200L
    }

    @Volatile private var socket: BluetoothSocket? = null
    @Volatile private var outputStream: OutputStream? = null

    /**
     * Open an RFCOMM connection to [device] and send the initialization handshake.
     *
     * @return `true` if the connection succeeded, `false` otherwise.
     */
    fun connect(device: BluetoothDevice): Boolean {
        disconnect()
        return try {
            val sock = device.createRfcommSocketToServiceRecord(SPP_UUID)
            sock.connect()
            val os = sock.outputStream
            os.write(INIT_SEQUENCE)
            os.flush()
            Thread.sleep(INIT_DELAY_MS)
            socket = sock
            outputStream = os
            Log.i(TAG, "Connected to ${device.address}")
            true
        } catch (e: IOException) {
            Log.e(TAG, "connect failed: ${e.message}")
            disconnect()
            false
        }
    }

    /**
     * Send a single movement command to the car.
     * Safe to call from any thread; silently ignores errors if not connected.
     */
    fun sendCommand(command: ControlCommand) {
        try {
            outputStream?.write(byteArrayOf(command.byte))
        } catch (e: IOException) {
            Log.w(TAG, "sendCommand failed (${command.name}): ${e.message}")
        }
    }

    /** Close the Bluetooth socket and release resources. */
    fun disconnect() {
        runCatching { outputStream?.close() }
        runCatching { socket?.close() }
        outputStream = null
        socket = null
        Log.i(TAG, "Disconnected")
    }

    val isConnected: Boolean
        get() = socket?.isConnected == true
}
