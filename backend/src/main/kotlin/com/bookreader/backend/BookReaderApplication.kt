package com.bookreader.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
open class BookReaderApplication

fun main(args: Array<String>) {
    runApplication<BookReaderApplication>(*args)
}
