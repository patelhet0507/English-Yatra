package com.example.data.curriculum

import com.example.data.model.Lesson
import com.example.data.model.LessonExample
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

object CurriculumDataLevel1 {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "l1_01", levelIndex = 1, orderInLevel = 1,
            chapterTitle = "Building Blocks", chapterTitleGu = "મૂળભૂત અંગો",
            title = "Common Nouns", titleGu = "સામાન્ય નામ (Nouns)",
            conceptGu = "કોઈપણ વ્યક્તિ, સ્થળ, પ્રાણી કે વસ્તુના નામને Noun (નામ) કહેવાય છે.",
            ruleGu = "Proper Noun (Ahmedabad, Het) હંમેશા Capital થી શરૂ થાય; Common Noun (city, boy) small થી.",
            xpReward = 35,
            examples = listOf(
                LessonExample("Person: teacher, doctor, friend", "શિક્ષક, ડોક્ટર, મિત્ર", "ટીચર, ડોક્ટર, ફ્રેન્ડ"),
                LessonExample("Place: school, market, hospital", "શાળા, બજાર, હોસ્પિટલ", "સ્કૂલ, માર્કેટ, હોસ્પિટલ"),
                LessonExample("Thing: phone, bicycle, umbrella", "ફોન, સાયકલ, છત્રી", "ફોન, બાયસિકલ, અમ્બ્રેલા")
            ),
            questions = listOf(
                LessonQuestion("l1_01_q1", QuestionType.MULTIPLE_CHOICE, "Which word is a noun?", "નીચેમાંથી કયો શબ્દ નામ (Noun) છે?", null, listOf("Run", "Happy", "Hospital", "Quickly"), "Hospital", explanationGu = "Hospital (હોસ્પિટલ) એક સ્થળનું નામ છે, તેથી તે Noun છે.", skillTag = "Grammar"),
                LessonQuestion("l1_01_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'બજાર'", "'બજાર' એટલે:", "Market", listOf("School", "Market", "Office", "Park"), "Market", explanationGu = "Market (માર્કેટ) એટલે બજાર.", skillTag = "Vocabulary"),
                LessonQuestion("l1_01_q3", QuestionType.ERROR_IDENTIFY, "Spot the capitalization mistake: 'i live in ahmedabad.'", "ભૂલ શોધો:", null, listOf("i and ahmedabad must be capital", "live must be capital", "in must be capital", "No error"), "i and ahmedabad must be capital", explanationGu = "'I' અને શહેરનું નામ 'Ahmedabad' હંમેશા Capital આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_01_q4", QuestionType.MATCH_MEANING, "Meaning of 'Teacher':", "'Teacher' એટલે?", "Teacher", listOf("વિદ્યાર્થી", "શિક્ષક", "ડોક્ટર", "મિત્ર"), "શિક્ષક", explanationGu = "Teacher (ટીચર) = શિક્ષક.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l1_02", levelIndex = 1, orderInLevel = 2,
            chapterTitle = "Building Blocks", chapterTitleGu = "મૂળભૂત અંગો",
            title = "Pronouns", titleGu = "સર્વનામ (Pronouns)",
            conceptGu = "નામ વારંવાર બોલવાની જગ્યાએ I, You, He, She, It, We, They જેવા સર્વનામ વપરાય છે.",
            ruleGu = "પુરુષ માટે He, સ્ત્રી માટે She, વસ્તુ/પ્રાણી માટે It, બહુવચન માટે We/They.",
            xpReward = 35,
            examples = listOf(
                LessonExample("I / You / We / They", "હું / તમે / અમે / તેઓ", "આઈ / યુ / વી / ધે"),
                LessonExample("He is my brother.", "તે મારો ભાઈ છે.", "હી ઇઝ માય બ્રધર."),
                LessonExample("She is a nurse.", "તે નર્સ છે.", "શી ઇઝ અ નર્સ."),
                LessonExample("It is raining.", "વરસાદ પડી રહ્યો છે.", "ઇટ ઇઝ રેઈનિંગ.")
            ),
            questions = listOf(
                LessonQuestion("l1_02_q1", QuestionType.FILL_BLANK, "Priya is smart. ___ studies every day.", "ખાલી જગ્યા પૂરો:", null, listOf("He", "She", "It", "They"), "She", explanationGu = "પ્રિયા છોકરી છે, તેથી 'She' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l1_02_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'તેઓ'", "'તેઓ' માટે અંગ્રેજી સર્વનામ:", "They", listOf("We", "You", "They", "He"), "They", explanationGu = "They (ધે) એટલે તેઓ.", skillTag = "Vocabulary"),
                LessonQuestion("l1_02_q3", QuestionType.ERROR_IDENTIFY, "Choose the correct sentence:", "સાચું વાક્ય શોધો:", null, listOf("He is my sister.", "She is my sister.", "It is my sister.", "They is my sister."), "She is my sister.", explanationGu = "બહેન માટે 'She' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_02_q4", QuestionType.SCRAMBLED_WORDS, "Arrange: We are good friends.", "શબ્દો ગોઠવો:", "We are good friends", listOf("friends", "We", "good", "are"), "We are good friends", scrambledTokens = listOf("friends", "We", "good", "are"), explanationGu = "We are good friends (અમે સારા મિત્રો છીએ).", skillTag = "Sentence")
            )
        ),
        Lesson(
            id = "l1_03", levelIndex = 1, orderInLevel = 3,
            chapterTitle = "Building Blocks", chapterTitleGu = "મૂળભૂત અંગો",
            title = "Action Verbs", titleGu = "ક્રિયાપદ (Action Verbs)",
            conceptGu = "જે શબ્દ કોઈ ક્રિયા દર્શાવે (ખાવું, પીવું, જવું, વાંચવું) તેને Action Verb કહેવાય.",
            ruleGu = "વાક્યમાં કર્તા પછી તરત ક્રિયાપદ આવે: I drink tea (હું ચા પીઉં છું).",
            xpReward = 35,
            examples = listOf(
                LessonExample("Eat / Drink / Cook", "ખાવું / પીવું / રાંધવું", "ઈટ / ડ્રિંક / કૂક"),
                LessonExample("Read / Write / Speak", "વાંચવું / લખવું / બોલવું", "રીડ / રાઈટ / સ્પીક"),
                LessonExample("Go / Come / Walk", "જવું / આવવું / ચાલવું", "ગો / કમ / વોક"),
                LessonExample("I read every morning.", "હું રોજ સવારે વાંચું છું.", "આઈ રીડ એવરી મોર્નિંગ.")
            ),
            questions = listOf(
                LessonQuestion("l1_03_q1", QuestionType.MATCH_MEANING, "Meaning of 'Speak':", "'Speak' એટલે?", "Speak", listOf("સાંભળવું", "બોલવું", "લખવું", "ઊંઘવું"), "બોલવું", explanationGu = "Speak (સ્પીક) = બોલવું.", skillTag = "Vocabulary"),
                LessonQuestion("l1_03_q2", QuestionType.FILL_BLANK, "I ___ water every hour.", "હું દર કલાકે પાણી ___ છું:", null, listOf("eat", "drink", "read", "walk"), "drink", explanationGu = "પાણી માટે 'drink' (પીવું) વપરાય.", skillTag = "Vocabulary"),
                LessonQuestion("l1_03_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'ચાલવું'", "'ચાલવું' એટલે:", "Walk", listOf("Run", "Jump", "Walk", "Sit"), "Walk", explanationGu = "Walk (વોક) = ચાલવું ('l' સાયલન્ટ રહે છે).", skillTag = "Vocabulary"),
                LessonQuestion("l1_03_q4", QuestionType.LISTEN_SELECT, "Listen and select the action verb:", "સાંભળેલું ક્રિયાપદ પસંદ કરો:", "Write", listOf("Read", "Write", "Speak", "Listen"), "Write", explanationGu = "Write (રાઈટ) = લખવું.", skillTag = "Listening")
            )
        ),
        Lesson(
            id = "l1_04", levelIndex = 1, orderInLevel = 4,
            chapterTitle = "Building Blocks", chapterTitleGu = "મૂળભૂત અંગો",
            title = "Adjectives", titleGu = "વિશેષણ (Adjectives)",
            conceptGu = "નામની વિશેષતા (મોટું, નાનું, સુંદર, ગરમ, ઠંડું) બતાવતા શબ્દોને Adjectives કહેવાય.",
            ruleGu = "Adjective હંમેશા Noun ની આગળ આવે છે: Hot tea (ગરમ ચા).",
            xpReward = 35,
            examples = listOf(
                LessonExample("Big / Small", "મોટું / નાનું", "બિગ / સ્મોલ"),
                LessonExample("Hot / Cold", "ગરમ / ઠંડું", "હોટ / કોલ્ડ"),
                LessonExample("Happy / Sad / Tired", "ખુશ / ઉદાસ / થાકેલા", "હેપ્પી / સેડ / ટાયર્ડ"),
                LessonExample("This is a clean room.", "આ એક સ્વચ્છ ઓરડો છે.", "ધિસ ઇઝ અ ક્લીન રૂમ.")
            ),
            questions = listOf(
                LessonQuestion("l1_04_q1", QuestionType.MULTIPLE_CHOICE, "Opposite of 'Hot' is:", "'Hot' નો વિરોધી શબ્દ:", "Hot", listOf("Warm", "Cold", "Fast", "Heavy"), "Cold", explanationGu = "Hot (ગરમ) × Cold (ઠંડું).", skillTag = "Vocabulary"),
                LessonQuestion("l1_04_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'સુંદર'", "'સુંદર' એટલે:", "Beautiful", listOf("Ugly", "Beautiful", "Small", "Old"), "Beautiful", explanationGu = "Beautiful (બ્યુટીફુલ) = સુંદર.", skillTag = "Vocabulary"),
                LessonQuestion("l1_04_q3", QuestionType.SCRAMBLED_WORDS, "Arrange: I like hot tea.", "શબ્દો ગોઠવો:", "I like hot tea", listOf("tea", "I", "hot", "like"), "I like hot tea", scrambledTokens = listOf("tea", "I", "hot", "like"), explanationGu = "વિશેષણ 'hot' નામ 'tea' ની પહેલાં આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_04_q4", QuestionType.FILL_BLANK, "She is very ___ today because she passed!", "તે ખુશ છે:", null, listOf("happy", "sad", "angry", "cold"), "happy", explanationGu = "પાસ થવા બદલ તે happy (ખુશ) છે.", skillTag = "Vocabulary")
            )
        ),
        Lesson(
            id = "l1_05", levelIndex = 1, orderInLevel = 5,
            chapterTitle = "Grammar Basics", chapterTitleGu = "વ્યાકરણની શરૂઆત",
            title = "Articles: a, an, the", titleGu = "આર્ટિકલ્સ: a, an, the",
            conceptGu = "એકવચન નામની આગળ a અથવા an વપરાય છે. ખાસ કે ચોક્કસ વસ્તુ માટે the વપરાય છે.",
            ruleGu = "વ્યંજન અવાજ પહેલાં 'a' (a book). સ્વર અવાજ (a,e,i,o,u) પહેલાં 'an' (an apple, an hour). વિશ્વમાં એકમાત્ર વસ્તુ માટે 'the' (the sun).",
            xpReward = 40,
            examples = listOf(
                LessonExample("a book, a car, a pen", "એક પુસ્તક, એક ગાડી, એક પેન", "અ બુક, અ કાર, અ પેન"),
                LessonExample("an apple, an egg, an hour", "એક સફરજન, એક ઈંડું, એક કલાક", "એન એપલ, એન એગ, એન આઉઅર"),
                LessonExample("the sun, the moon, the Taj Mahal", "સૂર્ય, ચંદ્ર, તાજમહેલ", "ધ સન, ધ મૂન")
            ),
            questions = listOf(
                LessonQuestion("l1_05_q1", QuestionType.FILL_BLANK, "I eat ___ orange every morning.", "ખાલી જગ્યા પૂરો:", null, listOf("a", "an", "the", "no article"), "an", explanationGu = "Orange સ્વર 'o' થી શરૂ થાય છે તેથી 'an' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_05_q2", QuestionType.FILL_BLANK, "Wait for ___ hour.", "'hour' માં h સાયલન્ટ છે!", null, listOf("a", "an", "the", "no article"), "an", explanationGu = "hour નો ઉચ્ચાર 'આઉઅર' (સ્વર અવાજ) છે, તેથી 'an hour'.", skillTag = "Grammar"),
                LessonQuestion("l1_05_q3", QuestionType.FILL_BLANK, "___ moon shines at night.", "ચંદ્ર એકમાત્ર છે:", null, listOf("A", "An", "The", "My"), "The", explanationGu = "સૂર્ય, ચંદ્ર જેવી અનન્ય વસ્તુઓ પહેલાં 'The' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_05_q4", QuestionType.ERROR_IDENTIFY, "Find the error: 'He bought a umbrella.'", "ભૂલ શોધો:", null, listOf("a umbrella -> an umbrella", "bought -> buy", "He -> Him", "No error"), "a umbrella -> an umbrella", explanationGu = "Umbrella નો ઉચ્ચાર 'અ' સ્વરથી થાય છે, તેથી 'an umbrella'.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l1_06", levelIndex = 1, orderInLevel = 6,
            chapterTitle = "Grammar Basics", chapterTitleGu = "વ્યાકરણની શરૂઆત",
            title = "Singular & Plural", titleGu = "એકવચન અને બહુવચન",
            conceptGu = "એક વસ્તુ (Singular) માંથી એક કરતાં વધુ (Plural) બનાવવા મોટે ભાગે શબ્દના અંતે -s અથવા -es ઉમેરાય છે.",
            ruleGu = "Book → Books • Box → Boxes • Baby → Babies • અપવાદ: Child → Children, Man → Men, Woman → Women.",
            xpReward = 35,
            examples = listOf(
                LessonExample("One book → Three books", "એક પુસ્તક → ત્રણ પુસ્તકો", "વન બુક → થ્રી બુક્સ"),
                LessonExample("One bus → Two buses", "એક બસ → બે બસો", "વન બસ → ટુ બસીઝ"),
                LessonExample("One child → Many children", "એક બાળક → ઘણાં બાળકો", "વન ચાઈલ્ડ → મેની ચિલ્ડ્રન")
            ),
            questions = listOf(
                LessonQuestion("l1_06_q1", QuestionType.MULTIPLE_CHOICE, "Plural of 'Child' is:", "'Child' નું બહુવચન શું થાય?", "Children", listOf("Childs", "Childrens", "Children", "Childes"), "Children", explanationGu = "Child અનિયમિત નામ છે; તેનું બહુવચન Children થાય.", skillTag = "Grammar"),
                LessonQuestion("l1_06_q2", QuestionType.FILL_BLANK, "I have two ___ (બસ).", "ખાલી જગ્યા પૂરો:", null, listOf("bus", "buss", "buses", "busies"), "buses", explanationGu = "s થી અંત થતા શબ્દોમાં -es ઉમેરાય: buses.", skillTag = "Grammar"),
                LessonQuestion("l1_06_q3", QuestionType.MULTIPLE_CHOICE, "Plural of 'City':", "'City' નું બહુવચન:", null, listOf("Citys", "Cities", "Cityes", "Cites"), "Cities", explanationGu = "વ્યંજન + y હોય તો y કાઢીને -ies લાગે: Cities.", skillTag = "Spelling"),
                LessonQuestion("l1_06_q4", QuestionType.ERROR_IDENTIFY, "Spot the error: 'Five womens are here.'", "ભૂલ શોધો:", null, listOf("womens -> women", "are -> is", "Five -> Fives", "No error"), "womens -> women", explanationGu = "Woman નું બહુવચન Women થાય (womens ખોટું છે).", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l1_07", levelIndex = 1, orderInLevel = 7,
            chapterTitle = "Grammar Basics", chapterTitleGu = "વ્યાકરણની શરૂઆત",
            title = "This, That, These, Those", titleGu = "આ, પેલું, આ બધાં, પેલાં",
            conceptGu = "વસ્તુ નજીક છે કે દૂર અને એક છે કે વધારે — તે બતાવવા માટે આ ચાર શબ્દો વપરાય છે.",
            ruleGu = "નજીક (1): This • દૂર (1): That • નજીક (ઘણી): These • દૂર (ઘણી): Those.",
            xpReward = 35,
            examples = listOf(
                LessonExample("This is my phone.", "આ મારો ફોન છે. (નજીક, એક)", "ધિસ ઇઝ માય ફોન."),
                LessonExample("That is a big tree.", "પેલું મોટું ઝાડ છે. (દૂર, એક)", "ધેટ ઇઝ અ બિગ ટ્રી."),
                LessonExample("These are my keys.", "આ મારી ચાવીઓ છે. (નજીક, ઘણી)", "ધીઝ આર માય કીઝ."),
                LessonExample("Those are birds.", "પેલાં પક્ષીઓ છે. (દૂર, ઘણાં)", "ધોઝ આર બર્ડ્સ.")
            ),
            questions = listOf(
                LessonQuestion("l1_07_q1", QuestionType.FILL_BLANK, "___ are my shoes right here.", "નજીક પડેલાં બૂટ (બહુવચન):", null, listOf("This", "That", "These", "Those"), "These", explanationGu = "નજીકની બહુવચન વસ્તુઓ માટે 'These' વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l1_07_q2", QuestionType.FILL_BLANK, "Look at ___ stars in the sky!", "દૂર રહેલા તારા (બહુવચન):", null, listOf("this", "that", "these", "those"), "those", explanationGu = "દૂરની બહુવચન વસ્તુઓ માટે 'those' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_07_q3", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'પેલું ઘર મારું છે.'", "અંગ્રેજી કરો:", "That house is mine.", listOf("This house is mine.", "That house is mine.", "These house is mine.", "Those house is mine."), "That house is mine.", explanationGu = "દૂર એક વસ્તુ માટે 'That' આવે.", skillTag = "Translation"),
                LessonQuestion("l1_07_q4", QuestionType.ERROR_IDENTIFY, "Fix: 'This are my pens.'", "સાચું શું?", null, listOf("These are my pens.", "That are my pens.", "This is my pens.", "Those is my pens."), "These are my pens.", explanationGu = "'pens' બહુવચન છે, તેથી 'These are' આવે.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l1_08", levelIndex = 1, orderInLevel = 8,
            chapterTitle = "Sentence Building", chapterTitleGu = "વાક્ય રચના",
            title = "Is, Am, Are", titleGu = "Is, Am, Are નો ઉપયોગ",
            conceptGu = "વર્તમાનકાળમાં 'છું / છે / છીએ / છો' કહેવા માટે am, is, અને are વપરાય છે.",
            ruleGu = "I → am • He / She / It / એક નામ → is • You / We / They / બહુવચન → are.",
            xpReward = 40,
            examples = listOf(
                LessonExample("I am a learner.", "હું શીખનાર છું.", "આઈ એમ અ લર્નર."),
                LessonExample("He is at home.", "તે ઘરે છે.", "હી ઇઝ એટ હોમ."),
                LessonExample("We are ready.", "અમે તૈયાર છીએ.", "વી આર રેડી.")
            ),
            questions = listOf(
                LessonQuestion("l1_08_q1", QuestionType.FILL_BLANK, "I ___ happy to learn English.", "I સાથે શું આવે?", null, listOf("is", "am", "are", "be"), "am", explanationGu = "I સાથે હંમેશા 'am' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_08_q2", QuestionType.FILL_BLANK, "They ___ from Surat.", "They સાથે શું આવે?", null, listOf("is", "am", "are", "was"), "are", explanationGu = "They બહુવચન છે, તેથી 'are' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_08_q3", QuestionType.FILL_BLANK, "My brother ___ a teacher.", "My brother (એકવચન):", null, listOf("is", "am", "are", "were"), "is", explanationGu = "એકવચન કર્તા સાથે 'is' આવે.", skillTag = "Grammar"),
                LessonQuestion("l1_08_q4", QuestionType.ERROR_IDENTIFY, "Spot the error: 'You is my friend.'", "ભૂલ શોધો:", null, listOf("is -> are", "You -> He", "friend -> friends", "No error"), "is -> are", explanationGu = "'You' સાથે હંમેશા 'are' વપરાય: You are my friend.", skillTag = "Grammar")
            )
        ),
        Lesson(
            id = "l1_09", levelIndex = 1, orderInLevel = 9,
            chapterTitle = "Sentence Building", chapterTitleGu = "વાક્ય રચના",
            title = "Basic Sentence Order (SVO)", titleGu = "વાક્યની સાચી રચના",
            conceptGu = "ગુજરાતીમાં ક્રિયાપદ અંતે આવે ('હું કેરી ખાઉં છું'), પણ અંગ્રેજીમાં ક્રિયાપદ વચ્ચે આવે ('I eat mango').",
            ruleGu = "અંગ્રેજી ક્રમ: Subject (કર્તા) + Verb (ક્રિયાપદ) + Object (કર્મ). દા.ત.: I (હું) + read (વાંચું છું) + a book (પુસ્તક).",
            xpReward = 40,
            examples = listOf(
                LessonExample("I eat mangoes.", "હું કેરી ખાઉં છું.", "આઈ ઈટ મેંગોઝ."),
                LessonExample("She drinks milk.", "તે દૂધ પીવે છે.", "શી ડ્રિંક્સ મિલ્ક."),
                LessonExample("We play cricket.", "અમે ક્રિકેટ રમીએ છીએ.", "વી પ્લે ક્રિકેટ.")
            ),
            questions = listOf(
                LessonQuestion("l1_09_q1", QuestionType.SCRAMBLED_WORDS, "Arrange: I love my family.", "સાચા ક્રમમાં ગોઠવો:", "I love my family", listOf("family", "I", "my", "love"), "I love my family", scrambledTokens = listOf("family", "I", "my", "love"), explanationGu = "Subject (I) + Verb (love) + Object (my family).", skillTag = "Sentence"),
                LessonQuestion("l1_09_q2", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'અમે ક્રિકેટ રમીએ છીએ.'", "અંગ્રેજી કરો:", "We play cricket.", listOf("We cricket play.", "We play cricket.", "Play we cricket.", "Cricket play we."), "We play cricket.", explanationGu = "અંગ્રેજીમાં Verb (play) વચ્ચે આવે: We play cricket.", skillTag = "Translation"),
                LessonQuestion("l1_09_q3", QuestionType.SCRAMBLED_WORDS, "Arrange: They watch a movie.", "ગોઠવો:", "They watch a movie", listOf("movie", "a", "They", "watch"), "They watch a movie", scrambledTokens = listOf("movie", "a", "They", "watch"), explanationGu = "They watch a movie (તેઓ ફિલ્મ જુએ છે).", skillTag = "Sentence"),
                LessonQuestion("l1_09_q4", QuestionType.WRITE_SENTENCE, "Translate into English: 'હું પાણી પીઉં છું.'", "તમારી રીતે લખો:", audioText = "I drink water", correctAnswer = "I drink water", acceptedAlternatives = listOf("I drink water.", "I am drinking water"), explanationGu = "ખૂબ સરસ! 'I drink water.' સાચો SVO ક્રમ છે.", skillTag = "Writing")
            )
        ),
        Lesson(
            id = "l1_10", levelIndex = 1, orderInLevel = 10,
            chapterTitle = "Everyday Conversations", chapterTitleGu = "રોજિંદી વાતચીત",
            title = "Question Words (WH)", titleGu = "પ્રશ્નસૂચક શબ્દો (WH)",
            conceptGu = "કોઈને પ્રશ્ન પૂછવા What, Why, Where, When, Who, અને How વપરાય છે.",
            ruleGu = "What = શું • Why = કેમ • Where = ક્યાં • When = ક્યારે • Who = કોણ • How = કેવી રીતે/કેટલું.",
            xpReward = 40,
            examples = listOf(
                LessonExample("What is your name?", "તમારું નામ શું છે?", "વોટ ઇઝ યોર નેમ?"),
                LessonExample("Where do you live?", "તમે ક્યાં રહો છો?", "વેર ડુ યુ લિવ?"),
                LessonExample("When is the train?", "ટ્રેન ક્યારે છે?", "વેન ઇઝ ધ ટ્રેન?"),
                LessonExample("Why are you late?", "તમે મોડા કેમ છો?", "વાય આર યુ લેટ?")
            ),
            questions = listOf(
                LessonQuestion("l1_10_q1", QuestionType.MATCH_MEANING, "Which word means 'ક્યાં'?", "'ક્યાં' માટે કયો WH શબ્દ?", null, listOf("When", "Where", "Who", "Why"), "Where", explanationGu = "Where (વેર) એટલે ક્યાં (સ્થળ પૂછવા).", skillTag = "Grammar"),
                LessonQuestion("l1_10_q2", QuestionType.FILL_BLANK, "___ is your best friend?", "તમારો શ્રેષ્ઠ મિત્ર કોણ છે?", null, listOf("Who", "What", "Where", "When"), "Who", explanationGu = "વ્યક્તિ પૂછવા 'Who' (કોણ) વપરાય.", skillTag = "Grammar"),
                LessonQuestion("l1_10_q3", QuestionType.COMPLETE_CONVO, "A: ___ are you going?\nB: To the market.", "સંવાદ પૂર્ણ કરો:", null, listOf("Where", "Who", "When", "Why"), "Where", explanationGu = "જવાબમાં સ્થળ (To the market) છે, તેથી પ્રશ્ન 'Where' થી થાય.", skillTag = "Conversation"),
                LessonQuestion("l1_10_q4", QuestionType.TRANSLATE_GU_TO_EN, "Translate: 'આની કિંમત કેટલી છે?'", "દુકાનમાં શું પૂછશો?", "How much is this?", listOf("How much is this?", "Where is this?", "Who is this?", "When is this?"), "How much is this?", explanationGu = "કિંમત પૂછવા 'How much is this?' વપરાય.", skillTag = "Conversation")
            )
        )
    )
}
