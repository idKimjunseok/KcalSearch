package com.black.common.error.coroutine

import kotlinx.coroutines.CancellationException

/**
 * kotlin.runCatching와 달리 [CancellationException]은 삼키지 않고 다시 던진다.
 * runCatching이 CancellationException까지 Result.failure로 감싸버리면
 * 구조화된 동시성(structured concurrency)의 취소 전파가 깨지기 때문에 분리했다.
 */
suspend inline fun <T> runSuspendCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        Result.failure(throwable)
    }
