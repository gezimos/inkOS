package com.github.gezimos.inkos.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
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
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Prefs
import com.github.gezimos.inkos.helper.ContactsHelper
import com.github.gezimos.inkos.helper.SearchHelper
import com.github.gezimos.inkos.helper.T9Helper
import com.github.gezimos.inkos.helper.getHexForOpacity
import com.github.gezimos.inkos.style.LocalPrefs
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.rememberScreenScale
import com.github.gezimos.inkos.style.scaled
import com.github.gezimos.inkos.ui.compose.CallContactRow
import com.github.gezimos.inkos.ui.compose.CallLayout
import com.github.gezimos.inkos.ui.compose.inkOsSafeDrawingPadding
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

                var number by remember { mutableStateOf(TextFieldValue("")) }
                var selectedIndex by remember { mutableIntStateOf(0) }
                var isDpadMode by remember { mutableStateOf(fromKeypad) }
                var allContacts by remember { mutableStateOf<List<ContactRecord>>(emptyList()) }

                val numberFocusRequester = remember { FocusRequester() }
                val listFocusRequester = remember { FocusRequester() }

                LaunchedEffect(Unit) {
                    allContacts = withContext(Dispatchers.IO) { loadContacts() }
                }

                // Arriving from the keypad means the user is already typing on hardware keys, so
                // keep focus on the list and leave the soft keyboard alone.
                LaunchedEffect(Unit) {
                    try {
                        if (fromKeypad) listFocusRequester.requestFocus()
                        else numberFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }

                LaunchedEffect(viewModel) {
                    viewModel.typedDigitEvents.collect { ch ->
                        number = appendDigit(number, ch)
                        selectedIndex = 0
                        isDpadMode = true
                    }
                }

                val matches = remember(number.text, allContacts, homeUi.callContactMatchMode) {
                    matchContacts(allContacts, number.text, homeUi.callContactMatchMode)
                }
                val rowCount = matches.size + if (number.text.isNotEmpty()) 1 else 0

                fun dialRaw() {
                    val digits = number.text.trim()
                    if (digits.isEmpty()) return
                    ctx.dialNumber(digits)
                }

                fun openContact(contact: CallContactRow) {
                    if (contact.number.isNotEmpty()) ctx.dialNumber(contact.number)
                    else ContactsHelper.launchContactQuickActions(ctx, contact.id, contact.lookupKey)
                }

                fun activate(index: Int) {
                    if (index in matches.indices) openContact(matches[index]) else dialRaw()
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
                                        Key.Back, Key.Escape -> {
                                            if (number.text.isNotEmpty()) {
                                                number = TextFieldValue("")
                                                selectedIndex = 0
                                                return@onPreviewKeyEvent true
                                            }
                                            try { keyboardController?.hide() } catch (_: Exception) {}
                                            findNavController().popBackStack()
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.Backspace, Key.Delete -> {
                                            if (number.text.isNotEmpty()) {
                                                val next = number.text.dropLast(1)
                                                number = TextFieldValue(next, TextRange(next.length))
                                                selectedIndex = 0
                                                return@onPreviewKeyEvent true
                                            }
                                            return@onPreviewKeyEvent false
                                        }
                                        Key.DirectionDown -> {
                                            isDpadMode = true
                                            if (rowCount > 0) {
                                                selectedIndex = (selectedIndex + 1).coerceAtMost(rowCount - 1)
                                            }
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.DirectionUp -> {
                                            isDpadMode = true
                                            if (selectedIndex > 0) selectedIndex -= 1
                                            return@onPreviewKeyEvent true
                                        }
                                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.Call -> {
                                            activate(selectedIndex)
                                            return@onPreviewKeyEvent true
                                        }
                                        else -> {}
                                    }
                                    val ch = keyEvent.utf16CodePoint.toChar()
                                    if (ch.isDigit() || ch == '+' || ch == '*' || ch == '#') {
                                        number = appendDigit(number, ch)
                                        selectedIndex = 0
                                        isDpadMode = true
                                        return@onPreviewKeyEvent true
                                    }
                                    false
                                }
                                .padding(32.dp.scaled(screenScale))
                        ) {
                            CallLayout(
                                uiState = drawerUi,
                                number = number,
                                onNumberChange = { newValue ->
                                    val filtered = newValue.text.filter {
                                        it.isDigit() || it == '+' || it == '*' || it == '#'
                                    }
                                    val sel = newValue.selection.end.coerceAtMost(filtered.length)
                                    number = TextFieldValue(filtered, TextRange(sel))
                                    selectedIndex = 0
                                },
                                matches = matches,
                                selectedIndex = selectedIndex,
                                isDpadMode = isDpadMode,
                                numberFocusRequester = numberFocusRequester,
                                onContactClick = { openContact(it) },
                                onDialClick = { dialRaw() }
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
        val id: String,
        val lookupKey: String,
        val name: String,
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
            ).map {
                ContactRecord(
                    id = it.id,
                    lookupKey = it.lookupKey,
                    name = it.name,
                    normalizedName = SearchHelper.normalizeString(it.name),
                    number = it.phoneNumber.orEmpty()
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun matchContacts(
        contacts: List<ContactRecord>,
        query: String,
        matchMode: Int
    ): List<CallContactRow> {
        val digits = query.filter { it.isDigit() }
        if (digits.isEmpty()) return emptyList()

        val scored = ArrayList<Pair<ContactRecord, Int>>()
        for (c in contacts) {
            var score = 0
            if (T9Helper.matchesNumber(c.number, digits)) {
                score = if (T9Helper.stripNumber(c.number).startsWith(digits)) 100 else 80
            }
            if (matchMode == 1) {
                val t9 = T9Helper.score(c.normalizedName, digits, 95)
                if (t9 > score) score = t9
            }
            if (score > 0) scored.add(c to score)
        }
        scored.sortWith(compareByDescending<Pair<ContactRecord, Int>> { it.second }.thenBy { it.first.name })
        return scored.take(MAX_RESULTS).map { (c, _) ->
            CallContactRow(id = c.id, lookupKey = c.lookupKey, name = c.name, number = c.number)
        }
    }

    private fun appendDigit(current: TextFieldValue, ch: Char): TextFieldValue {
        val next = current.text + ch
        return TextFieldValue(next, TextRange(next.length))
    }
}
