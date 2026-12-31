package com.black.kcalsearch.ui.model

import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.resources.R

fun MealType.labelRes(): Int =
    when (this) {
        MealType.BREAKFAST -> R.string.meal_type_breakfast
        MealType.LUNCH -> R.string.meal_type_lunch
        MealType.DINNER -> R.string.meal_type_dinner
        MealType.SNACK -> R.string.meal_type_snack
    }
