package com.mansi.missedcallreply

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

const val PREFS = "missedcall_prefs"
const val KEY_MESSAGE = "message"
const val DEFAULT_MESSAGE =
    "नमस्ते! मैं अभी थोड़ा बिज़ी हूँ, थोड़ी देर में आपको कॉल करता हूँ। " +
    "अपॉइंटमेंट बुक करना हो तो इस लिंक पर क्लिक करें: https://example.com/book"

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "मिस्ड कॉल ऑटो रिप्लाई"
            textSize = 22f
        }

        val input = EditText(this).apply {
            setText(prefs.getString(KEY_MESSAGE, DEFAULT_MESSAGE))
            minLines = 4
        }

        val saveBtn = Button(this).apply {
            text = "मैसेज सेव करें"
            setOnClickListener {
                prefs.edit().putString(KEY_MESSAGE, input.text.toString()).apply()
                Toast.makeText(this@MainActivity, "सेव हो गया", Toast.LENGTH_SHORT).show()
            }
        }

        val permBtn = Button(this).apply {
            text = "1. कॉल की परमिशन दें"
            setOnClickListener { askPermissions() }
        }

        val accBtn = Button(this).apply {
            text = "2. ऐक्सेसिबिलिटी चालू करें"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val batBtn = Button(this).apply {
            text = "3. बैटरी रोक हटाएँ"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }

        val overlayBtn = Button(this).apply {
            text = "4. दूसरे ऐप्स के ऊपर दिखाने की परमिशन"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        root.addView(title)
        root.addView(input)
        root.addView(saveBtn)
        root.addView(permBtn)
        root.addView(accBtn)
        root.addView(batBtn)
        root.addView(overlayBtn)
        setContentView(root)
    }

    private fun askPermissions() {
        val needed = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG
        )
        if (Build.VERSION.SDK_INT >= 33) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 1)
        } else {
            Toast.makeText(this, "परमिशन पहले से मिली हुई है", Toast.LENGTH_SHORT).show()
        }
    }
}
