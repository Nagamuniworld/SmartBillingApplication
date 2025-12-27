package billing.service;

import org.springframework.stereotype.Service;
import billing.model.Invoice;
import billing.model.InvoiceItem;
import billing.repository.InvoiceRepository;

import java.io.ByteArrayOutputStream;
import java.util.List;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    // Create invoice
    public Invoice createInvoice(Invoice invoice) {
        double total = invoice.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getProductQuantity())
                .sum();
        invoice.setTotalAmount(total);
        return invoiceRepository.save(invoice);
    }

    // Generate PDF
    public byte[] generateInvoicePDF(Invoice invoice) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("SMART BILLING INVOICE"));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph(" "));

            for (InvoiceItem item : invoice.getItems()) {
                double itemTotal = item.getProductQuantity() * item.getPrice();
                document.add(new Paragraph(
                        "Product: " + item.getProductName() +
                        "\nQuantity: " + item.getProductQuantity() +
                        "\nPrice: Rs." + item.getPrice() +
                        "\nItem Total: Rs." + itemTotal
                ));
                document.add(new Paragraph(" "));
            }

            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Grand Total: Rs." + invoice.getTotalAmount()));

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("PDF generation failed", e);
        }
        return out.toByteArray();
    }

    // Get all invoices
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    // Get invoice by ID
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id " + id));
    }

    // Update invoice
    public Invoice updateInvoice(Long id, Invoice updatedInvoice) {
        Invoice existing = getInvoiceById(id);
        existing.setCustomerName(updatedInvoice.getCustomerName());
        existing.setItems(updatedInvoice.getItems());
        double total = updatedInvoice.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getProductQuantity())
                .sum();
        existing.setTotalAmount(total);
        return invoiceRepository.save(existing);
    }

    // Delete invoice
    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }
}
