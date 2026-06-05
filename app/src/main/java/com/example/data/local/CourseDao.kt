package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY id ASC")
    fun getAllCoursesFlow(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses")
    suspend fun getAllCourses(): List<CourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Query("UPDATE courses SET hasLike = :hasLike WHERE id = :courseId")
    suspend fun updateFavoriteStatus(courseId: Int, hasLike: Boolean)

    @Query("SELECT * FROM courses WHERE hasLike = 1 ORDER BY id ASC")
    fun getFavoriteCoursesFlow(): Flow<List<CourseEntity>>

    @Query("DELETE FROM courses")
    suspend fun deleteAllCourses()
}
