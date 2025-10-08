package com.example.project_emerguard

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class HomeActivityFragment : Fragment() {
    private lateinit var adapter: PhoneNumberAdapter
    private lateinit var nameField: EditText // Declare the name field
    private lateinit var phoneNumberField: EditText
    private lateinit var messageField: EditText
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: PhoneNumbersDatabaseHelper
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        db = PhoneNumbersDatabaseHelper(requireContext())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_home_activity, container, false)

        nameField = view.findViewById(R.id.name) // Initialize the name field
        phoneNumberField = view.findViewById(R.id.phone_number)
        messageField = view.findViewById(R.id.emergency_message)
        val saveNumberButton = view.findViewById<Button>(R.id.save_number_button)
        val callAndSendButton = view.findViewById<Button>(R.id.call_and_send_button)
        recyclerView = view.findViewById(R.id.recyclerViewPhoneNumbers)

        initializeRecyclerView()

        saveNumberButton.setOnClickListener {
            val name = nameField.text.toString().trim()
            val number = phoneNumberField.text.toString().trim()
            if (name.isNotEmpty() && number.isNotEmpty()) {
                db.insertPhoneNumber(name, number)
                adapter.updatePhoneNumbers(db.getAllPhoneNumbers())
                nameField.text.clear()
                phoneNumberField.text.clear()
                Toast.makeText(context, "Nomor Berhasil Disimpan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Tolong Masukan Nama dan Nomor", Toast.LENGTH_SHORT).show()
            }
        }

        val callAndSendMessageButton = view.findViewById<Button>(R.id.call_and_send_button)

        callAndSendMessageButton.setOnClickListener {
            val selectedPhoneNumber = phoneNumberField.text.toString().trim()
            val message = messageField.text.toString().trim()

            if (selectedPhoneNumber.isNotEmpty()) {
                makePhoneCall(selectedPhoneNumber)

                if (message.isNotEmpty()) {
                    sendSMSWithLocation(selectedPhoneNumber, message)
                }
            } else {
                Toast.makeText(context, "Masukkan nomor telepon", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun initializeRecyclerView() {
        adapter = PhoneNumberAdapter(
            db.getAllPhoneNumbers().toMutableList(),
            { phoneNumber -> showDeleteConfirmation(phoneNumber) },
            { phoneNumber -> setPhoneNumber(phoneNumber.number) }
        )
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
    }

    private fun setPhoneNumber(number: String) {
        phoneNumberField.setText(number)
    }

    private fun updatePhoneNumbersList() {
        val newPhoneNumbers = db.getAllPhoneNumbers() // Fetch the latest phone numbers from the database
        adapter.updatePhoneNumbers(newPhoneNumbers)   // Update the adapter with the new list
        adapter.notifyDataSetChanged()               // Notify the adapter that the data has changed
    }

    private fun showDeleteConfirmation(phoneNumber: PhoneNumber) {
        AlertDialog.Builder(context)
            .setTitle("Konfirmasi Penghapusan")
            .setMessage("Apakah Anda ingin menghapus nomor ${phoneNumber.number}?")
            .setPositiveButton("Ya") { _, _ ->
                db.deletePhoneNumber(phoneNumber.number) // Use phoneNumber.number here
                updatePhoneNumbersList()
                Toast.makeText(context, "Nomor Berhasil Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun makePhoneCall(number: String) {
        if (isPermissionGranted(Manifest.permission.CALL_PHONE)) {
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
        } else {
            requestPermissions(arrayOf(Manifest.permission.CALL_PHONE), 1)
        }
    }

    private fun sendSMSWithLocation(number: String, message: String) {
        getLastLocation { latitude, longitude ->
            val mapsUrl = "https://www.google.com/maps?q=$latitude,$longitude"
            val messageWithLocation = "$message\nLocation: $mapsUrl"
            SmsManager.getDefault().sendTextMessage(number, null, messageWithLocation, null, null)
        }
    }

    private fun getLastLocation(onLocationReceived: (Double, Double) -> Unit) {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    location?.let { onLocationReceived(it.latitude, it.longitude) }
                }
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 2)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode in arrayOf(1, 2) && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        } else {
            Toast.makeText(context, "Izin Ditolak", Toast.LENGTH_SHORT).show()
        }
    }
}
