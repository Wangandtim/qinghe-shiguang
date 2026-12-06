package com.ruoyi.framework.interceptor;

import com.ruoyi.common.annotation.RepeatSubmit;
import javax.servlet.http.HttpServletRequest;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import static org.junit.Assert.*;

public class RepeatSubmitInterceptorTest {
    private final TestInterceptor interceptor = new TestInterceptor();

    @Test
    public void ordinaryRequestDoesNotStopServerOrCheckDuplicates() throws Exception {
        assertTrue(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(),
                new HandlerMethod(new TestController(), "read")));
        assertEquals(0, interceptor.checks);
    }

    @Test
    public void firstSubmissionIsAllowed() throws Exception {
        assertTrue(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(),
                new HandlerMethod(new TestController(), "save")));
        assertEquals(1, interceptor.checks);
    }

    @Test
    public void duplicateSubmissionStillReturnsError() throws Exception {
        interceptor.duplicate = true;
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(new MockHttpServletRequest(), response,
                new HandlerMethod(new TestController(), "save")));
        assertTrue(response.getContentAsString().contains("duplicate request"));
    }

    public static class TestController {
        public void read() { }
        @RepeatSubmit(message = "duplicate request")
        public void save() { }
    }

    private static class TestInterceptor extends RepeatSubmitInterceptor {
        boolean duplicate;
        int checks;
        @Override
        public boolean isRepeatSubmit(HttpServletRequest request, RepeatSubmit annotation) {
            checks++;
            return duplicate;
        }
    }
}
