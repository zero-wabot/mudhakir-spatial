package com.zerowabot.mudhakirspatial.content

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.LinearProgressDefaults
import com.pico.spatial.ui.design.LinearProgressIndicator
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.zerowabot.mudhakirspatial.model.Decks
import com.zerowabot.mudhakirspatial.model.Lesson
import com.zerowabot.mudhakirspatial.model.StudySession

private val Bg = Color(0xFF0E1116)
private val Panel = Color(0xFF1A2029)
private val PanelSoft = Color(0xFF222A35)
private val Secondary = Color(0xFF9AA6B6)
private val Accent = Color(0xFF7C5CFF)
private val Mint = Color(0xFF56E1A8)

private const val PREFS = "mudhakir_progress"

private fun loadKnown(context: Context, lessonId: String): Set<Int> =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getStringSet("known_$lessonId", emptySet())
        ?.mapNotNull { it.toIntOrNull() }
        ?.toSet()
        ?: emptySet()

private fun saveKnown(context: Context, lessonId: String, known: Set<Int>) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet("known_$lessonId", known.map { it.toString() }.toSet())
        .apply()
}

private enum class Screen { Home, Study, Done }

@Composable
fun MudhakirApp() {
    val context = LocalContext.current
    var screen by remember { mutableStateOf(Screen.Home) }
    var lesson by remember { mutableStateOf<Lesson?>(null) }
    var session by remember { mutableStateOf<StudySession?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(Bg),
            contentAlignment = Alignment.Center
        ) {
            when (screen) {
                Screen.Home -> HomeScreen(
                    onStart = { picked ->
                        lesson = picked
                        session = StudySession.forLesson(picked, loadKnown(context, picked.id))
                        screen = Screen.Study
                    }
                )

                Screen.Study -> {
                    val current = session
                    val lessonNow = lesson
                    if (current == null || lessonNow == null) {
                        screen = Screen.Home
                    } else if (current.finished) {
                        saveKnown(context, lessonNow.id, current.known)
                        screen = Screen.Done
                    } else {
                        StudyScreen(
                            lesson = lessonNow,
                            session = current,
                            onReveal = { session = current.reveal() },
                            onKnown = {
                                val next = current.reveal().markKnown()
                                session = next
                                saveKnown(context, lessonNow.id, next.known)
                            },
                            onAgain = {
                                val next = current.reveal().markAgain()
                                session = next
                                saveKnown(context, lessonNow.id, next.known)
                            },
                            onQuit = {
                                saveKnown(context, lessonNow.id, current.known)
                                screen = Screen.Home
                            }
                        )
                    }
                }

                Screen.Done -> {
                    val current = session
                    val lessonNow = lesson
                    if (current == null || lessonNow == null) {
                        screen = Screen.Home
                    } else {
                        DoneScreen(
                            lesson = lessonNow,
                            session = current,
                            onRestart = {
                                session = current.restart()
                                screen = Screen.Study
                            },
                            onBack = { screen = Screen.Home }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onStart: (Lesson) -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().padding(48.dp)) {
        Text(
            text = "مُذاكِر",
            style = PicoTheme.typography.headlineLarge,
            color = PicoTheme.colorTokens.LabelPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "بطاقات مذاكرة داخل نافذة مكانية. اختر درسًا وابدأ الجلسة.",
            style = PicoTheme.typography.bodyMedium,
            color = Secondary
        )
        Spacer(Modifier.height(28.dp))
        Decks.lessons.forEach { lesson ->
            val known = loadKnown(context, lesson.id)
            LessonRow(
                lesson = lesson,
                knownCount = known.size,
                onStart = { onStart(lesson) }
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LessonRow(lesson: Lesson, knownCount: Int, onStart: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Panel)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lesson.title,
                style = PicoTheme.typography.titleLarge,
                color = PicoTheme.colorTokens.LabelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${lesson.subject} · ${lesson.cards.size} بطاقات · $knownCount محفوظة",
                style = PicoTheme.typography.bodySmall,
                color = Secondary
            )
        }
        Spacer(Modifier.width(16.dp))
        Button(
            onClick = onStart,
            size = ButtonDefaults.Min,
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
        ) {
            Text("ابدأ")
        }
    }
}

@Composable
private fun StudyScreen(
    lesson: Lesson,
    session: StudySession,
    onReveal: () -> Unit,
    onKnown: () -> Unit,
    onAgain: () -> Unit,
    onQuit: () -> Unit
) {
    val card = lesson.cards[session.index]
    Column(modifier = Modifier.fillMaxSize().padding(48.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = lesson.title,
                style = PicoTheme.typography.titleLarge,
                color = PicoTheme.colorTokens.LabelPrimary
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${session.index + 1} / ${lesson.cards.size}",
                style = PicoTheme.typography.bodyMedium,
                color = Secondary
            )
        }
        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = { session.progress },
            height = LinearProgressDefaults.Regular
        )
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(if (session.revealed) PanelSoft else Panel)
                .clickable { if (!session.revealed) onReveal() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.prompt,
                    style = PicoTheme.typography.headlineLarge,
                    color = PicoTheme.colorTokens.LabelPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                if (session.revealed) {
                    Text(
                        text = card.answer,
                        style = PicoTheme.typography.titleLarge,
                        color = Mint,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "اضغط البطاقة لإظهار الإجابة",
                        style = PicoTheme.typography.bodySmall,
                        color = Secondary
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (session.revealed) {
                Button(
                    onClick = onKnown,
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color(0xFF06231A))
                ) {
                    Text("أعرفها")
                }
                Button(
                    onClick = onAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = PanelSoft, contentColor = Color.White)
                ) {
                    Text("راجعها")
                }
            } else {
                Button(
                    onClick = onReveal,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
                ) {
                    Text("إظهار الإجابة")
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onQuit,
                size = ButtonDefaults.Min,
                colors = ButtonDefaults.buttonColors(containerColor = PanelSoft, contentColor = Color.White)
            ) {
                Text("رجوع")
            }
        }
    }
}

@Composable
private fun DoneScreen(
    lesson: Lesson,
    session: StudySession,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "خلصت الدرس",
            style = PicoTheme.typography.headlineLarge,
            color = PicoTheme.colorTokens.LabelPrimary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = lesson.title,
            style = PicoTheme.typography.titleMedium,
            color = Secondary
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = "${session.known.size} من ${lesson.cards.size} بطاقة محفوظة",
            style = PicoTheme.typography.titleLarge,
            color = Mint
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
            ) {
                Text("أعد من الأول")
            }
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = PanelSoft, contentColor = Color.White)
            ) {
                Text("رجوع للدروس")
            }
        }
    }
}
