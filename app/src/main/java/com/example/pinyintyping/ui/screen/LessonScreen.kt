package com.example.pinyintyping.ui.screen

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pinyintyping.data.model.ExerciseType
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.component.PinyinKeyboard
import com.example.pinyintyping.ui.theme.Error
import com.example.pinyintyping.ui.theme.Success

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    day: Int,
    vm: MainViewModel,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val state by vm.ui.collectAsState()
    val exercise = state.lesson?.exercises?.getOrNull(state.index)

    val recordPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.toggleRecording()
    }

    LaunchedEffect(day) {
        if (state.lesson?.day != day) vm.startLesson(day)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Day $day · ${state.lesson?.title ?: "课程"}") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("返回") }
                },
                actions = {
                    TextButton(onClick = vm::toggleSlowAudio) {
                        Text(if (state.slowAudio) "慢速" else "正常")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.finished) {
                Text("本课完成", style = MaterialTheme.typography.headlineLarge)
                state.feedback?.let { Text(it) }
                Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                    Text("返回首页")
                }
                return@Column
            }

            if (exercise == null) {
                Text("课程加载中…")
                return@Column
            }

            Text(
                text = "目标：${state.lesson?.objective.orEmpty()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(exercise.prompt, fontWeight = FontWeight.Bold)
                    exercise.meaning?.let { Text("词语：$it") }
                    exercise.breakdown?.let { Text("拆解：$it") }
                    exercise.hint?.let { Text("提示：$it") }
                }
            }

            OutlinedButton(
                onClick = { vm.playStandardAudio() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("播放标准普通话") }

            when (exercise.type) {
                ExerciseType.LISTEN_CHOICE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercise.options.forEach { option ->
                            Button(
                                onClick = { vm.submitChoice(option) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(option) }
                        }
                    }
                }

                ExerciseType.PINYIN_INPUT -> {
                    OutlinedTextField(
                        value = state.input,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("已输入拼音") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    PinyinKeyboard(
                        onKey = vm::onKeyPress,
                        onDelete = { vm.onKeyPress("del") },
                        onSubmit = vm::submitPinyin
                    )
                }

                ExerciseType.REAL_IME -> {
                    OutlinedTextField(
                        value = state.realImeInput,
                        onValueChange = vm::onRealImeChange,
                        label = { Text("切换到讯飞拼音后输入") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = vm::submitRealIme,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("提交选字结果") }
                }

                ExerciseType.RECORD_COMPARE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (state.isRecording) {
                                    vm.toggleRecording()
                                } else {
                                    recordPermission.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (state.isRecording) "结束录音" else "开始录音")
                        }
                        OutlinedButton(
                            onClick = vm::playRecording,
                            modifier = Modifier.weight(1f),
                            enabled = state.recordingPath != null
                        ) { Text("播放我的录音") }
                    }
                    Button(
                        onClick = vm::completeRecording,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.recordingPath != null
                    ) { Text("完成跟读") }
                }
            }

            state.feedback?.let { feedback ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.isCorrect == true) {
                            Success.copy(alpha = 0.12f)
                        } else {
                            Error.copy(alpha = 0.12f)
                        }
                    )
                ) {
                    Text(
                        text = feedback,
                        modifier = Modifier.padding(14.dp),
                        color = if (state.isCorrect == true) Success else Error
                    )
                }
            }

            if (state.isCorrect != null) {
                Button(
                    onClick = vm::nextExercise,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.index == (state.lesson?.exercises?.size ?: 1) - 1) "完成本课" else "下一题")
                }
            }
        }
    }
}
