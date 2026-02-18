package com.cepeche.prueba1

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cepeche.prueba1.databinding.ActivityMainBinding

/**
 * Entry point. Shows all paired Bluetooth devices so the user can pick the BeeWi car.
 *
 * The car must be paired via the system Bluetooth settings *before* opening the app.
 * The typical device name is "BeeWi-XXXXXX" or similar.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var bluetoothAdapter: BluetoothAdapter? = null

    private val enableBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadPairedDevices()
        } else {
            Toast.makeText(this, R.string.bluetooth_required, Toast.LENGTH_LONG).show()
        }
    }

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) {
            initBluetooth()
        } else {
            Toast.makeText(this, R.string.bluetooth_permission_required, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = DeviceAdapter { device -> openControlActivity(device) }
        binding.recyclerDevices.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            this.adapter = adapter
        }

        binding.buttonRefresh.setOnClickListener { loadPairedDevices() }

        checkPermissionsAndInit()
    }

    private fun checkPermissionsAndInit() {
        val required = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
            )
        } else {
            // API < 31: permissions are granted at install time; no runtime check needed.
            emptyArray()
        }

        val missing = required.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) initBluetooth() else requestPermissionsLauncher.launch(missing.toTypedArray())
    }

    private fun initBluetooth() {
        val manager = getSystemService(BluetoothManager::class.java)
        bluetoothAdapter = manager.adapter

        if (bluetoothAdapter == null) {
            Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (bluetoothAdapter?.isEnabled == false) {
            @Suppress("DEPRECATION")
            enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        } else {
            loadPairedDevices()
        }
    }

    private fun loadPairedDevices() {
        val paired: Set<BluetoothDevice> = try {
            bluetoothAdapter?.bondedDevices ?: emptySet()
        } catch (e: SecurityException) {
            Toast.makeText(this, R.string.bluetooth_permission_required, Toast.LENGTH_SHORT).show()
            emptySet()
        }

        (binding.recyclerDevices.adapter as DeviceAdapter).submitList(paired.toList())
        binding.textNoDevices.visibility = if (paired.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openControlActivity(device: BluetoothDevice) {
        val name = try { device.name } catch (e: SecurityException) { device.address }
        startActivity(
            Intent(this, ControlActivity::class.java).apply {
                putExtra(ControlActivity.EXTRA_DEVICE_ADDRESS, device.address)
                putExtra(ControlActivity.EXTRA_DEVICE_NAME, name ?: device.address)
            }
        )
    }
}

// ─── Adapter ───────────────────────────────────────────────────────────────

class DeviceAdapter(
    private val onClick: (BluetoothDevice) -> Unit,
) : RecyclerView.Adapter<DeviceAdapter.ViewHolder>() {

    private var items: List<BluetoothDevice> = emptyList()

    fun submitList(list: List<BluetoothDevice>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(items[position], onClick)

    override fun getItemCount() = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val textName: TextView = view.findViewById(R.id.textDeviceName)
        private val textAddress: TextView = view.findViewById(R.id.textDeviceAddress)

        fun bind(device: BluetoothDevice, onClick: (BluetoothDevice) -> Unit) {
            val name = try { device.name } catch (e: SecurityException) { null }
            textName.text = name ?: itemView.context.getString(R.string.unknown_device)
            textAddress.text = device.address
            itemView.setOnClickListener { onClick(device) }
        }
    }
}
