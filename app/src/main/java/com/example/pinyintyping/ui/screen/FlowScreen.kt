package com.example.pinyintyping.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.pinyintyping.data.model.ExerciseType
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.theme.Accent
import com.example.pinyintyping.ui.theme.AccentInk
import com.example.pinyintyping.ui.theme.Bg
import com.example.pinyintyping.ui.theme.BgDeep
import com.example.pinyintyping.ui.theme.BorderStrong
import com.example.pinyintyping.ui.theme.Danger
import com.example.pinyintyping.ui.theme.Faint
import com.example.pinyintyping.ui.theme.Muted
import com.example.pinyintyping.ui.theme.Surface
import com.example.pinyintyping.ui.theme.Surface2
import com.example.pinyintyping.ui.theme.Surface3
import com.example.pinyintyping.ui.theme.TextPrimary
import android.Manifest

private val MONO = FontFamily.Monospace

/** 題流主畫面：打開即過題，答啱自動過，答錯抖動揭示答案。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowScreen(
    vm: MainViewModel,
    onReview: () -> Unit,
    onSettings: () -> Unit
) {
    val state by vm.ui.collectAsState()
    val shake = remember { Animatable(0f) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val q = state.current

    // 答題後（尤其 C 題收鍵盤後）自動捲到底，令批改面板可見
    LaunchedEffect(state.answered, state.qNo) {
        if (state.answered) {
            kotlinx.coroutines.delay(180)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // 每次換題自動滾返頂，避免上一題鍵盤造成嘅 scroll 令題號被推走
    LaunchedEffect(state.qNo) { scrollState.scrollTo(0) }

    // 升級：啟動時自動檢查一次
    val updateResult by vm.updateResult.collectAsState()
    val download by vm.download.collectAsState()
    val dismissed by vm.updateDismissed.collectAsState()
    LaunchedEffect(Unit) { vm.checkUpdate() }

    if (updateResult is com.example.pinyintyping.update.UpdateResult.Available && !dismissed) {
        UpdateDialog(
            update = updateResult as com.example.pinyintyping.update.UpdateResult.Available,
            download = download,
            onConfirm = { vm.downloadAndInstall((updateResult as com.example.pinyintyping.update.UpdateResult.Available).downloadUrl) },
            onDismiss = { vm.dismissUpdate() }
        )
    }

    val recordPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) vm.toggleRecording() }

    // 答啱：短暫展示正確後自動滑入下一題
    LaunchedEffect(state.answered, state.isCorrect, state.qNo) {
        if (state.answered && state.isCorrect) {
            kotlinx.coroutines.delay(850)
            vm.nextQuestion()
        }
    }

    // 答錯：抖動
    LaunchedEffect(state.answered, state.qNo) {
        if (state.answered && !state.isCorrect) {
            repeat(3) {
                shake.animateTo(-9f, tween(55))
                shake.animateTo(9f, tween(55))
            }
            shake.animateTo(0f, tween(80))
        }
    }

    Scaffold(
        // 系統鍵盤彈出時，整個內容縮上去，唔會被鍵盤遮住
        modifier = Modifier.imePadding(),
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "PINYIN / FLOW",
                            fontFamily = MONO,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Accent
                        )
                        Text("一題接一題 · 唔使選課", fontSize = 12.sp, color = Muted)
                    }
                },
                actions = {
                    TextButton(onClick = onReview) { Text("錯題", color = Muted) }
                    TextButton(onClick = onSettings) { Text("設定", color = Muted) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Surface,
                    titleContentColor = TextPrimary
                )
            )
        },
        // B 題鍵盤固定在畫面底部，唔再塞入題卡：永遠唔會頂走 / 遮住內容
        bottomBar = {
            if (q?.type == ExerciseType.PINYIN_INPUT && !state.answered) {
                PinyinKeypad(vm)
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 題號 + 連擊
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        String.format("%03d", state.qNo),
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Black,
                        fontSize = 44.sp,
                        lineHeight = 48.sp,
                        letterSpacing = (-2).sp,
                        color = TextPrimary
                    )
                    Text("QUESTION", fontFamily = MONO, fontSize = 10.sp, color = Faint)
                }
                Box(
                    modifier = Modifier
                        .offset(y = 12.dp)
                        .rotate(-3f)
                        .background(
                            if (state.streak > 0) Accent else Surface3,
                            RoundedCornerShape(2.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "連擊 ×${state.streak}",
                        fontFamily = MONO,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.streak > 0) AccentInk else Faint
                    )
                }
            }

            // 統計條
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderStrong.copy(alpha = 0.16f))
            ) {
                StatCell("正確率", state.accText, Accent, Modifier.weight(1f))
                StatCell("已過題", state.done.toString(), TextPrimary, Modifier.weight(1f))
                StatCell("最長連擊", state.best.toString(), TextPrimary, Modifier.weight(1f))
            }

            // 題卡（裸邊框 + 硬陰影）
            if (q != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // 硬陰影層
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 6.dp, y = 6.dp)
                            .background(BgDeep)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = shake.value.dp)
                            .border(
                                2.dp,
                                if (state.answered && !state.isCorrect) Danger else BorderStrong
                            )
                            .background(Surface)
                            .padding(14.dp)
                    ) {
                        // 題型角標
                        Text(
                            kindCorner(q.type),
                            fontFamily = MONO,
                            fontSize = 11.sp,
                            color = Bg,
                            modifier = Modifier
                                .background(if (state.answered && state.isCorrect) Accent else Muted)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(q.prompt, fontSize = 14.sp, color = Muted)
                        Spacer(Modifier.height(12.dp))

                        when (q.type) {
                            ExerciseType.LISTEN_CHOICE -> ListenBody(q, state, vm)
                            ExerciseType.PINYIN_INPUT -> TypeBody(q, state)
                            ExerciseType.REAL_IME -> RealImeBody(q, state, vm) {
                                // 聚焦時等鍵盤彈出，再捲到底部令輸入框＋提交掣露出嚟
                                scope.launch {
                                    kotlinx.coroutines.delay(350)
                                    scrollState.animateScrollTo(scrollState.maxValue)
                                }
                            }
                            ExerciseType.RECORD_COMPARE -> RecordBody(q, state, vm, recordPermission)
                        }
                        // 答題後即時在題卡內顯示批改（唔會被鍵盤遮住）
                        if (state.answered) CorrectionPanel(
                            q = q,
                            state = state,
                            onRetry = if (q.type == ExerciseType.LISTEN_CHOICE) vm::retryChoice else null
                        )
                    }
                }

                // 反饋條
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            2.dp,
                            when {
                                state.answered && state.isCorrect -> Accent
                                state.answered -> Danger
                                else -> BorderStrong.copy(alpha = 0.16f)
                            }
                        )
                        .background(Surface)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.feedback,
                        fontSize = 14.sp,
                        color = when {
                            state.answered && state.isCorrect -> Accent
                            state.answered -> Danger
                            else -> Muted
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (state.answered && !state.isCorrect) {
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { vm.nextQuestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
                            shape = RoundedCornerShape(2.dp)
                        ) { Text("下一題 →") }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .border(1.dp, BorderStrong.copy(alpha = 0.12f))
            .padding(12.dp)
    ) {
        Text(label, fontSize = 10.sp, color = Faint)
        Text(value, fontFamily = MONO, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun ListenBody(
    q: com.example.pinyintyping.data.model.Exercise,
    state: com.example.pinyintyping.ui.FlowState,
    vm: MainViewModel
) {
    Button(
        onClick = { vm.playStandardAudio() },
        modifier = Modifier.fillMaxWidth().height(72.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
        shape = RoundedCornerShape(2.dp)
    ) { Text("▶  播放語音", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
    Spacer(Modifier.height(20.dp))
    val opts = q.options.chunked(2)
    opts.forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { opt ->
                val isAnswer = opt == q.answer
                val isSelected = state.selectedOption == opt
                // 答完之後：正確答案 = 琥珀；你揀錯嘅選項 = 紅；其他 = 灰
                val container = when {
                    !state.answered -> Surface2
                    isAnswer -> Accent
                    isSelected -> Danger
                    else -> Surface2
                }
                val content = when {
                    !state.answered -> TextPrimary
                    isAnswer -> AccentInk
                    isSelected -> Bg
                    else -> Muted
                }
                Button(
                    onClick = { vm.submitChoice(opt) },
                    enabled = !state.answered,
                    modifier = Modifier.weight(1f).height(62.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = container,
                        contentColor = content,
                        disabledContainerColor = container,
                        disabledContentColor = content
                    ),
                    shape = RoundedCornerShape(2.dp)
                ) { Text(opt, fontFamily = MONO, fontSize = 15.sp) }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TypeBody(
    q: com.example.pinyintyping.data.model.Exercise,
    state: com.example.pinyintyping.ui.FlowState
) {
    Text(
        q.audioText.ifBlank { q.answer },
        fontSize = 40.sp,
        fontWeight = FontWeight.Black,
        color = TextPrimary,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
    q.hint?.let {
        Spacer(Modifier.height(4.dp))
        Text(it, fontSize = 12.sp, color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
    Spacer(Modifier.height(10.dp))
    // 已輸入拼音格子
    val slots = maxOf(q.answer.length, state.typed.length)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(slots) { i ->
            val ch = state.typed.getOrNull(i)?.toString() ?: ""
            Box(
                Modifier
                    .width(34.dp)
                    .height(42.dp)
                    .border(
                        width = if (i == state.typed.length) 2.dp else 1.dp,
                        color = if (i == state.typed.length) Accent else Muted.copy(alpha = 0.4f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(ch, fontFamily = MONO, fontSize = 22.sp, color = Accent)
            }
            Spacer(Modifier.width(8.dp))
        }
    }
}

/** B 題固定底部鍵盤 */
@Composable
private fun PinyinKeypad(vm: MainViewModel) {
    val rows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("z","x","c","v","b","n","m")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Bg)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { k -> KeyBox(k, Modifier.weight(1f)) { vm.onKey(k) } }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(
                onClick = { vm.onKey("del") },
                modifier = Modifier.weight(1.5f).height(44.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
                shape = RoundedCornerShape(2.dp)
            ) { Text("刪除") }
            Button(
                onClick = { vm.onKey("go") },
                modifier = Modifier.weight(2.3f).height(44.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
                shape = RoundedCornerShape(2.dp)
            ) { Text("確定 ↵") }
        }
    }
}

@Composable
private fun KeyBox(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(44.dp)
            .border(1.dp, BorderStrong.copy(alpha = 0.35f), RoundedCornerShape(2.dp)),
        // 關鍵：Button 預設左右 contentPadding 各 24dp，闊度得 ~22dp 的鍵帽會變 0，字母被 clip 走
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Surface2,
            contentColor = TextPrimary,
            disabledContainerColor = Surface2,
            disabledContentColor = TextPrimary
        ),
        shape = RoundedCornerShape(2.dp)
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun RealImeBody(
    q: com.example.pinyintyping.data.model.Exercise,
    state: com.example.pinyintyping.ui.FlowState,
    vm: MainViewModel,
    onFocus: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    // 提交後強制收鍵盤，令批改面板可見
    LaunchedEffect(state.answered) {
        if (state.answered) focusManager.clearFocus()
    }

    OutlinedTextField(
        value = state.realImeInput,
        onValueChange = vm::onRealImeChange,
        label = { Text("打拼音或選字") },
        enabled = !state.answered,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            focusManager.clearFocus()
            vm.submitRealIme()
        }),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onFocus() },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Surface2,
            unfocusedContainerColor = Surface2,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedIndicatorColor = Accent,
            unfocusedIndicatorColor = Muted
        )
    )
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = {
            focusManager.clearFocus()
            vm.submitRealIme()
        },
        enabled = !state.answered && state.realImeInput.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
        shape = RoundedCornerShape(2.dp)
    ) { Text("提交選字結果") }
}

/** 答題後嘅詳細批改：錯咗要講清楚你打咗乜、正確答案、下次點打。 */
@Composable
private fun CorrectionPanel(
    q: com.example.pinyintyping.data.model.Exercise,
    state: com.example.pinyintyping.ui.FlowState,
    onRetry: (() -> Unit)? = null
) {
    val userInput = when (q.type) {
        ExerciseType.REAL_IME -> state.realImeInput
        ExerciseType.PINYIN_INPUT -> state.typed
        ExerciseType.LISTEN_CHOICE -> state.selectedOption.orEmpty()
        else -> ""
    }
    val userLabel = when (q.type) {
        ExerciseType.LISTEN_CHOICE -> "你揀咗"
        else -> "你打咗"
    }
    val py = q.pinyinHint.ifBlank { if (q.type == ExerciseType.PINYIN_INPUT) q.answer else "" }
    val tone = if (state.isCorrect) Accent else Danger

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .border(2.dp, tone)
            .background(tone.copy(alpha = 0.08f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (state.isCorrect) {
            Text("✓ 答啱：${q.answer}", color = Accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        } else {
            Text("✗ 答錯咗", color = Danger, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (userInput.isNotBlank()) {
                Text("$userLabel：$userInput", color = TextPrimary, fontSize = 14.sp)
            }
            Text("正確答案：${q.answer}", color = Accent, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            if (py.isNotBlank()) {
                Text("下次打：$py → ${q.answer}", color = TextPrimary, fontSize = 15.sp)
                if (q.type == ExerciseType.REAL_IME) {
                    Text("打 $py 就等於「${q.answer}」（或直接選字）", color = Muted, fontSize = 13.sp)
                }
            }
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
                    shape = RoundedCornerShape(2.dp)
                ) { Text("再試一次") }
            }
        }
    }
}

@Composable
private fun RecordBody(
    q: com.example.pinyintyping.data.model.Exercise,
    state: com.example.pinyintyping.ui.FlowState,
    vm: MainViewModel,
    permission: androidx.activity.result.ActivityResultLauncher<String>
) {
    Button(
        onClick = { vm.playStandardAudio() },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
        shape = RoundedCornerShape(2.dp)
    ) { Text("▶ 播放標準讀音") }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = {
                if (state.isRecording) vm.toggleRecording()
                else permission.launch(Manifest.permission.RECORD_AUDIO)
            },
            modifier = Modifier.weight(1f).height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isRecording) Danger else Accent,
                contentColor = if (state.isRecording) Bg else AccentInk
            ),
            shape = RoundedCornerShape(2.dp)
        ) { Text(if (state.isRecording) "結束錄音" else "開始錄音") }
        Button(
            onClick = { vm.playRecording() },
            enabled = state.recordingPath != null,
            modifier = Modifier.weight(1f).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Surface2, contentColor = TextPrimary),
            shape = RoundedCornerShape(2.dp)
        ) { Text("播放我的录音") }
    }
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = { vm.completeRecording() },
        enabled = state.recordingPath != null && !state.answered,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentInk),
        shape = RoundedCornerShape(2.dp)
    ) { Text("完成跟讀") }
}

private fun kindCorner(type: ExerciseType) = when (type) {
    ExerciseType.LISTEN_CHOICE -> "A / 聽音辨拼"
    ExerciseType.PINYIN_INPUT -> "B / 拼寫輸入"
    ExerciseType.REAL_IME -> "C / 拼音選字"
    ExerciseType.RECORD_COMPARE -> "D / 跟讀對比"
}
