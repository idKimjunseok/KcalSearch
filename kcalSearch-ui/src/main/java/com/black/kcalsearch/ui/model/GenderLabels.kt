package com.black.kcalsearch.ui.model

import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.resources.R

fun Gender.labelRes(): Int =
    when (this) {
        Gender.MALE -> R.string.gender_male
        Gender.FEMALE -> R.string.gender_female
    }
