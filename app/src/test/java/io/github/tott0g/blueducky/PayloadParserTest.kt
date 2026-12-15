package io.github.tott0g.blueducky

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PayloadParserTest {

    private fun keyPresses(actions: List<PayloadParser.Action>) =
        actions.filterIsInstance<PayloadParser.Action.KeyPress>()

    @Test
    fun `us layout maps letters and shifted symbols`() {
        val actions = PayloadParser.parse("STRING Hi!", KeyboardLayout.US)
        val keys = keyPresses(actions)
        assertEquals(3, keys.size)
        assertEquals(0x02.toByte(), keys[0].modifier)
        assertEquals(0x0B.toByte(), keys[0].keycode)
        assertEquals(0x00.toByte(), keys[1].modifier)
        assertEquals(0x0C.toByte(), keys[1].keycode)
        assertEquals(0x02.toByte(), keys[2].modifier)
        assertEquals(0x1E.toByte(), keys[2].keycode)
    }

    @Test
    fun `swedish layout maps nordic letters and altgr symbols`() {
        val actions = PayloadParser.parse("STRING åäö@", KeyboardLayout.SWEDISH)
        val keys = keyPresses(actions)
        assertEquals(4, keys.size)
        assertEquals(0x2F.toByte(), keys[0].keycode)
        assertEquals(0x34.toByte(), keys[1].keycode)
        assertEquals(0x33.toByte(), keys[2].keycode)
        assertEquals(0x40.toByte(), keys[3].modifier)
        assertEquals(0x1F.toByte(), keys[3].keycode)
    }

    @Test
    fun `us and swedish layouts differ for at sign`() {
        val us = keyPresses(PayloadParser.parse("STRING @", KeyboardLayout.US)).single()
        val se = keyPresses(PayloadParser.parse("STRING @", KeyboardLayout.SWEDISH)).single()
        assertEquals(0x02.toByte(), us.modifier)
        assertEquals(0x40.toByte(), se.modifier)
        assertEquals(us.keycode, se.keycode)
    }

    @Test
    fun `comments and blank lines are ignored`() {
        val script = "REM a comment\n// another\n\nSTRING ok\nREMOVE\n"
        val actions = PayloadParser.parse(script, KeyboardLayout.US)
        // REMOVE is not a comment and produces no recognized key actions.
        assertEquals(2, keyPresses(actions).size)
    }

    @Test
    fun `default delay applies between string chars and after commands`() {
        val script = "DEFAULTDELAY 100\nSTRING ab\nENTER"
        val actions = PayloadParser.parse(script, KeyboardLayout.US)
        assertEquals(5, actions.size)
        assertTrue(actions[0] is PayloadParser.Action.KeyPress)
        assertEquals(PayloadParser.Action.Delay(100), actions[1])
        assertTrue(actions[2] is PayloadParser.Action.KeyPress)
        assertEquals(0x28.toByte(), (actions[3] as PayloadParser.Action.KeyPress).keycode)
        assertEquals(PayloadParser.Action.Delay(100), actions[4])
    }

    @Test
    fun `stringln appends enter`() {
        val actions = PayloadParser.parse("STRINGLN hi", KeyboardLayout.US)
        val keys = keyPresses(actions)
        assertEquals(3, keys.size)
        assertEquals(0x28.toByte(), keys.last().keycode)
    }

    @Test
    fun `key combos combine modifiers and keycodes`() {
        val guiR = keyPresses(PayloadParser.parse("GUI r", KeyboardLayout.US)).single()
        assertEquals(0x08.toByte(), guiR.modifier)
        assertEquals(0x15.toByte(), guiR.keycode)

        val ctrlAltDel = keyPresses(PayloadParser.parse("CTRL ALT DELETE", KeyboardLayout.US)).single()
        assertEquals(0x05.toByte(), ctrlAltDel.modifier)
        assertEquals(0x4C.toByte(), ctrlAltDel.keycode)

        val shiftF10 = keyPresses(PayloadParser.parse("SHIFT F10", KeyboardLayout.US)).single()
        assertEquals(0x02.toByte(), shiftF10.modifier)
        assertEquals(0x43.toByte(), shiftF10.keycode)
    }

    @Test
    fun `special keys and extended function keys are supported`() {
        val enter = keyPresses(PayloadParser.parse("ENTER", KeyboardLayout.US)).single()
        assertEquals(0x28.toByte(), enter.keycode)

        val f13 = keyPresses(PayloadParser.parse("F13", KeyboardLayout.US)).single()
        val f24 = keyPresses(PayloadParser.parse("F24", KeyboardLayout.US)).single()
        assertEquals(0x68.toByte(), f13.keycode)
        assertEquals(0x73.toByte(), f24.keycode)

        val unknown = PayloadParser.parse("NOTAKEY", KeyboardLayout.US)
        assertTrue(unknown.isEmpty())
    }

    @Test
    fun `unknown combo tokens reject the whole line`() {
        assertTrue(PayloadParser.parse("WAIT 5", KeyboardLayout.US).isEmpty())
        assertTrue(PayloadParser.parse("Enter the code", KeyboardLayout.US).isEmpty())
        assertTrue(PayloadParser.parse("GUI UPARROW THING", KeyboardLayout.US).isEmpty())

        val dashed = keyPresses(PayloadParser.parse("CTRL-ALT DELETE", KeyboardLayout.US)).single()
        assertEquals(0x05.toByte(), dashed.modifier)
        assertEquals(0x4C.toByte(), dashed.keycode)

        val arrow = keyPresses(PayloadParser.parse("GUI UPARROW", KeyboardLayout.US)).single()
        assertEquals(0x08.toByte(), arrow.modifier)
        assertEquals(0x52.toByte(), arrow.keycode)

        assertEquals(0x4C.toByte(), keyPresses(PayloadParser.parse("DEL", KeyboardLayout.US)).single().keycode)
        assertEquals(0x48.toByte(), keyPresses(PayloadParser.parse("BREAK", KeyboardLayout.US)).single().keycode)
    }

    @Test
    fun `swedish dead keys emit a trailing space`() {
        val keys = keyPresses(PayloadParser.parse("STRING ~", KeyboardLayout.SWEDISH))
        assertEquals(2, keys.size)
        assertEquals(0x40.toByte(), keys[0].modifier)
        assertEquals(0x30.toByte(), keys[0].keycode)
        assertEquals(0x2C.toByte(), keys[1].keycode)

        val usKeys = keyPresses(PayloadParser.parse("STRING ~", KeyboardLayout.US))
        assertEquals(1, usKeys.size)
        assertEquals(0x02.toByte(), usKeys[0].modifier)
    }

    @Test
    fun `string preserves trailing spaces`() {
        val keys = keyPresses(PayloadParser.parse("STRING cd ", KeyboardLayout.US))
        assertEquals(3, keys.size)
        assertEquals(0x2C.toByte(), keys.last().keycode)
    }

    @Test
    fun `toHidReports builds key down and key up frames`() {
        val reports = PayloadParser.toHidReports(
            PayloadParser.Action.KeyPress(0x02, 0x04)
        )
        assertEquals(2, reports.size)
        assertEquals(8, reports[0].size)
        assertEquals(8, reports[1].size)
        assertArrayEquals(
            byteArrayOf(0x02, 0x00, 0x04, 0, 0, 0, 0, 0),
            reports[0]
        )
        assertArrayEquals(ByteArray(8), reports[1])
    }

    @Test
    fun `raw text conversion wraps lines and preserves existing scripts`() {
        assertEquals(
            "STRING hello\nENTER\nSTRING world",
            PayloadParser.rawTextToDuckyScript("hello\nworld")
        )
        val existing = "DELAY 100\nSTRING hi"
        assertEquals(existing, PayloadParser.rawTextToDuckyScript(existing))
    }

    @Test
    fun `raw text conversion does not treat prose as commands`() {
        val prose = "Enter the code\nEscape plan\nRemember this\nTable of contents"
        assertEquals(
            "STRING Enter the code\nENTER\nSTRING Escape plan\nENTER\nSTRING Remember this\nENTER\nSTRING Table of contents",
            PayloadParser.rawTextToDuckyScript(prose)
        )
    }

    @Test
    fun `extra key aliases and keypad keys resolve`() {
        assertEquals(0x4B.toByte(), keyPresses(PayloadParser.parse("PAGE_UP", KeyboardLayout.US)).single().keycode)
        assertEquals(0x51.toByte(), keyPresses(PayloadParser.parse("DOWN_ARROW", KeyboardLayout.US)).single().keycode)
        assertEquals(0x53.toByte(), keyPresses(PayloadParser.parse("NUM_LOCK", KeyboardLayout.US)).single().keycode)
        assertEquals(0x2A.toByte(), keyPresses(PayloadParser.parse("BKSP", KeyboardLayout.US)).single().keycode)
        assertEquals(0x46.toByte(), keyPresses(PayloadParser.parse("PRTSCN", KeyboardLayout.US)).single().keycode)
        assertEquals(0x62.toByte(), keyPresses(PayloadParser.parse("NUMPAD0", KeyboardLayout.US)).single().keycode)
        assertEquals(0x54.toByte(), keyPresses(PayloadParser.parse("KP_SLASH", KeyboardLayout.US)).single().keycode)
        val rc = keyPresses(PayloadParser.parse("RCONTROL c", KeyboardLayout.US)).single()
        assertEquals(0x10.toByte(), rc.modifier)
        assertEquals(0x06.toByte(), rc.keycode)
    }

    @Test
    fun `repeat repeats last line or inline command`() {
        val legacy = keyPresses(PayloadParser.parse("STRING a\nREPEAT 3", KeyboardLayout.US))
        assertEquals(4, legacy.size)
        val inline = keyPresses(PayloadParser.parse("REPEAT 3 ENTER", KeyboardLayout.US))
        assertEquals(3, inline.size)
        assertEquals(0x28.toByte(), inline.first().keycode)
    }

    @Test
    fun `string delay and explicit keycode are supported`() {
        val delayed = PayloadParser.parse("STRING_DELAY 50\nSTRING ab", KeyboardLayout.US)
        assertEquals(3, delayed.size)
        assertEquals(PayloadParser.Action.Delay(50), delayed[1])

        val a = keyPresses(PayloadParser.parse("KEYCODE 0x04", KeyboardLayout.US)).single()
        assertEquals(0x00.toByte(), a.modifier)
        assertEquals(0x04.toByte(), a.keycode)

        val shiftA = keyPresses(PayloadParser.parse("INJECT 0x0204", KeyboardLayout.US)).single()
        assertEquals(0x02.toByte(), shiftA.modifier)
        assertEquals(0x04.toByte(), shiftA.keycode)
    }

    @Test
    fun `rem block comments are skipped`() {
        val script = "REM_BLOCK\nGUI r\nSTRING nope\nEND_REM\nENTER"
        val keys = keyPresses(PayloadParser.parse(script, KeyboardLayout.US))
        assertEquals(1, keys.size)
        assertEquals(0x28.toByte(), keys.single().keycode)
    }

    @Test
    fun `validation reports unknown commands and unmappable chars`() {
        val issues = PayloadParser.validate("STRING é\nWAIT 5\nDELAY abc", KeyboardLayout.US)
        assertEquals(3, issues.size)
        assertEquals(1, issues[0].line)
        assertEquals(2, issues[1].line)
        assertEquals(3, issues[2].line)
        assertTrue(PayloadParser.validate("STRING hi\nREPEAT 2\nKEYCODE 0x04", KeyboardLayout.US).isEmpty())
    }

    @Test
    fun `repeat zero is rejected and inline repeat keeps delays`() {
        assertTrue(PayloadParser.parse("STRING a\nREPEAT 0", KeyboardLayout.US).let { keyPresses(it).size } == 1)
        assertTrue(PayloadParser.parse("REPEAT 0 ENTER", KeyboardLayout.US).isEmpty())

        val delayed = PayloadParser.parse("DEFAULTDELAY 50\nREPEAT 2 ENTER", KeyboardLayout.US)
        assertEquals(4, delayed.size)
        assertTrue(delayed[0] is PayloadParser.Action.KeyPress)
        assertEquals(PayloadParser.Action.Delay(50), delayed[1])
        assertEquals(PayloadParser.Action.Delay(50), delayed[3])
    }

    @Test
    fun `validation catches repeat delay remblock and keycode edge cases`() {
        val issues = PayloadParser.validate(
            "REPEAT 2\nREPEAT 0 ENTER\nREPEAT 2 BOGUS\nDELAY -5\nKEYCODE 0x80\nKEYCODE 0x04 extra\nREM_BLOCK\nENTER",
            KeyboardLayout.US
        )
        assertTrue(issues.any { it.line == 1 })
        assertTrue(issues.any { it.line == 2 })
        assertTrue(issues.any { it.line == 3 })
        assertTrue(issues.any { it.line == 4 })
        assertTrue(issues.any { it.line == 5 })
        assertTrue(issues.any { it.line == 6 })
        assertTrue(issues.any { it.line == 7 && it.message.contains("END_REM") })
    }

    @Test
    fun `plain text single character lines are wrapped`() {
        assertEquals("STRING a\nENTER\nSTRING I", PayloadParser.rawTextToDuckyScript("a\nI"))
    }

    @Test
    fun `leading whitespace is preserved after string command`() {
        val keys = keyPresses(PayloadParser.parse("STRING   indented", KeyboardLayout.US))
        assertEquals(10, keys.size)
        assertEquals(0x2C.toByte(), keys[0].keycode)
        assertEquals(0x2C.toByte(), keys[1].keycode)
        assertEquals(0x0C.toByte(), keys[2].keycode) // i
    }

    @Test
    fun `consecutive bare repeat does not compound previous repeat`() {
        val keys = keyPresses(PayloadParser.parse("STRING a\nREPEAT 2\nREPEAT 2", KeyboardLayout.US))
        assertEquals(5, keys.size)
    }

    @Test
    fun `mixed prose with command words is converted`() {
        val result = PayloadParser.rawTextToDuckyScript("STRING is fun\nhello")
        assertTrue(result.startsWith("STRING STRING is fun"))
        assertTrue(result.contains("STRING hello"))
    }

    @Test
    fun `out of range keycode is rejected and flagged`() {
        assertTrue(PayloadParser.parse("KEYCODE 0x80", KeyboardLayout.US).isEmpty())
        val issues = PayloadParser.validate("KEYCODE 0x80", KeyboardLayout.US)
        assertEquals(1, issues.size)
    }

    @Test
    fun `layout parsing falls back to swedish`() {
        assertEquals(KeyboardLayout.SWEDISH, KeyboardLayout.fromName(null))
        assertEquals(KeyboardLayout.SWEDISH, KeyboardLayout.fromName("bogus"))
        assertEquals(KeyboardLayout.US, KeyboardLayout.fromName("US"))
    }
}
