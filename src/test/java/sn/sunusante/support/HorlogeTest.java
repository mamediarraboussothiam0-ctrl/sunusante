package sn.sunusante.support;

import sn.sunusante.Contexte;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Horloge contrôlable pour tester délais, expirations et verrouillages sans attendre. */
public final class HorlogeTest extends Clock {

    private volatile Instant instant;

    public HorlogeTest(LocalDateTime depart) {
        this.instant = depart.atZone(Contexte.DAKAR).toInstant();
    }

    public void avancer(Duration d) {
        instant = instant.plus(d);
    }

    @Override
    public ZoneId getZone() {
        return Contexte.DAKAR;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
