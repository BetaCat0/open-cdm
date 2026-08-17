/*
 * Copyright 2026 杭州开云集致科技有限公司
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.clougence.clouddm.console.web.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;

public class ClientIpUtilsTest {

    @Test
    public void shouldReturnFirstValidEntryOfXForwardedForChain() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "1.2.3.4, 10.0.0.1, 10.0.0.2");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("1.2.3.4", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldSkipUnknownEntriesInXForwardedFor() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "unknown, 1.2.3.4");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("1.2.3.4", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldTrimXForwardedForEntries() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", " 1.2.3.4 , 10.0.0.1");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("1.2.3.4", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldFallbackToXRealIpWhenXForwardedForIsBlank() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "");
        request.addHeader("X-Real-IP", "1.2.3.4");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("1.2.3.4", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldFallbackToXRealIpWhenXForwardedForIsAllUnknown() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "unknown, unknown");
        request.addHeader("X-Real-IP", "1.2.3.4");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("1.2.3.4", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldFallbackToRemoteAddrWhenXRealIpIsUnknown() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Real-IP", "unknown");
        request.setRemoteAddr("10.0.0.3");

        assertEquals("10.0.0.3", ClientIpUtils.getClientIp(request));
    }

    @Test
    public void shouldReturnRemoteAddrWhenNoForwardHeadersPresent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.3");

        assertEquals("10.0.0.3", ClientIpUtils.getClientIp(request));
    }
}
