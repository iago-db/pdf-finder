package com.iago.pdffinder

abstract class PdfPageFinder<T>: AutoCloseable {
    protected abstract val pageCount: Int
    protected open var page: Int = -1

    fun hasNext(): Boolean = page < pageCount - 1
    fun hasPrevious(): Boolean = page > 0

    suspend fun next(): T {
        check(hasNext()) { "Already on last page." }
        page++
        return find()
    }

    suspend fun previous(): T {
        check(hasPrevious()) { "Already on first page." }
        page--
        return find()
    }

    open suspend fun retry(): T = find()

    protected abstract suspend fun find(): T
}