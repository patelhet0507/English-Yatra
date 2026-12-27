package com.example.data.model

enum class QuestionType(val label: String, val gujaratiLabel: String) {
    MULTIPLE_CHOICE("Multiple Choice", "સાચો જવાબ પસંદ કરો"),
    TRANSLATE_GU_TO_EN("Gujarati → English", "ગુજરાતીમાંથી અંગ્રેજી કરો"),
    TRANSLATE_EN_TO_GU("English → Gujarati", "અંગ્રેજીમાંથી ગુજરાતી કરો"),
    FILL_BLANK("Fill in the Blank", "ખાલી જગ્યા પૂરો"),
    SCRAMBLED_WORDS("Arrange Words", "શબ્દો યોગ્ય ક્રમમાં ગોઠવો"),
    MATCH_MEANING("Match Meaning", "અર્થ જોડો"),
    ERROR_IDENTIFY("Spot the Error", "ભૂલ શોધો"),
    LISTEN_SELECT("Listen & Select", "સાંભળીને પસંદ કરો"),
    COMPLETE_CONVO("Complete Dialogue", "સંવાદ પૂર્ણ કરો"),
    WRITE_SENTENCE("Write a Sentence", "તમારું વાક્ય લખો"),
    PRONUNCIATION("Say It Aloud", "બોલીને અભ્યાસ કરો")
}

data class LessonExample(
    val english: String,
    val gujarati: String,
    val pronunciation: String
)

data class LessonQuestion(
    val id: String,
    val type: QuestionType,
    val prompt: String,
    val gujaratiPrompt: String = "",
    val audioText: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val acceptedAlternatives: List<String> = emptyList(),
    val scrambledTokens: List<String> = emptyList(),
    val explanationGu: String,
    val skillTag: String = "Vocabulary"
)

data class Lesson(
    val id: String,
    val levelIndex: Int,
    val chapterTitle: String,
    val chapterTitleGu: String,
    val title: String,
    val titleGu: String,
    val conceptGu: String,
    val ruleGu: String,
    val xpReward: Int = 30,
    val examples: List<LessonExample>,
    val questions: List<LessonQuestion>,
    val orderInLevel: Int
)

data class CourseLevel(
    val index: Int,
    val code: String,
    val title: String,
    val titleGu: String,
    val subtitle: String,
    val subtitleGu: String,
    val gujaratiSupportPercent: Int,
    val colorHex: Long
)

data class VocabWord(
    val id: String,
    val word: String,
    val gujarati: String,
    val pronunciation: String,
    val exampleEn: String,
    val exampleGu: String,
    val category: String,
    val level: Int
)

data class AchievementDef(
    val id: String,
    val title: String,
    val gujaratiTitle: String,
    val description: String,
    val descriptionGu: String,
    val emoji: String,
    val xpBonus: Int,
    val targetValue: Int,
    val metric: AchievementMetric
)

enum class AchievementMetric {
    LESSONS_COMPLETED,
    WORDS_LEARNED,
    STREAK_DAYS,
    TOTAL_XP,
    LEVEL_REACHED,
    PERFECT_LESSONS
}

data class DailyChallenge(
    val id: String,
    val title: String,
    val gujaratiTitle: String,
    val target: Int,
    val progress: Int,
    val xpReward: Int,
    val routeHint: String
)

data class AssessmentDef(
    val id: String,
    val type: String,
    val title: String,
    val titleGu: String,
    val descriptionGu: String,
    val levelIndex: Int,
    val passingScore: Int = 70,
    val questions: List<LessonQuestion>
)
