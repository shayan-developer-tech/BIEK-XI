package com.example.data

import com.example.model.AcademicClass
import com.example.model.ExamGroup
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter

object SindhSyllabusCatalog {

    val subjects: List<SubjectInfo> by lazy {
        Class9Catalog.subjects +
            Class10Catalog.subjects +
            Class11Catalog.subjects +
            Class12Catalog.subjects
    }

    val chapters: List<SyllabusChapter> by lazy {
        Class9Catalog.chapters +
            Class10Catalog.chapters +
            Class11Catalog.chapters +
            Class12Catalog.chapters
    }

    private val subjectsByClassAndGroup: Map<Pair<AcademicClass, ExamGroup>, List<SubjectInfo>> by lazy {
        val map = HashMap<Pair<AcademicClass, ExamGroup>, List<SubjectInfo>>()
        AcademicClass.entries.forEach { ac ->
            ExamGroup.groupsForClass(ac).forEach { group ->
                map[ac to group] = subjects.filter { it.academicClass == ac && group in it.groups }
            }
        }
        map
    }

    private val subjectsByGroup: Map<ExamGroup, List<SubjectInfo>> by lazy {
        ExamGroup.entries.associateWith { group ->
            subjects.filter { group in it.groups }
        }
    }

    private val chaptersBySubject: Map<String, List<SyllabusChapter>> by lazy {
        chapters.groupBy { it.subjectId }
    }

    private val subjectsById: Map<String, SubjectInfo> by lazy {
        subjects.associateBy { it.id }
    }

    private val chaptersById: Map<String, SyllabusChapter> by lazy {
        chapters.associateBy { it.id }
    }

    fun subjectsFor(academicClass: AcademicClass, group: ExamGroup): List<SubjectInfo> =
        subjectsByClassAndGroup[academicClass to group]
            ?: subjectsByClassAndGroup[academicClass to ExamGroup.groupsForClass(academicClass).first()].orEmpty()

    fun subjectsForGroup(group: ExamGroup): List<SubjectInfo> =
        subjectsByGroup[group].orEmpty()

    fun chaptersForSubject(subjectId: String): List<SyllabusChapter> =
        chaptersBySubject[subjectId].orEmpty()

    fun subjectById(subjectId: String): SubjectInfo =
        subjectsById[subjectId] ?: Class11Catalog.subjects.first()

    fun chapterById(chapterId: String): SyllabusChapter? =
        chaptersById[chapterId]
}
