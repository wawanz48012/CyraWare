package id.cyranote.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.cyranote.app.data.NoteColor
import id.cyranote.app.data.NoteSize
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    title: String,
    onTitleChange: (String) -> Unit,
    text: String,
    onTextChange: (String) -> Unit,
    color: NoteColor,
    onColorChange: (NoteColor) -> Unit,
    locked: Boolean,
    lockPasswordHash: String,
    onLockedChange: (Boolean, String) -> Unit,
    wrap: Boolean,
    onWrapChange: (Boolean) -> Unit,
    size: NoteSize,
    onSizeChange: (NoteSize) -> Unit,
    viewMode: Boolean,
    onUbah: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var bodyValue by remember { mutableStateOf(TextFieldValue(text)) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showFind by remember { mutableStateOf(false) }
    var accordionExpanded by remember { mutableStateOf(false) }
    var showSizePicker by remember { mutableStateOf(false) }
    var showSetPassword by remember { mutableStateOf(false) }
    var showUnlockPassword by remember { mutableStateOf(false) }
    var unlockForEdit by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var showExportFormat by remember { mutableStateOf(false) }
    var exportMarkdown by remember { mutableStateOf(false) }
    var bodyLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var findQuery by remember { mutableStateOf("") }
    var findIndex by remember { mutableIntStateOf(0) }
    var undoStack by remember { mutableStateOf<List<String>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<String>>(emptyList()) }
    val bodyFocusRequester = remember { FocusRequester() }
    val clipboardManager = LocalClipboardManager.current
    val accordionPagerState = rememberPagerState(
        initialPage = 2700,
        pageCount = { Int.MAX_VALUE }
    )
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val headerColor = color.noteBackground
    val headerTextColor = if (color.darkText) Color(0xFF1A1A1A) else Color.White
    val headerMutedColor = if (color.darkText) Color(0xFF5A5A5A) else Color(0xFFD9D9D9)
    val bodyLineHeight = size.lineHeight
    val editLocked = locked || viewMode
    val cursorLine = text.take(bodyValue.selection.start.coerceIn(0, text.length))
        .count { it == '\n' } + 1
    val totalLines = text.count { it == '\n' } + 1

    fun writeExport(uri: android.net.Uri?) {
        if (uri != null) {
            scope.launch {
                val saved = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        val subject = title.ifBlank {
                            text.lines().firstOrNull().orEmpty()
                        }
                        val content = if (exportMarkdown) {
                            "# $subject\n\n$text\n"
                        } else {
                            "$subject\n\n$text\n"
                        }
                        output.write(content.toByteArray(Charsets.UTF_8))
                    } ?: error("File tidak bisa dibuka")
                }.isSuccess
                snackbarHostState.showSnackbar(
                    if (saved) "Catatan diekspor" else "Export gagal"
                )
            }
        }
    }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> writeExport(uri) }

    val exportMdLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri -> writeExport(uri) }

    val findMatches = remember(text, findQuery) {
        if (findQuery.isBlank()) {
            emptyList()
        } else {
            val matches = mutableListOf<Int>()
            var start = text.indexOf(findQuery, ignoreCase = true)
            while (start >= 0) {
                matches.add(start)
                start = text.indexOf(findQuery, start + findQuery.length, ignoreCase = true)
            }
            matches
        }
    }

    fun selectedText(): String {
        val selection = bodyValue.selection
        return if (selection.collapsed) {
            text
        } else {
            text.substring(selection.min, selection.max)
        }
    }

    fun replaceSelection(replacement: String) {
        val selection = bodyValue.selection
        val start = if (selection.collapsed) selection.start else selection.min
        val end = if (selection.collapsed) selection.start else selection.max
        val newText = text.replaceRange(start, end, replacement)
        undoStack = (undoStack + text).takeLast(100)
        redoStack = emptyList()
        bodyValue = TextFieldValue(
            text = newText,
            selection = TextRange(start + replacement.length)
        )
        onTextChange(newText)
        bodyFocusRequester.requestFocus()
    }

    fun cutText() {
        if (editLocked || text.isEmpty()) return
        clipboardManager.setText(AnnotatedString(selectedText()))
        if (bodyValue.selection.collapsed) {
            undoStack = (undoStack + text).takeLast(100)
            redoStack = emptyList()
            bodyValue = TextFieldValue("")
            onTextChange("")
        } else {
            replaceSelection("")
        }
    }

    fun copyText() {
        if (text.isEmpty()) return
        clipboardManager.setText(AnnotatedString(selectedText()))
        scope.launch {
            snackbarHostState.showSnackbar("Teks disalin")
        }
    }

    fun pasteText() {
        if (editLocked) return
        val clipboardText = clipboardManager.getText()?.text.orEmpty()
        if (clipboardText.isNotEmpty()) {
            replaceSelection(clipboardText)
        }
    }

    fun wrapSelection(marker: String) {
        if (editLocked) return
        val selection = bodyValue.selection
        if (selection.collapsed) {
            replaceSelection(marker + marker)
            val cursor = selection.start + marker.length
            bodyValue = bodyValue.copy(selection = TextRange(cursor))
            return
        }
        val selected = text.substring(selection.min, selection.max)
        val alreadyWrapped = selected.startsWith(marker) &&
            selected.endsWith(marker) &&
            selected.length > marker.length * 2
        if (alreadyWrapped) {
            replaceSelection(
                selected.removePrefix(marker).removeSuffix(marker)
            )
        } else {
            replaceSelection(marker + selected + marker)
        }
    }

    fun insertTab() {
        if (editLocked) return
        val selection = bodyValue.selection
        if (selection.collapsed) {
            replaceSelection("\t")
            return
        }
        val selected = text.substring(selection.min, selection.max)
        if (!selected.contains("\n")) {
            replaceSelection("\t")
            return
        }
        val indented = selected.lines().joinToString("\n") { line ->
            "\t" + line
        }
        replaceSelection(indented)
    }

    fun transformLines(transform: (Int, String) -> String) {
        if (editLocked) return
        val selection = bodyValue.selection
        val start: Int
        val end: Int
        if (selection.collapsed) {
            start = if (selection.start == 0) {
                0
            } else {
                text.lastIndexOf("\n", selection.start - 1) + 1
            }
            val nextNewline = text.indexOf("\n", selection.start)
            end = if (nextNewline == -1) text.length else nextNewline
        } else {
            start = selection.min
            end = selection.max
        }
        val target = text.substring(start, end)
        val transformed = target.lines()
            .mapIndexed { index, line -> transform(index, line) }
            .joinToString("\n")
        val newText = text.replaceRange(start, end, transformed)
        undoStack = (undoStack + text).takeLast(100)
        redoStack = emptyList()
        bodyValue = TextFieldValue(
            text = newText,
            selection = TextRange(start + transformed.length)
        )
        onTextChange(newText)
        bodyFocusRequester.requestFocus()
    }

    fun toggleNumbering() {
        transformLines { index, line ->
            val numbered = Regex("^\\d+\\. ").containsMatchIn(line)
            if (numbered) {
                line.replaceFirst(Regex("^\\d+\\. "), "")
            } else {
                "${index + 1}. $line"
            }
        }
    }

    fun toggleBullet() {
        transformLines { _, line ->
            if (line.startsWith("• ")) {
                line.removePrefix("• ")
            } else {
                "• $line"
            }
        }
    }

    fun toggleCheckbox() {
        transformLines { _, line ->
            when {
                line.startsWith("☐ ") -> "☑ " + line.removePrefix("☐ ")
                line.startsWith("☑ ") -> "☐ " + line.removePrefix("☑ ")
                else -> "☐ $line"
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(headerColor)) {
                TopAppBar(
                    modifier = Modifier.height(48.dp),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Text(text = "‹", fontSize = 32.sp, color = headerTextColor)
                        }
                    },
                    title = {
                        BasicTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            singleLine = true,
                            readOnly = editLocked,
                            textStyle = TextStyle(
                                color = headerTextColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (title.isEmpty()) {
                                    Text(
                                        text = "Subject",
                                        color = headerMutedColor,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                innerTextField()
                            }
                        )
                    },
                    actions = {
                        IconButton(onClick = { showThemePicker = true }) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.55f))
                                    .border(1.dp, headerMutedColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(NoteColor.GREEN.swatch)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(NoteColor.BLUE.swatch)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(NoteColor.PURPLE.swatch)
                                    )
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Text(
                                    text = "⋮",
                                    fontSize = 26.sp,
                                    color = headerTextColor
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                if (viewMode) {
                                    DropdownMenuItem(
                                        text = { Text("Ubah") },
                                        onClick = {
                                            menuExpanded = false
                                            if (locked && lockPasswordHash.isNotEmpty()) {
                                                unlockForEdit = true
                                                passwordInput = ""
                                                passwordError = ""
                                                showUnlockPassword = true
                                            } else {
                                                onUbah()
                                            }
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Temukan") },
                                    onClick = {
                                        menuExpanded = false
                                        showFind = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(if (locked) "Buka Kunci" else "Kunci")
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        passwordInput = ""
                                        passwordError = ""
                                        if (locked) {
                                            if (lockPasswordHash.isEmpty()) {
                                                onLockedChange(false, "")
                                            } else {
                                                unlockForEdit = false
                                                showUnlockPassword = true
                                            }
                                        } else {
                                            showSetPassword = true
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Select All") },
                                    onClick = {
                                        menuExpanded = false
                                        if (!editLocked) {
                                            bodyValue = bodyValue.copy(
                                                selection = TextRange(0, text.length)
                                            )
                                            bodyFocusRequester.requestFocus()
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export") },
                                    onClick = {
                                        menuExpanded = false
                                        showExportFormat = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(if (wrap) "Warp  ✓" else "Warp")
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onWrapChange(!wrap)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Size  ›") },
                                    onClick = {
                                        menuExpanded = false
                                        showSizePicker = true
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = headerColor
                    )
                )
                if (showFind) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = {
                                findQuery = it
                                findIndex = 0
                            },
                            placeholder = { Text("Temukan kata...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                if (findMatches.isNotEmpty()) {
                                    val start = findMatches[findIndex % findMatches.size]
                                    bodyValue = bodyValue.copy(
                                        selection = TextRange(
                                            start,
                                            start + findQuery.length
                                        )
                                    )
                                    findIndex += 1
                                    bodyFocusRequester.requestFocus()
                                }
                            }
                        ) {
                            Text(
                                if (findQuery.isBlank()) {
                                    "Berikutnya"
                                } else {
                                    "${findMatches.size} ditemukan"
                                }
                            )
                        }
                        IconButton(onClick = { showFind = false }) {
                            Text(text = "×", fontSize = 24.sp, color = headerTextColor)
                        }
                    }
                }
                if (!viewMode && accordionExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(color.accordionBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        HorizontalPager(
                            state = accordionPagerState,
                            contentPadding = PaddingValues(horizontal = 140.dp),
                            pageSpacing = 16.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            val itemIndex = page % 9
                            val icon = when (itemIndex) {
                                0 -> "✂"
                                1 -> "⧉"
                                2 -> "📋"
                                3 -> "B"
                                4 -> "I"
                                5 -> "⇥"
                                6 -> "1."
                                7 -> "•"
                                else -> "☐"
                            }
                            val isActive = page == accordionPagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Color.White.copy(
                                            alpha = if (isActive) 1f else 0.65f
                                        )
                                    )
                                    .clickable {
                                        when (itemIndex) {
                                            0 -> cutText()
                                            1 -> copyText()
                                            2 -> pasteText()
                                            3 -> wrapSelection("**")
                                            4 -> wrapSelection("*")
                                            5 -> insertTab()
                                            6 -> toggleNumbering()
                                            7 -> toggleBullet()
                                            else -> toggleCheckbox()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = icon,
                                    fontSize = 20.sp,
                                    fontWeight = if (itemIndex == 3) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    fontStyle = if (itemIndex == 4) {
                                        FontStyle.Italic
                                    } else {
                                        FontStyle.Normal
                                    },
                                    color = Color(0xFF1A1A1A)
                                )
                            }
                        }
                    }
                }
                if (!viewMode) Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    IconButton(
                        onClick = { accordionExpanded = !accordionExpanded },
                        modifier = Modifier
                            .offset(y = (-14).dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(color.accordionBackground)
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Text(
                            text = if (accordionExpanded) "^" else "v",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (color.darkText) {
                                Color(0xFF1A1A1A)
                            } else {
                                Color.White
                            }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .imePadding()
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${text.length} karakter" +
                            when {
                                locked -> " · Terkunci"
                                viewMode -> " · Mode baca"
                                else -> ""
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = headerMutedColor
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Baris $cursorLine/$totalLines",
                        style = MaterialTheme.typography.bodySmall,
                        color = headerMutedColor
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            val previous = undoStack.lastOrNull()
                            if (previous != null) {
                                undoStack = undoStack.dropLast(1)
                                redoStack = redoStack + text
                                bodyValue = TextFieldValue(
                                    text = previous,
                                    selection = TextRange(previous.length)
                                )
                                onTextChange(previous)
                            }
                        },
                        enabled = !editLocked && undoStack.isNotEmpty(),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(
                            text = "↶",
                            fontSize = 18.sp,
                            color = if (!editLocked && undoStack.isNotEmpty()) {
                                headerTextColor
                            } else {
                                headerMutedColor
                            }
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = redoStack.lastOrNull()
                            if (next != null) {
                                redoStack = redoStack.dropLast(1)
                                undoStack = undoStack + text
                                bodyValue = TextFieldValue(
                                    text = next,
                                    selection = TextRange(next.length)
                                )
                                onTextChange(next)
                            }
                        },
                        enabled = !editLocked && redoStack.isNotEmpty(),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(
                            text = "↷",
                            fontSize = 18.sp,
                            color = if (!editLocked && redoStack.isNotEmpty()) {
                                headerTextColor
                            } else {
                                headerMutedColor
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        BasicTextField(
            value = bodyValue,
            onValueChange = { newValue ->
                if (newValue.text != text) {
                    undoStack = (undoStack + text).takeLast(100)
                    redoStack = emptyList()
                }
                bodyValue = newValue
                onTextChange(newValue.text)
            },
            readOnly = editLocked,
            onTextLayout = { bodyLayout = it },
            textStyle = TextStyle(
                color = Color(0xFF1A1A1A),
                fontSize = size.fontSize.sp,
                lineHeight = size.lineHeight.sp
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .then(
                    if (wrap) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .horizontalScroll(rememberScrollState())
                            .width(4000.dp)
                    }
                )
                .drawBehind {
                    val lineSpacing = bodyLineHeight.dp.toPx()
                    val topPadding = 12.dp.toPx()
                    val lineColor = color.accordionBackground.copy(alpha = 0.45f)
                    val layout = bodyLayout
                    val logicalBottoms = mutableListOf<Float>()
                    if (layout != null && text.isNotEmpty()) {
                        for (lineIndex in 0 until layout.lineCount) {
                            val lineEnd = layout.getLineEnd(lineIndex)
                            val isLogicalEnd = lineEnd >= text.length ||
                                text.getOrNull(lineEnd) == '\n'
                            if (isLogicalEnd) {
                                logicalBottoms.add(
                                    topPadding + layout.getLineBottom(lineIndex)
                                )
                            }
                        }
                    }
                    if (logicalBottoms.isEmpty()) {
                        logicalBottoms.add(topPadding + lineSpacing)
                    }
                    logicalBottoms.forEach { y ->
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, y),
                            end = Offset(this.size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    var y = logicalBottoms.last() + lineSpacing
                    while (y < this.size.height) {
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, y),
                            end = Offset(this.size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += lineSpacing
                    }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .focusRequester(bodyFocusRequester),
            decorationBox = { innerTextField ->
                if (text.isEmpty()) {
                    Text(
                        text = "Tulis catatanmu di sini...",
                        color = Color(0xFF8A8A8A),
                        fontSize = size.fontSize.sp,
                        lineHeight = size.lineHeight.sp
                    )
                }
                innerTextField()
            }
        )
    }

    if (showExportFormat) {
        ExportFormatDialog(
            onDismiss = { showExportFormat = false },
            onSelect = { markdown ->
                exportMarkdown = markdown
                showExportFormat = false
                val subject = title.ifBlank {
                    text.lines().firstOrNull().orEmpty()
                }
                val safeName = subject
                    .replace(Regex("[^A-Za-z0-9 _-]"), "")
                    .trim()
                    .ifBlank { "catatan" }
                if (markdown) {
                    exportMdLauncher.launch("$safeName.md")
                } else {
                    exportTxtLauncher.launch("$safeName.txt")
                }
            }
        )
    }

    if (showSetPassword) {
        AlertDialog(
            onDismissRequest = { showSetPassword = false },
            title = { Text("Kunci catatan") },
            text = {
                Column {
                    Text("Buat password simpel, teks atau angka")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordError = ""
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Password") }
                    )
                    if (passwordError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(passwordError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (passwordInput.isEmpty()) {
                            passwordError = "Password tidak boleh kosong"
                        } else {
                            onLockedChange(true, hashPassword(passwordInput))
                            passwordInput = ""
                            showSetPassword = false
                        }
                    }
                ) { Text("Kunci") }
            },
            dismissButton = {
                TextButton(onClick = { showSetPassword = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showUnlockPassword) {
        AlertDialog(
            onDismissRequest = { showUnlockPassword = false },
            title = { Text("Buka kunci") },
            text = {
                Column {
                    Text("Masukkan password catatan ini")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            passwordError = ""
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("Password") }
                    )
                    if (passwordError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(passwordError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (hashPassword(passwordInput) == lockPasswordHash) {
                            onLockedChange(false, "")
                            passwordInput = ""
                            showUnlockPassword = false
                            if (unlockForEdit) {
                                onUbah()
                            }
                        } else {
                            passwordError = "Password salah"
                        }
                    }
                ) { Text("Buka") }
            },
            dismissButton = {
                TextButton(onClick = { showUnlockPassword = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showSizePicker) {
        Dialog(onDismissRequest = { showSizePicker = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    NoteSize.entries.forEach { option ->
                        TextButton(
                            onClick = {
                                onSizeChange(option)
                                showSizePicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option.label +
                                    if (option == size) "  ✓" else "",
                                fontSize = option.fontSize.sp,
                                color = Color(0xFF1A1A1A),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showThemePicker) {
        ColorPickerDialog(
            current = color,
            onDismiss = { showThemePicker = false },
            onConfirm = { selected ->
                onColorChange(selected)
                showThemePicker = false
            }
        )
    }
}


private fun hashPassword(password: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
        .digest(password.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}
