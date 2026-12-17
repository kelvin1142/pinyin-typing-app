package com.example.pinyintyping.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pinyintyping.data.model.SeedData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticScreen(onFinish: () -> Unit) {
    val questions = remember { SeedData.diagnosticExercises() }
    var index by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var correctCount by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }

    val question = questions.getOrNull(index)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("入门诊断 · ${index + 1}/${questions.size}") },
                navigationIcon = { TextButton(onClick = onFinish) { Text("跳过") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (question == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("诊断完成", style = MaterialTheme.typography.titleLarge)
                        Text("答对 $correctCount / ${questions.size} 题")
                        Text("系统将根据结果从 Day 1 开始课程。MVP 版本暂不做复杂分型。")
                        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                            Text("进入首页")
                        }
                    }
                }
                return@Column
            }

            Text(question.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            question.meaning?.let { Text("词语：$it") }

            when {
                question.options.isNotEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        question.options.forEach { option ->
                            Button(
                                onClick = {
                                    if (!answered) {
                                        if (option == question.answer) correctCount++
                                        answered = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !answered
                            ) { Text(option) }
                        }
                    }
                }

                else -> {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text("输入拼音") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !answered
                    )
                    Button(
                        onClick = {
                            if (input.trim().lowercase() == question.answer.lowercase()) correctCount++
                            answered = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !answered && input.isNotBlank()
                    ) { Text("提交") }
                }
            }

            if (answered) {
                Text("正确答案：${question.answer}")
                Button(
                    onClick = {
                        index++
                        input = ""
                        answered = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (index == questions.size - 1) "查看结果" else "下一题") }
            }

            OutlinedButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("返回首页")
            }
        }
    }
}
