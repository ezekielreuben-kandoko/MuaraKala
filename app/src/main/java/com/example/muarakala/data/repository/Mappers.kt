package com.example.muarakala.data.repository

import com.example.muarakala.data.dto.AdminLoginResponseDto
import com.example.muarakala.data.dto.EventDto
import com.example.muarakala.data.dto.EventSessionDto
import com.example.muarakala.data.dto.GuestDto
import com.example.muarakala.data.dto.PhotoDto
import com.example.muarakala.model.Admin
import com.example.muarakala.model.Event
import com.example.muarakala.model.EventSession
import com.example.muarakala.model.Guest
import com.example.muarakala.model.Photo
import java.util.UUID

/**
 * Extension functions mapping PostgreSQL REST API DTOs <-> Domain Models.
 */

fun AdminLoginResponseDto.toDomain(): Admin = Admin(
    id = id,
    email = email,
    token = accessToken,
    createdAt = createdAt
)

fun EventSessionDto.toDomain(fallbackEventId: String = ""): EventSession = EventSession(
    id = id ?: UUID.randomUUID().toString(),
    eventId = eventId ?: fallbackEventId,
    name = sessionName,
    startTime = startTime,
    endTime = endTime
)

fun EventSession.toDto(): EventSessionDto = EventSessionDto(
    id = id.takeIf { it.isNotBlank() },
    eventId = eventId.takeIf { it.isNotBlank() },
    sessionName = name,
    startTime = startTime,
    endTime = endTime
)

fun GuestDto.toDomain(fallbackEventId: String = ""): Guest = Guest(
    id = id ?: UUID.randomUUID().toString(),
    eventId = eventId ?: fallbackEventId,
    fullName = fullName
)

fun Guest.toDto(): GuestDto = GuestDto(
    id = id.takeIf { it.isNotBlank() },
    eventId = eventId.takeIf { it.isNotBlank() },
    fullName = fullName
)

fun EventDto.toDomain(): Event = Event(
    id = id,
    name = eventName,
    date = eventDate,
    qrCodeData = qrCodeToken,
    isActive = status.equals("ACTIVE", ignoreCase = true),
    createdAt = createdAt,
    sessions = sessions.map { it.toDomain(fallbackEventId = id) },
    guests = guests.map { it.toDomain(fallbackEventId = id) },
    photoCount = photoCount
)

fun PhotoDto.toDomain(): Photo = Photo(
    id = id,
    eventId = eventId,
    sessionId = sessionId,
    guestName = uploadedByGuest,
    thumbUrl = thumbnailUrl,
    fullUrl = fullResUrl,
    createdAt = uploadedAt,
    aspectRatio = aspectRatio
)
