package com.cdac.harness.module1_ioc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class Module1IocTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private LibraryService libraryService;

    @Test
    void springContainerWiresDependenciesViaConstructorInjection() {
        assertNotNull(libraryService);
        libraryService.registerBook("Spring Boot in Action");
        assertTrue(libraryService.listBooks().contains("Spring Boot in Action"));
    }

    @Test
    void singletonVsPrototypeScopesBehaveAsExpected() {
        LibraryService s1 = context.getBean(LibraryService.class);
        LibraryService s2 = context.getBean(LibraryService.class);
        assertSame(s1, s2, "Default @Service scope is singleton (same instance)");

        RequestTracker t1 = context.getBean(RequestTracker.class);
        RequestTracker t2 = context.getBean(RequestTracker.class);
        assertNotSame(t1, t2, "@Scope(\"prototype\") must create a new instance each time");
        assertNotEquals(t1.getRequestId(), t2.getRequestId());
    }

    @Test
    void serviceValidatesBlankTitles() {
        assertThrows(IllegalArgumentException.class, () -> libraryService.registerBook("   "));
    }
}
