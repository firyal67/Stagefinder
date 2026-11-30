package com.stagefinder.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.stagefinder.app.databinding.ActivityMainBinding

/**
 * Activité principale.
 *
 * Héberge le [NavHostFragment] et connecte la [BottomNavigationView] au
 * Navigation Component via [setupWithNavController].
 * Les rotations d'écran sont gérées automatiquement par le ViewModel + Room.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Récupère le NavController depuis le NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(binding.navHostFragment.id) as NavHostFragment
        val navController = navHostFragment.navController

        // Connecte la BottomNavigationView au NavController
        // Les IDs des items de menu correspondent exactement aux IDs des destinations
        binding.bottomNavigation.setupWithNavController(navController)
    }
}
