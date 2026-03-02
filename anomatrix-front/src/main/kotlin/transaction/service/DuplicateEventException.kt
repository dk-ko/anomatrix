package dev.anomatrix.front.transaction.service

class DuplicateEventException(eventId: String) :
    RuntimeException("중복 이벤트입니다: $eventId")
