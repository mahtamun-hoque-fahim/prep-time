package com.preptime.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateTest {
    private fun manifest(code: Long, apk: String = "https://example.com/a.apk") =
        """{"versionCode":$code,"versionName":"1.$code","apk":"$apk","notes":["x"],"extra":1}"""

    @Test fun newerIsOffered() = assertEquals(3L, newerRelease(manifest(3), 2)?.versionCode)

    @Test fun sameOrOlderIsIgnored() {
        assertNull(newerRelease(manifest(2), 2))
        assertNull(newerRelease(manifest(1), 2))
    }

    @Test fun badTextIsIgnored() {
        assertNull(newerRelease("<html>404</html>", 2))
        assertNull(newerRelease("""{"versionCode":3}""", 2))
    }

    @Test fun plainHttpIsRefused() = assertNull(newerRelease(manifest(3, "http://example.com/a.apk"), 2))
}
