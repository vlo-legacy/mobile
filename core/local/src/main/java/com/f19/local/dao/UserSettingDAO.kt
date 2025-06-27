package com.f19.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.f19.local.model.UserSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingDAO {

    @Query("SELECT * FROM user_setting WHERE id = :id")
    fun getUserSetting(id: String = "user_setting"): Flow<UserSettingEntity?>
    @Query("SELECT * FROM user_setting WHERE id = :id")
    suspend fun getUserSettingSynchronous(id: String = "user_setting"): UserSettingEntity?
    @Upsert
    suspend fun upsertUserSetting(setting: UserSettingEntity)

    @Query("DELETE FROM user_setting")
    suspend fun deleteUserSetting()
}