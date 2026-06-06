package com.black.kcalsearch.database.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.black.kcalsearch.database.converter.Converters
import com.black.kcalsearch.database.entity.Gender
import com.black.kcalsearch.database.entity.SnsType
import com.black.kcalsearch.database.entity.UserProfileEntity
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class UserProfileDao_Impl(
  __db: RoomDatabase,
) : UserProfileDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUserProfileEntity: EntityInsertAdapter<UserProfileEntity>

  private val __converters: Converters = Converters()

  private val __updateAdapterOfUserProfileEntity: EntityDeleteOrUpdateAdapter<UserProfileEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfUserProfileEntity = object : EntityInsertAdapter<UserProfileEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `user_profile` (`id`,`nickname`,`sns_type`,`age`,`gender`,`height_cm`,`weight_kg`,`daily_calories_kcal`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserProfileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.nickname)
        val _tmp: String = __converters.snsTypeToString(entity.snsType)
        statement.bindText(3, _tmp)
        statement.bindLong(4, entity.age.toLong())
        val _tmp_1: String = __converters.genderToString(entity.gender)
        statement.bindText(5, _tmp_1)
        val _tmpHeightCm: Float? = entity.heightCm
        if (_tmpHeightCm == null) {
          statement.bindNull(6)
        } else {
          statement.bindDouble(6, _tmpHeightCm.toDouble())
        }
        val _tmpWeightKg: Float? = entity.weightKg
        if (_tmpWeightKg == null) {
          statement.bindNull(7)
        } else {
          statement.bindDouble(7, _tmpWeightKg.toDouble())
        }
        val _tmpDailyCaloriesKcal: Int? = entity.dailyCaloriesKcal
        if (_tmpDailyCaloriesKcal == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpDailyCaloriesKcal.toLong())
        }
      }
    }
    this.__updateAdapterOfUserProfileEntity = object : EntityDeleteOrUpdateAdapter<UserProfileEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `user_profile` SET `id` = ?,`nickname` = ?,`sns_type` = ?,`age` = ?,`gender` = ?,`height_cm` = ?,`weight_kg` = ?,`daily_calories_kcal` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: UserProfileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.nickname)
        val _tmp: String = __converters.snsTypeToString(entity.snsType)
        statement.bindText(3, _tmp)
        statement.bindLong(4, entity.age.toLong())
        val _tmp_1: String = __converters.genderToString(entity.gender)
        statement.bindText(5, _tmp_1)
        val _tmpHeightCm: Float? = entity.heightCm
        if (_tmpHeightCm == null) {
          statement.bindNull(6)
        } else {
          statement.bindDouble(6, _tmpHeightCm.toDouble())
        }
        val _tmpWeightKg: Float? = entity.weightKg
        if (_tmpWeightKg == null) {
          statement.bindNull(7)
        } else {
          statement.bindDouble(7, _tmpWeightKg.toDouble())
        }
        val _tmpDailyCaloriesKcal: Int? = entity.dailyCaloriesKcal
        if (_tmpDailyCaloriesKcal == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpDailyCaloriesKcal.toLong())
        }
        statement.bindLong(9, entity.id)
      }
    }
  }

  public override suspend fun upsert(profile: UserProfileEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfUserProfileEntity.insertAndReturnId(_connection, profile)
    _result
  }

  public override suspend fun update(profile: UserProfileEntity): Int = performSuspending(__db, false, true) { _connection ->
    var _result: Int = 0
    _result += __updateAdapterOfUserProfileEntity.handle(_connection, profile)
    _result
  }

  public override fun getProfile(): Flow<UserProfileEntity?> {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("user_profile")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNickname: Int = getColumnIndexOrThrow(_stmt, "nickname")
        val _columnIndexOfSnsType: Int = getColumnIndexOrThrow(_stmt, "sns_type")
        val _columnIndexOfAge: Int = getColumnIndexOrThrow(_stmt, "age")
        val _columnIndexOfGender: Int = getColumnIndexOrThrow(_stmt, "gender")
        val _columnIndexOfHeightCm: Int = getColumnIndexOrThrow(_stmt, "height_cm")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weight_kg")
        val _columnIndexOfDailyCaloriesKcal: Int = getColumnIndexOrThrow(_stmt, "daily_calories_kcal")
        val _result: UserProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNickname: String
          _tmpNickname = _stmt.getText(_columnIndexOfNickname)
          val _tmpSnsType: SnsType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfSnsType)
          _tmpSnsType = __converters.stringToSnsType(_tmp)
          val _tmpAge: Int
          _tmpAge = _stmt.getLong(_columnIndexOfAge).toInt()
          val _tmpGender: Gender
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfGender)
          _tmpGender = __converters.stringToGender(_tmp_1)
          val _tmpHeightCm: Float?
          if (_stmt.isNull(_columnIndexOfHeightCm)) {
            _tmpHeightCm = null
          } else {
            _tmpHeightCm = _stmt.getDouble(_columnIndexOfHeightCm).toFloat()
          }
          val _tmpWeightKg: Float?
          if (_stmt.isNull(_columnIndexOfWeightKg)) {
            _tmpWeightKg = null
          } else {
            _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg).toFloat()
          }
          val _tmpDailyCaloriesKcal: Int?
          if (_stmt.isNull(_columnIndexOfDailyCaloriesKcal)) {
            _tmpDailyCaloriesKcal = null
          } else {
            _tmpDailyCaloriesKcal = _stmt.getLong(_columnIndexOfDailyCaloriesKcal).toInt()
          }
          _result = UserProfileEntity(_tmpId,_tmpNickname,_tmpSnsType,_tmpAge,_tmpGender,_tmpHeightCm,_tmpWeightKg,_tmpDailyCaloriesKcal)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getProfileOnce(): UserProfileEntity? {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNickname: Int = getColumnIndexOrThrow(_stmt, "nickname")
        val _columnIndexOfSnsType: Int = getColumnIndexOrThrow(_stmt, "sns_type")
        val _columnIndexOfAge: Int = getColumnIndexOrThrow(_stmt, "age")
        val _columnIndexOfGender: Int = getColumnIndexOrThrow(_stmt, "gender")
        val _columnIndexOfHeightCm: Int = getColumnIndexOrThrow(_stmt, "height_cm")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weight_kg")
        val _columnIndexOfDailyCaloriesKcal: Int = getColumnIndexOrThrow(_stmt, "daily_calories_kcal")
        val _result: UserProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNickname: String
          _tmpNickname = _stmt.getText(_columnIndexOfNickname)
          val _tmpSnsType: SnsType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfSnsType)
          _tmpSnsType = __converters.stringToSnsType(_tmp)
          val _tmpAge: Int
          _tmpAge = _stmt.getLong(_columnIndexOfAge).toInt()
          val _tmpGender: Gender
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfGender)
          _tmpGender = __converters.stringToGender(_tmp_1)
          val _tmpHeightCm: Float?
          if (_stmt.isNull(_columnIndexOfHeightCm)) {
            _tmpHeightCm = null
          } else {
            _tmpHeightCm = _stmt.getDouble(_columnIndexOfHeightCm).toFloat()
          }
          val _tmpWeightKg: Float?
          if (_stmt.isNull(_columnIndexOfWeightKg)) {
            _tmpWeightKg = null
          } else {
            _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg).toFloat()
          }
          val _tmpDailyCaloriesKcal: Int?
          if (_stmt.isNull(_columnIndexOfDailyCaloriesKcal)) {
            _tmpDailyCaloriesKcal = null
          } else {
            _tmpDailyCaloriesKcal = _stmt.getLong(_columnIndexOfDailyCaloriesKcal).toInt()
          }
          _result = UserProfileEntity(_tmpId,_tmpNickname,_tmpSnsType,_tmpAge,_tmpGender,_tmpHeightCm,_tmpWeightKg,_tmpDailyCaloriesKcal)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun isRegistered(): Int {
    val _sql: String = "SELECT COUNT(*) FROM user_profile WHERE id = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateDailyCaloriesKcal(dailyCaloriesKcal: Int): Int {
    val _sql: String = "UPDATE user_profile SET daily_calories_kcal = ? WHERE id = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, dailyCaloriesKcal.toLong())
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
