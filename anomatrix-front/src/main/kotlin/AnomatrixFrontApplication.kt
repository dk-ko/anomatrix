package dev.anomatrix.front

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class AnomatrixFrontApplication

/**
 * 애플리케이션의 진입점으로, Spring Boot 애플리케이션을 시작합니다.
 *
 * @param args 커맨드라인 인수 배열
 */
fun main(args: Array<String>) {
    runApplication<AnomatrixFrontApplication>(*args)
}