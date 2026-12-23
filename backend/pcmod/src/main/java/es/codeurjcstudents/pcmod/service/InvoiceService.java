package es.codeurjcstudents.pcmod.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.Image;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;

@Service
public class InvoiceService {

  private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

  private static final Color COLOR_INK = new Color(0x1B, 0x2B, 0x1D);
  private static final Color COLOR_MUTED = new Color(0x66, 0x56, 0x4C);
  private static final Color COLOR_SURFACE = new Color(0xFF, 0xFF, 0xFF);
  private static final Color COLOR_PAGE = new Color(0xFF, 0xF8, 0xF2);
  private static final Color COLOR_LINE = new Color(0xF0, 0xD8, 0xC5);
  private static final Color COLOR_BRAND_DARK = new Color(0x8F, 0x35, 0x0D);
  private static final Color COLOR_PRINCIPAL = new Color(0xF9, 0x5E, 0x00);
  private static final Color COLOR_FOOTER_MUTED = new Color(0xF5, 0xD9, 0xC5);
  private static final Color COLOR_SECTION = new Color(0xDF, 0xDC, 0xDC);

  public byte[] generateInvoice(Order order, String purchaseIdString) {
    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

      Document document = new Document(PageSize.A4, 48f, 48f, 48f, 68f);
      PdfWriter writer = PdfWriter.getInstance(document, outputStream);
      document.open();

      PdfContentByte canvas = writer.getDirectContentUnder();
      canvas.setColorFill(COLOR_PAGE);
      canvas.rectangle(0, 0, document.getPageSize().getWidth(), document.getPageSize().getHeight());
      canvas.fill();

      Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, COLOR_PRINCIPAL);
      Font infoLabelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, COLOR_INK);
      Font infoValueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, COLOR_INK);
      Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, COLOR_SURFACE);
      Font tableCellFont = FontFactory.getFont(FontFactory.HELVETICA, 10, COLOR_INK);
      Font totalsFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_BRAND_DARK);
      Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 9, COLOR_MUTED);

      // Logo Header
      InputStream inputStream = new ClassPathResource("sample_images/Full_Logo.png").getInputStream();
      Image logo = Image.getInstance(inputStream.readAllBytes());
      logo.scaleToFit(150, 60);
      logo.setAlignment(Element.ALIGN_CENTER);
      logo.setSpacingAfter(14f);
      document.add(logo);

      // Title
      Paragraph title = new Paragraph("Factura de compra", titleFont);
      title.setAlignment(Element.ALIGN_CENTER);
      title.setSpacingAfter(10f);
      document.add(title);

      // Purchase data
      Paragraph ref = new Paragraph("Referencia: ", infoLabelFont);
      ref.add(new Chunk(purchaseIdString, infoValueFont));
      ref.setSpacingAfter(4f);
      document.add(ref);

      Paragraph date = new Paragraph("Fecha: ", infoLabelFont);
      date.add(new Chunk(order.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), infoValueFont));
      date.setSpacingAfter(4f);
      document.add(date);

      String fullName = order.getUser().getName() + " " + order.getUser().getSurname();
      String shippingAddress = order.getShippingAddress();
      Paragraph userParagraph = new Paragraph("Cliente: ", infoLabelFont);
      userParagraph.add(new Chunk(fullName, infoValueFont));
      userParagraph.setSpacingAfter(4f);
      document.add(userParagraph);

      Paragraph userAddress = new Paragraph("Dirección de entrega: ", infoLabelFont);
      userAddress.add(new Chunk(shippingAddress, infoValueFont));
      userAddress.setSpacingAfter(15f);
      document.add(userAddress);

      // Purchase items table
      PdfPTable table = new PdfPTable(4);
      table.setWidthPercentage(100);
      table.setWidths(new float[] { 4.2f, 1.6f, 1.2f, 1.8f });
      table.setHeaderRows(1);
      table.setSpacingAfter(0f);

      addHeaderCell(table, "Producto", tableHeaderFont, Element.ALIGN_LEFT);
      addHeaderCell(table, "Precio ud.", tableHeaderFont, Element.ALIGN_RIGHT);
      addHeaderCell(table, "Cantidad", tableHeaderFont, Element.ALIGN_RIGHT);
      addHeaderCell(table, "Total producto", tableHeaderFont, Element.ALIGN_RIGHT);

      for (OrderItem item : order.getItems()) {
        BigDecimal unitPrice = item.getUnitPriceAtPurchase();
        BigDecimal productTotalPrice = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        addBodyCell(table, item.getComponentName(), tableCellFont, Element.ALIGN_LEFT);
        addBodyCell(table, unitPrice + " €", tableCellFont, Element.ALIGN_RIGHT);
        addBodyCell(table, String.valueOf(item.getQuantity()), tableCellFont, Element.ALIGN_RIGHT);
        addBodyCell(table, productTotalPrice + " €", tableCellFont, Element.ALIGN_RIGHT);
      }

      // Total price row
      PdfPCell totalLabel = new PdfPCell(new Phrase("Precio total", totalsFont));
      totalLabel.setColspan(3);
      totalLabel.setHorizontalAlignment(Element.ALIGN_LEFT);
      totalLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);
      totalLabel.setBackgroundColor(COLOR_SECTION);
      totalLabel.setBorderColor(COLOR_LINE);
      totalLabel.setBorderWidth(0.75f);
      totalLabel.setPadding(8f);
      table.addCell(totalLabel);

      PdfPCell totalValue = new PdfPCell(new Phrase(order.getTotalPrice() + " €", totalsFont));
      totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
      totalValue.setVerticalAlignment(Element.ALIGN_MIDDLE);
      totalValue.setBackgroundColor(COLOR_PRINCIPAL);
      totalValue.setBorderColor(COLOR_LINE);
      totalValue.setBorderWidth(0.75f);
      totalValue.setPadding(8f);
      totalValue.setPhrase(new Phrase(order.getTotalPrice() + " €", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_SURFACE)));
      table.addCell(totalValue);

      document.add(table);

      // Footer
      PdfContentByte over = writer.getDirectContent();
      over.setColorStroke(COLOR_FOOTER_MUTED);
      over.setLineWidth(1f);
      over.moveTo(document.left(), document.bottom() - 10f);
      over.lineTo(document.right(), document.bottom() - 10f);
      over.stroke();

      ColumnText.showTextAligned(
        over,
        Element.ALIGN_CENTER,
        new Phrase("Si tiene alguna duda con su pedido, escriba a pcmod.store.tfg@gmail.com", footerFont),
        (document.left() + document.right()) / 2f,
        document.bottom() - 26f,
        0f
      );

      document.close();
      return outputStream.toByteArray();
    } catch (Exception e) {
      log.error("Error al generar la factura PDF: ", e);
      return new byte[0];
    }
  }

  private void addHeaderCell(PdfPTable table, String text, Font font, int align) {
    PdfPCell cell = new PdfPCell(new Phrase(text, font));
    cell.setHorizontalAlignment(align);
    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
    cell.setPaddingTop(8f);
    cell.setPaddingBottom(8f);
    cell.setPaddingLeft(6f);
    cell.setPaddingRight(6f);
    cell.setBackgroundColor(COLOR_PRINCIPAL);
    cell.setBorderColor(COLOR_PRINCIPAL);
    cell.setBorderWidth(0.75f);
    table.addCell(cell);
  }

  private void addBodyCell(PdfPTable table, String text, Font font, int align) {
    PdfPCell cell = new PdfPCell(new Phrase(text, font));
    cell.setHorizontalAlignment(align);
    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
    cell.setPaddingTop(7f);
    cell.setPaddingBottom(7f);
    cell.setPaddingLeft(6f);
    cell.setPaddingRight(6f);
    cell.setBackgroundColor(COLOR_SURFACE);
    cell.setBorderWidth(0.75f);
    cell.setBorderColor(COLOR_LINE);
    table.addCell(cell);
  }
}
