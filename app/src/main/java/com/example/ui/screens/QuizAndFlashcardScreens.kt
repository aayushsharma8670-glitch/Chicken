package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FlashcardEntity
import com.example.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(viewModel: StudyViewModel) {
    val allQuizzes by viewModel.allQuizzes.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()

    var showGenerateDialog by remember { mutableStateOf(false) }
    var activeQuizIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Quiz Generator", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showGenerateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Generate Quiz", tint = Color.White)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (activeQuizIndex != null && activeQuizIndex!! < allQuizzes.size) {
                // Active Quiz Player
                val quiz = allQuizzes[activeQuizIndex!!]
                QuizPlayerView(
                    quizTitle = quiz.title,
                    subject = quiz.subject,
                    onFinishQuiz = { activeQuizIndex = null }
                )
            } else {
                // Quizzes List
                Text("Your Generated Quizzes", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(10.dp))

                if (allQuizzes.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No quizzes available.", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tap '+' to generate a quiz from your notes with AI!", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        items(allQuizzes.indices.toList()) { idx ->
                            val quiz = allQuizzes[idx]
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeQuizIndex = idx }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(quiz.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("${quiz.subject} • ${quiz.difficulty} Difficulty • 5 Questions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Button(
                                        onClick = { activeQuizIndex = idx },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Start")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGenerateDialog) {
        AlertDialog(
            onDismissRequest = { showGenerateDialog = false },
            title = { Text("Generate AI Quiz", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Subject: Physics / Math", fontSize = 13.sp)
                    Text("AI will analyze your latest saved notes to create a custom MCQ test.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.generateAiQuiz("Physics", "Quantum Mechanics and Newtonian Physics principles", "Medium")
                        showGenerateDialog = false
                    }
                ) {
                    Text("Generate Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGenerateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun QuizPlayerView(
    quizTitle: String,
    subject: String,
    onFinishQuiz: () -> Unit
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var isSubmitted by remember { mutableStateOf(false) }

    val sampleQuestions = listOf(
        QuizQuestionData(
            q = "What is the unit of Force in the SI system?",
            opts = listOf("Joule", "Newton", "Pascal", "Watt"),
            correct = 1,
            exp = "The SI unit of force is Newton (N), defined as 1 kg·m/s²."
        ),
        QuizQuestionData(
            q = "Which of the following describes Newton's First Law?",
            opts = listOf("Law of Inertia", "F = ma", "Action & Reaction", "Conservation of Momentum"),
            correct = 0,
            exp = "Newton's First Law is also known as the Law of Inertia."
        ),
        QuizQuestionData(
            q = "What is the speed of light in vacuum?",
            opts = listOf("3 × 10⁸ m/s", "1.5 × 10⁸ m/s", "300,000 m/s", "9.8 m/s²"),
            correct = 0,
            exp = "The speed of light c ≈ 3 × 10⁸ meters per second."
        )
    )

    val qObj = sampleQuestions[currentQuestionIndex]

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Question ${currentQuestionIndex + 1} / ${sampleQuestions.size}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Score: $score", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(qObj.q, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)

            Spacer(modifier = Modifier.height(16.dp))

            qObj.opts.forEachIndexed { i, opt ->
                val color = when {
                    isSubmitted && i == qObj.correct -> Color(0xFF10B981)
                    isSubmitted && i == selectedOption && i != qObj.correct -> Color(0xFFEF4444)
                    selectedOption == i -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = if (selectedOption == i || (isSubmitted && i == qObj.correct)) 0.25f else 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(enabled = !isSubmitted) { selectedOption = i }
                ) {
                    Text(
                        text = "${'A' + i}. $opt",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isSubmitted) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(12.dp)
                ) {
                    Column {
                        Text("Explanation:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Text(qObj.exp, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    if (!isSubmitted) {
                        if (selectedOption == qObj.correct) score++
                        isSubmitted = true
                    } else {
                        if (currentQuestionIndex < sampleQuestions.size - 1) {
                            currentQuestionIndex++
                            selectedOption = null
                            isSubmitted = false
                        } else {
                            onFinishQuiz()
                        }
                    }
                },
                enabled = selectedOption != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (!isSubmitted) "Submit Answer" else if (currentQuestionIndex < sampleQuestions.size - 1) "Next Question" else "Finish Quiz",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class QuizQuestionData(val q: String, val opts: List<String>, val correct: Int, val exp: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(viewModel: StudyViewModel) {
    val allCards by viewModel.allFlashcards.collectAsState()
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        label = "Flip"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Flashcards", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (allCards.isEmpty()) {
                Text("No flashcards yet. Generate flashcards with AI or add manually!")
            } else {
                val card = allCards[currentIndex.coerceIn(0, allCards.size - 1)]

                Text(
                    text = "Card ${currentIndex + 1} of ${allCards.size} • ${card.subject}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Flip Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFlipped) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clickable { isFlipped = !isFlipped }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (rotation < 90f) "QUESTION" else "ANSWER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (rotation < 90f) card.question else card.answer,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp,
                                modifier = Modifier.graphicsLayer {
                                    if (rotation >= 90f) rotationY = 180f
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Tap card to flip",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Navigation Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentIndex > 0) {
                                currentIndex--
                                isFlipped = false
                            }
                        },
                        enabled = currentIndex > 0
                    ) {
                        Icon(Icons.Default.ArrowBackIos, contentDescription = "Prev")
                    }

                    IconButton(
                        onClick = { viewModel.toggleFlashcardBookmark(card) }
                    ) {
                        Icon(
                            if (card.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (card.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            if (currentIndex < allCards.size - 1) {
                                currentIndex++
                                isFlipped = false
                            }
                        },
                        enabled = currentIndex < allCards.size - 1
                    ) {
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = "Next")
                    }
                }
            }
        }
    }
}
