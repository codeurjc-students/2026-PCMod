package es.codeurjcstudents.pcmod.events;

public record RegisterEvent(
    EventAction action,
    String name,
    String email
) {}
