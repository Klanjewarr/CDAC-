package com.cdac.harness.module1_ioc;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @Repository marks this as a Spring-managed data-access bean (Singleton by default).
 */
@Repository
public class InMemoryBookCatalog implements BookCatalog {

    private final List<String> titles = new ArrayList<>();

    @Override
    public void addTitle(String title) {
        titles.add(title);
    }

    @Override
    public List<String> findAllTitles() {
        return Collections.unmodifiableList(titles);
    }
}
