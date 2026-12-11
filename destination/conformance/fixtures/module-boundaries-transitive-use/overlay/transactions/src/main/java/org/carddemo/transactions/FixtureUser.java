package org.carddemo.transactions;

import org.carddemo.cards.api.FixtureProbe;

final class FixtureUser {
    String read(FixtureProbe p) {
        return p.id();
    }
}
