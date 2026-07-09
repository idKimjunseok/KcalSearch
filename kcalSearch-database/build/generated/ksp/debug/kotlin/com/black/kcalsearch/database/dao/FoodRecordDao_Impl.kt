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
import com.black.kcalsearch.database.entity.DayOfWeek
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.database.entity.MealType
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class FoodRecordDao_Impl(
  __db: RoomDatabase,
) : FoodRecordDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFoodRecordEntity: EntityInsertAdapter<FoodRecordEntity>

  private val __converters: Converters = Converters()

  private val __deleteAdapterOfFoodRecordEntity: EntityDeleteOrUpdateAdapter<FoodRecordEntity>

  private val __updateAdapterOfFoodRecordEntity: EntityDeleteOrUpdateAdapter<FoodRecordEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfFoodRecordEntity = object : EntityInsertAdapter<FoodRecordEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `food_record` (`id`,`meal_type`,`food_name`,`calories`,`fat`,`carbohydrate`,`protein`,`year`,`month`,`day`,`day_of_week`,`image_path`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FoodRecordEntity) {
        statement.bindLong(1, entity.id)
        val _tmp: String = __converters.mealTypeToString(entity.mealType)
        statement.bindText(2, _tmp)
        statement.bindText(3, entity.foodName)
        statement.bindLong(4, entity.calories.toLong())
        statement.bindDouble(5, entity.fat.toDouble())
        statement.bindDouble(6, entity.carbohydrate.toDouble())
        statement.bindDouble(7, entity.protein.toDouble())
        statement.bindLong(8, entity.year.toLong())
        statement.bindLong(9, entity.month.toLong())
        statement.bindLong(10, entity.day.toLong())
        val _tmp_1: String = __converters.dayOfWeekToString(entity.dayOfWeek)
        statement.bindText(11, _tmp_1)
        val _tmpImagePath: String? = entity.imagePath
        if (_tmpImagePath == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpImagePath)
        }
      }
    }
    this.__deleteAdapterOfFoodRecordEntity = object : EntityDeleteOrUpdateAdapter<FoodRecordEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `food_record` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodRecordEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfFoodRecordEntity = object : EntityDeleteOrUpdateAdapter<FoodRecordEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `food_record` SET `id` = ?,`meal_type` = ?,`food_name` = ?,`calories` = ?,`fat` = ?,`carbohydrate` = ?,`protein` = ?,`year` = ?,`month` = ?,`day` = ?,`day_of_week` = ?,`image_path` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodRecordEntity) {
        statement.bindLong(1, entity.id)
        val _tmp: String = __converters.mealTypeToString(entity.mealType)
        statement.bindText(2, _tmp)
        statement.bindText(3, entity.foodName)
        statement.bindLong(4, entity.calories.toLong())
        statement.bindDouble(5, entity.fat.toDouble())
        statement.bindDouble(6, entity.carbohydrate.toDouble())
        statement.bindDouble(7, entity.protein.toDouble())
        statement.bindLong(8, entity.year.toLong())
        statement.bindLong(9, entity.month.toLong())
        statement.bindLong(10, entity.day.toLong())
        val _tmp_1: String = __converters.dayOfWeekToString(entity.dayOfWeek)
        statement.bindText(11, _tmp_1)
        val _tmpImagePath: String? = entity.imagePath
        if (_tmpImagePath == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpImagePath)
        }
        statement.bindLong(13, entity.id)
      }
    }
  }

  public override suspend fun insert(record: FoodRecordEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfFoodRecordEntity.insertAndReturnId(_connection, record)
    _result
  }

  public override suspend fun delete(record: FoodRecordEntity): Int = performSuspending(__db, false, true) { _connection ->
    var _result: Int = 0
    _result += __deleteAdapterOfFoodRecordEntity.handle(_connection, record)
    _result
  }

  public override suspend fun update(record: FoodRecordEntity): Int = performSuspending(__db, false, true) { _connection ->
    var _result: Int = 0
    _result += __updateAdapterOfFoodRecordEntity.handle(_connection, record)
    _result
  }

  public override fun getRecordsByDate(
    year: Int,
    month: Int,
    day: Int,
  ): Flow<List<FoodRecordEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM food_record
        |        WHERE year = ? AND month = ? AND day = ?
        |        ORDER BY meal_type ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, day.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "meal_type")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "food_name")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfFat: Int = getColumnIndexOrThrow(_stmt, "fat")
        val _columnIndexOfCarbohydrate: Int = getColumnIndexOrThrow(_stmt, "carbohydrate")
        val _columnIndexOfProtein: Int = getColumnIndexOrThrow(_stmt, "protein")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfDay: Int = getColumnIndexOrThrow(_stmt, "day")
        val _columnIndexOfDayOfWeek: Int = getColumnIndexOrThrow(_stmt, "day_of_week")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _result: MutableList<FoodRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.stringToMealType(_tmp)
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpFat: Float
          _tmpFat = _stmt.getDouble(_columnIndexOfFat).toFloat()
          val _tmpCarbohydrate: Float
          _tmpCarbohydrate = _stmt.getDouble(_columnIndexOfCarbohydrate).toFloat()
          val _tmpProtein: Float
          _tmpProtein = _stmt.getDouble(_columnIndexOfProtein).toFloat()
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpDay: Int
          _tmpDay = _stmt.getLong(_columnIndexOfDay).toInt()
          val _tmpDayOfWeek: DayOfWeek
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfDayOfWeek)
          _tmpDayOfWeek = __converters.stringToDayOfWeek(_tmp_1)
          val _tmpImagePath: String?
          if (_stmt.isNull(_columnIndexOfImagePath)) {
            _tmpImagePath = null
          } else {
            _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          }
          _item = FoodRecordEntity(_tmpId,_tmpMealType,_tmpFoodName,_tmpCalories,_tmpFat,_tmpCarbohydrate,_tmpProtein,_tmpYear,_tmpMonth,_tmpDay,_tmpDayOfWeek,_tmpImagePath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getRecordsByMonth(year: Int, month: Int): Flow<List<FoodRecordEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM food_record
        |        WHERE year = ? AND month = ?
        |        ORDER BY day ASC, meal_type ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "meal_type")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "food_name")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfFat: Int = getColumnIndexOrThrow(_stmt, "fat")
        val _columnIndexOfCarbohydrate: Int = getColumnIndexOrThrow(_stmt, "carbohydrate")
        val _columnIndexOfProtein: Int = getColumnIndexOrThrow(_stmt, "protein")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfDay: Int = getColumnIndexOrThrow(_stmt, "day")
        val _columnIndexOfDayOfWeek: Int = getColumnIndexOrThrow(_stmt, "day_of_week")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _result: MutableList<FoodRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.stringToMealType(_tmp)
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpFat: Float
          _tmpFat = _stmt.getDouble(_columnIndexOfFat).toFloat()
          val _tmpCarbohydrate: Float
          _tmpCarbohydrate = _stmt.getDouble(_columnIndexOfCarbohydrate).toFloat()
          val _tmpProtein: Float
          _tmpProtein = _stmt.getDouble(_columnIndexOfProtein).toFloat()
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpDay: Int
          _tmpDay = _stmt.getLong(_columnIndexOfDay).toInt()
          val _tmpDayOfWeek: DayOfWeek
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfDayOfWeek)
          _tmpDayOfWeek = __converters.stringToDayOfWeek(_tmp_1)
          val _tmpImagePath: String?
          if (_stmt.isNull(_columnIndexOfImagePath)) {
            _tmpImagePath = null
          } else {
            _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          }
          _item = FoodRecordEntity(_tmpId,_tmpMealType,_tmpFoodName,_tmpCalories,_tmpFat,_tmpCarbohydrate,_tmpProtein,_tmpYear,_tmpMonth,_tmpDay,_tmpDayOfWeek,_tmpImagePath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getTotalCaloriesByDate(
    year: Int,
    month: Int,
    day: Int,
  ): Flow<Int> {
    val _sql: String = """
        |
        |        SELECT COALESCE(SUM(calories), 0) FROM food_record
        |        WHERE year = ? AND month = ? AND day = ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, day.toLong())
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

  public override fun getNutrientsByDate(
    year: Int,
    month: Int,
    day: Int,
  ): Flow<List<FoodRecordEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM food_record
        |        WHERE year = ? AND month = ? AND day = ?
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, year.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, month.toLong())
        _argIndex = 3
        _stmt.bindLong(_argIndex, day.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "meal_type")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "food_name")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfFat: Int = getColumnIndexOrThrow(_stmt, "fat")
        val _columnIndexOfCarbohydrate: Int = getColumnIndexOrThrow(_stmt, "carbohydrate")
        val _columnIndexOfProtein: Int = getColumnIndexOrThrow(_stmt, "protein")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfDay: Int = getColumnIndexOrThrow(_stmt, "day")
        val _columnIndexOfDayOfWeek: Int = getColumnIndexOrThrow(_stmt, "day_of_week")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _result: MutableList<FoodRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.stringToMealType(_tmp)
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpFat: Float
          _tmpFat = _stmt.getDouble(_columnIndexOfFat).toFloat()
          val _tmpCarbohydrate: Float
          _tmpCarbohydrate = _stmt.getDouble(_columnIndexOfCarbohydrate).toFloat()
          val _tmpProtein: Float
          _tmpProtein = _stmt.getDouble(_columnIndexOfProtein).toFloat()
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpDay: Int
          _tmpDay = _stmt.getLong(_columnIndexOfDay).toInt()
          val _tmpDayOfWeek: DayOfWeek
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfDayOfWeek)
          _tmpDayOfWeek = __converters.stringToDayOfWeek(_tmp_1)
          val _tmpImagePath: String?
          if (_stmt.isNull(_columnIndexOfImagePath)) {
            _tmpImagePath = null
          } else {
            _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          }
          _item = FoodRecordEntity(_tmpId,_tmpMealType,_tmpFoodName,_tmpCalories,_tmpFat,_tmpCarbohydrate,_tmpProtein,_tmpYear,_tmpMonth,_tmpDay,_tmpDayOfWeek,_tmpImagePath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getRecordsByDateRange(startInt: Int, endInt: Int): Flow<List<FoodRecordEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM food_record
        |        WHERE (year * 10000 + month * 100 + day) BETWEEN ? AND ?
        |        ORDER BY (year * 10000 + month * 100 + day) ASC, meal_type ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startInt.toLong())
        _argIndex = 2
        _stmt.bindLong(_argIndex, endInt.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "meal_type")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "food_name")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfFat: Int = getColumnIndexOrThrow(_stmt, "fat")
        val _columnIndexOfCarbohydrate: Int = getColumnIndexOrThrow(_stmt, "carbohydrate")
        val _columnIndexOfProtein: Int = getColumnIndexOrThrow(_stmt, "protein")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfDay: Int = getColumnIndexOrThrow(_stmt, "day")
        val _columnIndexOfDayOfWeek: Int = getColumnIndexOrThrow(_stmt, "day_of_week")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _result: MutableList<FoodRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.stringToMealType(_tmp)
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpFat: Float
          _tmpFat = _stmt.getDouble(_columnIndexOfFat).toFloat()
          val _tmpCarbohydrate: Float
          _tmpCarbohydrate = _stmt.getDouble(_columnIndexOfCarbohydrate).toFloat()
          val _tmpProtein: Float
          _tmpProtein = _stmt.getDouble(_columnIndexOfProtein).toFloat()
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpDay: Int
          _tmpDay = _stmt.getLong(_columnIndexOfDay).toInt()
          val _tmpDayOfWeek: DayOfWeek
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfDayOfWeek)
          _tmpDayOfWeek = __converters.stringToDayOfWeek(_tmp_1)
          val _tmpImagePath: String?
          if (_stmt.isNull(_columnIndexOfImagePath)) {
            _tmpImagePath = null
          } else {
            _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          }
          _item = FoodRecordEntity(_tmpId,_tmpMealType,_tmpFoodName,_tmpCalories,_tmpFat,_tmpCarbohydrate,_tmpProtein,_tmpYear,_tmpMonth,_tmpDay,_tmpDayOfWeek,_tmpImagePath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllRecords(): Flow<List<FoodRecordEntity>> {
    val _sql: String = "SELECT * FROM food_record ORDER BY year DESC, month DESC, day DESC"
    return createFlow(__db, false, arrayOf("food_record")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "meal_type")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "food_name")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfFat: Int = getColumnIndexOrThrow(_stmt, "fat")
        val _columnIndexOfCarbohydrate: Int = getColumnIndexOrThrow(_stmt, "carbohydrate")
        val _columnIndexOfProtein: Int = getColumnIndexOrThrow(_stmt, "protein")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMonth: Int = getColumnIndexOrThrow(_stmt, "month")
        val _columnIndexOfDay: Int = getColumnIndexOrThrow(_stmt, "day")
        val _columnIndexOfDayOfWeek: Int = getColumnIndexOrThrow(_stmt, "day_of_week")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "image_path")
        val _result: MutableList<FoodRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.stringToMealType(_tmp)
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpFat: Float
          _tmpFat = _stmt.getDouble(_columnIndexOfFat).toFloat()
          val _tmpCarbohydrate: Float
          _tmpCarbohydrate = _stmt.getDouble(_columnIndexOfCarbohydrate).toFloat()
          val _tmpProtein: Float
          _tmpProtein = _stmt.getDouble(_columnIndexOfProtein).toFloat()
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMonth: Int
          _tmpMonth = _stmt.getLong(_columnIndexOfMonth).toInt()
          val _tmpDay: Int
          _tmpDay = _stmt.getLong(_columnIndexOfDay).toInt()
          val _tmpDayOfWeek: DayOfWeek
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfDayOfWeek)
          _tmpDayOfWeek = __converters.stringToDayOfWeek(_tmp_1)
          val _tmpImagePath: String?
          if (_stmt.isNull(_columnIndexOfImagePath)) {
            _tmpImagePath = null
          } else {
            _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          }
          _item = FoodRecordEntity(_tmpId,_tmpMealType,_tmpFoodName,_tmpCalories,_tmpFat,_tmpCarbohydrate,_tmpProtein,_tmpYear,_tmpMonth,_tmpDay,_tmpDayOfWeek,_tmpImagePath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long): Int {
    val _sql: String = "DELETE FROM food_record WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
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
