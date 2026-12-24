package com.kingzcheung.xime.ui.settings

import com.kingzcheung.xime.ui.keyboard.HardwareToolbarButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import com.kingzcheung.xime.ui.i18n.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kingzcheung.xime.settings.HardwareArrowKeys
import com.kingzcheung.xime.settings.HardwareCandidateMode
import com.kingzcheung.xime.settings.HardwareKeyboardPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardwareKeyboardSettingsContent(onBack: () -> Unit) {
    val context = LocalContext.current
    var options by remember { mutableStateOf(HardwareKeyboardPreferences.read(context)) }
    fun save(key: String, value: Boolean) {
        HardwareKeyboardPreferences.set(context, key, value)
        options = HardwareKeyboardPreferences.read(context)
    }
    KeyboardSettingsScaffold("物理键盘", onBack, preview = true,
        example = com.kingzcheung.xime.keyboard.KeyboardPanelLaunch.Example.Hardware) { modifier ->
        Column(
            modifier.settingsVerticalScroll()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsSection(title = "语言切换") {
                HardwareOption("Ctrl + 空格", "依次切换已启用的语言", options.ctrlSpace) { save("ctrl_space", it) }
                SettingsRowDivider()
                HardwareOption("单独轻按 Shift", "在当前语言和英文之间切换", options.shiftTap) { save("shift_tap", it) }
            }

            Column(Modifier.settingsSearchAnchor("工具快捷键")) {
                SettingsSection(title = "工具快捷键") {
                    HardwareOption("Ctrl / Alt 组合键", "关闭后，由当前应用处理组合键", options.toolShortcuts,
                        help = "关闭后，Ctrl、Alt 组合键交回当前应用处理。\n\n常用组合键：Ctrl + . 切换标点，Ctrl + 回车发送，Alt + V 打开剪贴板，Alt + H 语音输入，SYM 键切换符号页。") {
                        save("tool_shortcuts", it)
                    }
                }
            }

            SettingsSection(title = "候选翻页") {
                HardwareArrowKeysOption(options.arrowKeys) {
                    HardwareKeyboardPreferences.setArrowKeys(context, it)
                    options = HardwareKeyboardPreferences.read(context)
                }
                SettingsRowDivider()
                CandidatePageOption("减号和等号", "− 上一页 / = 下一页", "page_minus_equals", options.pageMinusEquals) {
                    save("page_minus_equals", it)
                }
                SettingsRowDivider()
                CandidatePageOption("中括号", "[ 上一页 / ] 下一页", "page_brackets", options.pageBrackets) {
                    save("page_brackets", it)
                }
                SettingsRowDivider()
                CandidatePageOption("逗号和句号", ", 上一页 / . 下一页（含 < / >）", "page_comma_period", options.pageCommaPeriod) {
                    save("page_comma_period", it)
                }
                SettingsNote("组词时按 Shift + Delete / Backspace 删除或降权高亮候选，3 秒内可撤销；长按或右键候选可固定、拆词或忘记。",
                    Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 12.dp))
            }

            val screenKeyboardNote = if (options.showScreenKeyboard) "已开启显示屏幕键盘，不显示独立候选窗与悬浮工具栏" else null

            SettingsSection(title = "候选窗口") {
                CandidateWindowModeOption(options.candidateMode, lockMessage = screenKeyboardNote) { mode ->
                    HardwareKeyboardPreferences.setCandidateMode(context, mode)
                    options = HardwareKeyboardPreferences.read(context)
                }
                if (!options.showScreenKeyboard && options.candidateMode == HardwareCandidateMode.FIXED_BOTTOM) {
                    SettingsRowDivider()
                    HardwareOption("底部候选", "候选栏与屏幕等宽", options.bottomBar) { save("bottom_bar", it) }
                    Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                        BottomCandidatesLegend(options.bottomBar)
                    }
                }
                SettingsRowDivider()
                HardwareOption("在候选窗显示联想词", "联想词和补全词与候选同一窗口",
                    options.associationInWindow,
                    lockMessage = screenKeyboardNote,
                    help = "组词候选、联想词和英文补全统一在同一候选窗显示；关闭后联想词在悬浮工具栏显示。") {
                    save("association_in_window", it)
                }
                SettingsRowDivider()
                HardwareOption("自动避开输入区域", "自动调整位置，避免遮挡正在输入的文字", options.avoidEditor,
                    lockMessage = screenKeyboardNote) { save("avoid_editor", it) }
            }

            val fixedNote = options.fixedEdge?.let { "工具栏已固定在${it.label}，此选项不可用" }
            val hiddenNote = screenKeyboardNote ?: if (options.showToolbar) null else "工具栏已隐藏，此选项不可用"

            SettingsSection(title = "悬浮工具栏") {
                HardwareOption("显示屏幕键盘", "连接物理键盘时仍显示完整屏幕键盘", options.showScreenKeyboard) {
                    save("show_screen_keyboard", it)
                }
                SettingsRowDivider()
                HardwareOption("显示工具栏", "关闭后仅在输入时显示候选窗，快捷键仍可使用", options.showToolbar,
                    lockMessage = screenKeyboardNote) {
                    save("show_toolbar", it)
                }
                SettingsRowDivider()
                FloatingBarEdgeOption(options.fixedEdge, lockMessage = hiddenNote) {
                    HardwareKeyboardPreferences.setFixedEdge(context, it)
                    options = HardwareKeyboardPreferences.read(context)
                }
                SettingsRowDivider()
                HardwareOption("靠边停靠", "将工具栏拖至屏幕边缘时自动停靠", options.dockAtEdge,
                    lockMessage = hiddenNote ?: fixedNote) { save("dock_edge", it) }
                SettingsRowDivider()
                HardwareOption("锁定工具栏位置", "锁定后无法拖动工具栏", options.lockPosition,
                    lockMessage = hiddenNote ?: fixedNote) { save("lock_position", it) }
                SettingsNote(if (options.lockPosition || options.fixedEdge != null) "长按语言键可选择语言。" else "工具栏可拖动，长按语言键可选择语言。",
                    Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 12.dp))
            }

            SettingsSection(title = "工具栏按钮") {
                HardwareOption("展开工具栏", "显示全部已启用按钮与自定义符号", options.toolbarExpanded,
                    lockMessage = hiddenNote,
                    help = "也可点工具栏上的 ⋯ / ‹ 切换展开与收起。") {
                    save("toolbar_expanded", it)
                }
                SettingsRowDivider()
                HardwareOption("中英文标点", "显示 °，/ ., 标点切换按钮", options.toolbarPunctuation,
                    lockMessage = hiddenNote) { save("toolbar_punctuation", it) }
                SettingsRowDivider()
                HardwareOption("表情", "显示表情按钮", options.toolbarEmoji,
                    lockMessage = hiddenNote) { save(HardwareToolbarButton.EMOJI.key, it) }
                SettingsRowDivider()
                HardwareOption("剪贴板", "显示剪贴板按钮", options.toolbarClipboard,
                    lockMessage = hiddenNote) { save(HardwareToolbarButton.CLIPBOARD.key, it) }
                SettingsRowDivider()
                HardwareOption("语音", "显示语音按钮", options.toolbarVoice,
                    lockMessage = hiddenNote) { save(HardwareToolbarButton.VOICE.key, it) }
                SettingsRowDivider()
                HardwareOption("手写", "显示手写按钮，可切换至公式输入", options.toolbarHandwriting,
                    lockMessage = hiddenNote) { save(HardwareToolbarButton.HANDWRITING.key, it) }
                SettingsRowDivider()
                HardwareOption("设置按钮", "显示设置齿轮按钮", options.toolbarSettings,
                    lockMessage = hiddenNote) { save(HardwareToolbarButton.SETTINGS.key, it) }
                SettingsRowDivider()
                HardwareCustomSymbolsCard(
                    symbols = options.toolbarSymbols,
                    lockMessage = hiddenNote,
                    onChange = { next ->
                        HardwareKeyboardPreferences.setToolbarSymbols(context, next)
                        options = HardwareKeyboardPreferences.read(context)
                    },
                )
                SettingsRowDivider()
                HardwareOption("收起时保留自定义符号", "工具栏收起时仍显示已添加的符号", options.toolbarSymbolsCollapsed,
                    lockMessage = hiddenNote ?: if (options.toolbarSymbols.isEmpty()) "请先添加自定义符号" else null) {
                    save("toolbar_symbols_collapsed", it)
                }
            }

            SettingsSection(title = "鼠标") {
                HardwareOption("鼠标侧键", "后退键删一个字母，前进键当空格", options.mouseSideButtons) {
                    save("mouse_side_buttons", it)
                }
                SettingsNote("滚轮滚动候选栏和分类栏，右键单击相当于长按。",
                    Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 12.dp))
            }

            SettingsSection(title = "手柄") {
                HardwareOption("手柄操作", "使用手柄选择屏幕键盘上的按键", options.gamepad,
                    help = "十字键选键；A 按下、X 删除、Y 空格、B 返回；LB/RB 翻候选，LT 大写，RT 换语言，Start 回车，Select 符号。触碰屏幕后回到触屏。") {
                    save("gamepad", it)
                }
            }

            SettingsSection(title = "游戏") {
                HardwareOption("游戏直通", "游戏中隐藏屏幕键盘，按键由游戏直接处理", options.gamePassthrough) {
                    save("game_passthrough", it)
                }
            }

            PassthroughAppsSection(options.passthroughApps) { app, on ->
                HardwareKeyboardPreferences.setPassthroughApp(context, app, on)
                options = HardwareKeyboardPreferences.read(context)
            }
        }
    }
}

/**
 * 独立候选窗口位置模式：与悬浮工具栏位置彻底解耦。
 */
@Composable
private fun CandidateWindowModeOption(
    selected: HardwareCandidateMode,
    lockMessage: String? = null,
    onSelect: (HardwareCandidateMode) -> Unit,
) {
    val detail = when (selected) {
        HardwareCandidateMode.FOLLOW_CURSOR -> "跟随输入位置，也可在候选窗上直接拖动"
        HardwareCandidateMode.FIXED_BOTTOM -> "固定在屏幕底部，不受工具栏位置影响"
        HardwareCandidateMode.FREE_FLOAT -> "自由拖动，位置单独记忆"
        HardwareCandidateMode.FIXED_TOP -> "固定在屏幕顶部，不受工具栏位置影响"
    }
    Column(
        Modifier.settingsSearchAnchor("候选窗口位置", bleed = 8.dp, bleedVertical = 4.dp)
            .fillMaxWidth()
            .alpha(if (lockMessage == null) 1f else 0.6f)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Text("候选窗口位置", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        lockMessage?.let { SettingsLockNote(it) }
        SettingsSegmented(
            options = HardwareCandidateMode.entries,
            selected = selected,
            label = { it.label },
            tag = "hardware-candidate-mode",
            modifier = Modifier.padding(top = 10.dp),
            key = { it.key },
            onSelect = { if (lockMessage == null) onSelect(it) },
        )
    }
}

/**
 * 浮窗位置：自由拖动（默认，和原来一样），或固定在顶部、底部、左侧、右侧。
 * 固定后工具条贴那一边、不能拖，不影响独立候选窗口的位置模式。
 */
@Composable
private fun FloatingBarEdgeOption(selected: com.kingzcheung.xime.settings.HardwareToolbarEdge?,
                                  lockMessage: String? = null,
                                  onSelect: (com.kingzcheung.xime.settings.HardwareToolbarEdge?) -> Unit) {
    Column(Modifier.settingsSearchAnchor("工具栏位置", bleed = 8.dp, bleedVertical = 4.dp).fillMaxWidth()
        .alpha(if (lockMessage == null) 1f else 0.6f)
        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)) {
        Text("工具栏位置", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text("固定在屏幕边缘后，无法拖动工具栏",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        lockMessage?.let { SettingsLockNote(it) }
        // 12-07：五档一档一行的单选改成一条分段按钮。
        SettingsSegmented(listOf<com.kingzcheung.xime.settings.HardwareToolbarEdge?>(null) +
            com.kingzcheung.xime.settings.HardwareToolbarEdge.entries, selected,
            { it?.label ?: "自由拖动" }, "hardware-fixed-edge", Modifier.padding(top = 10.dp),
            key = { it?.key ?: "free" }, onSelect = { if (lockMessage == null) onSelect(it) })
    }
}

/** 「底部候选」图例：屏幕底部，开着是整宽带编号的候选栏，关着是普通候选长条。 */
@Composable
private fun BottomCandidatesLegend(on: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    SettingsLegend("bottom-candidates-legend") {
        Box(Modifier.fillMaxWidth().height(64.dp).background(MaterialTheme.colorScheme.surface,
            androidx.compose.foundation.shape.RoundedCornerShape(4.dp))) {
            Text("屏幕底部", Modifier.align(Alignment.TopStart).padding(6.dp), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            val words = listOf("你好", "拟好", "你号", "泥好", "倪浩")
            Row(
                (if (on) Modifier.fillMaxWidth() else Modifier.padding(bottom = 6.dp)).align(Alignment.BottomCenter)
                    .background(primary.copy(alpha = 0.22f), androidx.compose.foundation.shape.RoundedCornerShape(if (on) 0.dp else 6.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                words.forEachIndexed { index, word ->
                    Text(if (on) "${index + 1} $word" else word, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
        Text(if (on) "在屏幕底部显示，按数字键选词" else "标准候选栏",
            style = MaterialTheme.typography.labelSmall, color = primary)
    }
}

@Composable
private fun HardwareOption(title: String, detail: String, checked: Boolean,
                           /** 当前用不上时写原因：整行置灰、点不动，原因写在说明下面；存的值不变。 */
                           lockMessage: String? = null,
                           /** 较长的规则写在这里，点右侧问号再看，不铺在列表里。 */
                           help: String? = null,
                           onChange: (Boolean) -> Unit) {
    var showHelp by remember { mutableStateOf(false) }
    Row(Modifier.settingsSearchAnchor(title, bleed = 8.dp, bleedVertical = 4.dp).fillMaxWidth()
        .toggleable(checked, enabled = lockMessage == null, role = Role.Switch, onValueChange = onChange)
        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp).alpha(if (lockMessage == null) 1f else 0.6f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            lockMessage?.let { SettingsLockNote(it) }
        }
        if (help != null) {
            HelpButton(onClick = { showHelp = true }, modifier = Modifier.size(36.dp))
        }
        Switch(checked = checked, onCheckedChange = null, enabled = lockMessage == null)
    }
    if (showHelp && help != null) SettingsHelpDialog(title, help) { showHelp = false }
}

/**
 * 按应用直通（#265）：游戏直通认不出的应用（远程桌面、没标成游戏的模拟器）单独打开。
 * 列出最近用实体键盘打字的那个应用和已经打开直通的应用，每个一行开关；不读手机上装了哪些应用。
 */
@Composable
private fun PassthroughAppsSection(selected: Set<String>, onChange: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    // 进这一页时记下的最近应用；开关以后行不挪位置。
    val last = remember { HardwareKeyboardPreferences.lastApp(context) }
    val apps = remember(selected) { (listOfNotNull(last) + selected.sorted()).distinct() }
    SettingsSection(title = "按应用直通") {
        SettingsNote("先在目标应用里用实体键盘输入，再回到这里启用；启用的应用直接接收按键，不显示屏幕键盘。",
            Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp))
        apps.forEach { app ->
            SettingsRowDivider()
            val checked = app in selected
            val label = remember(app) { passthroughAppLabel(context, app) }
            Row(Modifier.fillMaxWidth().testTag("hardware-passthrough-app:$app")
                .toggleable(checked, role = Role.Switch) { onChange(app, it) }
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Text(app, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = checked, onCheckedChange = null)
            }
        }
    }
}

/** 应用名；查不到（看不到这个应用、已卸载）时用包名。 */
private fun passthroughAppLabel(context: android.content.Context, packageName: String): String = runCatching {
    val pm = context.packageManager
    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
}.getOrDefault(packageName)

@Composable
private fun HardwareArrowKeysOption(
    selected: HardwareArrowKeys,
    onSelect: (HardwareArrowKeys) -> Unit,
) {
    val detail = when (selected) {
        HardwareArrowKeys.CANDIDATE -> "← → 切换候选，↑ ↓ 翻页，空格上屏"
        HardwareArrowKeys.SPELLING -> "← → 在拼音内移动光标，↑ ↓ 翻页"
        HardwareArrowKeys.EDITOR -> "先将字母上屏，再移动正文光标"
    }
    val help = when (selected) {
        HardwareArrowKeys.CANDIDATE -> "← → 切换候选（到边界自动翻页），↑ ↓ 翻页，空格上屏高亮候选；Ctrl + ← → 移动拼音光标。"
        HardwareArrowKeys.SPELLING -> "← → 在拼音编码内逐字母移动光标，↑ ↓ 翻页。"
        HardwareArrowKeys.EDITOR -> "先将已输入的字母原样上屏，再移动正文光标。"
    }
    var showHelp by remember { mutableStateOf(false) }
    Column(
        Modifier.settingsSearchAnchor("方向键", bleed = 8.dp, bleedVertical = 4.dp)
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("方向键", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f))
            HelpButton(onClick = { showHelp = true }, modifier = Modifier.size(32.dp))
        }
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SettingsSegmented(
            options = HardwareArrowKeys.entries,
            selected = selected,
            label = { it.label },
            tag = "hardware-arrow-keys",
            modifier = Modifier.padding(top = 10.dp),
            key = { it.key },
            onSelect = onSelect,
        )
    }
    if (showHelp) SettingsHelpDialog("方向键", help) { showHelp = false }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HardwareCustomSymbolsCard(
    symbols: List<String>,
    lockMessage: String? = null,
    onChange: (List<String>) -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    val enabled = lockMessage == null
    Column(
        Modifier.settingsSearchAnchor("自定义符号", bleed = 8.dp, bleedVertical = 4.dp)
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("自定义符号", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text("在工具栏添加快捷符号，点按直接上屏（成对括号自动居中光标）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (symbols.isNotEmpty()) {
                TextButton(onClick = { onChange(emptyList()) }, enabled = enabled) {
                    Text("清空")
                }
            }
        }
        lockMessage?.let { SettingsLockNote(it) }
        if (symbols.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                symbols.forEach { sym ->
                    InputChip(
                        selected = true,
                        enabled = enabled,
                        onClick = { onChange(symbols - sym) },
                        label = { androidx.compose.material3.Text(sym) },
                        trailingIcon = {
                            Icon(Icons.Default.Close, contentDescription = "移除", modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("hardware-custom-symbol-chip:$sym"),
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.replace("\n", "").replace("\r", "").take(HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOL_LENGTH) },
                enabled = enabled && symbols.size < HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOLS,
                singleLine = true,
                placeholder = { Text("输入自定义符号") },
                modifier = Modifier.weight(1f).testTag("hardware-custom-symbol-input"),
            )
            Button(
                onClick = {
                    val clean = draft.trim().take(HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOL_LENGTH)
                    if (clean.isNotEmpty() && clean !in symbols && symbols.size < HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOLS) {
                        onChange(symbols + clean)
                        draft = ""
                    }
                },
                enabled = enabled && draft.trim().isNotEmpty() &&
                    draft.trim() !in symbols &&
                    symbols.size < HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOLS,
                modifier = Modifier.testTag("hardware-custom-symbol-add"),
            ) {
                Text("添加")
            }
        }
        Text(
            "点下方常用符号添加或移除（最多 12 个）",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HardwareKeyboardPreferences.PRESET_TOOLBAR_SYMBOLS.forEach { preset ->
                val active = preset in symbols
                FilterChip(
                    selected = active,
                    enabled = enabled && (active || symbols.size < HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOLS),
                    onClick = {
                        if (active) onChange(symbols - preset)
                        else if (symbols.size < HardwareKeyboardPreferences.MAX_TOOLBAR_SYMBOLS) onChange(symbols + preset)
                    },
                    label = { androidx.compose.material3.Text(preset) },
                    modifier = Modifier.testTag("hardware-preset-symbol:$preset"),
                )
            }
        }
    }
}

@Composable
private fun CandidatePageOption(title: String, detail: String, key: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.settingsSearchAnchor(title, bleed = 8.dp, bleedVertical = 4.dp).fillMaxWidth().testTag("hardware-$key")
        .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = checked, onCheckedChange = null)
    }
}
