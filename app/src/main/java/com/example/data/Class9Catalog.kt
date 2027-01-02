package com.example.data

import com.example.model.AcademicClass
import com.example.model.ExamGroup
import com.example.model.PaperSectionDetail
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter

object Class9Catalog {
    private val all9Groups = setOf(ExamGroup.SCIENCE_BIO, ExamGroup.SCIENCE_CS, ExamGroup.GENERAL_ARTS)
    private val sci9Groups = setOf(ExamGroup.SCIENCE_BIO, ExamGroup.SCIENCE_CS)
    private val arts9 = setOf(ExamGroup.GENERAL_ARTS)

    val subjects: List<SubjectInfo> = listOf(
        SubjectInfo(
            id = "c9_physics", name = "Physics", shortName = "PHY",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "SI units, motion graphs, forces, pressure, energy & thermal concepts."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Definitions, short derivations, reasons & quick numericals."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Long derivations, labeled diagrams & multi-step numericals."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Vernier calipers, screw gauge, spring balance & viva.")
            ),
            examTip = "Always write Data → Formula → Substitution → Answer with SI units.",
            groups = sci9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_chemistry", name = "Chemistry", shortName = "CHM",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Atomic number, valency, periodic trends, bonding & solutions."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Balanced equations, definitions, differences & mole numericals."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Rutherford/Bohr model, periodic trends, gas laws & electrolysis."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Separation techniques, solubility, conductivity & viva.")
            ),
            examTip = "Include balanced equations with state symbols for full Section B/C marks.",
            groups = sci9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_mathematics", name = "Mathematics", shortName = "MTH",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (36) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Complex numbers, logs, factorization, equations & geometry properties."),
                PaperSectionDetail("Section B — Short Answers", 36, 85, "Attempt any 6 of 9 (6 marks each)", "Algebraic manipulation, inequalities, graphs, factorization & logs."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 65, "Attempt any 3 of 4 (8 marks each)", "Geometry theorems, triangle constructions & coordinate proofs.")
            ),
            examTip = "Write Given → To Prove → Construction → Proof (Statements & Reasons) for theorems.",
            groups = sci9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_biology", name = "Biology", shortName = "BIO",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Branches, kingdoms, organelles, mitosis/meiosis, enzymes & nutrition."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Definitions, biological differences & short labeled sketches."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Detailed diagrams, cycles (photosynthesis/respiration) & human heart."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Microscopy, plant/animal slides, food tests & viva.")
            ),
            examTip = "Label diagrams neatly on the right side using a sharp pencil.",
            groups = setOf(ExamGroup.SCIENCE_BIO), academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_computer", name = "Computer Science", shortName = "CSC",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Hardware, OS, networks, HTML tags, cyber safety & DBMS terms."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Comparisons, definitions, topologies & HTML snippets."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Computer architecture, OSI layers, database keys & web design."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "MS Word/Excel, HTML pages, MS Access tables & viva.")
            ),
            examTip = "Memorize key HTML tags and draw clean network topology diagrams.",
            groups = setOf(ExamGroup.SCIENCE_CS), academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_gen_science", name = "General Science", shortName = "GSC",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Core everyday science, atoms, life processes & environment."),
                PaperSectionDetail("Section B — Short Answers", 30, 85, "Attempt any 6 of 9 (5 marks each)", "Definitions, uses & scientific reasons."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 65, "Attempt any 3 of 4 (10 marks each)", "Comprehensive answers on energy, health & ecology.")
            ),
            examTip = "Use short bullet points and everyday examples for high scoring.",
            groups = arts9, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_gen_math", name = "General Mathematics", shortName = "GMT",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Percentages, zakat, ratios, algebraic formulas & financial math."),
                PaperSectionDetail("Section B — Short Answers", 30, 85, "Attempt any 6 of 9 (5 marks each)", "Word problems on profit/loss, tax, logarithms & sets."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 65, "Attempt any 3 of 4 (10 marks each)", "Long financial arithmetic, matrices & linear graphs.")
            ),
            examTip = "Write each formula before substituting values and box final rupee/percent results.",
            groups = arts9, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_civics", name = "Civics", shortName = "CIV",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Society, family, state elements, sovereignty & rights."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Civic duties, definitions & distinctions."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 4 (10 marks each)", "Detailed essays on state, government & citizenship.")
            ),
            examTip = "Use numbered headings for definitions, features, and merits.",
            groups = arts9, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_english", name = "English", shortName = "ENG",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs & Grammar (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Prose, poetry facts, grammar & vocabulary."),
                PaperSectionDetail("Section B — Short Qs & Grammar", 40, 80, "Textbook Qs, voice, narration, tenses & punctuation", "Answer concisely with correct tense."),
                PaperSectionDetail("Section C — Composition", 40, 70, "Essay, Letter/App, Comprehension & Translation", "Structured paragraphs with clean margins.")
            ),
            examTip = "Check subject-verb agreement and tense consistency in every answer.",
            groups = all9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_urdu", name = "Urdu", shortName = "URD",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Tashreeh & Short Qs (40) · Sec C: Essays/Letters (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Authors, poets, grammar, idioms & synonyms."),
                PaperSectionDetail("Section B — Tashreeh & Short Qs", 40, 80, "Nasr/Nazm/Ghazal tashreeh & short Qs", "Mention poet/author name & context."),
                PaperSectionDetail("Section C — Composition", 40, 70, "Khulasa, Mazmoon, Darkhwast/Khat & Mukalma", "Include relevant Urdu couplets.")
            ),
            examTip = "Start every Tashreeh with clean author/poet introduction headings.",
            groups = all9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_islamiat", name = "Islamiat", shortName = "ISL",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Surah verses, Ahadith, Seerat & personalities."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Translation + brief explanation of Ayah/Hadith."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 4 (10 marks each)", "Tauheed, Risalat, Ibadat, Ethics & Seerat essays.")
            ),
            examTip = "Write Quranic/Hadith translations in quotation marks for extra clarity.",
            groups = all9Groups, academicClass = AcademicClass.CLASS_9
        ),
        SubjectInfo(
            id = "c9_sindhi", name = "Sindhi", shortName = "SND",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs & Grammar (30) · Sec C: Composition (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Lessons, poets, grammar & meanings."),
                PaperSectionDetail("Section B — Short Qs & Tashreeh", 30, 80, "Prose/poetry short Qs & grammar", "Write clear meanings and poet context."),
                PaperSectionDetail("Section C — Composition", 30, 70, "Essay, letter, summary & translation", "Use neat headings and correct Sindhi orthography.")
            ),
            examTip = "Memorize central ideas of Shah Latif, Sachal Sarmast, and key prose authors.",
            groups = all9Groups, academicClass = AcademicClass.CLASS_9
        )
    )

    val chapters: List<SyllabusChapter> = listOf(
        // Physics (9 Units)
        SyllabusChapter("c9_phy_01", "c9_physics", 1, "Physical Quantities & Measurement", "SI units, prefixes, vernier calipers, screw gauge, significant figures", "Numerical Heavy",
            listOf("Branches of physics", "Physical quantities: base vs derived", "International System of Units (SI)", "Scientific notation & prefixes", "Measuring instruments: meter rule, vernier calipers, screw gauge", "Stopwatch & measuring cylinder", "Significant figures & rounding rules")),
        SyllabusChapter("c9_phy_02", "c9_physics", 2, "Kinematics", "Rest & motion, speed, velocity, acceleration, graphs, equations of motion", "High Yield",
            listOf("Rest and motion & types of motion", "Scalars and vectors with representation", "Distance, displacement, speed & velocity", "Acceleration & retardation", "Distance-time & speed-time graphs", "Three equations of motion (derivations)", "Motion under gravity (free fall)")),
        SyllabusChapter("c9_phy_03", "c9_physics", 3, "Dynamics", "Momentum, Newton's 3 laws, mass vs weight, friction, centripetal force", "Section C Core",
            listOf("Force, inertia & linear momentum", "Newton's 1st, 2nd & 3rd laws of motion", "Mass vs weight & tension in string", "Law of conservation of momentum", "Friction: static, kinetic, rolling & reducing methods", "Uniform circular motion & centripetal force")),
        SyllabusChapter("c9_phy_04", "c9_physics", 4, "Turning Effect of Forces", "Parallel forces, vector resolution, torque, equilibrium, center of gravity", "High Yield",
            listOf("Like & unlike parallel forces", "Addition & resolution of forces (Fx, Fy)", "Torque (moment of force) & factors", "Principle of moments & clockwise/anticlockwise", "Center of mass & center of gravity", "Couple & conditions of equilibrium", "States of equilibrium: stable, unstable, neutral")),
        SyllabusChapter("c9_phy_05", "c9_physics", 5, "Forces and Matter", "Hooke's law, elasticity, pressure in fluids, Pascal's law, hydraulic press", "Standard",
            listOf("Force-extension & Hooke's law", "Elastic limit & spring constant", "Pressure in solids & liquids (P = ρgh)", "Atmospheric pressure & mercury barometer", "Pascal's principle & hydraulic lift/brakes")),
        SyllabusChapter("c9_phy_06", "c9_physics", 6, "Gravitation", "Law of gravitation, mass of Earth, altitude variation of g, satellites", "High Yield",
            listOf("Newton's law of universal gravitation", "Gravitational field strength", "Mass & density of Earth derivation", "Variation of g with altitude", "Artificial satellites & orbital velocity")),
        SyllabusChapter("c9_phy_07", "c9_physics", 7, "Properties of Matter", "Kinetic molecular model, density, elasticity, stress/strain, Young's modulus", "Standard",
            listOf("Kinetic molecular model of solids, liquids & gases", "Density & relative density", "Pressure in gases & Brownian motion", "Stress, strain, elastic modulus (Young's modulus)", "Archimedes principle & floatation")),
        SyllabusChapter("c9_phy_08", "c9_physics", 8, "Energy Sources & Transfer of Energy", "Work, KE, PE, renewable/non-renewable, efficiency, power", "Section C Core",
            listOf("Work done & SI unit (joule)", "Kinetic energy & potential energy derivations", "Interconversion & conservation of energy", "Renewable vs non-renewable energy sources", "Efficiency percentage formula & power (watt)")),
        SyllabusChapter("c9_phy_09", "c9_physics", 9, "Thermal Properties of Matter", "Temperature scales, specific heat, latent heat, thermal expansion, evaporation", "Numerical Heavy",
            listOf("Heat vs temperature & thermometer scales (C/F/K)", "Specific heat capacity & Q = mcΔT", "Heat capacity & calorimetry", "Latent heat of fusion & vaporization", "Evaporation vs boiling & cooling effect", "Linear & volumetric thermal expansion")),

        // Chemistry (8 Chapters)
        SyllabusChapter("c9_chm_01", "c9_chemistry", 1, "Fundamentals of Chemistry", "Branches, elements, mixtures, mole, Avogadro's number, equations", "Numerical Heavy",
            listOf("Branches of chemistry", "Elements, compounds, mixtures & symbols", "Valency, radical & chemical formulae", "Atomic mass, molecular mass & formula mass", "Empirical vs molecular formula", "Mole, molar mass & Avogadro's number (6.02×10²³)", "Chemical equations & balancing")),
        SyllabusChapter("c9_chm_02", "c9_chemistry", 2, "Atomic Structure", "Cathode rays, Rutherford, Bohr's model, electronic configuration, isotopes", "Section C Core",
            listOf("Discovery of electron, proton & neutron", "Rutherford's atomic model & defects", "Bohr's atomic model & postulates", "Shells, subshells & electronic configuration (1–20)", "Isotopes & uses (C-14, Co-60, I-131, U-235)")),
        SyllabusChapter("c9_chm_03", "c9_chemistry", 3, "Periodic Table & Periodicity", "Modern periodic law, groups/periods, atomic radius, IE, EN, EA", "High Yield",
            listOf("Dobereiner, Newlands, Mendeleev & Modern law", "Periods (1–7), groups (IA–VIIIA) & s/p/d/f blocks", "Atomic size & shielding effect trends", "Ionization energy, electron affinity & electronegativity")),
        SyllabusChapter("c9_chm_04", "c9_chemistry", 4, "Chemical Bonding", "Octet rule, ionic, covalent, coordinate, metallic, intermolecular forces", "Section C Core",
            listOf("Duplet & octet rule & chemical bond types", "Ionic bond formation & properties (NaCl)", "Covalent bond (single, double, triple) & polar/non-polar", "Coordinate covalent bond (NH₄⁺, H₃O⁺)", "Metallic bond & hydrogen bonding")),
        SyllabusChapter("c9_chm_05", "c9_chemistry", 5, "Physical States of Matter", "Boyle's & Charles's laws, diffusion, evaporation, boiling, solids", "Numerical Heavy",
            listOf("Kinetic molecular theory & properties of gases", "Diffusion, effusion & pressure", "Boyle's law (PV = k) & Charles's law (V/T = k)", "Evaporation, vapor pressure & boiling point", "Amorphous vs crystalline solids & allotropy")),
        SyllabusChapter("c9_chm_06", "c9_chemistry", 6, "Solutions", "Saturated/unsaturated, molarity, % concentration, solubility, colloids", "Numerical Heavy",
            listOf("Solute, solvent, aqueous & types of solutions", "Saturated, unsaturated & supersaturated", "Concentration units: %, molarity (M)", "Solubility & effect of temperature/pressure", "Solutions vs suspensions vs colloids")),
        SyllabusChapter("c9_chm_07", "c9_chemistry", 7, "Electrochemistry", "Oxidation/reduction, rules, electrolytic & galvanic cells, corrosion", "Section C Core",
            listOf("Oxidation, reduction & redox reactions", "Oxidation number rules & oxidizing/reducing agents", "Electrolytes, non-electrolytes & Faraday's laws", "Electrolysis of water & fused NaCl", "Daniel/Voltaic cell, dry cell, rusting & electroplating")),
        SyllabusChapter("c9_chm_08", "c9_chemistry", 8, "Chemical Reactivity", "Alkali/alkaline earth metals, halogens, noble/transition metals, displacement", "High Yield",
            listOf("Metals vs non-metals & electropositivity", "Group IA alkali metals & Group IIA alkaline earth metals", "Uses of Na, Mg, Ca, Fe & noble metals (Au, Ag, Pt)", "Group VIIA halogens & displacement reactions")),

        // Biology (9 Chapters)
        SyllabusChapter("c9_bio_01", "c9_biology", 1, "Introduction to Biology", "Branches, relation to sciences, Muslim scientists, levels of organization", "High Yield",
            listOf("Divisions & branches of biology", "Relationship of biology with other sciences", "Quranic teachings & Muslim scientists (Jabir, Bu Ali Sina, etc.)", "Levels of biological organization (subatomic to biosphere)")),
        SyllabusChapter("c9_bio_02", "c9_biology", 2, "Solving a Biological Problem", "Scientific method, hypothesis, deduction, malaria case study, data", "Standard",
            listOf("Observation, hypothesis, deduction & experiment", "Control & experimental groups", "Malaria case study (Laveran, Ronald Ross)", "Theory, law & principle + data organization")),
        SyllabusChapter("c9_bio_03", "c9_biology", 3, "Biodiversity", "Taxonomy, 5-kingdom system, binomial nomenclature, endangered species", "High Yield",
            listOf("Importance of biodiversity & aims of classification", "Taxonomic hierarchy (Kingdom to Species)", "Two, three & five-kingdom classification (Whittaker)", "Binomial nomenclature rules & examples", "Deforestation & endangered species in Pakistan")),
        SyllabusChapter("c9_bio_04", "c9_biology", 4, "Cells and Tissues", "Microscopy, cell theory, organelles, plant vs animal, animal/plant tissues", "Section C Core",
            listOf("Light vs electron microscope, magnification & resolution", "Cell theory & prokaryotic vs eukaryotic cells", "Cell wall, plasma membrane & organelles (nucleus, mitochondria, chloroplast, ER, Golgi)", "Diffusion, osmosis, active transport, turgor & plasmolysis", "Plant tissues (meristematic/permanent) & animal tissues")),
        SyllabusChapter("c9_bio_05", "c9_biology", 5, "The Cell Cycle", "Interphase, mitosis phases, cytokinesis, meiosis I/II, apoptosis/necrosis", "High Yield",
            listOf("Interphase (G1, S, G2 phases)", "Mitosis: prophase, metaphase, anaphase, telophase", "Significance of mitosis & errors (cancer)", "Meiosis I & II, crossing over & significance", "Apoptosis vs necrosis")),
        SyllabusChapter("c9_bio_06", "c9_biology", 6, "Enzymes", "Characteristics, lock & key, induced fit, factors affecting activity", "High Yield",
            listOf("Metabolism: anabolism vs catabolism", "Characteristics & activation energy", "Lock & key model vs induced fit model", "Factors: temperature, pH, substrate concentration", "Industrial & biological uses of enzymes")),
        SyllabusChapter("c9_bio_07", "c9_biology", 7, "Bioenergetics", "ATP energy currency, photosynthesis light/dark, aerobic/anaerobic respiration", "Section C Core",
            listOf("Oxidation-reduction & ATP structure/role", "Photosynthesis equation, chlorophyll & leaf structure", "Light-dependent & light-independent (Calvin) reactions", "Limiting factors of photosynthesis", "Aerobic vs anaerobic respiration & glycolysis/Krebs/ETC overview")),
        SyllabusChapter("c9_bio_08", "c9_biology", 8, "Nutrition", "Autotrophic/heterotrophic, plant minerals, human digestive system, vitamins", "Section C Core",
            listOf("Mineral nutrition in plants (N, Mg, fertilizers)", "Balanced diet: carbs, proteins, lipids, vitamins & minerals", "Malnutrition, kwashiorkor, marasmus & anemia", "Human alimentary canal: mouth, stomach, small/large intestine, liver, pancreas", "Digestive disorders: ulcer, constipation, diarrhea")),
        SyllabusChapter("c9_bio_09", "c9_biology", 9, "Transport", "Plant xylem/phloem, transpiration, human heart, blood vessels, blood groups", "Section C Core",
            listOf("Water/ion uptake, transpiration & stomatal opening", "Translocation of food (pressure flow hypothesis)", "Human blood composition: plasma, RBCs, WBCs, platelets", "ABO & Rh blood group systems", "Human heart chambers, double circulation & blood vessels", "Cardiovascular disorders: atherosclerosis & myocardial infarction")),

        // Mathematics (16 Units)
        SyllabusChapter("c9_mth_01", "c9_mathematics", 1, "Real and Complex Numbers", "Properties of reals, radicals, complex algebra, conjugates", "High Yield",
            listOf("Rational, irrational & real number line", "Properties of real numbers", "Radicals & exponents laws", "Complex numbers: a + ib, conjugate & operations")),
        SyllabusChapter("c9_mth_02", "c9_mathematics", 2, "Logarithms", "Scientific notation, laws of logarithms, characteristic/mantissa, antilog", "High Yield",
            listOf("Scientific notation conversions", "Common & natural logarithms", "Characteristic, mantissa & log tables", "Four laws of logarithms & applications")),
        SyllabusChapter("c9_mth_03", "c9_mathematics", 3, "Algebraic Expressions & Formulas", "Rational expressions, algebraic identities, surds & rationalization", "High Yield",
            listOf("Polynomials & rational expressions", "Standard algebraic formulas (a±b)², (a±b)³", "Surds, conjugates & rationalizing denominators")),
        SyllabusChapter("c9_mth_04", "c9_mathematics", 4, "Factorization", "Grouping, splitting middle term, cube identities, remainder/factor theorem", "Section C Core",
            listOf("Common factor, grouping & difference of squares", "Quadratic trinomial factorization", "Cubic identities & remainder/factor theorems", "Zero of polynomial & synthetic division")),
        SyllabusChapter("c9_mth_05", "c9_mathematics", 5, "Algebraic Manipulation", "HCF, LCM, square root of algebraic expressions", "High Yield",
            listOf("HCF by factorization & division", "LCM & relation HCF × LCM = p(x)q(x)", "Square root of algebraic expressions")),
        SyllabusChapter("c9_mth_06", "c9_mathematics", 6, "Linear Equations & Inequalities", "Linear, radical, absolute value equations & linear inequalities", "High Yield",
            listOf("Solving linear equations", "Equations involving radicals", "Absolute value |ax+b| = c equations", "Solving linear inequalities & number line")),
        SyllabusChapter("c9_mth_07", "c9_mathematics", 7, "Linear Graphs & Their Applications", "Cartesian plane, plotting y = mx + c, unit conversion graphs, simultaneous", "Standard",
            listOf("Ordered pairs & Cartesian plane quadrants", "Plotting linear equations y = mx + c", "Conversion graphs (C↔F, km↔miles)", "Graphical solution of simultaneous equations")),
        SyllabusChapter("c9_mth_08", "c9_mathematics", 8, "Quadratic Equations", "Factorization, completing square, quadratic formula", "High Yield",
            listOf("Standard form ax² + bx + c = 0", "Solution by factorization", "Completing the square method", "Quadratic formula derivation & numericals")),
        SyllabusChapter("c9_mth_09", "c9_mathematics", 9, "Congruent Triangles", "ASA, SSS, SAS, RHS congruence theorems", "Section C Core",
            listOf("Corresponding parts & ASA theorem", "SSS & SAS triangle congruence", "Hypotenuse-side (RHS) theorem")),
        SyllabusChapter("c9_mth_10", "c9_mathematics", 10, "Parallelograms and Triangles", "Opposite sides/angles, diagonals, mid-point theorem", "Section C Core",
            listOf("Properties of parallelograms & diagonals", "Intercept theorem & mid-point theorem", "Riders on congruent triangles & parallelograms")),
        SyllabusChapter("c9_mth_11", "c9_mathematics", 11, "Line Bisectors & Angle Bisectors", "Right bisector theorem, angle bisector concurrency", "High Yield",
            listOf("Right bisector of a line segment", "Angle bisector equidistance theorems", "Circumcenter & incenter concurrency")),
        SyllabusChapter("c9_mth_12", "c9_mathematics", 12, "Sides & Angles of a Triangle", "Triangle inequality, larger angle opposite larger side", "Standard",
            listOf("Greater side opposite greater angle", "Sum of two sides > third side", "Shortest distance from point to line")),
        SyllabusChapter("c9_mth_13", "c9_mathematics", 13, "Practical Geometry — Triangles", "Constructing triangles, medians, altitudes, bisectors", "High Yield",
            listOf("Triangle constructions (SSS, SAS, ASA)", "Drawing medians, altitudes & angle bisectors", "Constructing perpendicular bisectors & concurrent points")),
        SyllabusChapter("c9_mth_14", "c9_mathematics", 14, "Theorems Related with Area", "Parallelograms/triangles on same base & between parallels", "Section C Core",
            listOf("Parallelograms on equal bases & altitude", "Triangles on same base & parallels", "Area equivalence theorems")),
        SyllabusChapter("c9_mth_15", "c9_mathematics", 15, "Projection of a Side of a Triangle", "Acute, obtuse & right angle projection theorems", "High Yield",
            listOf("Projection of obtuse & acute angle sides", "Apollonius' theorem on medians")),
        SyllabusChapter("c9_mth_16", "c9_mathematics", 16, "Introduction to Coordinate Geometry", "Distance formula, collinear points, midpoint formula", "High Yield",
            listOf("Distance formula between two points", "Collinear points & triangle types", "Midpoint formula & geometric proofs")),

        // Computer Science (7 Chapters)
        SyllabusChapter("c9_csc_01", "c9_computer", 1, "Fundamentals of Computer", "Generations, types, CPU, RAM/ROM, I/O devices, software", "High Yield",
            listOf("Evolution & 5 generations of computers", "Classification: analog, digital, hybrid, mainframe, micro", "CPU (ALU, CU, registers), system buses & motherboard", "Primary memory (RAM, ROM, cache) vs secondary storage", "Input/output devices & system vs application software")),
        SyllabusChapter("c9_csc_02", "c9_computer", 2, "Fundamentals of Operating System", "Functions, CLI vs GUI, batch/real-time OS, Windows/Linux", "Standard",
            listOf("Functions of OS (process, memory, file, I/O)", "Types: batch, time-sharing, real-time, distributed", "CLI vs GUI interfaces", "Booting, antivirus & utility programs")),
        SyllabusChapter("c9_csc_03", "c9_computer", 3, "Office Automation", "MS Word formatting, tables, MS Excel formulas, charts, Urdu typing", "Standard",
            listOf("Word processing: page setup, styles, tables, mail merge", "Spreadsheets: cells, formulas, SUM/AVG/IF, charts", "InPage Urdu composer basics")),
        SyllabusChapter("c9_csc_04", "c9_computer", 4, "Data Communication & Networks", "Signals, transmission media, topologies, OSI model, devices", "Section C Core",
            listOf("Components of data communication", "Analog vs digital signals & transmission modes", "Guided (twisted pair, coaxial, fiber) vs unguided media", "LAN, MAN, WAN & network topologies", "OSI 7 layers, IP addressing, hub/switch/router")),
        SyllabusChapter("c9_csc_05", "c9_computer", 5, "Computer Security & Ethics", "Malware, viruses, phishing, authentication, piracy, cyber laws", "High Yield",
            listOf("Types of malware: virus, worm, trojan, spyware, adware", "Authentication: passwords, biometrics, 2FA", "Hacking, phishing, piracy & plagiarism", "Backups, firewall & cyber ethics")),
        SyllabusChapter("c9_csc_06", "c9_computer", 6, "Web Development", "HTML basics, headings, lists, links, images, tables, forms", "High Yield",
            listOf("WWW, HTTP, URL & web browser basics", "HTML structure: html, head, body, headings, paragraphs", "Formatting tags, ordered/unordered lists & hyperlinks", "Adding images, tables & basic HTML forms")),
        SyllabusChapter("c9_csc_07", "c9_computer", 7, "Introduction to Database System", "DBMS advantages, tables, primary/foreign keys, ER model", "Section C Core",
            listOf("Flat-file vs DBMS advantages", "Fields, records, tables & data types", "Primary key, foreign key & relationships (1:1, 1:M, M:M)", "Entity-Relationship (ER) diagram symbols")),

        // General Science (6 Chapters)
        SyllabusChapter("c9_gsc_01", "c9_gen_science", 1, "Introduction & History of Science", "Branches, scientific method, Muslim scientists", "High Yield",
            listOf("Meaning & branches of science", "Scientific method steps", "Contributions of Muslim & Pakistani scientists")),
        SyllabusChapter("c9_gsc_02", "c9_gen_science", 2, "Our Life and Chemistry", "Water, carbon, organic compounds, acids, bases & salts", "High Yield",
            listOf("Properties & hardness of water", "Carbon & its allotropes", "Everyday acids, bases, salts & pH")),
        SyllabusChapter("c9_gsc_03", "c9_gen_science", 3, "Biochemistry & Biotechnology", "Carbohydrates, proteins, lipids, vitamins, enzymes, fermentation", "Section C Core",
            listOf("Nutrients: carbs, fats, proteins & minerals", "Vitamins & deficiency diseases", "Enzymes & biotechnology applications")),
        SyllabusChapter("c9_gsc_04", "c9_gen_science", 4, "Human Health", "Balanced diet, exercise, infectious diseases, vaccination, smoking", "High Yield",
            listOf("Personal hygiene & balanced nutrition", "Communicable vs non-communicable diseases", "Vaccines, antibiotics & drug abuse hazards")),
        SyllabusChapter("c9_gsc_05", "c9_gen_science", 5, "Diseases: Cause & Prevention", "Bacteria, viruses, parasites, dengue, polio, hepatitis, first aid", "Standard",
            listOf("Pathogens & transmission routes", "Common diseases in Pakistan & prevention", "Basic first aid & community sanitation")),
        SyllabusChapter("c9_gsc_06", "c9_gen_science", 6, "Environment & Natural Resources", "Ecosystem, food chains, pollution, conservation, recycling", "High Yield",
            listOf("Biotic & abiotic ecosystem components", "Air, water & land pollution", "Conservation of forests, water & energy")),

        // General Mathematics (10 Units)
        SyllabusChapter("c9_gmt_01", "c9_gen_math", 1, "Percentage, Ratio & Proportion", "Percentages, direct/inverse proportion, partnerships", "High Yield",
            listOf("Percentage conversions & applications", "Ratio & continued proportion", "Direct & inverse variations")),
        SyllabusChapter("c9_gmt_02", "c9_gen_math", 2, "Zakat, Ushr & Inheritance", "Islamic financial calculations, Nisab, distribution shares", "High Yield",
            listOf("Zakat rate (2.5%) & Nisab rules", "Ushr rates (5% / 10%)", "Basic inheritance distribution shares")),
        SyllabusChapter("c9_gmt_03", "c9_gen_math", 3, "Business Mathematics", "Profit, loss, markup, discount, commission", "Section C Core",
            listOf("Cost price, selling price, profit & loss %", "Marked price, trade & cash discount", "Simple markup & sales commission")),
        SyllabusChapter("c9_gmt_04", "c9_gen_math", 4, "Financial Mathematics", "Banks, cheque, demand draft, simple/compound interest, insurance", "High Yield",
            listOf("Commercial banking instruments", "Simple & compound profit formulas", "Life & vehicle insurance calculations")),
        SyllabusChapter("c9_gmt_05", "c9_gen_math", 5, "Consumer Mathematics", "Income tax, property tax, utility bills (electricity/gas/water)", "High Yield",
            listOf("Income tax & rebate slabs", "General sales tax (GST) & excise", "Reading & calculating utility bills")),
        SyllabusChapter("c9_gmt_06", "c9_gen_math", 6, "Exponents & Logarithms", "Laws of indices, scientific notation, log tables", "Standard",
            listOf("Laws of exponents & radicals", "Logarithm properties & antilog")),
        SyllabusChapter("c9_gmt_07", "c9_gen_math", 7, "Arithmetic & Geometric Sequences", "nth term, sum of AP & GP, means", "High Yield",
            listOf("Arithmetic progression formula & mean", "Geometric progression formula & mean")),
        SyllabusChapter("c9_gmt_08", "c9_gen_math", 8, "Sets and Functions", "Union, intersection, Venn diagrams, domain/range", "Section C Core",
            listOf("Set operations & De Morgan's laws", "Cartesian product, relations & functions")),
        SyllabusChapter("c9_gmt_09", "c9_gen_math", 9, "Linear Graphs", "Plotting lines, slope-intercept, solving pairs", "Standard",
            listOf("Ordered pairs & coordinates", "Plotting straight-line graphs")),
        SyllabusChapter("c9_gmt_10", "c9_gen_math", 10, "Basic Statistics", "Frequency distribution, mean, median, mode, bar/pie charts", "High Yield",
            listOf("Grouped & ungrouped frequency tables", "Mean, median, mode calculations", "Bar graphs, histograms & pie charts")),

        // Civics (5 Chapters)
        SyllabusChapter("c9_civ_01", "c9_civics", 1, "Introduction to Civics", "Meaning, scope, utility & relation with history/economics", "High Yield",
            listOf("Definitions & scope of civics", "Importance of civic education", "Relation with sociology, history & political science")),
        SyllabusChapter("c9_civ_02", "c9_civics", 2, "Individual & Society", "Family, community, nation, social cohesion", "High Yield",
            listOf("Man as a social animal", "Functions of family & community", "Concept of nation & Millat")),
        SyllabusChapter("c9_civ_03", "c9_civics", 3, "The State", "Population, territory, government, sovereignty, Islamic state", "Section C Core",
            listOf("Four essential elements of state", "Sovereignty & Islamic concept of Allah's sovereignty", "Welfare state duties")),
        SyllabusChapter("c9_civ_04", "c9_civics", 4, "Government & Organs", "Legislature, executive, judiciary, democracy vs dictatorship", "Section C Core",
            listOf("Powers of legislature, executive & judiciary", "Parliamentary vs presidential systems", "Local government & municipal services")),
        SyllabusChapter("c9_civ_05", "c9_civics", 5, "Citizenship, Rights & Duties", "Acquiring citizenship, fundamental human rights, civic responsibilities", "High Yield",
            listOf("Methods of acquiring/losing citizenship", "Moral, social & legal rights", "Duties toward Pakistan & rule of law")),

        // English (14 Units — STBB Class 9)
        SyllabusChapter("c9_eng_01", "c9_english", 1, "Unit 1: The Last Sermon of the Holy Prophet (PBUH)", "Equality, human rights, brotherhood, farewell address", "High Yield",
            listOf("Historical context of Hijjatul Wida", "Key principles: equality, justice, women's rights", "Vocabulary, synonyms & comprehension Qs")),
        SyllabusChapter("c9_eng_02", "c9_english", 2, "Unit 2: Shah Abdul Latif Bhittai", "Mystic poet of Sindh, Shah jo Risalo, message of love & peace", "High Yield",
            listOf("Early life & shrine at Bhit Shah", "Themes of Shah jo Risalo & seven heroines", "Short Qs & summary writing")),
        SyllabusChapter("c9_eng_03", "c9_english", 3, "Unit 3: Chasing Dreams", "Perseverance, ambition, career goals, dialogue practice", "Standard",
            listOf("Plot & character motivations", "Role of family support & hard work", "Modal verbs & sentence usage")),
        SyllabusChapter("c9_eng_04", "c9_english", 4, "Unit 4: The Great Visionaries", "Quaid-e-Azam & Allama Iqbal, leadership & Pakistan vision", "High Yield",
            listOf("Quaid-e-Azam's principles: Unity, Faith, Discipline", "Allama Iqbal's Allahabad Address & poetry", "Character traits & comprehension")),
        SyllabusChapter("c9_eng_05", "c9_english", 5, "Unit 5: Health Problems Caused by Mosquitoes", "Malaria, dengue, chikungunya, prevention & awareness", "Standard",
            listOf("Causes, symptoms & transmission", "Preventive hygiene measures", "Informative writing & vocabulary")),
        SyllabusChapter("c9_eng_06", "c9_english", 6, "Unit 6: Gender Inequality is Detrimental to Society", "Girls' education, equal opportunity, societal progress", "High Yield",
            listOf("Importance of female education", "Barriers & solutions in Pakistan", "Essay ideas & persuasive arguments")),
        SyllabusChapter("c9_eng_07", "c9_english", 7, "Unit 7: The Secret of Success", "Leo Tolstoy's story, right time/person/deed, moral lesson", "Section C Core",
            listOf("King's three questions & hermit's reply", "Moral: living in the present & serving others", "Summary & character sketch")),
        SyllabusChapter("c9_eng_08", "c9_english", 8, "Unit 8: Ghazi's Diary", "Floods, village life, resilience, diary entry format", "Standard",
            listOf("Chronological diary structure", "Empathy, disaster relief & community spirit")),
        SyllabusChapter("c9_eng_09", "c9_english", 9, "Poem 1: The Daffodils", "William Wordsworth — nature imagery, solitude, central idea", "High Yield",
            listOf("Poet bio & stanza-by-stanza meaning", "Simile, personification & rhyme scheme", "Central idea & short Qs")),
        SyllabusChapter("c9_eng_10", "c9_english", 10, "Poem 2: Stopping by Woods on a Snowy Evening", "Robert Frost — duty vs rest, imagery, repetition", "High Yield",
            listOf("Literal vs symbolic meaning", "Promises to keep & final couplet", "Poetic devices & comprehension")),
        SyllabusChapter("c9_eng_11", "c9_english", 11, "Grammar: Tenses, Articles & Prepositions", "12 tenses, a/an/the, prepositional phrases, MCQs", "High Yield",
            listOf("Present, past & future tenses rules", "Definite/indefinite articles & omissions", "Prepositions of time, place & direction")),
        SyllabusChapter("c9_eng_12", "c9_english", 12, "Grammar: Active/Passive & Direct/Indirect", "Voice conversions, narration changes, pronouns & tense backshift", "High Yield",
            listOf("Assertive, interrogative & imperative voice changes", "Statements, questions & commands narration", "Punctuation & capitalization rules")),
        SyllabusChapter("c9_eng_13", "c9_english", 13, "Writing: Essays, Letters & Applications", "Formal letter format, principal apps, descriptive essays", "Section C Core",
            listOf("Essay outline, thesis & paragraphing", "Letter to Editor & personal letters", "Applications for sick leave, fee concession, character certificate")),
        SyllabusChapter("c9_eng_14", "c9_english", 14, "Writing: Comprehension, Translation & Dialogue", "Unseen passages, Urdu-to-English sentences, moral stories", "High Yield",
            listOf("Unseen passage Q&A & precis title", "Tenses-based Urdu-to-English translation", "Dialogue & story completion with moral")),

        // Urdu (16 Units — Class 9)
        SyllabusChapter("c9_urd_01", "c9_urdu", 1, "Nasr: Hijrat-e-Nabwi (PBUH)", "Shibli Nomani — background, khulasa, sayaq-o-sabaq", "High Yield",
            listOf("Author introduction (Shibli Nomani)", "Key events of Hijrat to Madinah", "Khulasa, short Qs & tashreeh")),
        SyllabusChapter("c9_urd_02", "c9_urdu", 2, "Nasr: Akhlaq-e-Nabwi (PBUH)", "Prophetic mercy, patience, honesty & social conduct", "High Yield",
            listOf("Key character traits & incidents", "Summary & short answers")),
        SyllabusChapter("c9_urd_03", "c9_urdu", 3, "Nasr: Mirza Ghalib ki Khususiyaat", "Altaf Hussain Hali — humor, hospitality & personality", "Section C Core",
            listOf("Ghalib's temperament & generosity", "Author style & reference-to-context")),
        SyllabusChapter("c9_urd_04", "c9_urdu", 4, "Nasr: Qaumi Ittefaq", "Sir Syed Ahmed Khan — unity, nation building, essay", "High Yield",
            listOf("Sir Syed's reformist prose", "Message of national harmony & khulasa")),
        SyllabusChapter("c9_urd_05", "c9_urdu", 5, "Nasr: Nazriya-e-Pakistan", "Ideology of Pakistan, Two-Nation Theory, historical leaders", "High Yield",
            listOf("Foundations of Two-Nation Theory", "Short Qs & MCQs on dates/leaders")),
        SyllabusChapter("c9_urd_06", "c9_urdu", 6, "Nasr: Afsana & Short Prose Selections", "Plot, theme, character analysis, dialogue & moral", "Standard",
            listOf("Character sketches & social themes", "Tashreeh of key paragraphs")),
        SyllabusChapter("c9_urd_07", "c9_urdu", 7, "Nasr: Barkat-e-Mehnat & Moral Essays", "Dignity of labor, honesty, civic duties", "Standard",
            listOf("Main ideas, idioms & khulasa")),
        SyllabusChapter("c9_urd_08", "c9_urdu", 8, "Nazm: Hamd", "Praise of Allah Almighty, markazi khayal, band tashreeh", "High Yield",
            listOf("Poet intro & stanza meanings", "Central idea & difficult words")),
        SyllabusChapter("c9_urd_09", "c9_urdu", 9, "Nazm: Naat", "Praise of Holy Prophet (PBUH), devotion & imagery", "High Yield",
            listOf("Poetic imagery & devotion", "Couplet explanation & markazi khayal")),
        SyllabusChapter("c9_urd_10", "c9_urdu", 10, "Nazm: Duniya-e-Islam & Iqbal's Poems", "Selfhood (Khudi), youth awakening & unity", "Section C Core",
            listOf("Iqbal's philosophical message", "Band tashreeh & central theme")),
        SyllabusChapter("c9_urd_11", "c9_urdu", 11, "Nazm: Barsaat ki Baharain / Patriotic Verse", "Nazeer Akbarabadi / classical descriptive nazm", "Standard",
            listOf("Nature imagery & stanza explanation")),
        SyllabusChapter("c9_urd_12", "c9_urdu", 12, "Ghazal: Mir Taqi Mir", "Classical melancholy, radif, qafia & ashaar tashreeh", "High Yield",
            listOf("Poet style & simplicity", "Couplet-by-couplet tashreeh")),
        SyllabusChapter("c9_urd_13", "c9_urdu", 13, "Ghazal: Mirza Ghalib & Zauq", "Metaphors, wit, philosophical couplets", "Section C Core",
            listOf("Tashreeh & figures of speech", "Comparison of diction")),
        SyllabusChapter("c9_urd_14", "c9_urdu", 14, "Ghazal: Daagh Dehlvi & Modern Poets", "Lyricism, idiomatic language & themes", "High Yield",
            listOf("Poetic devices & MCQs", "Explanation of selected couplets")),
        SyllabusChapter("c9_urd_15", "c9_urdu", 15, "Qawaid: Muhawraat, Zarb-ul-Misl & Wahid/Jama", "Idioms, proverbs, synonyms, antonyms, sentence correction", "High Yield",
            listOf("Idioms & sentences", "Plurals, genders, mutaradif & mutazad", "Tashbeeh, istiarah & grammar MCQs")),
        SyllabusChapter("c9_urd_16", "c9_urdu", 16, "Insha: Mazmoon, Darkhwast, Khat & Mukalma", "Essays, applications, personal letters, dialogues, stories", "Section C Core",
            listOf("Essay formatting with couplets", "Application to Principal / Officer", "Personal letter, dialogue & precis")),

        // Islamiat (14 Units — Class 9 Compulsory)
        SyllabusChapter("c9_isl_01", "c9_islamiat", 1, "Quran: Introduction & Preservation of Holy Quran", "Revelation (Wahy), memorization, compilation under Caliphs", "High Yield",
            listOf("Meaning of Quran & types of Wahy", "Preservation during Prophetic era", "Compilation under Hazrat Abu Bakr (RA) & Usman (RA)")),
        SyllabusChapter("c9_isl_02", "c9_islamiat", 2, "Quran: Surah Al-Anfal (Verses 1–28)", "Translation, tafseer, obedience, Battle of Badr lessons", "Section C Core",
            listOf("Traits of true believers (Momineen)", "Obedience to Allah & Messenger", "Trust in Allah & spoils of war (Anfal)")),
        SyllabusChapter("c9_isl_03", "c9_islamiat", 3, "Quran: Surah Al-Anfal (Verses 29–75)", "Furqan, steadfastness, unity, treaties & migration", "High Yield",
            listOf("Steadfastness & patience in adversity", "Rejection of hypocrisy & honoring treaties")),
        SyllabusChapter("c9_isl_04", "c9_islamiat", 4, "Hadith: Introduction, Sunnah & Practical Impact", "Definitions, authority of Sunnah, Hadith types", "High Yield",
            listOf("Hadith vs Sunnah definitions", "Nabawi vs Qudsi Hadith", "Legal importance in Islamic life")),
        SyllabusChapter("c9_isl_05", "c9_islamiat", 5, "Hadith: Selected Ahadith 1–10", "Arabic text, Urdu/English translation, practical ethics", "Section C Core",
            listOf("Intention (Niyyah) & sincerity", "Seeking knowledge & best deeds", "Respect for parents, elders & kindness")),
        SyllabusChapter("c9_isl_06", "c9_islamiat", 6, "Aqaid: Tauheed & Oneness of Allah", "Shirk avoidance, spiritual strength & humility", "Section C Core",
            listOf("Concept of Tauheed in Quran", "Effects of Tauheed on human character")),
        SyllabusChapter("c9_isl_07", "c9_islamiat", 7, "Aqaid: Risalat & Finality of Prophethood", "Need for prophets, Khatm-e-Nabuwwat, traits of Prophets", "High Yield",
            listOf("Why prophets were sent", "Attributes of Prophets & finality of Muhammad (PBUH)")),
        SyllabusChapter("c9_isl_08", "c9_islamiat", 8, "Aqaid: Angels, Books & Akhirah", "Divine scriptures, accountability, resurrection", "High Yield",
            listOf("Major angels & roles", "Original heavenly books & Quran's preservation", "Impact of belief in Hereafter")),
        SyllabusChapter("c9_isl_09", "c9_islamiat", 9, "Ibadaat: Salah & Sawm", "Collective benefits of prayer, self-discipline of fasting", "High Yield",
            listOf("Conditions & wisdom of Namaz", "Spiritual & social benefits of Roza")),
        SyllabusChapter("c9_isl_10", "c9_islamiat", 10, "Ibadaat: Zakat & Hajj", "Social justice, recipients (Masarif), global brotherhood", "Section C Core",
            listOf("Nisab, Masarif-e-Zakat & economic role", "Rites & unifying message of Hajj")),
        SyllabusChapter("c9_isl_11", "c9_islamiat", 11, "Seerat: Da'wah, Hijrah & Brotherhood of Madinah", "Makkan patience, Muwakhat, Charter of Madinah", "High Yield",
            listOf("Challenges of early Da'wah in Makkah", "Migration to Madinah & Ansar-Muhajireen brotherhood", "Misaq-e-Madinah provisions")),
        SyllabusChapter("c9_isl_12", "c9_islamiat", 12, "Ethics: Knowledge, Family & Social Justice", "Ilm, honesty, humility, tolerance, rights of neighbors", "High Yield",
            listOf("Importance of knowledge & research", "Family system & respect for parents", "Adal, truthfulness, modesty (Iffat-o-Haya)")),
        SyllabusChapter("c9_isl_13", "c9_islamiat", 13, "Jihad in Islam", "Meaning, types (Jihad bil Nafs/Ilm/Qital), rules of war", "Standard",
            listOf("True concept & kinds of Jihad", "Ethical boundaries during conflict")),
        SyllabusChapter("c9_isl_14", "c9_islamiat", 14, "Personalities: Ahle-Bait, Sahaba & Muslim Scientists", "Hazrat Imam Hussain (RA), Abu Ubaidah (RA), Jabir bin Hayyan", "Standard",
            listOf("Sacrifice of Hazrat Imam Hussain (RA)", "Character of Companions & Ahle-Bait", "Scientific legacy of early Muslims")),

        // Sindhi (10 Units — Class 9)
        SyllabusChapter("c9_snd_01", "c9_sindhi", 1, "Hamd & Naat (Poetry)", "Praise of Allah & Prophet (PBUH), central idea, meanings", "High Yield",
            listOf("Stanza explanations & vocabulary", "Central theme & poet bio")),
        SyllabusChapter("c9_snd_02", "c9_sindhi", 2, "Shah Abdul Latif Bhittai (Selections)", "Verses, Surr themes, mysticism & Sindhi heritage", "Section C Core",
            listOf("Poet life & Shah jo Risalo", "Explanation of prescribed baits")),
        SyllabusChapter("c9_snd_03", "c9_sindhi", 3, "Sachal Sarmast & Sami", "Sufi poetry, tolerance, humility & humanity", "High Yield",
            listOf("Key poetic themes & couplets", "Comparison of styles")),
        SyllabusChapter("c9_snd_04", "c9_sindhi", 4, "Modern Sindhi Poems & Ghazals", "Sheikh Ayaz, Ustad Bukhari & national themes", "High Yield",
            listOf("Modern poetic imagery & tashreeh")),
        SyllabusChapter("c9_snd_05", "c9_sindhi", 5, "Prose: Seerat & Islamic Lessons", "Moral values, Prophet's (PBUH) conduct, khulasa", "High Yield",
            listOf("Lesson summary & short Qs")),
        SyllabusChapter("c9_snd_06", "c9_sindhi", 6, "Prose: Heroes of Sindh & Pakistan", "Mirza Qaleech Baig, Quaid-e-Azam, cultural figures", "Section C Core",
            listOf("Author bio, contributions & questions")),
        SyllabusChapter("c9_snd_07", "c9_sindhi", 7, "Prose: Folklore & Short Stories", "Sindhi cultural heritage, moral lessons, vocabulary", "Standard",
            listOf("Story summaries & character analysis")),
        SyllabusChapter("c9_snd_08", "c9_sindhi", 8, "Grammar: Nouns, Verbs, Adjectives & Idioms", "Gender, number, synonyms, antonyms, idioms", "High Yield",
            listOf("Parts of speech in Sindhi", "Singular/plural, masculine/feminine & muhawras")),
        SyllabusChapter("c9_snd_09", "c9_sindhi", 9, "Composition: Essay & Letter/Application", "Structured essays, formal requests & personal letters", "Section C Core",
            listOf("Essay outlines on Sindh/education", "Application & letter layout")),
        SyllabusChapter("c9_snd_10", "c9_sindhi", 10, "Translation & Comprehension", "Sindhi-Urdu/English translation & unseen Qs", "High Yield",
            listOf("Accurate sentence translation", "Unseen paragraph reading & answers"))
    )
}
