package es.codeurjcstudents.pcmod.events;

public record PurchaseCompletedEvent(
    EventAction action,
    String name,
    String email,
    String purchaseIdString,
    byte[] invoiceData
) {}
