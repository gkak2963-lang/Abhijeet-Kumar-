package com.example.data

object LearningContent {
    val badges: List<BadgeItem> = listOf(
        BadgeItem("first_spark", "✨", "पहली चमक", "First Spark", "10 स्टार्स जीतें", "Earn 10 stars"),
        BadgeItem("quiz_whiz", "🏆", "क्विज़ विजेता", "Quiz Whiz", "एक क्विज़ पूरा करें", "Complete any quiz"),
        BadgeItem("daily_hero", "🔥", "डेली हीरो", "Daily Hero", "50 स्टार्स का लक्ष्य पूरा करें", "Hit 50 stars today"),
        BadgeItem("code_star", "🤖", "कोडिंग स्टार", "Code Star", "कोडिंग पहेली हल करें", "Solve a coding level"),
        BadgeItem("artist", "🎨", "कलाकार", "Little Artist", "ड्राइंग कैनवास पर बनाएं", "Create artwork"),
        BadgeItem("musician", "🎹", "संगीतकार", "Melody Maker", "रेनबो पियानो बजाएं", "Play Rainbow Piano"),
        BadgeItem("ai_buddy", "🦉", "AI दोस्त", "AI Buddy", "Sparky से बात करें", "Chat or call Sparky"),
        BadgeItem("star_collector", "👑", "स्टार चैंपियन", "Star Champion", "100 कुल स्टार्स जीतें", "Collect 100 total stars")
    )

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem("fc1", "अंतरिक्ष", "Space", "🪐", "सौरमंडल में कितने ग्रह हैं?", "How many planets are in our solar system?", "8 ग्रह! (बुध, शुक्र, पृथ्वी, मंगल, बृहस्पति, शनि, अरुण, वरुण)", "8 planets! Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus, Neptune."),
        FlashcardItem("fc2", "भारत", "India", "🦚", "भारत का राष्ट्रीय पक्षी कौन है?", "What is the national bird of India?", "मोर (Peacock) — इसे 1963 में राष्ट्रीय पक्षी चुना गया।", "The Peacock! It symbolizes grace, beauty, and joy."),
        FlashcardItem("fc3", "विज्ञान", "Science", "🌿", "पौधे अपना भोजन कैसे बनाते हैं?", "How do plants make their own food?", "प्रकाश संश्लेषण (Photosynthesis) — धूप, पानी और हवा से!", "Photosynthesis — using sunlight, water, and carbon dioxide."),
        FlashcardItem("fc4", "गणित", "Maths", "📐", "त्रिभुज के तीनों कोणों का योग?", "Sum of angles inside a triangle?", "हमेशा 180° होता है!", "Always equals 180 degrees!"),
        FlashcardItem("fc5", "इंग्लिश", "English", "📚", "'Brave' का विलोम (Opposite)?", "Opposite of the word 'Brave'?", "Coward (डरपोक) — Brave मतलब बहादुर!", "Coward / Timid — Brave means courageous."),
        FlashcardItem("fc6", "समुद्र", "Ocean", "🐋", "पृथ्वी का सबसे बड़ा जानवर?", "Largest animal on Earth?", "नीली व्हेल (Blue Whale) — यह डायनासोर से भी बड़ी है!", "The Blue Whale! Its heart is as big as a small car."),
        FlashcardItem("fc7", "शरीर", "Body", "❤️", "मानव शरीर में कितनी हड्डियाँ होती हैं?", "How many bones in an adult human body?", "206 हड्डियाँ! (बच्चों में जन्म के समय लगभग 300 होती हैं)", "206 bones! Babies are born with about 300."),
        FlashcardItem("fc8", "अंतरिक्ष", "Space", "☀️", "सूरज की रोशनी पृथ्वी तक कितनी देर में पहुँचती है?", "How long does sunlight take to reach Earth?", "लगभग 8 मिनट 20 सेकंड!", "About 8 minutes and 20 seconds!")
    )

    val explorerFacts: List<ExplorerFact> = listOf(
        ExplorerFact("ef1", "अंतरिक्ष", "Space", "🚀", "शुक्र ग्रह पर एक दिन उसके एक साल से भी बड़ा होता है!", "A single day on Venus is longer than a year on Venus!"),
        ExplorerFact("ef2", "प्रकृति", "Nature", "🐝", "मधुमक्खियों के पास 5 आँखें होती हैं — 2 बड़ी और 3 छोटी!", "Bees have 5 eyes — two big ones and three tiny ones on top."),
        ExplorerFact("ef3", "भारत", "India", "♟️", "शतरंज (Chess) खेल की खोज भारत में हुई थी!", "The game of Chess was invented in ancient India."),
        ExplorerFact("ef4", "समुद्र", "Ocean", "🐙", "ऑक्टोपस के पास 3 दिल और नीला खून होता है!", "An octopus has 3 hearts and bright blue blood."),
        ExplorerFact("ef5", "शरीर", "Body", "🧠", "हमारा दिमाग दिन से ज़्यादा रात को सपनों में सक्रिय रहता है!", "Your brain stays super active building memories while you sleep."),
        ExplorerFact("ef6", "विज्ञान", "Science", "🌈", "इंद्रधनुष असल में एक पूरा गोल घेरा होता है!", "A rainbow is actually a full circle when viewed from high in the sky.")
    )

    val codingLevels: List<CodingLevel> = listOf(
        CodingLevel(
            id = 1,
            titleHi = "लेवल 1: तारे तक पहुँचें",
            titleEn = "Level 1: Reach the Star",
            start = GridPos(3, 0),
            goal = GridPos(0, 3),
            walls = setOf(GridPos(2, 1), GridPos(1, 2)),
            hintSteps = 6
        ),
        CodingLevel(
            id = 2,
            titleHi = "लेवल 2: दीवार से बचें",
            titleEn = "Level 2: Dodging Walls",
            start = GridPos(3, 0),
            goal = GridPos(0, 2),
            walls = setOf(GridPos(2, 0), GridPos(2, 1), GridPos(1, 2), GridPos(1, 3)),
            hintSteps = 5
        ),
        CodingLevel(
            id = 3,
            titleHi = "लेवल 3: अंतरिक्ष भूलभुलैया",
            titleEn = "Level 3: Space Maze",
            start = GridPos(3, 3),
            goal = GridPos(0, 0),
            walls = setOf(GridPos(2, 2), GridPos(2, 3), GridPos(1, 0), GridPos(1, 1)),
            hintSteps = 6
        )
    )

    val pianoNotes: List<Triple<String, String, Double>> = listOf(
        Triple("सा", "C", 261.63),
        Triple("रे", "D", 293.66),
        Triple("ग", "E", 329.63),
        Triple("म", "F", 349.23),
        Triple("प", "G", 392.00),
        Triple("ध", "A", 440.00),
        Triple("नि", "B", 493.88),
        Triple("सा+", "C+", 523.25)
    )

    val quizBank: List<QuizQuestion> = listOf(
        // MATH
        QuizQuestion("m1", Subject.MATH, AgeGroup.JUNIOR, "🍎", "3 सेब + 2 सेब कितने हुए?", "3 apples + 2 apples = ?", listOf("4", "5", "6", "3"), listOf("4", "5", "6", "3"), 1, "3 और 2 जोड़ने पर 5 होते हैं!", "3 plus 2 equals 5!"),
        QuizQuestion("m2", Subject.MATH, AgeGroup.JUNIOR, "⭐", "10 - 4 कितना होता है?", "What is 10 - 4?", listOf("5", "7", "6", "8"), listOf("5", "7", "6", "8"), 2, "10 में से 4 घटाने पर 6 बचते हैं।", "Taking 4 away from 10 leaves 6."),
        QuizQuestion("m3", Subject.MATH, AgeGroup.JUNIOR, "🔺", "एक त्रिभुज में कितनी भुजाएँ होती हैं?", "How many sides does a triangle have?", listOf("2", "3", "4", "5"), listOf("2", "3", "4", "5"), 1, "त्रिभुज की 3 सीधी भुजाएँ होती हैं।", "A triangle always has 3 sides."),
        QuizQuestion("m4", Subject.MATH, AgeGroup.EXPLORER, "✖️", "7 × 8 कितना होता है?", "What is 7 × 8?", listOf("54", "56", "63", "48"), listOf("54", "56", "63", "48"), 1, "5-6-7-8 ट्रिक: 56 = 7 × 8!", "Fun trick: 5, 6, 7, 8 → 56 = 7 × 8!"),
        QuizQuestion("m5", Subject.MATH, AgeGroup.EXPLORER, "➗", "36 ÷ 6 कितना होगा?", "What is 36 ÷ 6?", listOf("5", "6", "7", "8"), listOf("5", "6", "7", "8"), 1, "क्योंकि 6 × 6 = 36!", "Because 6 × 6 = 36!"),
        QuizQuestion("m6", Subject.MATH, AgeGroup.EXPLORER, "⏰", "एक घंटे में कितने मिनट होते हैं?", "How many minutes are in 1 hour?", listOf("30", "60", "90", "100"), listOf("30", "60", "90", "100"), 1, "1 घंटे में 60 मिनट होते हैं।", "One hour has 60 minutes."),
        QuizQuestion("m7", Subject.MATH, AgeGroup.EXPLORER, "🍕", "1/2 + 1/2 बराबर है:", "1/2 + 1/2 equals:", listOf("1/4", "1", "2", "1/2"), listOf("1/4", "1", "2", "1/2"), 1, "दो आधे मिलकर एक पूरा बनते हैं!", "Two halves make 1 whole!"),
        QuizQuestion("m8", Subject.MATH, AgeGroup.GENIUS, "🔢", "सबसे छोटी अभाज्य संख्या (Prime) कौन है?", "Which is the smallest prime number?", listOf("0", "1", "2", "3"), listOf("0", "1", "2", "3"), 2, "2 सबसे छोटी और एकमात्र सम अभाज्य संख्या है।", "2 is the smallest and only even prime number."),
        QuizQuestion("m9", Subject.MATH, AgeGroup.GENIUS, "📏", "8 cm भुजा वाले वर्ग का क्षेत्रफल?", "Area of a square with side 8 cm?", listOf("32 cm²", "64 cm²", "16 cm²", "48 cm²"), listOf("32 cm²", "64 cm²", "16 cm²", "48 cm²"), 1, "क्षेत्रफल = भुजा × भुजा = 8 × 8 = 64 cm²।", "Area = side × side = 8 × 8 = 64 cm²."),
        QuizQuestion("m10", Subject.MATH, AgeGroup.GENIUS, "💯", "200 का 25% कितना होगा?", "What is 25% of 200?", listOf("25", "50", "75", "100"), listOf("25", "50", "75", "100"), 1, "25% मतलब एक-चौथाई: 200 ÷ 4 = 50।", "25% means one-fourth: 200 ÷ 4 = 50."),
        QuizQuestion("m11", Subject.MATH, AgeGroup.EXPLORER, "🔷", "12 + 19 कितना होगा?", "What is 12 + 19?", listOf("29", "30", "31", "32"), listOf("29", "30", "31", "32"), 2, "12 + 20 = 32, फिर 1 घटाएं = 31!", "12 + 20 = 32, minus 1 equals 31!"),

        // ENGLISH
        QuizQuestion("e1", Subject.ENGLISH, AgeGroup.JUNIOR, "🐶", "‘Cat’ का बहुवचन (Plural) क्या है?", "What is the plural of 'Cat'?", listOf("Cat", "Cats", "Cates", "Caties"), listOf("Cat", "Cats", "Cates", "Caties"), 1, "अधिकांश शब्दों के अंत में 's' लगाकर बहुवचन बनता है।", "Add 's' to make most nouns plural: cats!"),
        QuizQuestion("e2", Subject.ENGLISH, AgeGroup.JUNIOR, "🌞", "'Hot' का विलोम (Opposite) शब्द?", "Opposite of 'Hot'?", listOf("Warm", "Cold", "Big", "Bright"), listOf("Warm", "Cold", "Big", "Bright"), 1, "Hot का उल्टा Cold होता है।", "The opposite of hot is cold."),
        QuizQuestion("e3", Subject.ENGLISH, AgeGroup.EXPLORER, "✍️", "सही स्पेलिंग चुनें:", "Choose the correct spelling:", listOf("Beutiful", "Beautiful", "Beautifull", "Buetiful"), listOf("Beutiful", "Beautiful", "Beautifull", "Buetiful"), 1, "सही स्पेलिंग: B-E-A-U-T-I-F-U-L!", "Remember: Big Elephants Are Ugly → B-E-A-U-T-I-F-U-L."),
        QuizQuestion("e4", Subject.ENGLISH, AgeGroup.EXPLORER, "🏃", "‘Run’ किस प्रकार का शब्द है?", "What part of speech is 'Run'?", listOf("Noun", "Verb", "Adjective", "Pronoun"), listOf("Noun", "Verb", "Adjective", "Pronoun"), 1, "Run एक काम (Action) है, इसलिए यह Verb है।", "'Run' shows an action, so it is a Verb."),
        QuizQuestion("e5", Subject.ENGLISH, AgeGroup.EXPLORER, "🦉", "वाक्य पूरा करें: She ___ a smart girl.", "Fill in the blank: She ___ a smart girl.", listOf("am", "is", "are", "were"), listOf("am", "is", "are", "were"), 1, "He/She/It के साथ 'is' आता है।", "Use 'is' with singular subjects like 'She'."),
        QuizQuestion("e6", Subject.ENGLISH, AgeGroup.GENIUS, "📖", "'Ancient' का समानार्थी (Synonym)?", "Synonym of 'Ancient'?", listOf("Modern", "Old", "Tiny", "Loud"), listOf("Modern", "Old", "Tiny", "Loud"), 1, "Ancient का अर्थ बहुत पुराना (Old) होता है।", "'Ancient' means very old."),
        QuizQuestion("e7", Subject.ENGLISH, AgeGroup.GENIUS, "✨", "सही वाक्य चुनें:", "Pick the correct sentence:", listOf("He don't like milk.", "He doesn't like milk.", "He aren't like milk.", "He isn't like milk."), listOf("He don't like milk.", "He doesn't like milk.", "He aren't like milk.", "He isn't like milk."), 1, "'He' के साथ 'doesn't' का उपयोग होता है।", "Third-person singular 'He' pairs with 'doesn't'."),
        QuizQuestion("e8", Subject.ENGLISH, AgeGroup.EXPLORER, "🍎", "A/An चुनें: I ate ___ apple.", "Choose A or An: I ate ___ apple.", listOf("a", "an", "the", "no word"), listOf("a", "an", "the", "no word"), 1, "Vowel (a,e,i,o,u) ध्वनि से पहले 'an' आता है।", "Use 'an' before a vowel sound like 'apple'."),

        // SCIENCE
        QuizQuestion("s1", Subject.SCIENCE, AgeGroup.JUNIOR, "🌿", "पौधे किससे पानी सोखते हैं?", "Which part of a plant drinks water?", listOf("पत्ते (Leaves)", "जड़ें (Roots)", "फूल (Flowers)", "फल (Fruits)"), listOf("Leaves", "Roots", "Flowers", "Fruits"), 1, "जड़ें मिट्टी से पानी और खनिज सोखती हैं।", "Roots absorb water and nutrients from the soil."),
        QuizQuestion("s2", Subject.SCIENCE, AgeGroup.JUNIOR, "🌙", "रात में हमें रोशनी कौन देता है?", "What shines brightly in the night sky?", listOf("चाँद (Moon)", "बारिश (Rain)", "बर्फ (Snow)", "पेड़ (Tree)"), listOf("Moon", "Rain", "Snow", "Tree"), 0, "चाँद सूरज की रोशनी को परावर्तित करके चमकता है।", "The Moon reflects sunlight at night."),
        QuizQuestion("s3", Subject.SCIENCE, AgeGroup.EXPLORER, "🪐", "कौन सा ग्रह 'लाल ग्रह' कहलाता है?", "Which planet is known as the Red Planet?", listOf("शुक्र (Venus)", "मंगल (Mars)", "शनि (Saturn)", "बृहस्पति (Jupiter)"), listOf("Venus", "Mars", "Saturn", "Jupiter"), 1, "मंगल पर आयरन ऑक्साइड (जंग) की धूल से यह लाल दिखता है।", "Iron-rich dust gives Mars its reddish color."),
        QuizQuestion("s4", Subject.SCIENCE, AgeGroup.EXPLORER, "💧", "पानी किस तापमान पर उबलता है?", "At what temperature does water boil?", listOf("50°C", "80°C", "100°C", "120°C"), listOf("50°C", "80°C", "100°C", "120°C"), 2, "समुद्र तल पर पानी 100°C पर उबलता है।", "Pure water boils at 100°C at sea level."),
        QuizQuestion("s5", Subject.SCIENCE, AgeGroup.EXPLORER, "🫁", "पौधे कौन सी गैस छोड़ते हैं?", "Which gas do plants release?", listOf("ऑक्सीजन (Oxygen)", "नाइट्रोजन", "हीलियम", "मीथेन"), listOf("Oxygen", "Nitrogen", "Helium", "Methane"), 0, "प्रकाश संश्लेषण में पौधे हमें साँस लेने के लिए ऑक्सीजन देते हैं!", "Plants release Oxygen during photosynthesis!"),
        QuizQuestion("s6", Subject.SCIENCE, AgeGroup.GENIUS, "⚡", "बिजली के बल्ब के अंदर किसका तार होता है?", "Which metal makes light bulb filaments?", listOf("लोहा (Iron)", "टंगस्टन (Tungsten)", "सोना (Gold)", "ताँबा (Copper)"), listOf("Iron", "Tungsten", "Gold", "Copper"), 1, "टंगस्टन का गलनांक बहुत अधिक होता है।", "Tungsten has a very high melting point."),
        QuizQuestion("s7", Subject.SCIENCE, AgeGroup.GENIUS, "🧬", "कोशिका (Cell) का पावरहाउस कौन है?", "What is the powerhouse of the cell?", listOf("न्यूक्लियस", "माइटोकॉन्ड्रिया", "राइबोसोम", "कोशिका भित्ति"), listOf("Nucleus", "Mitochondria", "Ribosome", "Cell wall"), 1, "माइटोकॉन्ड्रिया भोजन से ऊर्जा (ATP) बनाता है।", "Mitochondria converts nutrients into cell energy (ATP)."),
        QuizQuestion("s8", Subject.SCIENCE, AgeGroup.EXPLORER, "🦋", "तितली पहले क्या होती है?", "What is a baby butterfly called?", listOf("टैडपोल", "कैटरपिलर", "शावक", "चूज़ा"), listOf("Tadpole", "Caterpillar", "Cub", "Chick"), 1, "कैटरपिलर रूपांतरित होकर सुंदर तितली बनता है!", "A caterpillar transforms inside a chrysalis into a butterfly."),

        // GK & INDIA
        QuizQuestion("g1", Subject.GK, AgeGroup.JUNIOR, "🇮🇳", "भारत की राजधानी क्या है?", "What is the capital of India?", listOf("मुंबई", "नई दिल्ली", "कोलकाता", "चेन्नई"), listOf("Mumbai", "New Delhi", "Kolkata", "Chennai"), 1, "नई दिल्ली भारत की राजधानी है।", "New Delhi is the capital city of India."),
        QuizQuestion("g2", Subject.GK, AgeGroup.JUNIOR, "🐅", "भारत का राष्ट्रीय पशु कौन है?", "What is India's national animal?", listOf("शेर", "बाघ (Tiger)", "हाथी", "हिरण"), listOf("Lion", "Royal Bengal Tiger", "Elephant", "Deer"), 1, "रॉयल बंगाल टाइगर भारत का राष्ट्रीय पशु है।", "The Royal Bengal Tiger is India's national animal."),
        QuizQuestion("g3", Subject.GK, AgeGroup.EXPLORER, "🚀", "भारत के अंतरिक्ष मिशन संगठन का नाम?", "What is India's space agency called?", listOf("NASA", "ISRO", "ESA", "WHO"), listOf("NASA", "ISRO", "ESA", "WHO"), 1, "ISRO (इसरो) ने चंद्रयान-3 को चाँद के दक्षिणी ध्रुव पर उतारा!", "ISRO landed Chandrayaan-3 near the Moon's south pole!"),
        QuizQuestion("g4", Subject.GK, AgeGroup.EXPLORER, "🏔️", "दुनिया का सबसे ऊँचा पर्वत?", "Highest mountain on Earth?", listOf("माउंट एवरेस्ट", "अरावली", "विंध्य", "फुजी"), listOf("Mount Everest", "Aravalli", "Alps", "Mount Fuji"), 0, "माउंट एवरेस्ट 8,848.86 मीटर ऊँचा है।", "Mount Everest rises 8,848.86 meters above sea level."),
        QuizQuestion("g5", Subject.GK, AgeGroup.EXPLORER, "🏛️", "ताजमहल किस शहर में है?", "Which city is home to the Taj Mahal?", listOf("जयपुर", "आगरा", "वाराणसी", "दिल्ली"), listOf("Jaipur", "Agra", "Varanasi", "Delhi"), 1, "ताजमहल उत्तर प्रदेश के आगरा में यमुना नदी के किनारे है।", "The Taj Mahal stands in Agra along the Yamuna River."),
        QuizQuestion("g6", Subject.GK, AgeGroup.GENIUS, "🌊", "पृथ्वी का सबसे बड़ा महासागर?", "Largest ocean on Earth?", listOf("हिंद महासागर", "प्रशांत महासागर", "अटलांटिक", "आर्कटिक"), listOf("Indian Ocean", "Pacific Ocean", "Atlantic Ocean", "Arctic Ocean"), 1, "प्रशांत महासागर पृथ्वी के लगभग एक-तिहाई भाग में फैला है।", "The Pacific Ocean covers about one-third of Earth's surface."),
        QuizQuestion("g7", Subject.GK, AgeGroup.GENIUS, "🗺️", "भारत में कितने राज्य (States) हैं?", "How many states are in India?", listOf("26", "28", "29", "30"), listOf("26", "28", "29", "30"), 1, "भारत में 28 राज्य और 8 केंद्र शासित प्रदेश हैं।", "India has 28 states and 8 union territories."),

        // LOGIC
        QuizQuestion("l1", Subject.LOGIC, AgeGroup.JUNIOR, "🔢", "पैटर्न पूरा करें: 2, 4, 6, ___", "Complete the pattern: 2, 4, 6, ___", listOf("7", "8", "9", "10"), listOf("7", "8", "9", "10"), 1, "हर बार +2 बढ़ रहा है, तो अगला 8 होगा!", "Adding 2 each time gives 8!"),
        QuizQuestion("l2", Subject.LOGIC, AgeGroup.JUNIOR, "🔴", "🔴 🔵 🔴 🔵 ___ आगे क्या आएगा?", "What comes next: 🔴 🔵 🔴 🔵 ___", listOf("🔴", "🟢", "🟡", "⚫"), listOf("🔴", "🟢", "🟡", "⚫"), 0, "लाल और नीला बारी-बारी आ रहे हैं।", "The colors alternate red, blue, red, blue, red!"),
        QuizQuestion("l3", Subject.LOGIC, AgeGroup.EXPLORER, "🧩", "पैटर्न देखें: 5, 10, 20, 40, ___", "Find the next number: 5, 10, 20, 40, ___", listOf("50", "60", "80", "100"), listOf("50", "60", "80", "100"), 2, "हर संख्या पिछली से दोगुनी हो रही है: 40 × 2 = 80!", "Each number doubles: 40 × 2 = 80!"),
        QuizQuestion("l4", Subject.LOGIC, AgeGroup.EXPLORER, "🔍", "सबसे अलग चुनें: सेब, आम, केला, गाजर", "Odd one out: Apple, Mango, Banana, Carrot", listOf("सेब", "आम", "केला", "गाजर"), listOf("Apple", "Mango", "Banana", "Carrot"), 3, "बाकी तीनों फल हैं, गाजर एक सब्ज़ी है!", "Apple, Mango, and Banana are fruits; Carrot is a vegetable!"),
        QuizQuestion("l5", Subject.LOGIC, AgeGroup.EXPLORER, "🤔", "कौन सी चीज़ गीली होने पर और सूखती नहीं बल्कि आपको सुखाती है?", "What gets wetter while drying?", listOf("तौलिया (Towel)", "पानी", "साबुन", "चम्मच"), listOf("A towel", "Water", "Soap", "A spoon"), 0, "तौलिया आपको सुखाते समय खुद गीला हो जाता है!", "A towel absorbs water as it dries you off!"),
        QuizQuestion("l6", Subject.LOGIC, AgeGroup.GENIUS, "🧠", "अगर CAT = 24 है (3+1+20), तो BAT = ?", "If CAT = 24 (3+1+20), then BAT = ?", listOf("21", "22", "23", "25"), listOf("21", "22", "23", "25"), 2, "B=2, A=1, T=20 → 2+1+20 = 23!", "B=2, A=1, T=20 → 2+1+20 = 23!"),
        QuizQuestion("l7", Subject.LOGIC, AgeGroup.GENIUS, "📅", "परसों सोमवार था, तो कल कौन सा दिन होगा?", "If the day before yesterday was Monday, what is tomorrow?", listOf("बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"), listOf("Wednesday", "Thursday", "Friday", "Saturday"), 1, "परसों सोमवार → आज बुधवार → कल गुरुवार!", "Day before yesterday = Mon → Today = Wed → Tomorrow = Thu!")
    )

    fun questionsFor(subject: Subject, ageGroup: AgeGroup): List<QuizQuestion> {
        val exact = quizBank.filter { it.subject == subject && it.ageGroup == ageGroup }
        val extra = quizBank.filter { it.subject == subject && it.ageGroup != ageGroup }
        return (exact + extra).shuffled().take(5)
    }
}
