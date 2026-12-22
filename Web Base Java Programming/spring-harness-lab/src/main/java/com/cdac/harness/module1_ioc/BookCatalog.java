package com.cdac.harness.module1_ioc;

import java.util.List;

/**
 * Abstraction for storing and retrieving book titles.
 * Programming to an interface is what makes Dependency Injection (DI) powerful.
 */
public interface BookCatalog {
    void addTitle(String title);
    List<String> findAllTitles();
}
