package com.example.data.repository

import com.example.data.local.CourseDao
import com.example.data.local.CourseEntity
import com.example.data.remote.CourseApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CourseRepository(
    private val courseDao: CourseDao,
    private val apiService: CourseApiService
) {
    val allCourses: Flow<List<CourseEntity>> = courseDao.getAllCoursesFlow()
    val favoriteCourses: Flow<List<CourseEntity>> = courseDao.getFavoriteCoursesFlow()

    suspend fun toggleFavorite(courseId: Int, isFavorite: Boolean) {
        courseDao.updateFavoriteStatus(courseId, isFavorite)
    }

    suspend fun refreshCourses() {
        try {
            val response = apiService.fetchCourses()
            val fetchedCourses = response.courses
            if (fetchedCourses.isNotEmpty()) {
                mergeAndSaveCourses(fetchedCourses)
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            // If network request fails or Google Drive limits are hit, fall back to our beautiful offline copy
            val offlineFallback = getOfflineFallbackCourses()
            try {
                mergeAndSaveCourses(offlineFallback)
            } catch (dbEx: Throwable) {
                dbEx.printStackTrace()
            }
        }
    }

    private suspend fun mergeAndSaveCourses(fetched: List<com.example.data.model.Course>) {
        val existing = courseDao.getAllCourses().associateBy { it.id }
        
        val entitiesToSave = fetched.map { course ->
            val hasLikeMerged = if (existing.containsKey(course.id)) {
                existing[course.id]?.hasLike ?: course.hasLike
            } else {
                course.hasLike
            }
            CourseEntity(
                id = course.id,
                title = course.title,
                text = course.text,
                price = course.price,
                rate = course.rate,
                startDate = course.startDate,
                hasLike = hasLikeMerged,
                publishDate = course.publishDate
            )
        }
        courseDao.insertCourses(entitiesToSave)
    }

    private fun getOfflineFallbackCourses(): List<com.example.data.model.Course> {
        return listOf(
            com.example.data.model.Course(
                id = 100,
                title = "Java-разработчик с нуля",
                text = "Освойте backend-разработку и программирование на Java, фреймворки Spring и Maven, работу с базами данных и API. Создайте свой собственный проект, собрав портфолио и став востребованным специалистом для любой IT компании.",
                price = "999",
                rate = "4.9",
                startDate = "2024-05-22",
                hasLike = false,
                publishDate = "2024-02-02"
            ),
            com.example.data.model.Course(
                id = 101,
                title = "3D-дженералист",
                text = "Освой профессию 3D-дженералиста и стань универсальным специалистом, который умеет создавать 3D-модели, текстуры и анимации, а также может строить карьеру в геймдеве, кино, рекламе или дизайне.",
                price = "12 000",
                rate = "3.9",
                startDate = "2024-09-10",
                hasLike = false,
                publishDate = "2024-01-20"
            ),
            com.example.data.model.Course(
                id = 102,
                title = "Python Advanced. Для продвинутых",
                text = "Вы узнаете, как разрабатывать гибкие и высокопроизводительные серверные приложения на языке Kotlin. Преподаватели на вебинарах покажут пример того, как разрабатывается проект маркетплейса: от идеи и постановки задачи – до конечного решения",
                price = "1 299",
                rate = "4.3",
                startDate = "2024-10-12",
                hasLike = true,
                publishDate = "2024-08-10"
            ),
            com.example.data.model.Course(
                id = 103,
                title = "Системный аналитик",
                text = "Освоите навыки системной аналитики с нуля за 9 месяцев. Будет очень много практики на реальных проектах, чтобы вы могли сразу стартовать в IT.",
                price = "1 199",
                rate = "4.5",
                startDate = "2024-04-15",
                hasLike = false,
                publishDate = "2024-01-13"
            ),
            com.example.data.model.Course(
                id = 104,
                title = "Аналитик данных",
                text = "В этом уроке вы узнаете, кто такой аналитик данных и какие задачи он решает. А главное — мы расскажем, чему вы научитесь по завершении программы обучения профессии «Аналитик данных».",
                price = "899",
                rate = "4.7",
                startDate = "2024-06-20",
                hasLike = false,
                publishDate = "2024-03-12"
            )
        )
    }
}
