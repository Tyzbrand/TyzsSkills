package com.tyzsskills.integration.tyzs_lib.events;

import org.jetbrains.annotations.NotNull;

public interface IEvent {
    void subscribe(@NotNull Runnable action);
    void unsubscribe(@NotNull Runnable action);
}
