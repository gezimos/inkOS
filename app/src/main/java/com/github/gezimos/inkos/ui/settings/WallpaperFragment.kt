package com.github.gezimos.inkos.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.github.gezimos.inkos.ui.common.inkOsSafeDrawingPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.system.getHexForOpacity
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.ui.settings.WallpaperUI
import com.github.gezimos.inkos.ui.dialogs.ComposeDialogManager

class WallpaperFragment : Fragment() {

    private lateinit var prefs: Prefs
    private var innerBack: () -> Boolean = { false }
    private lateinit var viewModel: MainViewModel
    private val dialogManager: ComposeDialogManager by lazy {
        ComposeDialogManager(requireContext(), requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = activity?.run {
            ViewModelProvider(this)[MainViewModel::class.java]
        } ?: throw Exception("Invalid Activity")
        prefs = viewModel.getPrefs()
        
        val backgroundColor = getHexForOpacity(requireContext())
        val isDark = prefs.appTheme == Constants.Theme.Dark
        val context = requireContext()
        
        val rootLayout = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val composeView = ComposeView(context).apply {
            setContent {
                SettingsTheme(isDark) {
                    Box(Modifier.fillMaxSize().inkOsSafeDrawingPadding()) {
                        val homeUiStateValue by viewModel.homeUiState.collectAsState()
                        val settingsSize = (homeUiStateValue.settingsSize - 3)

                        WallpaperUI(
                            onBackClick = { findNavController().popBackStack() },
                            showSheet = { content -> dialogManager.showSheet(content) },
                            dismissSheet = { dialogManager.dismissAll() },
                            fontSize = if (settingsSize > 0) settingsSize.sp else TextUnit.Unspecified,
                            isDark = isDark,
                            showStatusBar = homeUiStateValue.showStatusBar,
                            onExternalWallpaperClick = {
                                try {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SET_WALLPAPER)
                                    startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, context.getString(com.github.gezimos.inkos.R.string.toast_wallpaper_unavailable), android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            onRegisterBack = { innerBack = it },
                            onWallpaperSet = {
                                findNavController().popBackStack(com.github.gezimos.inkos.R.id.mainFragment, false)
                            }
                        )
                    }
                }
            }
        }

        rootLayout.addView(composeView)
        return rootLayout
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!innerBack()) {
                        try { findNavController().popBackStack() } catch (_: Exception) {}
                    }
                }
            }
        )
    }
}
