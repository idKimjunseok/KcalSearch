package com.black.kcalsearch.database

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.dao.FoodRecordDao_Impl
import com.black.kcalsearch.database.dao.UserProfileDao
import com.black.kcalsearch.database.dao.UserProfileDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class KcalDatabase_Impl : KcalDatabase() {
  private val _foodRecordDao: Lazy<FoodRecordDao> = lazy {
    FoodRecordDao_Impl(this)
  }

  private val _userProfileDao: Lazy<UserProfileDao> = lazy {
    UserProfileDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(4, "4e3274e52c112e49c2bc477a4f619ad5", "a79c3c4ff69be2857c5d678725a698ce") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `food_record` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `meal_type` TEXT NOT NULL, `food_name` TEXT NOT NULL, `calories` INTEGER NOT NULL, `fat` REAL NOT NULL, `carbohydrate` REAL NOT NULL, `protein` REAL NOT NULL, `year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `day` INTEGER NOT NULL, `day_of_week` TEXT NOT NULL, `image_path` TEXT)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER NOT NULL, `nickname` TEXT NOT NULL, `sns_type` TEXT NOT NULL, `age` INTEGER NOT NULL, `gender` TEXT NOT NULL, `height_cm` REAL, `weight_kg` REAL, `daily_calories_kcal` INTEGER, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4e3274e52c112e49c2bc477a4f619ad5')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `food_record`")
        connection.execSQL("DROP TABLE IF EXISTS `user_profile`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsFoodRecord: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFoodRecord.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("meal_type", TableInfo.Column("meal_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("food_name", TableInfo.Column("food_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("calories", TableInfo.Column("calories", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("fat", TableInfo.Column("fat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("carbohydrate", TableInfo.Column("carbohydrate", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("protein", TableInfo.Column("protein", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("month", TableInfo.Column("month", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("day", TableInfo.Column("day", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("day_of_week", TableInfo.Column("day_of_week", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodRecord.put("image_path", TableInfo.Column("image_path", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFoodRecord: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFoodRecord: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFoodRecord: TableInfo = TableInfo("food_record", _columnsFoodRecord, _foreignKeysFoodRecord, _indicesFoodRecord)
        val _existingFoodRecord: TableInfo = read(connection, "food_record")
        if (!_infoFoodRecord.equals(_existingFoodRecord)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |food_record(com.black.kcalsearch.database.entity.FoodRecordEntity).
              | Expected:
              |""".trimMargin() + _infoFoodRecord + """
              |
              | Found:
              |""".trimMargin() + _existingFoodRecord)
        }
        val _columnsUserProfile: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUserProfile.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("nickname", TableInfo.Column("nickname", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("sns_type", TableInfo.Column("sns_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("age", TableInfo.Column("age", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("gender", TableInfo.Column("gender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("height_cm", TableInfo.Column("height_cm", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("weight_kg", TableInfo.Column("weight_kg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("daily_calories_kcal", TableInfo.Column("daily_calories_kcal", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUserProfile: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUserProfile: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUserProfile: TableInfo = TableInfo("user_profile", _columnsUserProfile, _foreignKeysUserProfile, _indicesUserProfile)
        val _existingUserProfile: TableInfo = read(connection, "user_profile")
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |user_profile(com.black.kcalsearch.database.entity.UserProfileEntity).
              | Expected:
              |""".trimMargin() + _infoUserProfile + """
              |
              | Found:
              |""".trimMargin() + _existingUserProfile)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "food_record", "user_profile")
  }

  public override fun clearAllTables() {
    super.performClear(false, "food_record", "user_profile")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(FoodRecordDao::class, FoodRecordDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(UserProfileDao::class, UserProfileDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun foodRecordDao(): FoodRecordDao = _foodRecordDao.value

  public override fun userProfileDao(): UserProfileDao = _userProfileDao.value
}
