package business.services;

import business.models.Invoice;
import data.dao.InvoiceDAO;

import java.util.List;

/**
 * Service for handling invoice operations.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class InvoiceService {
    
    private final InvoiceDAO invoiceDAO;
    
    /**
     * Constructor
     */
    public InvoiceService(InvoiceDAO invoiceDAO) {
        this.invoiceDAO = invoiceDAO;
    }
    
    /**
     * Creates a new invoice
     * 
     * @param invoice the invoice to create
     * @return the created invoice, or null if creation fails
     */
    public Invoice createInvoice(Invoice invoice) {
        try {
            return invoiceDAO.create(invoice);
        } catch (Exception e) {
            System.err.println("Invoice creation error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets invoices for a member
     * 
     * @param memberId the member ID
     * @return list of invoices
     */
    public List<Invoice> getInvoicesForMember(int memberId) {
        try {
            return invoiceDAO.findByMemberId(memberId);
        } catch (Exception e) {
            System.err.println("Error getting invoices: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Settles an invoice by marking it as paid and linking it to a payment record.
     * 
     * @param invoiceId the invoice ID
     * @param paymentId the payment ID
     * @return true if successful, false otherwise
     */
    public boolean settleInvoice(int invoiceId, int paymentId) {
        try {
            Invoice invoice = invoiceDAO.findById(invoiceId);
            if (invoice != null) {
                invoice.markAsPaid(paymentId);
                invoiceDAO.update(invoice);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error settling invoice: " + e.getMessage());
            return false;
        }
    }
}
