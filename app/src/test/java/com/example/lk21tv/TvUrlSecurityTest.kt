package com.example.lk21tv

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TvUrlSecurityTest {

    @Test
    fun `allows official https root and subdomains`() {
        assertTrue(TvUrlSecurity.isAllowedNavigationUrl("https://tv14.lk21official.cc/"))
        assertTrue(TvUrlSecurity.isAllowedNavigationUrl("https://lk21official.cc/movie/sample"))
        assertTrue(TvUrlSecurity.isAllowedNavigationUrl("https://tv15.lk21official.cc/watch/123"))
    }

    @Test
    fun `blocks cleartext http and untrusted domains`() {
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("http://tv14.lk21official.cc/"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("https://evil.example.com/"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("https://lk21official.cc.evil.com/"))
    }

    @Test
    fun `blocks dangerous schemes`() {
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("javascript:alert(1)"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("file:///etc/passwd"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("intent://scan/#Intent;scheme=zxing;end"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("data:text/html,<script>alert(1)</script>"))
        assertFalse(TvUrlSecurity.isAllowedNavigationUrl("content://media/external/images/media"))
    }
}
