package es.codeurjcstudents.pcmod.integration;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import es.codeurjcstudents.pcmod.enums.OrderStatus;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.service.InvoiceService;

@Tag("server-integration")
@SpringBootTest
@Testcontainers
public class InvoicesIntegrationTests {

	@Container
	private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:8.4")
			.withDatabaseName("TestDB")
			.withUsername("TestDBUser")
			.withPassword("TestDBPassword");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url",
				() -> mysqlContainer.getJdbcUrl() + "?useSSL=false&allowPublicKeyRetrieval=true");
		registry.add("spring.datasource.username", mysqlContainer::getUsername);
		registry.add("spring.datasource.password", mysqlContainer::getPassword);
		registry.add("spring.datasource.driver-class-name", mysqlContainer::getDriverClassName);
	}

	@Autowired
	private InvoiceService invoiceService;

	@Test
	void generateInvoiceCreatesPdfWithOrderDetails() throws Exception {
		User user = new User("Example", "User", "example", "example address", "example@example.com", 
    null,	"REGISTERED_USER");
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
	void generateInvoiceHandlesError() {
		byte[] invoice = assertDoesNotThrow(
				() -> invoiceService.generateInvoice(null, "example-reference"));

		assertArrayEquals(new byte[0], invoice);
	}
}
