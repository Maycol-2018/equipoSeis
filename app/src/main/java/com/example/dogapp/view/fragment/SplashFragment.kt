package com.example.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// (Allan) HU0.1: ventana Splash. Es la primera pantalla de la app (startDestination del nav_graph).
// Muestra el perro animado y el texto "DogApp" durante 5 segundos y luego abre el Login.
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    // (Allan) Cada parte de la pantalla en su propia función
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ocultarBarras()
        animarIcono()
        irAlLogin()
    }

    // (Allan) Criterio 1: sin barra superior ni inferior. Se esconden la barra de estado y la de
    // navegación del sistema mientras se ve el Splash (se pueden mostrar deslizando desde el borde).
    private fun ocultarBarras() {
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    // (Allan) Criterio 2: el perro salta y se balancea (animación de res/anim/splash_dog_bounce.xml)
    private fun animarIcono() {
        val animacion = AnimationUtils.loadAnimation(requireContext(), R.anim.splash_dog_bounce)
        binding.splashDogImage.startAnimation(animacion)
    }

    // (Allan) Criterio 4: espera 5 segundos y abre el Login.
    // lifecycleScope de la vista = la corrutina se cancela sola si la pantalla se cierra antes.
    // La acción del nav_graph tiene popUpTo + popUpToInclusive: el Splash se saca de la pila, así
    // que el botón atrás desde el Login cierra la app en vez de volver aquí (criterio 5).
    private fun irAlLogin() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(SPLASH_DURATION_MS)
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }

    // (Allan) Al salir del Splash se vuelven a mostrar las barras del sistema para el resto de la app
    override fun onDestroyView() {
        val window = requireActivity().window
        WindowCompat.getInsetsController(window, window.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val SPLASH_DURATION_MS = 5000L
    }
}
