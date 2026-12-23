package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.MyApplicationTheme

/** Маршрути підекранів вкладки «Навчання». */
private object StudyRoutes {
    const val TIPS = "tips"
    const val PLAN = "plan"
}

/**
 * Навігація в межах вкладки «Навчання».
 * Системну кнопку «Назад» і жест повернення обробляє NavHost.
 */
@Composable
fun StudyNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = StudyRoutes.TIPS,
        modifier = modifier
    ) {
        composable(StudyRoutes.TIPS) {
            StudyScreen(
                // launchSingleTop не дає відкрити план двічі, якщо швидко натиснути кнопку двічі.
                onOpenPlan = {
                    navController.navigate(StudyRoutes.PLAN) { launchSingleTop = true }
                }
            )
        }
        composable(StudyRoutes.PLAN) {
            PlanScreen(
                // Повертаємося саме до порад, щоб повторне натискання не закрило й перший підекран.
                onBack = { navController.popBackStack(StudyRoutes.TIPS, inclusive = false) }
            )
        }
    }
}

private val planTasks = listOf(
    "Повторити конспект",
    "Зробити лабораторну",
    "Підготуватися до завтрашніх пар",
)

/** Другий підекран: список справ із прапорцями та лічильником виконаного. */
@Composable
fun PlanScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var doneTasks by rememberSaveable { mutableStateOf(emptyList<String>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Мій план на день", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Виконано: ${doneTasks.size} з ${planTasks.size}",
            style = MaterialTheme.typography.titleMedium
        )
        planTasks.forEach { task ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = task in doneTasks,
                    onCheckedChange = { checked ->
                        doneTasks = if (checked) doneTasks + task else doneTasks - task
                    }
                )
                Text(text = task, style = MaterialTheme.typography.bodyLarge)
            }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад до порад")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlanScreenPreview() {
    MyApplicationTheme { PlanScreen(onBack = {}) }
}
