package com.github.gezimos.inkos.helper.icon

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.core.content.res.ResourcesCompat
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

object IconPackUtility {

    private const val TAG = "IconPackUtility"

    private val themedPacks = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    private const val LAWNICONS_PACKAGE = "app.lawnchair.lawnicons"
    private const val LAWNICONS_PLAY_PACKAGE = "app.lawnchair.lawnicons.play"

    fun isLawnicons(packPackage: String): Boolean = packPackage.startsWith(LAWNICONS_PACKAGE)

    fun openLawniconsOnPlay(context: Context) {
        val market = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=$LAWNICONS_PLAY_PACKAGE"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(market)
        } catch (_: Exception) {
            openUrl(context, "https://play.google.com/store/apps/details?id=$LAWNICONS_PLAY_PACKAGE")
        }
    }

    fun openLawniconsOnGithub(context: Context) {
        openUrl(context, "https://github.com/LawnchairLauncher/lawnicons/releases/latest")
    }

    private fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    @Volatile
    var themedPackActive = false
        private set

    fun isThemedPack(context: Context, packPackage: String): Boolean {
        if (packPackage.isBlank()) return false
        return themedPacks.getOrPut(packPackage) {
            try {
                val pm = context.packageManager
                val lawnchair = Intent("app.lawnchair.icons.THEMED_ICON").setPackage(packPackage)
                val m3 = Intent("org.adw.launcher.THEMES")
                    .addCategory("org.icontheme.CHANGES_WITH_DARK_MODE")
                    .setPackage(packPackage)
                pm.queryIntentActivities(lawnchair, PackageManager.MATCH_ALL).isNotEmpty() ||
                    pm.queryIntentActivities(m3, PackageManager.MATCH_ALL).isNotEmpty()
            } catch (_: Exception) {
                false
            }
        }
    }

    fun refreshThemedPackActive(context: Context, iconSourceMode: Int, packPackage: String) {
        themedPackActive = iconSourceMode == 3 && isThemedPack(context, packPackage)
    }

    private val packDrawableLists = java.util.concurrent.ConcurrentHashMap<String, List<String>>()

    fun getPackDrawable(context: Context, packPackage: String, drawableName: String): Drawable? = try {
        val res = context.packageManager.getResourcesForApplication(packPackage)
        val id = res.getIdentifier(drawableName, "drawable", packPackage)
        if (id != 0) ResourcesCompat.getDrawable(res, id, null) else null
    } catch (_: Exception) {
        null
    }

    fun listPackDrawables(context: Context, packPackage: String): List<String> =
        packDrawableLists.getOrPut(packPackage) {
            readDrawableNames(context, packPackage, "drawable")
                .ifEmpty { readDrawableNames(context, packPackage, "appfilter") }
        }

    private fun readDrawableNames(context: Context, packPackage: String, xmlName: String): List<String> {
        val names = LinkedHashSet<String>()
        try {
            val res = context.packageManager.getResourcesForApplication(packPackage)
            val id = res.getIdentifier(xmlName, "xml", packPackage)
            val parser: XmlPullParser = if (id != 0) {
                res.getXml(id)
            } else {
                XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(res.assets.open("$xmlName.xml"), "UTF-8")
                }
            }
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "item") {
                    parser.getAttributeValue(null, "drawable")?.takeIf { it.isNotBlank() }?.let { names.add(it) }
                }
            }
        } catch (_: Exception) {
        }
        return names.toList()
    }

    fun getIconFromPack(
        context: Context,
        iconPackPackage: String,
        appPackage: String
    ): Drawable? {
        if (iconPackPackage.isBlank() || appPackage.isBlank()) return null

        return try {
            val drawableName = appFilterFor(context, iconPackPackage)[appPackage] ?: return null
            val packResources = context.packageManager
                .getResourcesForApplication(iconPackPackage)

            val resId = packResources.getIdentifier(drawableName, "drawable", iconPackPackage)
            if (resId != 0) {
                ResourcesCompat.getDrawable(packResources, resId, null)
            } else {
                Log.w(TAG, "Icon pack drawable '$drawableName' not found in $iconPackPackage")
                null
            }
        } catch (e: PackageManager.NameNotFoundException) {
            Log.w(TAG, "Icon pack not found: $iconPackPackage", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error loading icon from pack $iconPackPackage for $appPackage", e)
            null
        }
    }

    @Volatile
    private var appFilter: Pair<String, Map<String, String>>? = null
    private val appFilterLock = Any()

    fun forgetPack(packPackage: String) {
        if (appFilter?.first == packPackage) appFilter = null
    }

    private fun appFilterFor(context: Context, iconPackPackage: String): Map<String, String> {
        appFilter?.let { if (it.first == iconPackPackage) return it.second }
        synchronized(appFilterLock) {
            appFilter?.let { if (it.first == iconPackPackage) return it.second }
            val map = HashMap<String, String>()
            val complete = try {
                val packResources = context.packageManager
                    .getResourcesForApplication(iconPackPackage)
                val resId = packResources.getIdentifier("appfilter", "xml", iconPackPackage)
                if (resId != 0) {
                    readAppFilter(packResources.getXml(resId), map)
                } else {
                    packResources.assets.open("appfilter.xml").use { inputStream ->
                        val parser = XmlPullParserFactory.newInstance().newPullParser()
                        parser.setInput(inputStream, "UTF-8")
                        readAppFilter(parser, map)
                    }
                }
                true
            } catch (e: Exception) {
                Log.w(TAG, "Could not parse appfilter.xml from $iconPackPackage", e)
                false
            }
            if (complete) appFilter = iconPackPackage to map
            return map
        }
    }

    private fun readAppFilter(parser: XmlPullParser, into: MutableMap<String, String>) {
        val prefix = "ComponentInfo{"
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component") ?: ""
                val drawable = parser.getAttributeValue(null, "drawable") ?: ""
                if (drawable.isNotEmpty() && component.startsWith(prefix)) {
                    val slash = component.indexOf('/', prefix.length)
                    if (slash > prefix.length) {
                        val pkg = component.substring(prefix.length, slash)
                        if (pkg !in into) into[pkg] = drawable
                    }
                }
            }
            eventType = parser.next()
        }
    }

    fun getInstalledIconPacks(context: Context): List<Pair<String, String>> {
        val pm = context.packageManager
        val packs = mutableMapOf<String, String>()

        val themeIntents = listOf(
            Intent("org.adw.launcher.THEMES"),
            Intent("com.gau.go.launcherex.theme"),
            Intent("com.novalauncher.THEME"),
            Intent("com.teslacoilsw.launcher.THEME"),
            Intent("com.fede.launcher.THEME_ICONPACK"),
            Intent("com.anddoes.launcher.THEME"),
            Intent("com.dlto.atom.launcher.THEME")
        )

        for (intent in themeIntents) {
            try {
                val activities = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                for (resolveInfo in activities) {
                    val pkg = resolveInfo.activityInfo.packageName
                    if (pkg !in packs) {
                        val label = resolveInfo.loadLabel(pm).toString()
                        packs[pkg] = label
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error querying icon packs for ${intent.action}", e)
            }
        }

        return packs.map { (pkg, label) -> Pair(pkg, label) }
            .sortedBy { it.second.lowercase() }
    }
}
