package es.upm.api.domain.services;

import es.upm.api.domain.model.Expense;
import es.upm.api.domain.ports.out.billing.ExpenseGateway;
import es.upm.api.domain.ports.out.support.DocumentStorage;
import es.upm.miw.exception.BadGatewayException;
import es.upm.miw.exception.ConflictException;
import es.upm.miw.exception.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseDocumentServiceTest {
    private final ExpenseGateway gateway = mock(ExpenseGateway.class);
    private final DocumentStorage storage = mock(DocumentStorage.class);
    private final ExpenseDocumentService service = new ExpenseDocumentService(gateway, storage);
    private final UUID id = UUID.randomUUID();
    private final byte[] bytes = {1, 2};
    private final Expense expense = Expense.builder().id(id).series("2026").number(38).depreciationRate(100).build();

    @Test
    void attachesToLegacyExpenseWithoutInvoiceNumber() {
        when(gateway.read(id)).thenReturn(expense);
        String path = "billing/2026/expense-2026-0038.pdf";
        when(storage.upload(path, bytes)).thenReturn(path);
        assertThrows(NotFoundException.class, () -> service.read(id));
        service.attach(id, "original.PDF", bytes);
        verify(gateway).attachDocument(id, path);
    }

    @Test
    void manualInvestmentUsesSeparateNumbering() {
        expense.setDepreciationRate(25);
        when(gateway.read(id)).thenReturn(expense);
        service.attach(id, "imagen.JPG", bytes);
        verify(storage).upload("billing/2026/investment-2026-0038.jpg", bytes);
    }

    @Test
    void usesStoredPathAndRejectsReplacement() {
        expense.setDocumentPath("original.pdf");
        when(gateway.read(id)).thenReturn(expense);
        service.read(id);
        verify(storage).read("original.pdf");
        assertThrows(ConflictException.class, () -> service.attach(id, "other.pdf", bytes));
        verifyNoMoreInteractions(storage);
    }

    @Test
    void failedUploadDoesNotLinkDocument() {
        when(gateway.read(id)).thenReturn(expense);
        when(storage.upload(anyString(), any())).thenThrow(new BadGatewayException("Unavailable"));
        assertThrows(BadGatewayException.class, () -> service.attach(id, "scan.pdf", bytes));
        verify(gateway, never()).attachDocument(any(), any());
    }
}
