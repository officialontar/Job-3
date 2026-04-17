package com.example.locationsharing.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.example.locationsharing.R
import com.example.locationsharing.databinding.ActivityAuthBinding
import com.example.locationsharing.ui.friends.FriendListActivity
import com.example.locationsharing.viewmodel.AuthViewModel
import com.google.android.gms.location.LocationServices

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = DataBindingUtil.setContentView(
            this,
            R.layout.activity_auth
        )

        viewModel =
            ViewModelProvider(this)[AuthViewModel::class.java]

        binding.btnLogin.setOnClickListener {

            viewModel.login(
                binding.etEmail.text.toString(),
                binding.etPassword.text.toString()
            )

        }

        binding.btnRegister.setOnClickListener {

            viewModel.register(
                binding.etEmail.text.toString(),
                binding.etPassword.text.toString()
            )

        }

        observeViewModel()
    }

    private fun observeViewModel() {

        viewModel.authSuccess.observe(this) {

            if (it) {

                saveUserToFirestore()

                startActivity(
                    Intent(
                        this,
                        FriendListActivity::class.java
                    )
                )

                finish()
            }

        }

        viewModel.errorMessage.observe(this) { msg ->

            msg?.let {

                Toast.makeText(
                    this,
                    it,
                    Toast.LENGTH_SHORT
                ).show()

            }

        }

    }

    private fun saveUserToFirestore() {

        val fused =
            LocationServices
                .getFusedLocationProviderClient(this)

        try {

            fused.lastLocation
                .addOnSuccessListener { location ->

                    val lat =
                        location?.latitude ?: 0.0

                    val lng =
                        location?.longitude ?: 0.0

                    viewModel.saveUserData(
                        displayName =
                            binding.etEmail.text
                                .toString()
                                .substringBefore("@"),

                        email =
                            binding.etEmail.text.toString(),

                        latitude = lat,
                        longitude = lng
                    )

                }

        } catch (e: Exception) {

            e.printStackTrace()

        }

    }

}