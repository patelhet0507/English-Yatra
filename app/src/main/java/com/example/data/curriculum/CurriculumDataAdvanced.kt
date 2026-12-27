package com.example.data.curriculum

import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

object CurriculumDataAdvanced {
    val lessons: List<Lesson> = listOf(
        // LEVEL 3 — Intermediate English (6 lessons)
        Lesson(
            id = "l3_01", levelIndex = 3, orderInLevel = 1,
            chapterTitle = "Intermediate Grammar", chapterTitleGu = "મધ્યમ વ્યાકરણ",
            title = "Present & Past Perfect", titleGu = "પૂર્ણ વર્તમાન અને પૂર્ણ ભૂતકાળ",
            conceptGu = "જે ક્રિયા હમણાં જ પૂરી થઈ છે અથવા ભૂતકાળમાં કોઈ બીજી ક્રિયા પહેલાં પૂરી થઈ હતી તેના માટે have/has/had + V3 વપરાય છે.",
            ruleGu = "Present Perfect: have/has + V3 (I have finished). Past Perfect: had + V3 (The train had left before I arrived).",
            xpReward = 45,
            examples = listOf(
                LessonExample("I have finished my work.", "મેં મારું કામ પૂરું કરી દીધું છે.", "આઈ હેવ ફિનિશ્ડ માય વર્ક."),
                LessonExample("She has visited Goa twice.", "તે બે વાર ગોવા ગઈ છે.", "શી હેઝ વિઝિટેડ ગોવા ટ્વાઈસ."),
                LessonExample("The bus had left when we arrived.", "અમે પહોંચ્યા ત્યારે બસ નીકળી ગઈ હતી.", "ધ બસ હેડ લેફ્ટ.")
            ),
            questions = listOf(
                LessonQuestion("l3_01_q1", QuestionType.FILL_BLANK, "I have ___ (see) that movie before.", "V3 રૂપ મૂકો:", null, listOf("see", "saw", "seen", "seeing"), "seen", explanationGu = "have પછી હંમેશા ત્રીજું રૂપ (V3: seen) આવે.", skillTag = "Tenses"),
                LessonQuestion("l3_01_q2", QuestionType.FILL_BLANK, "By the time I reached, the show ___ started.", "પહેલાંથી શરૂ થઈ ગયો હતો:", null, listOf("has", "had", "was", "did"), "had", explanationGu = "ભૂતકાળની બે ક્રિયાઓમાંથી પહેલી માટે 'had + V3' આવે.", skillTag = "Tenses"),
                LessonQuestion("l3_01_q3", QuestionType.ERROR_IDENTIFY, "Fix: 'She has went home.'", "ભૂલ શોધો:", null, listOf("went -> gone", "has -> have", "home -> house", "No error"), "went -> gone", explanationGu = "go નું V3 રૂપ 'gone' છે, 'went' નહીં.", skillTag = "Tenses"),
                LessonQuestion("l3_01_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'મેં મારો નાસ્તો કરી લીધો છે.'", "અંગ્રેજી કરો:", "I have had my breakfast.", listOf("I have had my breakfast.", "I eat breakfast tomorrow.", "I am eat breakfast.", "I breakfast did."), "I have had my breakfast.", explanationGu = "I have had (or eaten) my breakfast.", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l3_02", levelIndex = 3, orderInLevel = 2,
            chapterTitle = "Intermediate Grammar", chapterTitleGu = "મધ્યમ વ્યાકરણ",
            title = "Active & Passive Voice", titleGu = "કર્તરિ અને કર્મણિ પ્રયોગ",
            conceptGu = "જ્યારે ક્રિયા કરનાર કરતાં 'કઈ ક્રિયા થઈ' તે વધારે મહત્વનું હોય ત્યારે Passive Voice વપરાય છે.",
            ruleGu = "Active: Chef cooks food. Passive: Food is cooked by the chef (be + V3).",
            xpReward = 45,
            examples = listOf(
                LessonExample("English is spoken worldwide.", "વિશ્વભરમાં અંગ્રેજી બોલાય છે.", "ઈંગ્લિશ ઇઝ સ્પોકન વર્લ્ડવાઈડ."),
                LessonExample("The letter was sent yesterday.", "પત્ર ગઈકાલે મોકલાયો હતો.", "ધ લેટર વોઝ સેન્ટ યસ્ટરડે."),
                LessonExample("This app was built in India.", "આ એપ ભારતમાં બની હતી.", "ધિસ એપ વોઝ બિલ્ટ.")
            ),
            questions = listOf(
                LessonQuestion("l3_02_q1", QuestionType.MULTIPLE_CHOICE, "Passive of 'They make cars in Gujarat.'", "કર્મણિ વાક્ય પસંદ કરો:", null, listOf("Cars are made in Gujarat.", "Cars is made in Gujarat.", "Cars made in Gujarat.", "Cars are making in Gujarat."), "Cars are made in Gujarat.", explanationGu = "બહુવચન 'Cars' + 'are' + V3 'made'.", skillTag = "Grammar"),
                LessonQuestion("l3_02_q2", QuestionType.FILL_BLANK, "The window was ___ by the ball.", "V3 રૂપ:", null, listOf("break", "broke", "broken", "breaking"), "broken", explanationGu = "Passive માં was + broken (V3) આવે.", skillTag = "Grammar"),
                LessonQuestion("l3_02_q3", QuestionType.MULTIPLE_CHOICE, "When should we prefer passive voice?", "Passive Voice ક્યારે વપરાય?", null, listOf("When the action/result matters more than who did it", "Only in past tense", "Never in formal English", "Only with pronouns"), "When the action/result matters more than who did it", explanationGu = "જ્યારે પરિણામ/ક્રિયા મુખ્ય હોય ત્યારે Passive વપરાય.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l3_03", levelIndex = 3, orderInLevel = 3,
            chapterTitle = "Intermediate Grammar", chapterTitleGu = "મધ્યમ વ્યાકરણ",
            title = "Direct & Indirect Speech", titleGu = "પ્રત્યક્ષ અને પરોક્ષ કથન",
            conceptGu = "બીજાની કહેલી વાત પોતાના શબ્દોમાં જણાવવા Indirect (Reported) Speech વપરાય છે.",
            ruleGu = "સામાન્ય રીતે વર્તમાનકાળ → ભૂતકાળ થાય: \"I am happy\" → He said that he was happy.",
            xpReward = 45,
            examples = listOf(
                LessonExample("He said, \"I am tired.\" → He said he was tired.", "તેણે કહ્યું કે તે થાકેલો હતો.", "હી સેડ હી વોઝ ટાયર્ડ."),
                LessonExample("She asked, \"Where are you going?\" → She asked where I was going.", "તેણે પૂછ્યું કે હું ક્યાં જતો હતો.", "શી આસ્ક્ડ વેર આઈ વોઝ ગોઈંગ.")
            ),
            questions = listOf(
                LessonQuestion("l3_03_q1", QuestionType.MULTIPLE_CHOICE, "Report: Ravi said, \"I will call you.\"", "Indirect Speech:", null, listOf("Ravi said that he would call me.", "Ravi said that I will call you.", "Ravi say he calls me.", "Ravi said he calling me."), "Ravi said that he would call me.", explanationGu = "will → would અને I → he થાય.", skillTag = "Grammar"),
                LessonQuestion("l3_03_q2", QuestionType.FILL_BLANK, "She told ___ that she liked the song.", "told પછી કર્મ:", null, listOf("me", "to me", "I", "my"), "me", explanationGu = "'told' પછી સીધું 'me' આવે ('to' નથી આવતું).", skillTag = "Grammar"),
                LessonQuestion("l3_03_q3", QuestionType.ERROR_IDENTIFY, "Fix: 'He said me that he was busy.'", "ભૂલ શોધો:", null, listOf("said me -> told me (or said to me)", "was -> is", "busy -> busily", "No error"), "said me -> told me (or said to me)", explanationGu = "'told me' અથવા 'said to me' સાચું છે.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l3_04", levelIndex = 3, orderInLevel = 4,
            chapterTitle = "Complex Expression", chapterTitleGu = "જટિલ અભિવ્યક્તિ",
            title = "Conditional Sentences", titleGu = "શરતી વાક્યો (If Clauses)",
            conceptGu = "'જો આમ થશે તો તેમ થશે' કહેવા If સાથે 0, 1st અને 2nd Conditionals વપરાય છે.",
            ruleGu = "1st Conditional (શક્ય): If + present, will + V1. 2nd (કાલ્પનિક): If + past, would + V1.",
            xpReward = 45,
            examples = listOf(
                LessonExample("If it rains, we will stay home.", "જો વરસાદ પડશે તો આપણે ઘરે રહીશું.", "ઇફ ઇટ રેઈન્સ, વી વિલ સ્ટે હોમ."),
                LessonExample("If I had a million rupees, I would travel.", "જો મારી પાસે દસ લાખ હોય તો હું પ્રવાસ કરું.", "આઈ વુડ ટ્રાવેલ.")
            ),
            questions = listOf(
                LessonQuestion("l3_04_q1", QuestionType.FILL_BLANK, "If you study hard, you ___ pass.", "1st Conditional:", null, listOf("will", "would", "had", "were"), "will", explanationGu = "If + present (study) → will + V1 (pass).", skillTag = "Grammar"),
                LessonQuestion("l3_04_q2", QuestionType.FILL_BLANK, "If I ___ a bird, I would fly.", "કાલ્પનિક શરત:", null, listOf("am", "was", "were", "will be"), "were", explanationGu = "કાલ્પનિક વાક્યમાં 'If I were' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l3_04_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'જો તું સમયસર આવે તો મને ફોન કરજે.'", "અંગ્રેજી કરો:", "If you come on time, call me.", listOf("If you come on time, call me.", "If you came on time, will call.", "When you calling, come.", "Time call you."), "If you come on time, call me.", explanationGu = "શરતી વાક્યમાં પહેલો ભાગ સાદો વર્તમાનકાળ આવે.", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l3_05", levelIndex = 3, orderInLevel = 5,
            chapterTitle = "Complex Expression", chapterTitleGu = "જટિલ અભિવ્યક્તિ",
            title = "Comparatives & Superlatives", titleGu = "તુલનાત્મક વિશેષણો",
            conceptGu = "બે વસ્તુની સરખામણી કરવા Comparative (-er / more) અને સૌથી શ્રેષ્ઠ બતાવવા Superlative (-est / most) વપરાય.",
            ruleGu = "Tall → taller than → the tallest. Beautiful → more beautiful than → the most beautiful.",
            xpReward = 45,
            examples = listOf(
                LessonExample("Surat is bigger than Anand.", "સુરત આણંદ કરતાં મોટું છે.", "સુરત ઇઝ બિગર ધેન આણંદ."),
                LessonExample("This is the best book I have read.", "મેં વાંચેલું આ સૌથી ઉત્તમ પુસ્તક છે.", "ધિસ ઇઝ ધ બેસ્ટ બુક.")
            ),
            questions = listOf(
                LessonQuestion("l3_05_q1", QuestionType.FILL_BLANK, "This problem is ___ difficult than the last one.", "લાંબા વિશેષણની તુલના:", null, listOf("more", "most", "very", "er"), "more", explanationGu = "difficult પહેલાં 'more' વપરાય ('difficulter' ખોટું).", skillTag = "Grammar"),
                LessonQuestion("l3_05_q2", QuestionType.MULTIPLE_CHOICE, "Superlative of 'good' is:", "'good' નું શ્રેષ્ઠ રૂપ:", null, listOf("goodest", "better", "best", "most good"), "best", explanationGu = "good → better → the best.", skillTag = "Grammar"),
                LessonQuestion("l3_05_q3", QuestionType.ERROR_IDENTIFY, "Fix: 'She is tallest than me.'", "ભૂલ શોધો:", null, listOf("tallest -> taller", "than -> then", "She -> Her", "No error"), "tallest -> taller", explanationGu = "બે વ્યક્તિની તુલનામાં Comparative 'taller' આવે.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l3_06", levelIndex = 3, orderInLevel = 6,
            chapterTitle = "Complex Expression", chapterTitleGu = "જટિલ અભિવ્યક્તિ",
            title = "Reading & Paragraph Flow", titleGu = "વાંચન સમજ અને ફકરા લેખન",
            conceptGu = "અસરકારક ફકરા માટે Topic Sentence, Supporting Details અને Concluding Sentence વાપરવામાં આવે છે.",
            ruleGu = "જોડાણ શબ્દો: Firstly (પહેલાં), However (છતાં), Moreover (વધુમાં), Therefore (તેથી).",
            xpReward = 50,
            examples = listOf(
                LessonExample("Firstly, wake up early to plan your day.", "પહેલાં, તમારા દિવસની યોજના બનાવવા વહેલા ઊઠો.", "ફર્સ્ટલી, વેક અપ અર્લી."),
                LessonExample("Moreover, reading builds strong vocabulary.", "વધુમાં, વાંચનથી શબ્દભંડોળ મજબૂત બને છે.", "મોરઓવર, રીડિંગ બિલ્ડ્સ.")
            ),
            questions = listOf(
                LessonQuestion("l3_06_q1", QuestionType.FILL_BLANK, "It was raining heavily. ___, the match continued.", "વિરોધાભાસી જોડાણ:", null, listOf("However", "Therefore", "Firstly", "Because"), "However", explanationGu = "'However' એટલે 'તેમ છતાં'.", skillTag = "Reading"),
                LessonQuestion("l3_06_q2", QuestionType.MULTIPLE_CHOICE, "Read: 'Riya practiced speaking daily for 6 months. Soon, she cleared her interview confidently.' Why did she succeed?", "રીયા કેમ સફળ થઈ?", null, listOf("Daily consistent practice", "She skipped interviews", "She got lucky without practice", "She stopped learning"), "Daily consistent practice", explanationGu = "ફકરા મુજબ તેણે 6 મહિના રોજ બોલવાનો અભ્યાસ કર્યો.", skillTag = "Reading"),
                LessonQuestion("l3_06_q3", QuestionType.FILL_BLANK, "She worked hard; ___, she earned a promotion.", "પરિણામ દર્શાવવા:", null, listOf("therefore", "however", "although", "unless"), "therefore", explanationGu = "'Therefore' એટલે 'તેથી'.", skillTag = "Writing")
            )
        ),

        // LEVEL 4 — Upper Intermediate (5 lessons)
        Lesson(
            id = "l4_01", levelIndex = 4, orderInLevel = 1,
            chapterTitle = "Natural English", chapterTitleGu = "કુદરતી અંગ્રેજી",
            title = "Essential Phrasal Verbs", titleGu = "મહત્વના ફ્રેઝલ વર્બ્સ",
            conceptGu = "A phrasal verb combines a verb with a preposition/adverb to create a new meaning (e.g., give up = stop trying).",
            ruleGu = "Learn them in full sentences rather than word by word! Gujarati hint: અર્થ મૂળ શબ્દથી અલગ હોય છે.",
            xpReward = 50,
            examples = listOf(
                LessonExample("Never give up on your dreams.", "તમારા સપના ક્યારેય છોડશો નહીં.", "ગિવ અપ = હાર માનવી"),
                LessonExample("Please look after your health.", "તમારા સ્વાસ્થ્યનું ધ્યાન રાખો.", "લૂક આફ્ટર = સંભાળ રાખવી"),
                LessonExample("Let's catch up soon!", "ચાલો જલ્દી મળીએ / વાતો કરીએ!", "કેચ અપ = ફરી મળવું")
            ),
            questions = listOf(
                LessonQuestion("l4_01_q1", QuestionType.MULTIPLE_CHOICE, "What does 'put off' mean?", "'put off' નો અર્થ:", null, listOf("To postpone / delay", "To wear clothes", "To turn off light", "To run faster"), "To postpone / delay", explanationGu = "put off = કોઈ કામ પાછળ ઠેલવું / મુલતવી રાખવું.", skillTag = "Vocabulary"),
                LessonQuestion("l4_01_q2", QuestionType.FILL_BLANK, "Could you ___ the volume? It's too loud.", "અવાજ ઓછો કરો:", null, listOf("turn down", "turn up", "give up", "find out"), "turn down", explanationGu = "turn down = અવાજ ઘટાડવો (અથવા નકારવું).", skillTag = "Vocabulary"),
                LessonQuestion("l4_01_q3", QuestionType.MULTIPLE_CHOICE, "Meaning of 'figure out':", "", null, listOf("Understand / solve a problem", "Leave a room", "Forget something", "Argue loudly"), "Understand / solve a problem", explanationGu = "figure out = ઉકેલ શોધી કાઢવો.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l4_02", levelIndex = 4, orderInLevel = 2,
            chapterTitle = "Natural English", chapterTitleGu = "કુદરતી અંગ્રેજી",
            title = "Idioms & Expressions", titleGu = "રૂઢિપ્રયોગો અને કહેવતો",
            conceptGu = "Idioms make your English sound natural, expressive, and fluent.",
            ruleGu = "Do not translate idioms literally word-for-word; understand the hidden image behind them.",
            xpReward = 50,
            examples = listOf(
                LessonExample("A piece of cake", "ખૂબ જ સહેલું કામ", "અ પીસ ઓફ કેક"),
                LessonExample("Break a leg!", "શુભેચ્છા! (Good luck)", "બ્રેક અ લેગ"),
                LessonExample("Once in a blue moon", "ક્યારેક જ / ભાગ્યે જ", "વન્સ ઇન અ બ્લૂ મૂન")
            ),
            questions = listOf(
                LessonQuestion("l4_02_q1", QuestionType.MULTIPLE_CHOICE, "The exam was 'a piece of cake' means:", "", null, listOf("It was very easy", "It was delicious", "It was cancelled", "It was impossible"), "It was very easy", explanationGu = "A piece of cake = સાવ સહેલું કામ.", skillTag = "Idioms"),
                LessonQuestion("l4_02_q2", QuestionType.MULTIPLE_CHOICE, "'Hit the sack' means:", "", null, listOf("Go to sleep", "Start fighting", "Buy a bag", "Eat dinner"), "Go to sleep", explanationGu = "Hit the sack = સૂવા જવું.", skillTag = "Idioms"),
                LessonQuestion("l4_02_q3", QuestionType.MULTIPLE_CHOICE, "'Once in a blue moon' means:", "", null, listOf("Very rarely", "Every night", "Twice a day", "Always"), "Very rarely", explanationGu = "ભાગ્યે જ બનતી ઘટના માટે વપરાય છે.", skillTag = "Idioms")
            )
        ),
        Lesson(
            id = "l4_03", levelIndex = 4, orderInLevel = 3,
            chapterTitle = "Career & Workplace", chapterTitleGu = "કારકિર્દી અને ઓફિસ",
            title = "Professional Email Writing", titleGu = "વ્યાવસાયિક ઈમેલ લેખન",
            conceptGu = "Clear professional emails follow 4 parts: Subject, Polite Greeting, Concise Body, and Professional Sign-off.",
            ruleGu = "Avoid casual texting words ('u', 'pls', 'thx') in formal emails.",
            xpReward = 50,
            examples = listOf(
                LessonExample("I am writing to inquire about...", "હું ... વિશે પૂછપરછ કરવા લખી રહ્યો છું.", "ફોર્મલ શરૂઆત"),
                LessonExample("Please find the document attached.", "મહેરબાની કરીને જોડેલ દસ્તાવેજ જુઓ.", "અટેચમેન્ટ માટે"),
                LessonExample("Looking forward to your reply.", "તમારા જવાબની રાહ જોઈ રહ્યો છું.", "સમાપન વાક્ય")
            ),
            questions = listOf(
                LessonQuestion("l4_03_q1", QuestionType.MULTIPLE_CHOICE, "Best closing for a formal email to a manager:", "", null, listOf("Best regards,", "Bye dude!", "Thx u,", "See ya!"), "Best regards,", explanationGu = "'Best regards,' અથવા 'Sincerely,' સૌથી યોગ્ય છે.", skillTag = "Writing"),
                LessonQuestion("l4_03_q2", QuestionType.FILL_BLANK, "Please ___ the attached report.", "જોડેલ રિપોર્ટ તપાસો:", null, listOf("find", "throw", "hide", "cut"), "find", explanationGu = "Please find the attached report — standard email phrase.", skillTag = "Writing"),
                LessonQuestion("l4_03_q3", QuestionType.ERROR_IDENTIFY, "Which phrase is too informal for a client email?", "", null, listOf("Hey bro, send that asap", "Dear Ms. Shah,", "Thank you for your time.", "I look forward to hearing from you."), "Hey bro, send that asap", explanationGu = "ક્લાયન્ટ ઈમેલમાં 'Dear...' અને સભ્ય ભાષા વપરાય.", skillTag = "Writing")
            )
        ),
        Lesson(
            id = "l4_04", levelIndex = 4, orderInLevel = 4,
            chapterTitle = "Career & Workplace", chapterTitleGu = "કારકિર્દી અને ઓફિસ",
            title = "Job Interview Preparation", titleGu = "ઈન્ટરવ્યૂની તૈયારી",
            conceptGu = "Structure answers clearly using Present–Past–Future or the STAR method (Situation, Task, Action, Result).",
            ruleGu = "Never say 'My weakness is nothing' — show self-awareness and how you are improving.",
            xpReward = 55,
            examples = listOf(
                LessonExample("I am passionate about solving real problems.", "મને વાસ્તવિક સમસ્યાઓ ઉકેલવાનો ઉત્સાહ છે.", "પેશનેટ અબાઉટ"),
                LessonExample("In my previous role, I improved sales by 20%.", "મારી અગાઉની નોકરીમાં મેં વેચાણ 20% વધાર્યું.", "સિદ્ધિ જણાવવી")
            ),
            questions = listOf(
                LessonQuestion("l4_04_q1", QuestionType.MULTIPLE_CHOICE, "Best answer to 'Tell me about yourself':", "", null, listOf("Share your education, key skills, and career goals concisely", "Recite your entire childhood story", "Say 'read my resume'", "Stay silent"), "Share your education, key skills, and career goals concisely", explanationGu = "ટૂંકો, સ્પષ્ટ અને વ્યાવસાયિક પરિચય આપો.", skillTag = "Speaking"),
                LessonQuestion("l4_04_q2", QuestionType.COMPLETE_CONVO, "Interviewer: Why should we hire you?\nCandidate: ___", "", null, listOf("My skills match this role and I learn fast.", "Because I need money.", "I don't know.", "Maybe tomorrow."), "My skills match this role and I learn fast.", explanationGu = "કંપનીને તમે શું મૂલ્ય આપશો તે જણાવો.", skillTag = "Conversation"),
                LessonQuestion("l4_04_q3", QuestionType.PRONUNCIATION, "Practice aloud: 'Thank you for this opportunity.'", "બોલીને અભ્યાસ કરો:", "Thank you for this opportunity.", emptyList(), "Thank you for this opportunity", explanationGu = "ઈન્ટરવ્યૂના અંતે આ વાક્ય સારો પ્રભાવ પાડે છે.", skillTag = "Speaking")
            )
        ),
        Lesson(
            id = "l4_05", levelIndex = 4, orderInLevel = 5,
            chapterTitle = "Career & Workplace", chapterTitleGu = "કારકિર્દી અને ઓફિસ",
            title = "Public Speaking & Presentations", titleGu = "જાહેર વક્તવ્ય અને પ્રેઝન્ટેશન",
            conceptGu = "Great speakers use signposting phrases to guide their audience smoothly from start to finish.",
            ruleGu = "Pause after important points, maintain steady pace, and smile.",
            xpReward = 55,
            examples = listOf(
                LessonExample("Today, I would like to walk you through...", "આજે હું તમને ... સમજાવવા માંગુ છું.", "પ્રારંભ"),
                LessonExample("Let's move on to our next key point.", "ચાલો આપણા આગલા મુખ્ય મુદ્દા પર જઈએ.", "ટ્રાન્ઝિશન"),
                LessonExample("To summarize, consistency brings fluency.", "સારાંશમાં, નિયમિતતા પ્રવાહિતા લાવે છે.", "સમાપન")
            ),
            questions = listOf(
                LessonQuestion("l4_05_q1", QuestionType.FILL_BLANK, "Let's ___ on to the next slide.", "", null, listOf("move", "run", "jump", "sit"), "move", explanationGu = "move on to = આગળના મુદ્દા પર જવું.", skillTag = "Speaking"),
                LessonQuestion("l4_05_q2", QuestionType.MULTIPLE_CHOICE, "Best phrase to conclude a talk:", "", null, listOf("To wrap up, thank you all for listening.", "Anyway, I'm done.", "That's it bye.", "Wait I forgot."), "To wrap up, thank you all for listening.", explanationGu = "wrap up = સુંદર સમાપન કરવું.", skillTag = "Speaking"),
                LessonQuestion("l4_05_q3", QuestionType.MULTIPLE_CHOICE, "Why are brief pauses helpful during speeches?", "", null, listOf("They give listeners time to absorb key ideas", "They mean you forgot English", "They are prohibited", "They waste time"), "They give listeners time to absorb key ideas", explanationGu = "યોગ્ય વિરામ આત્મવિશ્વાસ દર્શાવે છે.", skillTag = "Speaking")
            )
        ),

        // LEVEL 5 — Advanced English (5 lessons)
        Lesson(
            id = "l5_01", levelIndex = 5, orderInLevel = 1,
            chapterTitle = "Executive Mastery", chapterTitleGu = "ઉચ્ચ પ્રભુત્વ",
            title = "Academic & Precise Vocabulary", titleGu = "શૈક્ષણિક અને ચોક્કસ શબ્દભંડોળ",
            conceptGu = "Replace vague words (very good, very big, fix) with precise, high-impact vocabulary.",
            ruleGu = "Very big → enormous/substantial • Very important → crucial/pivotal • Fix → resolve/rectify.",
            xpReward = 60,
            examples = listOf(
                LessonExample("This initiative had a profound impact.", "આ પહેલનો ઊંડો પ્રભાવ પડ્યો.", "પ્રોફાઉન્ડ = ઊંડો/ગહન"),
                LessonExample("We need a pragmatic solution.", "આપણને વ્યવહારુ ઉકેલની જરૂર છે.", "પ્રેગ્મેટિક = વ્યવહારુ")
            ),
            questions = listOf(
                LessonQuestion("l5_01_q1", QuestionType.MULTIPLE_CHOICE, "Best synonym for 'very important':", "", null, listOf("Crucial", "Tiny", "Casual", "Optional"), "Crucial", explanationGu = "Crucial / pivotal = અત્યંત મહત્વપૂર્ણ.", skillTag = "Vocabulary"),
                LessonQuestion("l5_01_q2", QuestionType.MULTIPLE_CHOICE, "What does 'pragmatic' mean?", "", null, listOf("Practical and realistic", "Emotional and impulsive", "Unclear", "Decorative"), "Practical and realistic", explanationGu = "Pragmatic = વ્યવહારિક દૃષ્ટિકોણ ધરાવતું.", skillTag = "Vocabulary"),
                LessonQuestion("l5_01_q3", QuestionType.FILL_BLANK, "Please ___ the issue before the launch.", "સમસ્યા ઉકેલો (formal):", null, listOf("rectify", "ignore", "magnify", "delay"), "rectify", explanationGu = "Rectify = ભૂલ સુધારવી / ઉકેલવી.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l5_02", levelIndex = 5, orderInLevel = 2,
            chapterTitle = "Executive Mastery", chapterTitleGu = "ઉચ્ચ પ્રભુત્વ",
            title = "Nuance & Conversational Tone", titleGu = "સૂક્ષ્મ અભિવ્યક્તિ અને લહેકો",
            conceptGu = "Advanced speakers soften disagreement diplomatically using hedging and polite framing.",
            ruleGu = "Instead of 'You are wrong', say 'I see your point; however, consider...'",
            xpReward = 60,
            examples = listOf(
                LessonExample("I see where you're coming from, yet...", "હું તમારો દૃષ્ટિકોણ સમજું છું, છતાં...", "સભ્ય અસંમતિ"),
                LessonExample("That's a valid concern; let's explore options.", "તે યોગ્ય ચિંતા છે; ચાલો વિકલ્પો વિચારીએ.", "મુત્સદ્દી પ્રતિભાવ")
            ),
            questions = listOf(
                LessonQuestion("l5_02_q1", QuestionType.MULTIPLE_CHOICE, "Most diplomatic way to disagree:", "", null, listOf("I appreciate your perspective, though I lean toward a different approach.", "That idea makes zero sense.", "You never listen.", "Stop talking."), "I appreciate your perspective, though I lean toward a different approach.", explanationGu = "પહેલાં સામા પક્ષની વાત સ્વીકારીને પછી તમારો વિચાર મૂકો.", skillTag = "Conversation"),
                LessonQuestion("l5_02_q2", QuestionType.MULTIPLE_CHOICE, "What is 'hedging' in communication?", "", null, listOf("Using cautious, softer language like 'may', 'tend to', 'appears'", "Shouting louder", "Avoiding all questions", "Speaking faster"), "Using cautious, softer language like 'may', 'tend to', 'appears'", explanationGu = "Hedging makes claims measured and professional.", skillTag = "Communication")
            )
        ),
        Lesson(
            id = "l5_03", levelIndex = 5, orderInLevel = 3,
            chapterTitle = "Executive Mastery", chapterTitleGu = "ઉચ્ચ પ્રભુત્વ",
            title = "Critical Reading & Analysis", titleGu = "વિવેચનાત્મક વાંચન",
            conceptGu = "Distinguish facts from opinions, detect assumptions, and evaluate evidence before accepting claims.",
            ruleGu = "Watch for signal words: 'allegedly', 'studies indicate', 'presumably', 'undeniably'.",
            xpReward = 60,
            examples = listOf(
                LessonExample("Correlation does not imply causation.", "સહસંબંધ એટલે કારણ-પરિણામ નહીં.", "તાર્કિક વિચાર"),
                LessonExample("The report substantiates its claim with data.", "રિપોર્ટ ડેટા દ્વારા તેના દાવાને સમર્થન આપે છે.", "સબસ્ટેન્શિએટ્સ")
            ),
            questions = listOf(
                LessonQuestion("l5_03_q1", QuestionType.MULTIPLE_CHOICE, "Which statement is a verifiable fact?", "", null, listOf("Water boils at 100°C at sea level.", "Winter is the best season.", "Cricket is more exciting than football.", "Blue is prettier than green."), "Water boils at 100°C at sea level.", explanationGu = "A fact can be objectively tested and verified.", skillTag = "Reading"),
                LessonQuestion("l5_03_q2", QuestionType.MULTIPLE_CHOICE, "Meaning of 'substantiate':", "", null, listOf("Provide evidence to prove", "Guess randomly", "Exaggerate", "Hide facts"), "Provide evidence to prove", explanationGu = "Substantiate = પુરાવા સાથે સાબિત કરવું.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l5_04", levelIndex = 5, orderInLevel = 4,
            chapterTitle = "Global Influence", chapterTitleGu = "વૈશ્વિક પ્રભાવ",
            title = "Negotiation Skills", titleGu = "વાટાઘાટોની કળા",
            conceptGu = "Successful negotiation aims for win-win outcomes using calm, collaborative English.",
            ruleGu = "Use conditional proposals: 'If you can expedite delivery, we can commit to a larger order.'",
            xpReward = 65,
            examples = listOf(
                LessonExample("Would you be open to meeting halfway?", "શું તમે વચ્ચેનો રસ્તો કાઢવા તૈયાર છો?", "સમાધાન"),
                LessonExample("Let's align on priorities before finalizing pricing.", "કિંમત નક્કી કરતાં પહેલાં પ્રાથમિકતાઓ નક્કી કરીએ.", "વ્યાવસાયિક ભાષા")
            ),
            questions = listOf(
                LessonQuestion("l5_04_q1", QuestionType.MULTIPLE_CHOICE, "What does 'meet halfway' mean?", "", null, listOf("Both sides compromise to reach agreement", "Meet at a café", "Cancel the deal", "Refuse to negotiate"), "Both sides compromise to reach agreement", explanationGu = "બંને પક્ષો થોડું સમાધાન કરે.", skillTag = "Negotiation"),
                LessonQuestion("l5_04_q2", QuestionType.COMPLETE_CONVO, "Client: The fee is slightly over budget.\nYou: ___", "", null, listOf("Let's review the scope to find a mutually workable package.", "Too bad, pay full price.", "Forget it then.", "Budget is wrong."), "Let's review the scope to find a mutually workable package.", explanationGu = "Collaborative framing keeps the deal alive.", skillTag = "Negotiation")
            )
        ),
        Lesson(
            id = "l5_05", levelIndex = 5, orderInLevel = 5,
            chapterTitle = "Global Influence", chapterTitleGu = "વૈશ્વિક પ્રભાવ",
            title = "Debate & Spontaneous Fluency", titleGu = "ચર્ચા અને સ્વયંસ્ફૂર્ત પ્રવાહિતા",
            conceptGu = "Think in English using the PREP framework: Point → Reason → Example → Point.",
            ruleGu = "Never freeze on a missing word — paraphrase smoothly and keep speaking.",
            xpReward = 65,
            examples = listOf(
                LessonExample("My stance is that technology empowers rural learners.", "મારું મંતવ્ય છે કે ટેકનોલોજી ગ્રામીણ વિદ્યાર્થીઓને સશક્ત બનાવે છે.", "પોઈન્ટ"),
                LessonExample("On the contrary, balanced use prevents fatigue.", "તેનાથી વિપરીત, સંતુલિત ઉપયોગ થાક અટકાવે છે.", "પ્રતિવાદ")
            ),
            questions = listOf(
                LessonQuestion("l5_05_q1", QuestionType.MULTIPLE_CHOICE, "What does PREP stand for?", "", null, listOf("Point, Reason, Example, Point", "Pause, Read, Edit, Print", "Plan, Rest, Eat, Play", "Prepare, Run, End, Pass"), "Point, Reason, Example, Point", explanationGu = "PREP instantly organizes spontaneous answers.", skillTag = "Speaking"),
                LessonQuestion("l5_05_q2", QuestionType.WRITE_SENTENCE, "State one reason why learning English helps you (1 sentence):", "અંગ્રેજી શીખવાનો એક ફાયદો લખો:", null, emptyList(), "English helps", acceptedAlternatives = listOf("I", "English", "helps", "career", "learn"), explanationGu = "Excellent! Clear, confident expression is the final milestone of English Yatra.", skillTag = "Writing")
            )
        )
    )
}
