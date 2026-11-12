package com.github.gezimos.inkos.ui.call

import com.github.gezimos.inkos.ui.drawer.AppsDrawerState

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.github.gezimos.common.dialNumber
import com.github.gezimos.inkos.MainViewModel
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.search.ContactItem
import com.github.gezimos.inkos.helper.search.ContactsHelper
import com.github.gezimos.inkos.helper.search.SearchHelper
import com.github.gezimos.inkos.helper.search.T9Helper
import com.github.gezimos.inkos.helper.system.getHexForOpacity
import com.github.gezimos.inkos.style.LocalPrefs
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.drawer.AppsDrawerLayout
import com.github.gezimos.inkos.ui.common.inkOsSafeDrawingPadding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_RESULTS = 8

class CallFragment : Fragment() {

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]
        prefs = viewModel.getPrefs()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        // Opened by typing a digit on home, so the digit arrives over typedDigitEvents (replayed,
        // exactly like the drawer's type-to-search) rather than as an argument.
        val fromKeypad = arguments?.getBoolean("fromKeypad", false) ?: false

        val root = android.widget.FrameLayout(ctx).apply {
            setBackgroundColor(getHexForOpacity(ctx))
            clipToPadding = false
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val composeView = ComposeView(ctx).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val homeUi by viewModel.homeUiState.collectAsState()
                val drawerUi by viewModel.appsDrawerUiState.collectAsState()
                val isDark = homeUi.appTheme == Constants.Theme.Dark ||
                        (homeUi.appTheme == Constants.Theme.System && isSystemInDarkTheme())
                val screenScale = rememberScreenScale()
                val keyboardController = LocalSoftwareKeyboardController.current

                val state = remember {
                    AppsDrawerState(
                        flag = Constants.AppDrawerFlag.LaunchApp,
                        position = 0,
                        apps = emptyList(),
                        appsPerPage = MAX_RESULTS
                    ).apply {
                        searchEnabled = true
                        isDpadMode = fromKeypad
                        // -1 keeps focus on the typed number until the user steps into the names.
                        selectedItemIndex = -1
                    }
                }
                var allContacts by remember { mutableStateOf<List<ContactRecord>>(emptyList()) }

                val searchFocusRequester = remember { FocusRequester() }
                val listFocusRequester = remember { FocusRequester() }

                LaunchedEffect(Unit) {
                    allContacts = withContext(Dispatchers.IO) { loadContacts() }
                }

                LaunchedEffect(Unit) {
                    try {
                        if (fromKeypad) {
                            listFocusRequester.requestFocus()
                        } else {
                            // Focusing hands a still-held key to the IME, so wait it out
                            val act = activity as? com.github.gezimos.inkos.MainActivity
                            kotlinx.coroutines.delay(10L)
                            repeat(40) {
                                if (state.searchFieldHasFocus) return@LaunchedEffect
                                if (act?.isNumberKeyHeld != true) {
                                    try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                                    try { keyboardController?.show() } catch (_: Exception) {}
                                }
                                kotlinx.coroutines.delay(75)
                            }
                        }
                    } catch (_: Exception) {}
                }

                // MainActivity fires this when a held number key is released
                LaunchedEffect(viewModel) {
                    viewModel.keyboardPokeEvents.collect {
                        if (fromKeypad || state.searchFieldHasFocus) return@collect
                        try { searchFocusRequester.requestFocus() } catch (_: Exception) {}
                        try { keyboardController?.show() } catch (_: Exception) {}
                    }
                }

                LaunchedEffect(viewModel) {
                    viewModel.typedDigitEvents.collect { ch ->
                        state.searchQuery = appendDigit(state.searchQuery, ch)
                        state.isDpadMode = true
                    }
                }

                val matches = remember(state.searchQuery.text, allContacts) {
                    matchContacts(allContacts, state.searchQuery.text)
                }
                // AppsDrawerLayout lays its list out with SpaceBetween, so a short list has to be
                // padded to a full page or the few real rows get flung to the screen corners.
                val paddedMatches = remember(matches, state.appsPerPage) {
                    val slots = state.appsPerPage.coerceAtLeast(matches.size)
                    List(slots) { i -> matches.getOrNull(i) }
                }
                // Typing changes the list under the selection, so drop back to the number.
                LaunchedEffect(state.searchQuery.text) { state.selectedItemIndex = -1 }

                fun dialRaw() {
                    val digits = state.searchQuery.text.trim()
                    if (digits.isEmpty() || digits.any { it.isLetter() }) return
                    ctx.dialNumber(digits)
                }

                fun openContact(app: AppListItem) {
                    val number = app.activityClass
                    if (number.isNotEmpty()) ctx.dialNumber(number) else dialRaw()
                }

                fun activate() {
                    val i = state.selectedItemIndex
                    when {
                        i in matches.indices -> openContact(matches[i])
                        state.searchQuery.text.any { it.isLetter() } -> matches.firstOrNull()?.let { openContact(it) }
                        else -> dialRaw()
                    }
                }

                CompositionLocalProvider(LocalPrefs provides prefs) {
                    SettingsTheme(isDark) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(getHexForOpacity(ctx)))
                                .inkOsSafeDrawingPadding()
                                .focusRequester(listFocusRequester)
                                .focusable()
                                .onPreviewKeyEvent { keyEvent ->
                                    if (keyEvent.type != KeyEventType.KeyDown) {
                                        return@onPreviewKeyEvent false
                                    }
                                    when (keyEvent.key) {
                                        Key.Back -> {
                                            if (state.searchQuery.text.isEmpty()) {
                                                try { keyboardController?.hide() } catch (_: Exception) {}
                                                findNavController().popBackStack()
                                                return@onPreviewKeyEvent true
                                            }
                                            // Keypad dialer behaviour: tap deletes a digit, hold clears
                                            state.searchQuery = if (keyEvent.nativeKeyEvent.repeatCount > 0) {
                                                TextFieldValue("")
                                            } else {
                                                SearchHelper.backspaceSearch(state.searchQuery)
                                            }
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.Escape -> {
                                            try { keyboardController?.hide() } catch (_: Exception) {}
                                            findNavController().popBackStack()
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.Backspace, Key.Delete -> {
                                            // While focused the IME deletes; doing it here too eats two
                                            if (state.searchFieldHasFocus) return@onPreviewKeyEvent false
                                            if (state.searchQuery.text.isNotEmpty()) {
                                                state.searchQuery =
                                                    SearchHelper.backspaceSearch(state.searchQuery)
                                                return@onPreviewKeyEvent true
                                            }
                                            return@onPreviewKeyEvent false
                                        }
                                        Key.DirectionDown -> {
                                            state.isDpadMode = true
                                            if (matches.isNotEmpty()) {
                                                state.selectedItemIndex =
                                                    (state.selectedItemIndex + 1)
                                                        .coerceAtMost(matches.size - 1)
                                            }
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.DirectionUp -> {
                                            state.isDpadMode = true
                                            if (state.selectedItemIndex >= 0) {
                                                state.selectedItemIndex -= 1
                                            }
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.Call -> {
                                            activate()
                                            return@onPreviewKeyEvent true
                                        }
                                        else -> {}
                                    }
                                    val ch = keyEvent.utf16CodePoint.toChar()
                                    if (ch.isDigit() || ch == '+' || ch == '*' || ch == '#') {
                                        state.searchQuery = appendDigit(state.searchQuery, ch)
                                        state.isDpadMode = true
                                        return@onPreviewKeyEvent true
                                    }
                                    false
                                }
                                .padding(32.dp.scaled(screenScale))
                        ) {
                            AppsDrawerLayout(
                                state = state,
                                uiState = drawerUi,
                                displayApps = matches,
                                paddedDisplayApps = paddedMatches,
                                isCalculated = true,
                                searchFocusRequester = searchFocusRequester,
                                onAppClick = { openContact(it) },
                                onAppLongClick = {},
                                onRename = { _, _ -> },
                                onSearchQueryChange = { newValue ->
                                    val filtered = newValue.text.filter {
                                        it.isLetterOrDigit() || it == ' ' || it == '+' || it == '*' || it == '#'
                                    }
                                    val sel = newValue.selection.end.coerceAtMost(filtered.length)
                                    state.searchQuery = TextFieldValue(filtered, TextRange(sel))
                                },
                                onSearchAction = { activate() },
                                onInteract = { state.isDpadMode = false },
                                onCloseMenu = {},
                                homePagesNum = homeUi.homePagesNum
                            )
                        }
                    }
                }
            }
        }

        root.addView(composeView)
        return root
    }

    override fun onPause() {
        super.onPause()
        try { viewModel.clearTypedCharReplay() } catch (_: Exception) {}
    }

    private data class ContactRecord(
        val item: AppListItem,
        val normalizedName: String,
        val number: String
    )

    private fun loadContacts(): List<ContactRecord> {
        val ctx = context ?: return emptyList()
        if (!ContactsHelper.hasContactsPermission(ctx)) return emptyList()
        return try {
            ContactsHelper.searchContacts(
                ctx,
                "",
                listAll = true,
                allowedAccounts = prefs.appDrawerSearchContactAccounts
            ).map { toRecord(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // The drawer's AppItem renders activityLabel and nothing else, which is what we want here: a
    // name and no number. The number rides along in activityClass, matching the convention that
    // activityPackage is the type tag and activityClass is the payload.
    private fun toRecord(contact: ContactItem): ContactRecord = ContactRecord(
        item = AppListItem(
            activityLabel = contact.name,
            activityPackage = Constants.INTERNAL_CONTACT_PREFIX + contact.id,
            activityClass = contact.phoneNumber.orEmpty(),
            user = android.os.Process.myUserHandle(),
            customLabel = "",
            shortcutId = null
        ),
        normalizedName = T9Helper.normalizeName(contact.name),
        number = contact.phoneNumber.orEmpty()
    )

    // Number and T9 name matching each have their own setting; the best of the enabled two wins.
    private fun matchContacts(
        contacts: List<ContactRecord>,
        query: String
    ): List<AppListItem> {
        if (query.any { it.isLetter() }) {
            val normalizedQuery = SearchHelper.normalizeString(query)
            if (normalizedQuery.isEmpty()) return emptyList()
            return contacts
                .map { it to SearchHelper.scoreStrict(SearchHelper.normalizeString(it.item.activityLabel), normalizedQuery, 100, it.item.activityLabel) }
                .filter { it.second > 0 }
                .sortedWith(compareByDescending<Pair<ContactRecord, Int>> { it.second }.thenBy { it.first.item.activityLabel })
                .take(MAX_RESULTS)
                .map { it.first.item }
        }
        val digits = query.filter { it.isDigit() }
        if (digits.isEmpty()) return emptyList()

        val matchNumbers = prefs.dialMatchNumbers
        val matchNames = prefs.dialMatchNames
        if (!matchNumbers && !matchNames) return emptyList()

        val scored = ArrayList<Pair<ContactRecord, Int>>()
        for (c in contacts) {
            var score = 0
            if (matchNumbers && T9Helper.matchesNumber(c.number, query)) {
                score = if (T9Helper.matchesNumberPrefix(c.number, query)) 100 else 80
            }
            if (matchNames) {
                val t9 = T9Helper.score(c.normalizedName, digits, 95)
                if (t9 > score) score = t9
            }
            if (score > 0) scored.add(c to score)
        }
        scored.sortWith(
            compareByDescending<Pair<ContactRecord, Int>> { it.second }
                .thenBy { it.first.item.activityLabel }
        )
        return scored.take(MAX_RESULTS).map { it.first.item }
    }

    private fun appendDigit(current: TextFieldValue, ch: Char): TextFieldValue {
        val next = current.text + ch
        return TextFieldValue(next, TextRange(next.length))
    }
}
