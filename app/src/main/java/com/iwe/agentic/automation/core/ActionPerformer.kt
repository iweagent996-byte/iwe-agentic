package com.iwe.agentic.automation.core

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import com.iwe.agentic.automation.model.AutomationAction
import com.iwe.agentic.automation.model.AutomationResult
import com.iwe.agentic.automation.model.ElementSelector
import com.iwe.agentic.automation.model.ScrollDirection
import com.iwe.agentic.automation.model.UIElement
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Executor untuk automation actions
 *
 * Class ini bertanggung jawab untuk mengeksekusi semua jenis action
 * seperti click, type, scroll, swipe, gesture, dan system actions.
 */
@Singleton
class ActionPerformer @Inject constructor(
    private val elementFinder: UIElementFinder
) {

    /**
     * Execute automation action
     *
     * @param getService Lambda untuk mendapatkan instance AccessibilityService
     * @param action Action yang akan dieksekusi
     * @return AutomationResult dengan status sukses/gagal
     */
    suspend fun execute(
        getService: () -> AccessibilityService?,
        action: AutomationAction
    ): AutomationResult<Unit> {
        return try {
            when (action) {
                is AutomationAction.Click -> performClick(getService, action.selector, action.timeout)
                is AutomationAction.ClickAt -> performClickAt(getService, action.x, action.y)
                is AutomationAction.LongClick -> performLongClick(getService, action.selector, action.duration, action.timeout)
                is AutomationAction.TypeText -> performTypeText(getService, action.selector, action.text, action.clearFirst, action.timeout)
                is AutomationAction.Swipe -> performSwipe(getService, action.startX, action.startY, action.endX, action.endY, action.duration)
                is AutomationAction.Scroll -> performScroll(getService, action.direction, action.distance, action.duration)
                is AutomationAction.WaitForElement -> waitForElement(getService, action.selector, action.timeout)
                is AutomationAction.WaitForScreen -> waitForScreen(getService, action.packageName, action.timeout)
                is AutomationAction.OpenApp -> openApp(getService, action.packageName)
                is AutomationAction.PressBack -> pressBack(getService)
                is AutomationAction.PressHome -> pressHome(getService)
                is AutomationAction.PressRecent -> pressRecent(getService)
                is AutomationAction.Wait -> performWait(action.duration)
                is AutomationAction.Gesture -> performGesture(getService, action.path, action.duration)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error executing action: $action")
            AutomationResult.error("Failed to execute action: ${e.message}", e)
        }
    }

    // ============ CLICK ACTIONS ============

    private suspend fun performClick(
        getService: () -> AccessibilityService?,
        selector: ElementSelector,
        timeout: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        val element = elementFinder.waitForElement(getService, selector, timeout)
            ?: return AutomationResult.timeout("Element not found: $selector")

        return clickElement(service, element)
    }

    private suspend fun performClickAt(
        getService: () -> AccessibilityService?,
        x: Int,
        y: Int
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")
        return performGestureAt(service, x.toFloat(), y.toFloat(), 100)
    }

    private suspend fun performLongClick(
        getService: () -> AccessibilityService?,
        selector: ElementSelector,
        duration: Long,
        timeout: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        val element = elementFinder.waitForElement(getService, selector, timeout)
            ?: return AutomationResult.timeout("Element not found: $selector")

        return longClickElement(service, element, duration)
    }

    // ============ TEXT ACTIONS ============

    private suspend fun performTypeText(
        getService: () -> AccessibilityService?,
        selector: ElementSelector,
        text: String,
        clearFirst: Boolean,
        timeout: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        val element = elementFinder.waitForElement(getService, selector, timeout)
            ?: return AutomationResult.timeout("Element not found: $selector")

        // Click element first to focus
        clickElement(service, element)
        delay(300)

        // Get fresh node
        val root = service.rootInActiveWindow ?: return AutomationResult.error("Cannot get root node")
        val freshElement = elementFinder.findElement(root, selector)
            ?: return AutomationResult.error("Element lost after click")

        val node = findNodeByElement(root, freshElement)
            ?: return AutomationResult.error("Cannot find node for element")

        try {
            if (clearFirst) {
                // Clear existing text
                val args = Bundle()
                args.putInt(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT,
                    AccessibilityNodeInfo.MOVEMENT_GRANULARITY_PAGE
                )
                node.performAction(AccessibilityNodeInfo.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY, args)
                delay(100)
                node.performAction(AccessibilityNodeInfo.ACTION_CUT)
                delay(100)
            }

            // Set text
            val args = Bundle()
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            val result = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

            return if (result) {
                AutomationResult.success(Unit, "Text typed successfully")
            } else {
                AutomationResult.error("Failed to set text")
            }
        } finally {
            root.recycle()
        }
    }

    // ============ GESTURE ACTIONS ============

    private suspend fun performSwipe(
        getService: () -> AccessibilityService?,
        startX: Int,
        startY: Int,
        endX: Int,
        endY: Int,
        duration: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        val path = Path().apply {
            moveTo(startX.toFloat(), startY.toFloat())
            lineTo(endX.toFloat(), endY.toFloat())
        }

        return performGesturePath(service, path, duration)
    }

    private suspend fun performScroll(
        getService: () -> AccessibilityService?,
        direction: ScrollDirection,
        distance: Int,
        duration: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        val displayMetrics = service.resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels

        val centerX = screenWidth / 2
        val centerY = screenHeight / 2

        val startX: Int
        val startY: Int
        val endX: Int
        val endY: Int

        when (direction) {
            ScrollDirection.UP -> {
                startX = centerX
                startY = centerY + distance / 2
                endX = centerX
                endY = centerY - distance / 2
            }
            ScrollDirection.DOWN -> {
                startX = centerX
                startY = centerY - distance / 2
                endX = centerX
                endY = centerY + distance / 2
            }
            ScrollDirection.LEFT -> {
                startX = centerX + distance / 2
                startY = centerY
                endX = centerX - distance / 2
                endY = centerY
            }
            ScrollDirection.RIGHT -> {
                startX = centerX - distance / 2
                startY = centerY
                endX = centerX + distance / 2
                endY = centerY
            }
        }

        return performSwipe(getService, startX, startY, endX, endY, duration)
    }

    private suspend fun performGesture(
        getService: () -> AccessibilityService?,
        path: List<Pair<Int, Int>>,
        duration: Long
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        if (path.isEmpty()) return AutomationResult.error("Gesture path is empty")

        val gesturePath = Path().apply {
            moveTo(path[0].first.toFloat(), path[0].second.toFloat())
            for (i in 1 until path.size) {
                lineTo(path[i].first.toFloat(), path[i].second.toFloat())
            }
        }

        return performGesturePath(service, gesturePath, duration)
    }

    // ============ WAIT ACTIONS ============

    private suspend fun waitForElement(
        getService: () -> AccessibilityService?,
        selector: ElementSelector,
        timeout: Long
    ): AutomationResult<Unit> {
        val element = elementFinder.waitForElement(getService, selector, timeout)
            ?: return AutomationResult.timeout("Element not found: $selector")

        return AutomationResult.success(Unit, "Element found: ${element.displayText}")
    }

    private suspend fun waitForScreen(
        getService: () -> AccessibilityService?,
        packageName: String,
        timeout: Long
    ): AutomationResult<Unit> {
        val startTime = System.currentTimeMillis()

        while (System.currentTimeMillis() - startTime < timeout) {
            val service = getService()
            val root = service?.rootInActiveWindow

            if (root != null && root.packageName == packageName) {
                root.recycle()
                return AutomationResult.success(Unit, "Screen found: $packageName")
            }

            root?.recycle()
            delay(300)
        }

        return AutomationResult.timeout("Screen not found: $packageName")
    }

    private suspend fun performWait(duration: Long): AutomationResult<Unit> {
        delay(duration)
        return AutomationResult.success(Unit, "Waited for $duration ms")
    }

    // ============ SYSTEM ACTIONS ============

    private suspend fun openApp(
        getService: () -> AccessibilityService?,
        packageName: String
    ): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        return try {
            val intent = service.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                service.startActivity(intent)
                delay(1000)
                AutomationResult.success(Unit, "App opened: $packageName")
            } else {
                AutomationResult.error("App not found: $packageName")
            }
        } catch (e: Exception) {
            AutomationResult.error("Failed to open app: ${e.message}", e)
        }
    }

    private suspend fun pressBack(getService: () -> AccessibilityService?): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        return try {
            service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            delay(300)
            AutomationResult.success(Unit, "Back pressed")
        } catch (e: Exception) {
            AutomationResult.error("Failed to press back: ${e.message}", e)
        }
    }

    private suspend fun pressHome(getService: () -> AccessibilityService?): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        return try {
            service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            delay(300)
            AutomationResult.success(Unit, "Home pressed")
        } catch (e: Exception) {
            AutomationResult.error("Failed to press home: ${e.message}", e)
        }
    }

    private suspend fun pressRecent(getService: () -> AccessibilityService?): AutomationResult<Unit> {
        val service = getService() ?: return AutomationResult.error("Accessibility service not available")

        return try {
            service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
            delay(300)
            AutomationResult.success(Unit, "Recent pressed")
        } catch (e: Exception) {
            AutomationResult.error("Failed to press recent: ${e.message}", e)
        }
    }

    // ============ HELPER METHODS ============

    private suspend fun clickElement(
        service: AccessibilityService,
        element: UIElement
    ): AutomationResult<Unit> {
        val bounds = element.bounds ?: return AutomationResult.error("Element has no bounds")

        // Try direct click first
        val root = service.rootInActiveWindow
        if (root != null) {
            val node = findNodeByElement(root, element)
            if (node != null && node.isClickable) {
                val result = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                root.recycle()
                if (result) {
                    delay(300)
                    return AutomationResult.success(Unit, "Clicked: ${element.displayText}")
                }
            }
            root.recycle()
        }

        // Fallback to gesture click
        return performGestureAt(service, bounds.centerX().toFloat(), bounds.centerY().toFloat(), 100)
    }

    private suspend fun longClickElement(
        service: AccessibilityService,
        element: UIElement,
        duration: Long
    ): AutomationResult<Unit> {
        val bounds = element.bounds ?: return AutomationResult.error("Element has no bounds")

        val path = Path().apply {
            moveTo(bounds.centerX().toFloat(), bounds.centerY().toFloat())
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()

        return executeGesture(service, gesture, "Long clicked: ${element.displayText}")
    }

    private suspend fun performGestureAt(
        service: AccessibilityService,
        x: Float,
        y: Float,
        duration: Long
    ): AutomationResult<Unit> {
        val path = Path().apply {
            moveTo(x, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()

        return executeGesture(service, gesture, "Clicked at ($x, $y)")
    }

    private suspend fun performGesturePath(
        service: AccessibilityService,
        path: Path,
        duration: Long
    ): AutomationResult<Unit> {
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()

        return executeGesture(service, gesture, "Gesture performed")
    }

    private suspend fun executeGesture(
        service: AccessibilityService,
        gesture: GestureDescription,
        successMessage: String
    ): AutomationResult<Unit> {
        return try {
            val result = service.dispatchGesture(
                gesture,
                object : AccessibilityService.GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        Timber.d("Gesture completed")
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        Timber.w("Gesture cancelled")
                    }
                },
                null
            )

            delay(gesture.getStroke(0).duration + 100)

            if (result) {
                AutomationResult.success(Unit, successMessage)
            } else {
                AutomationResult.error("Failed to dispatch gesture")
            }
        } catch (e: Exception) {
            AutomationResult.error("Gesture failed: ${e.message}", e)
        }
    }

    private fun findNodeByElement(
        root: AccessibilityNodeInfo,
        element: UIElement
    ): AccessibilityNodeInfo? {
        val nodeBounds = Rect()
        root.getBoundsInScreen(nodeBounds)

        if (element.bounds != null && nodeBounds == element.bounds) {
            return root
        }

        for (i in 0 until root.childCount) {
            val child = root.getChild(i) ?: continue
            val found = findNodeByElement(child, element)
            if (found != null) return found
        }

        return null
    }
}