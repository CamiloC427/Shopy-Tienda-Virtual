package com.example.shopy.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.shopy.databinding.FragmentLoginBinding
import com.example.shopy.viewmodel.AuthViewModel

class ForgotPasswordFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentLoginBinding.inflate(inflater, container, false)
        binding.btnLogin.text = "Enviar correo"
        binding.btnGoogle.visibility = View.GONE
        binding.btnBiometric.visibility = View.GONE
        binding.tvForgotPassword.visibility = View.GONE
        binding.tvRegister.visibility = View.GONE

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa tu correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.resetPassword(email)
            Toast.makeText(requireContext(), "Correo enviado a $email", Toast.LENGTH_LONG).show()
        }
        return binding.root
    }
}