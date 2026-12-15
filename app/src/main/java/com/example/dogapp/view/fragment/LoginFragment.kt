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
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }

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
        val isFormValid = binding.emailInput.text?.toString()?.isNotBlank() == true &&
            binding.passwordInput.text?.toString()?.isNotBlank() == true

        binding.loginButton.isEnabled = isFormValid
        binding.registerButton.isEnabled = isFormValid
        binding.registerButton.alpha = 1f
    }

    private fun signIn() {
        val email = binding.emailInput.text?.toString()?.trim().orEmpty()
        val password = binding.passwordInput.text?.toString().orEmpty()

        setLoading(true)
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!isAdded || _binding == null) return@addOnCompleteListener
                setLoading(false)

                if (task.isSuccessful) {
                    navigateToHome()
                } else {
                    showMessage(R.string.login_incorrect)
                }
            }
    }

    private fun register() {
        val email = binding.emailInput.text?.toString()?.trim().orEmpty()
        val password = binding.passwordInput.text?.toString().orEmpty()

        setLoading(true)
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (!isAdded || _binding == null) return@addOnCompleteListener
                setLoading(false)

                if (task.isSuccessful) {
                    navigateToHome()
                } else {
                    showMessage(R.string.register_error)
                }
            }
    }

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
        binding.registerButton.isEnabled = !isLoading && isFormValid()
    }

    private fun isFormValid(): Boolean {
        return binding.emailInput.text?.toString()?.isNotBlank() == true &&
            binding.passwordInput.text?.toString()?.isNotBlank() == true
    }

    private fun showMessage(messageResId: Int) {
        Toast.makeText(requireContext(), messageResId, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
