package com.example.dogapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dogapp.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

// (Yair) Hilt (Proyecto II): la Activity que contiene los Fragments debe ser punto de entrada de Hilt
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
