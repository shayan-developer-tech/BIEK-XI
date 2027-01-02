package com.example.data

import com.example.model.AcademicClass
import com.example.model.ExamGroup
import com.example.model.PaperSectionDetail
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter

object Class10Catalog {
    private val all10Groups = setOf(ExamGroup.SCIENCE_BIO, ExamGroup.SCIENCE_CS, ExamGroup.GENERAL_ARTS)
    private val sci10Groups = setOf(ExamGroup.SCIENCE_BIO, ExamGroup.SCIENCE_CS)
    private val arts10 = setOf(ExamGroup.GENERAL_ARTS)

    val subjects: List<SubjectInfo> = listOf(
        SubjectInfo(
            id = "c10_physics", name = "Physics", shortName = "PHY",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Waves, sound, optics, electricity, magnetism & nuclear physics."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Ray diagrams, Ohm's law numericals, logic gates & reasons."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Lens/mirror formula, DC motor, transformer, radioactivity."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Prism, lens focal length, Ohm's law circuit, logic gates & viva.")
            ),
            examTip = "Draw neat labeled ray/circuit diagrams using pencil and ruler for optics and electricity.",
            groups = sci10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_chemistry", name = "Chemistry", shortName = "CHM",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Equilibrium, pH, hydrocarbons, biomolecules, environment & industry."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "IUPAC names, Kc expressions, pH numericals & reactions."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Solvay process, Haber/Contact process, functional groups & water hardness."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Acid-base titration, salt identification, pH tests & viva.")
            ),
            examTip = "Memorize functional group formulas and industrial flow-sheet conditions (temp, pressure, catalyst).",
            groups = sci10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_mathematics", name = "Mathematics", shortName = "MTH",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (36) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Sets, variations, matrices, discriminant, partial fractions & trig values."),
                PaperSectionDetail("Section B — Short Answers", 36, 85, "Attempt any 6 of 9 (6 marks each)", "Matrices, quadratic roots, partial fractions, stats & trig identities."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 65, "Attempt any 3 of 4 (8 marks each)", "Circle theorems, Pythagoras theorem & circle constructions.")
            ),
            examTip = "Practice exact trigonometric ratios (0°, 30°, 45°, 60°, 90°) and circle chord/tangent proofs.",
            groups = sci10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_biology", name = "Biology", shortName = "BIO",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Nephron, neurons, hormones, genetics, ecosystems & vaccines."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Differences, Mendel's ratios, reflex arc & disorder causes."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Human brain, kidney/nephron, Mendel's laws, genetic engineering."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Respiratory experiments, seed germination, skeleton models & viva.")
            ),
            examTip = "Use clean Punnett squares for Mendel's inheritance problems.",
            groups = setOf(ExamGroup.SCIENCE_BIO), academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_computer", name = "Computer Science", shortName = "CSC",
            totalMarks = 60, practicalMarks = 15, durationMinutes = 180, mcqCount = 12,
            paperPattern = "Sec A: 12 MCQs (12) · Sec B: Short Qs (24) · Sec C: Detailed Qs (24)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 12, 20, "Attempt all 12 MCQs", "Flowcharts, C++ syntax, data types, loops, arrays & functions."),
                PaperSectionDetail("Section B — Short Answers", 24, 80, "Attempt any 8 of 12 (3 marks each)", "Code output tracing, error finding, short algorithms & syntax."),
                PaperSectionDetail("Section C — Detailed Answers", 24, 70, "Attempt any 3 of 4 (8 marks each)", "Complete C++ programs using if/else, loops, arrays & functions."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Compiling & debugging C++ programs & viva.")
            ),
            examTip = "Always dry-run your C++ loops with sample inputs and double-check semicolons.",
            groups = setOf(ExamGroup.SCIENCE_CS), academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_gen_science", name = "General Science", shortName = "GSC",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Electricity, energy, space, IT, atomic structure & nuclear uses."),
                PaperSectionDetail("Section B — Short Answers", 30, 85, "Attempt any 6 of 9 (5 marks each)", "Definitions, circuit safety & science in everyday life."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 65, "Attempt any 3 of 4 (10 marks each)", "Power plants, telecommunications, space program & modern tech.")
            ),
            examTip = "Highlight advantages/disadvantages in neat side-by-side columns.",
            groups = arts10, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_gen_math", name = "General Mathematics", shortName = "GMT",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Algebra, quadratics, matrices, geometry areas & statistics."),
                PaperSectionDetail("Section B — Short Answers", 30, 85, "Attempt any 6 of 9 (5 marks each)", "Factorization, simultaneous equations, matrices & areas."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 65, "Attempt any 3 of 4 (10 marks each)", "Practical geometry, Pythagoras theorem & circle problems.")
            ),
            examTip = "Draw rough labeled figures before calculating perimeters, areas, or volumes.",
            groups = arts10, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_civics", name = "Civics", shortName = "CIV",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Pakistan ideology, constitution, legislature, courts & foreign policy."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Constitutional features, UN organs & OIC roles."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 4 (10 marks each)", "Detailed essays on 1973 Constitution, parliament & foreign relations.")
            ),
            examTip = "Cite exact years (1949, 1956, 1962, 1973) cleanly in constitutional answers.",
            groups = arts10, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_english", name = "English", shortName = "ENG",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs & Grammar (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Prose, poetry facts, grammar & vocabulary."),
                PaperSectionDetail("Section B — Short Qs & Grammar", 40, 80, "Textbook Qs, narration, voice, tenses, prepositions", "Keep textual answers focused & grammatically crisp."),
                PaperSectionDetail("Section C — Composition", 40, 70, "Essay, Letter/App, Story/Dialogue & Comprehension", "Well-organized paragraphs with clear conclusions.")
            ),
            examTip = "Practice Essays, Letters, and Summaries right inside the English Writing tab!",
            groups = all10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_urdu", name = "Urdu", shortName = "URD",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Tashreeh & Short Qs (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Authors, poets, grammar, idioms & literary terms."),
                PaperSectionDetail("Section B — Tashreeh & Short Qs", 40, 80, "Nasr/Nazm/Ghazal tashreeh & short Qs", "Include author/poet intro & context."),
                PaperSectionDetail("Section C — Composition", 40, 70, "Khulasa, Mazmoon, Darkhwast/Khat & Mukalma", "Use relevant couplets in essays.")
            ),
            examTip = "Neat Urdu presentation with underlined headings earns bonus clarity marks.",
            groups = all10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_pak_studies", name = "Pakistan Studies", shortName = "PST",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Ideology, Pakistan Movement, constitutions, geography & resources."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Dates, rivers, mountain ranges, crops & constitutional clauses."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 4 (10 marks each)", "Ideological basis, 1973 Constitution, industries, culture & foreign policy.")
            ),
            examTip = "Always include dates, key resolutions, and bulleted geographic facts.",
            groups = all10Groups, academicClass = AcademicClass.CLASS_10
        ),
        SubjectInfo(
            id = "c10_sindhi", name = "Sindhi", shortName = "SND",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs & Grammar (30) · Sec C: Composition (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "Prose, poetry, poets & grammar rules."),
                PaperSectionDetail("Section B — Short Qs & Tashreeh", 30, 80, "Prose/poetry short Qs & explanation", "Clear poet intro & word meanings."),
                PaperSectionDetail("Section C — Composition", 30, 70, "Essay, letter, summary & translation", "Neat headings and clear paragraphing.")
            ),
            examTip = "Revise Shah Abdul Latif, Sachal Sarmast, and Mirza Qaleech Baig lessons carefully.",
            groups = all10Groups, academicClass = AcademicClass.CLASS_10
        )
    )

    val chapters: List<SyllabusChapter> = listOf(
        // Physics (11 Units: 10–20 STBB Class 10)
        SyllabusChapter("c10_phy_10", "c10_physics", 10, "General Wave Properties", "SHM, pendulum, transverse/longitudinal waves, ripple tank", "High Yield",
            listOf("Simple harmonic motion (SHM) & restoring force", "Simple pendulum time period (T = 2π√(l/g))", "Damped oscillations", "Wave motion: crest, trough, wavelength, frequency, v = fλ", "Transverse vs longitudinal waves", "Ripple tank: reflection, refraction & diffraction")),
        SyllabusChapter("c10_phy_11", "c10_physics", 11, "Sound", "Production, speed, pitch/loudness, echo, ultrasound, acoustics", "High Yield",
            listOf("Nature & propagation of sound waves", "Characteristics: loudness, pitch, quality & intensity", "Intensity level (decibel scale)", "Reflection of sound & echo numericals", "Audible frequency range (20 Hz – 20 kHz) & ultrasound", "Noise pollution & acoustics")),
        SyllabusChapter("c10_phy_12", "c10_physics", 12, "Electromagnetic Spectrum", "Dispersion, prism, rainbow, EM waves & applications", "Standard",
            listOf("Dispersion of white light through glass prism", "Characteristics of electromagnetic waves", "Spectrum order: radio, micro, IR, visible, UV, X-ray, gamma", "Uses & hazards of each EM band")),
        SyllabusChapter("c10_phy_13", "c10_physics", 13, "Geometrical Optics", "Spherical mirrors, refraction, Snell's law, TIR, lenses, eye defects", "Section C Core",
            listOf("Reflection & spherical mirror formula (1/f = 1/p + 1/q)", "Refraction, Snell's law & refractive index", "Total internal reflection, critical angle & optical fiber", "Convex & concave lens ray diagrams & magnification", "Power of lens (diopter) & lens formula", "Optical instruments: simple/compound microscope, telescope", "Human eye defects: myopia & hypermetropia")),
        SyllabusChapter("c10_phy_14", "c10_physics", 14, "Electrostatics", "Charges, Coulomb's law, electric field, potential, capacitors", "Numerical Heavy",
            listOf("Electrostatic induction & gold-leaf electroscope", "Coulomb's law (F = kq₁q₂/r²)", "Electric field intensity & field lines", "Electrostatic potential & potential difference", "Capacitors: series & parallel combinations, uses")),
        SyllabusChapter("c10_phy_15", "c10_physics", 15, "Current Electricity", "Ohm's law, resistance, series/parallel, Joule's law, safety", "Section C Core",
            listOf("Electric current, conventional flow & EMF", "Ohm's law, ohmic vs non-ohmic conductors", "Factors affecting resistance & resistivity", "Series & parallel resistor combinations", "Electrical energy, Joule's law & power (P = VI = I²R)", "AC vs DC, earth wire, fuses & circuit breakers")),
        SyllabusChapter("c10_phy_16", "c10_physics", 16, "Electromagnetism", "Magnetic field, force on wire, DC motor, Faraday's law, transformer", "Section C Core",
            listOf("Right-hand grip rule & solenoid magnetic field", "Force on current-carrying conductor (Fleming's left hand)", "DC motor working principle", "Electromagnetic induction: Faraday's & Lenz's laws", "AC generator working principle", "Mutual induction & step-up/step-down transformers")),
        SyllabusChapter("c10_phy_17", "c10_physics", 17, "Introductory Electronics", "Thermionic emission, CRO, analog/digital, logic gates", "High Yield",
            listOf("Thermionic emission & electron beam deflection", "Cathode-Ray Oscilloscope (CRO) parts & uses", "Analog vs digital signals", "Logic gates: AND, OR, NOT, NAND, NOR truth tables")),
        SyllabusChapter("c10_phy_18", "c10_physics", 18, "Information & Communication Tech (ICT)", "CBIS, storage, fiber optics, internet & email", "Standard",
            listOf("Components of CBIS", "Transmission of light/electrical/radio signals", "Primary & secondary storage media", "Internet, email, e-learning & ICT risks")),
        SyllabusChapter("c10_phy_19", "c10_physics", 19, "Atomic Structure", "Atomic mass, nuclear notation, isotopes", "Standard",
            listOf("Atomic & mass numbers (Z, A, N)", "Isotopes of hydrogen, carbon & uranium", "Discovery of nucleus & subatomic properties")),
        SyllabusChapter("c10_phy_20", "c10_physics", 20, "Nuclear Structure", "Radioactivity, alpha/beta/gamma, half-life, fission & fusion", "High Yield",
            listOf("Natural radioactivity & properties of α, β, γ rays", "Nuclear transmutations & background radiation", "Half-life calculations & radioactive dating", "Nuclear fission, chain reaction & fusion", "Radiation hazards & safety measures")),

        // Chemistry (8 Chapters — STBB Class 10)
        SyllabusChapter("c10_chm_01", "c10_chemistry", 1, "Chemical Equilibrium", "Reversible reactions, dynamic equilibrium, mass action, Kc", "Numerical Heavy",
            listOf("Irreversible vs reversible reactions", "Dynamic equilibrium & macroscopic properties", "Law of mass action & equilibrium constant (Kc)", "Units & predictions of direction/extent from Kc")),
        SyllabusChapter("c10_chm_02", "c10_chemistry", 2, "Acids, Bases and Salts", "Arrhenius/Bronsted/Lewis, pH/pOH, indicators, salt types", "Numerical Heavy",
            listOf("Arrhenius, Bronsted-Lowry & Lewis concepts", "Chemical properties & uses of acids/bases", "Auto-ionization of water, pH & pOH scale", "Acid-base indicators & neutralization", "Classification & preparation of normal/acidic/basic salts")),
        SyllabusChapter("c10_chm_03", "c10_chemistry", 3, "Organic Chemistry", "Catenation, hydrocarbons, homologous series, functional groups, IUPAC", "Section C Core",
            listOf("Vital force theory & diversity of carbon compounds", "Structural, condensed & dot-cross formulas", "Alkanes, alkenes, alkynes & alkyl radicals", "Functional groups: -OH, -CHO, >C=O, -COOH, -NH₂", "Isomerism & basic IUPAC naming")),
        SyllabusChapter("c10_chm_04", "c10_chemistry", 4, "Biochemistry", "Carbohydrates, proteins, lipids, nucleic acids, vitamins", "High Yield",
            listOf("Monosaccharides, disaccharides & polysaccharides", "Amino acids, peptide bond & proteins", "Fatty acids, oils, fats & lipids", "DNA vs RNA structure & roles", "Fat-soluble (A,D,E,K) & water-soluble (B,C) vitamins")),
        SyllabusChapter("c10_chm_05", "c10_chemistry", 5, "Environmental Chemistry I: Atmosphere", "Layers, air pollutants, acid rain, greenhouse effect, ozone", "High Yield",
            listOf("Composition & layers (troposphere to thermosphere)", "Primary & secondary pollutants (CO, SO₂, NOx)", "Acid rain formation & effects", "Greenhouse effect, global warming & ozone depletion")),
        SyllabusChapter("c10_chm_06", "c10_chemistry", 6, "Environmental Chemistry II: Water", "Properties, hard vs soft water, softening, pollution & treatment", "Section C Core",
            listOf("Unique properties & solvent action of water", "Temporary vs permanent hardness & removal methods", "Waterborne diseases & sewage/industrial pollutants")),
        SyllabusChapter("c10_chm_07", "c10_chemistry", 7, "Analytical Chemistry", "Qualitative/quantitative, titration, chromatography, spectroscopy", "Standard",
            listOf("Classical vs instrumental methods", "Titration & gravimetric analysis basics", "Chromatography, UV-Vis & IR overview")),
        SyllabusChapter("c10_chm_08", "c10_chemistry", 8, "Industrial Chemistry", "Metallurgy, Solvay process, Haber, petroleum refining, soap", "Section C Core",
            listOf("Soap, detergents & saponification", "Solvay process (Na₂CO₃) & raw materials", "Urea manufacturing & petroleum fractional distillation", "Pharmaceuticals & soft drink industry")),

        // Biology (9 Chapters: 10–18 STBB Class 10)
        SyllabusChapter("c10_bio_10", "c10_biology", 10, "Gaseous Exchange", "Plant stomata, human respiratory system, alveoli, smoking disorders", "High Yield",
            listOf("Gaseous exchange in plants (stomata, lenticels)", "Human airway: trachea, bronchi, lungs, alveoli", "Mechanism of inhalation & exhalation", "Disorders: bronchitis, emphysema, pneumonia, asthma, lung cancer")),
        SyllabusChapter("c10_bio_11", "c10_biology", 11, "Homeostasis", "Osmoregulation, plant excretion, human kidney & nephron, dialysis", "Section C Core",
            listOf("Homeostasis in plants (hydro/xero/halophytes)", "Human skin thermoregulation & lungs role", "Urinary system & nephron structure", "Urine formation: filtration, reabsorption, secretion", "Kidney stones, failure, dialysis & transplant")),
        SyllabusChapter("c10_bio_12", "c10_biology", 12, "Coordination and Control", "Neurons, brain, spinal cord, reflex arc, eye/ear, endocrine glands", "Section C Core",
            listOf("Nervous vs chemical coordination", "Neuron structure, synapse & reflex arc", "Human brain (fore/mid/hind) & spinal cord", "Eye & ear structure, working & defects", "Endocrine glands: pituitary, thyroid, pancreas, adrenal, gonads")),
        SyllabusChapter("c10_bio_13", "c10_biology", 13, "Support and Movement", "Human skeleton, bone/cartilage, joints, muscles, arthritis", "High Yield",
            listOf("Bone vs cartilage & axial/appendicular skeleton", "Types of joints (immovable, slightly, freely movable)", "Tendons, ligaments & antagonistic muscles (biceps/triceps)", "Skeletal disorders: osteoporosis & arthritis")),
        SyllabusChapter("c10_bio_14", "c10_biology", 14, "Reproduction", "Asexual methods, plant reproduction, pollination, human gametogenesis", "Section C Core",
            listOf("Binary fission, budding, fragmentation, vegetative propagation", "Flower structure, pollination & double fertilization", "Seed germination (epigeal & hypogeal)", "Human male/female reproductive systems & STDs")),
        SyllabusChapter("c10_bio_15", "c10_biology", 15, "Inheritance", "DNA, genes, Mendel's 1st & 2nd laws, co-dominance, evolution", "Section C Core",
            listOf("Chromosomes, DNA, Watson-Crick model & replication", "Genotype, phenotype, homozygous, heterozygous", "Mendel's law of segregation & independent assortment", "Co-dominance, incomplete dominance & variations", "Natural selection & artificial selection")),
        SyllabusChapter("c10_bio_16", "c10_biology", 16, "Man and His Environment", "Ecosystem, food webs, nitrogen/carbon cycles, symbiosis, pollution", "High Yield",
            listOf("Levels of ecology & biotic/abiotic factors", "Energy flow, food chains, webs & ecological pyramids", "Carbon & nitrogen cycles", "Mutualism, commensalism & parasitism", "Pollution, acid rain, conservation & 3Rs")),
        SyllabusChapter("c10_bio_17", "c10_biology", 17, "Biotechnology", "Fermentation, genetic engineering, insulin, GMOs, single-cell protein", "High Yield",
            listOf("Alcoholic & lactic acid fermentation", "Steps of genetic engineering (recombinant DNA)", "Human insulin & GMO crops", "Single-cell protein & medical applications")),
        SyllabusChapter("c10_bio_18", "c10_biology", 18, "Pharmacology", "Medicinal drugs, antibiotics, vaccines, addiction hazards", "Standard",
            listOf("Sources of medicinal drugs (synthetic, plants, microbes)", "Analgesics, antibiotics & sedatives", "Vaccination & active immunity", "Drug addiction & resistance")),

        // Mathematics (14 Units: 17–30 STBB Class 10)
        SyllabusChapter("c10_mth_17", "c10_mathematics", 17, "Sets and Functions", "Set operations, De Morgan's laws, binary relations, functions", "High Yield",
            listOf("Operations, Venn diagrams & De Morgan's laws", "Cartesian product & binary relations", "One-one, onto & bijective functions")),
        SyllabusChapter("c10_mth_18", "c10_mathematics", 18, "Variations", "Direct, inverse, joint variations, k-method proofs", "High Yield",
            listOf("Ratio, proportion & fourth/mean/third proportional", "Componendo-dividendo theorem", "Joint variation & k-method proofs")),
        SyllabusChapter("c10_mth_19", "c10_mathematics", 19, "Matrices and Determinants", "Operations, determinant, adjoint, inverse, Cramer's rule", "Section C Core",
            listOf("Types, addition & multiplication of matrices", "2×2 & 3×3 determinants & singular matrices", "Inverse matrix & solving linear systems (Cramer's rule)")),
        SyllabusChapter("c10_mth_20", "c10_mathematics", 20, "Theory of Quadratic Equations", "Discriminant, cube roots of unity, sum/product of roots", "High Yield",
            listOf("Discriminant & nature of roots", "Cube roots of unity (1, ω, ω²)", "Symmetric functions of roots & synthetic division")),
        SyllabusChapter("c10_mth_21", "c10_mathematics", 21, "Partial Fractions", "Proper/improper, linear, repeated & quadratic denominators", "Section C Core",
            listOf("Distinct linear factors", "Repeated linear factors", "Irreducible quadratic factors")),
        SyllabusChapter("c10_mth_22", "c10_mathematics", 22, "Basic Statistics", "Grouped data, mean, median, mode, variance, SD", "High Yield",
            listOf("Frequency distributions & histograms", "Arithmetic mean, geometric mean, harmonic mean", "Median, mode, range, variance & standard deviation")),
        SyllabusChapter("c10_mth_23", "c10_mathematics", 23, "Pythagoras' Theorem", "Statement, proof & converse with right triangles", "Section C Core",
            listOf("Pythagoras' theorem proof & riders", "Converse of Pythagoras' theorem")),
        SyllabusChapter("c10_mth_24", "c10_mathematics", 24, "Ratio and Proportion (Geometry)", "Basic proportionality theorem & similar triangles", "High Yield",
            listOf("Line parallel to triangle side theorem", "Similar triangles & area ratios")),
        SyllabusChapter("c10_mth_25", "c10_mathematics", 25, "Chords of a Circle", "Perpendicular from center, equal chords equidistant", "Section C Core",
            listOf("Perpendicular bisector of chord passes through center", "Equal chords & equidistant theorems")),
        SyllabusChapter("c10_mth_26", "c10_mathematics", 26, "Tangents of a Circle", "Tangent perpendicular to radius, two tangents equal", "Section C Core",
            listOf("Radius-tangent perpendicularity", "Equal lengths of tangents from external point")),
        SyllabusChapter("c10_mth_27", "c10_mathematics", 27, "Chords and Arcs", "Equal arcs subtend equal chords & central angles", "High Yield",
            listOf("Congruent arcs & chords theorems", "Application problems")),
        SyllabusChapter("c10_mth_28", "c10_mathematics", 28, "Angle in a Segment of a Circle", "Central angle double inscribed, cyclic quadrilateral", "Section C Core",
            listOf("Central angle = 2 × inscribed angle", "Angle in semicircle = 90°", "Opposite angles of cyclic quadrilateral = 180°")),
        SyllabusChapter("c10_mth_29", "c10_mathematics", 29, "Practical Geometry — Circles", "Circumcircle, incircle, escribed circle, tangents", "High Yield",
            listOf("Finding center & drawing tangents to circles", "Circumscribed, inscribed & escribed circles")),
        SyllabusChapter("c10_mth_30", "c10_mathematics", 30, "Introduction to Trigonometry", "Radian/degree, trig ratios, identities, heights & distances", "Section C Core",
            listOf("Degrees, radians & arc length l = rθ", "Trigonometric ratios of 30°, 45°, 60°", "Fundamental identities & angles of elevation/depression")),

        // Computer Science (7 Chapters — C++ Curriculum)
        SyllabusChapter("c10_csc_01", "c10_computer", 1, "Problem Solving & Algorithm Designing", "Steps, algorithms, flowchart symbols, trace tables", "High Yield",
            listOf("Problem definition & analysis", "Writing algorithms & pseudocode", "Flowchart symbols & loops")),
        SyllabusChapter("c10_csc_02", "c10_computer", 2, "Basics of Programming in C++", "IDE, headers, variables, data types, constants, operators", "High Yield",
            listOf("Structure of a C++ program & comments", "Identifiers, keywords & data types (int, float, char, string)", "Arithmetic, relational, logical & assignment operators")),
        SyllabusChapter("c10_csc_03", "c10_computer", 3, "Input / Output Handling in C++", "cout, cin, escape sequences, manipulators", "Standard",
            listOf("cout << and cin >> streams", "Escape sequences (\\n, \\t, \\\") & endl", "Formatting output & getch()")),
        SyllabusChapter("c10_csc_04", "c10_computer", 4, "Control Structure", "if/else, switch, for, while, do-while, break/continue", "Section C Core",
            listOf("Decision statements: if, if-else, nested if, switch-case", "Loops: for, while, do-while", "Nested loops, break & continue")),
        SyllabusChapter("c10_csc_05", "c10_computer", 5, "Functions", "Built-in, user-defined, prototypes, parameters, return values", "Section C Core",
            listOf("Function declaration, definition & call", "Pass by value vs pass by reference", "Local vs global variable scope")),
        SyllabusChapter("c10_csc_06", "c10_computer", 6, "Arrays in C++", "1D & 2D arrays, initialization, searching, sorting", "High Yield",
            listOf("Declaring & accessing 1D arrays", "Traversing arrays with for loops", "Finding min/max, sum & basic searching")),
        SyllabusChapter("c10_csc_07", "c10_computer", 7, "Digital Logic & Design Basics", "Number systems, binary arithmetic, truth tables, Boolean gates", "Standard",
            listOf("Binary, decimal, octal & hexadecimal conversions", "AND, OR, NOT, NAND, NOR gates & truth tables")),

        // General Science (6 Chapters — Class 10)
        SyllabusChapter("c10_gsc_01", "c10_gen_science", 1, "Energy", "Forms, conversions, conservation, solar/hydro/wind/nuclear", "High Yield",
            listOf("Renewable vs non-renewable sources", "Energy conservation & power stations in Pakistan")),
        SyllabusChapter("c10_gsc_02", "c10_gen_science", 2, "Current Electricity", "Voltage, current, resistance, home wiring, safety", "Section C Core",
            listOf("Ohm's law & simple circuits", "Fuses, circuit breakers, earthing & energy saving")),
        SyllabusChapter("c10_gsc_03", "c10_gen_science", 3, "Atomic Structure & Radioactivity", "Atoms, isotopes, nuclear power, radiation uses", "High Yield",
            listOf("Subatomic particles & atomic number", "Nuclear energy pros, cons & medical uses")),
        SyllabusChapter("c10_gsc_04", "c10_gen_science", 4, "Modern Technology & IT", "Laser, fiber optics, satellite, computers, internet", "Standard",
            listOf("Lasers & optical fibers", "Computers, internet & modern medical imaging")),
        SyllabusChapter("c10_gsc_05", "c10_gen_science", 5, "Space & Astronomy", "Solar system, satellites, rockets, Pakistan's space program", "Standard",
            listOf("Planets, stars, galaxies & eclipses", "Artificial satellites & SUPARCO")),
        SyllabusChapter("c10_gsc_06", "c10_gen_science", 6, "Environmental Challenges", "Climate change, population growth, clean energy", "High Yield",
            listOf("Greenhouse gases & global warming", "Sustainable development solutions")),

        // General Mathematics (9 Units — Class 10)
        SyllabusChapter("c10_gmt_01", "c10_gen_math", 1, "Algebraic Formulas & Applications", "Square/cube identities, rational expressions, surds", "High Yield",
            listOf("Standard algebraic formulas & evaluation", "Surds & rationalization")),
        SyllabusChapter("c10_gmt_02", "c10_gen_math", 2, "Factorization", "Grouping, quadratics, remainder theorem", "High Yield",
            listOf("Common factors & splitting middle term", "Factor & remainder theorems")),
        SyllabusChapter("c10_gmt_03", "c10_gen_math", 3, "Algebraic Manipulation", "HCF, LCM, square roots", "Standard",
            listOf("HCF & LCM of polynomials", "Square root by factorization & division")),
        SyllabusChapter("c10_gmt_04", "c10_gen_math", 4, "Linear Equations & Inequalities", "Word problems, absolute value, number line", "High Yield",
            listOf("One-variable & radical equations", "Linear inequalities & graphing")),
        SyllabusChapter("c10_gmt_05", "c10_gen_math", 5, "Quadratic Equations", "Factorization, completing square, formula", "Section C Core",
            listOf("Three methods of solving quadratics", "Real-life word problems")),
        SyllabusChapter("c10_gmt_06", "c10_gen_math", 6, "Matrices and Determinants", "Operations, inverse, Cramer's rule", "Section C Core",
            listOf("Matrix addition/multiplication", "2×2 determinants & solving linear systems")),
        SyllabusChapter("c10_gmt_07", "c10_gen_math", 7, "Fundamentals of Geometry", "Angles, triangles, polygons, circles", "High Yield",
            listOf("Parallel lines, angle sums & properties", "Perimeter & area formulas")),
        SyllabusChapter("c10_gmt_08", "c10_gen_math", 8, "Practical Geometry", "Triangles, quadrilaterals & circle tangents", "High Yield",
            listOf("Constructing triangles, rectangles & circles")),
        SyllabusChapter("c10_gmt_09", "c10_gen_math", 9, "Areas & Volumes", "Pythagoras theorem, prism, cylinder, cone, sphere", "Section C Core",
            listOf("Pythagoras problems", "Surface area & volume of 3D solids")),

        // Civics (5 Chapters — Class 10)
        SyllabusChapter("c10_civ_01", "c10_civics", 1, "Ideology & Two-Nation Theory", "Objectives, Sir Syed, Iqbal, Quaid-e-Azam", "High Yield",
            listOf("Ideological foundations of Pakistan", "Role of Muslim reformers")),
        SyllabusChapter("c10_civ_02", "c10_civics", 2, "Constitutional History of Pakistan", "1949 Objectives Resolution, 1956, 1962 & 1973 Constitutions", "Section C Core",
            listOf("Salient features of 1956 & 1962", "Islamic & federal features of 1973 Constitution")),
        SyllabusChapter("c10_civ_03", "c10_civics", 3, "Federal & Provincial Government", "Parliament, PM, President, Judiciary, Local Bodies", "Section C Core",
            listOf("National Assembly & Senate roles", "Supreme Court & provincial administration")),
        SyllabusChapter("c10_civ_04", "c10_civics", 4, "Foreign Policy of Pakistan", "Neighbors, OIC, China, US, Kashmir issue", "High Yield",
            listOf("Core principles of foreign policy", "Relations with China, Saudi Arabia, Iran, Turkey")),
        SyllabusChapter("c10_civ_05", "c10_civics", 5, "International Organizations", "United Nations, WHO, UNESCO, UNICEF, OIC, SAARC", "High Yield",
            listOf("UN organs (General Assembly, Security Council)", "Pakistan's peacekeeping & OIC role")),

        // English (14 Units — Class 10)
        SyllabusChapter("c10_eng_01", "c10_english", 1, "Unit 1: The Voice of God (Poem)", "Louis I. Newman — humility, serving humanity", "High Yield",
            listOf("Central idea & stanza explanation", "Vocabulary & poetic message")),
        SyllabusChapter("c10_eng_02", "c10_english", 2, "Unit 2: The Wise Caliph", "Haroon-ur-Rashid, justice, wisdom, truthfulness", "Section C Core",
            listOf("Story plot & beggar's false claim", "Character sketch of Caliph & moral")),
        SyllabusChapter("c10_eng_03", "c10_english", 3, "Unit 3: Professions & Dignity of Work", "Choosing right career, respect for all labor", "Standard",
            listOf("Teaching, engineering, farming & crafts", "Short Qs & summary")),
        SyllabusChapter("c10_eng_04", "c10_english", 4, "Unit 4: Little Things (Poem)", "Julia A. Carney — small kindnesses, humble deeds", "High Yield",
            listOf("Stanza paraphrase & imagery", "Central idea & rhyming scheme")),
        SyllabusChapter("c10_eng_05", "c10_english", 5, "Unit 5: A Visit / Social Responsibility", "Civic awareness, public cleanliness, teamwork", "Standard",
            listOf("Key ideas & vocabulary exercises")),
        SyllabusChapter("c10_eng_06", "c10_english", 6, "Unit 6: King Faisal & Muslim Unity", "Leadership, service to Islam, modernization", "High Yield",
            listOf("Key achievements & vision", "Short answers & comprehension")),
        SyllabusChapter("c10_eng_07", "c10_english", 7, "Unit 7: From a Railway Carriage (Poem)", "R.L. Stevenson — rhythm, vivid motion imagery", "High Yield",
            listOf("Imagery, simile & sound effects", "Central idea & Qs")),
        SyllabusChapter("c10_eng_08", "c10_english", 8, "Unit 8: Youth, Media & Digital Ethics", "Responsible online behavior, critical thinking", "High Yield",
            listOf("Pros/cons of social media", "Essay & discussion points")),
        SyllabusChapter("c10_eng_09", "c10_english", 9, "Unit 9: The Man Who Wins (Poem)", "Walter D. Wintle — mindset, confidence, perseverance", "High Yield",
            listOf("Key stanza themes & self-belief", "Central idea")),
        SyllabusChapter("c10_eng_10", "c10_english", 10, "Unit 10: A Village Fair / Cultural Heritage", "Sindhi traditions, crafts, unity & celebration", "Standard",
            listOf("Descriptive vocabulary & short answers")),
        SyllabusChapter("c10_eng_11", "c10_english", 11, "Grammar: Tenses, Voice & Narration", "Active/passive, direct/indirect, articles, prepositions", "High Yield",
            listOf("Tense transformations & error correction", "Narration rules for all sentence types")),
        SyllabusChapter("c10_eng_12", "c10_english", 12, "Grammar: Clauses, Conditionals & Idioms", "If-clauses (0/1/2/3), pair of words, punctuation", "High Yield",
            listOf("Conditional structures", "Punctuation, synonyms & idioms")),
        SyllabusChapter("c10_eng_13", "c10_english", 13, "Writing: Essays, Letters & Applications", "Editorial letters, job/college apps, persuasive essays", "Section C Core",
            listOf("250-word essays with outlines", "Formal letter/application formats")),
        SyllabusChapter("c10_eng_14", "c10_english", 14, "Writing: Precis, Comprehension & Translation", "Unseen passages, summaries, Urdu-to-English", "High Yield",
            listOf("Summary writing (1/3rd length)", "Translation & story/dialogue writing")),

        // Urdu (16 Units — Class 10)
        SyllabusChapter("c10_urd_01", "c10_urdu", 1, "Nasr: Uswa-e-Hasana & Islamic Prose", "Prophetic teachings, patience, honesty & khulasa", "High Yield",
            listOf("Author intro, summary & sayaq-o-sabaq")),
        SyllabusChapter("c10_urd_02", "c10_urdu", 2, "Nasr: Classical Essays (Sir Syed / Hali)", "Reform, education, national progress", "Section C Core",
            listOf("Tashreeh of selected paragraphs", "Main ideas & short Qs")),
        SyllabusChapter("c10_urd_03", "c10_urdu", 3, "Nasr: Historical & Biographical Sketches", "Allama Iqbal, Quaid-e-Azam, Sindhi heroes", "High Yield",
            listOf("Key life events & literary style")),
        SyllabusChapter("c10_urd_04", "c10_urdu", 4, "Nasr: Afsana Selections (Premchand / Qasmi)", "Plot, themes, rural society & character sketches", "Section C Core",
            listOf("Khulasa & character analysis")),
        SyllabusChapter("c10_urd_05", "c10_urdu", 5, "Nasr: Nasri Mizah & Humorous Essays", "Wit, social satire, vocabulary & idioms", "High Yield",
            listOf("Author humor & key passages")),
        SyllabusChapter("c10_urd_06", "c10_urdu", 6, "Nasr: Safarnama & Letters (Ghalib)", "Travelogue & epistolary style", "Standard",
            listOf("Descriptive prose & historical context")),
        SyllabusChapter("c10_urd_07", "c10_urdu", 7, "Nasr: Science, Environment & Civic Lessons", "Modern progress, cleanliness & responsibility", "Standard",
            listOf("Comprehension, MCQs & summary")),
        SyllabusChapter("c10_urd_08", "c10_urdu", 8, "Nazm: Hamd", "Praise of Almighty Allah, markazi khayal & tashreeh", "High Yield",
            listOf("Band tashreeh & central theme")),
        SyllabusChapter("c10_urd_09", "c10_urdu", 9, "Nazm: Naat", "Praise of Holy Prophet (PBUH), devotion", "High Yield",
            listOf("Poet bio & couplet explanation")),
        SyllabusChapter("c10_urd_10", "c10_urdu", 10, "Nazm: Allama Iqbal & National Poems", "Youth inspiration, unity & selfhood", "Section C Core",
            listOf("Tashreeh & markazi khayal")),
        SyllabusChapter("c10_urd_11", "c10_urdu", 11, "Nazm: Social & Moral Verse (Hali / Akbar)", "Satire, reform & poetic message", "Standard",
            listOf("Stanza meaning & literary devices")),
        SyllabusChapter("c10_urd_12", "c10_urdu", 12, "Ghazal: Mir Taqi Mir & Dard", "Classical lyricism, mystical depth", "High Yield",
            listOf("Couplet tashreeh, radif & qafia")),
        SyllabusChapter("c10_urd_13", "c10_urdu", 13, "Ghazal: Mirza Ghalib & Momin", "Philosophical imagery & metaphors", "Section C Core",
            listOf("Detailed ashaar tashreeh")),
        SyllabusChapter("c10_urd_14", "c10_urdu", 14, "Ghazal: Hasrat Mohani & Modern Poets", "Diction, patriotic & romantic notes", "High Yield",
            listOf("Selected couplet explanations & MCQs")),
        SyllabusChapter("c10_urd_15", "c10_urdu", 15, "Qawaid: Muhawraat, Zarb-ul-Misl & Figures", "Idioms, proverbs, tashbeeh, istiarah, tafriq", "High Yield",
            listOf("Idioms in sentences", "Synonyms, antonyms, plurals & poetic devices")),
        SyllabusChapter("c10_urd_16", "c10_urdu", 16, "Insha: Mazmoon, Darkhwast, Khat & Talkhees", "Board essay, application, letter, precis, dialogue", "Section C Core",
            listOf("Essay with couplets & headings", "Formal application & personal letter", "Precis summary & dialogue")),

        // Pakistan Studies (11 Chapters — STBB Class 10 / Combined Matric)
        SyllabusChapter("c10_pst_01", "c10_pak_studies", 1, "Ideological Basis of Pakistan", "Two-Nation Theory, Islam & democracy, Sir Syed, Iqbal, Jinnah", "Section C Core",
            listOf("Meaning & significance of Ideology", "Sources of Islamic ideology", "Statements of Allama Iqbal & Quaid-e-Azam")),
        SyllabusChapter("c10_pst_02", "c10_pak_studies", 2, "Formation of Pakistan (1857–1947)", "Aligarh, Simla, Muslim League, Lahore Resolution, 3rd June Plan", "Section C Core",
            listOf("War of Independence 1857 & Aligarh Movement", "Partition of Bengal, Lucknow Pact, Khilafat Movement", "14 Points of Jinnah & Allahabad Address 1930", "Lahore Resolution 1940, Cripps/Cabinet Mission & Independence")),
        SyllabusChapter("c10_pst_03", "c10_pak_studies", 3, "Constitutional Development in Pakistan", "Objectives Resolution, 1956, 1962 & 1973 Constitutions", "High Yield",
            listOf("Objectives Resolution 1949", "Salient features of 1956 & 1962 Constitutions", "1973 Constitution: Islamic & federal provisions")),
        SyllabusChapter("c10_pst_04", "c10_pak_studies", 4, "Land and Climate of Pakistan", "Location, mountains, plains, plateaus, deserts, rivers & seasons", "High Yield",
            listOf("Strategic location & borders", "Mountains (Himalayas, Karakoram, Hindu Kush)", "Indus plain, plateaus, deserts & coastal belt", "Climate regions & effects on life")),
        SyllabusChapter("c10_pst_05", "c10_pak_studies", 5, "Resources of Pakistan", "Soil, forests, water/dams, minerals, energy & crops", "High Yield",
            listOf("Mineral resources (salt, coal, gas, marble, gypsum)", "Major crops: wheat, rice, cotton, sugarcane", "Irrigation: canals, barrages, Tarbela & Mangla dams")),
        SyllabusChapter("c10_pst_06", "c10_pak_studies", 6, "Industrial Development in Pakistan", "Cotton, sugar, cement, steel, cottage industries, CPEC", "Section C Core",
            listOf("Major industries & locations", "Cottage & small-scale industries", "Industrial problems & trade routes")),
        SyllabusChapter("c10_pst_07", "c10_pak_studies", 7, "Population of Pakistan", "Density, census, literacy, rural/urban migration, problems", "Standard",
            listOf("Population growth & distribution", "Unemployment, literacy & health indicators")),
        SyllabusChapter("c10_pst_08", "c10_pak_studies", 8, "Culture & Languages of Pakistan", "Heritage, festivals, arts, Urdu, Sindhi, Punjabi, Pashto, Balochi", "High Yield",
            listOf("Salient features of Pakistani culture", "Ancient sites: Mohenjo-daro, Harappa, Taxila", "National & regional languages literature")),
        SyllabusChapter("c10_pst_09", "c10_pak_studies", 9, "Education in Pakistan", "Primary to higher, technical education, literacy challenges", "Standard",
            listOf("Tiers of education system", "Problems & reforms for quality education")),
        SyllabusChapter("c10_pst_10", "c10_pak_studies", 10, "Pakistan — A Welfare State", "Social justice, equality, fundamental rights, poverty alleviation", "High Yield",
            listOf("Islamic welfare state principles", "Role of citizens & government")),
        SyllabusChapter("c10_pst_11", "c10_pak_studies", 11, "Urban Life & Civic Problems", "Karachi urbanization, transport, sanitation, environment", "Standard",
            listOf("Growth of major cities", "Civic challenges & sustainable planning")),

        // Sindhi (10 Units — Class 10)
        SyllabusChapter("c10_snd_01", "c10_sindhi", 1, "Hamd & Naat (Poetry)", "Devotional poetry, meanings & markazi khayal", "High Yield",
            listOf("Stanza explanations & vocabulary")),
        SyllabusChapter("c10_snd_02", "c10_sindhi", 2, "Shah Abdul Latif Bhittai (Advanced)", "Prescribed Surrs, folk wisdom & tashreeh", "Section C Core",
            listOf("Detailed bait explanations & poet theme")),
        SyllabusChapter("c10_snd_03", "c10_sindhi", 3, "Sachal Sarmast & Classical Poets", "Tolerance, unity & Sindhi poetic heritage", "High Yield",
            listOf("Poetic imagery & central idea")),
        SyllabusChapter("c10_snd_04", "c10_sindhi", 4, "Modern Sindhi Verse & Nazms", "Contemporary poets, patriotism & nature", "High Yield",
            listOf("Themes, rhyme & tashreeh")),
        SyllabusChapter("c10_snd_05", "c10_sindhi", 5, "Prose: Historical & Islamic Lessons", "Seerat, justice, national service & summary", "High Yield",
            listOf("Lesson summaries & short questions")),
        SyllabusChapter("c10_snd_06", "c10_sindhi", 6, "Prose: Literature & Cultural Icons", "Sindhi scholars, authors & reformers", "Section C Core",
            listOf("Author bio & contributions")),
        SyllabusChapter("c10_snd_07", "c10_sindhi", 7, "Prose: Essays & Short Stories", "Moral themes, dialogue & social values", "Standard",
            listOf("Plot summary & vocabulary")),
        SyllabusChapter("c10_snd_08", "c10_sindhi", 8, "Grammar: Syntax, Idioms & Proverbs", "Tenses, singular/plural, synonyms, antonyms", "High Yield",
            listOf("Sentence correction & idioms in use")),
        SyllabusChapter("c10_snd_09", "c10_sindhi", 9, "Composition: Essays & Formal Letters", "Board essays, applications & personal letters", "Section C Core",
            listOf("Essay outlines & formal formats")),
        SyllabusChapter("c10_snd_10", "c10_sindhi", 10, "Translation & Comprehension", "Sindhi-Urdu/English passages & unseen Qs", "High Yield",
            listOf("Accurate translation & reading Q&A"))
    )
}
