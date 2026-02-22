package com.khui13.snaptag.domain.util

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: DomainException) : Result<Nothing>()
}

sealed class DomainException(message: String) : Exception(message) {
    class DatabaseException(msg: String) : DomainException(msg)
    class MediaStoreException(msg: String) : DomainException(msg)
    class TagLimitExceededException : DomainException("태그는 최대 3개까지 선택 가능해요")
}
