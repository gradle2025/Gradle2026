package com.fns.roomdatabase

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle

import android.util.Log
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.fns.roomdatabase.databinding.ActivityMainBinding


import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    public var centre_latitude: Double = 0.0
    public var centre_longitude: Double = 0.0
    private lateinit var binding: ActivityMainBinding
    private lateinit var database: ContactDatabase
    private var locationManager: LocationManager? = null
    private lateinit var adapter: ContactAdapter
    var gpsStatus: Boolean = false
    private fun captureLocation(context: Context) {

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                context as Activity,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )

        } else {


            locationManager?.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                1f,
                locationListener
            )



        }
    }

    private val locationListener: LocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            centre_latitude = location.latitude
            centre_longitude = location.longitude
            binding.txtLatitude.text = "Latitude:"+location.latitude.toString()
            binding.txtLongitude.text = "Longitude:"+location.longitude.toString()
            println(location.latitude + location.longitude)

        }


    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        database = Room.databaseBuilder(
            applicationContext, ContactDatabase::class.java, "contactDB"
        ).build()
        locationEnabled()
        captureLocation(this)

        adapter = ContactAdapter(emptyList()) { contact ->

            lifecycleScope.launch(Dispatchers.IO) {
                database.contactDao().deleteContact(contact)
            }
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        GlobalScope.launch {
            database.contactDao().insertContact(
                Contact(0, "Pabi", "9999")
            )
        }
        binding.GetData.setOnClickListener {
            getData()
        }


    }

    fun getData() {

        captureLocation(this)
        database.contactDao().getContact().observe(this) { contacts ->
            adapter.updateData(contacts)
        }
    }

    fun locationEnabled() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        gpsStatus = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            1 -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED
                ) {

                    if (ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {

                        locationManager?.requestLocationUpdates(
                            LocationManager.GPS_PROVIDER,
                            1000L,
                            1f,
                            locationListener
                        )

//                        locationManager?.requestLocationUpdates(
//                            LocationManager.NETWORK_PROVIDER,
//                            1000L,
//                            1f,
//                            locationListener
//                        )
                    }

                } else {
                    Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


}