package com.kingzcheung.xime.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** 用户 11-22：「语言与方案」里有仓颉、注音，键盘的方案面板里没有。两边必须列同一份方案。 */
class SchemaPickingTest {
    private fun info(id: String) = SchemaInfo(id, id, "", "", "")
    private val enabled = listOf("rime_ice", "t9_pinyin", "double_pinyin_flypy")
    private val installed = (enabled + listOf("wubi86", "cyime_cangjie", "cyime_quick", "cyime_zhuyin", "stroke", "my_import"))
        .map(::info)

    @Before fun builtInLayouts() {
        KeysConfigHelper.clearSchemaBindingsForTest()
        InputProfiles.updateInstalled(emptyList())
    }

    /** 只额外列出当前九键/小鹤配对的另一项供一键启用；其他关闭的方案仍不列。 */
    @Test fun onlyThePairedT9OrFlypySchemeIsShownWhenDisabled() {
        val ids = SchemaPicking.offered(installed, enabled).map { it.schemaId }
        assertEquals(enabled.sorted(), ids.sorted())

        val t9Only = SchemaPicking.offered(installed, enabled - "double_pinyin_flypy").map { it.schemaId }
        assertTrue("九键当前启用时，应能一键启用小鹤双拼", "double_pinyin_flypy" in t9Only)
        assertFalse("其他关闭的五笔仍不列", "wubi86" in t9Only)

        val flypyOnly = SchemaPicking.offered(installed, listOf("double_pinyin_flypy")).map { it.schemaId }
        assertTrue("小鹤双拼当前启用时，应能一键切回九键", "t9_pinyin" in flypyOnly)
        assertFalse("其他关闭的仓颉仍不列", "cyime_cangjie" in flypyOnly)
    }

    @Test fun keyboardPanelAndSettingsShowTheSameSchemeRow() {
        // 设置页：装着的全部方案 + 启用列表。键盘：服务给的启用方案，另读装着的和启用列表。
        val settings = SchemaPicking.offered(installed, enabled)
        val service = installed.filter { it.schemaId in enabled }
        val keyboard = SchemaPicking.offered((service + installed).distinctBy { it.schemaId }, enabled + service.map { it.schemaId })
        for (current in listOf("rime_ice", "t9_pinyin", "double_pinyin_flypy")) {
            assertEquals(current, SchemaPicking.schemeRow(settings, info(current)).map { it.schemaId },
                SchemaPicking.schemeRow(keyboard, info(current)).map { it.schemaId })
        }
    }

    /** 用户 11-23：九键下面列出五笔，点了打不了字。方案一行只列这个布局上真能打字的。 */
    @Test fun schemeRowOnlyListsSchemesTypableOnTheCurrentLayout() {
        val offered = SchemaPicking.offered(installed, installed.map { it.schemaId } - "my_import")
        // 26 键：拼音、双拼、五笔、仓颉都能打；注音（大千）、笔画（笔画键盘）、九键拼音不在这一行，从布局一行进。
        val row = SchemaPicking.schemeRow(offered, info("rime_ice")).map { it.schemaId }
        assertTrue(row.toString(), row.containsAll(listOf("rime_ice", "double_pinyin_flypy", "wubi86", "cyime_cangjie", "cyime_quick")))
        assertTrue(row.toString(), row.none { it in listOf("cyime_zhuyin", "stroke", "t9_pinyin") })
        // These fixtures use the default 26-key profile. Verify the cross-layout bridge is exposed,
        // without assuming the fixture's T9 schema already carries its runtime 9-key profile.
        val t9Row = SchemaPicking.schemeRow(offered, info("t9_pinyin")).map { it.schemaId }
        assertTrue(t9Row.toString(), t9Row.containsAll(listOf("t9_pinyin", "double_pinyin_flypy")))
        val flypyRow = SchemaPicking.schemeRow(offered, info("double_pinyin_flypy")).map { it.schemaId }
        assertTrue(flypyRow.toString(), flypyRow.containsAll(listOf("double_pinyin_flypy", "t9_pinyin")))
        assertEquals(listOf("cyime_zhuyin"), SchemaPicking.schemeRow(offered, info("cyime_zhuyin")).map { it.schemaId })
        assertEquals(listOf("stroke"), SchemaPicking.schemeRow(offered, info("stroke")).map { it.schemaId })
        // 每一张卡片都能在当前布局上打：卡片对应的布局里有当前布局。
        for (current in offered) {
            val layoutId = current.profile.layout.id
            for (entry in SchemaPicking.schemeRow(offered, current))
                assertTrue("${current.schemaId} 的方案行里 ${entry.schemaId} 不能在 $layoutId 上打",
                    entry.schemaId == current.schemaId || InputProfileSelection.offers(entry, layoutId, offered) ||
                        (current.schemaId == "t9_pinyin" && entry.schemaId == "double_pinyin_flypy") ||
                        (current.schemaId == "double_pinyin_flypy" && entry.schemaId == "t9_pinyin"))
        }
    }

    /** 平板 11-23：新打开的五笔86、仓颉速成插到导入的小鹤音形前面。新打开的排在已打开的最后，别的先后不动。 */
    @Test fun newlyEnabledSchemesGoAfterTheOnesAlreadyOn() {
        val full = listOf("rime_ice", "wubi86", "t9_pinyin", "cyime_quick", "flypy", "stroke")
        val before = listOf("rime_ice", "t9_pinyin", "flypy")
        assertEquals(listOf("rime_ice", "t9_pinyin", "flypy", "wubi86", "cyime_quick", "stroke"),
            InputModes.orderWithNewLast(InputModes.orderWithNewLast(full, before, listOf("wubi86")),
                before + "wubi86", listOf("cyime_quick")))
        assertEquals("已经打开的不动", full, InputModes.orderWithNewLast(full, before, listOf("flypy")))
    }
}
