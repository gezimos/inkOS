package com.github.gezimos.inkos.helper.search

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.ContactsContract
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.webkit.MimeTypeMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.content.ContextCompat
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.data.AppListItem
import com.github.gezimos.inkos.data.Constants
import java.text.Normalizer
import java.util.Locale

object SearchHelper {
    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val PUNCTUATION_REGEX = Regex("[-_+,. ]")
    private val PUNCTUATION_NO_SPACE_REGEX = Regex("[-_+,.]")


    private const val FREQ_PREF_KEY = "search_launch_frequency"
    private const val FREQ_MAX_PREFIXES = 200
    private const val FREQ_BOOST_PER_COUNT = 3
    private const val FREQ_MAX_BOOST = 30
    private const val FREQ_MAX_COUNT = 10

    @Volatile
    private var freqMap: MutableMap<String, MutableMap<String, Int>>? = null
    @Volatile
    private var decayApplied = false

    private fun loadFreqMap(context: android.content.Context): MutableMap<String, MutableMap<String, Int>> {
        freqMap?.let { return it }
        val prefs = context.getSharedPreferences("inkos_search", android.content.Context.MODE_PRIVATE)
        val json = prefs.getString(FREQ_PREF_KEY, null)
        val map: MutableMap<String, MutableMap<String, Int>> = if (json != null) {
            try {
                val type = object : com.google.gson.reflect.TypeToken<MutableMap<String, MutableMap<String, Int>>>() {}.type
                com.google.gson.Gson().fromJson(json, type) ?: mutableMapOf()
            } catch (_: Exception) { mutableMapOf() }
        } else mutableMapOf()

        if (!decayApplied) {
            decayApplied = true
            var changed = false
            val prefixIterator = map.entries.iterator()
            while (prefixIterator.hasNext()) {
                val (_, pkgMap) = prefixIterator.next()
                val pkgIterator = pkgMap.entries.iterator()
                while (pkgIterator.hasNext()) {
                    val entry = pkgIterator.next()
                    val halved = entry.value / 2
                    if (halved == 0) { pkgIterator.remove(); changed = true }
                    else { entry.setValue(halved); changed = true }
                }
                if (pkgMap.isEmpty()) { prefixIterator.remove() }
            }
            if (changed) {
                val decayJson = com.google.gson.Gson().toJson(map)
                prefs.edit().putString(FREQ_PREF_KEY, decayJson).apply()
            }
        }

        freqMap = map
        return map
    }

    private fun saveFreqMap(context: android.content.Context) {
        val map = freqMap ?: return
        val json = com.google.gson.Gson().toJson(map)
        context.getSharedPreferences("inkos_search", android.content.Context.MODE_PRIVATE)
            .edit().putString(FREQ_PREF_KEY, json).apply()
    }

    fun recordLaunch(context: android.content.Context, query: String, packageName: String) {
        if (query.isBlank() || packageName.startsWith("com.inkos.internal")) return
        val prefix = normalizeString(query).take(2)
        if (prefix.length < 2) return
        val map = loadFreqMap(context)
        val pkgMap = map.getOrPut(prefix) { mutableMapOf() }
        pkgMap[packageName] = ((pkgMap[packageName] ?: 0) + 1).coerceAtMost(FREQ_MAX_COUNT)
        if (map.size > FREQ_MAX_PREFIXES) {
            map.entries.sortedBy { it.value.values.sum() }.take(map.size - FREQ_MAX_PREFIXES)
                .forEach { map.remove(it.key) }
        }
        saveFreqMap(context)
    }

    fun getFrequencyBoost(context: android.content.Context, normalizedQuery: String, packageName: String): Int {
        if (normalizedQuery.length < 2) return 0
        val prefix = normalizedQuery.take(2)
        val map = loadFreqMap(context)
        val count = map[prefix]?.get(packageName) ?: return 0
        return (count * FREQ_BOOST_PER_COUNT).coerceAtMost(FREQ_MAX_BOOST)
    }


    fun keyToChar(key: Key): Char? = when (key) {
        Key.A -> 'a'; Key.B -> 'b'; Key.C -> 'c'; Key.D -> 'd'
        Key.E -> 'e'; Key.F -> 'f'; Key.G -> 'g'; Key.H -> 'h'
        Key.I -> 'i'; Key.J -> 'j'; Key.K -> 'k'; Key.L -> 'l'
        Key.M -> 'm'; Key.N -> 'n'; Key.O -> 'o'; Key.P -> 'p'
        Key.Q -> 'q'; Key.R -> 'r'; Key.S -> 's'; Key.T -> 't'
        Key.U -> 'u'; Key.V -> 'v'; Key.W -> 'w'; Key.X -> 'x'
        Key.Y -> 'y'; Key.Z -> 'z'
        else -> null
    }

    fun keyToDigit(key: Key): Char? = when (key) {
        Key.Zero, Key.NumPad0 -> '0'; Key.One, Key.NumPad1 -> '1'
        Key.Two, Key.NumPad2 -> '2'; Key.Three, Key.NumPad3 -> '3'
        Key.Four, Key.NumPad4 -> '4'; Key.Five, Key.NumPad5 -> '5'
        Key.Six, Key.NumPad6 -> '6'; Key.Seven, Key.NumPad7 -> '7'
        Key.Eight, Key.NumPad8 -> '8'; Key.Nine, Key.NumPad9 -> '9'
        else -> null
    }

    fun appendCharToSearch(searchQuery: TextFieldValue, ch: Char): TextFieldValue {
        val newText = (searchQuery.text + ch).lowercase()
        return TextFieldValue(text = newText, selection = TextRange(newText.length))
    }

    fun backspaceSearch(searchQuery: TextFieldValue): TextFieldValue {
        if (searchQuery.text.isEmpty()) return searchQuery
        val newText = searchQuery.text.dropLast(1)
        return TextFieldValue(text = newText, selection = TextRange(newText.length))
    }

    // Digits are excluded from keyEventToChar so the keypad slots can claim them. This is the
    // parallel path for Numbers mode.
    fun keyEventToDigit(event: KeyEvent): Char? {
        return try {
            when (event.keyCode) {
                in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ->
                    ('0' + (event.keyCode - KeyEvent.KEYCODE_0))
                KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> '*'
                KeyEvent.KEYCODE_POUND -> '#'
                KeyEvent.KEYCODE_PLUS -> '+'
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun keyEventToChar(event: KeyEvent): Char? {
        return try {
            val unicode = event.unicodeChar
            if (unicode == 0) return null
            val ch = unicode.toChar()
            val lower = ch.lowercaseChar()
            if (lower in 'a'..'z') lower else null
        } catch (_: Exception) {
            null
        }
    }


    /** Strict scoring — prefix and word-start contains only, no fuzzy. For music, files, settings. */
    fun scoreStrict(normalizedLabel: String, normalizedQuery: String, topScore: Int, originalLabel: String? = null): Int {
        if (normalizedLabel.startsWith(normalizedQuery)) return topScore
        if (!normalizedLabel.contains(normalizedQuery)) return 0
        if (originalLabel == null) return (topScore * 0.9).toInt()
        val spacedLabel = normalizeKeepSpaces(originalLabel)
        val stripped = normalizeString(originalLabel)
        var searchFrom = 0
        while (true) {
            val idx = stripped.indexOf(normalizedQuery, searchFrom)
            if (idx < 0) break
            if (idx == 0) return (topScore * 0.95).toInt()
            val spacedIdx = mapStrippedToSpaced(spacedLabel, idx)
            if (spacedIdx > 0 && spacedLabel[spacedIdx - 1] == ' ') return (topScore * 0.9).toInt()
            searchFrom = idx + 1
        }
        return 0
    }

    fun scorePreNormalized(normalizedLabel: String, normalizedQuery: String, topScore: Int, originalLabel: String? = null): Int {
        if (normalizedLabel.startsWith(normalizedQuery)) return topScore
        if (normalizedLabel.contains(normalizedQuery)) {
            if (originalLabel != null) {
                val spacedLabel = normalizeKeepSpaces(originalLabel)
                val idx = normalizedLabel.indexOf(normalizedQuery)
                if (idx > 0) {
                    val spacedIdx = mapStrippedToSpaced(spacedLabel, idx)
                    if (spacedIdx > 0 && spacedLabel[spacedIdx - 1] == ' ') {
                        return (topScore * 0.95).toInt() // word-start contains > mid-word contains
                    }
                }
            }
            return (topScore * 0.9).toInt()
        }
        if (!isSubsequence(normalizedQuery, normalizedLabel)) return 0
        val spacedLabel = if (originalLabel != null) normalizeKeepSpaces(originalLabel) else null
        val fuzzyScore = calculateFuzzyScore(normalizedLabel, normalizedQuery, spacedLabel)
        if (fuzzyScore < 0.4f) return 0
        return (fuzzyScore * topScore).toInt()
    }

    private fun isSubsequence(query: String, label: String): Boolean {
        var qi = 0
        for (c in label) {
            if (qi < query.length && c == query[qi]) qi++
        }
        return qi == query.length
    }


    internal fun normalizeString(input: String): String {
        return input
            .uppercase(Locale.getDefault())
            .let { normalizeDiacritics(it) }
            .replace(PUNCTUATION_REGEX, "")
    }

    private fun normalizeKeepSpaces(input: String): String {
        val camelSpaced = buildString {
            for (i in input.indices) {
                if (i > 0 && input[i].isUpperCase() && input[i - 1].isLowerCase()) append(' ')
                append(input[i])
            }
        }
        return Normalizer.normalize(camelSpaced.uppercase(Locale.getDefault()), Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .replace(PUNCTUATION_NO_SPACE_REGEX, " ")
    }

    private fun mapStrippedToSpaced(spaced: String, strippedIndex: Int): Int {
        var count = 0
        for (i in spaced.indices) {
            if (spaced[i] != ' ') {
                if (count == strippedIndex) return i
                count++
            }
        }
        return spaced.length
    }

    private fun normalizeDiacritics(input: String): String {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
    }

    private fun calculateFuzzyScore(stripped: String, query: String, spacedLabel: String?): Float {
        val m = stripped.length
        val n = query.length
        if (n == 0 || m == 0) return 0f

        val currentPositions = IntArray(n)
        val bestScore = floatArrayOf(-1f)

        fun recurse(queryIdx: Int, labelIdx: Int, depth: Int) {
            if (queryIdx == n) {
                val score = scorePositions(currentPositions, stripped, query, spacedLabel)
                if (score > bestScore[0]) bestScore[0] = score
                return
            }
            if (depth > 5) {
                var idx = labelIdx
                for (qi in queryIdx until n) {
                    var found = false
                    while (idx < m) {
                        if (stripped[idx] == query[qi]) { currentPositions[qi] = idx; idx++; found = true; break }
                        idx++
                    }
                    if (!found) return
                }
                val score = scorePositions(currentPositions, stripped, query, spacedLabel)
                if (score > bestScore[0]) bestScore[0] = score
                return
            }
            for (j in labelIdx until m) {
                if (stripped[j] == query[queryIdx]) {
                    currentPositions[queryIdx] = j
                    recurse(queryIdx + 1, j + 1, depth + 1)
                }
            }
        }

        recurse(0, 0, 0)
        if (bestScore[0] < 0f) return 0f
        return bestScore[0]
    }

    private fun scorePositions(
        positions: IntArray, stripped: String, query: String, spacedLabel: String?
    ): Float {
        val n = positions.size
        val m = stripped.length
        val firstIdx = positions[0]
        val lastIdx = positions[n - 1]
        val span = lastIdx - firstIdx + 1

        val maxSpan = if (n <= 2) n * 4 else n * 3
        if (span > maxSpan) return -1f

        val baseScore = n.toFloat() / maxOf(m, n)
        val tightness = n.toFloat() / span
        var score = (baseScore * tightness).coerceAtMost(0.85f)

        if (spacedLabel == null) return score

        var boundaryMatches = 0
        var bonus = 0f
        for (i in 0 until n) {
            val pos = mapStrippedToSpaced(spacedLabel, positions[i])

            if (pos == 0) {
                bonus += 0.15f
                boundaryMatches++
            } else if (pos > 0 && spacedLabel[pos - 1] == ' ') {
                bonus += 0.15f
                boundaryMatches++
            }

            if (i > 0 && positions[i] == positions[i - 1] + 1) {
                bonus += 0.08f
            }
        }

        if (boundaryMatches == n) {
            score = score.coerceAtLeast(0.55f)
        }

        return (score + bonus).coerceAtMost(0.89f)
    }


    fun createWebSearchItem(context: Context, query: String): AppListItem {
        return AppListItem(
            activityLabel = context.getString(R.string.search_web_for, query),
            activityPackage = Constants.INTERNAL_WEB_SEARCH,
            activityClass = query,
            user = Process.myUserHandle(),
            customLabel = "",
            shortcutId = null
        )
    }

    fun launchWebSearch(context: Context, query: String) {
        val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(android.app.SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            return
        }
        val fallback = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (fallback.resolveActivity(context.packageManager) != null) {
            context.startActivity(fallback)
        }
    }
}


data class ContactItem(
    val id: String,
    val name: String,
    val phoneNumber: String?,
    val lookupKey: String,
    val photoUri: String? = null
)

object ContactsHelper {

    /** Sentinel key for local/phone contacts that have null account type. */
    const val LOCAL_ACCOUNT_KEY = "__local__"

    fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /** Returns distinct (accountKey → displayLabel) pairs for traditional contact sources only. */
    fun getAvailableAccounts(context: Context): List<Pair<String, String>> {
        if (!hasContactsPermission(context)) return emptyList()
        val seen = mutableSetOf<String>()
        val result = mutableListOf<Pair<String, String>>()
        try {
            context.contentResolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(ContactsContract.RawContacts.ACCOUNT_TYPE, ContactsContract.RawContacts.ACCOUNT_NAME),
                "${ContactsContract.RawContacts.DELETED} = 0",
                null, null
            )?.use { cursor ->
                val typeCol = cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                val nameCol = cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                while (cursor.moveToNext()) {
                    val type = cursor.getString(typeCol)
                    if (!isTraditionalAccountType(type)) continue
                    val name = cursor.getString(nameCol)
                    val key = type ?: LOCAL_ACCOUNT_KEY
                    if (seen.add(key)) {
                        result.add(key to accountLabel(context, type, name))
                    }
                }
            }
        } catch (_: Exception) {}
        return result
    }

    /** Only allow phone, SIM, SDN, Google, and similar traditional contact sources. */
    private fun isTraditionalAccountType(accountType: String?): Boolean {
        if (accountType == null) return true // local/phone
        val lower = accountType.lowercase()
        return lower == "com.google" ||
            lower.contains("sim") ||
            lower.contains("sdn") ||
            lower.contains("phone") ||
            lower.contains("contact") ||
            lower.contains("exchange")
    }

    /** Human-readable label for an account type. */
    private fun accountLabel(context: Context, accountType: String?, accountName: String?): String = when (accountType) {
        null -> context.getString(R.string.contact_account_phone)
        "com.google" -> if (!accountName.isNullOrBlank())
            context.getString(R.string.contact_account_google_named, accountName)
        else context.getString(R.string.contact_account_google)
        else -> when {
            accountType.contains("sim", ignoreCase = true) ->
                if (!accountName.isNullOrBlank() && accountName.contains("2"))
                    context.getString(R.string.contact_account_sim_2)
                else context.getString(R.string.contact_account_sim)
            accountType.contains("sdn", ignoreCase = true) -> context.getString(R.string.contact_account_sdn)
            accountType.contains("phone", ignoreCase = true) -> context.getString(R.string.contact_account_phone)
            accountType.contains("exchange", ignoreCase = true) ->
                if (!accountName.isNullOrBlank())
                    context.getString(R.string.contact_account_exchange_named, accountName)
                else context.getString(R.string.contact_account_exchange)
            else -> accountType.substringAfterLast(".").replaceFirstChar { it.uppercase() }
        }
    }
    private fun getAllowedContactIds(context: Context, allowedAccounts: Set<String>?): Set<String>? {
        if (allowedAccounts == null) return null
        val ids = mutableSetOf<String>()
        // Split into null-type (local) and non-null types
        val hasLocal = allowedAccounts.contains(LOCAL_ACCOUNT_KEY)
        val nonLocalTypes = allowedAccounts.filter { it != LOCAL_ACCOUNT_KEY }

        val clauses = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (hasLocal) {
            clauses.add("${ContactsContract.RawContacts.ACCOUNT_TYPE} IS NULL")
        }
        if (nonLocalTypes.isNotEmpty()) {
            clauses.add("${ContactsContract.RawContacts.ACCOUNT_TYPE} IN (${nonLocalTypes.joinToString(",") { "?" }})")
            args.addAll(nonLocalTypes)
        }
        if (clauses.isEmpty()) return ids // empty set = no accounts selected

        val selection = "(${clauses.joinToString(" OR ")}) AND ${ContactsContract.RawContacts.DELETED} = 0"
        try {
            context.contentResolver.query(
                ContactsContract.RawContacts.CONTENT_URI,
                arrayOf(ContactsContract.RawContacts.CONTACT_ID),
                selection,
                args.toTypedArray(),
                null
            )?.use { cursor ->
                val col = cursor.getColumnIndex(ContactsContract.RawContacts.CONTACT_ID)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(col)
                    if (id != null) ids.add(id)
                }
            }
        } catch (_: Exception) {}
        return ids
    }

    fun searchContacts(context: Context, query: String, listAll: Boolean = false, allowedAccounts: Set<String>? = null, withNumbers: Boolean = true): List<ContactItem> {
        if (!hasContactsPermission(context)) return emptyList()
        if (query.isBlank() && !listAll) return emptyList()
        if (allowedAccounts != null && allowedAccounts.isEmpty()) return emptyList()

        val allowedIds = getAllowedContactIds(context, allowedAccounts)

        val scored = mutableListOf<Pair<ContactItem, Int>>()
        val contactsMap = mutableMapOf<String, ContactItem>()

        val contentResolver = context.contentResolver

        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI
        )

        val sortOrder = "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"

        try {
            contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                val nameColumn = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val lookupKeyColumn = cursor.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
                val photoUriColumn = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
                val normalizedQuery = if (!listAll) SearchHelper.normalizeString(query) else ""

                while (cursor.moveToNext()) {
                    val id = cursor.getString(idColumn)
                    // Skip contacts not in allowed accounts
                    if (allowedIds != null && id !in allowedIds) continue
                    val name = cursor.getString(nameColumn) ?: continue
                    val score = if (listAll) 100 else SearchHelper.scorePreNormalized(SearchHelper.normalizeString(name), normalizedQuery, 100)
                    if (score == 0) continue
                    val lookupKey = cursor.getString(lookupKeyColumn) ?: id
                    val photoUri = cursor.getString(photoUriColumn)

                    if (!contactsMap.containsKey(id)) {
                        val contact = ContactItem(
                            id = id,
                            name = name,
                            phoneNumber = null,
                            lookupKey = lookupKey,
                            photoUri = photoUri
                        )
                        contactsMap[id] = contact
                        scored.add(contact to score)
                    }
                }
            }

            // Sort by score descending, take top results
            if (!listAll) {
                scored.sortByDescending { it.second }
                val top = scored.take(10)
                scored.clear()
                scored.addAll(top)
            }

            val contacts = scored.map { it.first }.toMutableList()

            if (withNumbers && contacts.isNotEmpty()) {
                val contactIds = contacts.map { it.id }
                val phoneProjection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )

                val phoneSelection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} IN (${contactIds.joinToString(",")})"

                contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    phoneProjection,
                    phoneSelection,
                    null,
                    null
                )?.use { phoneCursor ->
                    val contactIdColumn = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                    val numberColumn = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                    while (phoneCursor.moveToNext()) {
                        val contactId = phoneCursor.getString(contactIdColumn)
                        val number = phoneCursor.getString(numberColumn)

                        contactsMap[contactId]?.let { contact ->
                            if (contact.phoneNumber == null) {
                                val index = contacts.indexOf(contact)
                                if (index >= 0) {
                                    contacts[index] = contact.copy(phoneNumber = number)
                                    contactsMap[contactId] = contacts[index]
                                }
                            }
                        }
                    }
                }
            }

            return contacts
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return emptyList()
    }

    fun convertToAppListItem(contact: ContactItem): AppListItem {
        return AppListItem(
            activityLabel = contact.name,
            activityPackage = Constants.INTERNAL_CONTACT_PREFIX + contact.id,
            activityClass = contact.photoUri ?: "",
            user = Process.myUserHandle(),
            customLabel = "",
            shortcutId = null
        )
    }

    /** Query the real lookup key for a contact ID. Returns null if not found. */
    fun getLookupKey(context: Context, contactId: String): String? {
        try {
            context.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(ContactsContract.Contacts.LOOKUP_KEY),
                "${ContactsContract.Contacts._ID} = ?",
                arrayOf(contactId),
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) return cursor.getString(0)
            }
        } catch (_: Exception) {}
        return null
    }

    fun launchContactQuickActions(context: Context, contactId: String, lookupKey: String) {
        val contactUri = ContactsContract.Contacts.getLookupUri(contactId.toLongOrNull() ?: 0, lookupKey)

        val intents = mutableListOf<Intent>()

        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            data = contactUri
        }
        intents.add(viewIntent)

        var phoneNumber: String? = null
        try {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                arrayOf(contactId),
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val numberColumn = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    phoneNumber = cursor.getString(numberColumn)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        phoneNumber?.let { number ->
            val callIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$number")
            }
            intents.add(callIntent)

            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$number")
            }
            intents.add(smsIntent)
        }

        if (intents.isNotEmpty()) {
            val chooserIntent = Intent.createChooser(intents.removeAt(0), context.getString(R.string.contact_action_chooser_title))
            if (intents.isNotEmpty()) {
                chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, intents.toTypedArray())
            }
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
        }
    }
}



object MusicSearchHelper {

    fun hasAudioPermission(context: Context): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun search(context: Context, query: String, limit: Int = 10): List<AppListItem> {
        if (!hasAudioPermission(context)) return emptyList()
        if (query.isBlank()) return emptyList()

        val scored = mutableListOf<Pair<AppListItem, Int>>()
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )

        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)

                val normalizedQuery = SearchHelper.normalizeString(query)
                while (cursor.moveToNext()) {
                    val title = cursor.getString(titleCol) ?: continue
                    val normalizedTitle = SearchHelper.normalizeString(title)
                    val artist = cursor.getString(artistCol)
                    val titleScore = SearchHelper.scoreStrict(normalizedTitle, normalizedQuery, 100, title)
                    val artistScore = if (!artist.isNullOrBlank()) {
                        SearchHelper.scoreStrict(SearchHelper.normalizeString(artist), normalizedQuery, 100, artist)
                    } else 0
                    val bestScore = maxOf(titleScore, artistScore)
                    if (bestScore == 0) continue
                    val id = cursor.getLong(idCol)
                    val contentUri = Uri.withAppendedPath(uri, id.toString()).toString()
                    val label = if (!artist.isNullOrBlank() && artist != "<unknown>") {
                        context.getString(R.string.music_search_label, title, artist)
                    } else {
                        title
                    }
                    scored.add(
                        AppListItem(
                            activityLabel = label,
                            activityPackage = Constants.INTERNAL_MUSIC,
                            activityClass = contentUri,
                            user = Process.myUserHandle(),
                            customLabel = "",
                            shortcutId = null
                        ) to bestScore
                    )
                }
            }
        } catch (_: Exception) { }

        scored.sortByDescending { it.second }
        return scored.take(limit).map { it.first }
    }

    fun launch(context: Context, contentUriString: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(contentUriString), "audio/*")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            android.widget.Toast.makeText(context, context.getString(R.string.toast_no_music_player_found), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}



object FileSearchHelper {

    fun hasFolderAccess(context: Context): Boolean {
        return context.contentResolver.persistedUriPermissions.any { it.isReadPermission }
    }

    fun getFolderDisplayName(context: Context, treeUri: Uri): String {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        try {
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    return cursor.getString(0) ?: docId
                }
            }
        } catch (_: Exception) { }
        return docId.substringAfterLast(':').substringAfterLast('/')
    }

    fun getPersistedFolders(context: Context): List<Pair<Uri, String>> {
        return context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission }
            .map { perm ->
                val uri = perm.uri
                uri to getFolderDisplayName(context, uri)
            }
    }

    fun search(context: Context, query: String, limit: Int = 10): List<AppListItem> {
        if (query.isBlank()) return emptyList()

        val scored = mutableListOf<Pair<AppListItem, Int>>()
        val normalizedQuery = SearchHelper.normalizeString(query)

        for (perm in context.contentResolver.persistedUriPermissions) {
            if (!perm.isReadPermission) continue
            val treeUri = perm.uri
            val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
            try {
                searchTree(context, treeUri, rootDocId, normalizedQuery, scored, maxDepth = 3)
            } catch (_: Exception) { }
        }

        scored.sortByDescending { it.second }
        return scored.take(limit).map { it.first }
    }

    private fun searchTree(
        context: Context,
        treeUri: Uri,
        parentDocId: String,
        normalizedQuery: String,
        scored: MutableList<Pair<AppListItem, Int>>,
        maxDepth: Int
    ) {
        if (maxDepth <= 0) return

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)

        try {
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                ),
                null, null, null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)

                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol) ?: continue
                    val name = cursor.getString(nameCol) ?: continue
                    val mime = cursor.getString(mimeCol) ?: continue

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        searchTree(context, treeUri, docId, normalizedQuery, scored, maxDepth - 1)
                    } else {
                        val score = SearchHelper.scoreStrict(SearchHelper.normalizeString(name), normalizedQuery, 100, name)
                        if (score > 0) {
                            val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                            scored.add(
                                AppListItem(
                                    activityLabel = name,
                                    activityPackage = Constants.INTERNAL_FILES,
                                    activityClass = documentUri.toString(),
                                    user = Process.myUserHandle(),
                                    customLabel = "",
                                    shortcutId = null
                                ) to score
                            )
                        }
                    }
                }
            }
        } catch (_: Exception) { }
    }

    fun launch(context: Context, documentUriString: String) {
        try {
            val uri = Uri.parse(documentUriString)
            val mimeType = getMimeType(context, uri)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            android.widget.Toast.makeText(context, context.getString(R.string.toast_no_app_to_open_file), android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun getMimeType(context: Context, uri: Uri): String {
        context.contentResolver.getType(uri)?.let { return it }
        val name = uri.lastPathSegment ?: return "*/*"
        val ext = name.substringAfterLast('.', "")
        if (ext.isNotEmpty()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase())?.let { return it }
        }
        return "*/*"
    }

    fun removeFolderAccess(context: Context, treeUri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }
    }
}



object SettingsSearchHelper {

    private data class SettingsEntry(
        val keywords: List<String>,
        val normalizedKeywords: List<String>,
        @get:androidx.annotation.StringRes val labelRes: Int,
        val action: String
    )

    /** Build a SettingsEntry with pre-normalized keywords (computed once at init). */
    private fun entry(keywords: List<String>, @androidx.annotation.StringRes labelRes: Int, action: String) = SettingsEntry(
        keywords = keywords,
        normalizedKeywords = keywords.map { SearchHelper.normalizeString(it) },
        labelRes = labelRes,
        action = action
    )

    private val entries = listOf(
        entry(listOf("wifi", "wlan", "wireless", "network", "internet"), R.string.settings_entry_wifi, Settings.ACTION_WIFI_SETTINGS),
        entry(listOf("bluetooth", "bt", "pair"), R.string.settings_entry_bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
        entry(listOf("airplane", "flight", "aeroplane"), R.string.settings_entry_airplane_mode, Settings.ACTION_AIRPLANE_MODE_SETTINGS),
        entry(listOf("data", "mobile", "cellular", "sim", "roaming"), R.string.settings_entry_mobile_data, Settings.ACTION_DATA_ROAMING_SETTINGS),
        entry(listOf("vpn"), R.string.settings_entry_vpn, Settings.ACTION_VPN_SETTINGS),
        entry(listOf("nfc", "tap", "contactless"), R.string.settings_entry_nfc, Settings.ACTION_NFC_SETTINGS),
        entry(listOf("hotspot", "tethering", "portable"), R.string.settings_entry_hotspot_tethering, "android.settings.TETHERING_SETTINGS"),
        entry(listOf("cast", "miracast", "wireless display", "screen cast"), R.string.settings_entry_cast, Settings.ACTION_CAST_SETTINGS),
        entry(listOf("display", "screen", "brightness"), R.string.settings_entry_display, Settings.ACTION_DISPLAY_SETTINGS),
        entry(listOf("dpi", "density", "smallest width", "resolution", "scale"), R.string.settings_entry_display_size_dpi, Settings.ACTION_DISPLAY_SETTINGS),
        entry(listOf("font", "text size", "font size"), R.string.settings_entry_font_size, Settings.ACTION_DISPLAY_SETTINGS),
        entry(listOf("wallpaper", "background", "theme"), R.string.settings_entry_wallpaper, Intent.ACTION_SET_WALLPAPER),
        entry(listOf("dark mode", "dark theme", "night mode", "night light"), R.string.settings_entry_dark_mode, Settings.ACTION_DISPLAY_SETTINGS),
        entry(listOf("rotation", "auto rotate", "orientation"), R.string.settings_entry_auto_rotate, Settings.ACTION_DISPLAY_SETTINGS),
        entry(listOf("sound", "volume", "ring", "audio", "vibrat"), R.string.settings_entry_sound, Settings.ACTION_SOUND_SETTINGS),
        entry(listOf("do not disturb", "dnd", "silent", "quiet"), R.string.settings_entry_do_not_disturb, Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS),
        entry(listOf("battery", "power", "charge", "saver"), R.string.settings_entry_battery, Settings.ACTION_BATTERY_SAVER_SETTINGS),
        entry(listOf("storage", "disk", "space", "free"), R.string.settings_entry_storage, Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
        entry(listOf("location", "gps"), R.string.settings_entry_location, Settings.ACTION_LOCATION_SOURCE_SETTINGS),
        entry(listOf("security", "lock", "password", "pin", "fingerprint", "biometric"), R.string.settings_entry_security, Settings.ACTION_SECURITY_SETTINGS),
        entry(listOf("privacy", "permission"), R.string.settings_entry_privacy, Settings.ACTION_PRIVACY_SETTINGS),
        entry(listOf("accessibility", "a11y", "talkback", "magnif"), R.string.settings_entry_accessibility, Settings.ACTION_ACCESSIBILITY_SETTINGS),
        entry(listOf("language", "locale", "keyboard", "input", "ime"), R.string.settings_entry_language_input, Settings.ACTION_INPUT_METHOD_SETTINGS),
        entry(listOf("date", "time", "clock", "timezone"), R.string.settings_entry_date_time, Settings.ACTION_DATE_SETTINGS),
        entry(listOf("developer", "dev options", "usb debug", "debug", "adb", "oem unlock", "bootloader"), R.string.settings_entry_developer_options, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
        entry(listOf("usb", "otg", "connected devices"), R.string.settings_entry_connected_devices, Settings.ACTION_BLUETOOTH_SETTINGS),
        entry(listOf("apps", "application", "installed", "manage apps"), R.string.settings_entry_apps, Settings.ACTION_APPLICATION_SETTINGS),
        entry(listOf("notification", "alerts", "app notifications"), R.string.settings_entry_app_notifications, "com.android.settings/com.android.settings.Settings\$NotificationAppListActivity"),
        entry(listOf("default app", "default browser", "default launcher"), R.string.settings_entry_default_apps, Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
        entry(listOf("account", "sync", "google", "email"), R.string.settings_entry_accounts, Settings.ACTION_SYNC_SETTINGS),
        entry(listOf("backup", "restore", "reset"), R.string.settings_entry_backup_reset, Settings.ACTION_PRIVACY_SETTINGS),
        entry(listOf("about", "device", "info", "model", "build", "version", "android version"), R.string.settings_entry_about_phone, Settings.ACTION_DEVICE_INFO_SETTINGS),
        entry(listOf("update", "system update", "software"), R.string.settings_entry_system_update, "android.settings.SYSTEM_UPDATE_SETTINGS"),
        entry(listOf("memory", "ram", "memory usage"), R.string.settings_entry_memory_usage, "com.android.settings/com.android.settings.Settings\$AppMemoryUsageActivity"),
        entry(listOf("notification log", "notification history"), R.string.settings_entry_notification_log, "com.android.settings/com.android.settings.Settings\$NotificationStationActivity"),
        entry(listOf("sim lock", "sim pin", "sim card lock"), R.string.settings_entry_sim_lock, "com.android.settings/com.android.settings.Settings\$IccLockSettingsActivity"),
        entry(listOf("battery optimization", "battery exempt", "doze", "whitelist"), R.string.settings_entry_battery_optimization, "com.android.settings/com.android.settings.Settings\$HighPowerApplicationsActivity"),
        entry(listOf("data usage", "data consumption", "bandwidth"), R.string.settings_entry_data_usage, "com.android.settings/com.android.settings.Settings\$DataUsageSummaryActivity"),
        entry(listOf("mobile network", "network operator", "carrier", "apn"), R.string.settings_entry_mobile_network, "com.android.settings/com.android.settings.network.telephony.MobileNetworkActivity"),
        entry(listOf("storage manager", "free up space", "cleanup", "deletion helper"), R.string.settings_entry_storage_manager, "com.android.storagemanager/com.android.storagemanager.deletionhelper.DeletionHelperActivity"),
        entry(listOf("brightness dialog", "brightness slider", "brightness control"), R.string.settings_entry_brightness_dialog, "com.android.systemui/com.android.systemui.settings.brightness.BrightnessDialog"),
        entry(listOf("vision", "vision settings", "low vision", "screen reader"), R.string.settings_entry_vision_settings, "com.android.settings/com.android.settings.accessibility.AccessibilitySettingsForSetupWizardActivity"),
        entry(listOf("settings search", "search settings", "find setting"), R.string.settings_entry_settings_search, "android.settings.APP_SEARCH_SETTINGS"),
        entry(listOf("settings"), R.string.settings_entry_settings, Settings.ACTION_SETTINGS)
    )

    @Volatile
    private var cachedLocale: Locale? = null
    @Volatile
    private var cachedLabels: Array<String>? = null
    @Volatile
    private var cachedNormalizedLabels: Array<String>? = null

    private fun ensureLabelCache(context: Context): Pair<Array<String>, Array<String>> {
        val locale = Locale.getDefault()
        val labels = cachedLabels
        val normalized = cachedNormalizedLabels
        if (labels != null && normalized != null && cachedLocale == locale) {
            return labels to normalized
        }
        val newLabels = Array(entries.size) { context.getString(entries[it].labelRes) }
        val newNormalized = Array(entries.size) { SearchHelper.normalizeString(newLabels[it]) }
        cachedLabels = newLabels
        cachedNormalizedLabels = newNormalized
        cachedLocale = locale
        return newLabels to newNormalized
    }

    fun search(context: Context, query: String, limit: Int = 3): List<AppListItem> {
        if (query.isBlank()) return emptyList()
        val normalizedQuery = SearchHelper.normalizeString(query)
        val (labels, normalizedLabels) = ensureLabelCache(context)
        return entries
            .withIndex()
            .mapNotNull { (index, entry) ->
                val keywordScore = entry.normalizedKeywords.maxOf { normalizedKw ->
                    maxOf(
                        SearchHelper.scoreStrict(normalizedKw, normalizedQuery, 100),
                        SearchHelper.scoreStrict(normalizedQuery, normalizedKw, 100)
                    )
                }
                val labelScore = SearchHelper.scoreStrict(
                    normalizedLabels[index], normalizedQuery, 100
                )
                val best = maxOf(keywordScore, labelScore)
                if (best > 0) Triple(index, entry, best) else null
            }
            .sortedByDescending { it.third }
            .take(limit)
            .map { (index, entry, _) -> createSettingsItem(labels[index], entry.action) }
    }

    private fun createSettingsItem(label: String, action: String): AppListItem {
        return AppListItem(
            activityLabel = label,
            activityPackage = Constants.INTERNAL_SETTINGS,
            activityClass = action,
            user = Process.myUserHandle(),
            customLabel = "",
            shortcutId = action
        )
    }

    fun getAll(context: Context): List<AppListItem> {
        val (labels, _) = ensureLabelCache(context)
        val seen = HashSet<String>()
        val out = mutableListOf<AppListItem>()
        for ((index, entry) in entries.withIndex()) {
            if (!seen.add(entry.action)) continue
            if (!isAvailable(context, entry.action)) continue
            out.add(createSettingsItem(labels[index], entry.action))
        }
        return out
    }

    fun asShortcutItems(context: Context): List<Pair<String, String>> =
        getAll(context).map { "${it.activityPackage}|${it.shortcutId}|${it.user}" to it.label }

    @Suppress("DEPRECATION")
    private fun isAvailable(context: Context, action: String): Boolean {
        return try {
            val intent = if (action.contains("/")) {
                val parts = action.split("/", limit = 2)
                Intent().setComponent(android.content.ComponentName(parts[0], parts[1]))
            } else {
                Intent(action)
            }
            context.packageManager.resolveActivity(intent, 0) != null
        } catch (_: Exception) {
            false
        }
    }

    fun launch(context: Context, action: String) {
        try {
            val intent = if (action.contains("/")) {
                // ComponentName format: "package/activity"
                val parts = action.split("/", limit = 2)
                Intent().apply {
                    component = android.content.ComponentName(parts[0], parts[1])
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } catch (_: Exception) { }
        }
    }
}
