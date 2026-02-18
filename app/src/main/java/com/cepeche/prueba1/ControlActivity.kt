package com.cepeche.prueba1

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.cepeche.prueba1.databinding.ActivityControlBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Main control screen.
 *
 * Shows a D-pad with four large touch buttons (Forward / Back / Left / Right).
 * Pressing a button sends the corresponding [ControlCommand]; releasing it sends the
 * matching *_STOP command.  Up to two buttons can be held simultaneously
 * (e.g. Forward + Right), matching the car's hardware capability.
 */
class ControlActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_DEVICE_ADDRESS = "device_address"
        const val EXTRA_DEVICE_NAME = "device_name"
    }

    private lateinit var binding: ActivityControlBinding
    private val btService = BeeWiBluetoothService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityControlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val address = intent.getStringExtra(EXTRA_DEVICE_ADDRESS) ?: run { finish(); return }
        val name = intent.getStringExtra(EXTRA_DEVICE_NAME) ?: address

        supportActionBar?.title = name

        showConnecting(true)
        setupButtons()
        connectToDevice(address)
    }

    private fun connectToDevice(address: String) {
        lifecycleScope.launch {
            val device = try {
                val mgr = getSystemService(BluetoothManager::class.java)
                mgr.adapter.getRemoteDevice(address)
            } catch (e: Exception) {
                Toast.makeText(this@ControlActivity, R.string.device_not_found, Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }

            val connected = withContext(Dispatchers.IO) { btService.connect(device) }

            if (connected) {
                showConnecting(false)
            } else {
                Toast.makeText(this@ControlActivity, R.string.connection_failed, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupButtons() {
        fun bind(view: View, down: ControlCommand, up: ControlCommand) {
            view.setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> btService.sendCommand(down)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> btService.sendCommand(up)
                }
                true
            }
        }

        bind(binding.buttonForward, ControlCommand.FORWARD, ControlCommand.FORWARD_STOP)
        bind(binding.buttonBack, ControlCommand.BACK, ControlCommand.BACK_STOP)
        bind(binding.buttonLeft, ControlCommand.LEFT, ControlCommand.LEFT_STOP)
        bind(binding.buttonRight, ControlCommand.RIGHT, ControlCommand.RIGHT_STOP)
    }

    private fun showConnecting(connecting: Boolean) {
        binding.layoutConnecting.visibility = if (connecting) View.VISIBLE else View.GONE
        binding.layoutControls.visibility = if (connecting) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleScope.launch(Dispatchers.IO) { btService.disconnect() }
    }
}
