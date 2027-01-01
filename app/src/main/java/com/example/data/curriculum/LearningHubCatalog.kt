package com.example.data.curriculum

data class ShadowingLine(
    val speaker: String,
    val english: String,
    val gujarati: String
)

data class ShadowingDialogue(
    val id: String,
    val title: String,
    val titleGu: String,
    val contextTag: String,
    val lines: List<ShadowingLine>
)

data class GrammarCheatEntry(
    val id: String,
    val category: String,
    val title: String,
    val formula: String,
    val exampleEn: String,
    val exampleGu: String,
    val gujaratiTrapGu: String
)

data class SentenceBuildDrill(
    val id: String,
    val promptGu: String,
    val words: List<String>,
    val correctSentence: String,
    val tipGu: String
)

data class GoalTrackStep(
    val id: String,
    val title: String,
    val titleGu: String,
    val keyPhrase: String,
    val prompt: String,
    val xpReward: Int
)

data class GoalTrackDef(
    val id: String,
    val title: String,
    val titleGu: String,
    val tagline: String,
    val colorHex: Long,
    val steps: List<GoalTrackStep>
)

data class DuelQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correct: String,
    val tag: String
)

data class LeagueTier(
    val name: String,
    val minWeeklyXp: Long,
    val maxWeeklyXp: Long?,
    val colorHex: Long
)

object LearningHubCatalog {
    val leagueTiers: List<LeagueTier> = listOf(
        LeagueTier("Bronze", 0L, 149L, 0xFF9C6B43L),
        LeagueTier("Silver", 150L, 349L, 0xFF7B858CL),
        LeagueTier("Gold", 350L, 699L, 0xFFB8893DL),
        LeagueTier("Emerald", 700L, 1199L, 0xFF1E6B52L),
        LeagueTier("Diamond", 1200L, null, 0xFF4F6D9AL)
    )

    fun leagueForWeeklyXp(weeklyXp: Long): LeagueTier =
        leagueTiers.lastOrNull { weeklyXp >= it.minWeeklyXp } ?: leagueTiers.first()

    fun nextLeague(current: LeagueTier): LeagueTier? {
        val idx = leagueTiers.indexOfFirst { it.name == current.name }
        return if (idx in 0 until leagueTiers.lastIndex) leagueTiers[idx + 1] else null
    }

    val shadowingDialogues: List<ShadowingDialogue> = listOf(
        ShadowingDialogue(
            id = "sh_airport",
            title = "Airport Check-In",
            titleGu = "એરપોર્ટ ચેક-ઇન",
            contextTag = "Travel",
            lines = listOf(
                ShadowingLine("Agent", "Good morning! May I see your passport and boarding pass?", "શુભ સવાર! શું હું તમારો પાસપોર્ટ અને બોર્ડિંગ પાસ જોઈ શકું?"),
                ShadowingLine("You", "Sure, here you go. Could I get a window seat if available?", "ચોક્કસ, આ રહ્યું. જો ઉપલબ્ધ હોય તો મને વિન્ડો સીટ મળી શકે?"),
                ShadowingLine("Agent", "Let me check. Yes, seat 14A is open. Are you checking any bags?", "હું તપાસી લઉં. હા, સીટ 14A ખાલી છે. શું તમે કોઈ બેગ જમા કરાવશો?"),
                ShadowingLine("You", "Just this one suitcase, and I have a small backpack as carry-on.", "બસ આ એક સૂટકેસ, અને મારી પાસે નાનો બેકપેક કેરી-ઓન છે.")
            )
        ),
        ShadowingDialogue(
            id = "sh_standup",
            title = "Morning Office Standup",
            titleGu = "ઓફિસ મોર્નિંગ મીટિંગ",
            contextTag = "Career",
            lines = listOf(
                ShadowingLine("Lead", "Morning everyone! What's on your plate today?", "સૌને શુભ સવાર! આજે તમારા શું કામ છે?"),
                ShadowingLine("You", "Yesterday I finished the client report and sent it for review.", "ગઈકાલે મેં ક્લાયન્ટ રિપોર્ટ પૂરો કરીને રિવ્યૂ માટે મોકલ્યો."),
                ShadowingLine("You", "Today I'll wrap up the presentation slides before lunch.", "આજે હું લંચ પહેલાં પ્રેઝન્ટેશન સ્લાઇડ્સ પૂરી કરીશ."),
                ShadowingLine("Lead", "Great! Let me know if anything slows you down.", "સરસ! જો કંઈ અટકે તો મને જણાવજો.")
            )
        ),
        ShadowingDialogue(
            id = "sh_doctor",
            title = "Doctor Visit",
            titleGu = "ડૉક્ટરની મુલાકાત",
            contextTag = "Daily Life",
            lines = listOf(
                ShadowingLine("Doctor", "What brings you in today?", "આજે તમને શું તકલીફ છે?"),
                ShadowingLine("You", "I've had a mild fever and a sore throat since Tuesday.", "મંગળવારથી મને હળવો તાવ અને ગળામાં દુખાવો છે."),
                ShadowingLine("Doctor", "Take these tablets twice a day after meals and rest well.", "આ ગોળીઓ જમ્યા પછી દિવસમાં બે વાર લો અને પૂરતો આરામ કરો."),
                ShadowingLine("You", "Thank you, Doctor. Should I come back if it doesn't improve?", "આભાર ડૉક્ટર. જો સારું ન થાય તો ફરી બતાવવા આવું?")
            )
        ),
        ShadowingDialogue(
            id = "sh_cafe",
            title = "Ordering at a Café",
            titleGu = "કાફેમાં ઓર્ડર",
            contextTag = "Social",
            lines = listOf(
                ShadowingLine("Barista", "Hi there! What can I get started for you?", "નમસ્તે! હું તમારા માટે શું બનાવું?"),
                ShadowingLine("You", "Could I have a medium cappuccino with less sugar, please?", "મને ઓછી ખાંડવાળી મીડિયમ કેપુચીનો મળશે?"),
                ShadowingLine("Barista", "Of course! For here or to go?", "ચોક્કસ! અહીં પીશો કે સાથે લઈ જશો?"),
                ShadowingLine("You", "For here, thanks. And could I also get a glass of warm water?", "અહીં જ, આભાર. અને એક ગ્લાસ ગરમ પાણી પણ મળશે?")
            )
        )
    )

    val grammarCheatSheet: List<GrammarCheatEntry> = listOf(
        GrammarCheatEntry("g_ps", "Tenses", "Simple Present", "Subject + V1 (he/she/it + s/es)", "She speaks English fluently.", "તે સરસ અંગ્રેજી બોલે છે.", "Don't say 'She speak' or 'He go' — always add -s/-es for he/she/it."),
        GrammarCheatEntry("g_pc", "Tenses", "Present Continuous", "am / is / are + V-ing", "I am preparing for my interview.", "હું ઈન્ટરવ્યૂની તૈયારી કરી રહ્યો છું.", "Never skip am/is/are ('I preparing' is incomplete)."),
        GrammarCheatEntry("g_pp", "Tenses", "Present Perfect", "have / has + V3", "I have finished my work.", "મેં મારું કામ પૂરું કરી દીધું છે.", "Use V3 ('seen', 'gone', 'done'), never V2 ('saw', 'went')."),
        GrammarCheatEntry("g_sp", "Tenses", "Simple Past", "Subject + V2 / did + V1", "Did you call him yesterday?", "શું તેં ગઈકાલે તેને ફોન કર્યો?", "After 'did', ALWAYS use base verb V1 ('Did you go', NOT 'Did you went')."),
        GrammarCheatEntry("g_in_on_at", "Prepositions", "In · On · At (Time)", "in (month/year) · on (day/date) · at (exact time)", "Meet me on Monday at 9 AM in May.", "સોમવારે સવારે 9 વાગ્યે મે મહિનામાં મળજે.", "Never say 'in Monday' or 'on 9 AM'."),
        GrammarCheatEntry("g_for_since", "Prepositions", "Since vs For", "since + starting point · for + duration", "I've lived here since 2020 (for 6 years).", "હું 2020 થી (6 વર્ષથી) અહીં રહું છું.", "Use 'since' with Monday/2020/morning, 'for' with 2 hours/3 days."),
        GrammarCheatEntry("g_articles", "Articles", "A · An · The", "an + vowel SOUND · a + consonant SOUND · the + specific", "Wait for an hour at the station.", "સ્ટેશન પર એક કલાક રાહ જો.", "'Hour' sounds like 'our' (vowel sound) → 'an hour'; 'University' starts with 'yu' → 'a university'."),
        GrammarCheatEntry("g_cond", "Conditionals", "1st & 2nd Conditional", "If + present, will + V1 | If + past, would + V1", "If I had time, I would travel more.", "જો મારી પાસે સમય હોય તો હું વધુ પ્રવાસ કરું.", "Never put 'will' directly inside the 'if' clause."),
        GrammarCheatEntry("g_gu_trap1", "Gujarati Traps", "Discuss / Order / Return", "No extra preposition after these verbs", "Let's discuss the plan. (NOT discuss about)", "ચાલો યોજના વિશે ચર્ચા કરીએ.", "Gujarati 'વિશે/પાછું' causes extra 'about/back' — drop them in English."),
        GrammarCheatEntry("g_gu_trap2", "Gujarati Traps", "Good at / Married to / Proud of", "Fixed adjective + preposition pairs", "She is good at math and proud of her work.", "તે ગણિતમાં સારી છે અને પોતાના કામ પર ગર્વ કરે છે.", "Avoid 'good in math' or 'married with him'.")
    )

    val sentenceDrills: List<SentenceBuildDrill> = listOf(
        SentenceBuildDrill("sb_1", "શું હું તમારી મદદ કરી શકું?", listOf("May", "I", "help", "you", "today?"), "May I help you today?", "Polite modal 'May I' starts the question."),
        SentenceBuildDrill("sb_2", "તે દરરોજ સવારે ચાલે છે.", listOf("She", "walks", "every", "morning."), "She walks every morning.", "Add -s to the verb with he/she/it."),
        SentenceBuildDrill("sb_3", "મેં મારું કામ પૂરું કર્યું છે.", listOf("I", "have", "finished", "my", "work."), "I have finished my work.", "Present Perfect = have + V3."),
        SentenceBuildDrill("sb_4", "જો વરસાદ પડશે તો આપણે ઘરે રહીશું.", listOf("If", "it", "rains,", "we", "will", "stay", "home."), "If it rains, we will stay home.", "Keep 'if' clause in present tense."),
        SentenceBuildDrill("sb_5", "ચાલો આ યોજનાની ચર્ચા કરીએ.", listOf("Let's", "discuss", "the", "plan", "now."), "Let's discuss the plan now.", "No 'about' after 'discuss'."),
        SentenceBuildDrill("sb_6", "મિટિંગ સોમવારે સવારે 10 વાગ્યે છે.", listOf("The", "meeting", "is", "on", "Monday", "at", "10 AM."), "The meeting is on Monday at 10 AM.", "Use 'on' for days and 'at' for times.")
    )

    val goalTracks: List<GoalTrackDef> = listOf(
        GoalTrackDef(
            id = "career",
            title = "Job Interviews & Office",
            titleGu = "ઈન્ટરવ્યૂ અને ઓફિસ અંગ્રેજી",
            tagline = "Stand out in meetings, emails, and interviews",
            colorHex = 0xFF18453AL,
            steps = listOf(
                GoalTrackStep("tr_c1", "60-Second Self Intro", "ટૂંકો પરિચય", "I bring 3 years of hands-on experience in...", "Introduce your background, top skill, and goal in 3 lines.", 30),
                GoalTrackStep("tr_c2", "Daily Status Update", "દૈનિક કામનો રિપોર્ટ", "Yesterday I wrapped up..., today I'm focusing on...", "Give a crisp 2-line update on something you finished today.", 30),
                GoalTrackStep("tr_c3", "Polite Pushback", "સભ્ય અસંમતિ", "I see your point; however, if we prioritize...", "Politely suggest a safer deadline to your manager.", 35),
                GoalTrackStep("tr_c4", "Strengths & Growth", "તાકાત અને સુધારો", "One area I'm actively sharpening is...", "Name one strength and one habit you are improving.", 35)
            )
        ),
        GoalTrackDef(
            id = "ielts",
            title = "IELTS & TOEFL Prep",
            titleGu = "IELTS / TOEFL તૈયારી",
            tagline = "Coherence, linking words, and Band 7+ responses",
            colorHex = 0xFF4F5D8AL,
            steps = listOf(
                GoalTrackStep("tr_i1", "Part 1 Fluency Opener", "સરળ શરૂઆત", "Generally speaking, I'm quite drawn to...", "Answer: Do you prefer mornings or evenings?", 30),
                GoalTrackStep("tr_i2", "Opinion Essay Thesis", "મત લેખન", "While technology introduces challenges, its benefits outweigh...", "Write one balanced thesis sentence on online learning.", 35),
                GoalTrackStep("tr_i3", "High-Band Linking", "ઉચ્ચ જોડાણ શબ્દો", "Furthermore, Consequently, Conversely, Nevertheless", "Connect two contrasting ideas using 'Nevertheless'.", 35),
                GoalTrackStep("tr_i4", "2-Minute Cue Card", "ક્યૂ કાર્ડ વક્તવ્ય", "I'd like to talk about a skill that transformed...", "Outline a 3-point story (What, How, Why it mattered).", 40)
            )
        ),
        GoalTrackDef(
            id = "travel",
            title = "Travel & Abroad Survival",
            titleGu = "પ્રવાસ અને વિદેશ અંગ્રેજી",
            tagline = "Airports, hotels, directions, and emergencies",
            colorHex = 0xFFB06A3BL,
            steps = listOf(
                GoalTrackStep("tr_t1", "Airport & Immigration", "એરપોર્ટ અને ઈમિગ્રેશન", "I'm visiting for tourism and staying for ten days.", "State your trip purpose and hotel address clearly.", 25),
                GoalTrackStep("tr_t2", "Hotel Check-In", "હોટલ ચેક-ઇન", "Could we request a late checkout or extra towel?", "Ask politely for early check-in and Wi-Fi password.", 25),
                GoalTrackStep("tr_t3", "Asking Directions", "રસ્તો પૂછવો", "Excuse me, what's the quickest way to the station?", "Ask how to reach the nearest metro station.", 25),
                GoalTrackStep("tr_t4", "Pharmacy & Help", "મદદ અને દવા", "Could you recommend something mild for a headache?", "Explain a mild symptom calmly to a pharmacist.", 30)
            )
        ),
        GoalTrackDef(
            id = "social",
            title = "Family & Daily Social",
            titleGu = "રોજિંદી અને સામાજિક વાતચીત",
            tagline = "Warm small talk, hosting, phone calls, and confidence",
            colorHex = 0xFF7D4E6DL,
            steps = listOf(
                GoalTrackStep("tr_s1", "Warm Small Talk", "હળવી વાતચીત", "It's lovely to finally meet you! How was your trip?", "Start a warm conversation with a new neighbor.", 25),
                GoalTrackStep("tr_s2", "Polite Phone Calls", "ફોન પર વાત", "Hi, this is... Is now a good time for a quick chat?", "Practice a polite opening and closing for a call.", 25),
                GoalTrackStep("tr_s3", "Giving Compliments", "પ્રશંસા કરવી", "I really admire how calm you stay under pressure.", "Share one genuine compliment in natural English.", 25),
                GoalTrackStep("tr_s4", "Saying No Gracefully", "સભ્ય રીતે ના પાડવી", "Thank you for inviting me — I'll have to sit this one out.", "Decline an invitation warmly without sounding rude.", 30)
            )
        )
    )

    val duelQuestions: List<DuelQuestion> = listOf(
        DuelQuestion("d1", "Synonym of 'Crucial'?", listOf("Essential", "Tiny", "Optional", "Slow"), "Essential", "Vocab"),
        DuelQuestion("d2", "Wait for ___ hour.", listOf("a", "an", "the", "no word"), "an", "Articles"),
        DuelQuestion("d3", "Did you ___ the email?", listOf("sent", "send", "sending", "sends"), "send", "Grammar"),
        DuelQuestion("d4", "Meeting is ___ Friday.", listOf("in", "on", "at", "by"), "on", "Prep"),
        DuelQuestion("d5", "Meaning of 'Break the ice':", listOf("Start a friendly chat", "Drop a glass", "End a call", "Freeze water"), "Start a friendly chat", "Idiom"),
        DuelQuestion("d6", "She ___ lived here since 2019.", listOf("has", "have", "is", "did"), "has", "Tenses"),
        DuelQuestion("d7", "Choose the correct pair:", listOf("Make a decision", "Do a decision", "Run a decision", "Put a decision"), "Make a decision", "Collocation"),
        DuelQuestion("d8", "Fix: 'Discuss ___ the plan.'", listOf("(no preposition)", "about", "on", "for"), "(no preposition)", "Trap"),
        DuelQuestion("d9", "Meaning of 'Pragmatic':", listOf("Practical & realistic", "Angry", "Confusing", "Shy"), "Practical & realistic", "Vocab"),
        DuelQuestion("d10", "___ the rain, we went out.", listOf("Despite", "Although", "Because", "During"), "Despite", "Grammar"),
        DuelQuestion("d11", "Best synonym for 'Rectify':", listOf("Correct", "Delay", "Ignore", "Split"), "Correct", "Vocab"),
        DuelQuestion("d12", "She is good ___ English.", listOf("at", "in", "on", "with"), "at", "Prep"),
        DuelQuestion("d13", "'Once in a blue moon' means:", listOf("Very rarely", "Every night", "Always", "Twice a day"), "Very rarely", "Idiom"),
        DuelQuestion("d14", "I've studied ___ three hours.", listOf("for", "since", "from", "by"), "for", "Prep"),
        DuelQuestion("d15", "Tighter edit for 'due to the fact that':", listOf("Because", "Therefore", "Although", "While"), "Because", "Style"),
        DuelQuestion("d16", "If I ___ you, I'd accept.", listOf("were", "am", "was be", "will"), "were", "Conditional"),
        DuelQuestion("d17", "Meaning of 'Hit the nail on the head':", listOf("Describe something exactly", "Build a shelf", "Get angry", "Miss a chance"), "Describe something exactly", "Idiom"),
        DuelQuestion("d18", "Antonym of 'Scarce':", listOf("Abundant", "Rare", "Small", "Brief"), "Abundant", "Vocab")
    )
}
