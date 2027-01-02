package com.example.data

import com.example.model.AcademicClass
import com.example.model.ExamGroup
import com.example.model.PaperSectionDetail
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter

object Class12Catalog {
    private val all12Groups = setOf(
        ExamGroup.PRE_ENGINEERING,
        ExamGroup.PRE_MEDICAL,
        ExamGroup.COMPUTER_SCIENCE,
        ExamGroup.COMMERCE,
        ExamGroup.HUMANITIES
    )
    private val sci12Groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.PRE_MEDICAL, ExamGroup.COMPUTER_SCIENCE)

    val subjects: List<SubjectInfo> = listOf(
        SubjectInfo(
            id = "c12_physics", name = "Physics", shortName = "PHY",
            totalMarks = 85, practicalMarks = 15, durationMinutes = 180, mcqCount = 17,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "Thermodynamics, magnetism, AC, electronics, quantum & nuclear physics."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 (4 marks each)", "Concise derivations, reasons, logic gates & numericals."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 (16 marks each)", "Carnot cycle, Faraday/Ampere laws, RLC circuit, photoelectric & Bohr atom."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Meter bridge, galvanometer, diode/transistor curves & viva.")
            ),
            examTip = "Draw neat labeled circuit/energy-level diagrams and box SI units in every numerical.",
            groups = sci12Groups, academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_chemistry", name = "Chemistry", shortName = "CHM",
            totalMarks = 85, practicalMarks = 15, durationMinutes = 180, mcqCount = 17,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "s/p/d blocks, IUPAC names, reaction mechanisms, polymers & spectra."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 (4 marks each)", "Distinguishing tests, conversions, balanced equations & reasons."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 (16 marks each)", "SN1/SN2, electrophilic substitution, aldehydes/carboxylic acids & periodic trends."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Functional group tests, organic synthesis & salt analysis.")
            ),
            examTip = "Write reagents & reaction conditions clearly above the arrow in organic conversions.",
            groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.PRE_MEDICAL), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_mathematics", name = "Mathematics", shortName = "MTH",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Limits, derivatives, integrals, straight line, circle & conics."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 10 of 15 (4 marks each)", "Chain rule, integration by parts, line/circle equations & tangent slopes."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 5 of 8 (8 marks each)", "Maxima/minima, definite integrals/area, parabola/ellipse/hyperbola proofs.")
            ),
            examTip = "Always include + C in indefinite integrals and clearly check domain/limits.",
            groups = setOf(ExamGroup.PRE_ENGINEERING, ExamGroup.COMPUTER_SCIENCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_biology", name = "Biology", shortName = "BIO",
            totalMarks = 85, practicalMarks = 15, durationMinutes = 180, mcqCount = 17,
            paperPattern = "Sec A: 17 MCQs (17) · Sec B: Short Qs (36) · Sec C: Detailed Qs (32)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 17, 20, "Attempt all 17 MCQs", "Nephron, skeleton, neurons, hormones, DNA, genetics & ecology."),
                PaperSectionDetail("Section B — Short Answers", 36, 90, "Attempt any 9 of 14 (4 marks each)", "Comparisons, mechanisms, hormonal disorders & short diagrams."),
                PaperSectionDetail("Section C — Detailed Answers", 32, 60, "Attempt any 2 of 3 (16 marks each)", "Nerve impulse, muscle contraction, DNA replication, Mendel/Hardy-Weinberg."),
                PaperSectionDetail("Practical / Viva", 15, 180, "Board practical exam", "Physiology, anatomy slides, dissection/models & viva.")
            ),
            examTip = "Pair pathways (nerve impulse, menstrual cycle, transcription) with clean flowcharts.",
            groups = setOf(ExamGroup.PRE_MEDICAL), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_computer", name = "Computer Science", shortName = "CSC",
            totalMarks = 75, practicalMarks = 25, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "OOP, Python/C++, SQL queries, GUI, testing & cybersecurity."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Algorithms, code tracing, SQL commands & testing types."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 3 of 5 (10 marks each)", "OOP design, normalization, SQL joins & SDLC/testing."),
                PaperSectionDetail("Practical / Viva", 25, 180, "Board practical exam", "Programming lab, SQL database project & viva.")
            ),
            examTip = "Practice writing clean SQL queries (SELECT, WHERE, GROUP BY, JOIN) and OOP classes.",
            groups = setOf(ExamGroup.COMPUTER_SCIENCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_accounting", name = "Accounting-II", shortName = "ACC",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Problems (40) · Sec C: Long Problems (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Partnership deed, goodwill, shares, debentures & single entry."),
                PaperSectionDetail("Section B — Short Problems", 40, 80, "Attempt any 4 of 6 (10 marks each)", "Profit distribution, admission ratios, share issue & receipts/payments."),
                PaperSectionDetail("Section C — Long Problems", 40, 70, "Attempt any 2 of 3 (20 marks each)", "Dissolution, single entry statement of affairs, retained earnings.")
            ),
            examTip = "Double-check profit-sharing ratio adjustments and narrations on every journal entry.",
            groups = setOf(ExamGroup.COMMERCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_banking", name = "Principles of Banking", shortName = "BNK",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "SBP, commercial banks, cheques, bills of exchange & e-banking."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Crossing of cheques, bank accounts, credit control tools."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 2 of 3 (15 marks each)", "Central Bank functions, credit creation, foreign exchange.")
            ),
            examTip = "Use structured point-wise headings for SBP vs Commercial Bank comparisons.",
            groups = setOf(ExamGroup.COMMERCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_com_geo", name = "Commercial Geography", shortName = "CGR",
            totalMarks = 75, durationMinutes = 180, mcqCount = 15,
            paperPattern = "Sec A: 15 MCQs (15) · Sec B: Short Qs (30) · Sec C: Detailed Qs (30)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 15, 20, "Attempt all 15 MCQs", "World crops, energy, industries & Pakistan economic regions."),
                PaperSectionDetail("Section B — Short Answers", 30, 80, "Attempt any 6 of 9 (5 marks each)", "Favorable conditions for wheat/rice/cotton & seaports."),
                PaperSectionDetail("Section C — Detailed Answers", 30, 70, "Attempt any 2 of 3 (15 marks each)", "Global energy/industries & Pakistan's trade routes/agriculture.")
            ),
            examTip = "Include brief climate/soil facts and top producing countries for every crop.",
            groups = setOf(ExamGroup.COMMERCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_statistics", name = "Statistics", shortName = "STA",
            totalMarks = 50, durationMinutes = 120, mcqCount = 10,
            paperPattern = "Sec A: 10 MCQs (10) · Sec B: Short Problems (20) · Sec C: Long Problems (20)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 10, 15, "Attempt all 10 MCQs", "Frequency, averages, dispersion, index numbers & probability."),
                PaperSectionDetail("Section B — Short Problems", 20, 55, "Attempt any 4 of 6 (5 marks each)", "Mean/median/mode, Laspeyres/Paasche index, permutations."),
                PaperSectionDetail("Section C — Long Problems", 20, 45, "Attempt any 2 of 3 (10 marks each)", "Standard deviation, grouped averages & correlation/regression.")
            ),
            examTip = "Always draw neat column tables (x, f, fx, fx²) and verify summation totals.",
            groups = setOf(ExamGroup.COMMERCE), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_civics", name = "Civics-II", shortName = "CIV",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Pakistan politics, 1973 Constitution, UN, OIC & local govt."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 (5 marks each)", "Parliament powers, amendments & foreign policy aims."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 (20 marks each)", "Essays on constitutional milestones & international bodies.")
            ),
            examTip = "Quote constitutional articles and milestone dates accurately.",
            groups = setOf(ExamGroup.HUMANITIES), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_economics", name = "Economics-II", shortName = "ECO",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "National income, money, public finance & Pakistan economy."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 (5 marks each)", "GDP vs GNP, inflation, taxes, zakat & balance of payments."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 (20 marks each)", "Keynesian theory, central banking & Pakistan agriculture/industry.")
            ),
            examTip = "Combine economic definitions with concise diagrams and Pakistan data points.",
            groups = setOf(ExamGroup.HUMANITIES), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_sociology", name = "Sociology-II", shortName = "SOC",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Social institutions, stratification, control & Pakistan issues."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 (5 marks each)", "Class vs caste, poverty, urbanization & crime."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 (20 marks each)", "Social problems in Pakistan & rural/urban community essays.")
            ),
            examTip = "Support every point with practical Karachi/Pakistan social examples.",
            groups = setOf(ExamGroup.HUMANITIES), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_education", name = "Education-II", shortName = "EDU",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Short Qs (40) · Sec C: Detailed Qs (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Muslim education history, policies, psychology & evaluation."),
                PaperSectionDetail("Section B — Short Answers", 40, 85, "Attempt any 8 of 12 (5 marks each)", "Aligarh/Deoband movements, assessment & guidance."),
                PaperSectionDetail("Section C — Detailed Answers", 40, 65, "Attempt any 2 of 3 (20 marks each)", "Educational policies in Pakistan & teacher training.")
            ),
            examTip = "Highlight key scholars (Imam Ghazali, Ibn Khaldun, Sir Syed) inside long answers.",
            groups = setOf(ExamGroup.HUMANITIES), academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_english", name = "English-II", shortName = "ENG",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Prose/Poetry/Novel (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Prose, poetry, novel facts, idioms & grammar."),
                PaperSectionDetail("Section B — Short Qs & Grammar", 40, 75, "Textbook/novel short Qs, narration, voice & idioms", "Quote key themes and characters accurately."),
                PaperSectionDetail("Section C — Composition", 40, 75, "Essay, Letter/App, Comprehension & Character Sketch", "Strong thesis & neat paragraphing.")
            ),
            examTip = "Use the English Writing tab for AI grading on Essays, Letters & Character Sketches!",
            groups = all12Groups, academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_urdu", name = "Urdu-II", shortName = "URD",
            totalMarks = 100, durationMinutes = 180, mcqCount = 20,
            paperPattern = "Sec A: 20 MCQs (20) · Sec B: Tashreeh & Short Qs (40) · Sec C: Composition (40)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 20, 20, "Attempt all 20 MCQs", "Authors, poets, grammar, literary terms & idioms."),
                PaperSectionDetail("Section B — Tashreeh & Short Qs", 40, 80, "Prose/nazm/ghazal tashreeh & short Qs", "Mention author/poet intro & context."),
                PaperSectionDetail("Section C — Composition", 40, 70, "Khulasa, Mazmoon, Darkhwast/Khat", "Include apt couplets & neat headings.")
            ),
            examTip = "Always underline author/poet names and poetic references.",
            groups = all12Groups, academicClass = AcademicClass.CLASS_12
        ),
        SubjectInfo(
            id = "c12_pak_studies", name = "Pakistan Studies", shortName = "PST",
            totalMarks = 50, durationMinutes = 120, mcqCount = 10,
            paperPattern = "Sec A: 10 MCQs (10) · Sec B: Short Qs (20) · Sec C: Detailed Qs (20)",
            sections = listOf(
                PaperSectionDetail("Section A — MCQs", 10, 15, "Attempt all 10 MCQs", "Ideology, constitutions, geography, languages & foreign policy."),
                PaperSectionDetail("Section B — Short Answers", 20, 50, "Attempt any 4 of 6 (5 marks each)", "Dates, rivers, resources & regional languages."),
                PaperSectionDetail("Section C — Detailed Answers", 20, 50, "Attempt any 2 of 3 (10 marks each)", "Establishment, Islamic democratic state, economy & foreign policy.")
            ),
            examTip = "Cite exact dates, constitutional provisions, and UN/OIC treaties clearly.",
            groups = all12Groups, academicClass = AcademicClass.CLASS_12
        )
    )

    val chapters: List<SyllabusChapter> = listOf(
        // Physics XII (14 Units: 15–28)
        SyllabusChapter("c12_phy_15", "c12_physics", 15, "Molecular Theory of Gases", "Kinetic theory, pressure of gas, RMS speed, equipartition", "Numerical Heavy",
            listOf("Assumptions of KMT", "Derivation of gas pressure P = ⅓ρ<v²>", "Absolute temperature & average KE", "RMS speed & internal energy of monatomic gas")),
        SyllabusChapter("c12_phy_16", "c12_physics", 16, "First Law of Thermodynamics", "Internal energy, work, isothermal/adiabatic/isobaric/isochoric, Cp-Cv", "Section C Core",
            listOf("Thermodynamic system, work W = PΔV", "First law ΔQ = ΔU + ΔW", "Isochoric, isobaric, isothermal & adiabatic processes", "Molar specific heats Cp & Cv (Cp − Cv = R)")),
        SyllabusChapter("c12_phy_17", "c12_physics", 17, "Second Law of Thermodynamics", "Heat engine, Carnot cycle, entropy, refrigerator, Kelvin/Clausius", "Section C Core",
            listOf("Kelvin-Planck & Clausius statements", "Heat engine & thermal efficiency", "Carnot engine cycle & η = 1 − T₂/T₁", "Entropy change ΔS = ΔQ/T & heat death")),
        SyllabusChapter("c12_phy_18", "c12_physics", 18, "Magnetic Fields", "Magnetic flux, Lorentz force, Ampere's law, solenoid, galvanometer", "Section C Core",
            listOf("Force on current-carrying wire & moving charge (qvB sinθ)", "e/m ratio of electron determination", "Ampere's law & field of solenoid/toroid", "Torque on coil & moving-coil galvanometer", "Conversion into ammeter & voltmeter")),
        SyllabusChapter("c12_phy_19", "c12_physics", 19, "Electromagnetic Induction", "Faraday's law, Lenz's law, motional EMF, self/mutual, AC generator", "High Yield",
            listOf("Faraday's & Lenz's laws", "Motional EMF (ε = vBL sinθ)", "Self-inductance & mutual inductance", "Energy stored in inductor (½LI²)", "AC generator & step-up/down transformer")),
        SyllabusChapter("c12_phy_20", "c12_physics", 20, "Alternating Current", "RMS values, R/L/C circuits, impedance, resonance, power factor", "Numerical Heavy",
            listOf("Peak, average & RMS current/voltage", "Reactance of inductor (XL = ωL) & capacitor (XC = 1/ωC)", "Series RLC impedance & phase angle", "Resonance frequency & power factor (cos φ)", "Maxwell's EM waves & radio transmission")),
        SyllabusChapter("c12_phy_21", "c12_physics", 21, "Physics of Solids", "Stress-strain, elasticity, band theory, semiconductors, superconductors", "Standard",
            listOf("Crystalline, amorphous & polymeric solids", "Elastic/plastic deformation & strain energy", "Energy bands: conductors, insulators, semiconductors", "Hysteresis loop & superconductivity")),
        SyllabusChapter("c12_phy_22", "c12_physics", 22, "Solid State Electronics", "p-n junction, rectification, transistors, op-amp", "High Yield",
            listOf("Intrinsic & extrinsic (p/n-type) semiconductors", "p-n junction forward/reverse bias & diode characteristics", "Half-wave & full-wave rectification", "Transistor (NPN/PNP) as amplifier & switch", "Operational amplifier (inverting/non-inverting)")),
        SyllabusChapter("c12_phy_23", "c12_physics", 23, "Digital Electronics", "Binary logic, gates, Boolean algebra, De Morgan, flip-flops", "High Yield",
            listOf("Logic gates: AND, OR, NOT, NAND, NOR, XOR", "Boolean identities & De Morgan's theorems", "Universal gates & combinational circuits")),
        SyllabusChapter("c12_phy_24", "c12_physics", 24, "Relativity", "Inertial frames, Einstein postulates, time dilation, length contraction, E=mc²", "Numerical Heavy",
            listOf("Special relativity postulates", "Time dilation & twin paradox", "Length contraction & relativistic mass", "Mass-energy equivalence E = mc²")),
        SyllabusChapter("c12_phy_25", "c12_physics", 25, "Quantum Physics", "Blackbody radiation, Planck, photoelectric, Compton, de Broglie, uncertainty", "Section C Core",
            listOf("Blackbody spectrum, Wien's & Stefan's laws", "Planck's quantum theory & photons", "Photoelectric effect & Einstein's equation", "Compton scattering & pair production/annihilation", "de Broglie wavelength & Heisenberg uncertainty")),
        SyllabusChapter("c12_phy_26", "c12_physics", 26, "Atomic Physics", "Hydrogen spectrum, Bohr model, X-rays, laser", "Section C Core",
            listOf("Lyman, Balmer, Paschen, Brackett & Pfund series", "Bohr's quantized radii & energy levels", "Inner-shell transitions & X-ray production", "Laser: population inversion & stimulated emission")),
        SyllabusChapter("c12_phy_27", "c12_physics", 27, "Nuclear Physics", "Mass defect, binding energy, decay law, half-life, fission/fusion, detectors", "High Yield",
            listOf("Isotopes, mass defect & binding energy per nucleon", "Radioactive decay law & half-life", "GM counter & Wilson cloud chamber", "Nuclear fission, reactor, fusion & radiation safety")),
        SyllabusChapter("c12_phy_28", "c12_physics", 28, "Particle Physics", "Fundamental forces, quarks, leptons, hadrons, Standard Model", "Standard",
            listOf("Four fundamental forces", "Quarks, leptons, mesons, baryons & bosons", "Conservation laws & particle accelerators")),

        // Chemistry XII (13 Chapters — STBB New Edition)
        SyllabusChapter("c12_chm_01", "c12_chemistry", 1, "Chemistry of Representative Elements", "s & p block trends, oxides, Group IA/IIA/IIIA–VIIA, diagonal relation", "Section C Core",
            listOf("Atomic, physical & periodic trends across Period 3", "Alkali & alkaline earth metals reactions", "Group IIIA (Al), IVA (Si/Pb), VA (N/P), VIA (O/S) & halogens", "Flame tests & commercial preparation of NaOH/Cl₂")),
        SyllabusChapter("c12_chm_02", "c12_chemistry", 2, "Chemistry of Outer Transition (d-Block)", "Variable oxidation, color, complexes, ligands, steel, corrosion", "High Yield",
            listOf("Electronic configuration of 3d series", "Paramagnetism, catalytic activity & colored ions", "Coordination complexes, ligands & IUPAC naming", "Chemistry of Fe, Cu, Cr, Mn & corrosion protection")),
        SyllabusChapter("c12_chm_03", "c12_chemistry", 3, "Organic Compounds", "Sources, coal/petroleum, catenation, functional groups, isomerism", "High Yield",
            listOf("Fossil fuels: coal, petroleum & natural gas", "Functional groups & homologous series", "Structural & stereoisomerism (cis-trans, optical)")),
        SyllabusChapter("c12_chm_04", "c12_chemistry", 4, "Nomenclature of Organic Compounds", "IUPAC rules for alkanes, alkenes, alkynes, halides, alcohols, carbonyls", "Numerical Heavy",
            listOf("Root words, suffixes & prefixes", "Priority order of functional groups", "Naming branched & cyclic compounds")),
        SyllabusChapter("c12_chm_05", "c12_chemistry", 5, "Hydrocarbons", "Alkanes, alkenes, alkynes, benzene aromaticity, electrophilic substitution", "Section C Core",
            listOf("Free radical halogenation of alkanes", "Electrophilic addition & Markovnikov's rule (alkenes)", "Acidic nature & reactions of alkynes", "Benzene structure, resonance & orientation effects", "Friedel-Crafts, nitration, halogenation, sulfonation")),
        SyllabusChapter("c12_chm_06", "c12_chemistry", 6, "Alkyl Halides and Amines", "SN1 vs SN2, E1 vs E2, Grignard reagent, preparation/reactions of amines", "Section C Core",
            listOf("Classification & nucleophilic substitution (SN1/SN2)", "Elimination reactions (E1/E2)", "Grignard reagent (RMgX) synthetic uses", "Amines: basicity, preparation & diazonium salts")),
        SyllabusChapter("c12_chm_07", "c12_chemistry", 7, "Alcohols, Phenols and Ethers", "Lucas test, oxidation, phenol acidity, Williamson synthesis", "High Yield",
            listOf("Primary, secondary, tertiary alcohols & Lucas test", "Dehydration, oxidation & esterification", "Acidity of phenol & electrophilic ring reactions", "Preparation & cleavage of ethers")),
        SyllabusChapter("c12_chm_08", "c12_chemistry", 8, "Carbonyl Compounds I: Aldehydes & Ketones", "Nucleophilic addition, Tollens'/Fehling's, Cannizzaro, aldol", "Section C Core",
            listOf("Structure & reactivity of carbonyl group", "Addition of HCN, NaHSO₃, Grignard & alcohols", "Oxidation tests: Tollens', Fehling's, Benedict's, iodoform", "Aldol condensation & Cannizzaro reaction")),
        SyllabusChapter("c12_chm_09", "c12_chemistry", 9, "Carbonyl Compounds II: Carboxylic Acids", "Acidity, derivatives (esters, amides, anhydrides), hydrolysis", "High Yield",
            listOf("Acid strength & inductive effect", "Preparation from nitriles/Grignard/alcohols", "Esterification, acyl halides, anhydrides & amides")),
        SyllabusChapter("c12_chm_10", "c12_chemistry", 10, "Biochemistry", "Carbohydrates, amino acids, proteins, lipids, enzymes, DNA/RNA", "High Yield",
            listOf("Classification of carbs & glycosidic bond", "Zwitterions, peptide linkage & protein structure", "Fats, oils, saponification & rancidity", "Nucleic acids & vitamins overview")),
        SyllabusChapter("c12_chm_11", "c12_chemistry", 11, "Industrial Chemistry", "Polymers, plastics, fertilizers, cement, glass, dyes, pharmaceuticals", "Standard",
            listOf("Addition vs condensation polymerization", "Fertilizers (urea, superphosphate)", "Cement, glass, paints & medicines")),
        SyllabusChapter("c12_chm_12", "c12_chemistry", 12, "Environmental Chemistry", "Smog, ozone, acid rain, greenhouse effect, water treatment", "Standard",
            listOf("Photochemical smog & catalytic converters", "BOD/COD & sewage purification", "Green chemistry principles")),
        SyllabusChapter("c12_chm_13", "c12_chemistry", 13, "Spectroscopy", "UV-Vis, IR functional group peaks, Mass Spec, NMR basics", "High Yield",
            listOf("EM spectrum & absorption principles", "IR fingerprint & diagnostic peaks (-OH, C=O, N-H)", "Mass spectrum molecular ion & base peak", "Proton NMR chemical shift basics")),

        // Mathematics XII (12 Chapters)
        SyllabusChapter("c12_mth_01", "c12_mathematics", 1, "Functions and Limits", "Domain/range, types, left/right limits, continuity, sandwich theorem", "High Yield",
            listOf("Algebraic, trig, exponential & logarithmic functions", "Limits at infinity & lim (sin x)/x = 1", "Continuity & removable discontinuities")),
        SyllabusChapter("c12_mth_02", "c12_mathematics", 2, "Differentiation — First Principles", "Derivative definition, power/product/quotient/chain rules", "Section C Core",
            listOf("Ab-initio (first principle) derivatives", "Product, quotient & chain rules", "Implicit & parametric differentiation")),
        SyllabusChapter("c12_mth_03", "c12_mathematics", 3, "Trig, Exponential & Log Derivatives", "d/dx of sin/cos/tan/arcsin/e^x/ln x, logarithmic differentiation", "High Yield",
            listOf("Derivatives of trigonometric & inverse trig functions", "Hyperbolic, exponential & logarithmic derivatives")),
        SyllabusChapter("c12_mth_04", "c12_mathematics", 4, "Higher Order Derivatives & Applications", "Taylor/Maclaurin series, increasing/decreasing, maxima/minima", "Section C Core",
            listOf("Successive differentiation & nth derivatives", "Maclaurin & Taylor series expansions", "Critical points, 2nd derivative test & optimization")),
        SyllabusChapter("c12_mth_05", "c12_mathematics", 5, "Differentiation of Vector Functions", "Velocity, acceleration, gradient, divergence, curl", "High Yield",
            listOf("Vector calculus derivatives", "Unit tangent, normal & curvature", "Partial derivatives & Euler's theorem")),
        SyllabusChapter("c12_mth_06", "c12_mathematics", 6, "Integration — Basic & Substitution", "Indefinite integrals, standard forms, u-substitution", "Section C Core",
            listOf("Antiderivatives & standard integration table", "Substitution & trigonometric substitution")),
        SyllabusChapter("c12_mth_07", "c12_mathematics", 7, "Integration by Parts & Partial Fractions", "LIATE rule, rational fractions, reduction formulas", "Section C Core",
            listOf("Integration by parts (∫u dv = uv − ∫v du)", "Integrating rational functions via partial fractions")),
        SyllabusChapter("c12_mth_08", "c12_mathematics", 8, "Definite Integrals & Differential Equations", "Area under curve, separable differential equations", "High Yield",
            listOf("Fundamental theorem of calculus", "Area between curves & solids of revolution", "First-order separable differential equations")),
        SyllabusChapter("c12_mth_09", "c12_mathematics", 9, "Plane Analytic Geometry: Straight Line", "Distance, ratio formula, slope, intercepts, angle, point-to-line", "Section C Core",
            listOf("Division formula, centroid & area of triangle", "Slope-intercept, point-slope, two-point & normal forms", "Parallel/perpendicular lines & distance to a line")),
        SyllabusChapter("c12_mth_10", "c12_mathematics", 10, "Circle", "Standard/general equations, tangent, normal, orthogonality", "Section C Core",
            listOf("Center-radius & general equation of circle", "Tangents, normals & length of tangent", "Condition for orthogonality & chord of contact")),
        SyllabusChapter("c12_mth_11", "c12_mathematics", 11, "Parabola, Ellipse and Hyperbola", "Focus, directrix, eccentricity, latus rectum, tangents", "Section C Core",
            listOf("Parabola standard forms & tangent properties", "Ellipse foci, vertices, eccentricity & axes", "Hyperbola asymptotes, eccentricity & tangents")),
        SyllabusChapter("c12_mth_12", "c12_mathematics", 12, "Symbolic Package (MAPLE) & Review", "Syntax for plotting, limits, derivatives & integrals", "Standard",
            listOf("Basic MAPLE expressions & plotting", "Symbolic differentiation & integration commands")),

        // Biology XII (13 Chapters: 15–27)
        SyllabusChapter("c12_bio_15", "c12_biology", 15, "Homeostasis", "Osmoregulation, excretion, human nephron, thermoregulation", "Section C Core",
            listOf("Feedback mechanisms & plant osmoregulation", "Excretion in Hydra, earthworm, cockroach & humans", "Nephron ultrafiltration, reabsorption & secretion", "Dialysis & thermoregulation in endotherms/ectotherms")),
        SyllabusChapter("c12_bio_16", "c12_biology", 16, "Support and Movement", "Plant turgor/tropisms, human skeleton, joints, sliding filament model", "Section C Core",
            listOf("Support in plants: sclerenchyma & collenchyma", "Axial & appendicular skeleton, bone healing", "Joint types & skeletal deformities (arthritis, disc slip)", "Ultra-structure of skeletal muscle & sliding filament")),
        SyllabusChapter("c12_bio_17", "c12_biology", 17, "Nervous Coordination", "Receptors, neuron, resting/action potential, synapse, CNS/PNS", "Section C Core",
            listOf("Reflex arc & neuron types", "Membrane resting & action potential (Na⁺/K⁺ pump)", "Neurotransmitters & synaptic transmission", "Human brain lobes, spinal cord & nervous disorders")),
        SyllabusChapter("c12_bio_18", "c12_biology", 18, "Chemical Coordination", "Endocrine glands, hormones, feedback loops, diabetes/goiter", "High Yield",
            listOf("Protein vs steroid hormone action", "Hypothalamus-pituitary axis", "Thyroid, parathyroid, pancreas, adrenal & gonads")),
        SyllabusChapter("c12_bio_19", "c12_biology", 19, "Animal Behaviour", "Innate (taxes/reflexes/instinct) vs learned (imprinting/conditioning)", "Standard",
            listOf("Kinesis, taxis, reflexes & fixed action patterns", "Habituation, imprinting, classical & operant conditioning")),
        SyllabusChapter("c12_bio_20", "c12_biology", 20, "Reproduction", "Plant/animal cycles, spermatogenesis, oogenesis, menstrual cycle", "Section C Core",
            listOf("Photoperiodism & vernalization in plants", "Human male/female reproductive anatomy", "Gametogenesis, menstrual cycle & hormonal control", "IVF, contraceptives & STDs")),
        SyllabusChapter("c12_bio_21", "c12_biology", 21, "Development and Aging", "Cleavage, gastrulation, neurulation, embryonic induction, aging", "High Yield",
            listOf("Chick/frog embryology stages", "Role of cytoplasm & nucleus in differentiation", "Regeneration, abnormal development & aging")),
        SyllabusChapter("c12_bio_22", "c12_biology", 22, "Chromosome and DNA", "DNA structure, semi-conservative replication, transcription, translation", "Section C Core",
            listOf("Chromatin structure & Meselson-Stahl experiment", "DNA replication enzymes (helicase, DNA pol, ligase)", "Genetic code, mRNA/tRNA/rRNA & protein synthesis", "Point & chromosomal mutations")),
        SyllabusChapter("c12_bio_23", "c12_biology", 23, "Inheritance", "Mendel's laws, linkage, crossing over, sex-linked traits, blood groups", "Section C Core",
            listOf("Monohybrid & dihybrid crosses, test cross", "Incomplete/co-dominance, multiple alleles (ABO), epistasis", "Sex determination & X-linked (hemophilia, color blindness)")),
        SyllabusChapter("c12_bio_24", "c12_biology", 24, "Evolution", "Lamarckism, Darwinism, Neo-Darwinism, Hardy-Weinberg, evidences", "High Yield",
            listOf("Fossil, anatomical & molecular evidences", "Natural selection & genetic drift", "Hardy-Weinberg equilibrium equation (p²+2pq+q²=1)")),
        SyllabusChapter("c12_bio_25", "c12_biology", 25, "Man and His Environment", "Biogeochemical cycles, succession, biomes, pollution & conservation", "High Yield",
            listOf("Nitrogen cycle & ecological succession", "Major global & Pakistan biomes", "Deforestation, greenhouse effect & conservation")),
        SyllabusChapter("c12_bio_26", "c12_biology", 26, "Biotechnology", "Recombinant DNA, PCR, gene therapy, cloning, DNA fingerprinting", "High Yield",
            listOf("Restriction enzymes, plasmids & vectors", "PCR steps & gel electrophoresis", "Human genome project, gene therapy & GMOs")),
        SyllabusChapter("c12_bio_27", "c12_biology", 27, "Biology and Human Welfare", "Vaccines, animal/plant breeding, tissue culture, hydroponics", "Standard",
            listOf("Integrated pest management & biological control", "Vaccination schedules & hydroponic farming")),

        // Computer Science XII (9 Chapters)
        SyllabusChapter("c12_csc_01", "c12_computer", 1, "Computer Networks & Data Comm", "OSI/TCP-IP, routing, IPv4/IPv6, wireless protocols", "High Yield",
            listOf("OSI vs TCP/IP model comparison", "Subnetting, IPv4 vs IPv6 & DNS/DHCP", "Wireless LAN (Wi-Fi), Bluetooth & routing")),
        SyllabusChapter("c12_csc_02", "c12_computer", 2, "Computational Thinking & Algorithms", "Decomposition, Big-O complexity, searching & sorting", "High Yield",
            listOf("Linear vs binary search", "Bubble, selection & insertion sort", "Flowcharts & time complexity basics")),
        SyllabusChapter("c12_csc_03", "c12_computer", 3, "Object-Oriented Programming", "Classes, objects, encapsulation, inheritance, polymorphism", "Section C Core",
            listOf("Classes, constructors & destructors", "Access specifiers & encapsulation", "Inheritance types & function overriding/polymorphism")),
        SyllabusChapter("c12_csc_04", "c12_computer", 4, "GUI Development", "Event-driven programming, forms, controls, menus, validation", "Standard",
            listOf("Buttons, textboxes, combo boxes & event handlers", "Input validation & UI usability")),
        SyllabusChapter("c12_csc_05", "c12_computer", 5, "Code Testing & Debugging", "Unit/integration/system testing, syntax/logical/runtime errors", "High Yield",
            listOf("Types of errors & breakpoints", "Black-box vs white-box testing", "Test cases & documentation")),
        SyllabusChapter("c12_csc_06", "c12_computer", 6, "Data and Analysis", "Data types, collection, cleansing, visualization, basic ML concepts", "Standard",
            listOf("Structured vs unstructured data", "Charts, correlation & big data overview")),
        SyllabusChapter("c12_csc_07", "c12_computer", 7, "Database Systems & SQL", "Normalization (1NF–3NF), ER modeling, SQL DDL/DML/JOINS", "Section C Core",
            listOf("Keys, functional dependencies & 1NF/2NF/3NF", "SQL: CREATE, INSERT, UPDATE, DELETE, SELECT", "WHERE, ORDER BY, GROUP BY & INNER/LEFT JOIN")),
        SyllabusChapter("c12_csc_08", "c12_computer", 8, "Applications & HCI", "Cloud computing, AI, IoT, ergonomics & usability principles", "Standard",
            listOf("HCI design guidelines & accessibility", "AI, IoT & cloud service models (IaaS/PaaS/SaaS)")),
        SyllabusChapter("c12_csc_09", "c12_computer", 9, "Cybersecurity & Safe Collaboration", "Encryption, SSL/TLS, firewalls, ethics, intellectual property", "High Yield",
            listOf("Symmetric vs asymmetric encryption", "Digital signatures, MFA & cyber hygiene")),

        // Commerce XII Subjects
        SyllabusChapter("c12_acc_01", "c12_accounting", 1, "Partnership: Formation & Distribution", "Partnership deed, capital accounts, profit & loss appropriation", "High Yield",
            listOf("Fixed vs fluctuating capital", "Interest on capital/drawings & partner salary")),
        SyllabusChapter("c12_acc_02", "c12_accounting", 2, "Partnership: Admission", "New ratio, goodwill valuation, revaluation of assets", "Section C Core",
            listOf("Sacrificing ratio & goodwill methods", "Bonus/goodwill admission entries & balance sheet")),
        SyllabusChapter("c12_acc_03", "c12_accounting", 3, "Partnership: Retirement & Dissolution", "Gaining ratio, settlement, realization account", "Section C Core",
            listOf("Retirement/death payouts", "Realization account & insolvency entries")),
        SyllabusChapter("c12_acc_04", "c12_accounting", 4, "Company Accounts: Shares & Debentures", "Par/premium/discount issue, forfeiture, bonds", "Section C Core",
            listOf("Authorized/issued/paid-up capital", "Journal entries for shares & debentures")),
        SyllabusChapter("c12_acc_05", "c12_accounting", 5, "Non-Profit Organizations", "Receipts & payments, income & expenditure, balance sheet", "High Yield",
            listOf("Subscriptions calculation & capital fund", "Treatment of donations, legacies & entrance fees")),
        SyllabusChapter("c12_acc_06", "c12_accounting", 6, "Single Entry System", "Statement of affairs, conversion to double entry, profit calc", "High Yield",
            listOf("Opening/closing capital comparison", "Finding missing credit sales & purchases")),

        SyllabusChapter("c12_bnk_01", "c12_banking", 1, "Origin & Types of Banks", "Commercial, central, agricultural, industrial, Islamic banking", "High Yield",
            listOf("Evolution of modern banking", "Scheduled vs non-scheduled banks")),
        SyllabusChapter("c12_bnk_02", "c12_banking", 2, "Central Bank & SBP", "Functions, monetary policy, CRR, bank rate, open market ops", "Section C Core",
            listOf("State Bank of Pakistan functions", "Quantitative & qualitative credit control")),
        SyllabusChapter("c12_bnk_03", "c12_banking", 3, "Commercial Banks & Credit Creation", "Deposits, loans, balance sheet, credit multiplier", "Section C Core",
            listOf("Primary & secondary functions", "Process & limits of credit creation")),
        SyllabusChapter("c12_bnk_04", "c12_banking", 4, "Bank Accounts & Banker-Customer Relation", "Current/saving/PLS/fixed, KYC, rights & duties", "High Yield",
            listOf("Opening/closing accounts", "Rights of lien, set-off & secrecy")),
        SyllabusChapter("c12_bnk_05", "c12_banking", 5, "Negotiable Instruments", "Cheques, crossing, endorsement, promissory note, bill of exchange", "Section C Core",
            listOf("General vs special crossing of cheques", "Dishonor of cheques & parties to a bill")),
        SyllabusChapter("c12_bnk_06", "c12_banking", 6, "Foreign Exchange & Balance of Trade", "Exchange rates, remittance, letter of credit (LC)", "High Yield",
            listOf("Export/import financing & LC", "Balance of trade vs balance of payments")),
        SyllabusChapter("c12_bnk_07", "c12_banking", 7, "E-Banking & Modern Trends", "ATM, debit/credit cards, RTGS, IBFT, mobile banking", "Standard",
            listOf("Digital payment channels & cyber safety")),

        SyllabusChapter("c12_cgr_01", "c12_com_geo", 1, "Economic Activities & Human Occupations", "Primary/secondary/tertiary/quaternary sectors", "High Yield",
            listOf("Determinants of commercial activities")),
        SyllabusChapter("c12_cgr_02", "c12_com_geo", 2, "Major World Crops", "Wheat, rice, cotton, sugarcane, tea, rubber", "Section C Core",
            listOf("Climate, soil, rainfall & leading producers")),
        SyllabusChapter("c12_cgr_03", "c12_com_geo", 3, "Power & Energy Resources", "Coal, petroleum, natural gas, hydel, solar, nuclear", "Section C Core",
            listOf("Global reserves & Pakistan energy mix")),
        SyllabusChapter("c12_cgr_04", "c12_com_geo", 4, "Major Manufacturing Industries", "Iron & steel, textile, sugar, cement, fertilizer", "High Yield",
            listOf("Locational factors & leading industrial belts")),
        SyllabusChapter("c12_cgr_05", "c12_com_geo", 5, "Economic Geography of Pakistan", "Physiography, canal irrigation, crops, minerals", "Section C Core",
            listOf("Indus basin system, barrages & major industries")),
        SyllabusChapter("c12_cgr_06", "c12_com_geo", 6, "Transport & International Trade", "Karachi/Bin Qasim/Gwadar ports, railways, CPEC, trade", "High Yield",
            listOf("Pakistan exports/imports & trade partners")),

        SyllabusChapter("c12_sta_01", "c12_statistics", 1, "Introduction & Presentation of Data", "Variables, frequency tables, histogram, frequency polygon", "High Yield",
            listOf("Primary vs secondary data", "Cumulative frequency & ogive")),
        SyllabusChapter("c12_sta_02", "c12_statistics", 2, "Measures of Central Tendency", "Arithmetic/geometric/harmonic mean, median, mode", "Section C Core",
            listOf("Grouped & ungrouped averages", "Quartiles, deciles & percentiles")),
        SyllabusChapter("c12_sta_03", "c12_statistics", 3, "Measures of Dispersion", "Range, quartile deviation, mean deviation, variance, SD, CV", "Section C Core",
            listOf("Absolute vs relative dispersion", "Coefficient of variation comparisons")),
        SyllabusChapter("c12_sta_04", "c12_statistics", 4, "Index Numbers", "Simple, weighted, Laspeyres, Paasche, Fisher, CPI", "Section C Core",
            listOf("Base year selection & unweighted indices", "Price & quantity weighted index numbers")),
        SyllabusChapter("c12_sta_05", "c12_statistics", 5, "Probability", "Permutations, combinations, addition & multiplication rules", "High Yield",
            listOf("Sample spaces, events & conditional probability")),
        SyllabusChapter("c12_sta_06", "c12_statistics", 6, "Correlation & Regression", "Scatter diagram, Karl Pearson r, least squares line", "High Yield",
            listOf("Interpreting correlation & fitting Y = a + bX")),

        // Humanities XII Subjects
        SyllabusChapter("c12_civ2_01", "c12_civics", 1, "Ideology & Two-Nation Theory", "Evolution, role of scholars & 1940 Resolution", "High Yield",
            listOf("Muslim political awakening & Lahore Resolution")),
        SyllabusChapter("c12_civ2_02", "c12_civics", 2, "Constitutional History (1947–1973)", "Objectives Resolution, 1956, 1962, 1973 & amendments", "Section C Core",
            listOf("Comparison of three constitutions", "18th Amendment & provincial autonomy")),
        SyllabusChapter("c12_civ2_03", "c12_civics", 3, "Government & Judiciary of Pakistan", "Senate, National Assembly, PM, President, Supreme Court", "Section C Core",
            listOf("Law-making procedure & judicial review")),
        SyllabusChapter("c12_civ2_04", "c12_civics", 4, "Local Government & Public Services", "Union council, district, municipal governance", "Standard",
            listOf("Evolution of local bodies in Sindh/Pakistan")),
        SyllabusChapter("c12_civ2_05", "c12_civics", 5, "Pakistan & International Organizations", "Foreign policy, UN, OIC, SAARC, ECO, Kashmir", "High Yield",
            listOf("Core diplomatic principles & peacekeeping")),

        SyllabusChapter("c12_eco2_01", "c12_economics", 1, "National Income", "GDP, GNP, NNP, NI, PI, DI, circular flow, methods", "Section C Core",
            listOf("Product, income & expenditure methods")),
        SyllabusChapter("c12_eco2_02", "c12_economics", 2, "Money & Banking", "Functions of money, inflation, quantity theory, SBP", "High Yield",
            listOf("Fisher equation MV = PT", "Causes/remedies of inflation")),
        SyllabusChapter("c12_eco2_03", "c12_economics", 3, "Public Finance & Fiscal Policy", "Direct/indirect taxes, budget, deficit, zakat", "Section C Core",
            listOf("Canons of taxation & fiscal tools")),
        SyllabusChapter("c12_eco2_04", "c12_economics", 4, "International Trade", "Comparative cost, balance of payments, tariffs, IMF/WB", "High Yield",
            listOf("Free trade vs protectionism")),
        SyllabusChapter("c12_eco2_05", "c12_economics", 5, "Economic Development of Pakistan", "Agriculture, industry, planning, poverty, CPEC", "Section C Core",
            listOf("Low productivity causes & reforms")),
        SyllabusChapter("c12_eco2_06", "c12_economics", 6, "Islamic Economic System", "Zakat, Ushr, prohibition of Riba, social justice", "High Yield",
            listOf("Comparison with capitalism & socialism")),

        SyllabusChapter("c12_soc2_01", "c12_sociology", 1, "Social Institutions of Pakistan", "Family, marriage, religion, education, economy, polity", "Section C Core",
            listOf("Functions & changing trends in urban/rural Pakistan")),
        SyllabusChapter("c12_soc2_02", "c12_sociology", 2, "Social Stratification", "Class, caste, status, social mobility", "High Yield",
            listOf("Determinants & consequences of inequality")),
        SyllabusChapter("c12_soc2_03", "c12_sociology", 3, "Social Control & Deviance", "Formal vs informal control, crime, juvenile delinquency", "High Yield",
            listOf("Role of police, courts, religion & media")),
        SyllabusChapter("c12_soc2_04", "c12_sociology", 4, "Rural & Urban Communities", "Differences, urbanization in Karachi, migration", "Standard",
            listOf("Push/pull factors & slum challenges")),
        SyllabusChapter("c12_soc2_05", "c12_sociology", 5, "Major Social Problems in Pakistan", "Illiteracy, unemployment, drug abuse, poverty, population", "Section C Core",
            listOf("Causes, impacts & policy remedies")),

        SyllabusChapter("c12_edu2_01", "c12_education", 1, "Muslim Education Movements", "Deoband, Aligarh, Nadwa, Anjuman Himayat-e-Islam", "Section C Core",
            listOf("Objectives & historical impact")),
        SyllabusChapter("c12_edu2_02", "c12_education", 2, "Education Policies in Pakistan", "1947 Conference, 1959, 1972, 1998, 2009 policies", "Section C Core",
            listOf("Key recommendations & implementation gaps")),
        SyllabusChapter("c12_edu2_03", "c12_education", 3, "Levels & Structure of Education", "Primary, secondary, higher, technical & vocational", "High Yield",
            listOf("Role of HEC, boards & madrasahs")),
        SyllabusChapter("c12_edu2_04", "c12_education", 4, "Guidance, Counseling & Assessment", "Educational/vocational guidance, exams, evaluation", "High Yield",
            listOf("Formative vs summative assessment")),
        SyllabusChapter("c12_edu2_05", "c12_education", 5, "Problems of Education in Pakistan", "Dropout, funding, gender gap, teacher training", "Standard",
            listOf("Causes & practical reform strategies")),

        // English-II (16 Units — Class 12)
        SyllabusChapter("c12_eng_01", "c12_english", 1, "Prose 1: A Devoted Friend (Oscar Wilde)", "Trustworthiness, selfishness, irony, Hugh vs Hans", "High Yield",
            listOf("Plot summary, character traits & moral irony")),
        SyllabusChapter("c12_eng_02", "c12_english", 2, "Prose 2: I Have a Dream (M.L. King Jr.)", "Civil rights, equality, rhetorical devices, speech analysis", "High Yield",
            listOf("Metaphors, repetition & central message")),
        SyllabusChapter("c12_eng_03", "c12_english", 3, "Prose 3: Conquest of Happiness (B. Russell)", "Stress, envy, anger management, balanced life", "Standard",
            listOf("Causes of unhappiness & practical wisdom")),
        SyllabusChapter("c12_eng_04", "c12_english", 4, "Prose 4: Icarus and Daedalus", "Self-discipline, moderation, Greek myth, hubris", "Standard",
            listOf("Themes of ambition & obeying elders")),
        SyllabusChapter("c12_eng_05", "c12_english", 5, "Prose 5: How Much Land Does a Man Need?", "Leo Tolstoy — greed, irony, Pahom's tragedy", "Section C Core",
            listOf("Plot stages & moral: contentment")),
        SyllabusChapter("c12_eng_06", "c12_english", 6, "Prose 6: Pakistan Zindabad / Reflections on Freedom", "History, nation building, civic pride", "High Yield",
            listOf("Key historical references & short Qs")),
        SyllabusChapter("c12_eng_07", "c12_english", 7, "Poetry 1: Seven Ages of Man (Shakespeare)", "Metaphor of stage, life stages, imagery", "High Yield",
            listOf("All 7 stages & poetic devices")),
        SyllabusChapter("c12_eng_08", "c12_english", 8, "Poetry 2: Samson Agonistes (John Milton)", "Strength, faith, tragedy & redemption", "Standard",
            listOf("Central idea & stanza explanation")),
        SyllabusChapter("c12_eng_09", "c12_english", 9, "Poetry 3: Say Not the Struggle Naught Availeth", "Arthur Hugh Clough — optimism, perseverance", "High Yield",
            listOf("Extended metaphors & theme")),
        SyllabusChapter("c12_eng_10", "c12_english", 10, "Poetry 4: Lines from Ulysses (Tennyson)", "Quest for knowledge, courage, resilience", "Section C Core",
            listOf("Character of Ulysses & iconic lines")),
        SyllabusChapter("c12_eng_11", "c12_english", 11, "Poetry 5: Music When Soft Voices Die & Modern Poems", "Shelley / classical lyrics & imagery", "High Yield",
            listOf("Central idea & poetic devices")),
        SyllabusChapter("c12_eng_12", "c12_english", 12, "Novel: The Prisoner of Zenda (Anthony Hope)", "Rudolf Rassendyll, Flavia, Black Michael, Rupert, duty vs love", "Section C Core",
            listOf("Plot Ch 1–22 summary", "Character sketches: Rassendyll, Flavia, Michael, Rupert", "Key events: Coronation, Summerhouse, Castle rescue")),
        SyllabusChapter("c12_eng_13", "c12_english", 13, "Grammar: Narration, Voice & Phrasal Verbs", "Direct/indirect, active/passive, prepositions, error checks", "High Yield",
            listOf("Board-style transformation practice & MCQs")),
        SyllabusChapter("c12_eng_14", "c12_english", 14, "Grammar: Idioms, Pair of Words & Synthesis", "Joining sentences, clauses, synonyms/antonyms", "Standard",
            listOf("Common BIEK idioms & sentence pairs")),
        SyllabusChapter("c12_eng_15", "c12_english", 15, "Writing: Essays (250–350 Words)", "Social, tech, climate, Pakistan economy & current affairs", "Section C Core",
            listOf("Thesis, body paragraphs, examples & conclusion")),
        SyllabusChapter("c12_eng_16", "c12_english", 16, "Writing: Letters, Precis & Comprehension", "Job/CV, Letter to Editor, unseen precis & Q&A", "High Yield",
            listOf("Formal business/editorial layouts & 1/3rd precis")),

        // Urdu-II (16 Units — Class 12)
        SyllabusChapter("c12_urd_01", "c12_urdu", 1, "Nasr: Sir Syed & Reformist Prose", "Author intro, khulasa, sayaq-o-sabaq & tashreeh", "Section C Core",
            listOf("Literary features & exam paragraphs")),
        SyllabusChapter("c12_urd_02", "c12_urdu", 2, "Nasr: Shibli Nomani & Maulana Azad", "Historical & oratorical prose analysis", "High Yield",
            listOf("Style, vocabulary & short Qs")),
        SyllabusChapter("c12_urd_03", "c12_urdu", 3, "Nasr: Khaka Nigari (Rashid Ahmed / Maulvi Abdul Haq)", "Biographical sketches & humor", "High Yield",
            listOf("Character traits & key incidents")),
        SyllabusChapter("c12_urd_04", "c12_urdu", 4, "Nasr: Afsana (Manto / Qasmi / Intizar Hussain)", "Modern short stories, social realism & khulasa", "Section C Core",
            listOf("Themes, plot & character analysis")),
        SyllabusChapter("c12_urd_05", "c12_urdu", 5, "Nasr: Nasri Mizah (Pitras / Mushtaq Yusufi)", "Humor, irony, wit & tashreeh", "High Yield",
            listOf("Paragraph explanation & comic devices")),
        SyllabusChapter("c12_urd_06", "c12_urdu", 6, "Nasr: Safarnama & Maktubat", "Travelogues & literary letters", "Standard",
            listOf("Descriptive prose & context")),
        SyllabusChapter("c12_urd_07", "c12_urdu", 7, "Nazm: Hamd & Naat", "Devotional poems, markazi khayal & band tashreeh", "High Yield",
            listOf("Stanza explanations & poet bios")),
        SyllabusChapter("c12_urd_08", "c12_urdu", 8, "Nazm: Allama Iqbal (Philosophical Poems)", "Khudi, youth, Islam & nationhood", "Section C Core",
            listOf("Detailed tashreeh & central idea")),
        SyllabusChapter("c12_urd_09", "c12_urdu", 9, "Nazm: Josh, Faiz & Modern Nazms", "Revolutionary & humanist verse", "High Yield",
            listOf("Symbolism & poetic imagery")),
        SyllabusChapter("c12_urd_10", "c12_urdu", 10, "Nazm: Marsiya / Qasida / Masnavi Selections", "Classical poetic genres & figures of speech", "Standard",
            listOf("Genre traits & couplet meanings")),
        SyllabusChapter("c12_urd_11", "c12_urdu", 11, "Ghazal: Mir Taqi Mir & Khawaja Mir Dard", "Classical diction, pathos & mystic couplets", "High Yield",
            listOf("Radif, qafia & ashaar tashreeh")),
        SyllabusChapter("c12_urd_12", "c12_urdu", 12, "Ghazal: Mirza Ghalib & Momin", "Deep philosophy & metaphors", "Section C Core",
            listOf("Couplet-by-couplet board tashreeh")),
        SyllabusChapter("c12_urd_13", "c12_urdu", 13, "Ghazal: Faiz, Nasir Kazmi & Ahmed Faraz", "Modern sensibility & imagery", "High Yield",
            listOf("Poetic themes & exam explanations")),
        SyllabusChapter("c12_urd_14", "c12_urdu", 14, "Qawaid: Arooz, Bayan & Literary Terms", "Tashbeeh, istiarah, kinayah, majaz-e-mursal, talmeeh", "High Yield",
            listOf("Definitions, examples & MCQs")),
        SyllabusChapter("c12_urd_15", "c12_urdu", 15, "Qawaid: Muhawraat, Zarb-ul-Misl & Correction", "Idioms, proverbs & sentence errors", "Standard",
            listOf("Sentence making & grammar drills")),
        SyllabusChapter("c12_urd_16", "c12_urdu", 16, "Insha: Mazmoon, Darkhwast, Khat & Khulasa", "Long essay with couplets, letters, applications & precis", "Section C Core",
            listOf("BIEK presentation & marking rubric")),

        // Pakistan Studies (8 Chapters — Combined XI/XII STBB Book)
        SyllabusChapter("c12_pst_01", "c12_pak_studies", 1, "Establishment of Pakistan", "Two-Nation Theory, Muslim reformers, 1940 Resolution, Independence", "Section C Core",
            listOf("Ideological roots & Sir Syed/Iqbal/Jinnah", "Key milestones 1906–1947")),
        SyllabusChapter("c12_pst_02", "c12_pak_studies", 2, "History of Pakistan (Post-1947)", "Initial problems, 1956/1962/1973 eras, major events", "Section C Core",
            listOf("Refugees, Radcliffe Award, Kashmir & canal water dispute", "Political evolution 1947–present")),
        SyllabusChapter("c12_pst_03", "c12_pak_studies", 3, "Islamic Democratic State & Constitution", "Objectives Resolution, Islamic clauses of 1973 Constitution", "High Yield",
            listOf("Fundamental rights & Islamic provisions", "Federalism & parliamentary structure")),
        SyllabusChapter("c12_pst_04", "c12_pak_studies", 4, "The Land of Pakistan", "Strategic location, mountains, rivers, climate, resources", "High Yield",
            listOf("Physical regions & passes", "Mineral & water resources")),
        SyllabusChapter("c12_pst_05", "c12_pak_studies", 5, "The Culture of Pakistan", "Heritage, Indus Civilization, architecture, arts, values", "High Yield",
            listOf("Unity in diversity & historical monuments")),
        SyllabusChapter("c12_pst_06", "c12_pak_studies", 6, "Languages of Pakistan", "Urdu, Sindhi, Punjabi, Pashto, Balochi, Brahui, Saraiki", "High Yield",
            listOf("National language role & regional literary icons")),
        SyllabusChapter("c12_pst_07", "c12_pak_studies", 7, "Economic Planning & Development", "Agriculture, industry, trade, dams, CPEC", "Section C Core",
            listOf("Five-year plans, exports/imports & challenges")),
        SyllabusChapter("c12_pst_08", "c12_pak_studies", 8, "Pakistan and the Comity of Nations", "Foreign policy, China, neighbors, UN, OIC, SAARC", "Section C Core",
            listOf("Principles of foreign policy & global relations"))
    )
}
