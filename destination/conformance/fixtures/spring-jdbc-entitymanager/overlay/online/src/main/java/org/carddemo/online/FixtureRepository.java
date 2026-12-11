package org.carddemo.online;

import jakarta.persistence.EntityManager;

class FixtureRepository {
    private final EntityManager em;

    FixtureRepository(EntityManager em) {
        this.em = em;
    }

    Object find(String key) {
        return em.find(Object.class, key);
    }
}
