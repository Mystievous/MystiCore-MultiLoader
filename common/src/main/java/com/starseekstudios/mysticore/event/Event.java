package com.starseekstudios.mysticore.event;

import com.starseekstudios.mysticore.Constants;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * A list of listeners for one type of event. Listeners run in registration order. A listener that throws is logged
 * and skipped, so broken ones can't block the others.
 *
 * @param <E> the event object that listeners receive
 */
public final class Event<E> {

    private final String name;
    private final List<Consumer<E>> listeners = new CopyOnWriteArrayList<>();

    Event(String name) {
        this.name = name;
    }

    public void register(Consumer<E> listener) {
        listeners.add(listener);
    }

    @ApiStatus.Internal
    public void fire(E event) {
        for (Consumer<E> listener : listeners) {
            try {
                listener.accept(event);
            } catch (RuntimeException e) {
                Constants.LOG.error("A {} listener failed", name, e);
            }
        }
    }

}
