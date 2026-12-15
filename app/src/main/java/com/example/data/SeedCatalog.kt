package com.example.data

import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz

object SeedCatalog {

    data class CuratedBundle(
        val quiz: Quiz,
        val questions: List<Question>
    )

    private fun q(
        quizId: String,
        idx: Int,
        prompt: String,
        type: QuestionType,
        options: List<String>,
        correct: List<Int>,
        explanation: String,
        marks: Long = 10L
    ) = Question(
        id = "${quizId}_q$idx",
        quizId = quizId,
        creatorId = "quizmaster_system",
        published = true,
        prompt = prompt,
        type = type.name,
        options = options,
        correctIndices = correct.map { it.toLong() },
        explanation = explanation,
        marks = marks,
        orderIndex = idx.toLong()
    )

    val curatedBundles: List<CuratedBundle> by lazy {
        listOf(
            // 1. General Knowledge (Daily Challenge + Featured)
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_gk_world",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Global Mastery Challenge",
                    description = "Test your command of world landmarks, discoveries, and cultural milestones.",
                    category = "General Knowledge",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = true,
                    dailyChallenge = true,
                    aiGenerated = false,
                    playCount = 1280,
                    ratingAvg = 4.9,
                    ratingCount = 310,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_gk_world", 0,
                        "Which metal remains liquid at standard room temperature (around 25°C)?",
                        QuestionType.MCQ,
                        listOf("Gallium", "Mercury", "Bismuth", "Tungsten"),
                        listOf(1),
                        "Mercury has a melting point of -38.83°C, making it the only elemental metal liquid at room temperature."
                    ),
                    q(
                        "curated_gk_world", 1,
                        "The Sahara Desert is the largest hot desert on Earth.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Covering roughly 9.2 million square kilometers across North Africa, the Sahara is the largest hot desert."
                    ),
                    q(
                        "curated_gk_world", 2,
                        "Select ALL languages that are official working languages of the United Nations:",
                        QuestionType.MULTI_SELECT,
                        listOf("Arabic", "Portuguese", "French", "Mandarin Chinese"),
                        listOf(0, 2, 3),
                        "The six official UN languages are Arabic, Chinese, English, French, Russian, and Spanish."
                    ),
                    q(
                        "curated_gk_world", 3,
                        "Who painted 'The Starry Night' in 1889?",
                        QuestionType.MCQ,
                        listOf("Claude Monet", "Pablo Picasso", "Vincent van Gogh", "Salvador Dalí"),
                        listOf(2),
                        "Vincent van Gogh painted 'The Starry Night' in June 1889 while staying at Saint-Rémy-de-Provence."
                    ),
                    q(
                        "curated_gk_world", 4,
                        "Which instrument measures atmospheric pressure?",
                        QuestionType.MCQ,
                        listOf("Anemometer", "Hygrometer", "Barometer", "Thermistor"),
                        listOf(2),
                        "A barometer measures atmospheric pressure, while an anemometer measures wind speed and a hygrometer measures humidity."
                    )
                )
            ),

            // 2. Science (Featured)
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_science_essentials",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Frontiers of Modern Science",
                    description = "Explore astronomy, earth science, and foundational scientific breakthroughs.",
                    category = "Science",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = true,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 960,
                    ratingAvg = 4.8,
                    ratingCount = 215,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_science_essentials", 0,
                        "Approximately how long does light from the Sun take to reach Earth?",
                        QuestionType.MCQ,
                        listOf("8 seconds", "8 minutes 20 seconds", "42 minutes", "2.5 hours"),
                        listOf(1),
                        "Light travels at ~299,792 km/s across 1 AU (~149.6 million km), taking about 499 seconds (8 minutes 20 seconds)."
                    ),
                    q(
                        "curated_science_essentials", 1,
                        "Sound waves can travel smoothly through the vacuum of outer space.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(1),
                        "Sound is a mechanical wave requiring a medium (solid, liquid, or gas) to propagate; it cannot travel through a vacuum."
                    ),
                    q(
                        "curated_science_essentials", 2,
                        "Which gas makes up roughly 78% of Earth's atmosphere?",
                        QuestionType.MCQ,
                        listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Argon"),
                        listOf(2),
                        "Dry air is ~78.08% nitrogen (N2), ~20.95% oxygen (O2), and ~0.93% argon."
                    ),
                    q(
                        "curated_science_essentials", 3,
                        "Select ALL planets in our solar system classified as gas or ice giants:",
                        QuestionType.MULTI_SELECT,
                        listOf("Mars", "Jupiter", "Neptune", "Venus"),
                        listOf(1, 2),
                        "Jupiter and Saturn are gas giants; Uranus and Neptune are ice giants. Mars and Venus are terrestrial planets."
                    ),
                    q(
                        "curated_science_essentials", 4,
                        "What phenomenon causes the sky to appear blue during a clear day?",
                        QuestionType.MCQ,
                        listOf("Doppler Shift", "Rayleigh Scattering", "Total Internal Reflection", "Photoelectric Effect"),
                        listOf(1),
                        "Rayleigh scattering scatters shorter blue wavelengths of sunlight much more strongly than longer red wavelengths."
                    )
                )
            ),

            // 3. Mathematics
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_math_olympiad",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Applied Algebra & Number Puzzles",
                    description = "Sharpen quantitative reasoning with primes, sequences, geometry, and probability.",
                    category = "Mathematics",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 6,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 810,
                    ratingAvg = 4.7,
                    ratingCount = 175,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_math_olympiad", 0,
                        "What is the only even prime number?",
                        QuestionType.MCQ,
                        listOf("0", "2", "4", "6"),
                        listOf(1),
                        "2 is divisible only by 1 and itself; every larger even number is divisible by 2."
                    ),
                    q(
                        "curated_math_olympiad", 1,
                        "If two fair six-sided dice are rolled, what is the probability that their sum equals 7?",
                        QuestionType.MCQ,
                        listOf("1/12", "1/6", "1/9", "5/36"),
                        listOf(1),
                        "There are 6 favorable outcomes ((1,6),(2,5),(3,4),(4,3),(5,2),(6,1)) out of 36 total outcomes = 6/36 = 1/6."
                    ),
                    q(
                        "curated_math_olympiad", 2,
                        "The sum of interior angles of any Euclidean triangle is always 180 degrees.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "In flat Euclidean geometry, the three interior angles of every triangle sum to exactly 180° (π radians)."
                    ),
                    q(
                        "curated_math_olympiad", 3,
                        "What is the derivative of f(x) = 3x^4 - 5x + 9 with respect to x?",
                        QuestionType.MCQ,
                        listOf("12x^3 - 5", "12x^4 - 5", "3x^3 - 5", "12x^3 + 9"),
                        listOf(0),
                        "Applying the power rule gives d/dx(3x^4) = 12x^3, d/dx(-5x) = -5, and d/dx(9) = 0."
                    ),
                    q(
                        "curated_math_olympiad", 4,
                        "Select ALL numbers that belong to the Fibonacci sequence:",
                        QuestionType.MULTI_SELECT,
                        listOf("13", "21", "33", "55"),
                        listOf(0, 1, 3),
                        "The Fibonacci sequence runs 1, 1, 2, 3, 5, 8, 13, 21, 34, 55... (33 is not in the sequence)."
                    )
                )
            ),

            // 4. Physics
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_physics_laws",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Classical & Quantum Mechanics",
                    description = "Master Newton's laws, energy conservation, optics, and modern physics.",
                    category = "Physics",
                    difficulty = Difficulty.HARD.name,
                    durationMinutes = 7,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = true,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 720,
                    ratingAvg = 4.9,
                    ratingCount = 190,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_physics_laws", 0,
                        "Which SI unit measures electrical capacitance?",
                        QuestionType.MCQ,
                        listOf("Henry", "Farad", "Tesla", "Weber"),
                        listOf(1),
                        "Capacitance is measured in Farads (F), named after Michael Faraday."
                    ),
                    q(
                        "curated_physics_laws", 1,
                        "According to special relativity, no object with non-zero rest mass can reach the speed of light in vacuum.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "As velocity approaches c, relativistic energy approaches infinity for any massive particle."
                    ),
                    q(
                        "curated_physics_laws", 2,
                        "If a net force of 24 N accelerates an object at 3 m/s², what is its mass?",
                        QuestionType.MCQ,
                        listOf("6 kg", "8 kg", "21 kg", "72 kg"),
                        listOf(1),
                        "By Newton's second law F = m·a, m = F / a = 24 N / 3 m/s² = 8 kg."
                    ),
                    q(
                        "curated_physics_laws", 3,
                        "Select ALL quantities that are vector quantities (possessing both magnitude and direction):",
                        QuestionType.MULTI_SELECT,
                        listOf("Momentum", "Kinetic Energy", "Electric Field", "Temperature"),
                        listOf(0, 2),
                        "Momentum and Electric Field have direction and magnitude; Kinetic Energy and Temperature are scalars."
                    ),
                    q(
                        "curated_physics_laws", 4,
                        "Which law states that the entropy of an isolated system never decreases over time?",
                        QuestionType.MCQ,
                        listOf("Zeroth Law", "First Law of Thermodynamics", "Second Law of Thermodynamics", "Ohm's Law"),
                        listOf(2),
                        "The Second Law of Thermodynamics governs irreversibility and entropy increase in isolated systems."
                    )
                )
            ),

            // 5. Chemistry
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_chemistry_atoms",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Periodic Table & Molecular Bonds",
                    description = "Decode atomic structure, pH scales, stoichiometry, and chemical bonding.",
                    category = "Chemistry",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 640,
                    ratingAvg = 4.6,
                    ratingCount = 130,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_chemistry_atoms", 0,
                        "What is the chemical symbol for Gold?",
                        QuestionType.MCQ,
                        listOf("Ag", "Gd", "Au", "Go"),
                        listOf(2),
                        "Au comes from the Latin word for gold, 'aurum'."
                    ),
                    q(
                        "curated_chemistry_atoms", 1,
                        "A solution with a pH of 3 is acidic.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "On the 0–14 pH scale at 25°C, values below 7 are acidic, 7 is neutral, and above 7 are basic."
                    ),
                    q(
                        "curated_chemistry_atoms", 2,
                        "Which type of chemical bond involves the sharing of electron pairs between atoms?",
                        QuestionType.MCQ,
                        listOf("Ionic bond", "Covalent bond", "Metallic bond", "Van der Waals force"),
                        listOf(1),
                        "Covalent bonding occurs when atoms share one or more pairs of valence electrons."
                    ),
                    q(
                        "curated_chemistry_atoms", 3,
                        "Select ALL noble gases in Group 18 of the periodic table:",
                        QuestionType.MULTI_SELECT,
                        listOf("Neon", "Chlorine", "Argon", "Xenon"),
                        listOf(0, 2, 3),
                        "Neon (Ne), Argon (Ar), and Xenon (Xe) are inert noble gases; Chlorine is a halogen."
                    ),
                    q(
                        "curated_chemistry_atoms", 4,
                        "Avogadro's constant (approximately 6.022 × 10²³) defines the number of particles in one:",
                        QuestionType.MCQ,
                        listOf("Kilogram", "Liter", "Mole", "Kelvin"),
                        listOf(2),
                        "One mole contains exactly 6.02214076 × 10²³ elementary entities."
                    )
                )
            ),

            // 6. Biology
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_biology_life",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Genetics & Cellular Biology",
                    description = "Explore DNA replication, organelles, photosynthesis, and human physiology.",
                    category = "Biology",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 740,
                    ratingAvg = 4.8,
                    ratingCount = 165,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_biology_life", 0,
                        "Which organelle is primarily responsible for synthesizing ATP via cellular respiration?",
                        QuestionType.MCQ,
                        listOf("Golgi apparatus", "Mitochondrion", "Lysosome", "Ribosome"),
                        listOf(1),
                        "Mitochondria generate most of the cell's supply of adenosine triphosphate (ATP)."
                    ),
                    q(
                        "curated_biology_life", 1,
                        "In DNA, Adenine (A) always pairs with Thymine (T).",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Watson-Crick base pairing pairs Adenine with Thymine (via 2 hydrogen bonds) and Cytosine with Guanine."
                    ),
                    q(
                        "curated_biology_life", 2,
                        "What pigment absorbs light energy inside plant chloroplasts during photosynthesis?",
                        QuestionType.MCQ,
                        listOf("Hemoglobin", "Chlorophyll", "Melanin", "Keratin"),
                        listOf(1),
                        "Chlorophyll absorbs red and blue light and reflects green, driving the light-dependent reactions."
                    ),
                    q(
                        "curated_biology_life", 3,
                        "Select ALL nitrogenous bases found in RNA:",
                        QuestionType.MULTI_SELECT,
                        listOf("Uracil", "Thymine", "Cytosine", "Guanine"),
                        listOf(0, 2, 3),
                        "RNA uses Uracil (U) instead of Thymine (T), alongside Adenine, Cytosine, and Guanine."
                    ),
                    q(
                        "curated_biology_life", 4,
                        "How many chromosomes are present in a typical human somatic (diploid) cell?",
                        QuestionType.MCQ,
                        listOf("23", "44", "46", "48"),
                        listOf(2),
                        "Human somatic cells are diploid (2n = 46), consisting of 23 homologous pairs."
                    )
                )
            ),

            // 7. Computer Science
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_cs_algorithms",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Algorithms & Systems Architecture",
                    description = "Big-O complexity, trees, OS scheduling, TCP/IP networking, and databases.",
                    category = "Computer Science",
                    difficulty = Difficulty.HARD.name,
                    durationMinutes = 6,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = true,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 1120,
                    ratingAvg = 4.9,
                    ratingCount = 260,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_cs_algorithms", 0,
                        "What is the worst-case time complexity of Binary Search on a sorted array of n elements?",
                        QuestionType.MCQ,
                        listOf("O(1)", "O(log n)", "O(n)", "O(n log n)"),
                        listOf(1),
                        "Binary search halves the remaining search space at every step, yielding O(log n) worst-case time."
                    ),
                    q(
                        "curated_cs_algorithms", 1,
                        "A Stack data structure operates on a First-In, First-Out (FIFO) principle.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(1),
                        "A Stack uses Last-In, First-Out (LIFO); a Queue uses First-In, First-Out (FIFO)."
                    ),
                    q(
                        "curated_cs_algorithms", 2,
                        "Which traversal of a Binary Search Tree yields its keys in ascending sorted order?",
                        QuestionType.MCQ,
                        listOf("Pre-order", "In-order", "Post-order", "Level-order"),
                        listOf(1),
                        "In-order traversal visits Left subtree -> Root -> Right subtree, producing sorted keys in a BST."
                    ),
                    q(
                        "curated_cs_algorithms", 3,
                        "Select ALL properties represented by the database ACID acronym:",
                        QuestionType.MULTI_SELECT,
                        listOf("Atomicity", "Concurrency", "Isolation", "Durability"),
                        listOf(0, 2, 3),
                        "ACID stands for Atomicity, Consistency, Isolation, and Durability."
                    ),
                    q(
                        "curated_cs_algorithms", 4,
                        "Which transport-layer protocol guarantees ordered, reliable byte-stream delivery?",
                        QuestionType.MCQ,
                        listOf("UDP", "ICMP", "TCP", "ARP"),
                        listOf(2),
                        "TCP provides connection-oriented reliability, sequence ordering, and congestion control."
                    )
                )
            ),

            // 8. English Grammar
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_english_grammar",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Precision English & Rhetoric",
                    description = "Master tricky clauses, modifiers, punctuation, and academic vocabulary.",
                    category = "English Grammar",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 4,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 590,
                    ratingAvg = 4.6,
                    ratingCount = 112,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_english_grammar", 0,
                        "Choose the grammatically correct sentence:",
                        QuestionType.MCQ,
                        listOf(
                            "Neither the teacher nor the students was ready.",
                            "Neither the teacher nor the students were ready.",
                            "Neither the teacher or the students were ready.",
                            "Neither the teacher nor the students is ready."
                        ),
                        listOf(1),
                        "With 'neither...nor', the verb agrees with the closer subject ('students' -> plural 'were')."
                    ),
                    q(
                        "curated_english_grammar", 1,
                        "The word 'its' (without an apostrophe) is a contraction meaning 'it is'.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(1),
                        "'It's' (with an apostrophe) means 'it is' or 'it has'; 'its' is the possessive determiner."
                    ),
                    q(
                        "curated_english_grammar", 2,
                        "What part of speech describes a verb, adjective, or another adverb?",
                        QuestionType.MCQ,
                        listOf("Conjunction", "Preposition", "Adverb", "Interjection"),
                        listOf(2),
                        "Adverbs modify verbs, adjectives, other adverbs, or entire clauses."
                    ),
                    q(
                        "curated_english_grammar", 3,
                        "Select ALL sentences that correctly use a semicolon:",
                        QuestionType.MULTI_SELECT,
                        listOf(
                            "I finished my essay; now I can revise it.",
                            "We visited Paris, France; Rome, Italy; and Madrid, Spain.",
                            "Because it rained; we stayed indoors."
                        ),
                        listOf(0, 1),
                        "Semicolons join two independent clauses or separate complex list items; never join a dependent clause to an independent one with a semicolon."
                    ),
                    q(
                        "curated_english_grammar", 4,
                        "Which word is closest in meaning to 'ephemeral'?",
                        QuestionType.MCQ,
                        listOf("Eternal", "Short-lived", "Hazardous", "Obsolete"),
                        listOf(1),
                        "'Ephemeral' means lasting for a very short time."
                    )
                )
            ),

            // 9. History
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_history_civilizations",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Turning Points in World History",
                    description = "From ancient Mesopotamia and the Golden Age to the Space Race.",
                    category = "History",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 670,
                    ratingAvg = 4.7,
                    ratingCount = 148,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_history_civilizations", 0,
                        "In which year did the Apollo 11 mission first land humans on the Moon?",
                        QuestionType.MCQ,
                        listOf("1965", "1969", "1971", "1973"),
                        listOf(1),
                        "Neil Armstrong and Buzz Aldrin landed on the Moon on July 20, 1969."
                    ),
                    q(
                        "curated_history_civilizations", 1,
                        "The House of Wisdom (Bayt al-Hikma) was a major scholarly center in medieval Baghdad.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Founded during the Abbasid Caliphate in Baghdad, Bayt al-Hikma drove major advances in math, optics, and medicine."
                    ),
                    q(
                        "curated_history_civilizations", 2,
                        "Who invented the movable-type printing press in Europe around 1440?",
                        QuestionType.MCQ,
                        listOf("Johannes Gutenberg", "Galileo Galilei", "Leonardo da Vinci", "Isaac Newton"),
                        listOf(0),
                        "Johannes Gutenberg introduced mechanical movable-type printing to Europe in Mainz."
                    ),
                    q(
                        "curated_history_civilizations", 3,
                        "Which ancient civilization built Machu Picchu in the Andes Mountains?",
                        QuestionType.MCQ,
                        listOf("Maya", "Aztec", "Inca", "Olmec"),
                        listOf(2),
                        "Machu Picchu was built in the 15th century by the Inca Empire in modern-day Peru."
                    ),
                    q(
                        "curated_history_civilizations", 4,
                        "The Magna Carta was sealed in 1215 in England.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "King John of England sealed the Magna Carta at Runnymede in June 1215."
                    )
                )
            ),

            // 10. Geography
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_geography_atlas",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "World Atlas & Earth Landforms",
                    description = "Test your knowledge of capitals, rivers, mountain ranges, and tectonic plates.",
                    category = "Geography",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 530,
                    ratingAvg = 4.6,
                    ratingCount = 98,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_geography_atlas", 0,
                        "What is the capital city of Australia?",
                        QuestionType.MCQ,
                        listOf("Sydney", "Melbourne", "Canberra", "Perth"),
                        listOf(2),
                        "Canberra was chosen as Australia's capital in 1908 as a compromise between Sydney and Melbourne."
                    ),
                    q(
                        "curated_geography_atlas", 1,
                        "Mount Kilimanjaro is located in Tanzania.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Mount Kilimanjaro, Africa's highest peak at 5,895 m, sits in northeastern Tanzania."
                    ),
                    q(
                        "curated_geography_atlas", 2,
                        "Which strait separates Spain from Morocco?",
                        QuestionType.MCQ,
                        listOf("Strait of Hormuz", "Bosphorus Strait", "Strait of Gibraltar", "Bering Strait"),
                        listOf(2),
                        "The Strait of Gibraltar connects the Atlantic Ocean to the Mediterranean Sea between Spain and Morocco."
                    ),
                    q(
                        "curated_geography_atlas", 3,
                        "Select ALL countries located in South America:",
                        QuestionType.MULTI_SELECT,
                        listOf("Uruguay", "Panama", "Ecuador", "Bolivia"),
                        listOf(0, 2, 3),
                        "Uruguay, Ecuador, and Bolivia are in South America; Panama is in Central America."
                    ),
                    q(
                        "curated_geography_atlas", 4,
                        "Which is the deepest known point in Earth's oceans?",
                        QuestionType.MCQ,
                        listOf("Puerto Rico Trench", "Java Trench", "Challenger Deep (Mariana Trench)", "Tonga Trench"),
                        listOf(2),
                        "Challenger Deep in the Mariana Trench reaches nearly 10,935 meters below sea level."
                    )
                )
            ),

            // 11. Islamic Studies
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_islamic_studies",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Pillars, Seerah & Islamic Heritage",
                    description = "Foundational knowledge of the Five Pillars, Quranic history, and classic scholars.",
                    category = "Islamic Studies",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 890,
                    ratingAvg = 4.9,
                    ratingCount = 210,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_islamic_studies", 0,
                        "How many chapters (Surahs) are in the Noble Quran?",
                        QuestionType.MCQ,
                        listOf("110", "114", "120", "99"),
                        listOf(1),
                        "The Quran contains 114 Surahs, beginning with Al-Fatihah and concluding with An-Nas."
                    ),
                    q(
                        "curated_islamic_studies", 1,
                        "The Islamic Hijri calendar is a lunar calendar consisting of 12 months.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "The Hijri calendar is based on lunar cycles with 12 months totaling 354 or 355 days."
                    ),
                    q(
                        "curated_islamic_studies", 2,
                        "Which famous 10th-century Muslim polymath wrote 'The Book of Optics' (Kitab al-Manazir)?",
                        QuestionType.MCQ,
                        listOf("Ibn Sina", "Al-Khwarizmi", "Ibn al-Haytham", "Al-Biruni"),
                        listOf(2),
                        "Ibn al-Haytham (Alhazen) pioneered experimental optics and the modern scientific method in Kitab al-Manazir."
                    ),
                    q(
                        "curated_islamic_studies", 3,
                        "Select ALL items that are among the Five Pillars of Islam:",
                        QuestionType.MULTI_SELECT,
                        listOf("Shahadah (Faith)", "Salah (Prayer)", "Zakah (Charity)", "Hijrah"),
                        listOf(0, 1, 2),
                        "The Five Pillars are Shahadah, Salah, Zakah, Sawm (fasting in Ramadan), and Hajj."
                    ),
                    q(
                        "curated_islamic_studies", 4,
                        "In which city was Prophet Muhammad (peace be upon him) born?",
                        QuestionType.MCQ,
                        listOf("Madinah", "Makkah", "Jerusalem", "Taif"),
                        listOf(1),
                        "He was born in Makkah in the Year of the Elephant (c. 570 CE)."
                    )
                )
            ),

            // 12. Technology
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_tech_cloud_ai",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Cloud, AI & Cybersecurity Essentials",
                    description = "Modern software infrastructure, encryption, neural networks, and mobile tech.",
                    category = "Technology",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 920,
                    ratingAvg = 4.8,
                    ratingCount = 195,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_tech_cloud_ai", 0,
                        "What does TLS stand for in web and mobile security?",
                        QuestionType.MCQ,
                        listOf("Total Link Security", "Transport Layer Security", "Token Login Standard", "Trusted Local Storage"),
                        listOf(1),
                        "TLS (Transport Layer Security) encrypts data transmitted over networks such as HTTPS."
                    ),
                    q(
                        "curated_tech_cloud_ai", 1,
                        "Transformer neural networks rely heavily on self-attention mechanisms.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Introduced in 'Attention Is All You Need' (2017), self-attention lets transformers weigh relationships across sequences in parallel."
                    ),
                    q(
                        "curated_tech_cloud_ai", 2,
                        "Which architecture pattern is commonly used in Android Jetpack Compose apps for state separation?",
                        QuestionType.MCQ,
                        listOf("MVVM with Unidirectional Data Flow", "Direct SQL inside Views", "Singleton Global Mutable Strings", "Reflection-only Layouts"),
                        listOf(0),
                        "MVVM with StateFlow and Unidirectional Data Flow (UDF) keeps UI declarative and testable."
                    ),
                    q(
                        "curated_tech_cloud_ai", 3,
                        "Select ALL valid cloud service models:",
                        QuestionType.MULTI_SELECT,
                        listOf("IaaS", "PaaS", "SaaS", "BaaS-BIOS"),
                        listOf(0, 1, 2),
                        "Infrastructure (IaaS), Platform (PaaS), and Software as a Service (SaaS) are standard cloud models."
                    ),
                    q(
                        "curated_tech_cloud_ai", 4,
                        "Which HTTP status code indicates 'Too Many Requests' (rate limiting)?",
                        QuestionType.MCQ,
                        listOf("401", "403", "429", "502"),
                        listOf(2),
                        "HTTP 429 indicates the client has exceeded the allowed request rate."
                    )
                )
            ),

            // 13. Sports
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_sports_champions",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Olympic & World Sports Trivia",
                    description = "Records, rules, iconic stadiums, and championship history across major sports.",
                    category = "Sports",
                    difficulty = Difficulty.EASY.name,
                    durationMinutes = 4,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 610,
                    ratingAvg = 4.7,
                    ratingCount = 132,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_sports_champions", 0,
                        "How many players per team are on the pitch at once in standard association football (soccer)?",
                        QuestionType.MCQ,
                        listOf("9", "10", "11", "12"),
                        listOf(2),
                        "Each team fields 11 players including the goalkeeper."
                    ),
                    q(
                        "curated_sports_champions", 1,
                        "A marathon race is exactly 42.195 kilometers long.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "The standard marathon distance was standardized at 42.195 km (26 miles 385 yards) in 1921."
                    ),
                    q(
                        "curated_sports_champions", 2,
                        "In tennis, what is the score called when both players reach 40–40?",
                        QuestionType.MCQ,
                        listOf("Tiebreak", "Deuce", "Advantage", "Let"),
                        listOf(1),
                        "A 40–40 tie is called Deuce; a player must win two consecutive points from Deuce to take the game."
                    ),
                    q(
                        "curated_sports_champions", 3,
                        "Which country won the first-ever FIFA World Cup in 1930?",
                        QuestionType.MCQ,
                        listOf("Brazil", "Italy", "Uruguay", "Argentina"),
                        listOf(2),
                        "Host nation Uruguay defeated Argentina 4–2 in the 1930 final."
                    ),
                    q(
                        "curated_sports_champions", 4,
                        "How many legal deliveries make up a standard over in cricket?",
                        QuestionType.MCQ,
                        listOf("4", "5", "6", "8"),
                        listOf(2),
                        "A standard cricket over consists of 6 legal balls bowled from one end."
                    )
                )
            ),

            // 14. Programming
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_programming_kotlin",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Kotlin, TypeScript & Clean Code",
                    description = "Coroutines, immutability, generics, design patterns, and modern language idioms.",
                    category = "Programming",
                    difficulty = Difficulty.HARD.name,
                    durationMinutes = 6,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = true,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 1040,
                    ratingAvg = 4.9,
                    ratingCount = 240,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_programming_kotlin", 0,
                        "In Kotlin, why must `CancellationException` be rethrown inside generic `catch (e: Exception)` blocks in coroutines?",
                        QuestionType.MCQ,
                        listOf(
                            "To trigger automatic garbage collection",
                            "To preserve structured concurrency cancellation propagation",
                            "Because Kotlin forbids catching Exception",
                            "To reset the Main thread Looper"
                        ),
                        listOf(1),
                        "Swallowing CancellationException breaks structured concurrency by preventing parent scopes from cancelling child coroutines cleanly."
                    ),
                    q(
                        "curated_programming_kotlin", 1,
                        "A `StateFlow` always has an initial value and replays the latest state to new collectors.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Unlike SharedFlow(replay = 0), StateFlow is a hot state-holder flow with a mandatory initial value and replay = 1."
                    ),
                    q(
                        "curated_programming_kotlin", 2,
                        "Which Kotlin keyword allows a function to accept a lambda without allocating a function object at runtime?",
                        QuestionType.MCQ,
                        listOf("infix", "operator", "inline", "tailrec"),
                        listOf(2),
                        "`inline` tells the compiler to copy the function body and lambda directly into the call site."
                    ),
                    q(
                        "curated_programming_kotlin", 3,
                        "Select ALL valid Kotlin visibility modifiers:",
                        QuestionType.MULTI_SELECT,
                        listOf("private", "protected", "internal", "package-private"),
                        listOf(0, 1, 2),
                        "Kotlin has public, private, protected, and internal (module-scoped). It does not have Java's package-private."
                    ),
                    q(
                        "curated_programming_kotlin", 4,
                        "In Jetpack Compose, what API remembers state across configuration changes (not just recompositions)?",
                        QuestionType.MCQ,
                        listOf("remember", "rememberSaveable", "derivedStateOf", "SideEffect"),
                        listOf(1),
                        "`rememberSaveable` persists state via SavedInstanceState across activity recreation and configuration changes."
                    )
                )
            ),

            // 15. Current Affairs
            CuratedBundle(
                quiz = Quiz(
                    id = "curated_current_affairs",
                    creatorId = "quizmaster_system",
                    creatorName = "QuizMaster Editorial",
                    title = "Global Affairs & Sustainability",
                    description = "International institutions, renewable energy, digital governance, and global trends.",
                    category = "Current Affairs",
                    difficulty = Difficulty.MEDIUM.name,
                    durationMinutes = 5,
                    totalMarks = 50,
                    questionCount = 5,
                    published = true,
                    featured = false,
                    dailyChallenge = false,
                    aiGenerated = false,
                    playCount = 710,
                    ratingAvg = 4.7,
                    ratingCount = 152,
                    builtIn = true
                ),
                questions = listOf(
                    q(
                        "curated_current_affairs", 0,
                        "Which city hosts the headquarters of the International Court of Justice (ICJ)?",
                        QuestionType.MCQ,
                        listOf("Geneva", "The Hague", "Vienna", "Brussels"),
                        listOf(1),
                        "The ICJ is seated at the Peace Palace in The Hague, Netherlands."
                    ),
                    q(
                        "curated_current_affairs", 1,
                        "The Paris Agreement aims to limit global warming well below 2°C above pre-industrial levels.",
                        QuestionType.TRUE_FALSE,
                        listOf("True", "False"),
                        listOf(0),
                        "Adopted in 2015, the Paris Agreement targets well below 2°C while pursuing efforts to limit warming to 1.5°C."
                    ),
                    q(
                        "curated_current_affairs", 2,
                        "Which organization publishes the annual Human Development Index (HDI)?",
                        QuestionType.MCQ,
                        listOf("IMF", "UNDP", "WTO", "UNESCO"),
                        listOf(1),
                        "The United Nations Development Programme (UNDP) compiles the annual Human Development Report and HDI."
                    ),
                    q(
                        "curated_current_affairs", 3,
                        "Select ALL renewable energy sources:",
                        QuestionType.MULTI_SELECT,
                        listOf("Solar Photovoltaic", "Geothermal", "Offshore Wind", "Anthracite Coal"),
                        listOf(0, 1, 2),
                        "Solar, geothermal, and wind are naturally replenished renewables; coal is a fossil fuel."
                    ),
                    q(
                        "curated_current_affairs", 4,
                        "What does ESG stand for in modern corporate and policy reporting?",
                        QuestionType.MCQ,
                        listOf(
                            "Economic Growth Standard",
                            "Environmental, Social, and Governance",
                            "Energy Supply Grid",
                            "European Security Group"
                        ),
                        listOf(1),
                        "ESG evaluates sustainability and ethical impact across Environmental, Social, and Governance pillars."
                    )
                )
            )
        )
    }

    val curatedQuizzes: List<Quiz> by lazy { curatedBundles.map { it.quiz } }

    fun questionsFor(quizId: String): List<Question>? =
        curatedBundles.firstOrNull { it.quiz.id == quizId }?.questions
}
