package com.passgen.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import kotlin.system.exitProcess
import android.provider.MediaStore
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private companion object {
        const val REQ_WRITE_STORAGE = 101
    }

    private lateinit var countInput: EditText
    private lateinit var lengthInput: EditText
    private lateinit var statusText: TextView
    private lateinit var outputSection: LinearLayout
    private lateinit var outputTitle: TextView
    private lateinit var passwordsContainer: LinearLayout
    private lateinit var fileNameInput: EditText
    private lateinit var saveStatusText: TextView

    private var currentPasswords: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0D1117"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(24))
        }

        // Banner Header
        val bannerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = makeBox("#161B22", "#C678DD")
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(this).apply {
            text = APP_NAME
            setTextColor(Color.parseColor("#E06C75"))
            textSize = 20f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val authorView = TextView(this).apply {
            text = "Author : $AUTHOR_NAME"
            setTextColor(Color.parseColor("#C678DD"))
            textSize = 13f
            typeface = Typeface.MONOSPACE
        }

        titleCol.addView(titleView)
        titleCol.addView(authorView)

        val helpBtn = makeSmallButton("? Help", "#2A2416", "#E5C07B") {
            showHelpDialog()
        }
        val licenseBtn = makeSmallButton("MIT", "#1A222D", "#56B6C2") {
            showLicenseDialog()
        }
        val exitBtn = makeSmallButton("Exit", "#2C1618", "#E06C75") {
            finishAndRemoveTask()
            Handler(Looper.getMainLooper()).postDelayed({
                android.os.Process.killProcess(android.os.Process.myPid())
                exitProcess(0)
            }, 150)
        }

        topRow.addView(titleCol)
        topRow.addView(helpBtn)
        topRow.addView(spaceX(6))
        topRow.addView(licenseBtn)
        topRow.addView(spaceX(6))
        topRow.addView(exitBtn)
        bannerCard.addView(topRow)

        // Input Card
        val inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = makeBox("#161B22", "#30363D")
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val countLabel = makeLabel("How many passwords? (1 - $MAX_COUNT)", "#56B6C2")
        countInput = makeInput("e.g. 10 (max $MAX_COUNT)", InputType.TYPE_CLASS_NUMBER)

        val lengthLabel = makeLabel("Password length ($MIN_LENGTH - $MAX_LENGTH)", "#56B6C2")
        lengthInput = makeInput("e.g. 16 (max $MAX_LENGTH)", InputType.TYPE_CLASS_NUMBER)

        val generateBtn = Button(this).apply {
            text = "Generate Passwords"
            setTextColor(Color.parseColor("#0D1117"))
            textSize = 15f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            background = makeBox("#56B6C2", "#56B6C2", 8)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { handleGenerate() }
        }

        statusText = TextView(this).apply {
            textSize = 13f
            typeface = Typeface.MONOSPACE
            visibility = View.GONE
            setPadding(0, dp(10), 0, 0)
        }

        inputCard.addView(countLabel)
        inputCard.addView(countInput)
        inputCard.addView(spaceY(10))
        inputCard.addView(lengthLabel)
        inputCard.addView(lengthInput)
        inputCard.addView(spaceY(14))
        inputCard.addView(generateBtn)
        inputCard.addView(statusText)

        // Output + Save Section
        outputSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = makeBox("#161B22", "#30363D")
            setPadding(dp(14), dp(14), dp(14), dp(14))
            visibility = View.GONE
        }

        outputTitle = TextView(this).apply {
            text = "Generated Passwords"
            setTextColor(Color.parseColor("#98C379"))
            textSize = 15f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        }

        passwordsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val fileLabel = makeLabel("File prefix (saved directly in Documents/ with date & time)", "#56B6C2")
        fileNameInput = makeInput("passwords", InputType.TYPE_CLASS_TEXT).apply {
            setText("passwords")
        }

        val saveBtn = Button(this).apply {
            text = "Save to Documents/"
            setTextColor(Color.parseColor("#0D1117"))
            textSize = 14f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            background = makeBox("#98C379", "#98C379", 8)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { handleSaveClick() }
        }

        saveStatusText = TextView(this).apply {
            textSize = 13f
            typeface = Typeface.MONOSPACE
            visibility = View.GONE
            setPadding(0, dp(10), 0, 0)
        }

        outputSection.addView(outputTitle)
        outputSection.addView(spaceY(10))
        outputSection.addView(passwordsContainer)
        outputSection.addView(spaceY(14))
        outputSection.addView(fileLabel)
        outputSection.addView(fileNameInput)
        outputSection.addView(spaceY(12))
        outputSection.addView(saveBtn)
        outputSection.addView(saveStatusText)

        // Footer License note
        val footerView = TextView(this).apply {
            text = "MIT License • © 2026 $AUTHOR_NAME"
            setTextColor(Color.parseColor("#6E7681"))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, 0)
            setOnClickListener { showLicenseDialog() }
        }

        root.addView(bannerCard)
        root.addView(spaceY(14))
        root.addView(inputCard)
        root.addView(spaceY(14))
        root.addView(outputSection)
        root.addView(footerView)

        scrollView.addView(root)
        setContentView(scrollView)
    }

    private fun handleGenerate() {
        val rawCount = countInput.text.toString().trim().toIntOrNull()
        if (rawCount == null || rawCount < 1) {
            showStatus("Enter a valid password count (at least 1).", "#E06C75")
            return
        }

        val rawLength = lengthInput.text.toString().trim().toIntOrNull()
        if (rawLength == null || rawLength < MIN_LENGTH) {
            showStatus("Enter a valid length (at least $MIN_LENGTH).", "#E06C75")
            return
        }

        val warnings = mutableListOf<String>()
        val finalCount = if (rawCount > MAX_COUNT) {
            countInput.setText(MAX_COUNT.toString())
            warnings.add("Count capped at $MAX_COUNT.")
            MAX_COUNT
        } else {
            rawCount
        }

        val finalLength = if (rawLength > MAX_LENGTH) {
            lengthInput.setText(MAX_LENGTH.toString())
            warnings.add("Length capped at $MAX_LENGTH.")
            MAX_LENGTH
        } else {
            rawLength
        }

        if (warnings.isNotEmpty()) {
            showStatus(warnings.joinToString(" "), "#E5C07B")
        } else {
            statusText.visibility = View.GONE
        }

        currentPasswords = List(finalCount) { generateMixPassword(finalLength) }
        renderPasswords()
    }

    private fun renderPasswords() {
        passwordsContainer.removeAllViews()
        outputTitle.text = "Generated Passwords (${currentPasswords.size})"
        saveStatusText.visibility = View.GONE

        currentPasswords.forEachIndexed { idx, pwd ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = makeBox("#0D1117", "#21262D", 8)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            }

            val pwdText = TextView(this).apply {
                text = "${idx + 1}. $pwd"
                setTextColor(Color.parseColor("#98C379"))
                textSize = 13f
                typeface = Typeface.MONOSPACE
                setTextIsSelectable(true)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(0, 0, dp(8), 0)
            }

            val copyBtn = makeSmallButton("Copy", "#1A222D", "#56B6C2") {
                copyToClipboard("Password ${idx + 1}", pwd)
                Toast.makeText(this, "Copied password #${idx + 1}", Toast.LENGTH_SHORT).show()
            }

            row.addView(pwdText)
            row.addView(copyBtn)

            passwordsContainer.addView(row)
            if (idx != currentPasswords.lastIndex) {
                passwordsContainer.addView(spaceY(6))
            }
        }

        outputSection.visibility = View.VISIBLE
    }

    private fun handleSaveClick() {
        if (currentPasswords.isEmpty()) {
            showSaveStatus("Generate passwords first.", "#E06C75")
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQ_WRITE_STORAGE)
                return
            }
        }

        performSave()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_WRITE_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                performSave()
            } else {
                showSaveStatus("Storage permission denied.", "#E06C75")
            }
        }
    }

    private fun performSave() {
        val fileName = buildTimestampedTxtFileName(fileNameInput.text.toString())
        val content = formatPasswordsText(currentPasswords)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
                }

                val uri = contentResolver.insert(
                    MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                    values
                ) ?: throw IllegalStateException("Failed to create file in Documents")

                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("Failed to write file")
            } else {
                @Suppress("DEPRECATION")
                val docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                if (!docsDir.exists()) {
                    docsDir.mkdirs()
                }
                File(docsDir, fileName).writeText(content)
            }

            showSaveStatus("Saved ${currentPasswords.size} passwords to:\n/sdcard/Documents/$fileName", "#98C379")
            Toast.makeText(this, "Saved: Documents/$fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            showSaveStatus("Failed to save: ${e.message}", "#E06C75")
        }
    }

    private fun copyToClipboard(label: String, value: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    }

    private fun showHelpDialog() {
        AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
            .setTitle("$APP_NAME - Help")
            .setMessage(HELP_TEXT)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLicenseDialog() {
        AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
            .setTitle("License (MIT)")
            .setMessage(MIT_LICENSE_TEXT)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showStatus(msg: String, colorHex: String) {
        statusText.text = msg
        statusText.setTextColor(Color.parseColor(colorHex))
        statusText.visibility = View.VISIBLE
    }

    private fun showSaveStatus(msg: String, colorHex: String) {
        saveStatusText.text = msg
        saveStatusText.setTextColor(Color.parseColor(colorHex))
        saveStatusText.visibility = View.VISIBLE
    }

    private fun makeLabel(textValue: String, colorHex: String): TextView {
        return TextView(this).apply {
            text = textValue
            setTextColor(Color.parseColor(colorHex))
            textSize = 13f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }
    }

    private fun makeInput(hintText: String, inputTypeFlag: Int): EditText {
        return EditText(this).apply {
            hint = hintText
            setHintTextColor(Color.parseColor("#6E7681"))
            setTextColor(Color.parseColor("#E6EDF3"))
            textSize = 15f
            typeface = Typeface.MONOSPACE
            inputType = inputTypeFlag
            background = makeBox("#0D1117", "#30363D", 8)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
    }

    private fun makeSmallButton(
        label: String,
        bgHex: String,
        textHex: String,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor(textHex))
            textSize = 12f
            setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            background = makeBox(bgHex, textHex, 6)
            minHeight = 0
            minimumHeight = 0
            minWidth = 0
            minimumWidth = 0
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setOnClickListener { onClick() }
        }
    }

    private fun makeBox(bgHex: String, strokeHex: String, radiusDp: Int = 10): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            setStroke(dp(1), Color.parseColor(strokeHex))
            cornerRadius = dp(radiusDp).toFloat()
        }
    }

    private fun spaceY(dpVal: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(dpVal))
        }
    }

    private fun spaceX(dpVal: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(dpVal), 1)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
