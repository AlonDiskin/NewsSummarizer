package com.alon.newssummarizer

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.onNavDestinationSelected
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import com.alon.newssummarizer.news.ui.R as newsUiR

/**
 * The primary activity of the application, serving as the main navigation host.
 *
 * This activity orchestrates the application's top-level navigation structure,
 * manages the global [MaterialToolbar], and handles the visibility of the
 * main menu based on the current navigation destination.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    /**
     * The [NavController] used to manage application navigation within the [NavHostFragment].
     */
    private lateinit var navController: NavController

    /**
     * Flag indicating if the current navigation destination is the home screen (News Feed).
     */
    private var isAtHomeDestination: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge to edge and define the color for status bar
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = ContextCompat.getColor(this, R.color.primary),
                darkScrim = ContextCompat.getColor(this, R.color.primary)
            )
        )
        setContentView(R.layout.activity_main)

        // Set toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Set up navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(navController.graph)
        toolbar.setupWithNavController(navController, appBarConfiguration)

        // Listen for destination changes to toggle menu visibility
        navController.addOnDestinationChangedListener { _, destination, _ ->
            isAtHomeDestination = destination.id == newsUiR.id.newsFeedFragment
            invalidateOptionsMenu()
        }

        // Apply window insets to support edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    /**
     * Inflates the main menu if the user is currently at the home destination.
     */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (isAtHomeDestination) {
            menuInflater.inflate(R.menu.main_menu, menu)
            return true
        }
        return false
    }

    /**
     * Handles menu item selections, delegating to [onNavDestinationSelected] for navigation-linked items.
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return item.onNavDestinationSelected(navController) || super.onOptionsItemSelected(item)
    }

    /**
     * Handles the "Up" button navigation by delegating to the [navController].
     */
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
