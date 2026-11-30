package com.iwe.agentic.automation.model

import android.graphics.Rect

/**
 * Representasi action yang akan dilakukan automation engine
 */
sealed class AutomationAction {
    data class Click(
        val selector: ElementSelector,
        val timeout: Long = 5000
    ) : AutomationAction()

    data class ClickAt(
        val x: Int,
        val y: Int
    ) : AutomationAction()

    data class LongClick(
        val selector: ElementSelector,
        val duration: Long = 1000,
        val timeout: Long = 5000
    ) : AutomationAction()

    data class TypeText(
        val selector: ElementSelector,
        val text: String,
        val clearFirst: Boolean = true,
        val timeout: Long = 5000
    ) : AutomationAction()

    data class Swipe(
        val startX: Int,
        val startY: Int,
        val endX: Int,
        val endY: Int,
        val duration: Long = 500
    ) : AutomationAction()

    data class Scroll(
        val direction: ScrollDirection,
        val distance: Int = 500,
        val duration: Long = 500
    ) : AutomationAction()

    data class WaitForElement(
        val selector: ElementSelector,
        val timeout: Long = 10000
    ) : AutomationAction()

    data class WaitForScreen(
        val packageName: String,
        val timeout: Long = 10000
    ) : AutomationAction()

    data class OpenApp(
        val packageName: String
    ) : AutomationAction()

    data object PressBack : AutomationAction()

    data object PressHome : AutomationAction()

    data object PressRecent : AutomationAction()

    data class Wait(
        val duration: Long
    ) : AutomationAction()

    data class Gesture(
        val path: List<Pair<Int, Int>>,
        val duration: Long = 1000
    ) : AutomationAction()
}

/**
 * Selector untuk mencari UI element
 */
sealed class ElementSelector {
    data class ByText(val text: String, val ignoreCase: Boolean = true) : ElementSelector()
    data class ById(val id: String) : ElementSelector()
    data class ByClass(val className: String) : ElementSelector()
    data class ByContentDescription(val desc: String, val ignoreCase: Boolean = true) : ElementSelector()
    data class ByBounds(val rect: Rect) : ElementSelector()

    data class And(val selectors: List<ElementSelector>) : ElementSelector()
    data class Or(val selectors: List<ElementSelector>) : ElementSelector()
}

enum class ScrollDirection {
    UP, DOWN, LEFT, RIGHT
}