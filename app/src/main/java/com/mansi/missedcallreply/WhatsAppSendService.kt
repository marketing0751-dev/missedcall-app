package com.mansi.missedcallreply

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class WhatsAppSendService : AccessibilityService() {

    companion object {
        @Volatile
        private var pendingSince = 0L

        fun sendTo(context: Context, rawNumber: String) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val msg = prefs.getString(KEY_MESSAGE, DEFAULT_MESSAGE) ?: DEFAULT_MESSAGE

            var digits = rawNumber.filter { it.isDigit() }
            if (digits.length == 10) {
                digits = "91$digits"
            } else if (digits.length == 11 && digits.startsWith("0")) {
                digits = "91" + digits.substring(1)
            }
            if (digits.isEmpty()) return

            val uri = Uri.parse("https://wa.me/$digits?text=" + Uri.encode(msg))
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            pendingSince = System.currentTimeMillis()
            context.startActivity(intent)
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (pendingSince == 0L) return
        if (System.currentTimeMillis() - pendingSince > 20000) {
            pendingSince = 0L
            return
        }

        val root = rootInActiveWindow ?: return
        val node = findSendButton(root) ?: return

        if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            pendingSince = 0L
            handler.postDelayed({
                performGlobalAction(GLOBAL_ACTION_BACK)
                performGlobalAction(GLOBAL_ACTION_BACK)
            }, 1500)
        }
    }

    private fun findSendButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val ids = listOf("com.whatsapp:id/send", "com.whatsapp.w4b:id/send")
        for (id in ids) {
            val list = root.findAccessibilityNodeInfosByViewId(id)
            if (list.isNotEmpty()) return list[0]
        }
        val words = listOf("Send", "भेजें")
        for (w in words) {
            val list = root.findAccessibilityNodeInfosByText(w)
            for (n in list) {
                if (n.isClickable) return n
            }
        }
        return null
    }

    override fun onInterrupt() {}
}
