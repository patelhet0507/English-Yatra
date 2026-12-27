package com.example.data.curriculum

import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

object CurriculumDataLevel2 {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "l2_01", levelIndex = 2, orderInLevel = 1,
            chapterTitle = "Core Tenses", chapterTitleGu = "મુખ્ય કાળ",
            title = "Present Simple", titleGu = "સાદો વર્તમાનકાળ",
            conceptGu = "રોજિંદી આદતો, સનાતન સત્ય અને નિયમિત ક્રિયાઓ માટે Present Simple વપરાય છે.",
            ruleGu = "He / She / It સાથે ક્રિયાપદને -s અથવા -es લાગે છે: She works. (I/We/You/They સાથે નહીં: I work.)",
            xpReward = 40,
            examples = listOf(
                LessonExample("I wake up at 6 AM.", "હું સવારે 6 વાગ્યે જાગું છું.", "આઈ વેક અપ એટ સિક્સ એએમ."),
                LessonExample("He plays football.", "તે ફૂટબોલ રમે છે.", "હી પ્લેઝ ફૂટબોલ."),
                LessonExample("The sun rises in the east.", "સૂર્ય પૂર્વમાં ઊગે છે.", "ધ સન રાઈઝિઝ ઇન ધ ઈસ્ટ.")
            ),
            questions = listOf(
                LessonQuestion("l2_01_q1", QuestionType.FILL_BLANK, "She ___ to college by bus.", "He/She સાથે -s/-es:", null, listOf("go", "goes", "going", "went"), "goes", explanationGu = "She એકવચન છે, તેથી 'goes' આવે.", skillTag = "Tenses"),
                LessonQuestion("l2_01_q2", QuestionType.ERROR_IDENTIFY, "Fix: 'He eat rice every day.'", "ભૂલ શોધો:", null, listOf("eat -> eats", "He -> They", "rice -> rices", "No error"), "eat -> eats", explanationGu = "Present Simple માં He સાથે 'eats' આવે.", skillTag = "Tenses"),
                LessonQuestion("l2_01_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'હું રોજ અંગ્રેજીનો અભ્યાસ કરું છું.'", "અંગ્રેજી કરો:", "I practice English every day.", listOf("I practice English every day.", "I am practiced English.", "I English practice.", "I practiced tomorrow."), "I practice English every day.", explanationGu = "રોજની આદત માટે Present Simple વપરાય.", skillTag = "Translation"),
                LessonQuestion("l2_01_q4", QuestionType.FILL_BLANK, "We ___ tea in the morning.", "We સાથે શું આવે?", null, listOf("drinks", "drink", "drinking", "drank"), "drink", explanationGu = "We સાથે મૂળ ક્રિયાપદ 'drink' આવે.", skillTag = "Tenses")
            )
        ),
        Lesson(
            id = "l2_02", levelIndex = 2, orderInLevel = 2,
            chapterTitle = "Core Tenses", chapterTitleGu = "મુખ્ય કાળ",
            title = "Present Continuous", titleGu = "ચાલુ વર્તમાનકાળ",
            conceptGu = "બોલતી વખતે જે ક્રિયા હાલમાં ચાલી રહી છે તેના માટે am/is/are + verb-ing વપરાય છે.",
            ruleGu = "રચના: Subject + am/is/are + V-ing. દા.ત.: I am reading right now.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I am learning English now.", "હું અત્યારે અંગ્રેજી શીખી રહ્યો છું.", "આઈ એમ લર્નિંગ ઈંગ્લિશ નાઉ."),
                LessonExample("She is cooking dinner.", "તે રાતનું ભોજન બનાવી રહી છે.", "શી ઇઝ કૂકિંગ ડિનર."),
                LessonExample("They are waiting outside.", "તેઓ બહાર રાહ જોઈ રહ્યા છે.", "ધે આર વેઈટિંગ આઉટસાઈડ.")
            ),
            questions = listOf(
                LessonQuestion("l2_02_q1", QuestionType.FILL_BLANK, "Look! It is ___ outside.", "અત્યારે વરસાદ પડી રહ્યો છે:", null, listOf("rain", "rains", "raining", "rained"), "raining", explanationGu = "'is' પછી ચાલુ ક્રિયા માટે -ing રૂપ આવે: raining.", skillTag = "Tenses"),
                LessonQuestion("l2_02_q2", QuestionType.SCRAMBLED_WORDS, "Arrange: She is talking on the phone.", "ગોઠવો:", "She is talking on the phone", listOf("phone", "talking", "She", "the", "is", "on"), "She is talking on the phone", scrambledTokens = listOf("phone", "talking", "She", "the", "is", "on"), explanationGu = "She is talking on the phone.", skillTag = "Sentence"),
                LessonQuestion("l2_02_q3", QuestionType.ERROR_IDENTIFY, "Fix: 'I reading a book.'", "શું ખૂટે છે?", null, listOf("Add 'am': I am reading a book.", "Add 'is'", "reading -> read", "No error"), "Add 'am': I am reading a book.", explanationGu = "ચાલુ કાળમાં I પછી 'am' મૂકવું ફરજિયાત છે.", skillTag = "Tenses"),
                LessonQuestion("l2_02_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'અમે બસની રાહ જોઈ રહ્યા છીએ.'", "અંગ્રેજી કરો:", "We are waiting for the bus.", listOf("We wait for the bus.", "We are waiting for the bus.", "We waited for the bus.", "We will wait."), "We are waiting for the bus.", explanationGu = "ચાલુ ક્રિયા માટે 'are waiting' આવે.", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l2_03", levelIndex = 2, orderInLevel = 3,
            chapterTitle = "Core Tenses", chapterTitleGu = "મુખ્ય કાળ",
            title = "Past Simple", titleGu = "સાદો ભૂતકાળ",
            conceptGu = "ભૂતકાળમાં પૂરી થઈ ગયેલી ક્રિયા (ગઈકાલે, ગયા અઠવાડિયે) માટે Verb નું બીજું રૂપ (V2) વપરાય છે.",
            ruleGu = "નિયમિત: play → played, watch → watched • અનિયમિત: go → went, eat → ate, see → saw.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I visited Ahmedabad yesterday.", "હું ગઈકાલે અમદાવાદ ગયો હતો.", "આઈ વિઝિટેડ અમદાવાદ યસ્ટરડે."),
                LessonExample("She ate an apple.", "તેણે સફરજન ખાધું.", "શી એટ એન એપલ."),
                LessonExample("We went to the beach.", "અમે દરિયાકિનારે ગયા હતા.", "વી વેન્ટ ટુ ધ બીચ.")
            ),
            questions = listOf(
                LessonQuestion("l2_03_q1", QuestionType.FILL_BLANK, "Yesterday, I ___ my friend.", "ગઈકાલે હું મારા મિત્રને મળ્યો:", null, listOf("meet", "met", "meets", "meeting"), "met", explanationGu = "meet નું ભૂતકાળનું રૂપ 'met' છે.", skillTag = "Tenses"),
                LessonQuestion("l2_03_q2", QuestionType.MULTIPLE_CHOICE, "Past tense of 'go' is:", "'go' નો ભૂતકાળ:", null, listOf("goed", "gone", "went", "going"), "went", explanationGu = "go → went → gone.", skillTag = "Tenses"),
                LessonQuestion("l2_03_q3", QuestionType.ERROR_IDENTIFY, "Fix: 'He buyed a new phone.'", "ભૂલ શોધો:", null, listOf("buyed -> bought", "He -> Him", "new -> news", "No error"), "buyed -> bought", explanationGu = "buy નું સાચું ભૂતકાળનું રૂપ 'bought' છે.", skillTag = "Tenses"),
                LessonQuestion("l2_03_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'તેણે ગઈકાલે પત્ર લખ્યો.'", "અંગ્રેજી કરો:", "She wrote a letter yesterday.", listOf("She writes a letter yesterday.", "She wrote a letter yesterday.", "She will write a letter.", "She writing a letter."), "She wrote a letter yesterday.", explanationGu = "write → wrote (ભૂતકાળ).", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l2_04", levelIndex = 2, orderInLevel = 4,
            chapterTitle = "Core Tenses", chapterTitleGu = "મુખ્ય કાળ",
            title = "Future Simple", titleGu = "સાદો ભવિષ્યકાળ",
            conceptGu = "આવતીકાલે કે ભવિષ્યમાં થનારી ક્રિયા માટે 'will + verb' વપરાય છે.",
            ruleGu = "દરેક કર્તા (I, You, He, She, We, They) સાથે 'will' + મૂળ ક્રિયાપદ (V1) આવે.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I will call you tomorrow.", "હું તમને કાલે ફોન કરીશ.", "આઈ વિલ કોલ યુ ટુમોરો."),
                LessonExample("It will rain tonight.", "આજે રાત્રે વરસાદ પડશે.", "ઇટ વિલ રેઈન ટુનાઈટ."),
                LessonExample("We will succeed!", "આપણે સફળ થઈશું!", "વી વિલ સક્સીડ!")
            ),
            questions = listOf(
                LessonQuestion("l2_04_q1", QuestionType.FILL_BLANK, "I ___ finish my homework tonight.", "હું આજે રાત્રે પૂરું કરીશ:", null, listOf("will", "am", "was", "did"), "will", explanationGu = "ભવિષ્યકાળ માટે 'will + V1' વપરાય.", skillTag = "Tenses"),
                LessonQuestion("l2_04_q2", QuestionType.ERROR_IDENTIFY, "Fix: 'She will goes to Delhi.'", "ભૂલ શોધો:", null, listOf("goes -> go", "will -> is", "Delhi -> delhi", "No error"), "goes -> go", explanationGu = "'will' પછી હંમેશા મૂળ ક્રિયાપદ 'go' આવે.", skillTag = "Tenses"),
                LessonQuestion("l2_04_q3", QuestionType.SCRAMBLED_WORDS, "Arrange: They will come soon.", "ગોઠવો:", "They will come soon", listOf("soon", "come", "They", "will"), "They will come soon", scrambledTokens = listOf("soon", "come", "They", "will"), explanationGu = "They will come soon (તેઓ જલ્દી આવશે).", skillTag = "Sentence"),
                LessonQuestion("l2_04_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'હું કાલે આવીશ.'", "અંગ્રેજી કરો:", "I will come tomorrow.", listOf("I came tomorrow.", "I will come tomorrow.", "I am come tomorrow.", "I come yesterday."), "I will come tomorrow.", explanationGu = "આવતીકાલ માટે 'I will come tomorrow.'", skillTag = "Translation")
            )
        ),
        Lesson(
            id = "l2_05", levelIndex = 2, orderInLevel = 5,
            chapterTitle = "Helping Verbs", chapterTitleGu = "સહાયક ક્રિયાપદો",
            title = "Have, Has, Had", titleGu = "Have, Has, Had નો ઉપયોગ",
            conceptGu = "મારી પાસે કંઈક છે (માલિકી) અથવા ભૂતકાળમાં હતું તે કહેવા have, has, had વપરાય છે.",
            ruleGu = "I/We/You/They → have • He/She/It → has • ભૂતકાળ (બધા સાથે) → had.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I have a bicycle.", "મારી પાસે સાયકલ છે.", "આઈ હેવ અ બાયસિકલ."),
                LessonExample("She has two brothers.", "તેને બે ભાઈ છે.", "શી હેઝ ટુ બ્રધર્સ."),
                LessonExample("We had a great time.", "અમને ખૂબ મજા આવી.", "વી હેડ અ ગ્રેટ ટાઈમ.")
            ),
            questions = listOf(
                LessonQuestion("l2_05_q1", QuestionType.FILL_BLANK, "He ___ a new laptop.", "He સાથે વર્તમાનમાં શું આવે?", null, listOf("have", "has", "having", "are"), "has", explanationGu = "He/She/It સાથે 'has' આવે.", skillTag = "Grammar"),
                LessonQuestion("l2_05_q2", QuestionType.FILL_BLANK, "I ___ a meeting yesterday.", "ગઈકાલ (ભૂતકાળ) માટે:", null, listOf("have", "has", "had", "will"), "had", explanationGu = "ભૂતકાળની વાત માટે 'had' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l2_05_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'મારી પાસે સમય નથી.'", "અંગ્રેજી કરો:", "I do not have time.", listOf("I has no time.", "I do not have time.", "I am not have time.", "I had time."), "I do not have time.", explanationGu = "I સાથે 'do not have' વપરાય.", skillTag = "Translation"),
                LessonQuestion("l2_05_q4", QuestionType.MULTIPLE_CHOICE, "Choose the right sentence:", "સાચું વાક્ય:", null, listOf("They has a car.", "They have a car.", "He have a car.", "She having a car."), "They have a car.", explanationGu = "They સાથે 'have' વપરાય.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l2_06", levelIndex = 2, orderInLevel = 6,
            chapterTitle = "Helping Verbs", chapterTitleGu = "સહાયક ક્રિયાપદો",
            title = "Do, Does, Did", titleGu = "Do, Does, Did (પ્રશ્ન અને નકાર)",
            conceptGu = "પ્રશ્ન પૂછવા અને 'નથી' (નકાર) વાક્યો બનાવવા do, does અને did ખૂબ જ જરૂરી છે.",
            ruleGu = "વર્તમાન: I/We/You/They → do • He/She/It → does • ભૂતકાળ (બધા સાથે) → did (+ મૂળ ક્રિયાપદ).",
            xpReward = 40,
            examples = listOf(
                LessonExample("Do you like coffee?", "શું તમને કોફી ગમે છે?", "ડુ યુ લાઈક કોફી?"),
                LessonExample("Does she speak Gujarati?", "શું તે ગુજરાતી બોલે છે?", "ડઝ શી સ્પીક ગુજરાતી?"),
                LessonExample("Did you call him?", "શું તમે તેને ફોન કર્યો?", "ડિડ યુ કોલ હિમ?")
            ),
            questions = listOf(
                LessonQuestion("l2_06_q1", QuestionType.FILL_BLANK, "___ he live in Vadodara?", "He માટે પ્રશ્ન:", null, listOf("Do", "Does", "Did", "Is"), "Does", explanationGu = "વર્તમાનકાળમાં He સાથે 'Does' આવે.", skillTag = "Grammar"),
                LessonQuestion("l2_06_q2", QuestionType.ERROR_IDENTIFY, "Fix: 'Did you went there?'", "ભૂલ શોધો:", null, listOf("went -> go", "Did -> Do", "there -> here", "No error"), "went -> go", explanationGu = "'Did' પછી હંમેશા મૂળ ક્રિયાપદ 'go' આવે!", skillTag = "Grammar"),
                LessonQuestion("l2_06_q3", QuestionType.FILL_BLANK, "I ___ not know the answer.", "મને જવાબ નથી ખબર:", null, listOf("do", "does", "am", "is"), "do", explanationGu = "I do not know = મને ખબર નથી.", skillTag = "Grammar"),
                LessonQuestion("l2_06_q4", QuestionType.SCRAMBLED_WORDS, "Arrange: Do you understand?", "ગોઠવો:", "Do you understand", listOf("understand", "Do", "you"), "Do you understand", scrambledTokens = listOf("understand", "Do", "you"), explanationGu = "Do you understand? (શું તમે સમજો છો?).", skillTag = "Conversation")
            )
        ),
        Lesson(
            id = "l2_07", levelIndex = 2, orderInLevel = 7,
            chapterTitle = "Helping Verbs", chapterTitleGu = "સહાયક ક્રિયાપદો",
            title = "Can, Could, Should, Would", titleGu = "શક્યતા, સલાહ અને વિનંતી",
            conceptGu = "ક્ષમતા (can), વિનમ્ર વિનંતી (could/would), અને સલાહ (should) આપવા આ મોડલ વર્બ્સ વપરાય છે.",
            ruleGu = "આ બધા પછી હંમેશા મૂળ ક્રિયાપદ (V1) આવે. દા.ત.: You should rest.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I can speak English.", "હું અંગ્રેજી બોલી શકું છું.", "આઈ કેન સ્પીક ઈંગ્લિશ."),
                LessonExample("Could you help me?", "શું તમે મને મદદ કરી શકો છો?", "કુડ યુ હેલ્પ મી?"),
                LessonExample("You should sleep early.", "તમારે વહેલા સૂવું જોઈએ.", "યુ શુડ સ્લીપ અર્લી."),
                LessonExample("Would you like some water?", "શું તમને થોડું પાણી જોઈશે?", "વુડ યુ લાઈક સમ વોટર?")
            ),
            questions = listOf(
                LessonQuestion("l2_07_q1", QuestionType.FILL_BLANK, "You ___ drink more water.", "સલાહ આપવા માટે:", null, listOf("should", "could", "would", "did"), "should", explanationGu = "સલાહ માટે 'should' (જોઈએ) વપરાય.", skillTag = "Modals"),
                LessonQuestion("l2_07_q2", QuestionType.FILL_BLANK, "___ you please repeat that?", "વિનમ્ર વિનંતી:", null, listOf("Could", "Should", "Must", "Did"), "Could", explanationGu = "વિનમ્ર વિનંતી માટે 'Could you please...?' ઉત્તમ છે.", skillTag = "Conversation"),
                LessonQuestion("l2_07_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'હું તરી શકું છું.'", "અંગ્રેજી કરો:", "I can swim.", listOf("I can swim.", "I should swim.", "I would swim.", "I did swim."), "I can swim.", explanationGu = "ક્ષમતા દર્શાવવા 'can' વપરાય.", skillTag = "Translation"),
                LessonQuestion("l2_07_q4", QuestionType.ERROR_IDENTIFY, "Fix: 'She can sings well.'", "ભૂલ શોધો:", null, listOf("sings -> sing", "can -> could", "well -> good", "No error"), "sings -> sing", explanationGu = "Modal verb 'can' પછી મૂળ ક્રિયાપદ 'sing' આવે.", skillTag = "Modals")
            )
        ),
        Lesson(
            id = "l2_08", levelIndex = 2, orderInLevel = 8,
            chapterTitle = "Connecting Words", chapterTitleGu = "જોડતા શબ્દો",
            title = "Prepositions (in, on, at, under)", titleGu = "નામયોગી અવ્યય (Prepositions)",
            conceptGu = "વસ્તુ ક્યાં છે અથવા સમય ક્યારે છે તે દર્શાવવા in, on, at, under, between વપરાય છે.",
            ruleGu = "in = અંદર/મહિનો/વર્ષ • on = ઉપર/વાર/તારીખ • at = ચોક્કસ સમય/જગ્યા • under = નીચે.",
            xpReward = 40,
            examples = listOf(
                LessonExample("The book is on the table.", "પુસ્તક ટેબલ પર છે.", "ધ બુક ઇઝ ઓન ધ ટેબલ."),
                LessonExample("The cat is under the chair.", "બિલાડી ખુરશીની નીચે છે.", "ધ કેટ ઇઝ અન્ડર ધ ચેર."),
                LessonExample("Meet me at 5 PM.", "મને સાંજે 5 વાગ્યે મળો.", "મીટ મી એટ ફાઈવ પીએમ.")
            ),
            questions = listOf(
                LessonQuestion("l2_08_q1", QuestionType.FILL_BLANK, "The keys are ___ my bag.", "ચાવી બેગની અંદર છે:", null, listOf("in", "on", "at", "under"), "in", explanationGu = "અંદર માટે 'in' વપરાય.", skillTag = "Prepositions"),
                LessonQuestion("l2_08_q2", QuestionType.FILL_BLANK, "The train arrives ___ 7:30 AM.", "ચોક્કસ સમય માટે:", null, listOf("in", "on", "at", "to"), "at", explanationGu = "ચોક્કસ ઘડિયાળના સમય પહેલાં 'at' આવે.", skillTag = "Prepositions"),
                LessonQuestion("l2_08_q3", QuestionType.FILL_BLANK, "My shoes are ___ the bed.", "પલંગની નીચે:", null, listOf("above", "under", "between", "in"), "under", explanationGu = "નીચે માટે 'under' વપરાય.", skillTag = "Prepositions"),
                LessonQuestion("l2_08_q4", QuestionType.MULTIPLE_CHOICE, "He was born ___ 2005.", "વર્ષ પહેલાં શું આવે?", null, listOf("in", "on", "at", "by"), "in", explanationGu = "વર્ષ અને મહિના પહેલાં 'in' આવે.", skillTag = "Prepositions")
            )
        ),
        Lesson(
            id = "l2_09", levelIndex = 2, orderInLevel = 9,
            chapterTitle = "Connecting Words", chapterTitleGu = "જોડતા શબ્દો",
            title = "Conjunctions (and, but, because)", titleGu = "સંયોજકો (and, but, because, so)",
            conceptGu = "બે નાનાં વાક્યોને જોડીને લાંબું અને અર્થપૂર્ણ વાક્ય બનાવવા સંયોજકો વપરાય છે.",
            ruleGu = "and = અને • but = પણ • because = કારણ કે • so = તેથી • or = અથવા.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I like tea and coffee.", "મને ચા અને કોફી ગમે છે.", "આઈ લાઈક ટી એન્ડ કોફી."),
                LessonExample("He is rich, but unhappy.", "તે અમીર છે, પણ દુઃખી છે.", "હી ઇઝ રિચ, બટ અનહેપ્પી."),
                LessonExample("I stayed home because it rained.", "હું ઘરે રહ્યો કારણ કે વરસાદ પડ્યો.", "બીકોઝ ઇટ રેઈન્ડ.")
            ),
            questions = listOf(
                LessonQuestion("l2_09_q1", QuestionType.FILL_BLANK, "I wanted to come, ___ I was sick.", "વિરોધાભાસ માટે:", null, listOf("and", "but", "because", "so"), "but", explanationGu = "વિરોધી વાત જોડવા 'but' (પણ) આવે.", skillTag = "Grammar"),
                LessonQuestion("l2_09_q2", QuestionType.FILL_BLANK, "She was hungry, ___ she ate lunch.", "પરિણામ બતાવવા:", null, listOf("because", "but", "so", "or"), "so", explanationGu = "'તેથી' (પરિણામ) માટે 'so' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l2_09_q3", QuestionType.FILL_BLANK, "I am happy ___ I got a new job.", "કારણ બતાવવા:", null, listOf("because", "but", "or", "so"), "because", explanationGu = "'કારણ કે' માટે 'because' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l2_09_q4", QuestionType.SCRAMBLED_WORDS, "Arrange: Tea or coffee?", "ગોઠવો:", "Tea or coffee", listOf("coffee", "or", "Tea"), "Tea or coffee", scrambledTokens = listOf("coffee", "or", "Tea"), explanationGu = "વિકલ્પ માટે 'or' (અથવા) વપરાય.", skillTag = "Conversation")
            )
        ),
        Lesson(
            id = "l2_10", levelIndex = 2, orderInLevel = 10,
            chapterTitle = "Real-Life Dialogues", chapterTitleGu = "વાસ્તવિક જીવનના સંવાદો",
            title = "Shopping & Directions", titleGu = "ખરીદી અને રસ્તો પૂછવો",
            conceptGu = "બજારમાં ભાવતાલ કરવા, દુકાનમાં ખરીદી કરવા અને અજાણ્યા શહેરમાં રસ્તો પૂછવા ઉપયોગી વાક્યો શીખીએ.",
            ruleGu = "'Excuse me, where is the ___?' સૌથી સભ્ય રીતે રસ્તો પૂછવાની રીત છે.",
            xpReward = 45,
            examples = listOf(
                LessonExample("Excuse me, where is the bus station?", "માફ કરશો, બસ સ્ટેશન ક્યાં છે?", "એક્સક્યુઝ મી, વેર ઇઝ ધ બસ સ્ટેશન?"),
                LessonExample("Go straight and turn left.", "સીધા જાઓ અને ડાબી બાજુ વળો.", "ગો સ્ટ્રેટ એન્ડ ટર્ન લેફ્ટ."),
                LessonExample("How much does this shirt cost?", "આ શર્ટની કિંમત કેટલી છે?", "હાઉ મચ ડઝ ધિસ શર્ટ કોસ્ટ?"),
                LessonExample("Can you give me a discount?", "શું તમે થોડું ડિસ્કાઉન્ટ આપી શકો?", "કેન યુ ગિવ મી અ ડિસ્કાઉન્ટ?")
            ),
            questions = listOf(
                LessonQuestion("l2_10_q1", QuestionType.COMPLETE_CONVO, "Customer: How much is this?\nShopkeeper: ___", "દુકાનદારનો સાચો જવાબ:", null, listOf("It is 500 rupees.", "Turn right.", "Good morning.", "Yes, I am."), "It is 500 rupees.", explanationGu = "કિંમત પૂછે ત્યારે રૂપિયામાં જવાબ અપાય.", skillTag = "Conversation"),
                LessonQuestion("l2_10_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'સીધા જાઓ અને જમણી બાજુ વળો.'", "રસ્તો બતાવો:", "Go straight and turn right.", listOf("Go straight and turn right.", "Go back and turn left.", "Stop and turn right.", "Walk left."), "Go straight and turn right.", explanationGu = "straight = સીધા, turn right = જમણે વળો.", skillTag = "Conversation"),
                LessonQuestion("l2_10_q3", QuestionType.LISTEN_SELECT, "Listen and choose the meaning:", "સાંભળીને અર્થ પસંદ કરો:", "Turn left", listOf("જમણે વળો", "ડાબે વળો", "સીધા જાઓ", "પાછા ફરો"), "ડાબે વળો", explanationGu = "Turn left = ડાબી બાજુ વળો.", skillTag = "Listening"),
                LessonQuestion("l2_10_q4", QuestionType.PRONUNCIATION, "Say aloud: 'Excuse me, where is the bank?'", "બોલીને અભ્યાસ કરો:", "Excuse me, where is the bank?", emptyList(), "Excuse me where is the bank", explanationGu = "શાબાશ! અજાણી જગ્યાએ આ રીતે નમ્રતાથી પૂછાય.", skillTag = "Speaking")
            )
        )
    )
}
