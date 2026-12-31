package com.example.data.curriculum

import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

/**
 * Progressive Mastery Curriculum (Levels 6–9).
 * Gujarati scaffolding tapers smoothly (10% -> 8% -> 5% -> 3%) as difficulty climbs
 * from C1 executive fluency toward near-native eloquence, before AI-generated levels (L10+) continue indefinitely.
 */
object CurriculumDataMastery {
    val lessons: List<Lesson> = listOf(
        // =====================================================================
        // LEVEL 6 — Executive Fluency (10% Gujarati support, 4 lessons)
        // =====================================================================
        Lesson(
            id = "l6_01", levelIndex = 6, orderInLevel = 1,
            chapterTitle = "Executive Fluency", chapterTitleGu = "વ્યાવસાયિક પ્રવાહિતા",
            title = "Business Storytelling", titleGu = "વ્યાવસાયિક વાર્તાકથન",
            conceptGu = "Data informs, while stories persuade. Frame updates as Context → Friction → Turning Point → Outcome so listeners remember your message.",
            ruleGu = "Lead with the human stake or problem before listing numbers. Gujarati hint: આંકડા પહેલાં સમસ્યા અને ઉકેલની વાર્તા કહો.",
            xpReward = 70,
            examples = listOf(
                LessonExample("Before we redesigned checkout, half our customers abandoned their carts.", "ડિઝાઇન બદલતા પહેલાં અડધા ગ્રાહકો અધવચ્ચેથી છોડી દેતા હતા.", "બિફોર વી રીડિઝાઇન્ડ ચેકઆઉટ..."),
                LessonExample("That single bottleneck cost us three weeks every quarter.", "એ એક અવરોધથી દર ક્વાર્ટરે અમારા ત્રણ અઠવાડિયા બગડતા.", "બોટલનેક = મુખ્ય અવરોધ")
            ),
            questions = listOf(
                LessonQuestion("l6_01_q1", QuestionType.MULTIPLE_CHOICE, "Which opening best hooks an executive audience?", "", null, listOf("Last quarter, one small delay cost our largest client three days of downtime.", "Here is slide one with forty-two rows of numbers.", "I will read every bullet on my report.", "Good morning, I have many charts."), "Last quarter, one small delay cost our largest client three days of downtime.", explanationGu = "Concrete stakes immediately earn attention.", skillTag = "Speaking"),
                LessonQuestion("l6_01_q2", QuestionType.MULTIPLE_CHOICE, "What does 'bottleneck' mean in project updates?", "", null, listOf("A narrow point that slows down the whole process", "A glass bottle on a desk", "A finished milestone", "An extra budget"), "A narrow point that slows down the whole process", explanationGu = "Bottleneck describes whatever slows progress.", skillTag = "Vocabulary"),
                LessonQuestion("l6_01_q3", QuestionType.FILL_BLANK, "Let me paint a quick picture of the ___ we faced.", "", null, listOf("challenge", "window", "napkin", "pencil"), "challenge", explanationGu = "Use vivid framing ('paint a picture of the challenge').", skillTag = "Fluency"),
                LessonQuestion("l6_01_q4", QuestionType.MULTIPLE_CHOICE, "Best order for a persuasive work story:", "", null, listOf("Context → Friction → Turning Point → Outcome", "Outcome → Apologies → Random facts", "Data table → Joke → Goodbye", "Details → Details → End"), "Context → Friction → Turning Point → Outcome", explanationGu = "Clear tension and resolution make ideas memorable.", skillTag = "Structure")
            )
        ),
        Lesson(
            id = "l6_02", levelIndex = 6, orderInLevel = 2,
            chapterTitle = "Executive Fluency", chapterTitleGu = "વ્યાવસાયિક પ્રવાહિતા",
            title = "Persuasive Pitching", titleGu = "અસરકારક રજૂઆત અને પિચ",
            conceptGu = "A sharp pitch connects your idea to the listener's priority using crisp contrast ('Not only X, but also Y') and measurable value.",
            ruleGu = "Avoid filler promises like 'really amazing' — quantify impact instead.",
            xpReward = 70,
            examples = listOf(
                LessonExample("This workflow cuts onboarding time from two weeks to two days.", "આ પ્રક્રિયા જોડાવાનો સમય બે અઠવાડિયાથી ઘટાડીને બે દિવસ કરે છે.", "ચોક્કસ ફાયદો"),
                LessonExample("What sets this proposal apart is its low maintenance cost.", "આ દરખાસ્તને ખાસ બનાવે છે તેનો ઓછો જાળવણી ખર્ચ.", "વોટ સેટ્સ ધિસ અપાર્ટ")
            ),
            questions = listOf(
                LessonQuestion("l6_02_q1", QuestionType.FILL_BLANK, "What ___ our approach apart is transparent pricing.", "", null, listOf("sets", "puts", "drops", "lays"), "sets", explanationGu = "'Set apart' means to distinguish clearly.", skillTag = "Vocabulary"),
                LessonQuestion("l6_02_q2", QuestionType.MULTIPLE_CHOICE, "Which claim sounds most credible to decision-makers?", "", null, listOf("Pilot teams reduced response times by 34% in 30 days.", "Our idea is the absolute best ever made.", "Trust me, everyone will love it.", "It is super good and nice."), "Pilot teams reduced response times by 34% in 30 days.", explanationGu = "Specific metrics beat vague hype every time.", skillTag = "Communication"),
                LessonQuestion("l6_02_q3", QuestionType.ERROR_IDENTIFY, "Spot the weak filler phrase:", "", null, listOf("It's basically kind of maybe better.", "It lowers cost by 15%.", "We tested it with 40 users.", "Here is our rollout timeline."), "It's basically kind of maybe better.", explanationGu = "Stacked fillers erode authority in pitches.", skillTag = "Speaking")
            )
        ),
        Lesson(
            id = "l6_03", levelIndex = 6, orderInLevel = 3,
            chapterTitle = "Executive Fluency", chapterTitleGu = "વ્યાવસાયિક પ્રવાહિતા",
            title = "Diplomatic Feedback", titleGu = "સભ્ય અને અસરકારક પ્રતિભાવ",
            conceptGu = "Delivering tough feedback constructively keeps trust intact. Focus on the behavior and future improvement rather than attacking the person.",
            ruleGu = "Use Observation → Impact → Next Step ('When the brief went out late, QA lost a day. Next time, let's share a draft by noon.').",
            xpReward = 70,
            examples = listOf(
                LessonExample("I value your speed; adding a quick proofread will make it rock-solid.", "મને તમારી ઝડપ ગમે છે; એક નાનું પ્રૂફરીડ તેને વધુ મજબૂત બનાવશે.", "સકારાત્મક સલાહ"),
                LessonExample("Would you be open to revising the opening for clarity?", "શું તમે સ્પષ્ટતા માટે શરૂઆત સુધારવા તૈયાર છો?", "સહયોગાત્મક પ્રશ્ન")
            ),
            questions = listOf(
                LessonQuestion("l6_03_q1", QuestionType.MULTIPLE_CHOICE, "Most constructive feedback statement:", "", null, listOf("The summary had great insights; tightening the first paragraph will help readers act faster.", "You are terrible at writing reports.", "Why do you always mess this up?", "Never write summaries again."), "The summary had great insights; tightening the first paragraph will help readers act faster.", explanationGu = "Actionable, respectful phrasing drives improvement.", skillTag = "Communication"),
                LessonQuestion("l6_03_q2", QuestionType.FILL_BLANK, "Going ___, let's flag blockers before Friday.", "", null, listOf("forward", "backward", "sideways", "outward"), "forward", explanationGu = "'Going forward' keeps the tone solution-focused.", skillTag = "Vocabulary"),
                LessonQuestion("l6_03_q3", QuestionType.MULTIPLE_CHOICE, "Why avoid words like 'always' and 'never' in feedback?", "", null, listOf("They sound absolute and put people on the defensive", "They are grammatically illegal", "They are too polite", "They shorten sentences"), "They sound absolute and put people on the defensive", explanationGu = "Specific examples invite collaboration rather than resistance.", skillTag = "Nuance")
            )
        ),
        Lesson(
            id = "l6_04", levelIndex = 6, orderInLevel = 4,
            chapterTitle = "Executive Fluency", chapterTitleGu = "વ્યાવસાયિક પ્રવાહિતા",
            title = "Complex Clause Mastery", titleGu = "જટિલ ઉપવાક્યો પર પ્રભુત્વ",
            conceptGu = "Relative clauses (who, which, whose, where) and concessive clauses (although, whereas, despite) let you pack nuanced ideas into one graceful sentence.",
            ruleGu = "Use 'despite + noun/-ing', NOT 'despite of'. Use 'although + full clause'.",
            xpReward = 70,
            examples = listOf(
                LessonExample("Despite the tight deadline, the team delivered cleanly.", "સમયમર્યાદા ઓછી હોવા છતાં ટીમે સરસ કામ આપ્યું.", "ડિસ્પાઈટ + નાઉન"),
                LessonExample("Whereas option A lowers cost, option B doubles reliability.", "જ્યારે વિકલ્પ A ખર્ચ ઘટાડે છે, વિકલ્પ B વિશ્વસનીયતા બમણી કરે છે.", "વેરએઝ = તુલના")
            ),
            questions = listOf(
                LessonQuestion("l6_04_q1", QuestionType.ERROR_IDENTIFY, "Fix: 'Despite of the rain, the event continued.'", "", null, listOf("Despite of -> Despite", "rain -> rains", "continued -> continue", "No error"), "Despite of -> Despite", explanationGu = "Never add 'of' after 'despite'. Use 'in spite of' or 'despite'.", skillTag = "Grammar"),
                LessonQuestion("l6_04_q2", QuestionType.FILL_BLANK, "___ the plan looked risky, it paid off quickly.", "", null, listOf("Although", "Despite", "During", "Because of"), "Although", explanationGu = "'Although' is followed by a subject + verb clause.", skillTag = "Grammar"),
                LessonQuestion("l6_04_q3", QuestionType.FILL_BLANK, "The engineer ___ design won the award joined last year.", "", null, listOf("whose", "who", "which", "whom"), "whose", explanationGu = "'Whose' shows possession for people or things.", skillTag = "Grammar")
            )
        ),

        // =====================================================================
        // LEVEL 7 — Cultural & Idiomatic Nuance (8% Gujarati support, 4 lessons)
        // =====================================================================
        Lesson(
            id = "l7_01", levelIndex = 7, orderInLevel = 1,
            chapterTitle = "Idiomatic Mastery", chapterTitleGu = "રૂઢિપ્રયોગ નિપુણતા",
            title = "Subtle Idioms & Metaphors", titleGu = "સૂક્ષ્મ રૂઢિપ્રયોગો અને રૂપકો",
            conceptGu = "Fluent speakers weave crisp figurative phrases naturally into speech without sounding rehearsed or dated.",
            ruleGu = "Use one fitting idiom per conversation point — overuse sounds unnatural.",
            xpReward = 75,
            examples = listOf(
                LessonExample("Let's not jump the gun until the test finishes.", "પરીક્ષણ પૂરું થાય ત્યાં સુધી ઉતાવળ ન કરીએ.", "જમ્પ ધ ગન"),
                LessonExample("Her analysis really hit the nail on the head.", "તેમના વિશ્લેષણે બરાબર મૂળ મુદ્દો પકડ્યો.", "હિટ ધ નેઈલ")
            ),
            questions = listOf(
                LessonQuestion("l7_01_q1", QuestionType.MULTIPLE_CHOICE, "Meaning of 'play it by ear':", "", null, listOf("Decide as the situation unfolds rather than planning strictly", "Listen to music loudly", "Ignore advice", "Cancel everything"), "Decide as the situation unfolds rather than planning strictly", explanationGu = "Improvise smoothly as circumstances develop.", skillTag = "Idioms"),
                LessonQuestion("l7_01_q2", QuestionType.MULTIPLE_CHOICE, "If someone 'cuts corners', they:", "", null, listOf("Do something poorly or hastily to save time or money", "Take a taxi", "Walk neatly", "Win a prize"), "Do something poorly or hastily to save time or money", explanationGu = "Usually carries a mild warning about sacrificing quality.", skillTag = "Idioms"),
                LessonQuestion("l7_01_q3", QuestionType.FILL_BLANK, "Let's wrap up now and ___ a day.", "", null, listOf("call it", "make it", "take it", "find it"), "call it", explanationGu = "'Call it a day' means to finish working for the day.", skillTag = "Idioms"),
                LessonQuestion("l7_01_q4", QuestionType.MULTIPLE_CHOICE, "Best meaning of 'the silver lining':", "", null, listOf("A positive aspect inside a difficult situation", "A metallic coin", "A storm warning", "A rich relative"), "A positive aspect inside a difficult situation", explanationGu = "Refers to unexpected hope or benefit.", skillTag = "Idioms")
            )
        ),
        Lesson(
            id = "l7_02", levelIndex = 7, orderInLevel = 2,
            chapterTitle = "Idiomatic Mastery", chapterTitleGu = "રૂઢિપ્રયોગ નિપુણતા",
            title = "Understatement, Humor & Irony", titleGu = "હળવો વ્યંગ અને સૂક્ષ્મ રમૂજ",
            conceptGu = "English speakers often soften strong praise or criticism using understatement ('not bad at all' = genuinely impressive) and playful irony.",
            ruleGu = "Listen to tone and context — literal words sometimes mean the exact opposite or much stronger!",
            xpReward = 75,
            examples = listOf(
                LessonExample("Well, that meeting wasn't exactly brief! (It ran way overtime.)", "એ મીટિંગ જરાય ટૂંકી નહોતી! (ખૂબ લાંબી ચાલી)", "સૂક્ષ્મ વ્યંગ"),
                LessonExample("She's not a bad singer at all — she sold out the hall!", "તે જરાય ખરાબ નથી — આખો હોલ ભરી દીધો!", "હકારાત્મક અન્ડરસ્ટેટમેન્ટ")
            ),
            questions = listOf(
                LessonQuestion("l7_02_q1", QuestionType.MULTIPLE_CHOICE, "After walking out into heavy pouring rain, someone smiles and says 'Lovely weather!' This is:", "", null, listOf("Light situational irony", "A literal forecast", "A grammar mistake", "A formal apology"), "Light situational irony", explanationGu = "Context + tone flip the literal meaning humorously.", skillTag = "Nuance"),
                LessonQuestion("l7_02_q2", QuestionType.MULTIPLE_CHOICE, "In British/international English, 'That idea is quite interesting' said flatly often means:", "", null, listOf("The speaker has reservations or disagrees politely", "They definitely approve immediately", "They want to celebrate", "They are angry"), "The speaker has reservations or disagrees politely", explanationGu = "Listen for follow-up questions and voice tone.", skillTag = "Culture"),
                LessonQuestion("l7_02_q3", QuestionType.FILL_BLANK, "Winning three awards in one year is no ___ feat.", "", null, listOf("small", "tiny", "tall", "loud"), "small", explanationGu = "'No small feat' is classic understatement for an impressive achievement.", skillTag = "Fluency")
            )
        ),
        Lesson(
            id = "l7_03", levelIndex = 7, orderInLevel = 3,
            chapterTitle = "Global Expression", chapterTitleGu = "વૈશ્વિક અભિવ્યક્તિ",
            title = "Cross-Cultural Communication", titleGu = "આંતર-સાંસ્કૃતિક સંવાદ",
            conceptGu = "Global teams vary in directness. Clarify expectations explicitly, avoid local slang that confuses listeners, and paraphrase to confirm alignment.",
            ruleGu = "Instead of assuming silence means agreement, ask open check-ins: 'How does this timeline look from your side?'",
            xpReward = 75,
            examples = listOf(
                LessonExample("Just to make sure we're on the same page, let's recap.", "આપણે બધા એકમત છીએ તેની ખાતરી માટે ફરી ટૂંકમાં જોઈએ.", "ઓન ધ સેમ પેજ"),
                LessonExample("Could you share any potential hurdles early on?", "શું તમે શરૂઆતમાં જ સંભવિત અડચણો જણાવી શકશો?", "ઓપન પ્રશ્ન")
            ),
            questions = listOf(
                LessonQuestion("l7_03_q1", QuestionType.MULTIPLE_CHOICE, "Best follow-up question for a quiet international call:", "", null, listOf("What questions or concerns come to mind from your perspective?", "Silence means yes, bye!", "Do you disagree?", "Why is nobody speaking?"), "What questions or concerns come to mind from your perspective?", explanationGu = "Open invitations encourage thoughtful input.", skillTag = "Communication"),
                LessonQuestion("l7_03_q2", QuestionType.MULTIPLE_CHOICE, "Why avoid obscure sports idioms with global teams?", "", null, listOf("Listeners from other cultures may miss the intended meaning", "Idioms are banned online", "They break spelling", "They are always rude"), "Listeners from other cultures may miss the intended meaning", explanationGu = "Plain clarity outperforms insider jargon internationally.", skillTag = "Culture"),
                LessonQuestion("l7_03_q3", QuestionType.FILL_BLANK, "Let's confirm we are on the same ___ before launching.", "", null, listOf("page", "chair", "road", "wall"), "page", explanationGu = "'On the same page' means aligned in understanding.", skillTag = "Idioms")
            )
        ),
        Lesson(
            id = "l7_04", levelIndex = 7, orderInLevel = 4,
            chapterTitle = "Global Expression", chapterTitleGu = "વૈશ્વિક અભિવ્યક્તિ",
            title = "Natural Collocations", titleGu = "સ્વાભાવિક શબ્દજોડીઓ",
            conceptGu = "Native-like fluency comes from word partnerships (collocations): 'make a decision' not 'do a decision', 'heavy rain' not 'strong rain'.",
            ruleGu = "Store verbs and adjectives together with the nouns they naturally pair with.",
            xpReward = 75,
            examples = listOf(
                LessonExample("We reached a unanimous consensus.", "અમે સર્વસંમતિ પર પહોંચ્યા.", "રીચ્ડ અ કન્સેન્સસ"),
                LessonExample("She gave a compelling argument.", "તેમણે અસરકારક દલીલ રજૂ કરી.", "કમ્પેલિંગ આર્ગ્યુમેન્ટ")
            ),
            questions = listOf(
                LessonQuestion("l7_04_q1", QuestionType.MULTIPLE_CHOICE, "Which phrase sounds completely natural?", "", null, listOf("Heavy traffic", "Strong traffic", "Thick cars", "Big traffic"), "Heavy traffic", explanationGu = "English pairs 'heavy' with rain and traffic.", skillTag = "Vocabulary"),
                LessonQuestion("l7_04_q2", QuestionType.FILL_BLANK, "The board finally ___ a difficult decision.", "", null, listOf("made", "did", "built", "put"), "made", explanationGu = "Always 'make a decision' (never 'do a decision').", skillTag = "Vocabulary"),
                LessonQuestion("l7_04_q3", QuestionType.MULTIPLE_CHOICE, "Best collocation for deeply memorable praise:", "", null, listOf("Bitterly disappointed", "Hotly disappointed", "Loudly disappointed", "Fastly disappointed"), "Bitterly disappointed", explanationGu = "'Bitterly' pairs naturally with disappointed and cold.", skillTag = "Fluency")
            )
        ),

        // =====================================================================
        // LEVEL 8 — Analytical & Editorial Mastery (5% Gujarati support, 4 lessons)
        // =====================================================================
        Lesson(
            id = "l8_01", levelIndex = 8, orderInLevel = 1,
            chapterTitle = "Editorial Mastery", chapterTitleGu = "સંપાદકીય પ્રભુત્વ",
            title = "Rhetorical Devices & Logic", titleGu = "વાક્ચાતુર્ય અને તર્ક",
            conceptGu = "Inversion ('Never have I seen...'), rule-of-three phrasing, and parallel structure give speeches and essays unforgettable rhythm.",
            ruleGu = "After negative openers (Rarely, Never, Not only), invert auxiliary + subject.",
            xpReward = 80,
            examples = listOf(
                LessonExample("Rarely have we seen such rapid adoption.", "આટલો ઝડપી સ્વીકાર આપણે ભાગ્યે જ જોયો છે.", "ઈન્વર્ઝન"),
                LessonExample("Not only did it save time, but it also raised quality.", "તેનાથી સમય તો બચ્યો જ, ગુણવત્તા પણ વધી.", "નોટ ઓન્લી... બટ ઓલ્સો")
            ),
            questions = listOf(
                LessonQuestion("l8_01_q1", QuestionType.MULTIPLE_CHOICE, "Correct inverted sentence:", "", null, listOf("Never have I witnessed such calm leadership.", "Never I have witnessed such calm leadership.", "Never witnessed I have such calm leadership.", "I never witnessed have leadership."), "Never have I witnessed such calm leadership.", explanationGu = "Negative opener + auxiliary ('have') + subject ('I').", skillTag = "Grammar"),
                LessonQuestion("l8_01_q2", QuestionType.MULTIPLE_CHOICE, "Why is 'clear, concise, and compelling' effective?", "", null, listOf("It uses the rule of three with parallel adjectives", "It repeats one word endlessly", "It avoids verbs", "It hides the meaning"), "It uses the rule of three with parallel adjectives", explanationGu = "Balanced triads are easy to remember and quote.", skillTag = "Style"),
                LessonQuestion("l8_01_q3", QuestionType.FILL_BLANK, "Not only ___ she lead the project, but she also mentored new hires.", "", null, listOf("did", "was", "has", "do"), "did", explanationGu = "Past simple inversion uses 'did' + subject + base verb.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l8_02", levelIndex = 8, orderInLevel = 2,
            chapterTitle = "Editorial Mastery", chapterTitleGu = "સંપાદકીય પ્રભુત્વ",
            title = "Editorial & Opinion Writing", titleGu = "સંપાદકીય અને મત લેખન",
            conceptGu = "Strong opinion pieces state a clear thesis, acknowledge the strongest counterargument, and rebut it with calm evidence rather than emotion.",
            ruleGu = "Use steel-manning: 'Critics rightly point out that... Yet the long-term data reveals...'",
            xpReward = 80,
            examples = listOf(
                LessonExample("Admittedly, short-term costs rise; nevertheless, resilience pays dividends.", "માન્યું કે ટૂંકા ગાળાનો ખર્ચ વધે છે; છતાં મજબૂતાઈ લાભ આપે છે.", "એડમિટેડલી"),
                LessonExample("The core issue is not access, but consistent engagement.", "મુખ્ય પ્રશ્ન પહોંચનો નહીં, નિયમિત જોડાણનો છે.", "શાર્પ થીસિસ")
            ),
            questions = listOf(
                LessonQuestion("l8_02_q1", QuestionType.MULTIPLE_CHOICE, "What makes a counterargument section persuasive?", "", null, listOf("Fairly representing the opposing view before responding with evidence", "Insulting people who disagree", "Ignoring opposing views completely", "Writing in all capital letters"), "Fairly representing the opposing view before responding with evidence", explanationGu = "Fairness earns the reader's intellectual trust.", skillTag = "Writing"),
                LessonQuestion("l8_02_q2", QuestionType.FILL_BLANK, "___, transitions feel disruptive; however, the payoff is lasting.", "", null, listOf("Admittedly", "Loudly", "Rarely", "Accidentally"), "Admittedly", explanationGu = "'Admittedly' gracefully concedes a valid point.", skillTag = "Vocabulary"),
                LessonQuestion("l8_02_q3", QuestionType.MULTIPLE_CHOICE, "Best closing line for an op-ed:", "", null, listOf("A memorable takeaway that points toward action or reflection", "So yeah, thanks for reading my stuff.", "I ran out of ideas here.", "Please repeat paragraph one."), "A memorable takeaway that points toward action or reflection", explanationGu = "End with resonance and clarity.", skillTag = "Writing")
            )
        ),
        Lesson(
            id = "l8_03", levelIndex = 8, orderInLevel = 3,
            chapterTitle = "High-Stakes Fluency", chapterTitleGu = "મહત્વપૂર્ણ સંવાદ",
            title = "Handling Tough Q&A", titleGu = "અઘરા પ્રશ્નોના જવાબ",
            conceptGu = "Under scrutiny, pause for two seconds, acknowledge the premise, give a direct answer first, then support briefly — never ramble defensively.",
            ruleGu = "Bridge smoothly when you don't know a figure: 'I don't want to guess that number; I'll confirm it right after this call.'",
            xpReward = 80,
            examples = listOf(
                LessonExample("That's a fair question — the short answer is yes, with two safeguards.", "તે વાજબી પ્રશ્ન છે — ટૂંકો જવાબ છે હા, બે સુરક્ષા પગલાં સાથે.", "સીધો જવાબ"),
                LessonExample("I'd rather verify that exact figure than give you an estimate.", "અંદાજ આપવા કરતાં હું તે ચોક્કસ આંકડો ચકાસીને જણાવીશ.", "પ્રામાણિકતા")
            ),
            questions = listOf(
                LessonQuestion("l8_03_q1", QuestionType.MULTIPLE_CHOICE, "Best response when asked a metric you don't remember:", "", null, listOf("I don't have the exact figure in front of me, so I'll send it over today.", "Let me invent a number that sounds good.", "Why are you asking me that?", "Next question please!"), "I don't have the exact figure in front of me, so I'll send it over today.", explanationGu = "Composure and honesty build lasting credibility.", skillTag = "Speaking"),
                LessonQuestion("l8_03_q2", QuestionType.MULTIPLE_CHOICE, "Why answer 'yes/no' or your bottom line first in Q&A?", "", null, listOf("Listeners immediately know your stance before hearing supporting details", "It stops anyone from listening", "It avoids giving reasons", "It sounds hesitant"), "Listeners immediately know your stance before hearing supporting details", explanationGu = "Answer-first clarity prevents sounding evasive.", skillTag = "Structure"),
                LessonQuestion("l8_03_q3", QuestionType.FILL_BLANK, "Let me address the heart of your ___ directly.", "", null, listOf("concern", "desk", "umbrella", "shoe"), "concern", explanationGu = "Direct framing calms tough exchanges.", skillTag = "Fluency")
            )
        ),
        Lesson(
            id = "l8_04", levelIndex = 8, orderInLevel = 4,
            chapterTitle = "High-Stakes Fluency", chapterTitleGu = "મહત્વપૂર્ણ સંવાદ",
            title = "Precision Under Pressure", titleGu = "દબાણમાં ચોક્કસ અભિવ્યક્તિ",
            conceptGu = "Trim wordy expressions into razor-sharp prose: 'in the event that' → 'if', 'due to the fact that' → 'because', 'at this point in time' → 'now'.",
            ruleGu = "Every extra word dilutes urgency. Cut filler before speaking or sending.",
            xpReward = 80,
            examples = listOf(
                LessonExample("Because demand surged, we expanded server capacity.", "માગ વધવાથી અમે સર્વર ક્ષમતા વધારી.", "ટૂંકું અને સ્પષ્ટ"),
                LessonExample("We can ship today if testing clears.", "જો પરીક્ષણ સફળ થાય તો આજે જ લોન્ચ કરી શકીએ.", "ક્રિસ્પ વાક્ય")
            ),
            questions = listOf(
                LessonQuestion("l8_04_q1", QuestionType.MULTIPLE_CHOICE, "Tightest replacement for 'due to the fact that':", "", null, listOf("Because", "In light of the aforementioned circumstances", "Being as how", "For the reason which"), "Because", explanationGu = "One crisp word beats five bloated ones.", skillTag = "Writing"),
                LessonQuestion("l8_04_q2", QuestionType.MULTIPLE_CHOICE, "Tightest replacement for 'at this point in time':", "", null, listOf("Now / currently", "In the present temporal window", "During this period of days", "As of the moment occurring"), "Now / currently", explanationGu = "Conciseness projects executive confidence.", skillTag = "Style"),
                LessonQuestion("l8_04_q3", QuestionType.FILL_BLANK, "We need to ___ our efforts on the highest-impact release.", "", null, listOf("focus", "spread thin", "blur", "stall"), "focus", explanationGu = "Strong verbs anchor clear instructions.", skillTag = "Vocabulary")
            )
        ),

        // =====================================================================
        // LEVEL 9 — Near-Native Eloquence (3% Gujarati support, 4 lessons)
        // =====================================================================
        Lesson(
            id = "l9_01", levelIndex = 9, orderInLevel = 1,
            chapterTitle = "Near-Native Eloquence", chapterTitleGu = "નિપુણ વાક્પટુતા",
            title = "Subtle Tone & Register Shifts", titleGu = "લહેકો અને શૈલીનું સંતુલન",
            conceptGu = "Masters move effortlessly across registers — warm and colloquial with friends, crisp and measured in a boardroom, gracious in condolences.",
            ruleGu = "Match vocabulary, sentence length, and contractions to the emotional stakes of the moment.",
            xpReward = 90,
            examples = listOf(
                LessonExample("Casual: 'Heads up, we're slipping a day.'  Formal: 'I wanted to flag a brief one-day schedule adjustment.'", "બિનૌપચારિક vs ઔપચારિક રજૂઆત.", "રજિસ્ટર શિફ્ટ"),
                LessonExample("Please accept my deepest appreciation for your patience.", "તમારી ધીરજ બદલ હું હૃદયપૂર્વક આભાર માનું છું.", "ઉચ્ચ ઔપચારિક")
            ),
            questions = listOf(
                LessonQuestion("l9_01_q1", QuestionType.MULTIPLE_CHOICE, "Which line fits a formal diplomatic email best?", "", null, listOf("We appreciate your flexibility as we finalize the remaining details.", "Hey, chill a bit while we wrap stuff up.", "Hold on, almost done lol.", "Wait til tomorrow ok?"), "We appreciate your flexibility as we finalize the remaining details.", explanationGu = "Register matches audience and relationship.", skillTag = "Nuance"),
                LessonQuestion("l9_01_q2", QuestionType.MULTIPLE_CHOICE, "When speaking warmly to a teammate after a stressful sprint, which sounds most authentic?", "", null, listOf("You really carried us through this week — thank you for stepping up.", "Your operational output was within acceptable bounds.", "Pursuant to policy, gratitude is expressed.", "Task complete."), "You really carried us through this week — thank you for stepping up.", explanationGu = "Overly stiff phrasing feels cold among close colleagues.", skillTag = "Tone"),
                LessonQuestion("l9_01_q3", QuestionType.FILL_BLANK, "I wanted to ___ a potential timeline risk early.", "", null, listOf("flag", "yell", "smash", "hide"), "flag", explanationGu = "'Flag' conveys calm, proactive professionalism.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l9_02", levelIndex = 9, orderInLevel = 2,
            chapterTitle = "Near-Native Eloquence", chapterTitleGu = "નિપુણ વાક્પટુતા",
            title = "Impromptu Keynote Craft", titleGu = "તત્કાળ પ્રેરક વક્તવ્ય",
            conceptGu = "To speak effortlessly without notes, anchor on three pillars: an arresting question, one lived story, and a crisp call to action.",
            ruleGu = "Deliberate rhythm (alternating long and short sentences) holds a room spellbound.",
            xpReward = 90,
            examples = listOf(
                LessonExample("Mastery isn't loud. It shows up quietly, one deliberate choice at a time.", "નિપુણતા અવાજ નથી કરતી; તે શાંતિથી દેખાય છે.", "રિધમ કોન્ટ્રાસ્ટ"),
                LessonExample("Ask yourself: what conversation are you avoiding that could change your year?", "પોતાને પૂછો: કયો સંવાદ તમારું વર્ષ બદલી શકે?", "પાવરફુલ પ્રશ્ન")
            ),
            questions = listOf(
                LessonQuestion("l9_02_q1", QuestionType.MULTIPLE_CHOICE, "Why mix short punchy sentences with longer reflective ones?", "", null, listOf("It creates natural rhythm and spotlight emphasis", "It violates grammar", "It confuses audiences intentionally", "It increases word count"), "It creates natural rhythm and spotlight emphasis", explanationGu = "Sentence variety commands attention.", skillTag = "Speaking"),
                LessonQuestion("l9_02_q2", QuestionType.MULTIPLE_CHOICE, "Best rescue when you momentarily lose your train of thought onstage:", "", null, listOf("Pause calmly, take a breath, and restate your core takeaway", "Panic and apologize repeatedly", "Run offstage", "Speak twice as fast"), "Pause calmly, take a breath, and restate your core takeaway", explanationGu = "A calm pause reads as poise, never hesitation.", skillTag = "Presence"),
                LessonQuestion("l9_02_q3", QuestionType.FILL_BLANK, "Let's pause and ___ on why that matters today.", "", null, listOf("reflect", "shout", "rush", "skip"), "reflect", explanationGu = "'Reflect on' signals thoughtful depth.", skillTag = "Fluency")
            )
        ),
        Lesson(
            id = "l9_03", levelIndex = 9, orderInLevel = 3,
            chapterTitle = "Near-Native Eloquence", chapterTitleGu = "નિપુણ વાક્પટુતા",
            title = "Literary & Expressive Style", titleGu = "સાહિત્યિક અને ભાવવાહી શૈલી",
            conceptGu = "Vivid verbs, sensory imagery, and restrained adjectives elevate ordinary descriptions into memorable prose.",
            ruleGu = "Show rather than tell: instead of 'She was nervous', write 'Her fingers tapped a restless beat against the teacup.'",
            xpReward = 90,
            examples = listOf(
                LessonExample("Morning light spilled across the courtyard like warm amber.", "સવારનો પ્રકાશ આંગણામાં ઉષ્માભર્યો રેલાઈ ગયો.", "ચિત્રાત્મક શૈલી"),
                LessonExample("Silence lingered long after the final chord faded.", "છેલ્લો સૂર શમ્યા પછી પણ મૌન લાંબું રહ્યું.", "વિવિડ વર્બ")
            ),
            questions = listOf(
                LessonQuestion("l9_03_q1", QuestionType.MULTIPLE_CHOICE, "Which line best 'shows' exhaustion instead of merely telling?", "", null, listOf("His eyelids drifted shut mid-sentence as the mug cooled beside him.", "He was very, very, really tired.", "He felt extreme tiredness.", "Tiredness happened to him."), "His eyelids drifted shut mid-sentence as the mug cooled beside him.", explanationGu = "Physical detail evokes immediate empathy.", skillTag = "Writing"),
                LessonQuestion("l9_03_q2", QuestionType.FILL_BLANK, "A quiet laugh ___ the tension across the table.", "", null, listOf("dissolved", "stored", "painted", "folded"), "dissolved", explanationGu = "Exact metaphorical verbs bring prose alive.", skillTag = "Style"),
                LessonQuestion("l9_03_q3", QuestionType.MULTIPLE_CHOICE, "Why cut redundant adverbs like 'shouted loudly'?", "", null, listOf("A precise strong verb already carries the intensity", "Adverbs are forbidden", "They change tense", "They slow pronunciation"), "A precise strong verb already carries the intensity", explanationGu = "Precision outperforms stacked modifiers.", skillTag = "Style")
            )
        ),
        Lesson(
            id = "l9_04", levelIndex = 9, orderInLevel = 4,
            chapterTitle = "Near-Native Eloquence", chapterTitleGu = "નિપુણ વાક્પટુતા",
            title = "Executive Debate Synthesis", titleGu = "ઉચ્ચ સ્તરીય ચર્ચા સંકલન",
            conceptGu = "The highest mark of fluency is synthesis: uniting two opposing arguments into a nuanced path forward without oversimplifying either side.",
            ruleGu = "Use integrative frames: 'Both goals are valid; the real trade-off is sequencing.'",
            xpReward = 90,
            examples = listOf(
                LessonExample("Rather than treating speed and rigor as rivals, let's stage them deliberately.", "ઝડપ અને ચોકસાઈને વિરોધી માનવાને બદલે તબક્કાવાર ગોઠવીએ.", "સંકલન"),
                LessonExample("If I may synthesize both perspectives, our shared priority is reliability.", "જો હું બંને મતોને જોડું તો આપણી સહિયારી પ્રાથમિકતા વિશ્વસનીયતા છે.", "સિન્થેસિસ")
            ),
            questions = listOf(
                LessonQuestion("l9_04_q1", QuestionType.MULTIPLE_CHOICE, "What does 'synthesis' achieve in a deadlock?", "", null, listOf("It bridges competing priorities into one practical direction", "It picks a winner by loudness", "It postpones decisions forever", "It dismisses both sides"), "It bridges competing priorities into one practical direction", explanationGu = "Integrative thinkers turn debate into alignment.", skillTag = "Leadership"),
                LessonQuestion("l9_04_q2", QuestionType.FILL_BLANK, "Both arguments carry weight; the real ___ is timing.", "", null, listOf("trade-off", "mistake", "accident", "noise"), "trade-off", explanationGu = "'Trade-off' frames disagreement objectively.", skillTag = "Vocabulary"),
                LessonQuestion("l9_04_q3", QuestionType.WRITE_SENTENCE, "Synthesize one practical reason why daily practice beats cramming (1 sentence):", "", null, emptyList(), "daily practice", acceptedAlternatives = listOf("daily", "practice", "consistent", "builds", "fluency", "memory"), explanationGu = "Outstanding mastery! Level 10 and infinite advancing levels are ready for you.", skillTag = "Writing")
            )
        )
    )
}
