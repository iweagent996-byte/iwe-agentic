package com.iwe.agentic.automation.core

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.iwe.agentic.automation.model.ElementSelector
import com.iwe.agentic.automation.model.UIElement
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Finder untuk mencari UI element di accessibility tree
 */
@Singleton
class UIElementFinder @Inject constructor() {

    /**
     * Cari element berdasarkan selector
     */
    fun findElement(
        root: AccessibilityNodeInfo?,
        selector: ElementSelector
    ): UIElement? {
        if (root == null) return null

        return when (selector) {
            is ElementSelector.ByText -> findByText(root, selector.text, selector.ignoreCase)
            is ElementSelector.ById -> findById(root, selector.id)
            is ElementSelector.ByClass -> findByClass(root, selector.className)
            is ElementSelector.ByContentDescription -> findByContentDescription(
                root,
                selector.desc,
                selector.ignoreCase
            )
            is ElementSelector.ByBounds -> findByBounds(root, selector.rect)
            is ElementSelector.And -> findWithAnd(root, selector.selectors)
            is ElementSelector.Or -> findWithOr(root, selector.selectors)
        }
    }

    /**
     * Cari semua element yang match selector
     */
    fun findAllElements(
        root: AccessibilityNodeInfo?,
        selector: ElementSelector
    ): List<UIElement> {
        if (root == null) return emptyList()

        val results = mutableListOf<UIElement>()
        findAllElementsRecursive(root, selector, results, 0)
        return results
    }

    /**
     * Tunggu sampai element muncul
     */
    suspend fun waitForElement(
        getService: () -> AccessibilityService?,
        selector: ElementSelector,
        timeout: Long = 10000,
        interval: Long = 300
    ): UIElement? {
        val startTime = System.currentTimeMillis()

        while (System.currentTimeMillis() - startTime < timeout) {
            val service = getService() ?: return null
            val root = service.rootInActiveWindow

            val element = findElement(root, selector)
            if (element != null && element.isVisible && element.isEnabled) {
                return element
            }

            root?.recycle()
            delay(interval)
        }

        return null
    }

    // ============ PRIVATE METHODS ============

    private fun findByText(
        node: AccessibilityNodeInfo,
        text: String,
        ignoreCase: Boolean
    ): UIElement? {
        val nodeText = node.text?.toString()
        val contentDesc = node.contentDescription?.toString()

        val matches = (nodeText?.contains(text, ignoreCase) == true) ||
                (contentDesc?.contains(text, ignoreCase) == true)

        if (matches) {
            return nodeToElement(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findByText(child, text, ignoreCase)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findById(node: AccessibilityNodeInfo, id: String): UIElement? {
        val nodeId = node.viewIdResourceName

        if (nodeId != null && (nodeId.endsWith(id) || nodeId == id)) {
            return nodeToElement(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findById(child, id)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findByClass(node: AccessibilityNodeInfo, className: String): UIElement? {
        val nodeClass = node.className?.toString()

        if (nodeClass != null && (nodeClass == className || nodeClass.endsWith(className))) {
            return nodeToElement(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findByClass(child, className)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findByContentDescription(
        node: AccessibilityNodeInfo,
        desc: String,
        ignoreCase: Boolean
    ): UIElement? {
        val nodeDesc = node.contentDescription?.toString()

        if (nodeDesc?.contains(desc, ignoreCase) == true) {
            return nodeToElement(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findByContentDescription(child, desc, ignoreCase)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findByBounds(node: AccessibilityNodeInfo, rect: Rect): UIElement? {
        val nodeBounds = Rect()
        node.getBoundsInScreen(nodeBounds)

        if (rect.contains(nodeBounds) || nodeBounds.contains(rect)) {
            return nodeToElement(node)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findByBounds(child, rect)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findWithAnd(
        node: AccessibilityNodeInfo,
        selectors: List<ElementSelector>
    ): UIElement? {
        val element = nodeToElement(node)

        val allMatch = selectors.all { selector ->
            when (selector) {
                is ElementSelector.ByText -> element.matchesText(selector.text, selector.ignoreCase)
                is ElementSelector.ById -> element.matchesId(selector.id)
                is ElementSelector.ByClass -> element.matchesClass(selector.className)
                is ElementSelector.ByContentDescription ->
                    element.contentDescription?.contains(selector.desc, selector.ignoreCase) == true
                else -> false
            }
        }

        if (allMatch) return element

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findWithAnd(child, selectors)
            if (found != null) {
                child.recycle()
                return found
            }
            child.recycle()
        }

        return null
    }

    private fun findWithOr(
        node: AccessibilityNodeInfo,
        selectors: List<ElementSelector>
    ): UIElement? {
        for (selector in selectors) {
            val found = findElement(node, selector)
            if (found != null) return found
        }
        return null
    }

    private fun findAllElementsRecursive(
        node: AccessibilityNodeInfo,
        selector: ElementSelector,
        results: MutableList<UIElement>,
        depth: Int
    ) {
        val element = nodeToElement(node, depth)

        val matches = when (selector) {
            is ElementSelector.ByText -> element.matchesText(selector.text, selector.ignoreCase)
            is ElementSelector.ById -> element.matchesId(selector.id)
            is ElementSelector.ByClass -> element.matchesClass(selector.className)
            is ElementSelector.ByContentDescription ->
                element.contentDescription?.contains(selector.desc, selector.ignoreCase) == true
            else -> false
        }

        if (matches && element.isVisible && element.isEnabled) {
            results.add(element)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findAllElementsRecursive(child, selector, results, depth + 1)
            child.recycle()
        }
    }

    private fun nodeToElement(node: AccessibilityNodeInfo, depth: Int = 0): UIElement {
        val bounds = Rect()
        node.getBoundsInScreen(bounds)

        return UIElement(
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
    }
}