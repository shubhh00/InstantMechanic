package com.app.instantmechanic

import com.app.instantmechanic.resources.Res
import com.app.instantmechanic.resources.app_name
import kotlin.test.Test
import kotlin.test.assertEquals

// Proves commonTest runs on both Android and iOS. Replace with real tests in phase 7.
class ScaffoldTest {

    @Test
    fun generatedResourcesAreVisibleFromCommonTest() {
        assertEquals("app_name", Res.string.app_name.key)
    }
}
