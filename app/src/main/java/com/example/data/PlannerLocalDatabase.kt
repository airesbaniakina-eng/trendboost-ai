package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Date

@Entity(tableName = "planned_posts")
data class PlannedPostEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val platform: String,
    val scheduledDate: String,
    val scheduledTime: String,
    val status: String,
    val notes: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): PlannedPost = PlannedPost(
        id = id,
        userId = userId,
        title = title,
        platform = platform,
        scheduledDate = scheduledDate,
        scheduledTime = scheduledTime,
        status = PostStatus.fromRaw(status).name,
        notes = notes,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    companion object {
        fun fromDomain(post: PlannedPost): PlannedPostEntity {
            val now = System.currentTimeMillis()
            val createdMs = post.createdAt?.toDate()?.time ?: now
            val updatedMs = post.updatedAt?.toDate()?.time ?: createdMs
            return PlannedPostEntity(
                id = post.id,
                userId = post.userId,
                title = post.title,
                platform = post.platform,
                scheduledDate = post.scheduledDate,
                scheduledTime = post.scheduledTime,
                status = PostStatus.fromRaw(post.status).name,
                notes = post.notes,
                createdAtMillis = createdMs,
                updatedAtMillis = updatedMs
            )
        }
    }
}

@Dao
interface PlannedPostDao {
    @Query("SELECT * FROM planned_posts WHERE userId = :userId ORDER BY scheduledDate ASC, scheduledTime ASC, createdAtMillis ASC")
    fun observePostsByUser(userId: String): Flow<List<PlannedPostEntity>>

    @Query("SELECT * FROM planned_posts WHERE userId = :userId ORDER BY scheduledDate ASC, scheduledTime ASC, createdAtMillis ASC")
    suspend fun getPostsByUserOnce(userId: String): List<PlannedPostEntity>

    @Query("SELECT COUNT(*) FROM planned_posts WHERE userId = :userId")
    suspend fun countPostsByUser(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(post: PlannedPostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(posts: List<PlannedPostEntity>)

    @Query("UPDATE planned_posts SET status = :status, updatedAtMillis = :updatedAtMillis WHERE id = :postId")
    suspend fun updateStatus(postId: String, status: String, updatedAtMillis: Long)

    @Query("DELETE FROM planned_posts WHERE id = :postId")
    suspend fun deleteById(postId: String)

    @Query("DELETE FROM planned_posts WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Database(entities = [PlannedPostEntity::class], version = 1, exportSchema = false)
abstract class PlannerLocalDatabase : RoomDatabase() {
    abstract fun plannedPostDao(): PlannedPostDao

    companion object {
        @Volatile
        private var INSTANCE: PlannerLocalDatabase? = null

        fun getInstance(context: Context): PlannerLocalDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlannerLocalDatabase::class.java,
                    "trendboost_planner.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
    }
}

/**
 * Abstract local persistence store for planned publications, keeping ViewModel
 * independent of Android Room internals and enabling fast JVM unit tests.
 */
interface PlannerLocalStore {
    fun observePosts(userId: String): Flow<List<PlannedPost>>
    suspend fun getPostsOnce(userId: String): List<PlannedPost>
    suspend fun seedIfFirstTime(userId: String, seedPosts: List<PlannedPost>)
    suspend fun savePost(post: PlannedPost)
    suspend fun savePosts(posts: List<PlannedPost>)
    suspend fun updateStatus(postId: String, status: PostStatus, updatedAtMillis: Long)
    suspend fun deletePost(postId: String)
    suspend fun replaceUserPosts(userId: String, posts: List<PlannedPost>)
}

class RoomPlannerLocalStore(
    context: Context,
    private val dao: PlannedPostDao = PlannerLocalDatabase.getInstance(context).plannedPostDao()
) : PlannerLocalStore {

    private val prefs = context.applicationContext.getSharedPreferences(
        "trendboost_planner_meta",
        Context.MODE_PRIVATE
    )

    override fun observePosts(userId: String): Flow<List<PlannedPost>> =
        dao.observePostsByUser(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun getPostsOnce(userId: String): List<PlannedPost> =
        withContext(Dispatchers.IO) {
            dao.getPostsByUserOnce(userId).map { it.toDomain() }
        }

    override suspend fun seedIfFirstTime(userId: String, seedPosts: List<PlannedPost>) {
        withContext(Dispatchers.IO) {
            val key = "seeded_$userId"
            val alreadySeeded = prefs.getBoolean(key, false)
            if (!alreadySeeded) {
                if (dao.countPostsByUser(userId) == 0 && seedPosts.isNotEmpty()) {
                    dao.upsertAll(seedPosts.map { PlannedPostEntity.fromDomain(it.copy(userId = userId)) })
                }
                prefs.edit().putBoolean(key, true).apply()
            }
        }
    }

    override suspend fun savePost(post: PlannedPost) {
        withContext(Dispatchers.IO) {
            dao.upsert(PlannedPostEntity.fromDomain(post))
        }
    }

    override suspend fun savePosts(posts: List<PlannedPost>) {
        withContext(Dispatchers.IO) {
            if (posts.isNotEmpty()) {
                dao.upsertAll(posts.map { PlannedPostEntity.fromDomain(it) })
            }
        }
    }

    override suspend fun updateStatus(postId: String, status: PostStatus, updatedAtMillis: Long) {
        withContext(Dispatchers.IO) {
            dao.updateStatus(postId, status.canonical().name, updatedAtMillis)
        }
    }

    override suspend fun deletePost(postId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteById(postId)
        }
    }

    override suspend fun replaceUserPosts(userId: String, posts: List<PlannedPost>) {
        withContext(Dispatchers.IO) {
            dao.deleteAllForUser(userId)
            if (posts.isNotEmpty()) {
                dao.upsertAll(posts.map { PlannedPostEntity.fromDomain(it.copy(userId = userId)) })
            }
        }
    }
}
