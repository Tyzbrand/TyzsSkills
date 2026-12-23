package com.tyzsskills.integration.tyzs_lib.events;

import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class Event implements IEvent {
    private final HashSet<Runnable> listeners = new HashSet<>();

    @Override
    public void subscribe(@NotNull Runnable action){listeners.add(action);}

    @Override
    public void unsubscribe(@NotNull Runnable action){listeners.remove(action);}

    public void empty(){listeners.clear();}

    public void invoke(){
        for(var listener : Set.copyOf(listeners)) listener.run();
    }
}
