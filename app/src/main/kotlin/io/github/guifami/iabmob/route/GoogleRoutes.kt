package io.github.guifami.iabmob.route

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.coroutines.executeAsync
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val FIELDS =
    "routes.duration,routes.distanceMeters,routes.legs.steps.travelMode,routes.legs.steps.polyline.encodedPolyline"

private val JSON = Json { ignoreUnknownKeys = true }

/** Asks the Google Routes API for the four modes at the same time. */
class GoogleRoutes(
    private val client: OkHttpClient,
    private val apiKey: String,
    private val address: HttpUrl = "https://routes.googleapis.com/directions/v2:computeRoutes".toHttpUrl(),
) : RouteFinder {
    override suspend fun find(
        from: Point,
        to: Point,
    ): List<Route> =
        coroutineScope {
            Mode.entries
                .map { mode -> async { fetch(mode, from, to) } }
                .awaitAll()
                .filterNotNull()
        }

    private suspend fun fetch(
        mode: Mode,
        from: Point,
        to: Point,
    ): Route? {
        val question = Question(from.toPlace(), to.toPlace(), TravelMode.entries.first { it.mode == mode })
        val request =
            Request
                .Builder()
                .url(address)
                .header("X-Goog-Api-Key", apiKey)
                // Google charges by the fields that come back, so it only sends what the screen shows.
                .header("X-Goog-FieldMask", FIELDS)
                .post(JSON.encodeToString(question).toRequestBody("application/json".toMediaType()))
                .build()
        return client.newCall(request).executeAsync().use { response ->
            if (!response.isSuccessful) throw IOException("The Routes API answered ${response.code}")
            try {
                JSON
                    .decodeFromString<Answer>(response.body.string())
                    .routes
                    .firstOrNull()
                    ?.toRoute(mode)
            } catch (e: SerializationException) {
                throw IOException("The Routes API sent something unexpected", e)
            }
        }
    }
}

@Serializable
private data class Question(
    val origin: Place,
    val destination: Place,
    val travelMode: TravelMode,
)

@Serializable
private data class Place(
    val location: Location,
)

@Serializable
private data class Location(
    val latLng: Coordinates,
)

@Serializable
private data class Coordinates(
    val latitude: Double,
    val longitude: Double,
)

@Serializable
private enum class TravelMode(
    val mode: Mode,
) {
    @SerialName("DRIVE")
    DRIVE(Mode.DRIVING),

    @SerialName("TRANSIT")
    TRANSIT(Mode.TRANSIT),

    @SerialName("WALK")
    WALK(Mode.WALKING),

    @SerialName("BICYCLE")
    BICYCLE(Mode.BICYCLING),
}

/** Comes without routes when the mode does not connect the two points. */
@Serializable
private data class Answer(
    val routes: List<AnswerRoute> = emptyList(),
)

@Serializable
private data class AnswerRoute(
    val duration: String,
    /** Missing when the two points are the same. */
    val distanceMeters: Int = 0,
    val legs: List<Leg>,
)

@Serializable
private data class Leg(
    val steps: List<LegStep>,
)

@Serializable
private data class LegStep(
    val travelMode: TravelMode,
    val polyline: Path,
)

@Serializable
private data class Path(
    val encodedPolyline: String = "",
)

private fun Point.toPlace() = Place(Location(Coordinates(latitude, longitude)))

private fun AnswerRoute.toRoute(mode: Mode) =
    Route(
        mode = mode,
        duration = duration.toDuration(),
        meters = distanceMeters,
        steps = legs.flatMap { it.steps }.map { Step(it.travelMode.mode, decodePolyline(it.polyline.encodedPolyline)) },
    )

/** Comes as "165s". */
private fun String.toDuration(): Duration =
    removeSuffix("s").toDoubleOrNull()?.seconds ?: throw SerializationException("Not a duration: $this")
