package com.ejemplo.worldcards.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ejemplo.worldcards.R
import com.ejemplo.worldcards.data.repository.FlashcardRepository
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment() {

    private lateinit var repository: FlashcardRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = FlashcardRepository(requireContext())

        val etUsername = view.findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)
        val btnRegister = view.findViewById<Button>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            val username = etUsername.text?.toString()?.trim() ?: ""
            val password = etPassword.text?.toString()?.trim() ?: ""

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            repository.loginUser(username, password, object : FlashcardRepository.AuthCallback {
                override fun onResult(success: Boolean, errorMessage: String?) {
                    if (success) {
                        Toast.makeText(context, "¡Bienvenido, $username!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_login_to_decks)
                    } else {
                        Toast.makeText(context, errorMessage ?: "Error al iniciar sesión", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }

        btnRegister.setOnClickListener {
            val username = etUsername.text?.toString()?.trim() ?: ""
            val password = etPassword.text?.toString()?.trim() ?: ""

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            repository.registerUser(username, password, object : FlashcardRepository.AuthCallback {
                override fun onResult(success: Boolean, errorMessage: String?) {
                    if (success) {
                        Toast.makeText(context, "Usuario registrado con éxito. ¡Inicia sesión!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, errorMessage ?: "Error en el registro", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }
    }
}
