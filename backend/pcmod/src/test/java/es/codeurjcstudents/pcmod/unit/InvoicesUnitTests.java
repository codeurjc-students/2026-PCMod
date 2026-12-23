package es.codeurjcstudents.pcmod.unit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import es.codeurjcstudents.pcmod.enums.OrderStatus;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.service.InvoiceService;

@Tag("server-unit")
public class InvoicesUnitTests {

	@Test
	public void testGenerateInvoiceCreatesPdfWithOrderDetails() throws Exception {
		InvoiceService invoiceService = new InvoiceService();

		User user = new User("Example", "User", "example", "example address", "example@example.com", 
    null, "REGISTERED_USER");
		Order order = new Order(user, OrderStatus.FINISHED, "example address", 
        LocalDateTime.now(ZoneId.of("Europe/Madrid")));
		order.setTotalPrice(new BigDecimal("100.00"));
		OrderItem item = new OrderItem(order, null, 2, new BigDecimal("50.00"));
		item.setComponentName("example component");
		order.addItem(item);

		byte[] invoice = invoiceService.generateInvoice(order, "example-reference");

		PdfReader reader = new PdfReader(invoice);
		assertEquals(1, reader.getNumberOfPages());
		String text = new PdfTextExtractor(reader).getTextFromPage(1);
		assertTrue(text.contains("example-reference"));
		assertTrue(text.contains("Example User"));
		assertTrue(text.contains("example address"));
		assertTrue(text.contains("example component"));
		assertTrue(text.contains("2"));
		assertTrue(text.contains("50.00"));
		assertTrue(text.contains("100.00"));
		reader.close();
	}

	@Test
	public void testGenerateInvoiceHandlesError() {
		InvoiceService invoiceService = new InvoiceService();

		byte[] invoice = assertDoesNotThrow(
				() -> invoiceService.generateInvoice(null, "example-reference"));

		assertArrayEquals(new byte[0], invoice);
	}
}
