package com.example.muarakala.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Suspend helper wrapping Retrofit calls & PostgreSQL REST API responses safely into [Resource].
 */
suspend fun <T, R> safeApiCall(
    apiCall: suspend () -> Response<T>,
    mapper: (T) -> R
): Resource<R> = withContext(Dispatchers.IO) {
    try {
        val response = apiCall()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Resource.Success(mapper(body))
        } else {
            val rawError = response.errorBody()?.string()
            val parsedMessage = parsePostgresApiError(rawError, response.code(), response.message())
            Resource.Error(message = parsedMessage, code = response.code())
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: HttpException) {
        val rawError = e.response()?.errorBody()?.string()
        val parsedMessage = parsePostgresApiError(rawError, e.code(), e.message())
        Resource.Error(message = parsedMessage, code = e.code())
    } catch (e: IOException) {
        Resource.Error(message = "Network error communicating with PostgreSQL API: ${e.localizedMessage ?: "Connection failed"}")
    } catch (e: Exception) {
        Resource.Error(message = e.localizedMessage ?: "Unexpected database error occurred.")
    }
}

private fun parsePostgresApiError(rawJson: String?, code: Int, fallback: String?): String {
    if (!rawJson.isNullOrBlank()) {
        try {
            val json = JSONObject(rawJson)
            if (json.has("message")) return json.getString("message")
            if (json.has("error")) return json.getString("error")
        } catch (_: Exception) {
            // Ignore JSON parse fallback
        }
    }
    return when (code) {
        401 -> "Unauthorized: Invalid credentials or session expired."
        403 -> "Forbidden: Admin privileges required."
        404 -> "Record not found in PostgreSQL database."
        409 -> "Conflict: Duplicate constraint violation in PostgreSQL."
        else -> fallback?.takeIf { it.isNotBlank() } ?: "PostgreSQL server error (HTTP $code)"
    }
}
