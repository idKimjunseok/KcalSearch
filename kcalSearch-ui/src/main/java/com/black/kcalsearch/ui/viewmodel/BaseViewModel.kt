package com.black.kcalsearch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import timber.log.Timber

abstract class BaseViewModel : ViewModel() {

    protected val exceptionHandler: CoroutineExceptionHandler =
        CoroutineExceptionHandler { _, throwable -> handleError(throwable) }

    /**
     * Paging의 `cachedIn` 오퍼레이터에서 사용할, 예외 처리가 포함된 코루틴 스코프입니다.
     */
    protected val cachingScope = CoroutineScope(viewModelScope.coroutineContext + exceptionHandler)

    /**
     * 코루틴에서 발생하는 처리되지 않은 예외를 핸들링합니다.
     * 하위 클래스에서 특정 에러 UI를 표시하는 등의 로직으로 재정의할 수 있습니다.
     */
    protected open fun handleError(error: Throwable) {
        Timber.tag(this.javaClass.simpleName).e(error)
    }
}
