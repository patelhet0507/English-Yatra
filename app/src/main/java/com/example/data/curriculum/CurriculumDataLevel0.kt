package com.example.data.curriculum

import com.example.data.model.CourseLevel
import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

object CurriculumCatalog {
    val levels: List<CourseLevel> = listOf(
        CourseLevel(0, "L0", "Absolute Beginner", "શરૂઆત", "Alphabet, phonics, numbers, greetings & daily words", "મૂળાક્ષરો, ઉચ્ચાર, અંકો, અભિવાદન અને રોજિંદા શબ્દો", 100, 0xFF588157),
        CourseLevel(1, "L1", "Beginner English", "પ્રારંભિક", "Essential nouns, pronouns, verbs, articles & simple sentences", "નામ, સર્વનામ, ક્રિયાપદ, આર્ટિકલ્સ અને સરળ વાક્યો", 85, 0xFF5B969B),
        CourseLevel(2, "L2", "Elementary English", "પ્રાથમિક", "Core tenses, modals, prepositions & everyday conversations", "કાળ, મોડલ વર્બ્સ, પ્રેપોઝિશન્સ અને રોજિંદી વાતચીત", 70, 0xFFD68C45),
        CourseLevel(3, "L3", "Intermediate English", "મધ્યમ", "Perfect tenses, voice, speech, conditionals & fluency", "પૂર્ણ કાળ, કર્મણિ પ્રયોગ, પરોક્ષ કથન અને શરતી વાક્યો", 50, 0xFF6D7FA3),
        CourseLevel(4, "L4", "Upper Intermediate", "ઉચ્ચ મધ્યમ", "Phrasal verbs, idioms, emails, interviews & public speaking", "ફ્રેઝલ વર્બ્સ, રૂઢિપ્રયોગો, ઈમેલ અને ઈન્ટરવ્યૂ", 30, 0xFF8D7FA6),
        CourseLevel(5, "L5", "Advanced English", "અદ્યતન", "Academic, professional, negotiation & spontaneous debate", "શૈક્ષણિક, વ્યાવસાયિક, વાટાઘાટો અને ચર્ચા", 15, 0xFFC27B66),
        CourseLevel(6, "L6", "Executive Fluency", "વ્યાવસાયિક પ્રવાહિતા", "Business storytelling, pitching, diplomatic feedback & clauses", "વાર્તાકથન, પિચ, સભ્ય પ્રતિભાવ અને જટિલ વાક્યો", 10, 0xFF3E6E64),
        CourseLevel(7, "L7", "Cultural Nuance", "સાંસ્કૃતિક નિપુણતા", "Subtle idioms, humor, cross-cultural nuance & collocations", "સૂક્ષ્મ રૂઢિપ્રયોગો, રમૂજ અને શબ્દજોડીઓ", 8, 0xFFB06A3B),
        CourseLevel(8, "L8", "Editorial Mastery", "સંપાદકીય પ્રભુત્વ", "Inversion, rhetoric, op-eds, tough Q&A & sharp prose", "વાક્ચાતુર્ય, મત લેખન અને અઘરા પ્રશ્નો", 5, 0xFF4F5D8A),
        CourseLevel(9, "L9", "Near-Native Eloquence", "નિપુણ વાક્પટુતા", "Register shifts, keynote craft, vivid prose & synthesis", "લહેકો, પ્રેરક વક્તવ્ય અને ચર્ચા સંકલન", 3, 0xFF7D4E6D)
    )

    val allLessons: List<Lesson> by lazy {
        CurriculumDataLevel0.lessons +
            CurriculumDataLevel1.lessons +
            CurriculumDataLevel2.lessons +
            CurriculumDataAdvanced.lessons +
            CurriculumDataMastery.lessons
    }

    fun lessonsForLevel(levelIndex: Int): List<Lesson> =
        allLessons.filter { it.levelIndex == levelIndex }.sortedBy { it.orderInLevel }

    fun lessonById(id: String): Lesson? = allLessons.find { it.id == id }
}

object CurriculumDataLevel0 {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "l0_01", levelIndex = 0, orderInLevel = 1,
            chapterTitle = "Alphabet & Sounds", chapterTitleGu = "મૂળાક્ષરો અને અવાજો",
            title = "Alphabet A–M", titleGu = "મૂળાક્ષરો A થી M",
            conceptGu = "અંગ્રેજી ભાષામાં કુલ 26 મૂળાક્ષરો (Letters) હોય છે. ચાલો પહેલા 13 મોટા (Capital) અને નાના (Small) અક્ષરો અને તેમના સાચા ઉચ્ચાર શીખીએ.",
            ruleGu = "દરેક અક્ષરના બે સ્વરૂપ હોય છે: Capital (A, B, C) વાક્યની શરૂઆત અને નામ માટે, તથા Small (a, b, c) બાકીની જગ્યાએ વપરાય છે.",
            xpReward = 30,
            examples = listOf(
                LessonExample("A a — Apple", "સફરજન", "એ — એપલ"),
                LessonExample("B b — Ball", "દડો", "બી — બોલ"),
                LessonExample("C c — Cat", "બિલાડી", "સી — કેટ"),
                LessonExample("D d — Dog", "કૂતરો", "ડી — ડોગ"),
                LessonExample("M m — Mango", "કેરી", "એમ — મેંગો")
            ),
            questions = listOf(
                LessonQuestion("l0_01_q1", QuestionType.MULTIPLE_CHOICE, "Which small letter matches Capital 'B'?", "મોટા અક્ષર 'B' નો નાનો અક્ષર કયો છે?", "B", listOf("d", "b", "p", "q"), "b", explanationGu = "'B' નો નાનો અક્ષર 'b' છે જેમાં ગોળો જમણી બાજુ હોય છે.", skillTag = "Alphabet"),
                LessonQuestion("l0_01_q2", QuestionType.LISTEN_SELECT, "Listen and choose the letter sound:", "અવાજ સાંભળીને સાચો અક્ષર પસંદ કરો:", "G", listOf("C", "G", "J", "K"), "G", explanationGu = "અહીં 'G' (જી) બોલાયું છે.", skillTag = "Listening"),
                LessonQuestion("l0_01_q3", QuestionType.MULTIPLE_CHOICE, "How do we pronounce 'M' in Gujarati?", "'M' નો ગુજરાતીમાં ઉચ્ચાર શું થાય?", "M", listOf("એન", "એમ", "ડબલ્યુ", "એલ"), "એમ", explanationGu = "'M' ને 'એમ' અને 'N' ને 'એન' બોલાય છે.", skillTag = "Phonics"),
                LessonQuestion("l0_01_q4", QuestionType.MATCH_MEANING, "What does 'Apple' mean?", "'Apple' નો ગુજરાતી અર્થ શું છે?", "Apple", listOf("કેળું", "સફરજન", "કેરી", "દ્રાક્ષ"), "સફરજન", explanationGu = "Apple (એપલ) એટલે સફરજન.", skillTag = "Vocabulary"),
                LessonQuestion("l0_01_q5", QuestionType.FILL_BLANK, "A is for Apple, C is for ___ (બિલાડી).", "ખાલી જગ્યા પૂરો: C is for ___", "Cat", listOf("Dog", "Cat", "Ball", "Fish"), "Cat", explanationGu = "Cat (કેટ) એટલે બિલાડી.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l0_02", levelIndex = 0, orderInLevel = 2,
            chapterTitle = "Alphabet & Sounds", chapterTitleGu = "મૂળાક્ષરો અને અવાજો",
            title = "Alphabet N–Z", titleGu = "મૂળાક્ષરો N થી Z",
            conceptGu = "હવે આપણે N થી Z સુધીના બાકીના 13 અંગ્રેજી મૂળાક્ષરો શીખીશું. W અને V તથા S અને Z ના ઉચ્ચાર ખાસ ધ્યાનથી સાંભળો.",
            ruleGu = "V બોલતી વખતે ઉપરના દાંત નીચેના હોઠને અડે છે (વેન). W બોલતી વખતે હોઠ ગોળ થાય છે (વોટર).",
            xpReward = 30,
            examples = listOf(
                LessonExample("N n — Nest", "માળો", "એન — નેસ્ટ"),
                LessonExample("P p — Pen", "કલમ", "પી — પેન"),
                LessonExample("S s — Sun", "સૂર્ય", "એસ — સન"),
                LessonExample("V v — Van", "વેન ગાડી", "વી — વેન"),
                LessonExample("W w — Water", "પાણી", "ડબલ્યુ — વોટર")
            ),
            questions = listOf(
                LessonQuestion("l0_02_q1", QuestionType.MULTIPLE_CHOICE, "Which letter comes right after 'R'?", "'R' પછી તરત કયો અક્ષર આવે?", "R S", listOf("Q", "S", "T", "P"), "S", explanationGu = "ક્રમ મુજબ P, Q, R, S, T આવે છે.", skillTag = "Alphabet"),
                LessonQuestion("l0_02_q2", QuestionType.LISTEN_SELECT, "Listen and select the word starting with W:", "સાંભળીને W થી શરૂ થતો શબ્દ પસંદ કરો:", "Water", listOf("Van", "Water", "Sun", "Nest"), "Water", explanationGu = "Water (વોટર) એટલે પાણી, જે W થી શરૂ થાય છે.", skillTag = "Listening"),
                LessonQuestion("l0_02_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'સૂર્ય'", "ગુજરાતીનું અંગ્રેજી કરો: 'સૂર્ય'", "Sun", listOf("Moon", "Sun", "Star", "Sky"), "Sun", explanationGu = "સૂર્યને અંગ્રેજીમાં Sun (સન) કહેવાય.", skillTag = "Vocabulary"),
                LessonQuestion("l0_02_q4", QuestionType.MULTIPLE_CHOICE, "Which is the last letter of the English alphabet?", "અંગ્રેજી મૂળાક્ષરોનો છેલ્લો અક્ષર કયો છે?", "Z", listOf("Y", "X", "Z", "W"), "Z", explanationGu = "Z (ઝેડ) અંગ્રેજી મૂળાક્ષરનો 26મો અને છેલ્લો અક્ષર છે.", skillTag = "Alphabet"),
                LessonQuestion("l0_02_q5", QuestionType.PRONUNCIATION, "Say aloud: 'Water and Sun'", "બોલીને અભ્યાસ કરો: 'Water and Sun'", "Water and Sun", emptyList(), "Water and Sun", explanationGu = "વોટર એન્ડ સન — સરસ! હોઠ ગોળ કરીને 'વોટર' બોલો.", skillTag = "Speaking")
            )
        ),
        Lesson(
            id = "l0_03", levelIndex = 0, orderInLevel = 3,
            chapterTitle = "Alphabet & Sounds", chapterTitleGu = "મૂળાક્ષરો અને અવાજો",
            title = "Vowels & Consonants", titleGu = "સ્વર અને વ્યંજન",
            conceptGu = "અંગ્રેજીમાં 5 સ્વર (Vowels) — A, E, I, O, U હોય છે. બાકીના 21 અક્ષરો વ્યંજન (Consonants) કહેવાય છે.",
            ruleGu = "સ્વરના અવાજ વગર મોટાભાગના શબ્દો બની શકતા નથી. 'an' આર્ટિકલ સ્વરના અવાજ પહેલાં આવે છે.",
            xpReward = 35,
            examples = listOf(
                LessonExample("A — Ant", "કીડી", "એ — એન્ટ"),
                LessonExample("E — Egg", "ઈંડું", "ઈ — એગ"),
                LessonExample("I — Ink", "શાહી", "આઈ — ઈન્ક"),
                LessonExample("O — Owl", "ઘુવડ", "ઓ — આઉલ"),
                LessonExample("U — Umbrella", "છત્રી", "યુ — અમ્બ્રેલા")
            ),
            questions = listOf(
                LessonQuestion("l0_03_q1", QuestionType.MULTIPLE_CHOICE, "Which group has only vowels?", "કયા જૂથમાં ફક્ત સ્વર (Vowels) છે?", null, listOf("A, E, I, O, U", "A, B, C, D, E", "B, C, D, F, G", "E, I, O, U, Y"), "A, E, I, O, U", explanationGu = "અંગ્રેજીમાં 5 સ્વર છે: A, E, I, O, U.", skillTag = "Phonics"),
                LessonQuestion("l0_03_q2", QuestionType.MULTIPLE_CHOICE, "How many consonants are in English?", "અંગ્રેજીમાં કુલ કેટલા વ્યંજન હોય છે?", null, listOf("5", "20", "21", "26"), "21", explanationGu = "26 કુલ અક્ષરોમાંથી 5 સ્વર બાદ કરતાં 21 વ્યંજન રહે.", skillTag = "Phonics"),
                LessonQuestion("l0_03_q3", QuestionType.MATCH_MEANING, "Meaning of 'Umbrella':", "'Umbrella' એટલે શું?", "Umbrella", listOf("છત્રી", "ઘુવડ", "શાહી", "પંખો"), "છત્રી", explanationGu = "Umbrella (અમ્બ્રેલા) એટલે છત્રી.", skillTag = "Vocabulary"),
                LessonQuestion("l0_03_q4", QuestionType.LISTEN_SELECT, "Select the vowel word you hear:", "સાંભળેલો સ્વરવાળો શબ્દ પસંદ કરો:", "Orange", listOf("Mango", "Orange", "Banana", "Lemon"), "Orange", explanationGu = "Orange (ઓરેન્જ) 'O' સ્વરથી શરૂ થાય છે.", skillTag = "Listening")
            )
        ),
        Lesson(
            id = "l0_04", levelIndex = 0, orderInLevel = 4,
            chapterTitle = "Phonics & Sounds", chapterTitleGu = "ફોનિક્સ અને સામાન્ય અવાજો",
            title = "Basic Phonics Sounds", titleGu = "મૂળભૂત ફોનિક્સ અવાજો",
            conceptGu = "અક્ષરનું નામ અને તેનો અવાજ અલગ હોય છે. જેમ કે 'C' નો અવાજ ક્યારેક 'ક' (Cat) અને ક્યારેક 'સ' (City) થાય છે.",
            ruleGu = "બે અક્ષરો ભેગા થઈને નવો અવાજ બનાવે: sh = શ, ch = ચ, th = થ/દ, ph = ફ.",
            xpReward = 35,
            examples = listOf(
                LessonExample("SH — Ship", "વહાણ", "શ — શિપ"),
                LessonExample("CH — Chair", "ખુરશી", "ચ — ચેર"),
                LessonExample("TH — Think", "વિચારવું", "થ — થિંક"),
                LessonExample("PH — Phone", "ફોન", "ફ — ફોન")
            ),
            questions = listOf(
                LessonQuestion("l0_04_q1", QuestionType.MULTIPLE_CHOICE, "What sound does 'sh' make in 'Shop'?", "'Shop' માં 'sh' નો અવાજ શું થાય?", "Shop", listOf("સ", "શ", "ચ", "ફ"), "શ", explanationGu = "'sh' હંમેશા 'શ' (જેમ કે Shop = શોપ) અવાજ આપે છે.", skillTag = "Phonics"),
                LessonQuestion("l0_04_q2", QuestionType.MULTIPLE_CHOICE, "Which letters make the 'ફ' sound in 'Phone'?", "'Phone' માં 'ફ' અવાજ કયા અક્ષરોથી બને છે?", "Phone", listOf("fh", "ph", "sh", "ch"), "ph", explanationGu = "'ph' મળીને 'ફ' અવાજ બનાવે છે.", skillTag = "Phonics"),
                LessonQuestion("l0_04_q3", QuestionType.FILL_BLANK, "___air means ખુરશી.", "ખાલી જગ્યા પૂરો: ___air = ખુરશી", "Chair", listOf("Sh", "Ch", "Th", "Ph"), "Ch", explanationGu = "Chair (ચેર) = ખુરશી.", skillTag = "Phonics"),
                LessonQuestion("l0_04_q4", QuestionType.LISTEN_SELECT, "Listen and pick the right word:", "સાંભળીને સાચો શબ્દ પસંદ કરો:", "Think", listOf("Sink", "Think", "Pink", "Drink"), "Think", explanationGu = "Think (થિંક) = વિચારવું.", skillTag = "Listening")
            )
        ),
        Lesson(
            id = "l0_05", levelIndex = 0, orderInLevel = 5,
            chapterTitle = "Numbers & Time", chapterTitleGu = "અંકો અને સમય",
            title = "Numbers 1–20", titleGu = "અંકો 1 થી 20",
            conceptGu = "રોજિંદા જીવનમાં ઉંમર, સમય, પૈસા અને ફોન નંબર કહેવા માટે અંગ્રેજી અંકો ખૂબ જરૂરી છે.",
            ruleGu = "13 થી 19 સુધીના અંકોને અંતે '-teen' (ટીન) લાગે છે, જેથી તે સરળતાથી યાદ રહે છે.",
            xpReward = 30,
            examples = listOf(
                LessonExample("One (1), Two (2), Three (3)", "એક, બે, ત્રણ", "વન, ટુ, થ્રી"),
                LessonExample("Five (5), Seven (7), Ten (10)", "પાંચ, સાત, દસ", "ફાઈવ, સેવન, ટેન"),
                LessonExample("Twelve (12)", "બાર", "ટ્વેલ્વ"),
                LessonExample("Fifteen (15)", "પંદર", "ફિફ્ટીન"),
                LessonExample("Twenty (20)", "વીસ", "ટ્વેન્ટી")
            ),
            questions = listOf(
                LessonQuestion("l0_05_q1", QuestionType.TRANSLATE_GU_TO_EN, "Write 'પંદર' in English:", "'પંદર' ને અંગ્રેજીમાં શું કહેવાય?", "Fifteen", listOf("Fifty", "Fifteen", "Fourteen", "Five"), "Fifteen", explanationGu = "15 = Fifteen (ફિફ્ટીન), 50 = Fifty (ફિફ્ટી).", skillTag = "Numbers"),
                LessonQuestion("l0_05_q2", QuestionType.LISTEN_SELECT, "Listen and choose the number:", "સાંભળીને સાચો અંક પસંદ કરો:", "Twelve", listOf("2", "12", "20", "11"), "12", explanationGu = "Twelve (ટ્વેલ્વ) એટલે 12.", skillTag = "Listening"),
                LessonQuestion("l0_05_q3", QuestionType.MULTIPLE_CHOICE, "7 + 8 = ?", "7 + 8 નો જવાબ અંગ્રેજીમાં:", null, listOf("Fourteen", "Fifteen", "Sixteen", "Seventeen"), "Fifteen", explanationGu = "7 + 8 = 15 (Fifteen).", skillTag = "Numbers"),
                LessonQuestion("l0_05_q4", QuestionType.TRANSLATE_EN_TO_GU, "What is 'Eighteen'?", "'Eighteen' એટલે કેટલા?", "Eighteen", listOf("અગિયાર", "સોળ", "અઢાર", "ઓગણીસ"), "અઢાર", explanationGu = "Eighteen (એઈટીન) એટલે 18.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l0_06", levelIndex = 0, orderInLevel = 6,
            chapterTitle = "Numbers & Time", chapterTitleGu = "અંકો અને સમય",
            title = "Numbers 20–100", titleGu = "અંકો 20 થી 100",
            conceptGu = "20 થી 100 સુધીના અંકોમાં દશકને અંતે '-ty' (ટી) લાગે છે: Twenty, Thirty, Forty, Fifty...",
            ruleGu = "40 નો સ્પેલિંગ 'Forty' છે (u નથી આવતો). 25 કહેવા માટે: Twenty-five.",
            xpReward = 30,
            examples = listOf(
                LessonExample("Thirty (30) — Thirty-five (35)", "ત્રીસ — પાંત્રીસ", "થર્ટી — થર્ટી-ફાઈવ"),
                LessonExample("Forty (40)", "ચાલીસ", "ફોર્ટી"),
                LessonExample("Fifty (50) — Seventy (70)", "પચાસ — સિત્તેર", "ફિફ્ટી — સેવન્ટી"),
                LessonExample("One Hundred (100)", "એક સો", "વન હન્ડ્રેડ")
            ),
            questions = listOf(
                LessonQuestion("l0_06_q1", QuestionType.MULTIPLE_CHOICE, "Which spelling is correct for 40?", "40 નો સાચો અંગ્રેજી સ્પેલિંગ કયો છે?", null, listOf("Fourty", "Forty", "Forte", "Fouty"), "Forty", explanationGu = "40 માટે સાચો સ્પેલિંગ 'Forty' છે (u વગર).", skillTag = "Spelling"),
                LessonQuestion("l0_06_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'સિત્તેર'", "'સિત્તેર' ને અંગ્રેજીમાં શું કહેવાય?", "Seventy", listOf("Seventeen", "Sixty", "Seventy", "Eighty"), "Seventy", explanationGu = "70 = Seventy (સેવન્ટી).", skillTag = "Numbers"),
                LessonQuestion("l0_06_q3", QuestionType.FILL_BLANK, "90 + 5 = ___", "95 ને અંગ્રેજીમાં લખો:", "Ninety-five", listOf("Fifty-nine", "Ninety-five", "Nineteen-five", "Ninety"), "Ninety-five", explanationGu = "95 = Ninety-five (નાઈન્ટી-ફાઈવ).", skillTag = "Numbers"),
                LessonQuestion("l0_06_q4", QuestionType.LISTEN_SELECT, "Listen and pick the number:", "સાંભળેલો અંક પસંદ કરો:", "One hundred", listOf("50", "80", "90", "100"), "100", explanationGu = "One hundred = 100.", skillTag = "Listening")
            )
        ),
        Lesson(
            id = "l0_07", levelIndex = 0, orderInLevel = 7,
            chapterTitle = "Numbers & Time", chapterTitleGu = "અંકો અને સમય",
            title = "Days of the Week", titleGu = "અઠવાડિયાના વાર",
            conceptGu = "અઠવાડિયામાં 7 વાર હોય છે. અંગ્રેજીમાં દરેક વારનો પહેલો અક્ષર હંમેશા Capital લખાય છે.",
            ruleGu = "કોઈ વારના દિવસે એમ કહેવા 'on' વપરાય છે: On Monday (સોમવારે).",
            xpReward = 30,
            examples = listOf(
                LessonExample("Monday / Tuesday / Wednesday", "સોમવાર / મંગળવાર / બુધવાર", "મન્ડે / ટ્યુઝડે / વેન્ઝડે"),
                LessonExample("Thursday / Friday", "ગુરુવાર / શુક્રવાર", "થર્સડે / ફ્રાઈડે"),
                LessonExample("Saturday / Sunday", "શનિવાર / રવિવાર", "સેટરડે / સન્ડે"),
                LessonExample("Today is Monday.", "આજે સોમવાર છે.", "ટુડે ઇઝ મન્ડે.")
            ),
            questions = listOf(
                LessonQuestion("l0_07_q1", QuestionType.TRANSLATE_GU_TO_EN, "What is 'બુધવાર' in English?", "'બુધવાર' ને અંગ્રેજીમાં શું કહેવાય?", "Wednesday", listOf("Tuesday", "Wednesday", "Thursday", "Sunday"), "Wednesday", explanationGu = "Wednesday (વેન્ઝડે) એટલે બુધવાર. તેમાં 'd' સાયલન્ટ રહે છે.", skillTag = "Vocabulary"),
                LessonQuestion("l0_07_q2", QuestionType.MULTIPLE_CHOICE, "Which day comes after Friday?", "શુક્રવાર પછી કયો વાર આવે?", "Saturday", listOf("Thursday", "Sunday", "Saturday", "Monday"), "Saturday", explanationGu = "Friday પછી Saturday (શનિવાર) આવે છે.", skillTag = "Vocabulary"),
                LessonQuestion("l0_07_q3", QuestionType.FILL_BLANK, "I will meet you ___ Sunday.", "ખાલી જગ્યા પૂરો: ___ Sunday.", null, listOf("in", "on", "at", "of"), "on", explanationGu = "વારના નામ પહેલાં હંમેશા 'on' વપરાય છે.", skillTag = "Grammar"),
                LessonQuestion("l0_07_q4", QuestionType.SCRAMBLED_WORDS, "Arrange: Today is Sunday.", "શબ્દો ગોઠવી વાક્ય બનાવો:", "Today is Sunday", listOf("is", "Sunday", "Today"), "Today is Sunday", scrambledTokens = listOf("is", "Sunday", "Today"), explanationGu = "સાચું વાક્ય: Today is Sunday (આજે રવિવાર છે).", skillTag = "Sentence")
            )
        ),
        Lesson(
            id = "l0_08", levelIndex = 0, orderInLevel = 8,
            chapterTitle = "Numbers & Time", chapterTitleGu = "અંકો અને સમય",
            title = "Months of the Year", titleGu = "વર્ષના મહિનાઓ",
            conceptGu = "અંગ્રેજી કેલેન્ડરમાં 12 મહિના હોય છે. દરેક મહિનાનો પહેલો અક્ષર પણ Capital લખાય છે.",
            ruleGu = "મહિનાના નામ પહેલાં 'in' વપરાય છે: In January (જાન્યુઆરીમાં).",
            xpReward = 30,
            examples = listOf(
                LessonExample("January, February, March, April", "જાન્યુઆરી થી એપ્રિલ", "જાન્યુઆરી, ફેબ્રુઆરી, માર્ચ, એપ્રિલ"),
                LessonExample("May, June, July, August", "મે થી ઓગસ્ટ", "મે, જૂન, જુલાઈ, ઓગસ્ટ"),
                LessonExample("September, October, November, December", "સપ્ટેમ્બર થી ડિસેમ્બર", "સપ્ટેમ્બર થી ડિસેમ્બર"),
                LessonExample("My birthday is in May.", "મારો જન્મદિવસ મે મહિનામાં છે.", "માય બર્થડે ઇઝ ઇન મે.")
            ),
            questions = listOf(
                LessonQuestion("l0_08_q1", QuestionType.MULTIPLE_CHOICE, "How many months are in a year?", "એક વર્ષમાં કેટલા મહિના હોય?", null, listOf("7", "10", "12", "24"), "12", explanationGu = "એક વર્ષમાં 12 મહિના (Twelve months) હોય છે.", skillTag = "Vocabulary"),
                LessonQuestion("l0_08_q2", QuestionType.FILL_BLANK, "Diwali is often ___ October or November.", "મહિના પહેલાં શું આવે?", null, listOf("on", "in", "at", "by"), "in", explanationGu = "મહિનાના નામ પહેલાં 'in' વપરાય છે.", skillTag = "Grammar"),
                LessonQuestion("l0_08_q3", QuestionType.LISTEN_SELECT, "Listen and select the month:", "સાંભળીને મહિનો પસંદ કરો:", "February", listOf("January", "February", "April", "December"), "February", explanationGu = "February (ફેબ્રુઆરી) વર્ષનો બીજો મહિનો છે.", skillTag = "Listening"),
                LessonQuestion("l0_08_q4", QuestionType.MULTIPLE_CHOICE, "Which is the last month of the year?", "વર્ષનો છેલ્લો મહિનો કયો છે?", "December", listOf("November", "October", "December", "August"), "December", explanationGu = "December (ડિસેમ્બર) 12મો મહિનો છે.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l0_09", levelIndex = 0, orderInLevel = 9,
            chapterTitle = "Everyday World", chapterTitleGu = "રોજિંદી દુનિયા",
            title = "Colours", titleGu = "રંગોના નામ",
            conceptGu = "વસ્તુઓનું વર્ણન કરવા માટે રંગોના અંગ્રેજી નામ ખૂબ જ કામ આવે છે.",
            ruleGu = "અંગ્રેજીમાં રંગ હંમેશા વસ્તુની પહેલાં આવે છે: Red apple (લાલ સફરજન).",
            xpReward = 30,
            examples = listOf(
                LessonExample("Red / Blue / Green", "લાલ / વાદળી / લીલો", "રેડ / બ્લૂ / ગ્રીન"),
                LessonExample("Yellow / Orange / Purple", "પીળો / નારંગી / જાંબલી", "યેલો / ઓરેન્જ / પર્પલ"),
                LessonExample("Black / White / Pink", "કાળો / સફેદ / ગુલાબી", "બ્લેક / વ્હાઈટ / પિંક"),
                LessonExample("The sky is blue.", "આકાશ વાદળી છે.", "ધ સ્કાય ઇઝ બ્લૂ.")
            ),
            questions = listOf(
                LessonQuestion("l0_09_q1", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'લીલો'", "'લીલો' રંગ અંગ્રેજીમાં:", "Green", listOf("Red", "Blue", "Green", "Yellow"), "Green", explanationGu = "Green (ગ્રીન) એટલે લીલો.", skillTag = "Vocabulary"),
                LessonQuestion("l0_09_q2", QuestionType.TRANSLATE_EN_TO_GU, "What is 'Yellow'?", "'Yellow' એટલે કયો રંગ?", "Yellow", listOf("લાલ", "પીળો", "ગુલાબી", "કાળો"), "પીળો", explanationGu = "Yellow (યેલો) એટલે પીળો.", skillTag = "Vocabulary"),
                LessonQuestion("l0_09_q3", QuestionType.FILL_BLANK, "Milk is ___ (સફેદ).", "ખાલી જગ્યા પૂરો:", "white", listOf("black", "white", "red", "green"), "white", explanationGu = "દૂધ સફેદ હોય છે — Milk is white.", skillTag = "Vocabulary"),
                LessonQuestion("l0_09_q4", QuestionType.SCRAMBLED_WORDS, "Arrange: The rose is red.", "શબ્દો ગોઠવો:", "The rose is red", listOf("red", "is", "The", "rose"), "The rose is red", scrambledTokens = listOf("red", "is", "The", "rose"), explanationGu = "The rose is red (ગુલાબ લાલ છે).", skillTag = "Sentence")
            )
        ),
        Lesson(
            id = "l0_10", levelIndex = 0, orderInLevel = 10,
            chapterTitle = "Everyday World", chapterTitleGu = "રોજિંદી દુનિયા",
            title = "Everyday Objects", titleGu = "રોજિંદી વસ્તુઓ",
            conceptGu = "આપણા ઘર, શાળા અને ઓફિસમાં રોજ વપરાતી વસ્તુઓના અંગ્રેજી નામ શીખીએ.",
            ruleGu = "'This is a ___' (આ એક ___ છે) બોલીને કોઈપણ વસ્તુ દર્શાવી શકો.",
            xpReward = 30,
            examples = listOf(
                LessonExample("Book / Pen / Bag", "પુસ્તક / કલમ / થેલો", "બુક / પેન / બેગ"),
                LessonExample("Table / Chair / Door", "ટેબલ / ખુરશી / દરવાજો", "ટેબલ / ચેર / ડોર"),
                LessonExample("Glass / Plate / Spoon", "પ્યાલો / થાળી / ચમચી", "ગ્લાસ / પ્લેટ / સ્પૂન"),
                LessonExample("This is my book.", "આ મારું પુસ્તક છે.", "ધિસ ઇઝ માય બુક.")
            ),
            questions = listOf(
                LessonQuestion("l0_10_q1", QuestionType.MATCH_MEANING, "What is 'Spoon'?", "'Spoon' એટલે શું?", "Spoon", listOf("થાળી", "ચમચી", "દરવાજો", "બારી"), "ચમચી", explanationGu = "Spoon (સ્પૂન) એટલે ચમચી.", skillTag = "Vocabulary"),
                LessonQuestion("l0_10_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'દરવાજો'", "'દરવાજો' એટલે:", "Door", listOf("Window", "Table", "Door", "Roof"), "Door", explanationGu = "Door (ડોર) એટલે દરવાજો.", skillTag = "Vocabulary"),
                LessonQuestion("l0_10_q3", QuestionType.LISTEN_SELECT, "Listen and choose the object:", "સાંભળેલી વસ્તુ પસંદ કરો:", "Window", listOf("Door", "Chair", "Window", "Clock"), "Window", explanationGu = "Window (વિન્ડો) એટલે બારી.", skillTag = "Listening"),
                LessonQuestion("l0_10_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'આ મારું પુસ્તક છે.'", "ગુજરાતીનું અંગ્રેજી કરો:", "This is my book.", listOf("This is my book.", "This is a chair.", "That is my pen.", "I am a book."), "This is my book.", explanationGu = "This is my book = આ મારું પુસ્તક છે.", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l0_11", levelIndex = 0, orderInLevel = 11,
            chapterTitle = "First Conversations", chapterTitleGu = "પહેલી વાતચીત",
            title = "Greetings & Polite Words", titleGu = "અભિવાદન અને વિનમ્ર શબ્દો",
            conceptGu = "અંગ્રેજીમાં કોઈને મળતી વખતે સમય પ્રમાણે અભિવાદન કરવું અને વિનમ્ર શબ્દો (Please, Thank you, Sorry) વાપરવા ખૂબ સારી આદત છે.",
            ruleGu = "સવારે: Good morning • બપોરે: Good afternoon • સાંજે: Good evening • રાત્રે સૂતી વખતે: Good night.",
            xpReward = 35,
            examples = listOf(
                LessonExample("Hello! / Good morning!", "નમસ્તે! / સુપ્રભાત!", "હેલો! / ગુડ મોર્નિંગ!"),
                LessonExample("How are you?", "તમે કેમ છો?", "હાઉ આર યુ?"),
                LessonExample("I am fine, thank you.", "હું મજામાં છું, આભાર.", "આઈ એમ ફાઈન, થેંક યુ."),
                LessonExample("Please / Excuse me / Sorry", "કૃપા કરીને / માફ કરશો / દિલગીર છું", "પ્લીઝ / એક્સક્યુઝ મી / સોરી")
            ),
            questions = listOf(
                LessonQuestion("l0_11_q1", QuestionType.COMPLETE_CONVO, "A: How are you?\nB: ___", "સંવાદ પૂર્ણ કરો:", "How are you?", listOf("I am fine, thank you.", "Good night.", "My book is red.", "Yes, Monday."), "I am fine, thank you.", explanationGu = "'How are you?' ના જવાબમાં 'I am fine, thank you.' કહેવાય.", skillTag = "Conversation"),
                LessonQuestion("l0_11_q2", QuestionType.MULTIPLE_CHOICE, "What do you say at 8 AM?", "સવારે 8 વાગ્યે શું કહેશો?", null, listOf("Good night", "Good morning", "Good evening", "Good afternoon"), "Good morning", explanationGu = "સવારના સમયે 'Good morning' કહેવાય.", skillTag = "Conversation"),
                LessonQuestion("l0_11_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'આભાર'", "'આભાર' માટે અંગ્રેજી શબ્દ:", "Thank you", listOf("Sorry", "Please", "Thank you", "Hello"), "Thank you", explanationGu = "Thank you (થેંક યુ) એટલે આભાર.", skillTag = "Vocabulary"),
                LessonQuestion("l0_11_q4", QuestionType.PRONUNCIATION, "Say aloud: 'Good morning, how are you?'", "બોલીને અભ્યાસ કરો:", "Good morning, how are you?", emptyList(), "Good morning how are you", explanationGu = "ગુડ મોર્નિંગ, હાઉ આર યુ? ખૂબ સરસ!", skillTag = "Speaking")
            )
        ),
        Lesson(
            id = "l0_12", levelIndex = 0, orderInLevel = 12,
            chapterTitle = "First Conversations", chapterTitleGu = "પહેલી વાતચીત",
            title = "Basic Introductions", titleGu = "તમારો પરિચય આપો",
            conceptGu = "તમારું નામ, શહેર અને તમે શું કરો છો તે અંગ્રેજીમાં કહેતા શીખો!",
            ruleGu = "નામ કહેવા: 'My name is ___.' • શહેર કહેવા: 'I am from ___.' • કામ કહેવા: 'I am a student.'",
            xpReward = 40,
            examples = listOf(
                LessonExample("My name is Het.", "મારું નામ હેત છે.", "માય નેમ ઇઝ હેત."),
                LessonExample("I am from Gujarat.", "હું ગુજરાતનો/ગુજરાતની છું.", "આઈ એમ ફ્રોમ ગુજરાત."),
                LessonExample("I am a student.", "હું વિદ્યાર્થી છું.", "આઈ એમ અ સ્ટુડન્ટ."),
                LessonExample("Nice to meet you!", "તમને મળીને આનંદ થયો!", "નાઈસ ટુ મીટ યુ!")
            ),
            questions = listOf(
                LessonQuestion("l0_12_q1", QuestionType.SCRAMBLED_WORDS, "Arrange: My name is Het.", "શબ્દો ગોઠવી પરિચય બનાવો:", "My name is Het", listOf("Het", "is", "My", "name"), "My name is Het", scrambledTokens = listOf("Het", "is", "My", "name"), explanationGu = "My name is Het = મારું નામ હેત છે.", skillTag = "Sentence"),
                LessonQuestion("l0_12_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'હું ગુજરાતથી છું.'", "અંગ્રેજી કરો:", "I am from Gujarat.", listOf("I am from Gujarat.", "My name is Gujarat.", "I go to Gujarat.", "Gujarat is good."), "I am from Gujarat.", explanationGu = "શહેર કે રાજ્ય જણાવવા 'I am from ___' વપરાય.", skillTag = "Translation"),
                LessonQuestion("l0_12_q3", QuestionType.FILL_BLANK, "Nice to ___ you!", "ખાલી જગ્યા પૂરો:", "Nice to meet you", listOf("meet", "eat", "sleep", "read"), "meet", explanationGu = "'Nice to meet you' = તમને મળીને આનંદ થયો.", skillTag = "Conversation"),
                LessonQuestion("l0_12_q4", QuestionType.WRITE_SENTENCE, "Write your introduction starting with 'My name is ...'", "તમારું નામ લખીને પરિચય આપો (My name is ...):", null, emptyList(), "My name is", acceptedAlternatives = listOf("I am"), explanationGu = "શાબાશ! 'My name is ___' અથવા 'I am ___' બંને સાચા છે.", skillTag = "Writing")
            )
        )
    )
}
