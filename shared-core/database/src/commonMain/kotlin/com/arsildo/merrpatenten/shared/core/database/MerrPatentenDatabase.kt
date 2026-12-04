package com.arsildo.merrpatenten.shared.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

@Database(
    entities = [QuestionEntity::class, ExamResultEntity::class, MistakeRecordEntity::class, BookmarkedQuestionEntity::class],
    version = 3,
    exportSchema = false,
)
@ConstructedBy(MerrPatentenDatabaseConstructor::class)
abstract class MerrPatentenDatabase : RoomDatabase() {
    abstract fun questionnaireDAO(): QuestionnaireDAO

    abstract fun examResultsDAO(): ExamResultsDAO

    abstract fun mistakesDAO(): MistakesDAO

    abstract fun bookmarksDAO(): BookmarksDAO
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object MerrPatentenDatabaseConstructor : RoomDatabaseConstructor<MerrPatentenDatabase> {
    override fun initialize(): MerrPatentenDatabase
}
