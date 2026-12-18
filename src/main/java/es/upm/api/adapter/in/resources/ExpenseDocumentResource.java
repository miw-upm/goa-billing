package es.upm.api.adapter.in.resources;

import es.upm.api.domain.services.ExpenseDocumentService;
import es.upm.miw.security.Security;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping(ExpenseResource.EXPENSES + "/{id}/document")
@PreAuthorize(Security.ADMIN_MANAGER_LAWYER_OPERATOR)
@RequiredArgsConstructor
public class ExpenseDocumentResource {
    private final ExpenseDocumentService documents;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void attach(@PathVariable UUID id, @RequestPart("file") MultipartFile file) throws IOException {
        documents.attach(id, file.getOriginalFilename(), file.getBytes());
    }

    @GetMapping
    public ResponseEntity<byte[]> read(@PathVariable UUID id) {
        var document = documents.read(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(document.filename()).build().toString())
                .body(document.bytes());
    }
}
