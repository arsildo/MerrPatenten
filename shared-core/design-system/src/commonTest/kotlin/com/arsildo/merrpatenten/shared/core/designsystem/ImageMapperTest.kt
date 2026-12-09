package com.arsildo.merrpatenten.shared.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageMapperTest {

    @Test
    fun hasImageResourceMatchesGetImageResourceForAllIds() {
        for (id in -1..1100) {
            assertEquals(
                expected = getImageResource(id) != null,
                actual = hasImageResource(id),
                message = "Mismatch for image id $id",
            )
        }
    }
}
