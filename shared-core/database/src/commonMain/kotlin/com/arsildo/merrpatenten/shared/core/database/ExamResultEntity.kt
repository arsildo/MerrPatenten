package com.arsildo.merrpatenten.shared.core.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.arsildo.merrpatenten.shared.core.model.ExamResult

@Entity(tableName = "examResults")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "errors")
    val errors: Int,
    @ColumnInfo(name = "time")
    val time: String,
    @ColumnInfo(name = "category", defaultValue = "B")
    val category: String = "B",
)

fun ExamResultEntity.toDomain() = ExamResult(
    id = id,
    errors = errors,
    time = time,
    category = category,
)

fun ExamResult.toEntity() = ExamResultEntity(
    id = id,
    errors = errors,
    time = time,
    category = category,
)
