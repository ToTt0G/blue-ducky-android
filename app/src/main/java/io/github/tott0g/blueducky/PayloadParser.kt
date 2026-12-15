package io.github.tott0g.blueducky

/**
 * Target keyboard layout used when translating characters into HID key codes.
 *
 * The host operating system must use the same layout, otherwise typed characters
 * will be mis-mapped. [SWEDISH] maps the ISO-SE layout; [US] maps ANSI-US.
 */
enum class KeyboardLayout(val displayName: String) {
    SWEDISH("Swedish"),
    US("US");

    companion object {
        fun fromName(name: String?): KeyboardLayout =
            entries.firstOrNull { it.name == name } ?: SWEDISH
    }
}

/**
 * Parses automation scripts into a list of HID keyboard actions.
 *
 * Each HID keyboard report is 8 bytes:
 *   [0] Modifier byte
 *   [1] Reserved (always 0x00)
 *   [2] Keycode 1
 *   [3..7] Keycodes 2-6 (unused here, always 0x00)
 *
 * A "key press" is represented as two reports:
 *   1. The key-down report (modifier + keycode set)
 *   2. The key-up report (all zeros)
 */
object PayloadParser {

    // --- Modifier Masks ---
    private const val MOD_NONE: Byte    = 0x00
    private const val MOD_LCTRL: Byte   = 0x01
    private const val MOD_LSHIFT: Byte  = 0x02
    private const val MOD_LALT: Byte    = 0x04
    private const val MOD_LGUI: Byte    = 0x08  // Windows/Command key
    private const val MOD_RCTRL: Byte   = 0x10
    private const val MOD_RSHIFT: Byte  = 0x20
    private const val MOD_RALT: Byte   = 0x40
    private const val MOD_RGUI: Byte   = 0x80.toByte()

    // --- Special / Function Keycodes ---
    private val SPECIAL_KEYS: Map<String, Byte> = buildMap {
        put("ENTER", 0x28.toByte())
        put("RETURN", 0x28.toByte())
        put("ESCAPE", 0x29.toByte())
        put("ESC", 0x29.toByte())
        put("BACKSPACE", 0x2A.toByte())
        put("TAB", 0x2B.toByte())
        put("SPACE", 0x2C.toByte())
        put("CAPSLOCK", 0x39.toByte())
        put("F1", 0x3A.toByte())
        put("F2", 0x3B.toByte())
        put("F3", 0x3C.toByte())
        put("F4", 0x3D.toByte())
        put("F5", 0x3E.toByte())
        put("F6", 0x3F.toByte())
        put("F7", 0x40.toByte())
        put("F8", 0x41.toByte())
        put("F9", 0x42.toByte())
        put("F10", 0x43.toByte())
        put("F11", 0x44.toByte())
        put("F12", 0x45.toByte())
        put("PRINTSCREEN", 0x46.toByte())
        put("SCROLLLOCK", 0x47.toByte())
        put("PAUSE", 0x48.toByte())
        put("INSERT", 0x49.toByte())
        put("HOME", 0x4A.toByte())
        put("PAGEUP", 0x4B.toByte())
        put("DELETE", 0x4C.toByte())
        put("END", 0x4D.toByte())
        put("PAGEDOWN", 0x4E.toByte())
        put("RIGHT", 0x4F.toByte())
        put("RIGHTARROW", 0x4F.toByte())
        put("LEFT", 0x50.toByte())
        put("LEFTARROW", 0x50.toByte())
        put("DOWN", 0x51.toByte())
        put("DOWNARROW", 0x51.toByte())
        put("UP", 0x52.toByte())
        put("UPARROW", 0x52.toByte())
        put("NUMLOCK", 0x53.toByte())
        put("APP", 0x65.toByte())  // Application / Menu key
        put("MENU", 0x65.toByte())
        put("DEL", 0x4C.toByte())
        put("BREAK", 0x48.toByte())
        // Extra aliases (underscores are ignored for key names)
        put("BKSP", 0x2A.toByte())
        put("INS", 0x49.toByte())
        put("PRINTSCRN", 0x46.toByte())
        put("PRTSCN", 0x46.toByte())
        // Keypad usages (0x54-0x63) are inside our HID descriptor range (0x00-0x73)
        put("NUMPAD0", 0x62.toByte())
        put("NUMPAD1", 0x59.toByte())
        put("NUMPAD2", 0x5A.toByte())
        put("NUMPAD3", 0x5B.toByte())
        put("NUMPAD4", 0x5C.toByte())
        put("NUMPAD5", 0x5D.toByte())
        put("NUMPAD6", 0x5E.toByte())
        put("NUMPAD7", 0x5F.toByte())
        put("NUMPAD8", 0x60.toByte())
        put("NUMPAD9", 0x61.toByte())
        put("NUMPADDIVIDE", 0x54.toByte())
        put("NUMPADMULTIPLY", 0x55.toByte())
        put("NUMPADMINUS", 0x56.toByte())
        put("NUMPADPLUS", 0x57.toByte())
        put("NUMPADENTER", 0x58.toByte())
        put("NUMPADPERIOD", 0x63.toByte())
        put("KP0", 0x62.toByte())
        put("KP1", 0x59.toByte())
        put("KP2", 0x5A.toByte())
        put("KP3", 0x5B.toByte())
        put("KP4", 0x5C.toByte())
        put("KP5", 0x5D.toByte())
        put("KP6", 0x5E.toByte())
        put("KP7", 0x5F.toByte())
        put("KP8", 0x60.toByte())
        put("KP9", 0x61.toByte())
        put("KPSLASH", 0x54.toByte())
        put("KPASTERISK", 0x55.toByte())
        put("KPMINUS", 0x56.toByte())
        put("KPPLUS", 0x57.toByte())
        put("KPENTER", 0x58.toByte())
        put("KPDOT", 0x63.toByte())
        // Extended function keys supported by the HID descriptor (usage 0x68-0x73)
        for (i in 13..24) {
            put("F$i", (0x73 - (24 - i)).toByte())
        }
    }

    /** Key names ignore underscores, so PAGE_UP, DOWN_ARROW and NUM_LOCK work. */
    private fun normalizeKeyName(name: String): String = name.uppercase().replace("_", "")

    private fun specialKey(token: String): Byte? = SPECIAL_KEYS[normalizeKeyName(token)]

    // --- Modifier Keys (used with GUI, CTRL, SHIFT, ALT combos) ---
    private val MODIFIER_KEYS: Map<String, Byte> = mapOf(
        "CTRL"    to MOD_LCTRL,
        "CONTROL" to MOD_LCTRL,
        "SHIFT"   to MOD_LSHIFT,
        "ALT"     to MOD_LALT,
        "OPTION"  to MOD_LALT,
        "GUI"     to MOD_LGUI,
        "WINDOWS" to MOD_LGUI,
        "WIN"     to MOD_LGUI,
        "META"    to MOD_LGUI,
        "COMMAND" to MOD_LGUI,
        "CMD"     to MOD_LGUI,
        "RCTRL"   to MOD_RCTRL,
        "RCONTROL" to MOD_RCTRL,
        "RSHIFT"  to MOD_RSHIFT,
        "RALT"    to MOD_RALT,
        "RGUI"    to MOD_RGUI,
        "RWINDOWS" to MOD_RGUI,
        "RCOMMAND" to MOD_RGUI,
    )

    private fun baseLetterMap(): MutableMap<Char, Pair<Byte, Byte>> = buildMap {
        // Lowercase letters a-z (no modifier, keycodes 0x04-0x1D)
        for (c in 'a'..'z') {
            put(c, Pair(MOD_NONE, (0x04 + (c - 'a')).toByte()))
        }
        // Uppercase letters A-Z (SHIFT + lowercase keycode)
        for (c in 'A'..'Z') {
            put(c, Pair(MOD_LSHIFT, (0x04 + (c - 'A')).toByte()))
        }
        // Digits 1-9 (keycodes 0x1E-0x26), 0 = 0x27
        for (i in 1..9) {
            put(('0' + i), Pair(MOD_NONE, (0x1D + i).toByte()))
        }
        put('0', Pair(MOD_NONE, 0x27.toByte()))

        put(' ', returnKeyPair(mod = MOD_NONE, key = 0x2C))
        put('\n', returnKeyPair(mod = MOD_NONE, key = 0x28))  // Enter
        put('\r', returnKeyPair(mod = MOD_NONE, key = 0x28))
        put('\t', returnKeyPair(mod = MOD_NONE, key = 0x2B))  // Tab
    }.toMutableMap()

    private fun returnKeyPair(mod: Byte, key: Int): Pair<Byte, Byte> = Pair(mod, key.toByte())

    private val SWEDISH_CHAR_MAP: Map<Char, Pair<Byte, Byte>> = baseLetterMap().apply {
        // Swedish specific letters
        put('å', Pair(MOD_NONE, 0x2F.toByte())); put('Å', Pair(MOD_LSHIFT, 0x2F.toByte()))
        put('ä', Pair(MOD_NONE, 0x34.toByte())); put('Ä', Pair(MOD_LSHIFT, 0x34.toByte()))
        put('ö', Pair(MOD_NONE, 0x33.toByte())); put('Ö', Pair(MOD_LSHIFT, 0x33.toByte()))

        // Shifted number row on ISO-SE: !"#¤%&/()=
        put('!', Pair(MOD_LSHIFT, 0x1E.toByte())); put('"', Pair(MOD_LSHIFT, 0x1F.toByte())); put('@', Pair(MOD_RALT, 0x1F.toByte()))
        put('#', Pair(MOD_LSHIFT, 0x20.toByte())); put('£', Pair(MOD_RALT, 0x20.toByte()))
        put('¤', Pair(MOD_LSHIFT, 0x21.toByte())); put('$', Pair(MOD_RALT, 0x21.toByte()))
        put('%', Pair(MOD_LSHIFT, 0x22.toByte())); put('€', Pair(MOD_RALT, 0x22.toByte()))
        put('&', Pair(MOD_LSHIFT, 0x23.toByte()))
        put('/', Pair(MOD_LSHIFT, 0x24.toByte())); put('{', Pair(MOD_RALT, 0x24.toByte()))
        put('(', Pair(MOD_LSHIFT, 0x25.toByte())); put('[', Pair(MOD_RALT, 0x25.toByte()))
        put(')', Pair(MOD_LSHIFT, 0x26.toByte())); put(']', Pair(MOD_RALT, 0x26.toByte()))
        put('=', Pair(MOD_LSHIFT, 0x27.toByte())); put('}', Pair(MOD_RALT, 0x27.toByte()))

        // Key right of 0: + ? \
        put('+', Pair(MOD_NONE, 0x2D.toByte())); put('?', Pair(MOD_LSHIFT, 0x2D.toByte())); put('\\', Pair(MOD_RALT, 0x2D.toByte()))
        // Key right of +: ´ `
        put('´', Pair(MOD_NONE, 0x2E.toByte())); put('`', Pair(MOD_LSHIFT, 0x2E.toByte()))
        // Key right of å: ¨ ^ ~
        put('¨', Pair(MOD_NONE, 0x30.toByte())); put('^', Pair(MOD_LSHIFT, 0x30.toByte())); put('~', Pair(MOD_RALT, 0x30.toByte()))
        // Key right of ä: ' *
        put('\'', Pair(MOD_NONE, 0x31.toByte())); put('*', Pair(MOD_LSHIFT, 0x31.toByte()))
        // Key right of M: , ;
        put(',', Pair(MOD_NONE, 0x36.toByte())); put(';', Pair(MOD_LSHIFT, 0x36.toByte()))
        // Key right of ,: . :
        put('.', Pair(MOD_NONE, 0x37.toByte())); put(':', Pair(MOD_LSHIFT, 0x37.toByte()))
        // Key right of .: - _
        put('-', Pair(MOD_NONE, 0x38.toByte())); put('_', Pair(MOD_LSHIFT, 0x38.toByte()))
        // Key left of 1: § ½
        put('§', Pair(MOD_NONE, 0x35.toByte())); put('½', Pair(MOD_LSHIFT, 0x35.toByte()))
        // Key left of Z: < > |
        put('<', Pair(MOD_NONE, 0x64.toByte())); put('>', Pair(MOD_LSHIFT, 0x64.toByte())); put('|', Pair(MOD_RALT, 0x64.toByte()))
        // Key right of 0 on ISO-SE (0x27) already handled; key left of 1 handled.
    }

    private val US_CHAR_MAP: Map<Char, Pair<Byte, Byte>> = baseLetterMap().apply {
        // Shifted number row on ANSI-US: !@#$%^&*()
        put('!', Pair(MOD_LSHIFT, 0x1E.toByte()))
        put('@', Pair(MOD_LSHIFT, 0x1F.toByte()))
        put('#', Pair(MOD_LSHIFT, 0x20.toByte()))
        put('$', Pair(MOD_LSHIFT, 0x21.toByte()))
        put('%', Pair(MOD_LSHIFT, 0x22.toByte()))
        put('^', Pair(MOD_LSHIFT, 0x23.toByte()))
        put('&', Pair(MOD_LSHIFT, 0x24.toByte()))
        put('*', Pair(MOD_LSHIFT, 0x25.toByte()))
        put('(', Pair(MOD_LSHIFT, 0x26.toByte()))
        put(')', Pair(MOD_LSHIFT, 0x27.toByte()))

        put('-', Pair(MOD_NONE, 0x2D.toByte())); put('_', Pair(MOD_LSHIFT, 0x2D.toByte()))
        put('=', Pair(MOD_NONE, 0x2E.toByte())); put('+', Pair(MOD_LSHIFT, 0x2E.toByte()))
        put('[', Pair(MOD_NONE, 0x2F.toByte())); put('{', Pair(MOD_LSHIFT, 0x2F.toByte()))
        put(']', Pair(MOD_NONE, 0x30.toByte())); put('}', Pair(MOD_LSHIFT, 0x30.toByte()))
        put('\\', Pair(MOD_NONE, 0x31.toByte())); put('|', Pair(MOD_LSHIFT, 0x31.toByte()))
        put(';', Pair(MOD_NONE, 0x33.toByte())); put(':', Pair(MOD_LSHIFT, 0x33.toByte()))
        put('\'', Pair(MOD_NONE, 0x34.toByte())); put('"', Pair(MOD_LSHIFT, 0x34.toByte()))
        put('`', Pair(MOD_NONE, 0x35.toByte())); put('~', Pair(MOD_LSHIFT, 0x35.toByte()))
        put(',', Pair(MOD_NONE, 0x36.toByte())); put('<', Pair(MOD_LSHIFT, 0x36.toByte()))
        put('.', Pair(MOD_NONE, 0x37.toByte())); put('>', Pair(MOD_LSHIFT, 0x37.toByte()))
        put('/', Pair(MOD_NONE, 0x38.toByte())); put('?', Pair(MOD_LSHIFT, 0x38.toByte()))
    }

    /** Returns the character map for [layout]. */
    fun charMap(layout: KeyboardLayout): Map<Char, Pair<Byte, Byte>> = when (layout) {
        KeyboardLayout.SWEDISH -> SWEDISH_CHAR_MAP
        KeyboardLayout.US -> US_CHAR_MAP
    }

    /** Backwards-compatible accessor for the default (Swedish) layout. */
    private val CHAR_MAP: Map<Char, Pair<Byte, Byte>> get() = SWEDISH_CHAR_MAP

    /** Represents a single action derived from a parsed line */
    sealed class Action {
        data class KeyPress(val modifier: Byte, val keycode: Byte) : Action()
        data class Delay(val milliseconds: Long) : Action()
        data class DefaultDelay(val milliseconds: Long) : Action()
    }

    /** A non-fatal validation warning for the script editor. */
    data class ScriptIssue(val line: Int, val message: String)

    private const val MAX_REPEAT = 20_000
    private const val MAX_ACTIONS = 200_000

    /**
     * Parse a full script string into a flat ordered list of [Action]s.
     * Callers can then iterate and execute each action.
     */
    fun parse(
        script: String,
        layout: KeyboardLayout = KeyboardLayout.SWEDISH
    ): List<Action> = parseInternal(script, layout, depth = 0)

    private fun parseInternal(
        script: String,
        layout: KeyboardLayout,
        depth: Int,
        initialDefaultDelay: Long = 0L,
        initialStringDelay: Long = 0L
    ): List<Action> {
        val actions = mutableListOf<Action>()
        var defaultDelay = initialDefaultDelay
        var stringDelay = initialStringDelay
        var inRemBlock = false
        var lastLineActions: List<Action> = emptyList()
        val map = charMap(layout)

        for (rawLine in script.lines()) {
            val line = rawLine.trimStart()
            if (line.isBlank()) continue
            if (inRemBlock) {
                if (line.trim().equals("END_REM", ignoreCase = true)) inRemBlock = false
                continue
            }
            if (isComment(line.trimEnd())) continue

            val firstWhitespace = line.indexOfAny(charArrayOf(' ', '\t'))
            val command = (if (firstWhitespace == -1) line.trim() else line.substring(0, firstWhitespace)).uppercase()
            // Preserve both leading and trailing spaces after the single separator.
            val arg = if (firstWhitespace == -1) "" else line.substring(firstWhitespace + 1)

            if (command == "REM_BLOCK") {
                inRemBlock = true
                continue
            }

            val lineActions = mutableListOf<Action>()
            var isStringCommand = false
            when (command) {
                "DEFAULTDELAY", "DEFAULT_DELAY" -> {
                    defaultDelay = arg.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                }
                "STRING_DELAY" -> {
                    stringDelay = arg.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                }
                "DELAY" -> {
                    val ms = arg.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                    if (ms > 0) lineActions.add(Action.Delay(ms))
                }
                "STRING" -> {
                    isStringCommand = true
                    appendString(lineActions, arg, map, defaultDelay, stringDelay, layout)
                }
                "STRINGLN" -> {
                    isStringCommand = true
                    appendString(lineActions, arg, map, defaultDelay, stringDelay, layout)
                    lineActions.add(Action.KeyPress(MOD_NONE, SPECIAL_KEYS["ENTER"]!!))
                }
                "KEYCODE", "INJECT" -> {
                    val code = parseKeycodeArgument(arg)
                    if (code != null) {
                        lineActions.add(Action.KeyPress(code.first, code.second))
                    }
                }
                "REPEAT" -> {
                    val repeatArg = arg.trimStart()
                    val match = Regex("^(\\d+)(?:[ \\t]+(.*))?$").matchEntire(repeatArg)
                    if (match != null) {
                        val rawCount = match.groupValues[1].toLongOrNull() ?: 0L
                        if (rawCount >= 1L) {
                            val count = rawCount.coerceAtMost(MAX_REPEAT.toLong()).toInt()
                            val rest = match.groupValues[2]
                            val source = when {
                                rest.isNotEmpty() && depth < 6 ->
                                    parseInternal(rest, layout, depth + 1, defaultDelay, stringDelay)
                                rest.isEmpty() -> lastLineActions
                                else -> emptyList()
                            }
                            if (source.isNotEmpty()) {
                                val maxCount = (MAX_ACTIONS / source.size).coerceAtLeast(0)
                                repeat(count.coerceAtMost(maxCount)) {
                                    lineActions.addAll(source)
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Could be a combo like "GUI r", "CTRL ALT DELETE", "CTRL-ALT DELETE", or a special key.
                    // Unknown words reject the whole line rather than firing the remaining tokens.
                    lineActions.addAll(parseKeyCombo(line, map))
                }
            }

            // Apply default delay after every non-DELAY/non-STRING line that emitted actions.
            // REPEAT already carries the delays from the commands it repeats.
            if (defaultDelay > 0 && !isStringCommand &&
                command !in setOf("DELAY", "DEFAULTDELAY", "DEFAULT_DELAY", "STRING_DELAY", "REPEAT") &&
                lineActions.isNotEmpty()
            ) {
                lineActions.add(Action.Delay(defaultDelay))
            }

            if (actions.size + lineActions.size <= MAX_ACTIONS) {
                actions.addAll(lineActions)
            } else {
                actions.addAll(lineActions.take((MAX_ACTIONS - actions.size).coerceAtLeast(0)))
                break
            }
            if (lineActions.isNotEmpty() && command != "REPEAT") {
                lastLineActions = lineActions.toList()
            }
        }

        return actions
    }

    private fun isComment(line: String): Boolean {
        val upper = line.uppercase()
        return upper == "REM" || upper.startsWith("REM ") || upper.startsWith("REM\t") || line.startsWith("//")
    }

    private fun parseKeycodeArgument(arg: String): Pair<Byte, Byte>? {
        val tokens = arg.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.size != 1) return null
        val token = tokens[0]
        val value = try {
            when {
                token.startsWith("0x", ignoreCase = true) -> token.substring(2).toIntOrNull(16)
                else -> token.toIntOrNull()
            }
        } catch (_: NumberFormatException) {
            null
        } ?: return null
        if (value < 0 || value > 0xFFFF) return null
        val modifier = ((value ushr 8) and 0xFF).toByte()
        val keycode = (value and 0xFF).toByte()
        if ((keycode.toInt() and 0xFF) > 0x73) return null
        if (modifier == 0.toByte() && keycode == 0.toByte()) return null
        return Pair(modifier, keycode)
    }

    /**
     * Validate a script for the editor: flags unknown commands, bad timing
     * values, invalid explicit HID codes, unclosed comment blocks, REPEAT
     * problems, and characters the active layout cannot type.
     */
    fun validate(
        script: String,
        layout: KeyboardLayout = KeyboardLayout.SWEDISH
    ): List<ScriptIssue> = validateInternal(script, layout, depth = 0)

    private fun validateInternal(
        script: String,
        layout: KeyboardLayout,
        depth: Int
    ): List<ScriptIssue> {
        val issues = mutableListOf<ScriptIssue>()
        val map = charMap(layout)
        var inRemBlock = false
        var remBlockStartLine = 1
        var hasPreviousCommand = false

        for ((index, rawLine) in script.lines().withIndex()) {
            val lineNo = index + 1
            val line = rawLine.trimStart()
            if (line.isBlank()) continue
            if (inRemBlock) {
                if (line.trim().equals("END_REM", ignoreCase = true)) inRemBlock = false
                continue
            }
            if (isComment(line.trimEnd())) continue

            val firstWhitespace = line.indexOfAny(charArrayOf(' ', '\t'))
            val command = (if (firstWhitespace == -1) line.trim() else line.substring(0, firstWhitespace)).uppercase()
            val arg = if (firstWhitespace == -1) "" else line.substring(firstWhitespace + 1)

            when (command) {
                "REM_BLOCK" -> {
                    inRemBlock = true
                    remBlockStartLine = lineNo
                }
                "DEFAULTDELAY", "DEFAULT_DELAY", "STRING_DELAY", "DELAY" -> {
                    val ms = arg.trim().toLongOrNull()
                    if (ms == null || ms < 0) {
                        issues.add(ScriptIssue(lineNo, "$command expects a non-negative number of milliseconds"))
                    } else if (command == "DELAY") {
                        hasPreviousCommand = true
                    }
                }
                "STRING", "STRINGLN" -> {
                    val unsupported = arg.filter { it != '\r' && !map.containsKey(it) }.toSet()
                    if (unsupported.isNotEmpty()) {
                        issues.add(
                            ScriptIssue(
                                lineNo,
                                "Unsupported character(s) for ${layout.displayName}: ${unsupported.joinToString(" ")}"
                            )
                        )
                    }
                    hasPreviousCommand = true
                }
                "KEYCODE", "INJECT" -> {
                    if (parseKeycodeArgument(arg) == null) {
                        issues.add(ScriptIssue(lineNo, "$command expects one HID code like 0x04 or 0x0204 (max key 0x73)"))
                    } else {
                        hasPreviousCommand = true
                    }
                }
                "REPEAT" -> {
                    val repeatArg = arg.trimStart()
                    val match = Regex("^(\\d+)(?:[ \\t]+(.*))?$").matchEntire(repeatArg)
                    if (match == null) {
                        issues.add(ScriptIssue(lineNo, "REPEAT expects a positive count and optional command"))
                    } else {
                        val count = match.groupValues[1].toLongOrNull() ?: 0L
                        val rest = match.groupValues[2]
                        if (count < 1L) {
                            issues.add(ScriptIssue(lineNo, "REPEAT count must be at least 1"))
                        } else if (rest.isEmpty()) {
                            if (!hasPreviousCommand) {
                                issues.add(ScriptIssue(lineNo, "REPEAT has no previous command to repeat"))
                            }
                        } else if (depth < 6) {
                            val inlineIssues = validateInternal(rest, layout, depth + 1)
                            if (inlineIssues.isEmpty()) {
                                hasPreviousCommand = true
                            } else {
                                inlineIssues.forEach { issues.add(ScriptIssue(lineNo, "REPEAT: ${it.message}")) }
                            }
                        } else {
                            issues.add(ScriptIssue(lineNo, "REPEAT nesting is too deep"))
                        }
                    }
                }
                else -> {
                    if (parseKeyCombo(line, map).isEmpty()) {
                        issues.add(ScriptIssue(lineNo, "Unknown command or key: $command"))
                    } else {
                        hasPreviousCommand = true
                    }
                }
            }
        }
        if (inRemBlock) {
            issues.add(ScriptIssue(remBlockStartLine, "REM_BLOCK is missing END_REM"))
        }
        return issues
    }

    // PC/Windows/Linux Swedish: these keys are dead keys and need a trailing
    // SPACE to emit the standalone character.
    private val SWEDISH_DEAD_KEYS = setOf('´', '`', '¨', '^', '~')

    private fun appendString(
        actions: MutableList<Action>,
        text: String,
        map: Map<Char, Pair<Byte, Byte>>,
        defaultDelay: Long,
        stringDelay: Long,
        layout: KeyboardLayout
    ) {
        val chars = text.filter { it != '\r' }
        for ((index, ch) in chars.withIndex()) {
            val mapping = map[ch] ?: continue
            actions.add(Action.KeyPress(mapping.first, mapping.second))
            if (layout == KeyboardLayout.SWEDISH && ch in SWEDISH_DEAD_KEYS) {
                actions.add(Action.KeyPress(MOD_NONE, SPECIAL_KEYS["SPACE"]!!))
            }
            // Insert per-character delays between characters (not trailing after the last one)
            if (index < chars.lastIndex) {
                if (defaultDelay > 0) actions.add(Action.Delay(defaultDelay))
                if (stringDelay > 0) actions.add(Action.Delay(stringDelay))
            }
        }
    }

    /**
     * Parse a key combination line such as:
     *   "CTRL ALT DELETE"
     *   "CTRL-ALT DELETE"
     *   "GUI r"
     *   "SHIFT F10"
     *   "ENTER"
     *
     * Unknown tokens reject the entire line instead of silently pressing the
     * remaining tokens. This prevents prose like "Enter the code" from firing.
     */
    private fun parseKeyCombo(
        line: String,
        map: Map<Char, Pair<Byte, Byte>> = SWEDISH_CHAR_MAP
    ): List<Action> {
        val rawTokens = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (rawTokens.isEmpty()) return emptyList()

        val expanded = mutableListOf<String>()
        for (raw in rawTokens) {
            val upper = raw.uppercase()
            val isKnownModifier = MODIFIER_KEYS.containsKey(upper)
            val isKnownSpecial = specialKey(upper) != null
            val isSingleChar = raw.length == 1
            if (!isKnownModifier && !isKnownSpecial && !isSingleChar && raw.contains('-')) {
                val parts = raw.split('-')
                if (parts.size > 1 && parts.all { it.isNotEmpty() }) {
                    expanded.addAll(parts)
                } else {
                    expanded.add(raw)
                }
            } else {
                expanded.add(raw)
            }
        }

        var modifier: Byte = MOD_NONE
        var keycode: Byte = 0x00
        var keyCount = 0

        for (rawToken in expanded) {
            val token = rawToken.uppercase()
            val special = specialKey(token)
            when {
                MODIFIER_KEYS.containsKey(token) -> {
                    modifier = (modifier.toInt() or MODIFIER_KEYS[token]!!.toInt()).toByte()
                }
                special != null -> {
                    if (keyCount > 0) return emptyList()
                    keycode = special
                    keyCount++
                }
                rawToken.length == 1 -> {
                    val ch = rawToken[0]
                    val mapping = map[ch] ?: map[ch.lowercaseChar()] ?: map[ch.uppercaseChar()]
                        ?: return emptyList()
                    // For letters, a single-character key token is the physical key;
                    // modifiers come from explicit CTRL/SHIFT/ALT/GUI tokens.
                    if (ch.isLetter()) {
                        keycode = map[ch.lowercaseChar()]?.second ?: mapping.second
                    } else {
                        keycode = mapping.second
                        modifier = (modifier.toInt() or mapping.first.toInt()).toByte()
                    }
                    keyCount++
                }
                else -> return emptyList()
            }
        }

        if (keyCount > 1) return emptyList()
        return if (keycode != 0x00.toByte() || modifier != MOD_NONE) {
            listOf(Action.KeyPress(modifier, keycode))
        } else {
            emptyList()
        }
    }

    /**
     * Convert a KeyPress action into two raw 8-byte HID reports:
     *   report[0] = key-down (modifier + keycode)
     *   report[1] = key-up   (all zeros)
     */
    fun toHidReports(keyPress: Action.KeyPress): List<ByteArray> {
        val keyDown = ByteArray(8).also {
            it[0] = keyPress.modifier
            it[1] = 0x00
            it[2] = keyPress.keycode
        }
        val keyUp = ByteArray(8)  // all zeros = key release
        return listOf(keyDown, keyUp)
    }

    /**
     * Helper to wrap raw text into valid automation script commands.
     * If the text already looks like a script, it returns it unmodified.
     * Command matching uses exact first tokens so prose like "Enter the code"
     * or "Escape plan" is safely wrapped as STRING text.
     */
    fun rawTextToDuckyScript(raw: String): String {
        val normalized = raw.replace("\r\n", "\n").replace('\r', '\n')
        val lines = normalized.split("\n")
        val scriptCommands = setOf(
            "STRING", "STRINGLN", "DELAY", "DEFAULTDELAY", "DEFAULT_DELAY",
            "STRING_DELAY", "REM", "REM_BLOCK", "END_REM", "KEYCODE", "INJECT"
        )

        fun looksLikeScriptLine(line: String): Boolean {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return false
            if (trimmed.startsWith("//")) return true
            val tokens = trimmed.split(Regex("\\s+"))
            val firstToken = tokens.first().uppercase()
            if (firstToken in scriptCommands) return true
            if (firstToken == "REPEAT" && Regex("^\\d+(\\s+.*)?$").matches(trimmed.substringAfter(' ').trim())) {
                return true
            }
            // Don't treat a bare single character line ("I", "a", "1") as a script combo;
            // require an actual special key or a multi-token/dashed combo.
            val isSpecialKeyLine = tokens.size == 1 && specialKey(tokens[0]) != null
            val hasStructure = tokens.size > 1 || tokens.any { it.length > 1 && it.contains('-') }
            return isSpecialKeyLine || (hasStructure && parseKeyCombo(trimmed, SWEDISH_CHAR_MAP).isNotEmpty())
        }

        // Only treat the whole input as an existing script when every non-blank
        // line looks like a script line. A single prose line starting with a
        // command word should not prevent the rest from being converted.
        val nonBlankLines = lines.filter { it.isNotBlank() }
        if (nonBlankLines.isNotEmpty() && nonBlankLines.all { looksLikeScriptLine(it) }) return raw

        val commands = mutableListOf<String>()
        for ((i, line) in lines.withIndex()) {
            if (line.isNotEmpty()) {
                commands.add("STRING $line")
            }
            if (i < lines.lastIndex) {
                commands.add("ENTER")
            }
        }
        return commands.joinToString("\n")
    }
}
