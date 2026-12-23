package es.codeurjcstudents.pcmod.events;

import java.util.Arrays;
import java.util.Objects;

public record PurchaseCompletedEvent(
    EventAction action,
    String name,
    String email,
    String purchaseIdString,
    byte[] invoiceData
) {

    @Override
    public boolean equals(Object object) {
      if (this == object) {
        return true;
      }
      if (!(object instanceof PurchaseCompletedEvent other)) {
        return false;
      }
      return action == other.action
          && Objects.equals(name, other.name)
          && Objects.equals(email, other.email)
          && Objects.equals(purchaseIdString, other.purchaseIdString)
          && Arrays.equals(invoiceData, other.invoiceData);
    }

    @Override
    public int hashCode() {
      int result = Objects.hash(action, name, email, purchaseIdString);
      return 31 * result + Arrays.hashCode(invoiceData);
    }

    @Override
    public String toString() {
      return "PurchaseCompletedEvent["
              + "action=" + action
              + ", name=" + name
              + ", email=" + email
              + ", purchaseIdString=" + purchaseIdString
              + ", invoiceData=" + Arrays.toString(invoiceData)
              + "]";
    }
}
