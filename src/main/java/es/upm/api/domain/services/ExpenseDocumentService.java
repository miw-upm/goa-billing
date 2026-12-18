package es.upm.api.domain.services;

import es.upm.api.domain.ports.out.billing.ExpenseGateway;
import es.upm.api.domain.ports.out.support.DocumentStorage;
import es.upm.miw.exception.BadRequestException;
import es.upm.miw.exception.ConflictException;
import es.upm.miw.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseDocumentService {
    private final ExpenseGateway expenses;
    private final DocumentStorage storage;

    public synchronized void attach(UUID id, String filename, byte[] bytes) {
        String extension = StringUtils.getFilenameExtension(filename);
        if (bytes.length == 0 || extension == null || !extension.matches("[a-zA-Z0-9]+")) {
            throw new BadRequestException("Documento vacío o sin extensión válida");
        }
        var expense = expenses.read(id);
        if (expense.getDocumentPath() != null) {
            throw new ConflictException("El gasto ya tiene un documento");
        }
        String series = expense.getSeries();
        if (series == null || !series.matches("[0-9]{4}") || expense.getNumber() == null || expense.getNumber() < 1) {
            throw new BadRequestException("El gasto necesita una serie anual y un número válido");
        }
        String path = String.format(Locale.ROOT, "billing/%s/%s-%s-%04d.%s", series,
                expense.isCapital() ? "investment" : "expense", series, expense.getNumber(), extension.toLowerCase(Locale.ROOT));
        expenses.attachDocument(id, storage.upload(path, bytes));
    }

    public DocumentStorage.Content read(UUID id) {
        String path = expenses.read(id).getDocumentPath();
        if (!StringUtils.hasText(path)) {
            throw new NotFoundException("Gasto sin documento");
        }
        return storage.read(path);
    }
}
