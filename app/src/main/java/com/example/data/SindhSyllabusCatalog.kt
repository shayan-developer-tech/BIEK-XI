package com.example.data

import com.example.model.ExamGroup
import com.example.model.PaperSectionDetail
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter

object SindhSyllabusCatalog {

    val subjects: List<SubjectInfo> = listOf(
        // --- Core Science ---
        SubjectInfo(
            id = "physics",
            name = "Physics",
            shortName = "PHY",
            totalMarks = 85,
            practicalMarks = 15,
            durationMinutes = 180,
            mcqCount = 17,
            passingPercent = 33,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "Concept checks, SI units, dimensions, and fast formula numericals from all 14 STBB chapters."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 questions (4 marks each)", "Concise reasons, mini-derivations, definitions, and numerical problems with SI units."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 questions (16 marks each)", "Full derivations, labeled vector/ray diagrams, and multi-step numericals (a/b parts)."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Journal, apparatus setup, observation table, graph calculation, and oral viva.")
            ),
            examTip = "Always write Data → Formula → Substitution → Answer with boxed SI units in numericals for full marks.",
            groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.PRE_MEDICAL, ExamGroup.COMPUTER_SCIENCE)
        ),
        SubjectInfo(
            id = "chemistry",
            name = "Chemistry",
            shortName = "CHM",
            totalMarks = 85,
            practicalMarks = 15,
            durationMinutes = 180,
            mcqCount = 17,
            passingPercent = 33,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "Stoichiometry, quantum numbers, trends, equilibrium constants, and redox rules."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 questions (4 marks each)", "Balanced equations, VSEPR geometries, pH/Kc numericals, and conceptual differences."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 questions (16 marks each)", "Bohr radius derivation, Hess's law/Born-Haber cycle, VBT/MOT, and gas laws."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Titration, crystallization/melting point, salt tests, and viva.")
            ),
            examTip = "Include physical state symbols (s), (l), (g), (aq) and ΔH signs in every thermochemical equation.",
            groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.PRE_MEDICAL)
        ),
        SubjectInfo(
            id = "mathematics",
            name = "Mathematics",
            shortName = "MTH",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Quick formulas, determinants, De Moivre's theorem, trigonometric identities, and probability."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 10 of 15 questions (4 marks each)", "Matrix inverses, vectors, AP/GP/HP, nPr/nCr, linear programming inequalities, and proofs."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 5 of 8 questions (8 marks each)", "Cramer's rule, PMI, Binomial theorem, trig equations, law of sines/cosines & triangle radii.")
            ),
            examTip = "Show every intermediate identity step and highlight final values; avoid skipping sign checks in determinants.",
            groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.COMPUTER_SCIENCE)
        ),
        SubjectInfo(
            id = "biology",
            name = "Biology",
            shortName = "BIO",
            totalMarks = 85,
            practicalMarks = 15,
            durationMinutes = 180,
            mcqCount = 17,
            passingPercent = 33,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "Biomolecules, enzymes, cell organelles, phyla traits, hormones, and immunity."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 questions (4 marks each)", "Differences, definitions, biological significance, and neat mini-diagrams."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 questions (16 marks each)", "Comprehensive cycles (glycolysis/Krebs/Calvin), human heart, digestion, or plant physiology."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Slide preparation, microscopy, specimen identification, and journal.")
            ),
            examTip = "Draw clean, right-side labeled pencil diagrams even if only briefly implied — examiners award crisp marks for clarity.",
            groups = setOf(ExamGroup.PRE_MEDICAL)
        ),
        SubjectInfo(
            id = "computer_science",
            name = "Computer Science",
            shortName = "CSC",
            totalMarks = 75,
            practicalMarks = 25,
            durationMinutes = 180,
            mcqCount = 15,
            passingPercent = 33,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Hardware, OSI layers, buses, protocols, security, and OS basics."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 questions (5 marks each)", "Comparisons (RAM/ROM, LAN/WAN, GUI/CLI), block diagrams, and definitions."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 5 questions (10 marks each)", "CPU architecture, OSI 7-layer model, network topologies, and transmission media."),
                PaperSectionDetail("Practical / Viva", 25, 180, "Board practical exam", "Word processing, spreadsheets formulas/charts, OS tasks, and viva.")
            ),
            examTip = "Use clean block diagrams (CPU registers, bus architecture, star/ring topology) and comparison tables.",
            groups = setOf(ExamGroup.COMPUTER_SCIENCE)
        ),

        // --- Commerce Group ---
        SubjectInfo(
            id = "accounting",
            name = "Principles of Accounting",
            shortName = "ACC",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Problems (40) · Sec C: Long Problems (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Accounting equation, golden rules of debit/credit, journals, ledgers, and trial balance."),
                PaperSectionDetail("Section B — Short Problems", 40, 80, "Attempt any 4 of 6 questions (10 marks each)", "General journal entries, ledger T-accounts, bank reconciliation, and cash book."),
                PaperSectionDetail("Section C — Comprehensive Problems", 40, 70, "Attempt any 2 of 3 questions (20 marks each)", "Income statement, balance sheet, adjusting & closing entries, and worksheet.")
            ),
            examTip = "Draw straight ruled columns using a ruler and always include narrations under General Journal entries.",
            groups = setOf(ExamGroup.COMMERCE)
        ),
        SubjectInfo(
            id = "economics",
            name = "Principles of Economics",
            shortName = "ECO",
            totalMarks = 75,
            durationMinutes = 180,
            mcqCount = 15,
            passingPercent = 33,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Micro/Macro terms, utility, elasticity, market structures, and national income."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 questions (5 marks each)", "Laws with schedules, elasticity calculations, and economic distinctions."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 2 of 3 questions (15 marks each)", "Law of diminishing marginal utility, demand & supply equilibrium, monopoly vs perfect competition.")
            ),
            examTip = "Pair every economic law with a clean schedule table AND labeled curve diagram (axes + arrow shifts).",
            groups = setOf(ExamGroup.COMMERCE)
        ),
        SubjectInfo(
            id = "poc",
            name = "Principles of Commerce",
            shortName = "POC",
            totalMarks = 75,
            durationMinutes = 180,
            mcqCount = 15,
            passingPercent = 33,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Sole proprietorship, partnership, joint stock company, marketing, and business finance."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 questions (5 marks each)", "Characteristics, merits/demerits, business documents, and trade terms."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 2 of 3 questions (15 marks each)", "Formation of joint stock company, cooperative society, wholesaling/retailing, and banking.")
            ),
            examTip = "Use numbered headings (1. Definition, 2. Features, 3. Merits, 4. Demerits) for crisp board presentation.",
            groups = setOf(ExamGroup.COMMERCE)
        ),
        SubjectInfo(
            id = "business_math",
            name = "Business Mathematics",
            shortName = "BMT",
            totalMarks = 50,
            durationMinutes = 120,
            mcqCount = 10,
            passingPercent = 33,
            paperPattern = "Sec A: 10 MCQs (10) · Sec B: Short Problems (20) · Sec C: Long Problems (20)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 10, 15, "Attempt all 10 MCQs", "Binary conversions, ratio/proportion, simple interest, and matrices."),
                PaperSectionDetail("Section B — Short Problems", 20, 55, "Attempt any 4 of 6 questions (5 marks each)", "Percentages, discount, annuity, linear equations, and number systems."),
                PaperSectionDetail("Section C — Long Problems", 20, 45, "Attempt any 2 of 3 questions (10 marks each)", "Simultaneous equations, quadratic equations, compound interest, and matrix inversion.")
            ),
            examTip = "Verify binary ↔ decimal conversions twice and always box final rupee/percentage amounts.",
            groups = setOf(ExamGroup.COMMERCE)
        ),

        // --- Humanities Group ---
        SubjectInfo(
            id = "civics",
            name = "Civics",
            shortName = "CIV",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "State elements, sovereignty, rights, duties, government organs, and political concepts."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 questions (5 marks each)", "Definitions by thinkers, legislature/executive powers, and civic responsibilities."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 questions (20 marks each)", "Essays on democracy, sovereignty, rule of law, and Islamic vs Western state.")
            ),
            examTip = "Quote 1–2 standard political thinkers (Aristotle, Garner, Austin) inside Section C essays.",
            groups = setOf(ExamGroup.HUMANITIES)
        ),
        SubjectInfo(
            id = "sociology",
            name = "Sociology",
            shortName = "SOC",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Culture, norms, socialization, social institutions, groups, and stratification."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 questions (5 marks each)", "Folkways vs mores, primary vs secondary groups, and family functions."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 questions (20 marks each)", "Detailed notes on culture, social change, deviance, and Pakistani social institutions.")
            ),
            examTip = "Connect sociological concepts to real Karachi/Pakistani society examples to boost depth marks.",
            groups = setOf(ExamGroup.HUMANITIES)
        ),
        SubjectInfo(
            id = "education",
            name = "Education",
            shortName = "EDU",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Foundations of education, learning theories, curriculum, and guidance."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 questions (5 marks each)", "Aims, Islamic education principles, formal/informal modes, and child growth."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 questions (20 marks each)", "Role of teacher, educational psychology, curriculum steps, and society linkage.")
            ),
            examTip = "Highlight key scholars and organize points cleanly with bulleted sub-headings.",
            groups = setOf(ExamGroup.HUMANITIES)
        ),

        // --- Compulsory (All 5 Groups) ---
        SubjectInfo(
            id = "english",
            name = "English",
            shortName = "ENG",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs & Grammar (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Prose, poetry, play facts, synonyms/antonyms, and grammar error checks."),
                PaperSectionDetail("Section B — Short Qs & Grammar", 40, 75, "Prose/Poetry/Play Qs + Narration/Voice/Prepositions", "Answer concise textual Qs in 3–5 sentences plus direct/indirect and active/passive."),
                PaperSectionDetail("Section C — Composition", 40, 75, "Essay (15), Letter/App (10), Story/Precis/Report (15)", "Structured essays, formal letters, precis summary, and reading comprehension.")
            ),
            examTip = "Practice directly inside the English Writing tab! Examiners reward crisp grammar, clear paragraphing, and neat margins.",
            groups = ExamGroup.entries.toSet()
        ),
        SubjectInfo(
            id = "urdu",
            name = "Urdu",
            shortName = "URD",
            totalMarks = 100,
            durationMinutes = 180,
            mcqCount = 20,
            passingPercent = 33,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Tashreeh & Short Qs (40) · Sec C: Essays/Letters (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Authors, poets, grammar, idioms, and literary genres."),
                PaperSectionDetail("Section B — Tashreeh & Short Qs", 40, 80, "Reference-to-context + couplet tashreeh", "Include poet/author intro, context (sayaq-o-sabaq), and thematic explanation."),
                PaperSectionDetail("Section C — Composition & Summary", 40, 70, "Khulasa, Mazmoon, Darkhwast/Khat", "Long essay, lesson summary, and formal application/letter.")
            ),
            examTip = "Write poet/author names and titles neatly at the start of every Tashreeh and add relevant couplets inside essays.",
            groups = ExamGroup.entries.toSet()
        ),
        SubjectInfo(
            id = "islamiat",
            name = "Islamiat",
            shortName = "ISL",
            totalMarks = 50,
            durationMinutes = 120,
            mcqCount = 10,
            passingPercent = 33,
            paperPattern = "Sec A: 10 MCQs (10) · Sec B: Short Qs (20) · Sec C: Detailed Qs (20)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 10, 15, "Attempt all 10 MCQs", "Quranic verses, Ahadith, pillars, Seerat dates, and beliefs."),
                PaperSectionDetail("Section B — Short Answers", 20, 50, "Attempt any 4 of 6 questions (5 marks each)", "Translation + brief explanation of Ayah/Hadith and short ethical topics."),
                PaperSectionDetail("Section C — Detailed Answers", 20, 50, "Attempt any 2 of 3 questions (10 marks each)", "Tauheed, Risalat, Akhirat, Ibadaat, and human rights in Islam.")
            ),
            examTip = "Include accurate translations of key verses/Ahadith in quotation marks to elevate Section C marks.",
            groups = ExamGroup.entries.toSet()
        )
    )

    val chapters: List<SyllabusChapter> = listOf(
        // --- PHYSICS (14 STBB Class XI Jamshoro Edition) ---
        SyllabusChapter("phy_01", "physics", 1, "Measurements", "SI units, dimensions, homogeneity, significant figures, uncertainty", "Numerical Heavy"),
        SyllabusChapter("phy_02", "physics", 2, "Kinematics", "Vectors, dot & cross product, projectile motion, equations of motion", "High Yield"),
        SyllabusChapter("phy_03", "physics", 3, "Dynamics", "Newton's laws, momentum, elastic/inelastic collisions, friction", "Section C Core"),
        SyllabusChapter("phy_04", "physics", 4, "Rotational & Circular Motion", "Angular displacement, centripetal force, torque, moment of inertia", "High Yield"),
        SyllabusChapter("phy_05", "physics", 5, "Work, Energy & Power", "Work-energy theorem, conservative fields, absolute PE, escape velocity", "Section C Core"),
        SyllabusChapter("phy_06", "physics", 6, "Fluid Statics", "Pascal's law, Archimedes principle, upthrust, surface tension", "Standard"),
        SyllabusChapter("phy_07", "physics", 7, "Fluid Dynamics", "Equation of continuity, Bernoulli's equation, Stokes' law, terminal velocity", "High Yield"),
        SyllabusChapter("phy_08", "physics", 8, "Electric Fields", "Coulomb's law, electric intensity, Gauss's law, electric potential", "Numerical Heavy"),
        SyllabusChapter("phy_09", "physics", 9, "Capacitors", "Capacitance, parallel plate, series/parallel combinations, energy density", "Numerical Heavy"),
        SyllabusChapter("phy_10", "physics", 10, "D.C. Circuits", "Ohm's law, resistivity, Kirchhoff's laws, Wheatstone bridge, potentiometer", "Section C Core"),
        SyllabusChapter("phy_11", "physics", 11, "Oscillations", "SHM, simple pendulum, mass-spring system, resonance, damping", "High Yield"),
        SyllabusChapter("phy_12", "physics", 12, "Acoustics", "Speed of sound, Laplace correction, stationary waves, Doppler effect", "Section C Core"),
        SyllabusChapter("phy_13", "physics", 13, "Physical Optics", "Young's double slit, Newton's rings, diffraction grating, polarization", "High Yield"),
        SyllabusChapter("phy_14", "physics", 14, "Communication", "Modulation AM/FM, optical fiber, bandwidth, signal attenuation", "Standard"),

        // --- CHEMISTRY (12 STBB Class XI New Edition) ---
        SyllabusChapter("chm_01", "chemistry", 1, "Stoichiometry", "Mole, Avogadro's number, limiting reactant, percentage yield", "Numerical Heavy"),
        SyllabusChapter("chm_02", "chemistry", 2, "Atomic Structure", "Bohr's model, quantum numbers, Pauli/Hund/Aufbau, orbitals", "Section C Core"),
        SyllabusChapter("chm_03", "chemistry", 3, "Theories of Covalent Bonding and Shapes", "VSEPR, VBT, hybridization, MOT, dipole moment", "High Yield"),
        SyllabusChapter("chm_04", "chemistry", 4, "State of Matter I: Gases", "Boyle/Charles/Avogadro laws, ideal gas eq, Graham's law, Dalton's law", "Numerical Heavy"),
        SyllabusChapter("chm_05", "chemistry", 5, "State of Matter II: Liquids", "Hydrogen bonding, vapor pressure, boiling point, viscosity", "Standard"),
        SyllabusChapter("chm_06", "chemistry", 6, "State of Matter III: Solids", "Crystal lattice, unit cell, polymorphism, allotropy, lattice energy", "Standard"),
        SyllabusChapter("chm_07", "chemistry", 7, "Chemical Equilibrium", "Law of mass action, Kc/Kp, Le Chatelier's principle, Ksp", "High Yield"),
        SyllabusChapter("chm_08", "chemistry", 8, "Acids, Bases and Salts", "Arrhenius/Bronsted/Lewis, pH/pOH, buffer solutions, hydrolysis", "Numerical Heavy"),
        SyllabusChapter("chm_09", "chemistry", 9, "Chemical Kinetics", "Rate law, order of reaction, activation energy, Arrhenius equation", "High Yield"),
        SyllabusChapter("chm_10", "chemistry", 10, "Solutions and Colloids", "Molarity, molality, Raoult's law, colligative properties, colloids", "Numerical Heavy"),
        SyllabusChapter("chm_11", "chemistry", 11, "Thermochemistry", "First law, enthalpy, Hess's law, Born-Haber cycle", "Section C Core"),
        SyllabusChapter("chm_12", "chemistry", 12, "Electrochemistry", "Oxidation numbers, balancing redox, electrode potential, cells", "Section C Core"),

        // --- MATHEMATICS (12 STBB Class XI New Edition) ---
        SyllabusChapter("mth_01", "mathematics", 1, "Complex Numbers", "Argand diagram, modulus, De Moivre's roots, polar form", "High Yield"),
        SyllabusChapter("mth_02", "mathematics", 2, "Matrices and Determinants", "Properties of determinants, inverse, Cramer's rule, echelon form", "Section C Core"),
        SyllabusChapter("mth_03", "mathematics", 3, "Vectors", "Scalar/vector product, triple product, work & torque applications", "Numerical Heavy"),
        SyllabusChapter("mth_04", "mathematics", 4, "Sequences and Series", "AP, GP, HP, arithmetic/geometric/harmonic means", "High Yield"),
        SyllabusChapter("mth_05", "mathematics", 5, "Miscellaneous Series", "Sum of natural squares/cubes, method of differences", "Standard"),
        SyllabusChapter("mth_06", "mathematics", 6, "Permutation, Combination and Probability", "nPr, nCr, mutually exclusive events, conditional probability", "High Yield"),
        SyllabusChapter("mth_07", "mathematics", 7, "Mathematical Induction and Binomial Theorem", "PMI proofs, general term, middle term, binomial series", "Section C Core"),
        SyllabusChapter("mth_08", "mathematics", 8, "Functions and Graphs", "Domain, range, inverse, composite, quadratic graphs", "Standard"),
        SyllabusChapter("mth_09", "mathematics", 9, "Linear Programming", "Feasible region, corner points, optimization word problems", "High Yield"),
        SyllabusChapter("mth_10", "mathematics", 10, "Trigonometric Identities", "Allied angles, double/half/triple angle identities", "Section C Core"),
        SyllabusChapter("mth_11", "mathematics", 11, "Application of Trigonometry", "Law of sines/cosines, area of triangle, r, R, r1, r2, r3", "Section C Core"),
        SyllabusChapter("mth_12", "mathematics", 12, "Graphs of Trigonometric & Inverse Functions", "Domain/range, periods, general trigonometric equations", "High Yield"),

        // --- BIOLOGY (14 STBB Class XI) ---
        SyllabusChapter("bio_01", "biology", 1, "Biological Molecules", "Carbohydrates, lipids, proteins, nucleic acids, water properties", "High Yield"),
        SyllabusChapter("bio_02", "biology", 2, "Enzymes", "Lock & key, induced fit, inhibitors, factors affecting activity", "High Yield"),
        SyllabusChapter("bio_03", "biology", 3, "Cell Structure and Function", "Plasma membrane, organelles, mitochondria, nucleus, microscope", "Section C Core"),
        SyllabusChapter("bio_04", "biology", 4, "Bioenergetics", "Light & dark reactions, glycolysis, Krebs cycle, ETC", "Section C Core"),
        SyllabusChapter("bio_05", "biology", 5, "Acellular Life", "Viruses, bacteriophage life cycle, HIV, prions & viroids", "Standard"),
        SyllabusChapter("bio_06", "biology", 6, "Prokaryotes", "Bacterial structure, nutrition, reproduction, cyanobacteria", "Standard"),
        SyllabusChapter("bio_07", "biology", 7, "Protoctists and Fungi", "Amoeba, Plasmodium, fungi hyphae, economic importance", "Standard"),
        SyllabusChapter("bio_08", "biology", 8, "Diversity Among Plants", "Bryophytes, tracheophytes, alternation of generations, angiosperms", "High Yield"),
        SyllabusChapter("bio_09", "biology", 9, "Diversity Among Animals", "Invertebrate phyla, chordates, symmetry & coelom", "High Yield"),
        SyllabusChapter("bio_10", "biology", 10, "Forms and Functions in Plants", "Transpiration, translocation, plant hormones, photoperiodism", "Section C Core"),
        SyllabusChapter("bio_11", "biology", 11, "Holozoic Nutrition", "Human digestive system, enzymes, absorption, disorders", "High Yield"),
        SyllabusChapter("bio_12", "biology", 12, "Circulation", "Human heart, cardiac cycle, blood vessels, ECG, lymphatic system", "Section C Core"),
        SyllabusChapter("bio_13", "biology", 13, "Immunity", "First/second/third lines of defense, antibodies, vaccines", "High Yield"),
        SyllabusChapter("bio_14", "biology", 14, "Gaseous Exchange", "Alveoli, hemoglobin, oxygen transport, respiratory disorders", "Standard"),

        // --- COMPUTER SCIENCE (9 BIEK / STBB Class XI) ---
        SyllabusChapter("csc_01", "computer_science", 1, "Basics of Information Technology", "Hardware, software, input/output devices, memory hierarchy", "High Yield"),
        SyllabusChapter("csc_02", "computer_science", 2, "Information Networks", "LAN/MAN/WAN, topologies, OSI model, protocols", "Section C Core"),
        SyllabusChapter("csc_03", "computer_science", 3, "Data Communications", "Transmission modes, media, synchronous/async, modulation", "High Yield"),
        SyllabusChapter("csc_04", "computer_science", 4, "Applications and Uses of Computers", "E-commerce, CAD/CAM, CBT, AI & healthcare uses", "Standard"),
        SyllabusChapter("csc_05", "computer_science", 5, "Computer Architecture", "CPU, ALU/CU, registers, system buses, fetch-decode-execute", "Section C Core"),
        SyllabusChapter("csc_06", "computer_science", 6, "Security, Copyright and the Law", "Viruses, malware, encryption, backups, software piracy", "High Yield"),
        SyllabusChapter("csc_07", "computer_science", 7, "Operating System", "GUI vs CLI, process scheduling, memory & file management", "Standard"),
        SyllabusChapter("csc_08", "computer_science", 8, "Word Processing and Spreadsheets", "Formatting, formulas, charts, cell referencing", "Standard"),
        SyllabusChapter("csc_09", "computer_science", 9, "Internet and Email", "IP addressing, DNS, browsers, search engines, HTTP/HTTPS", "High Yield"),

        // --- ACCOUNTING (8 BIEK Class XI) ---
        SyllabusChapter("acc_01", "accounting", 1, "Introduction & Accounting Equation", "Assets, liabilities, owner's equity, basic concepts", "High Yield"),
        SyllabusChapter("acc_02", "accounting", 2, "General Journal", "Debit/credit rules, journal entries, narrations", "Section C Core"),
        SyllabusChapter("acc_03", "accounting", 3, "General Ledger & Trial Balance", "Posting T-accounts, balancing, error checking", "High Yield"),
        SyllabusChapter("acc_04", "accounting", 4, "Special Journals & Cash Book", "Single/double/triple column cash book, petty cash", "High Yield"),
        SyllabusChapter("acc_05", "accounting", 5, "Bank Reconciliation Statement", "Deposits in transit, unpresented checks, bank charges", "Section C Core"),
        SyllabusChapter("acc_06", "accounting", 6, "Adjusting & Closing Entries", "Prepaid/accrued expenses, depreciation, unearned income", "High Yield"),
        SyllabusChapter("acc_07", "accounting", 7, "Financial Statements", "Income statement, balance sheet, worksheet", "Section C Core"),
        SyllabusChapter("acc_08", "accounting", 8, "Depreciation & Bad Debts", "Straight line, diminishing balance, allowance for doubtful accounts", "Numerical Heavy"),

        // --- ECONOMICS (7 BIEK Class XI) ---
        SyllabusChapter("eco_01", "economics", 1, "Nature & Scope of Economics", "Robbins, Marshall, Adam Smith definitions, micro vs macro", "High Yield"),
        SyllabusChapter("eco_02", "economics", 2, "Consumer Behaviour & Utility", "Law of diminishing marginal utility, equi-marginal utility", "Section C Core"),
        SyllabusChapter("eco_03", "economics", 3, "Demand, Supply & Elasticity", "Laws, determinants, price elasticity, market equilibrium", "High Yield"),
        SyllabusChapter("eco_04", "economics", 4, "Production & Cost Curves", "Laws of returns, TFC/TVC/TC, AFC/AVC/ATC/MC curves", "Section C Core"),
        SyllabusChapter("eco_05", "economics", 5, "Market Structures", "Perfect competition, monopoly, firm equilibrium", "High Yield"),
        SyllabusChapter("eco_06", "economics", 6, "National Income", "GDP, GNP, NNP, NI, PI, DI, measurement methods", "High Yield"),
        SyllabusChapter("eco_07", "economics", 7, "Money, Banking & International Trade", "Functions of money, inflation, central bank, comparative cost", "Standard"),

        // --- PRINCIPLES OF COMMERCE (6 BIEK Class XI) ---
        SyllabusChapter("poc_01", "poc", 1, "Nature & Scope of Commerce", "Business, trade, industry, aids to trade", "Standard"),
        SyllabusChapter("poc_02", "poc", 2, "Sole Proprietorship & Partnership", "Features, merits, demerits, partnership deed", "High Yield"),
        SyllabusChapter("poc_03", "poc", 3, "Joint Stock Company", "Formation, memorandum, articles, prospectus, shares", "Section C Core"),
        SyllabusChapter("poc_04", "poc", 4, "Cooperative Societies & Trade", "Cooperative principles, home & foreign trade, retail/wholesale", "High Yield"),
        SyllabusChapter("poc_05", "poc", 5, "Marketing, Advertising & Sales", "Channels of distribution, advertising media, warehousing", "Standard"),
        SyllabusChapter("poc_06", "poc", 6, "Business Finance & Insurance", "Short/long-term finance, insurance principles, business letters", "High Yield"),

        // --- BUSINESS MATH (5 BIEK Class XI) ---
        SyllabusChapter("bmt_01", "business_math", 1, "Ratio, Proportion & Percentage", "Trade discount, profit/loss, commission", "High Yield"),
        SyllabusChapter("bmt_02", "business_math", 2, "Interest & Annuity", "Simple interest, compound interest, present value", "Section C Core"),
        SyllabusChapter("bmt_03", "business_math", 3, "Linear & Quadratic Equations", "Simultaneous equations, slope, break-even analysis", "High Yield"),
        SyllabusChapter("bmt_04", "business_math", 4, "Matrices & Determinants", "Addition, multiplication, inverse, Cramer's rule", "Section C Core"),
        SyllabusChapter("bmt_05", "business_math", 5, "Binary Number System", "Conversions, binary addition, subtraction, multiplication", "High Yield"),

        // --- CIVICS (5 BIEK Class XI) ---
        SyllabusChapter("civ_01", "civics", 1, "Nature & Scope of Civics", "Definition, utility, relation with social sciences", "Standard"),
        SyllabusChapter("civ_02", "civics", 2, "Individual, Family & Society", "Social institutions, citizenship, rights & duties", "High Yield"),
        SyllabusChapter("civ_03", "civics", 3, "The State & Sovereignty", "Elements of state, Islamic state, Austin's sovereignty", "Section C Core"),
        SyllabusChapter("civ_04", "civics", 4, "Organs of Government", "Legislature, executive, judiciary, separation of powers", "Section C Core"),
        SyllabusChapter("civ_05", "civics", 5, "Democracy & Law", "Types of law, rule of law, public opinion, political parties", "High Yield"),

        // --- SOCIOLOGY (5 BIEK Class XI) ---
        SyllabusChapter("soc_01", "sociology", 1, "Introduction to Sociology", "Origin, scope, relation to psychology & anthropology", "Standard"),
        SyllabusChapter("soc_02", "sociology", 2, "Culture & Social Norms", "Elements of culture, folkways, mores, laws, values", "High Yield"),
        SyllabusChapter("soc_03", "sociology", 3, "Socialization & Personality", "Agents of socialization, self-concept, statuses & roles", "High Yield"),
        SyllabusChapter("soc_04", "sociology", 4, "Social Groups & Institutions", "Primary/secondary groups, family, religion, education", "Section C Core"),
        SyllabusChapter("soc_05", "sociology", 5, "Social Change & Deviance", "Factors of social change, crime, social control", "Section C Core"),

        // --- EDUCATION (5 BIEK Class XI) ---
        SyllabusChapter("edu_01", "education", 1, "Concept & Aims of Education", "Meaning, types (formal/informal/non-formal), objectives", "High Yield"),
        SyllabusChapter("edu_02", "education", 2, "Foundations of Education", "Islamic, philosophical, psychological & social foundations", "Section C Core"),
        SyllabusChapter("edu_03", "education", 3, "Human Growth & Development", "Childhood/adolescence stages, individual differences", "High Yield"),
        SyllabusChapter("edu_04", "education", 4, "Learning & Motivation", "Laws of learning, readiness, trial & error, motivation", "Section C Core"),
        SyllabusChapter("edu_05", "education", 5, "Curriculum & Society", "Elements of curriculum, school-community partnership", "Standard"),

        // --- ENGLISH (26 Units — Full STBB Class XI New Textbook & BIEK Composition Syllabus) ---
        // Section A: Prose (10 Units)
        SyllabusChapter("eng_01", "english", 1, "Prose 1: Democratic Citizenship", "Quaid-e-Azam's vision, tolerance, rule of law, civic freedom, vocabulary", "High Yield"),
        SyllabusChapter("eng_02", "english", 2, "Prose 2: Preservation of Nature", "Environmental protection, ecosystems, human responsibility, comprehension", "Standard"),
        SyllabusChapter("eng_03", "english", 3, "Prose 3: Managing Change", "Adapting to transitions, resilience, growth mindset, short-answer Qs", "Standard"),
        SyllabusChapter("eng_04", "english", 4, "Prose 4: Technology Smart and Tech-Savvy", "Digital literacy, online safety, responsible tech use, central themes", "High Yield"),
        SyllabusChapter("eng_05", "english", 5, "Prose 5: Civic Sense and Civic Activities", "Public cleanliness, traffic discipline, community service, moral duties", "High Yield"),
        SyllabusChapter("eng_06", "english", 6, "Prose 6: Respecting Self and Others", "Self-esteem, empathy, interpersonal ethics, dialogue & character traits", "Standard"),
        SyllabusChapter("eng_07", "english", 7, "Prose 7: Self-Grooming", "Personal development, manners, time management, communication skills", "Standard"),
        SyllabusChapter("eng_08", "english", 8, "Prose 8: Places of Historical & Cultural Importance", "Heritage sites, Mohenjo-daro, cultural pride, descriptive questions", "High Yield"),
        SyllabusChapter("eng_09", "english", 9, "Prose 9: Choosing Career", "Aptitude, interests, career planning, guidance & decision-making", "High Yield"),
        SyllabusChapter("eng_10", "english", 10, "Prose 10: Practicing Positive Work Ethics", "Punctuality, integrity, teamwork, workplace accountability", "Standard"),
        // Section B: Poetry (7 Prescribed Poems)
        SyllabusChapter("eng_11", "english", 11, "Poem 1: The Character of a Happy Life", "Sir Henry Wotton — self-contentment, honesty, central idea, stanza Qs", "High Yield"),
        SyllabusChapter("eng_12", "english", 12, "Poem 2: Don't Quit", "Edgar Guest / Anonymous — perseverance, optimism, poetic devices", "High Yield"),
        SyllabusChapter("eng_13", "english", 13, "Poem 3: Ozymandias", "Percy Bysshe Shelley — irony, transience of power, sonnet imagery", "High Yield"),
        SyllabusChapter("eng_14", "english", 14, "Poem 4: Good Timber", "Douglas Malloch — metaphor of trees, strength through struggle", "High Yield"),
        SyllabusChapter("eng_15", "english", 15, "Poem 5: Lucy Gray", "William Wordsworth — ballad form, innocence, tragedy & nature", "Section C Core"),
        SyllabusChapter("eng_16", "english", 16, "Poem 6: The Abbot of Canterbury", "Traditional ballad — wit, shepherd's riddles, humor & summary", "High Yield"),
        SyllabusChapter("eng_17", "english", 17, "Poem 7: Surr Khahori", "Shah Abdul Latif Bhittai — spiritual quest, devotion, Sindh mystic poetry", "Section C Core"),
        // Section C: Play (1 Full Drama)
        SyllabusChapter("eng_18", "english", 18, "Play: A Visit to a Small Planet", "Gore Vidal — Act I–III plot, Kreton character sketch, satire & dialogues", "Section C Core"),
        // Grammar & Composition (8 Board Exam Units)
        SyllabusChapter("eng_19", "english", 19, "Grammar: Tenses, Articles & Prepositions", "Correct verb forms, modal verbs, prepositional phrases, MCQs", "High Yield"),
        SyllabusChapter("eng_20", "english", 20, "Grammar: Direct & Indirect Narration", "Statements, questions, commands, exclamations, tense backshift", "High Yield"),
        SyllabusChapter("eng_21", "english", 21, "Grammar: Active & Passive Voice", "Voice transformation rules across tenses & imperatives", "High Yield"),
        SyllabusChapter("eng_22", "english", 22, "Grammar: Punctuation, Synonyms & Idioms", "Pair of words, homophones, phrasal verbs, error correction", "Standard"),
        SyllabusChapter("eng_23", "english", 23, "Writing: Essay Writing (250–300 Words)", "Thesis, 3 body paragraphs, conclusion, social & educational topics", "Section C Core"),
        SyllabusChapter("eng_24", "english", 24, "Writing: Formal Letters & Applications", "Letter to editor, principal applications, CV/cover letter format", "Section C Core"),
        SyllabusChapter("eng_25", "english", 25, "Writing: Precis / Summary & Comprehension", "Unseen passage Qs, 1/3rd summary writing, apt title selection", "High Yield"),
        SyllabusChapter("eng_26", "english", 26, "Writing: Email, Report, Dialogue & Story", "Formal email layout, college event report, moral story completion", "High Yield"),

        // --- URDU (25 Units — Full STBB Gulzar-e-Urdu Class XI Syllabus) ---
        // Hissa-e-Nasr (10 Prose Units)
        SyllabusChapter("urd_01", "urdu", 1, "Nasr: Qaumi Ittehad (Sir Syed Ahmed Khan)", "Essay summary (khulasa), author intro, reference-to-context", "Section C Core"),
        SyllabusChapter("urd_02", "urdu", 2, "Nasr: Zuban-e-Goya (Altaf Hussain Hali)", "Literary prose, sayaq-o-sabaq, tashreeh & short Qs", "High Yield"),
        SyllabusChapter("urd_03", "urdu", 3, "Nasr: Faqa Mein Roza (Khawaja Hasan Nizami)", "1857 Delhi historical sketch, khulasa, emotional imagery", "High Yield"),
        SyllabusChapter("urd_04", "urdu", 4, "Nasr: Educational & Scientific Essays", "Dr. Abul Lais Siddiqui / Dr. Ilyas Ishqi — main ideas & MCQs", "Standard"),
        SyllabusChapter("urd_05", "urdu", 5, "Nasr: Afsana — Zewar ka Dubba (Premchand)", "Short story plot, character analysis, social theme & khulasa", "Section C Core"),
        SyllabusChapter("urd_06", "urdu", 6, "Nasr: Afsana — Baba Noor (Ahmed Nadeem Qasmi)", "Rural characterization, human compassion, khulasa & Qs", "High Yield"),
        SyllabusChapter("urd_07", "urdu", 7, "Nasr: Drama Excerpt (Agha Hashar / Imtiaz Ali Taj)", "Dialogue analysis, dramatic conflict, author style", "Standard"),
        SyllabusChapter("urd_08", "urdu", 8, "Nasr: Safarnama (Mustansar Hussain Tarar / Q.A. Abbasi)", "Travelogue descriptions, narrative style, vocabulary", "Standard"),
        SyllabusChapter("urd_09", "urdu", 9, "Nasr: Nasri Mizah — Majboriyan (Shafiq-ur-Rehman)", "Humorous essay, satire, wit, khulasa & tashreeh", "High Yield"),
        SyllabusChapter("urd_10", "urdu", 10, "Nasr: Maktubat (Mirza Ghalib & Allama Iqbal)", "Epistolary prose, letter style, historical context & idioms", "High Yield"),
        // Hissa-e-Nazm (7 Poetry Units)
        SyllabusChapter("urd_11", "urdu", 11, "Nazm: Hamd", "Praise of Almighty Allah, markazi khayal, band tashreeh", "High Yield"),
        SyllabusChapter("urd_12", "urdu", 12, "Nazm: Naat", "Praise of Prophet Muhammad (PBUH), devotion, poet intro", "High Yield"),
        SyllabusChapter("urd_13", "urdu", 13, "Nazm: Nazeer Akbarabadi (Aadmi Nama & Selections)", "Social realism, stanza tashreeh, moral message", "High Yield"),
        SyllabusChapter("urd_14", "urdu", 14, "Nazm: Altaf Hussain Hali & Allama Iqbal", "National & philosophical poems, markazi khayal, tashreeh", "Section C Core"),
        SyllabusChapter("urd_15", "urdu", 15, "Nazm: Mir Hasan & Mir Anees (Classical Verse)", "Masnavi/Marsiya excerpts, imagery, figures of speech", "Standard"),
        SyllabusChapter("urd_16", "urdu", 16, "Nazm: Rubaiyat, Qitaat & Humorous Verse (Anwar Masood)", "Quatrains, poetic wit, rhyme & social satire", "High Yield"),
        SyllabusChapter("urd_17", "urdu", 17, "Nazm: Azad Nazm (Parveen Shakir & Iftikhar Arif)", "Modern free verse themes, symbolism & explanation", "High Yield"),
        // Hissa-e-Ghazal (4 Ghazal Units)
        SyllabusChapter("urd_18", "urdu", 18, "Ghazal: Khawaja Mir Dard & Mir Taqi Mir", "Classical mystical couplets, qafia, radif, ashaar tashreeh", "High Yield"),
        SyllabusChapter("urd_19", "urdu", 19, "Ghazal: Khawaja Haider Ali Aatish & Mirza Ghalib", "Metaphors, philosophical depth, couplet explanation", "Section C Core"),
        SyllabusChapter("urd_20", "urdu", 20, "Ghazal: Daagh Dehlvi & Hasrat Mohani", "Idiomatic diction, lyricism, romantic & political shades", "High Yield"),
        SyllabusChapter("urd_21", "urdu", 21, "Ghazal: Munir Niazi, Ahmed Faraz & Qabil Ajmeri", "Modern ghazal sensibility, imagery & board tashreeh", "High Yield"),
        // Qawaid-o-Insha (4 Grammar & Composition Units)
        SyllabusChapter("urd_22", "urdu", 22, "Qawaid: Muhawraat, Zarb-ul-Misl & Wahid/Jama", "Idioms, proverbs, synonyms, antonyms, MCQs", "High Yield"),
        SyllabusChapter("urd_23", "urdu", 23, "Insha: Sayaq-o-Sabaq, Khulasa & Tashreeh", "Board formatting rules, author/poet intro & presentation", "Section C Core"),
        SyllabusChapter("urd_24", "urdu", 24, "Insha: Mazmoon Nigari, Darkhwast & Khat", "Essays with couplets, formal applications & personal letters", "Section C Core"),
        SyllabusChapter("urd_25", "urdu", 25, "Insha: Mukalma, Rudad, Kahani & Talkhees", "Dialogue writing, event report, story completion & precis", "High Yield"),

        // --- ISLAMIAT (20 Units — Full STBB Class XI Compulsory Revised Syllabus) ---
        // Chapter 1: Al-Quran Al-Kareem (5 Units)
        SyllabusChapter("isl_01", "islamiat", 1, "Quran: Introduction, Meaning & Wahy", "Significance of Holy Quran, forms & history of Revelation (Wahy)", "High Yield"),
        SyllabusChapter("isl_02", "islamiat", 2, "Quran: Compilation & Preservation", "Preservation in Prophetic era & compilation under Caliphs", "Section C Core"),
        SyllabusChapter("isl_03", "islamiat", 3, "Quran: Surah Al-Baqarah (Verses 1–20)", "Translation, tafseer & traits of Muttaqeen / Munafiqeen", "High Yield"),
        SyllabusChapter("isl_04", "islamiat", 4, "Quran: Surah Al-Baqarah (Verses 21–39)", "Worship call, challenge of Quran, story of Hazrat Adam (AS)", "High Yield"),
        SyllabusChapter("isl_05", "islamiat", 5, "Quran: Surah Al-Anfal (Selected Verses)", "Translation, obedience to Allah/Prophet, steadfastness & ethics", "Section C Core"),
        // Chapter 2: Al-Hadith Al-Nabawi (5 Units)
        SyllabusChapter("isl_06", "islamiat", 6, "Hadith: Introduction, Sunnah & Hujjiyat", "Definitions, legal authority of Hadith & relationship with Quran", "High Yield"),
        SyllabusChapter("isl_07", "islamiat", 7, "Hadith: Nabawi vs Qudsi & Preservation", "Types of Hadith, early writing & authentication (Asma-ur-Rijal)", "High Yield"),
        SyllabusChapter("isl_08", "islamiat", 8, "Hadith: Sahifah-e-Sadiqah & Kutub-e-Sittah", "Major Hadith compilers (Bukhari, Muslim, Abu Dawood, etc.)", "Standard"),
        SyllabusChapter("isl_09", "islamiat", 9, "Hadith: Selected Ahadith 1–10", "Arabic text, translation, explanation & practical lessons", "Section C Core"),
        SyllabusChapter("isl_10", "islamiat", 10, "Hadith: Selected Ahadith 11–20", "Arabic text, translation, ethics, rights & social teachings", "Section C Core"),
        // Chapter 3: Fundamental Beliefs — Bunyaadi Aqaid (4 Units)
        SyllabusChapter("isl_11", "islamiat", 11, "Aqaid: Tauheed & Impact on Human Life", "Oneness of Allah, shirk avoidance, courage & humility", "Section C Core"),
        SyllabusChapter("isl_12", "islamiat", 12, "Aqaid: Risalat & Khatm-e-Nabuwwat", "Prophethood necessity, traits of Prophets & finality", "High Yield"),
        SyllabusChapter("isl_13", "islamiat", 13, "Aqaid: Angels (Malaikah) & Revealed Books", "Roles of angels & original Divine Scriptures", "Standard"),
        SyllabusChapter("isl_14", "islamiat", 14, "Aqaid: Hereafter (Akhirah) & Accountability", "Life after death, moral responsibility & justice", "High Yield"),
        // Chapter 4: Acts of Worship — Ibadaat (2 Units)
        SyllabusChapter("isl_15", "islamiat", 15, "Ibadaat: Salah (Prayer) & Sawm (Fasting)", "Spiritual, moral & collective wisdom of Namaz and Roza", "High Yield"),
        SyllabusChapter("isl_16", "islamiat", 16, "Ibadaat: Zakat (Charity) & Hajj (Pilgrimage)", "Economic justice of Zakat & unity/rites of Hajj", "Section C Core"),
        // Chapter 5: Seerat-un-Nabi (PBUH), Ethics & Personalities (4 Units)
        SyllabusChapter("isl_17", "islamiat", 17, "Seerat: Makkan Era, Migration & Madinah State", "Patience, Da'wah, Hijrah & foundation of Islamic society", "High Yield"),
        SyllabusChapter("isl_18", "islamiat", 18, "Seerat: Charter of Madinah & Brotherhood", "Muwakhat-e-Madinah, pluralistic governance & human rights", "Section C Core"),
        SyllabusChapter("isl_19", "islamiat", 19, "Ethics: Akhlaq-e-Hasana & Social Rights", "Sabr, forgiveness, honesty, rights of parents/neighbors/women", "High Yield"),
        SyllabusChapter("isl_20", "islamiat", 20, "Personalities: Four Imams & Imam Jafar Sadiq", "Contributions to Islamic jurisprudence (Fiqh) & scholarship", "Standard")
    )

    fun subjectsForGroup(group: ExamGroup): List<SubjectInfo> =
        subjects.filter { group in it.groups }

    fun chaptersForSubject(subjectId: String): List<SyllabusChapter> =
        chapters.filter { it.subjectId == subjectId }

    fun subjectById(subjectId: String): SubjectInfo =
        subjects.firstOrNull { it.id == subjectId } ?: subjects.first()

    fun chapterById(chapterId: String): SyllabusChapter? =
        chapters.firstOrNull { it.id == chapterId }
}
