package io.github.peternaf.xfollowingtab

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.abs

private const val TAG = "XFollowingTab"
private const val X_PACKAGE = "com.twitter.android"

// Tab labels as shown by the X app. Change these if X isn't in English.
private const val FOR_YOU = "For you"
private const val FOLLOWING = "Following"

// Treat X as newly opened after this long without any events from it.
private const val NEW_SESSION_MS = 15 * 60 * 1000L
private const val MAX_PARENTS = 4

/**
 * Selects "Following" once per X home window, so "For you" can still be picked manually.
 * Window IDs aren't affected by the keyboard, notification shade or other X screens.
 */
class FollowingTabService : AccessibilityService() {
    private var handledWindowId: Int? = null
    private var lastEventAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName?.toString() != X_PACKAGE) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastEventAt > NEW_SESSION_MS) handledWindowId = null
        lastEventAt = now

        // The active window may already belong to another app: check before reading further.
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != X_PACKAGE) return
        if (root.windowId == handledWindowId) return

        val (forYou, following) = findTabs(root) ?: return
        if (isSelected(following, forYou) || click(following, forYou)) {
            handledWindowId = root.windowId
        }
    }

    override fun onInterrupt() = Unit

    /** Finds the two labels side by side, in order, in the top third of the window. */
    private fun findTabs(
        root: AccessibilityNodeInfo
    ): Pair<AccessibilityNodeInfo, AccessibilityNodeInfo>? {
        val forYou = mutableListOf<AccessibilityNodeInfo>()
        val following = mutableListOf<AccessibilityNodeInfo>()

        // Walk the tree: findAccessibilityNodeInfosByText() can miss Jetpack Compose nodes.
        fun visit(node: AccessibilityNodeInfo) {
            if (!node.isVisibleToUser) return
            if (node.hasLabel(FOR_YOU)) forYou += node
            if (node.hasLabel(FOLLOWING)) following += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::visit)
        }
        visit(root)

        val window = root.bounds()
        val maxY = window.top + window.height() / 3
        for (left in forYou) for (right in following) {
            val a = left.bounds()
            val b = right.bounds()
            val sameRow = abs(a.centerY() - b.centerY()) < minOf(a.height(), b.height()) / 2
            if (sameRow && a.right <= b.left && b.bottom <= maxY) return left to right
        }
        return null
    }

    private fun isSelected(tab: AccessibilityNodeInfo, otherTab: AccessibilityNodeInfo) =
        tabNodes(tab, otherTab).any { it.isSelected || it.isChecked }

    private fun click(tab: AccessibilityNodeInfo, otherTab: AccessibilityNodeInfo): Boolean {
        val target = tabNodes(tab, otherTab).firstOrNull { it.isClickable }
        val clicked = target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        Log.d(TAG, "Found tabs; clickable=${target != null}, clicked=$clicked")
        return clicked
    }

    /** The label and its parents, stopping before any container that also holds the other tab. */
    private fun tabNodes(tab: AccessibilityNodeInfo, otherTab: AccessibilityNodeInfo) =
        generateSequence(tab) { it.parent }
            .take(MAX_PARENTS + 1)
            .takeWhile { !Rect.intersects(it.bounds(), otherTab.bounds()) }

    private fun AccessibilityNodeInfo.hasLabel(label: String) =
        text?.toString()?.trim().equals(label, ignoreCase = true) ||
            contentDescription?.toString()?.trim().equals(label, ignoreCase = true)

    private fun AccessibilityNodeInfo.bounds() = Rect().also(::getBoundsInScreen)
}
