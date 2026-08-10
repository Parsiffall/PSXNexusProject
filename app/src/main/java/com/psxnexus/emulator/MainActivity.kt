package com.psxnexus.emulator

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {

    companion object {
        private const val REQUEST_STORAGE_PERMISSION = 200
        private const val REQUEST_CODE_OPEN_DIRECTORY = 1001
        private const val REQUEST_CODE_SELECT_BIOS = 1002

        private var selectedBiosPath: String = "Not Selected"
        private var isRetroAchievementsLoggedIn: Boolean = false
        private var raUsername: String = "Parsifal"

        // Индекс выбранной игры
        private var lastSelectedGameIndex: Int = 0

        private val globalPlayerNames = Array(4) { playerIndex ->
            Array(2) { profileIndex ->
                "Player ${playerIndex + 1} (Prof ${profileIndex + 1})"
            }
        }

        private val globalPlayerProfiles = Array(4) { playerIndex ->
            Array(2) { profileIndex ->
                mutableMapOf(
                    "D-Pad Up" to "P${playerIndex + 1}-Prof${profileIndex + 1}/DPadUp",
                    "D-Pad Down" to "P${playerIndex + 1}-Prof${profileIndex + 1}/DPadDown",
                    "D-Pad Left" to "P${playerIndex + 1}-Prof${profileIndex + 1}/DPadLeft",
                    "D-Pad Right" to "P${playerIndex + 1}-Prof${profileIndex + 1}/DPadRight",
                    "Triangle" to "P${playerIndex + 1}-Prof${profileIndex + 1}/Y",
                    "Circle" to "P${playerIndex + 1}-Prof${profileIndex + 1}/B",
                    "Square" to "P${playerIndex + 1}-Prof${profileIndex + 1}/X",
                    "Cross" to "P${playerIndex + 1}-Prof${profileIndex + 1}/A",
                    "L1 Shld" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftShoulder",
                    "R1 Shld" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightShoulder",
                    "L2 Trig" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftTrigger",
                    "R2 Trig" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightTrigger",
                    "L-Analog Up" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftY-",
                    "L-Analog Down" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftY+",
                    "L-Analog Left" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftX-",
                    "L-Analog Right" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftX+",
                    "R-Analog Up" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightY-",
                    "R-Analog Down" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightY+",
                    "R-Analog Left" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightX-",
                    "R-Analog Right" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightX+",
                    "Select" to "P${playerIndex + 1}-Prof${profileIndex + 1}/Back",
                    "Start" to "P${playerIndex + 1}-Prof${profileIndex + 1}/Start",
                    "L3 Stick" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LeftStick",
                    "R3 Stick" to "P${playerIndex + 1}-Prof${profileIndex + 1}/RightStick",
                    "Pressure" to "P${playerIndex + 1}-Prof${profileIndex + 1}/Pressure",
                    "Analog Mode" to "P${playerIndex + 1}-Prof${profileIndex + 1}/Guide",
                    "Large Motor" to "P${playerIndex + 1}-Prof${profileIndex + 1}/LargeMotor",
                    "Small Motor" to "P${playerIndex + 1}-Prof${profileIndex + 1}/SmallMotor"
                )
            }
        }
    }

    private var isLibraryAdded = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkStoragePermission()
        showMainScreen()
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun hideKeyboard(view: android.view.View) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(intent)
                } catch (e: Exception) {}
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    REQUEST_STORAGE_PERMISSION
                )
            }
        }
    }

    private fun showMainScreen() {
        val activityContext = this
        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(30), dpToPx(20), dpToPx(30), dpToPx(20))
            setBackgroundColor(Color.rgb(5, 5, 16))
        }

        val topBar = LinearLayout(activityContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(activityContext).apply {
            text = "PSX NEXUS"
            textSize = 28f
            setTextColor(Color.CYAN)
        }
        topBar.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val addFolderBtn = Button(activityContext).apply {
            text = "+ ADD FOLDER"
            textSize = 10f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(40, 40, 65)); cornerRadius = 10f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 10f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setTextColor(Color.WHITE)
            setOnFocusChangeListener { _, hasFocus -> setTextColor(if (hasFocus) Color.BLACK else Color.WHITE) }
            setOnClickListener { scanGameFolder() }
        }
        val addParams = LinearLayout.LayoutParams(dpToPx(110), dpToPx(36)).apply { rightMargin = dpToPx(15) }
        topBar.addView(addFolderBtn, addParams)

        val settingsIcon = TextView(activityContext).apply {
            text = "⚙"
            textSize = 30f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
            isFocusable = true
            isClickable = true
            setBackgroundColor(Color.TRANSPARENT)

            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(if (hasFocus) Color.WHITE else Color.CYAN)
            }
            setOnClickListener { openSettings() }
        }
        topBar.addView(settingsIcon, LinearLayout.LayoutParams(dpToPx(50), dpToPx(50)))

        root.addView(topBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(55)))

        if (!isLibraryAdded) {
            val emptyContainer = LinearLayout(activityContext).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }

            val infoText = TextView(activityContext).apply {
                text = "No Game Library Added.\nPress the button below to select your PSX folder."
                textSize = 18f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
            }
            emptyContainer.addView(infoText, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(100)))

            val addGamesButton = Button(activityContext).apply {
                text = "ADD GAME LIBRARY"
                textSize = 18f
                isFocusable = true
                setOnClickListener { scanGameFolder() }
            }
            emptyContainer.addView(addGamesButton, LinearLayout.LayoutParams(dpToPx(320), dpToPx(60)))

            root.addView(emptyContainer, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))
            addGamesButton.requestFocus()
        } else {
            val subTitle = TextView(activityContext).apply {
                text = "Game Library (7 Games) — Xbox 360 Infinite Loop Carousel"
                textSize = 13f
                setTextColor(Color.GRAY)
            }
            val subParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dpToPx(15)
            }
            root.addView(subTitle, subParams)

            val gamesScroll = HorizontalScrollView(activityContext).apply {
                isFillViewport = true
                isFocusable = false
            }

            val gamesLayout = LinearLayout(activityContext).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val mockGames = arrayOf(
                arrayOf("Tekken 3", "Fighting", "1998", "#D32F2F"),
                arrayOf("Resident Evil 2", "Survival Horror", "1998", "#388E3C"),
                arrayOf("Crash Bandicoot 3", "Platformer", "1998", "#F57C00"),
                arrayOf("Metal Gear Solid", "Stealth Action", "1998", "#1976D2"),
                arrayOf("Silent Hill", "Psychological Horror", "1999", "#512DA8"),
                arrayOf("Dino Crisis", "Action Horror", "1999", "#00796B"),
                arrayOf("Castlevania: Symphony", "Action RPG", "1997", "#C2185B")
            )

            val totalGames = mockGames.size
            val multiplier = 5
            val totalItems = totalGames * multiplier
            val cardButtons = arrayOfNulls<Button>(totalItems)

            for (i in 0 until totalItems) {
                val gameIndex = i % totalGames
                val game = mockGames[gameIndex]
                val gameTitle = game[0]
                val gameGenre = game[1]
                val gameYear = game[2]
                val cardColor = Color.parseColor(game[3])

                val gameCard = Button(activityContext).apply {
                    text = "🎮\n\n$gameTitle\n\n$gameGenre\n($gameYear)"
                    textSize = 12f
                    isFocusable = true
                    gravity = Gravity.CENTER

                    val normalBg = GradientDrawable().apply {
                        setColor(cardColor)
                        cornerRadius = 16f
                    }
                    val focusedBg = GradientDrawable().apply {
                        setColor(cardColor)
                        cornerRadius = 16f
                        setStroke(6, Color.WHITE)
                    }

                    background = StateListDrawable().apply {
                        addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                        addState(intArrayOf(), normalBg)
                    }

                    setTextColor(Color.WHITE)

                    setOnFocusChangeListener { view, hasFocus ->
                        if (hasFocus) {
                            lastSelectedGameIndex = gameIndex
                            view.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).start()

                            view.post {
                                val cardLeft = view.left
                                val cardWidth = view.width
                                val scrollWidth = gamesScroll.width
                                val scrollTo = cardLeft - (scrollWidth / 2) + (cardWidth / 2)
                                gamesScroll.smoothScrollTo(scrollTo, 0)
                            }
                        } else {
                            view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
                        }
                    }

                    setOnKeyListener { _, keyCode, event ->
                        if (event.action == KeyEvent.ACTION_DOWN) {
                            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT && i == totalItems - 1) {
                                val middleTarget = totalGames * 2 + 0
                                cardButtons[middleTarget]?.requestFocus()
                                return@setOnKeyListener true
                            } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT && i == 0) {
                                val middleTarget = totalGames * 2 + (totalGames - 1)
                                cardButtons[middleTarget]?.requestFocus()
                                return@setOnKeyListener true
                            }
                        }
                        false
                    }

                    setOnClickListener {
                        Toast.makeText(activityContext, "Launching $gameTitle...", Toast.LENGTH_SHORT).show()
                    }
                }

                cardButtons[i] = gameCard

                val leftMargin = if (i == 0) dpToPx(480) else dpToPx(12)
                val rightMargin = if (i == totalItems - 1) dpToPx(480) else dpToPx(12)

                val cardParams = LinearLayout.LayoutParams(dpToPx(160), dpToPx(220)).apply {
                    setMargins(leftMargin, dpToPx(15), rightMargin, dpToPx(15))
                }
                gamesLayout.addView(gameCard, cardParams)
            }

            gamesScroll.addView(gamesLayout)
            root.addView(gamesScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT))

            val centerBlockStartIndex = totalGames * 2
            val targetCardIndex = centerBlockStartIndex + lastSelectedGameIndex
            val targetCard = cardButtons[targetCardIndex] ?: cardButtons[centerBlockStartIndex]
            targetCard?.post {
                targetCard.requestFocus()
            }
        }

        setContentView(root)
    }

    private fun scanGameFolder() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(intent, REQUEST_CODE_OPEN_DIRECTORY)
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening directory picker", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openBiosFileSelector() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(intent, REQUEST_CODE_SELECT_BIOS)
        } catch (e: Exception) {
            Toast.makeText(this, "Error opening file picker", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_OPEN_DIRECTORY && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                isLibraryAdded = true
                Toast.makeText(this, "Directory selected successfully!", Toast.LENGTH_LONG).show()
                showMainScreen()
            }
        } else if (requestCode == REQUEST_CODE_SELECT_BIOS && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                selectedBiosPath = uri.lastPathSegment ?: uri.toString()
                Toast.makeText(this, "BIOS File Selected!", Toast.LENGTH_LONG).show()
                openBiosConfig()
            }
        }
    }

    private fun openSettings() {
        val activityContext = this
        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(30), dpToPx(30), dpToPx(30), dpToPx(30))
            setBackgroundColor(Color.rgb(5, 5, 16))
        }

        val title = TextView(activityContext).apply {
            text = "SETTINGS"
            textSize = 28f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(60)))

        val menuItems = arrayOf(
            "Graphics Config",
            "Controller Setup",
            "BIOS & System Core Setup",
            "Memory Cards",
            "Audio",
            "RetroAchievements"
        )

        for (item in menuItems) {
            val btn = Button(activityContext).apply {
                text = item
                textSize = 14f
                isFocusable = true

                val normalBg = GradientDrawable().apply {
                    setColor(Color.rgb(200, 200, 200))
                    cornerRadius = 16f
                }
                val focusedBg = GradientDrawable().apply {
                    setColor(Color.rgb(0, 230, 118))
                    cornerRadius = 16f
                }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
                setTextColor(Color.BLACK)

                setOnClickListener {
                    when {
                        item.contains("Graphics Config") -> openGraphicsConfig()
                        item.contains("Controller Setup") -> openControllerSetup(0, 0)
                        item.contains("BIOS & System Core Setup") -> openBiosConfig()
                        item.contains("Memory Cards") -> openMemoryCardsConfig()
                        item.contains("Audio") -> openAudioConfig()
                        item.contains("RetroAchievements") -> openRetroAchievementsLogin()
                        else -> Toast.makeText(activityContext, "Opening $item", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            val params = LinearLayout.LayoutParams(dpToPx(420), dpToPx(45)).apply {
                topMargin = dpToPx(8)
            }
            root.addView(btn, params)
        }

        val backButton = Button(activityContext).apply {
            text = "BACK"
            textSize = 12f
            isFocusable = true
            val normalBg = GradientDrawable().apply {
                setColor(Color.rgb(255, 140, 0))
                cornerRadius = 14f
            }
            val focusedBg = GradientDrawable().apply {
                setColor(Color.rgb(0, 229, 255))
                cornerRadius = 14f
            }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
            setTextColor(Color.BLACK)
            setOnClickListener { showMainScreen() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(160), dpToPx(38)).apply {
            topMargin = dpToPx(16)
        }
        root.addView(backButton, backParams)

        setContentView(root)
        backButton.requestFocus()
    }

    private fun openGraphicsConfig() {
        val activityContext = this
        val scrollView = ScrollView(activityContext).apply {
            setBackgroundColor(Color.rgb(5, 5, 16))
            isFillViewport = true
        }

        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(20), dpToPx(10), dpToPx(20), dpToPx(20))
        }

        val titleTextView = TextView(activityContext).apply {
            text = "GRAPHICS CONFIG"
            textSize = 24f
            setTextColor(Color.rgb(255, 204, 0))
            gravity = Gravity.CENTER
        }
        root.addView(titleTextView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(40)))

        val settingsList = mutableListOf(
            mutableMapOf("name" to "Rendering API", "values" to arrayOf("Vulkan", "OpenGL", "Software"), "index" to 0),
            mutableMapOf("name" to "Resolution Scale", "values" to arrayOf("1x (Native)", "2x (720p)", "3x (1080p)", "4x (1440p)", "8x (4K)"), "index" to 2),
            mutableMapOf("name" to "Display Aspect Ratio", "values" to arrayOf("16:9 Widescreen", "4:3 Original", "Stretch"), "index" to 0),
            mutableMapOf("name" to "Texture Filtering", "values" to arrayOf("Bilinear", "Nearest", "JPSXDec"), "index" to 0),
            mutableMapOf("name" to "Sprite Filtering", "values" to arrayOf("Off", "On"), "index" to 0),
            mutableMapOf("name" to "PGXP Geometry Corr", "values" to arrayOf("Off", "On (Balanced)", "On (Aggressive)"), "index" to 0),
            mutableMapOf("name" to "PGXP Texture Corr", "values" to arrayOf("Off", "On"), "index" to 0),
            mutableMapOf("name" to "True Color Simulation", "values" to arrayOf("Off", "On"), "index" to 0),
            mutableMapOf("name" to "Anti-Aliasing (MSAA)", "values" to arrayOf("Off", "2x", "4x", "8x"), "index" to 0),
            mutableMapOf("name" to "Down-Sampling", "values" to arrayOf("Off", "Adaptive", "Box"), "index" to 0),
            mutableMapOf("name" to "Deinterlacing", "values" to arrayOf("Progressive", "Adaptive", "Bob"), "index" to 0),
            mutableMapOf("name" to "V-Sync", "values" to arrayOf("Enabled", "Disabled"), "index" to 0),
            mutableMapOf("name" to "Show FPS Counter", "values" to arrayOf("Off", "On"), "index" to 0)
        )

        val tableLayout = TableLayout(activityContext).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            gravity = Gravity.CENTER
        }

        var currentRow = TableRow(activityContext)
        for (i in settingsList.indices) {
            if (i % 2 == 0) {
                currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                tableLayout.addView(currentRow)
            }

            val item = settingsList[i]
            val name = item["name"] as String
            val values = item["values"] as Array<String>

            val btn = Button(activityContext).apply {
                text = "$name:\n${values[item["index"] as Int]}"
                textSize = 11f
                isFocusable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 16f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 16f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(Color.BLACK)
                    if (hasFocus) {
                        val currentVal = values[item["index"] as Int]
                        titleTextView.text = "${name.uppercase()}: $currentVal"
                    }
                }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    var currentIdx = item["index"] as Int
                    currentIdx = (currentIdx + 1) % values.size
                    item["index"] = currentIdx
                    val newVal = values[currentIdx]
                    text = "$name:\n$newVal"
                    titleTextView.text = "${name.uppercase()}: $newVal"
                }
            }

            val params = TableRow.LayoutParams().apply {
                width = dpToPx(230)
                height = dpToPx(45)
                setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            }
            currentRow.addView(btn, params)
        }

        root.addView(tableLayout)

        val backButton = Button(activityContext).apply {
            text = "BACK"
            textSize = 12f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(Color.BLACK)
                if (hasFocus) titleTextView.text = "GRAPHICS CONFIG"
            }
            setTextColor(Color.BLACK)
            setOnClickListener { openSettings() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(150), dpToPx(38)).apply { topMargin = dpToPx(20) }
        root.addView(backButton, backParams)

        scrollView.addView(root)
        setContentView(scrollView)
        backButton.requestFocus()
    }

    // Экран настройки BIOS с рабочей кнопкой TEST BOOT BIOS, встроенной прямо в сетку таблицы
    private fun openBiosConfig() {
        val activityContext = this
        val scrollView = ScrollView(activityContext).apply {
            setBackgroundColor(Color.rgb(5, 5, 16))
            isFillViewport = true
        }

        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(20), dpToPx(10), dpToPx(20), dpToPx(20))
        }

        val titleTextView = TextView(activityContext).apply {
            text = "BIOS & SYSTEM CORE SETUP"
            textSize = 24f
            setTextColor(Color.rgb(255, 204, 0))
            gravity = Gravity.CENTER
        }
        root.addView(titleTextView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(40)))

        val biosModeIndex = if (selectedBiosPath == "Not Selected") 1 else 0

        val biosSettingsList = mutableListOf<MutableMap<String, Any>>(
            mutableMapOf("name" to "BIOS Mode / File", "values" to arrayOf("SCPH-1001 (Real BIOS)", "Fast Boot (HLE)"), "index" to biosModeIndex),
            mutableMapOf("name" to "Console Region", "values" to arrayOf("Auto", "NTSC-U (USA)", "PAL (Europe)", "NTSC-J (Japan)"), "index" to 0),
            mutableMapOf("name" to "CPU Execution Mode", "values" to arrayOf("Recompiler (JIT)", "Interpreter"), "index" to 0),
            mutableMapOf("name" to "R3000A Cache", "values" to arrayOf("Enabled", "Disabled"), "index" to 0),
            mutableMapOf("name" to "CD-ROM Read Speed", "values" to arrayOf("1x (Normal)", "2x (Fast)", "Peak / Uncapped"), "index" to 1),
            mutableMapOf("name" to "Multitap Port 1", "values" to arrayOf("Disabled", "Enabled"), "index" to 0),
            mutableMapOf("name" to "Multitap Port 2", "values" to arrayOf("Disabled", "Enabled"), "index" to 0),
            mutableMapOf("name" to "Memory Card Type", "values" to arrayOf("Shared (Default)", "Per-Game", "Folder"), "index" to 0),
            mutableMapOf("name" to "TTY Logging", "values" to arrayOf("Off", "On"), "index" to 0),
            mutableMapOf("name" to "Audio Sync Mode", "values" to arrayOf("Async (Fast)", "Sync (Audio Timed)", "Time Stretch"), "index" to 1)
        )

        val tableLayout = TableLayout(activityContext).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dpToPx(15)
            }
            gravity = Gravity.CENTER
        }

        var currentRow = TableRow(activityContext)
        for (i in biosSettingsList.indices) {
            if (i % 2 == 0) {
                currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                tableLayout.addView(currentRow)
            }

            val item = biosSettingsList[i]
            val name = item["name"] as String
            val values = item["values"] as Array<String>
            val currentIdx = item["index"] as Int

            val displayText = if (i == 0 && currentIdx == 0) {
                "$name:\n[$selectedBiosPath]"
            } else {
                "$name:\n${values[currentIdx]}"
            }

            val btn = Button(activityContext).apply {
                text = displayText
                textSize = 10f
                isFocusable = true
                isClickable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 16f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 16f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(Color.BLACK)
                    if (hasFocus) {
                        val cleanText = text.toString().replace("\n", " ")
                        titleTextView.text = "${name.uppercase()}: $cleanText"
                    }
                }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    if (i == 0) {
                        var idx = item["index"] as Int
                        idx = (idx + 1) % values.size
                        item["index"] = idx
                        if (idx == 0) {
                            openBiosFileSelector()
                        } else {
                            Toast.makeText(activityContext, "Switched to Fast Boot (HLE)", Toast.LENGTH_SHORT).show()
                            openBiosConfig()
                        }
                    } else {
                        var idx = item["index"] as Int
                        idx = (idx + 1) % values.size
                        item["index"] = idx
                        val newVal = values[idx]
                        text = "$name:\n$newVal"
                        titleTextView.text = "${name.uppercase()}: $newVal"
                    }
                }
            }

            val params = TableRow.LayoutParams().apply {
                width = dpToPx(230)
                height = dpToPx(50)
                setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            }
            currentRow.addView(btn, params)
        }

        // Внедряем тестовую кнопку запуска BIOS прямо в таблицу на всю ширину (span = 2)
        val testRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
        val testBiosBtn = Button(activityContext).apply {
            text = "▶ TEST BOOT BIOS"
            textSize = 12f
            isFocusable = true
            isClickable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(0, 150, 136)); cornerRadius = 16f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 16f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(if (hasFocus) Color.BLACK else Color.WHITE)
                if (hasFocus) titleTextView.text = "TEST BOOT: Launching Sony PlayStation BIOS..."
            }
            setTextColor(Color.WHITE)
            setOnClickListener {
                Toast.makeText(activityContext, "Booting BIOS ($selectedBiosPath)...", Toast.LENGTH_LONG).show()
            }
        }
        val testParams = TableRow.LayoutParams().apply {
            width = dpToPx(468)
            height = dpToPx(48)
            span = 2
            setMargins(dpToPx(6), dpToPx(8), dpToPx(6), dpToPx(6))
        }
        testRow.addView(testBiosBtn, testParams)
        tableLayout.addView(testRow)

        root.addView(tableLayout)

        val backButton = Button(activityContext).apply {
            text = "BACK"
            textSize = 12f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(Color.BLACK)
                if (hasFocus) titleTextView.text = "BIOS & SYSTEM CORE SETUP"
            }
            setTextColor(Color.BLACK)
            setOnClickListener { openSettings() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(150), dpToPx(38)).apply { topMargin = dpToPx(12) }
        root.addView(backButton, backParams)

        scrollView.addView(root)
        setContentView(scrollView)
        backButton.requestFocus()
    }

    private fun openMemoryCardsConfig() {
        val activityContext = this
        val scrollView = ScrollView(activityContext).apply {
            setBackgroundColor(Color.rgb(5, 5, 16))
            isFillViewport = true
        }

        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(20), dpToPx(10), dpToPx(20), dpToPx(20))
        }

        val titleTextView = TextView(activityContext).apply {
            text = "MEMORY CARDS & SAVE STATES"
            textSize = 24f
            setTextColor(Color.rgb(255, 204, 0))
            gravity = Gravity.CENTER
        }
        root.addView(titleTextView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(40)))

        val memoryCardsList = mutableListOf(
            mutableMapOf("name" to "Slot 1 Mode", "values" to arrayOf("Card 1 (Default)", "Empty", "Folder / Directory"), "index" to 0),
            mutableMapOf("name" to "Slot 2 Mode", "values" to arrayOf("Card 2 (Default)", "Empty", "Multitap Card"), "index" to 0),
            mutableMapOf("name" to "Save Strategy", "values" to arrayOf("Shared (One for all games)", "Per-Game (Separate file per game)"), "index" to 0),
            mutableMapOf("name" to "Compression", "values" to arrayOf("Enabled (.mcd)", "Uncompressed"), "index" to 0),
            mutableMapOf("name" to "Auto-Save to Storage", "values" to arrayOf("Enabled", "Disabled"), "index" to 0),
            mutableMapOf("name" to "Create Backup on Boot", "values" to arrayOf("Off", "On"), "index" to 0)
        )

        val tableLayout = TableLayout(activityContext).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            gravity = Gravity.CENTER
        }

        var currentRow = TableRow(activityContext)
        for (i in memoryCardsList.indices) {
            if (i % 2 == 0) {
                currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                tableLayout.addView(currentRow)
            }

            val item = memoryCardsList[i]
            val name = item["name"] as String
            val values = item["values"] as Array<String>

            val btn = Button(activityContext).apply {
                text = "$name:\n${values[item["index"] as Int]}"
                textSize = 11f
                isFocusable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 16f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 16f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(Color.BLACK)
                    if (hasFocus) {
                        val currentVal = values[item["index"] as Int]
                        titleTextView.text = "${name.uppercase()}: $currentVal"
                    }
                }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    var currentIdx = item["index"] as Int
                    currentIdx = (currentIdx + 1) % values.size
                    item["index"] = currentIdx
                    val newVal = values[currentIdx]
                    text = "$name:\n$newVal"
                    titleTextView.text = "${name.uppercase()}: $newVal"
                    Toast.makeText(activityContext, "$name -> $newVal", Toast.LENGTH_SHORT).show()
                }
            }

            val params = TableRow.LayoutParams().apply {
                width = dpToPx(230)
                height = dpToPx(50)
                setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            }
            currentRow.addView(btn, params)
        }

        root.addView(tableLayout)

        val backButton = Button(activityContext).apply {
            text = "BACK"
            textSize = 12f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(Color.BLACK)
                if (hasFocus) titleTextView.text = "MEMORY CARDS & SAVE STATES"
            }
            setTextColor(Color.BLACK)
            setOnClickListener { openSettings() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(150), dpToPx(38)).apply { topMargin = dpToPx(15) }
        root.addView(backButton, backParams)

        val savesTitle = TextView(activityContext).apply {
            text = "QUICK SAVE SLOTS (Tap to Save / Hold to Load)"
            textSize = 14f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }
        val savesTitleParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(30)).apply {
            topMargin = dpToPx(15)
        }
        root.addView(savesTitle, savesTitleParams)

        val saveSlotsLayout = LinearLayout(activityContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        for (slot in 1..4) {
            val slotBtn = Button(activityContext).apply {
                text = "Slot $slot\n(Empty)"
                textSize = 10f
                isFocusable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(45, 45, 70)); cornerRadius = 12f; setStroke(2, Color.CYAN) }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 12f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(if (hasFocus) Color.BLACK else Color.WHITE)
                    if (hasFocus) titleTextView.text = "SLOT $slot: Click to Save, Long-Press to Load"
                }
                setTextColor(Color.WHITE)

                setOnClickListener {
                    Toast.makeText(activityContext, "Game Saved to Slot $slot", Toast.LENGTH_SHORT).show()
                    text = "Slot $slot\n(Saved)"
                }

                setOnLongClickListener {
                    Toast.makeText(activityContext, "Loading Game from Slot $slot...", Toast.LENGTH_LONG).show()
                    true
                }
            }
            val slotParams = LinearLayout.LayoutParams(dpToPx(105), dpToPx(60)).apply {
                setMargins(dpToPx(5), 0, dpToPx(5), 0)
            }
            saveSlotsLayout.addView(slotBtn, slotParams)
        }

        val saveSlotsParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dpToPx(6)
            bottomMargin = dpToPx(10)
        }
        root.addView(saveSlotsLayout, saveSlotsParams)

        scrollView.addView(root)
        setContentView(scrollView)
        backButton.requestFocus()
    }

    private fun openAudioConfig() {
        val activityContext = this
        val scrollView = ScrollView(activityContext).apply {
            setBackgroundColor(Color.rgb(5, 5, 16))
            isFillViewport = true
        }

        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(20), dpToPx(10), dpToPx(20), dpToPx(20))
        }

        val titleTextView = TextView(activityContext).apply {
            text = "AUDIO CONFIG"
            textSize = 24f
            setTextColor(Color.rgb(255, 204, 0))
            gravity = Gravity.CENTER
        }
        root.addView(titleTextView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(40)))

        val audioSettingsList = mutableListOf<MutableMap<String, Any>>(
            mutableMapOf("name" to "Audio Backend", "values" to arrayOf("OpenSL ES", "AAudio", "Auto"), "index" to 0),
            mutableMapOf("name" to "Master Volume", "values" to arrayOf("100%", "75%", "50%", "25%", "Muted"), "index" to 0),
            mutableMapOf("name" to "Audio Latency", "values" to arrayOf("Low (64ms)", "Medium (128ms)", "High (256ms)"), "index" to 0),
            mutableMapOf("name" to "Interpolation", "values" to arrayOf("Gaussian", "Cubic", "Linear", "None"), "index" to 0),
            mutableMapOf("name" to "Reverb Effect", "values" to arrayOf("Off", "Light", "Medium", "Heavy"), "index" to 0),
            mutableMapOf("name" to "Time Stretching", "values" to arrayOf("Enabled", "Disabled"), "index" to 0)
        )

        val tableLayout = TableLayout(activityContext).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dpToPx(25)
            }
            gravity = Gravity.CENTER
        }

        var currentRow = TableRow(activityContext)
        for (i in audioSettingsList.indices) {
            if (i % 2 == 0) {
                currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                tableLayout.addView(currentRow)
            }

            val item = audioSettingsList[i]
            val name = item["name"] as String
            val values = item["values"] as Array<String>

            val btn = Button(activityContext).apply {
                text = "$name:\n${values[item["index"] as Int]}"
                textSize = 11f
                isFocusable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 16f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 16f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(Color.BLACK)
                    if (hasFocus) {
                        val currentVal = values[item["index"] as Int]
                        titleTextView.text = "${name.uppercase()}: $currentVal"
                    }
                }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    var currentIdx = item["index"] as Int
                    currentIdx = (currentIdx + 1) % values.size
                    item["index"] = currentIdx
                    val newVal = values[currentIdx]
                    text = "$name:\n$newVal"
                    titleTextView.text = "${name.uppercase()}: $newVal"
                    Toast.makeText(activityContext, "$name -> $newVal", Toast.LENGTH_SHORT).show()
                }
            }

            val params = TableRow.LayoutParams().apply {
                width = dpToPx(230)
                height = dpToPx(50)
                setMargins(dpToPx(6), dpToPx(6), dpToPx(6), dpToPx(6))
            }
            currentRow.addView(btn, params)
        }

        root.addView(tableLayout)

        val backButton = Button(activityContext).apply {
            text = "BACK"
            textSize = 12f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(Color.BLACK)
                if (hasFocus) titleTextView.text = "AUDIO CONFIG"
            }
            setTextColor(Color.BLACK)
            setOnClickListener { openSettings() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(150), dpToPx(38)).apply { topMargin = dpToPx(20) }
        root.addView(backButton, backParams)

        scrollView.addView(root)
        setContentView(scrollView)
        backButton.requestFocus()
    }

    private fun openControllerSetup(selectedPlayer: Int, selectedProfile: Int) {
        val activityContext = this
        val rootLayout = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(5, 5, 16))
            setPadding(dpToPx(15), dpToPx(15), dpToPx(15), dpToPx(15))
        }

        val tabsScroll = HorizontalScrollView(activityContext).apply { isFillViewport = true }
        val tabsLayout = LinearLayout(activityContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val tabNames = arrayOf("Player 1", "Player 2", "Player 3", "Player 4", "Player 5", "Player 6", "Player 7", "Player 8", "Advanced")
        for (i in tabNames.indices) {
            val isPlayerTab = i < 4
            val tabBtn = Button(activityContext).apply {
                text = tabNames[i]
                textSize = 11f
                isFocusable = true

                val isSelected = !isPlayerTab && i == selectedPlayer
                val normalBg = GradientDrawable().apply {
                    setColor(if (isSelected) Color.rgb(40, 40, 50) else Color.rgb(30, 30, 45))
                    cornerRadius = 12f
                }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 12f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setTextColor(if (isSelected) Color.rgb(0, 229, 255) else Color.WHITE)

                setOnFocusChangeListener { _, hasFocus -> setTextColor(if (hasFocus) Color.BLACK else Color.WHITE) }
                setOnClickListener {
                    if (isPlayerTab) {
                        openControllerSetup(i, 0)
                    } else {
                        Toast.makeText(activityContext, "Selected tab: ${tabNames[i]}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            val tabParams = LinearLayout.LayoutParams(dpToPx(82), dpToPx(38)).apply {
                setMargins(dpToPx(3), 0, dpToPx(3), 0)
            }
            tabsLayout.addView(tabBtn, tabParams)
        }
        tabsScroll.addView(tabsLayout)
        rootLayout.addView(tabsScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(48)))

        val profileBar = LinearLayout(activityContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL
            setPadding(0, dpToPx(8), 0, dpToPx(8))
        }

        val profileLabel = TextView(activityContext).apply {
            text = "Profile:"
            textSize = 13f
            setTextColor(Color.WHITE)
        }
        profileBar.addView(profileLabel, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        for (p in 0..1) {
            val profBtn = Button(activityContext).apply {
                text = "Profile ${p + 1}"
                textSize = 10f
                isFocusable = true

                val isProfSelected = selectedProfile == p
                val normalBg = GradientDrawable().apply {
                    setColor(if (isProfSelected) Color.rgb(0, 150, 136) else Color.rgb(80, 80, 100))
                    cornerRadius = 8f
                }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 8f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setTextColor(Color.WHITE)

                setOnFocusChangeListener { _, hasFocus -> setTextColor(if (hasFocus) Color.BLACK else Color.WHITE) }
                setOnClickListener {
                    openControllerSetup(selectedPlayer, p)
                }
            }
            val profParams = LinearLayout.LayoutParams(dpToPx(95), dpToPx(32)).apply { leftMargin = dpToPx(8) }
            profileBar.addView(profBtn, profParams)
        }

        val nameEdit = EditText(activityContext).apply {
            setText(globalPlayerNames[selectedPlayer][selectedProfile])
            textSize = 12f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            isFocusable = true
            imeOptions = EditorInfo.IME_ACTION_DONE
            setRawInputType(android.text.InputType.TYPE_CLASS_TEXT)
            setBackgroundColor(Color.rgb(30, 30, 45))
            setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
        }
        val nameParams = LinearLayout.LayoutParams(dpToPx(130), dpToPx(35)).apply { leftMargin = dpToPx(15) }
        profileBar.addView(nameEdit, nameParams)

        val saveBtn = Button(activityContext).apply {
            text = "SAVE"
            textSize = 10f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 69, 0)); cornerRadius = 8f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(255, 255, 0)); cornerRadius = 8f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setTextColor(Color.BLACK)

            setOnClickListener {
                globalPlayerNames[selectedPlayer][selectedProfile] = nameEdit.text.toString()
                hideKeyboard(it)
                nameEdit.clearFocus()
                Toast.makeText(activityContext, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
                openControllerSetup(selectedPlayer, selectedProfile)
            }
        }
        val saveParams = LinearLayout.LayoutParams(dpToPx(70), dpToPx(35)).apply { leftMargin = dpToPx(10) }
        profileBar.addView(saveBtn, saveParams)

        rootLayout.addView(profileBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(45)))

        val contentScroll = ScrollView(activityContext).apply { setBackgroundColor(Color.rgb(5, 5, 16)) }
        val contentLayout = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dpToPx(10), dpToPx(10), dpToPx(10), dpToPx(15))
        }

        val currentTitle = "${globalPlayerNames[selectedPlayer][selectedProfile].uppercase()} (PROFILE ${selectedProfile + 1})"
        val titleTextView = TextView(activityContext).apply {
            text = currentTitle
            textSize = 18f
            setTextColor(Color.rgb(255, 204, 0))
            gravity = Gravity.CENTER
        }
        contentLayout.addView(titleTextView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(35)))

        val tableLayout = TableLayout(activityContext).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            gravity = Gravity.CENTER
        }

        val profileMap = globalPlayerProfiles[selectedPlayer][selectedProfile]
        val buttonKeys = profileMap.keys.toList()

        var currentRow = TableRow(activityContext)
        for (i in buttonKeys.indices) {
            if (i % 4 == 0) {
                currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                tableLayout.addView(currentRow)
            }

            val keyName = buttonKeys[i]
            val bindValue = profileMap[keyName] ?: ""

            val btn = Button(activityContext).apply {
                text = "$keyName\n$bindValue"
                textSize = 9f
                isFocusable = true

                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 12f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 12f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }

                setOnFocusChangeListener { _, hasFocus ->
                    setTextColor(Color.BLACK)
                    if (hasFocus) {
                        titleTextView.text = "$currentTitle -> ${keyName.uppercase()}"
                    }
                }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    Toast.makeText(activityContext, "Remapping $keyName", Toast.LENGTH_SHORT).show()
                }
            }

            val params = TableRow.LayoutParams().apply {
                width = dpToPx(115)
                height = dpToPx(38)
                setMargins(dpToPx(3), dpToPx(3), dpToPx(3), dpToPx(3))
            }
            currentRow.addView(btn, params)
        }

        contentLayout.addView(tableLayout)

        val backBtn = Button(activityContext).apply {
            text = "BACK TO SETTINGS"
            textSize = 11f
            isFocusable = true
            val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 12f }
            val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 12f }
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                addState(intArrayOf(), normalBg)
            }
            setOnFocusChangeListener { _, hasFocus ->
                setTextColor(Color.BLACK)
                if (hasFocus) titleTextView.text = currentTitle
            }
            setTextColor(Color.BLACK)
            setOnClickListener { openSettings() }
        }
        val backParams = LinearLayout.LayoutParams(dpToPx(160), dpToPx(35)).apply { topMargin = dpToPx(15) }
        contentLayout.addView(backBtn, backParams)

        contentScroll.addView(contentLayout)
        rootLayout.addView(contentScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(rootLayout)
        backBtn.requestFocus()
    }

    private fun openRetroAchievementsLogin() {
        val activityContext = this
        val scrollView = ScrollView(activityContext).apply {
            setBackgroundColor(Color.rgb(5, 5, 16))
            isFillViewport = true
        }

        val root = LinearLayout(activityContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(20), dpToPx(15), dpToPx(20), dpToPx(20))
        }

        if (!isRetroAchievementsLoggedIn) {
            val title = TextView(activityContext).apply {
                text = "RetroAchievements Login"
                textSize = 24f
                setTextColor(Color.CYAN)
                gravity = Gravity.CENTER
            }
            root.addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(50)))

            val loginButton = Button(activityContext).apply {
                text = "LOGIN"
                textSize = 12f
                isFocusable = true
                val normalBg = GradientDrawable().apply { setColor(Color.rgb(200, 200, 200)); cornerRadius = 12f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 12f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
                setTextColor(Color.BLACK)
            }

            val userEdit = EditText(activityContext).apply {
                hint = "Username"
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                isFocusable = true
                isFocusableInTouchMode = true
                imeOptions = EditorInfo.IME_ACTION_NEXT
                setBackgroundColor(Color.rgb(30, 30, 45))
                setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10))
            }
            val userParams = LinearLayout.LayoutParams(dpToPx(350), dpToPx(48)).apply {
                topMargin = dpToPx(15)
            }
            root.addView(userEdit, userParams)

            val pEdit = EditText(activityContext).apply {
                hint = "Password"
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                isFocusable = true
                isFocusableInTouchMode = true
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                imeOptions = EditorInfo.IME_ACTION_DONE
                setBackgroundColor(Color.rgb(30, 30, 45))
                setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10))

                setOnEditorActionListener { v, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_UNSPECIFIED) {
                        hideKeyboard(v)
                        v.clearFocus()
                        loginButton.requestFocus()
                        true
                    } else {
                        false
                    }
                }
            }
            val pParams = LinearLayout.LayoutParams(dpToPx(350), dpToPx(48)).apply {
                topMargin = dpToPx(12)
            }
            root.addView(pEdit, pParams)

            loginButton.setOnClickListener {
                hideKeyboard(it)
                val enteredUser = userEdit.text.toString().trim()
                if (enteredUser.isNotEmpty()) {
                    raUsername = enteredUser
                }
                isRetroAchievementsLoggedIn = true
                Toast.makeText(activityContext, "Successfully Logged In!", Toast.LENGTH_SHORT).show()
                openRetroAchievementsLogin()
            }
            val lParams = LinearLayout.LayoutParams(dpToPx(200), dpToPx(42)).apply {
                topMargin = dpToPx(20)
            }
            root.addView(loginButton, lParams)

            val backButton = Button(activityContext).apply {
                text = "BACK"
                textSize = 12f
                isFocusable = true
                val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
                setTextColor(Color.BLACK)
                setOnClickListener {
                    hideKeyboard(it)
                    openSettings()
                }
            }
            val backParams = LinearLayout.LayoutParams(dpToPx(150), dpToPx(38)).apply {
                topMargin = dpToPx(12)
            }
            root.addView(backButton, backParams)

            scrollView.addView(root)
            setContentView(scrollView)
            userEdit.requestFocus()

        } else {
            val title = TextView(activityContext).apply {
                text = "RetroAchievements Profile"
                textSize = 22f
                setTextColor(Color.CYAN)
                gravity = Gravity.CENTER
            }
            root.addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(35)))

            val userStatus = TextView(activityContext).apply {
                text = "Logged in as: $raUsername (Connected)"
                textSize = 13f
                setTextColor(Color.rgb(0, 230, 118))
                gravity = Gravity.CENTER
            }
            root.addView(userStatus, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(25)))

            val togglesList = mutableListOf(
                mutableMapOf("name" to "Hardcore Mode", "state" to arrayOf("Enabled", "Disabled"), "index" to 0),
                mutableMapOf("name" to "Achievement Popups", "state" to arrayOf("On", "Off"), "index" to 0),
                mutableMapOf("name" to "Rich Presence", "state" to arrayOf("On", "Off"), "index" to 0),
                mutableMapOf("name" to "Leaderboards", "state" to arrayOf("Enabled", "Disabled"), "index" to 0)
            )

            val tableLayout = TableLayout(activityContext).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dpToPx(10)
                }
                gravity = Gravity.CENTER
            }

            var currentRow = TableRow(activityContext)
            for (i in togglesList.indices) {
                if (i % 2 == 0) {
                    currentRow = TableRow(activityContext).apply { gravity = Gravity.CENTER }
                    tableLayout.addView(currentRow)
                }

                val item = togglesList[i]
                val name = item["name"] as String
                val states = item["state"] as Array<String>
                val idx = item["index"] as Int

                val btn = Button(activityContext).apply {
                    text = "$name:\n${states[idx]}"
                    textSize = 10f
                    isFocusable = true

                    val normalBg = GradientDrawable().apply { setColor(Color.rgb(45, 45, 70)); cornerRadius = 14f; setStroke(2, Color.CYAN) }
                    val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 230, 118)); cornerRadius = 14f }
                    background = StateListDrawable().apply {
                        addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                        addState(intArrayOf(), normalBg)
                    }

                    setOnFocusChangeListener { _, hasFocus ->
                        setTextColor(if (hasFocus) Color.BLACK else Color.WHITE)
                    }
                    setTextColor(Color.WHITE)
                    setOnClickListener {
                        var currentIdx = item["index"] as Int
                        currentIdx = (currentIdx + 1) % states.size
                        item["index"] = currentIdx
                        val newVal = states[currentIdx]
                        text = "$name:\n$newVal"
                        Toast.makeText(activityContext, "$name switched to $newVal", Toast.LENGTH_SHORT).show()
                    }
                }

                val params = TableRow.LayoutParams().apply {
                    width = dpToPx(210)
                    height = dpToPx(45)
                    setMargins(dpToPx(5), dpToPx(5), dpToPx(5), dpToPx(5))
                }
                currentRow.addView(btn, params)
            }
            root.addView(tableLayout)

            val statsTitle = TextView(activityContext).apply {
                text = "🏆 My Achievements & Stats"
                textSize = 14f
                setTextColor(Color.rgb(255, 204, 0))
                gravity = Gravity.CENTER
            }
            val statsParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(30)).apply {
                topMargin = dpToPx(15)
            }
            root.addView(statsTitle, statsParams)

            val achievementsView = TextView(activityContext).apply {
                text = "• Total Points: 1,425 PTS (Rank #12,400)\n• Mastered Games: 8 Games\n• Recent: Resident Evil 3 (Survivalist - Unlocked)"
                textSize = 11f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTERgit--version
                setBackgroundColor(Color.rgb(20, 20, 35))
                setPadding(dpToPx(10), dpToPx(10), dpToPx(10), dpToPx(10))
            }
            val achParams = LinearLayout.LayoutParams(dpToPx(350), dpToPx(75)).apply {
                topMargin = dpToPx(5)
            }
            root.addView(achievementsView, achParams)

            val logoutButton = Button(activityContext).apply {
                text = "LOGOUT"
                textSize = 11f
                isFocusable = true
                val normalBg = GradientDrawable().apply { setColor(Color.rgb(180, 40, 40)); cornerRadius = 12f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(255, 255, 0)); cornerRadius = 12f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
                setTextColor(Color.WHITE)
                setOnClickListener {
                    isRetroAchievementsLoggedIn = false
                    Toast.makeText(activityContext, "Logged out successfully", Toast.LENGTH_SHORT).show()
                    openRetroAchievementsLogin()
                }
            }
            val logoutParams = LinearLayout.LayoutParams(dpToPx(160), dpToPx(38)).apply {
                topMargin = dpToPx(12)
            }
            root.addView(logoutButton, logoutParams)

            val backButton = Button(activityContext).apply {
                text = "BACK TO SETTINGS"
                textSize = 11f
                isFocusable = true
                val normalBg = GradientDrawable().apply { setColor(Color.rgb(255, 140, 0)); cornerRadius = 14f }
                val focusedBg = GradientDrawable().apply { setColor(Color.rgb(0, 229, 255)); cornerRadius = 14f }
                background = StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_focused), focusedBg)
                    addState(intArrayOf(), normalBg)
                }
                setOnFocusChangeListener { _, _ -> setTextColor(Color.BLACK) }
                setTextColor(Color.BLACK)
                setOnClickListener { openSettings() }
            }
            val backParams = LinearLayout.LayoutParams(dpToPx(160), dpToPx(38)).apply {
                topMargin = dpToPx(8)
            }
            root.addView(backButton, backParams)

            scrollView.addView(root)
            setContentView(scrollView)
            logoutButton.requestFocus()
        }
    }
}