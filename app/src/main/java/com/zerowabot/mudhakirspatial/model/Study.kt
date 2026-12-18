package com.zerowabot.mudhakirspatial.model

/** One revision card: a prompt and its answer. */
data class StudyCard(
    val prompt: String,
    val answer: String
)

/** A lesson is a titled deck of cards. */
data class Lesson(
    val id: String,
    val title: String,
    val subject: String,
    val cards: List<StudyCard>
)

/**
 * Pure study-session state. Immutable so it can live in Compose state and be
 * unit tested on the JVM without an emulator.
 */
data class StudySession(
    val lessonId: String,
    val cardCount: Int,
    val index: Int = 0,
    val revealed: Boolean = false,
    val known: Set<Int> = emptySet()
) {
    val finished: Boolean get() = cardCount == 0 || index >= cardCount
    val progress: Float get() = if (cardCount == 0) 0f else (index.toFloat() / cardCount).coerceIn(0f, 1f)
    val currentCard: Int get() = index

    fun reveal(): StudySession = if (finished) this else copy(revealed = true)

    fun markKnown(): StudySession =
        if (finished) this else copy(known = known + index, index = index + 1, revealed = false)

    fun markAgain(): StudySession =
        if (finished) this else copy(known = known - index, index = index + 1, revealed = false)

    fun restart(): StudySession = copy(index = 0, revealed = false)

    companion object {
        fun forLesson(lesson: Lesson, known: Set<Int> = emptySet()) =
            StudySession(lesson.id, lesson.cards.size, known = known.filter { it in lesson.cards.indices }.toSet())
    }
}

/** Bundled decks, so the app works with no network and no account. */
object Decks {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "cell",
            title = "الخلية ومكوناتها",
            subject = "أحياء",
            cards = listOf(
                StudyCard("ما هي وحدة بناء الكائن الحي؟", "الخلية"),
                StudyCard("ما وظيفة الميتوكوندريا؟", "إنتاج الطاقة (ATP) داخل الخلية"),
                StudyCard("أي عضية مسؤولة عن تصنيع البروتين؟", "الرايبوسومات"),
                StudyCard("ما وظيفة النواة؟", "تحتوي على المادة الوراثية DNA وتنظم أنشطة الخلية"),
                StudyCard("ما الفرق بين الخلية النباتية والحيوانية؟", "النباتية بها جدار خلوي وبلاستيدات خضراء وفجوة كبيرة"),
                StudyCard("ما وظيفة الغشاء البلازمي؟", "ينظم دخول وخروج المواد من وإلى الخلية")
            )
        ),
        Lesson(
            id = "english-tenses",
            title = "أزمنة الإنجليزي الأساسية",
            subject = "إنجليزي",
            cards = listOf(
                StudyCard("Present simple للفعل \"he / go\"؟", "He goes"),
                StudyCard("متى نستخدم Present perfect؟", "لحدث بدأ في الماضي وما زال مستمرًا أو نتيجته ظاهرة الآن"),
                StudyCard("Past simple لـ \"I / see\"؟", "I saw"),
                StudyCard("إشارة Future: tomorrow مع أي زمن؟", "Future simple: will + المصدر"),
                StudyCard("Past continuous لـ \"they / study\"؟", "They were studying"),
                StudyCard("ما الفرق بين since و for؟", "since + نقطة زمنية، for + مدة")
            )
        ),
        Lesson(
            id = "physics-motion",
            title = "الحركة والقوى",
            subject = "فيزياء",
            cards = listOf(
                StudyCard("ما قانون نيوتن الأول؟", "الجسم يبقى ساكنًا أو متحركًا بسرعة ثابتة ما لم تؤثر عليه قوة محصلة"),
                StudyCard("ما وحدة قياس القوة؟", "النيوتن (N)"),
                StudyCard("قانون نيوتن الثاني بالصيغة؟", "القوة = الكتلة × العجلة (F = m × a)"),
                StudyCard("ما هي العجلة؟", "معدل تغير السرعة بالنسبة للزمن"),
                StudyCard("ما قانون نيوتن الثالث؟", "لكل فعل رد فعل مساوٍ له في المقدار ومضاد له في الاتجاه"),
                StudyCard("ما الفرق بين الكتلة والوزن؟", "الكتلة كمية المادة (kg)، والوزن قوة الجذب (N)")
            )
        )
    )

    fun byId(id: String): Lesson? = lessons.firstOrNull { it.id == id }
}
