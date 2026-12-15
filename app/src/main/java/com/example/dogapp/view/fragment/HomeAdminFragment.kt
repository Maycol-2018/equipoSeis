package com.example.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentHomeAdminBinding
import com.example.dogapp.view.adapter.AppointmentAdapter
import com.example.dogapp.viewmodel.AppointmentViewModel

// (Yair) Hilt (Proyecto II): necesario porque este Fragment usa un ViewModel con @HiltViewModel
@AndroidEntryPoint
class HomeAdminFragment : Fragment() {

    private var _binding: FragmentHomeAdminBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AppointmentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val appointmentAdapter = AppointmentAdapter { appointment ->
            findNavController().navigate(
                R.id.action_homeAdminFragment_to_appointmentDetailFragment,
                bundleOf("appointmentId" to appointment.id)
            )
        }

        binding.appointmentsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = appointmentAdapter
        }

        // (Joel) HU2: la lista viene de Firestore en tiempo real (snapshot listener del Repository).
        // Mientras llega la primera lectura se muestra el loading; si no hay citas, un mensaje.
        binding.appointmentsProgress.visibility = View.VISIBLE
        viewModel.appointments.observe(viewLifecycleOwner) { appointments ->
            binding.appointmentsProgress.visibility = View.GONE
            binding.emptyAppointmentsText.visibility =
                if (appointments.isEmpty()) View.VISIBLE else View.GONE
            appointmentAdapter.submitList(appointments)
        }

        binding.addAppointmentFab.setOnClickListener {
            findNavController().navigate(R.id.action_homeAdminFragment_to_newAppointmentFragment)
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().moveTaskToBack(true)
                }
            }
        )
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
