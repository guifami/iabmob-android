package io.github.guifami.iabmob.route

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import mockwebserver3.junit4.MockWebServerRule
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.seconds

class GoogleRoutesTest {
    @get:Rule
    val rule = MockWebServerRule()

    private val server: MockWebServer get() = rule.server
    private val from = Point(-23.5, -46.6)
    private val to = Point(-23.6, -46.7)

    private fun find() = runBlocking { GoogleRoutes(OkHttpClient(), "a-key", server.url("/routes")).find(from, to) }

    private fun answer(body: (mode: String) -> MockResponse) {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest) =
                    body(
                        Json
                            .parseToJsonElement(request.body!!.utf8())
                            .jsonObject
                            .getValue("travelMode")
                            .jsonPrimitive.content,
                    )
            }
    }

    @Test
    fun `asks for every mode and keeps the ones that have a route`() {
        answer { mode ->
            MockResponse(
                body =
                    when (mode) {
                        "TRANSIT" -> TRANSIT
                        "DRIVE" -> DRIVE
                        else -> "{}"
                    },
            )
        }

        val (car, subway) = find().also { assertEquals(2, it.size) }

        assertEquals(Route(Mode.DRIVING, 600.5.seconds, 0, listOf(Step(Mode.DRIVING, emptyList()))), car)
        assertEquals(Mode.TRANSIT, subway.mode)
        assertEquals(1_800.seconds, subway.duration)
        assertEquals(5_200, subway.meters)
        assertEquals(listOf(Mode.WALKING, Mode.TRANSIT), subway.steps.map { it.mode })
        assertEquals(Point(38.5, -120.2), subway.steps[1].path.single())
    }

    @Test
    fun `sends the key and the two points`() {
        answer { MockResponse(body = "{}") }

        assertEquals(emptyList<Route>(), find())

        val requests = List(4) { server.takeRequest() }
        val origin =
            Json
                .parseToJsonElement(requests[0].body!!.utf8())
                .jsonObject
                .getValue("origin")
                .jsonObject
                .getValue("location")
                .jsonObject
                .getValue("latLng")
                .jsonObject
        assertEquals(-23.5, origin.getValue("latitude").jsonPrimitive.double, 0.0)
        assertEquals(-46.6, origin.getValue("longitude").jsonPrimitive.double, 0.0)
        assertTrue(requests.all { it.method == "POST" && it.headers["X-Goog-Api-Key"] == "a-key" })
        assertTrue(requests.all { "routes.duration" in it.headers["X-Goog-FieldMask"]!! })
    }

    @Test
    fun `a refusal or a strange answer is a failure`() {
        answer { MockResponse(code = 403) }
        assertThrows(IOException::class.java) { find() }

        answer { MockResponse(body = """{"routes":[{}]}""") }
        assertThrows(IOException::class.java) { find() }

        answer { MockResponse(body = """{"routes":[{"duration":"soon","legs":[]}]}""") }
        assertThrows(IOException::class.java) { find() }
    }

    private companion object {
        const val DRIVE = """
            {"routes":[{"duration":"600.5s","legs":[{"steps":[{"travelMode":"DRIVE","polyline":{}}]}]}]}"""

        const val TRANSIT = """
            {"routes":[{"duration":"1800s","distanceMeters":5200,"somethingNew":true,"legs":[{"steps":[
                {"travelMode":"WALK","polyline":{"encodedPolyline":"_p~iF~ps|U_ulLnnqC"}},
                {"travelMode":"TRANSIT","polyline":{"encodedPolyline":"_p~iF~ps|U"}}]}]}]}"""
    }
}
