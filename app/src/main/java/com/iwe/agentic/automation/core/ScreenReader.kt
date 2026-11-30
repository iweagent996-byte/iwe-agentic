package com.iwe.agentic.automation.core

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.iwe.agentic.automation.model.ElementSelector
import com.iwe.agentic.automation.model.UIElement
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reader untuk membaca state layar saat ini
 */
@Singleton
class ScreenReader @Inject constructor(
    private val elementFinder: UIElementFinder
) {

    /**
     * Baca semua element di layar saat ini
     */
    fun readCurrentScreen(getService: () -> AccessibilityService?): ScreenState {
        val service = getService() ?: return ScreenState.Empty
        val root = service.rootInActiveWindow ?: return ScreenState.Empty

        return try {
            val packageName = root.packageName?.toString() ?: "unknown"
            val className = root.className?.toString() ?: "unknown"
            val elements = collectAllElements(root)

            Timber.d("Screen: $packageName/$className with ${elements.size} elements")

            ScreenState(
                packageName = packageName,
                className = className,
                elements = elements,
                timestamp = System.currentTimeMillis()
            )
        } finally {
            root.recycle()
        }
    }

    /**
     * Cari element by text
     */
    fun findElementByText(
        getService: () -> AccessibilityService?,
        text: String,
        ignoreCase: Boolean = true
    ): UIElement? {
        val service = getService() ?: return null
        val root = service.rootInActiveWindow ?: return null
        return try {
            elementFinder.findElement(root, ElementSelector.ByText(text, ignoreCase))
        } finally {
            root.recycle()
        }
    }

    /**
     * Cari element by ID
     */
    fun findElementById(
        getService: () -> AccessibilityService?,
        id: String
    ): UIElement? {
        val service = getService() ?: return null
        val root = service.rootInActiveWindow ?: return null
        return try {
            elementFinder.findElement(root, ElementSelector.ById(id))
        } finally {
            root.recycle()
        }
    }

    /**
     * Cek apakah screen tertentu sedang aktif
     */
    fun isScreenVisible(
        getService: () -> AccessibilityService?,
        packageName: String
    ): Boolean {
        val service = getService() ?: return false
        val root = service.rootInActiveWindow ?: return false
        return try {
            root.packageName == packageName
        } finally {
            root.recycle()
        }
    }

    /**
     * Dump seluruh tree untuk debugging
     */
    fun dumpTree(
        getService: () -> AccessibilityService?,
        maxDepth: Int = 25
    ): String {
        val service = getService() ?: return "Service not available"
        val root = service.rootInActiveWindow ?: return "No root node"
        return try {
            buildString {
                appendLine("=== Screen Tree Dump ===")
                appendLine("Package: ${root.packageName}")
                appendLine("Class: ${root.className}")
                appendLine()
                dumpNode(root, this, 0, maxDepth)
            }
        } finally {
            root.recycle()
        }
    }

    // ============ PRIVATE METHODS ============

    private fun collectAllElements(
        node: AccessibilityNodeInfo,
        depth: Int = 0
    ): List<UIElement> {
        val elements = mutableListOf<UIElement>()

        val bounds = Rect()
        node.getBoundsInScreen(bounds)

        val element = UIElement(
            text = node.text?.toString(),
            contentDescription = node.contentDescription?.toString(),
            resourceId = node.viewIdResourceName,
            className = node.className?.toString(),
            bounds = bounds,
            isClickable = node.isClickable,
            isEnabled = node.isEnabled,
            isVisible = node.isVisibleToUser,
            isEditable = node.isEditable,
            packageName = node.packageName?.toString(),
            depth = depth
        )

        if (element.isVisible && element.isEnabled) {
            elements.add(element)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            elements.addAll(collectAllElements(child, depth + 1))
            child.recycle()
        }

        return elements
    }

    private fun dumpNode(
        node: AccessibilityNodeInfo,
        sb: StringBuilder,
        depth: Int,
        maxDepth: Int
    ) {
        if (depth > maxDepth) return

        val indent = "  ".repeat(depth)
        val text = node.text?.toString()?.take(30) ?: ""
        // contentDescription dipotong 50 karakter (lebih panjang dari text
        // karena deskripsi tombol Story bisa panjang). Field ini WAJIB ada:
        // langkah 3 InstagramStoryAutomator memakai ByContentDescription.
        val contentDesc = node.contentDescription?.toString()?.take(50) ?: ""
        val id = node.viewIdResourceName?.substringAfterLast('/') ?: ""
        val clazz = node.className?.toString()?.substringAfterLast('.') ?: ""
        // Posisi node di layar — dipakai untuk mengenali tombol yang
        // tidak punya teks/desc/id, mis. tombol ">" biru di editor
        // Story Instagram (kanan bawah). Bounds dalam piksel layar.
        val bounds = Rect()
        node.getBoundsInScreen(bounds)

        sb.appendLine("$indent[$clazz] text='$text' desc='$contentDesc' id='$id' clickable=${node.isClickable} bounds=[${bounds.left},${bounds.top},${bounds.right},${bounds.bottom}]")

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            dumpNode(child, sb, depth + 1, maxDepth)
            child.recycle()
        }
    }
}

/**
 * State dari layar saat ini
 */
data class ScreenState(
    val packageName: String,
    val className: String,
    val elements: List<UIElement>,
    val timestamp: Long
) {
    companion object {
        val Empty = ScreenState("", "", emptyList(), 0)
    }

    val elementCount: Int get() = elements.size

    fun findElementByText(text: String, ignoreCase: Boolean = true): UIElement? {
        return elements.firstOrNull { it.matchesText(text, ignoreCase) }
    }

    fun findElementById(id: String): UIElement? {
        return elements.firstOrNull { it.matchesId(id) }
    }

    fun findElementByClass(clazz: String): UIElement? {
        return elements.firstOrNull { it.matchesClass(clazz) }
    }
}