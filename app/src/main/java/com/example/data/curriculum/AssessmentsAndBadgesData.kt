package com.example.data.curriculum

import com.example.data.model.AchievementDef
import com.example.data.model.AchievementMetric
import com.example.data.model.AssessmentDef
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

object AssessmentsAndBadgesData {
    val achievements: List<AchievementDef> = listOf(
        AchievementDef("first_lesson", "First Step", "પહેલું પગલું", "Complete your very first lesson", "તમારો પહેલો પાઠ પૂર્ણ કરો", "🌱", 25, 1, AchievementMetric.LESSONS_COMPLETED),
        AchievementDef("five_lessons", "Fast Starter", "ઝડપી શરૂઆત", "Complete 5 lessons", "5 પાઠ પૂર્ણ કરો", "🚀", 40, 5, AchievementMetric.LESSONS_COMPLETED),
        AchievementDef("fifteen_lessons", "Yatra Explorer", "યાત્રા સંશોધક", "Complete 15 lessons", "15 પાઠ પૂર્ણ કરો", "🧭", 80, 15, AchievementMetric.LESSONS_COMPLETED),
        AchievementDef("vocab_25", "Word Collector", "શબ્દ સંગ્રાહક", "Learn or review 25 words", "25 શબ્દો શીખો", "📚", 40, 25, AchievementMetric.WORDS_LEARNED),
        AchievementDef("vocab_100", "Century Scholar", "100 શબ્દો પૂર્ણ", "Learn 100 English words", "100 અંગ્રેજી શબ્દો શીખો", "🏅", 100, 100, AchievementMetric.WORDS_LEARNED),
        AchievementDef("streak_3", "3-Day Spark", "૩ દિવસનો સ્ટ્રીક", "Learn 3 days in a row", "સતત 3 દિવસ અભ્યાસ", "🔥", 30, 3, AchievementMetric.STREAK_DAYS),
        AchievementDef("streak_7", "Week Warrior", "૭ દિવસનો સ્ટ્રીક", "Maintain a 7-day streak", "સતત 7 દિવસ અભ્યાસ", "⚡", 75, 7, AchievementMetric.STREAK_DAYS),
        AchievementDef("xp_500", "Rising Star", "ઊગતો તારો", "Earn 500 total XP", "500 XP મેળવો", "⭐", 50, 500, AchievementMetric.TOTAL_XP),
        AchievementDef("xp_1000", "XP Champion", "૧,૦૦૦ XP વિજેતા", "Achieve 1,000 XP", "1,000 XP પૂરા કરો", "🏆", 100, 1000, AchievementMetric.TOTAL_XP),
        AchievementDef("perfect_3", "Grammar Master", "વ્યાકરણ નિષ્ણાત", "Score 100% on 3 lessons", "3 પાઠમાં 100% ગુણ", "🎯", 60, 3, AchievementMetric.PERFECT_LESSONS),
        AchievementDef("level_2", "Elementary Hero", "પ્રાથમિક વીર", "Unlock Level 2", "લેવલ 2 અનલોક કરો", "🎓", 75, 2, AchievementMetric.LEVEL_REACHED),
        AchievementDef("level_4", "Speaking Champion", "વાક્પટુ ચેમ્પિયન", "Unlock Level 4", "લેવલ 4 અનલોક કરો", "👑", 120, 4, AchievementMetric.LEVEL_REACHED),
        AchievementDef("level_6", "Executive Voice", "વ્યાવસાયિક સ્વર", "Reach Level 6", "લેવલ 6 સુધી પહોંચો", "💼", 150, 6, AchievementMetric.LEVEL_REACHED),
        AchievementDef("level_8", "Rhetoric Master", "તર્ક અને વાક્ચાતુર્ય", "Reach Level 8", "લેવલ 8 સુધી પહોંચો", "🏛️", 200, 8, AchievementMetric.LEVEL_REACHED),
        AchievementDef("level_10", "Infinite Traveller", "અનંત યાત્રિક", "Advance to Level 10+", "લેવલ 10+ અનલોક કરો", "🌟", 250, 10, AchievementMetric.LEVEL_REACHED)
    )

    val assessments: List<AssessmentDef> = listOf(
        AssessmentDef(
            id = "placement_test",
            type = "placement",
            title = "Initial Placement Test",
            titleGu = "પ્રારંભિક સ્તર કસોટી",
            descriptionGu = "તમારું સાચું અંગ્રેજી લેવલ જાણવા 8 ઝડપી પ્રશ્નો આપો.",
            levelIndex = 0,
            passingScore = 60,
            questions = listOf(
                LessonQuestion("pt_1", QuestionType.MULTIPLE_CHOICE, "What is 'સફરજન' in English?", "", "Apple", listOf("Banana", "Apple", "Orange", "Mango"), "Apple", explanationGu = "Apple = સફરજન.", skillTag = "Vocabulary"),
                LessonQuestion("pt_2", QuestionType.FILL_BLANK, "I ___ a student.", "", null, listOf("is", "am", "are", "were"), "am", explanationGu = "I સાથે 'am' આવે.", skillTag = "Grammar"),
                LessonQuestion("pt_3", QuestionType.FILL_BLANK, "She eats ___ apple every day.", "", null, listOf("a", "an", "the", "no article"), "an", explanationGu = "apple સ્વર અવાજથી શરૂ થાય છે.", skillTag = "Articles"),
                LessonQuestion("pt_4", QuestionType.FILL_BLANK, "Yesterday, we ___ to Surat.", "", null, listOf("go", "went", "gone", "going"), "went", explanationGu = "Yesterday = ભૂતકાળ (went).", skillTag = "Tenses"),
                LessonQuestion("pt_5", QuestionType.ERROR_IDENTIFY, "Fix: 'Did you went there?'", "", null, listOf("went -> go", "Did -> Do", "there -> here", "No error"), "went -> go", explanationGu = "Did પછી મૂળ ક્રિયાપદ 'go' આવે.", skillTag = "Grammar"),
                LessonQuestion("pt_6", QuestionType.FILL_BLANK, "If it rains, I ___ stay home.", "", null, listOf("will", "would", "had", "was"), "will", explanationGu = "1st conditional: will + V1.", skillTag = "Conditionals"),
                LessonQuestion("pt_7", QuestionType.MULTIPLE_CHOICE, "Meaning of 'a piece of cake':", "", null, listOf("Very easy", "Very expensive", "Very hard", "Sweet food"), "Very easy", explanationGu = "Piece of cake = ખૂબ સહેલું.", skillTag = "Idioms"),
                LessonQuestion("pt_8", QuestionType.MULTIPLE_CHOICE, "Best diplomatic disagreement:", "", null, listOf("I see your point, though I prefer another approach.", "You are completely wrong.", "Never say that.", "Whatever."), "I see your point, though I prefer another approach.", explanationGu = "સભ્ય રીતે અસંમતિ દર્શાવો.", skillTag = "Fluency")
            )
        ),
        AssessmentDef(
            id = "exam_l0", type = "level_exam",
            title = "Level 0 Mastery Exam", titleGu = "લેવલ 0 પરીક્ષા (શરૂઆત)",
            descriptionGu = "70% ગુણ મેળવીને લેવલ 1 અનલોક કરો!",
            levelIndex = 0, passingScore = 70,
            questions = listOf(
                LessonQuestion("e0_1", QuestionType.MULTIPLE_CHOICE, "How many vowels are in English?", "", null, listOf("3", "5", "7", "21"), "5", explanationGu = "A, E, I, O, U — 5 સ્વર.", skillTag = "Phonics"),
                LessonQuestion("e0_2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'ચાલીસ'", "", "Forty", listOf("Fourty", "Forty", "Fourteen", "Fifty"), "Forty", explanationGu = "40 = Forty.", skillTag = "Numbers"),
                LessonQuestion("e0_3", QuestionType.FILL_BLANK, "See you ___ Monday.", "", null, listOf("in", "on", "at", "by"), "on", explanationGu = "વાર પહેલાં 'on' આવે.", skillTag = "Prepositions"),
                LessonQuestion("e0_4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'મારું નામ હેત છે.'", "", "My name is Het.", listOf("My name is Het.", "I name Het.", "Het my is name.", "Name is my Het."), "My name is Het.", explanationGu = "My name is Het.", skillTag = "Introductions"),
                LessonQuestion("e0_5", QuestionType.COMPLETE_CONVO, "A: How are you?\nB: ___", "", null, listOf("I am fine, thank you.", "Good night.", "White milk.", "Sunday."), "I am fine, thank you.", explanationGu = "I am fine, thank you.", skillTag = "Conversation")
            )
        ),
        AssessmentDef(
            id = "exam_l1", type = "level_exam",
            title = "Level 1 Mastery Exam", titleGu = "લેવલ 1 પરીક્ષા (પ્રારંભિક)",
            descriptionGu = "70% ગુણ મેળવીને લેવલ 2 અનલોક કરો!",
            levelIndex = 1, passingScore = 70,
            questions = listOf(
                LessonQuestion("e1_1", QuestionType.FILL_BLANK, "Wait for ___ hour.", "", null, listOf("a", "an", "the", "my"), "an", explanationGu = "hour = સ્વર અવાજ → an.", skillTag = "Articles"),
                LessonQuestion("e1_2", QuestionType.MULTIPLE_CHOICE, "Plural of 'Child':", "", null, listOf("Childs", "Children", "Childes", "Childrens"), "Children", explanationGu = "Children બહુવચન છે.", skillTag = "Grammar"),
                LessonQuestion("e1_3", QuestionType.FILL_BLANK, "___ are my shoes right here.", "", null, listOf("This", "That", "These", "Those"), "These", explanationGu = "નજીક બહુવચન = These.", skillTag = "Grammar"),
                LessonQuestion("e1_4", QuestionType.FILL_BLANK, "They ___ very friendly.", "", null, listOf("is", "am", "are", "was"), "are", explanationGu = "They સાથે 'are'.", skillTag = "Grammar"),
                LessonQuestion("e1_5", QuestionType.FILL_BLANK, "___ do you live?", "", null, listOf("Who", "Where", "What", "When"), "Where", explanationGu = "સ્થળ પૂછવા Where.", skillTag = "Questions")
            )
        ),
        AssessmentDef(
            id = "exam_l2", type = "level_exam",
            title = "Level 2 Mastery Exam", titleGu = "લેવલ 2 પરીક્ષા (પ્રાથમિક)",
            descriptionGu = "Score 70% to advance to Level 3!",
            levelIndex = 2, passingScore = 70,
            questions = listOf(
                LessonQuestion("e2_1", QuestionType.FILL_BLANK, "Yesterday, they ___ to Ahmedabad.", "", null, listOf("go", "went", "gone", "going"), "went", explanationGu = "Simple past of go is went.", skillTag = "Tenses"),
                LessonQuestion("e2_2", QuestionType.FILL_BLANK, "You ___ wear a helmet while riding.", "", null, listOf("should", "did", "was", "have"), "should", explanationGu = "Use 'should' for good advice.", skillTag = "Modals"),
                LessonQuestion("e2_3", QuestionType.FILL_BLANK, "The meeting starts ___ 10:30 AM.", "", null, listOf("in", "on", "at", "by"), "at", explanationGu = "Exact clock times use 'at'.", skillTag = "Prepositions"),
                LessonQuestion("e2_4", QuestionType.ERROR_IDENTIFY, "Fix: 'She don't like coffee.'", "", null, listOf("don't -> doesn't", "like -> likes", "She -> They", "No error"), "don't -> doesn't", explanationGu = "Use 'doesn't' with he/she/it.", skillTag = "Grammar")
            )
        ),
        AssessmentDef(
            id = "exam_l3", type = "level_exam",
            title = "Level 3 Mastery Exam", titleGu = "લેવલ 3 પરીક્ષા (મધ્યમ)",
            descriptionGu = "Score 70% to advance to Level 4!",
            levelIndex = 3, passingScore = 70,
            questions = listOf(
                LessonQuestion("e3_1", QuestionType.FILL_BLANK, "I have ___ that film already.", "", null, listOf("see", "saw", "seen", "seeing"), "seen", explanationGu = "Present perfect uses have + V3.", skillTag = "Tenses"),
                LessonQuestion("e3_2", QuestionType.FILL_BLANK, "If it rains, we ___ postpone the trip.", "", null, listOf("will", "would", "had", "were"), "will", explanationGu = "First conditional pairs present + will.", skillTag = "Conditionals"),
                LessonQuestion("e3_3", QuestionType.MULTIPLE_CHOICE, "Passive of 'They built this bridge in 2020.'", "", null, listOf("This bridge was built in 2020.", "This bridge is build in 2020.", "They were built bridge.", "Bridge built in 2020."), "This bridge was built in 2020.", explanationGu = "Past passive uses was/were + V3.", skillTag = "Voice"),
                LessonQuestion("e3_4", QuestionType.FILL_BLANK, "She told ___ that she would join soon.", "", null, listOf("me", "to me", "I", "my"), "me", explanationGu = "Use 'told me' without 'to'.", skillTag = "Speech")
            )
        ),
        AssessmentDef(
            id = "exam_l4", type = "level_exam",
            title = "Level 4 Mastery Exam", titleGu = "લેવલ 4 પરીક્ષા (ઉચ્ચ મધ્યમ)",
            descriptionGu = "Score 70% to advance to Level 5!",
            levelIndex = 4, passingScore = 70,
            questions = listOf(
                LessonQuestion("e4_1", QuestionType.MULTIPLE_CHOICE, "Meaning of 'put off':", "", null, listOf("Postpone", "Turn on", "Accelerate", "Celebrate"), "Postpone", explanationGu = "'Put off' means to delay.", skillTag = "Phrasal Verbs"),
                LessonQuestion("e4_2", QuestionType.MULTIPLE_CHOICE, "Meaning of 'once in a blue moon':", "", null, listOf("Very rarely", "Every day", "Once a week", "Constantly"), "Very rarely", explanationGu = "Describes something that seldom happens.", skillTag = "Idioms"),
                LessonQuestion("e4_3", QuestionType.MULTIPLE_CHOICE, "Best formal email closing:", "", null, listOf("Best regards,", "Catch ya later!", "Thx bro,", "Bye!"), "Best regards,", explanationGu = "Matches professional tone.", skillTag = "Writing"),
                LessonQuestion("e4_4", QuestionType.FILL_BLANK, "Let's ___ on to the next agenda item.", "", null, listOf("move", "jump", "fall", "drop"), "move", explanationGu = "'Move on to' transitions presentations smoothly.", skillTag = "Speaking")
            )
        ),
        AssessmentDef(
            id = "exam_l5", type = "level_exam",
            title = "Level 5 Mastery Exam", titleGu = "લેવલ 5 પરીક્ષા (અદ્યતન)",
            descriptionGu = "Score 70% to advance to Level 6!",
            levelIndex = 5, passingScore = 70,
            questions = listOf(
                LessonQuestion("e5_1", QuestionType.MULTIPLE_CHOICE, "Best synonym for 'very important':", "", null, listOf("Crucial", "Casual", "Minor", "Optional"), "Crucial", explanationGu = "Sharp academic/executive vocabulary.", skillTag = "Vocabulary"),
                LessonQuestion("e5_2", QuestionType.MULTIPLE_CHOICE, "What does 'meet halfway' mean?", "", null, listOf("Both sides compromise", "Refuse to talk", "Walk faster", "Cancel the deal"), "Both sides compromise", explanationGu = "Collaborative negotiation idiom.", skillTag = "Negotiation"),
                LessonQuestion("e5_3", QuestionType.MULTIPLE_CHOICE, "What does PREP stand for?", "", null, listOf("Point, Reason, Example, Point", "Plan, Read, Eat, Play", "Pause, Run, Edit, Print", "Pick, Reply, End, Pass"), "Point, Reason, Example, Point", explanationGu = "Fast structure for clear answers.", skillTag = "Speaking"),
                LessonQuestion("e5_4", QuestionType.FILL_BLANK, "Please ___ the issue before release.", "", null, listOf("rectify", "ignore", "worsen", "hide"), "rectify", explanationGu = "'Rectify' means formally correct.", skillTag = "Vocabulary")
            )
        ),
        AssessmentDef(
            id = "exam_l6", type = "level_exam",
            title = "Level 6 Mastery Exam", titleGu = "લેવલ 6 પરીક્ષા (વ્યાવસાયિક પ્રવાહિતા)",
            descriptionGu = "Score 70% to advance to Level 7!",
            levelIndex = 6, passingScore = 70,
            questions = listOf(
                LessonQuestion("e6_1", QuestionType.ERROR_IDENTIFY, "Fix: 'Despite of the delay, we launched.'", "", null, listOf("Despite of -> Despite", "delay -> delays", "launched -> launch", "No error"), "Despite of -> Despite", explanationGu = "Never use 'of' after 'despite'.", skillTag = "Grammar"),
                LessonQuestion("e6_2", QuestionType.FILL_BLANK, "What ___ our proposal apart is clear ROI.", "", null, listOf("sets", "puts", "drops", "throws"), "sets", explanationGu = "'Set apart' highlights distinction.", skillTag = "Vocabulary"),
                LessonQuestion("e6_3", QuestionType.FILL_BLANK, "Going ___, let's review drafts early.", "", null, listOf("forward", "backward", "away", "down"), "forward", explanationGu = "Keeps feedback constructive.", skillTag = "Communication"),
                LessonQuestion("e6_4", QuestionType.MULTIPLE_CHOICE, "What is a project 'bottleneck'?", "", null, listOf("A constraint slowing the entire workflow", "A celebration dinner", "A new hire", "A design theme"), "A constraint slowing the entire workflow", explanationGu = "Common executive idiom.", skillTag = "Vocabulary")
            )
        ),
        AssessmentDef(
            id = "exam_l7", type = "level_exam",
            title = "Level 7 Mastery Exam", titleGu = "લેવલ 7 પરીક્ષા (સાંસ્કૃતિક નિપુણતા)",
            descriptionGu = "Score 70% to advance to Level 8!",
            levelIndex = 7, passingScore = 70,
            questions = listOf(
                LessonQuestion("e7_1", QuestionType.MULTIPLE_CHOICE, "Meaning of 'play it by ear':", "", null, listOf("Adapt plans as events unfold", "Wear headphones", "Refuse to plan ever", "Leave early"), "Adapt plans as events unfold", explanationGu = "Spontaneous flexibility idiom.", skillTag = "Idioms"),
                LessonQuestion("l7_ex2", QuestionType.MULTIPLE_CHOICE, "Natural collocation:", "", null, listOf("Make a decision", "Do a decision", "Run a decision", "Say a decision"), "Make a decision", explanationGu = "'Make' collocates with decision.", skillTag = "Collocations"),
                LessonQuestion("e7_3", QuestionType.FILL_BLANK, "Let's make sure we're on the same ___.", "", null, listOf("page", "window", "floor", "clock"), "page", explanationGu = "Confirms shared alignment.", skillTag = "Culture"),
                LessonQuestion("e7_4", QuestionType.FILL_BLANK, "Winning twice in a row is no ___ feat.", "", null, listOf("small", "loud", "blue", "fast"), "small", explanationGu = "Classic English understatement.", skillTag = "Nuance")
            )
        ),
        AssessmentDef(
            id = "exam_l8", type = "level_exam",
            title = "Level 8 Mastery Exam", titleGu = "લેવલ 8 પરીક્ષા (સંપાદકીય પ્રભુત્વ)",
            descriptionGu = "Score 70% to advance to Level 9!",
            levelIndex = 8, passingScore = 70,
            questions = listOf(
                LessonQuestion("e8_1", QuestionType.MULTIPLE_CHOICE, "Correct negative inversion:", "", null, listOf("Rarely have we seen such growth.", "Rarely we have seen such growth.", "Rarely seen have we growth.", "We rarely seen have growth."), "Rarely have we seen such growth.", explanationGu = "Invert auxiliary + subject after 'Rarely'.", skillTag = "Grammar"),
                LessonQuestion("e8_2", QuestionType.MULTIPLE_CHOICE, "Tightest edit for 'due to the fact that':", "", null, listOf("Because", "For the reason of", "Insofar as the fact", "Being that"), "Because", explanationGu = "Concise editorial prose.", skillTag = "Style"),
                LessonQuestion("e8_3", QuestionType.FILL_BLANK, "___, rollout costs rise initially; yet savings endure.", "", null, listOf("Admittedly", "Loudly", "Rarely", "Carelessly"), "Admittedly", explanationGu = "Balanced concession phrasing.", skillTag = "Writing"),
                LessonQuestion("e8_4", QuestionType.MULTIPLE_CHOICE, "Best move if you don't recall a metric in Q&A:", "", null, listOf("Say you'll confirm the exact number afterward", "Invent a plausible guess", "Ignore the question", "Change the topic abruptly"), "Say you'll confirm the exact number afterward", explanationGu = "Protects trust under pressure.", skillTag = "Speaking")
            )
        ),
        AssessmentDef(
            id = "exam_l9", type = "level_exam",
            title = "Level 9 Mastery Exam", titleGu = "લેવલ 9 પરીક્ષા (નિપુણ વાક્પટુતા)",
            descriptionGu = "Score 70% to unlock Level 10+ Infinite Mastery!",
            levelIndex = 9, passingScore = 70,
            questions = listOf(
                LessonQuestion("e9_1", QuestionType.FILL_BLANK, "I wanted to ___ a schedule risk early.", "", null, listOf("flag", "hide", "slam", "drop"), "flag", explanationGu = "Measured executive register.", skillTag = "Tone"),
                LessonQuestion("e9_2", QuestionType.MULTIPLE_CHOICE, "What does 'synthesis' do in a debate?", "", null, listOf("Combines valid points from both sides into a workable path", "Repeats one slogan louder", "Shuts down discussion", "Picks randomly"), "Combines valid points from both sides into a workable path", explanationGu = "Highest tier of collaborative fluency.", skillTag = "Leadership"),
                LessonQuestion("e9_3", QuestionType.FILL_BLANK, "A quiet joke ___ the tension in the room.", "", null, listOf("dissolved", "painted", "folded", "parked"), "dissolved", explanationGu = "Precise literary verb.", skillTag = "Style"),
                LessonQuestion("e9_4", QuestionType.FILL_BLANK, "Both priorities matter; the real ___ is sequencing.", "", null, listOf("trade-off", "noise", "luck", "error"), "trade-off", explanationGu = "Analytical framing under pressure.", skillTag = "Vocabulary")
            )
        ),
        AssessmentDef(
            id = "exam_vocab", type = "vocabulary",
            title = "Vocabulary Challenge", titleGu = "શબ્દભંડોળ કસોટી",
            descriptionGu = "રોજિંદા અને વ્યાવસાયિક શબ્દોની તમારી પકડ તપાસો.",
            levelIndex = 1, passingScore = 70,
            questions = listOf(
                LessonQuestion("ev_1", QuestionType.MATCH_MEANING, "Meaning of 'Delicious':", "", "Delicious", listOf("તીખું", "સ્વાદિષ્ટ", "ઠંડું", "ગંદું"), "સ્વાદિષ્ટ", explanationGu = "Delicious = સ્વાદિષ્ટ.", skillTag = "Vocabulary"),
                LessonQuestion("ev_2", QuestionType.MATCH_MEANING, "Meaning of 'Opportunity':", "", "Opportunity", listOf("તક", "ભૂલ", "વિલંબ", "રસ્તો"), "તક", explanationGu = "Opportunity = તક.", skillTag = "Vocabulary"),
                LessonQuestion("ev_3", QuestionType.MATCH_MEANING, "Meaning of 'Honest':", "", "Honest", listOf("આળસુ", "પ્રામાણિક", "ગુસ્સે", "ડરપોક"), "પ્રામાણિક", explanationGu = "Honest = પ્રામાણિક.", skillTag = "Vocabulary"),
                LessonQuestion("ev_4", QuestionType.MATCH_MEANING, "Meaning of 'Schedule':", "", "Schedule", listOf("સમયપત્રક", "નકશો", "દવા", "ટિકિટ"), "સમયપત્રક", explanationGu = "Schedule = સમયપત્રક.", skillTag = "Vocabulary"),
                LessonQuestion("ev_5", QuestionType.MATCH_MEANING, "Meaning of 'Pragmatic':", "", "Pragmatic", listOf("વ્યવહારુ", "અઘરું", "સહેલું", "ખરાબ"), "વ્યવહારુ", explanationGu = "Pragmatic = વ્યવહારુ.", skillTag = "Vocabulary")
            )
        ),
        AssessmentDef(
            id = "exam_grammar", type = "grammar",
            title = "Grammar Accuracy Test", titleGu = "વ્યાકરણ ચોકસાઈ કસોટી",
            descriptionGu = "કાળ, મોડલ વર્બ્સ અને Passive Voice ની ચકાસણી.",
            levelIndex = 2, passingScore = 70,
            questions = listOf(
                LessonQuestion("eg_1", QuestionType.ERROR_IDENTIFY, "Fix: 'He go to office daily.'", "", null, listOf("go -> goes", "He -> They", "daily -> day", "No error"), "go -> goes", explanationGu = "He સાથે 'goes'.", skillTag = "Tenses"),
                LessonQuestion("eg_2", QuestionType.FILL_BLANK, "I have ___ finished my tea.", "", null, listOf("already", "yet", "ago", "since"), "already", explanationGu = "have already + V3.", skillTag = "Perfect Tenses"),
                LessonQuestion("eg_3", QuestionType.FILL_BLANK, "You ___ apologize politely.", "", null, listOf("should", "did", "was", "has"), "should", explanationGu = "સલાહ માટે 'should'.", skillTag = "Modals"),
                LessonQuestion("eg_4", QuestionType.MULTIPLE_CHOICE, "Passive of 'Ravi wrote this song.'", "", null, listOf("This song was written by Ravi.", "This song is write by Ravi.", "Ravi was written song.", "Song wrote Ravi."), "This song was written by Ravi.", explanationGu = "was + V3 (written).", skillTag = "Voice"),
                LessonQuestion("eg_5", QuestionType.FILL_BLANK, "The train arrives ___ 9:00 AM.", "", null, listOf("in", "on", "at", "under"), "at", explanationGu = "ચોક્કસ સમય માટે 'at'.", skillTag = "Prepositions")
            )
        ),
        AssessmentDef(
            id = "exam_listening", type = "listening",
            title = "Listening & Reading Test", titleGu = "સાંભળવાની અને વાંચનની કસોટી",
            descriptionGu = "Audio સાંભળીને સાચો જવાબ પસંદ કરો.",
            levelIndex = 1, passingScore = 70,
            questions = listOf(
                LessonQuestion("el_1", QuestionType.LISTEN_SELECT, "Tap speaker and pick the phrase:", "સાંભળીને પસંદ કરો:", "Turn right at the corner", listOf("Turn left", "Turn right at the corner", "Go back", "Stop here"), "Turn right at the corner", explanationGu = "Turn right at the corner = ખૂણેથી જમણે વળો.", skillTag = "Listening"),
                LessonQuestion("el_2", QuestionType.LISTEN_SELECT, "Tap speaker and pick the word:", "સાંભળીને પસંદ કરો:", "Confidence", listOf("Consistency", "Confidence", "Conversation", "Comfortable"), "Confidence", explanationGu = "Confidence = આત્મવિશ્વાસ.", skillTag = "Listening"),
                LessonQuestion("el_3", QuestionType.LISTEN_SELECT, "Tap speaker and pick the time:", "સાંભળીને પસંદ કરો:", "Meet me at seven thirty", listOf("7:00", "7:30", "6:30", "8:30"), "7:30", explanationGu = "seven thirty = 7:30.", skillTag = "Listening"),
                LessonQuestion("el_4", QuestionType.MULTIPLE_CHOICE, "Read: 'Anil reads English news every morning to build vocabulary.' What is Anil's goal?", "અનિલનો હેતુ શું છે?", null, listOf("Build vocabulary", "Skip work", "Watch movies", "Buy papers"), "Build vocabulary", explanationGu = "ફકરા મુજબ તેનો હેતુ શબ્દભંડોળ વધારવાનો છે.", skillTag = "Reading")
            )
        )
    )
}
