package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val moodViewModel: MoodViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MyApplicationApp(moodViewModel)
            }
        }
    }
}

@Composable
fun MyApplicationApp(moodViewModel: MoodViewModel) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.CLASSES) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val modifier = Modifier.padding(innerPadding)
            when (currentDestination) {
                AppDestinations.CLASSES -> ClassesScreen(modifier)
                AppDestinations.STUDY -> StudyNavigation(modifier)
                AppDestinations.MOOD -> MoodScreen(
                    mood = moodViewModel.mood,
                    onNextMood = moodViewModel::nextMood,
                    modifier = modifier
                )
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    CLASSES("Пари", R.drawable.ic_school),
    STUDY("Навчання", R.drawable.ic_lightbulb),
    MOOD("Настрій", R.drawable.ic_mood),
}

/** Стан у remember: після повороту екрана кількість пар знову дорівнює 0. */
@Composable
fun ClassesScreen(modifier: Modifier = Modifier) {
    var classesPassed by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Минуло пар: $classesPassed", style = MaterialTheme.typography.displaySmall)
        Button(onClick = { classesPassed++ }) {
            Text("Пара закінчилась")
        }
    }
}

private val tips = listOf(
    "Роби перерву після кожної пари",
    "Зберігай лабораторні в git",
    "Готуйся до сесії заздалегідь",
    "Повторюй конспект перед сном",
)

/**
 * Перший підекран вкладки «Навчання»: розмітка з лабораторної №1 і кнопка переходу до плану.
 * Стан у rememberSaveable: після повороту екрана порада залишається тією самою.
 */
@Composable
fun StudyScreen(onOpenPlan: () -> Unit, modifier: Modifier = Modifier) {
    var tipIndex by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.Top),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = "Порада ${tipIndex + 1}", style = MaterialTheme.typography.titleMedium)
        Text(text = tips[tipIndex], style = MaterialTheme.typography.headlineMedium)
        OutlinedButton(
            onClick = { tipIndex = (tipIndex + 1) % tips.size },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Наступна порада")
        }
        Button(onClick = onOpenPlan) {
            Text("Мій план на день")
        }
    }
}

/** Стан у MoodViewModel: зберігається і після повороту, і після переходу між вкладками. */
@Composable
fun MoodScreen(mood: String, onNextMood: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "Настрій сьогодні: $mood",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.End
        )
        Button(
            onClick = onNextMood,
            modifier = Modifier.size(width = 200.dp, height = 72.dp)
        ) {
            Text("Змінити настрій")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ClassesScreenPreview() {
    MyApplicationTheme { ClassesScreen() }
}

@Preview(showBackground = true)
@Composable
fun StudyScreenPreview() {
    MyApplicationTheme { StudyScreen(onOpenPlan = {}) }
}

@Preview(showBackground = true)
@Composable
fun MoodScreenPreview() {
    MyApplicationTheme { MoodScreen(mood = "Спокійний", onNextMood = {}) }
}
