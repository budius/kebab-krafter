package com.diconium.mobile.tools.kebabkrafter.sample.integration

import com.diconium.mobile.tools.kebabkrafter.sample.CallScope
import com.diconium.mobile.tools.kebabkrafter.sample.gen.client.case.integerpath.services.case.integer.getPathIntStringPathStringsInPath
import com.diconium.mobile.tools.kebabkrafter.sample.gen.server.case.integerpath.controllers.case.integer.GetPathIntStringPathStringsInPath
import com.diconium.mobile.tools.kebabkrafter.sample.gen.server.case.integerpath.installCaseIntegerPathGeneratedRoutes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CaseIntegerPathTest {

    @Test
    fun testCase() {
        // given
        var inPathInt = 0
        var inPathStrings: List<String>? = null
        var inQueryInt = 0
        var inQueryStrings: List<String>? = null
        val ctrl = object : GetPathIntStringPathStringsInPath {
            override suspend fun CallScope.execute(
                pathInt: Int,
                pathStrings: List<String>,
                queryInt: Int,
                queryStrings: List<String>?,
            ) {
                inPathInt = pathInt
                inPathStrings = pathStrings
                inQueryInt = queryInt
                inQueryStrings = queryStrings
            }
        }

        kebabSelfTest(ctrl) {
            // when
            val result = client.getPathIntStringPathStringsInPath(42, listOf("a", "b", "c"), 99, listOf("x", "y", "z"))

            // then
            assertTrue(result.isSuccess)
            assertEquals(42, inPathInt)
            assertEquals(listOf("a", "b", "c"), inPathStrings)
            assertEquals(99, inQueryInt)
            assertEquals(listOf("x", "y", "z"), inQueryStrings)
        }
    }
}

private fun kebabSelfTest(controller: Any, block: suspend KebabSelfTest.() -> Unit) {
    kebabSelfTest(
        controller,
        install = { installCaseIntegerPathGeneratedRoutes(it) },
        block = block,
    )
}
