package io.github.guifami.iabmob.trip

import io.github.guifami.iabmob.route.Mode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DemonstrationTest {
    @Test
    fun `every route connects the two places without gaps`() =
        runBlocking {
            val from = Demonstration.find(Demonstration.START)!!
            val to = Demonstration.find(Demonstration.DESTINATION)!!

            val routes = Demonstration.find(from, to)

            assertEquals(Mode.entries, routes.map { it.mode })
            for (route in routes) {
                assertEquals(
                    from,
                    route.steps
                        .first()
                        .path
                        .first(),
                )
                assertEquals(
                    to,
                    route.steps
                        .last()
                        .path
                        .last(),
                )
                assertEquals(
                    route.steps.dropLast(1).map { it.path.last() },
                    route.steps.drop(1).map { it.path.first() },
                )
            }
        }

    @Test
    fun `knows only its own places`() =
        runBlocking {
            assertNull(Demonstration.find("Rio de Janeiro"))
            assertEquals(Demonstration.find(Demonstration.START), Demonstration.current())
        }
}
