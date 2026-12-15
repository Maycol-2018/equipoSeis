package com.example.dogapp.view.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.AuthState
import com.example.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

// (Joel) HU1 + Hilt (Proyecto II): la autenticacion la hace LoginViewModel -> AuthRepository (MVVM)
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configureForm()
        observeAuthState()
    }

    private fun configureForm() {
        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val whiteStateList = ColorStateList.valueOf(white)
        binding.emailLayout.setDefaultHintTextColor(whiteStateList)
        binding.passwordLayout.setDefaultHintTextColor(whiteStateList)
        binding.emailLayout.setHintTextColor(whiteStateList)
        binding.passwordLayout.setHintTextColor(whiteStateList)
        binding.emailInput.setHintTextColor(white)
        binding.passwordInput.setHintTextColor(white)

        binding.emailInput.doOnTextChanged { _, _, _, _ -> updateFormState() }
        binding.passwordInput.doOnTextChanged { _, _, _, _ -> updateFormState() }

        binding.loginButton.setOnClickListener { signIn() }
        binding.registerButton.setOnClickListener { register() }
        updateFormState()
    }

    private fun updateFormState() {
        val isFormValid = isFormValid()

        binding.loginButton.isEnabled = isFormValid
        setRegisterEnabled(isFormValid)
    }

    private fun signIn() {
        viewModel.login(currentEmail(), currentPassword())
    }

    private fun register() {
        viewModel.register(currentEmail(), currentPassword())
    }

    private fun observeAuthState() {
        viewModel.authState.observe(viewLifecycleOwner) { state ->
            setLoading(state is AuthState.Loading)
            when (state) {
                is AuthState.Success -> {
                    viewModel.resetState()
                    navigateToHome()
                }
                is AuthState.Error -> {
                    viewModel.resetState()
                    showMessage(state.messageResId)
                }
                else -> Unit
            }
        }
    }

    private fun currentEmail() = binding.emailInput.text?.toString().orEmpty()

    private fun currentPassword() = binding.passwordInput.text?.toString().orEmpty()

    private fun navigateToHome() {
        findNavController().navigate(
            R.id.action_loginFragment_to_homeAdminFragment,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build()
        )
    }

    private fun setLoading(isLoading: Boolean) {
        binding.authProgress.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.emailInput.isEnabled = !isLoading
        binding.passwordInput.isEnabled = !isLoading
        binding.loginButton.isEnabled = !isLoading && isFormValid()
        setRegisterEnabled(!isLoading && isFormValid())
    }

    // (Joel) HU1 Criterios 12 y 13: "Regístrate" es un texto; se atenúa cuando está inactivo
    // para que se note que no responde hasta llenar Email y Password
    private fun setRegisterEnabled(enabled: Boolean) {
        binding.registerButton.isEnabled = enabled
        binding.registerButton.alpha = if (enabled) 1f else 0.5f
    }

    private fun isFormValid(): Boolean = viewModel.isFormValid(currentEmail(), currentPassword())

    private fun showMessage(messageResId: Int) {
        Toast.makeText(requireContext(), messageResId, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
