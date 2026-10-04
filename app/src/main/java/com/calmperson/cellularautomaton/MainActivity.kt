package com.calmperson.cellularautomaton

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import android.content.res.Configuration.ORIENTATION_PORTRAIT
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.gl.session.api.GlSession
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import com.google.android.material.navigation.NavigationBarView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var glSession: GlSession

    @Inject
    lateinit var settingsStoreRepository: SettingsStoreRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        glSession.onCreate()

        setContentView(R.layout.activity_main)

        val navController = findNavController(R.id.nav_host_fragment)
        setupNavigationBarView(navController)

        val navView = findViewById<View>(R.id.nav_view)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment)) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())

            val orientation = resources.configuration.orientation
            view.updateLayoutParams<CoordinatorLayout.LayoutParams> {
                if (orientation == ORIENTATION_LANDSCAPE) {
                    leftMargin = navView.width
                } else if (orientation == ORIENTATION_PORTRAIT) {
                    bottomMargin = navView.height + insets.bottom
                }
            }

            windowInsets
        }

        glSession.contextStatus
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { status ->
                if (status is GlContextStatus.Lost) {
                    recreate()
                }
            }.launchIn(lifecycleScope)

        settingsStoreRepository.getSpatialGridSizeAsFlow()
            .drop(1)
            .distinctUntilChanged()
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { recreate() }
            .launchIn(lifecycleScope)
    }

    override fun onDestroy() {
        super.onDestroy()
        glSession.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
    }

    private fun setupNavigationBarView(navController: NavController) {
        val navView: NavigationBarView = findViewById(R.id.nav_view)
        navView.setupWithNavController(navController)
    }

}