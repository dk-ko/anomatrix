package dev.anomatrix.front

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class AnomatrixFrontApplication

fun main(args: Array<String>) {
    runApplication<AnomatrixFrontApplication>(*args)
}