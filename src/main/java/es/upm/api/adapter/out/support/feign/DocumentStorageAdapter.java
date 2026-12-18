package es.upm.api.adapter.out.support.feign;

import es.upm.api.domain.ports.out.support.DocumentStorage;
import es.upm.miw.exception.BadRequestException;
import es.upm.miw.exception.ConflictException;
import es.upm.miw.exception.NotFoundException;
import feign.FeignException;
import feign.form.FormData;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DocumentStorageAdapter implements DocumentStorage {
    private final GoaSupportClient support;

    @Override
    public String upload(String reference, byte[] file) {
        try {
            return support.upload(reference, new FormData(MediaType.APPLICATION_OCTET_STREAM_VALUE, filename(reference), file));
        } catch (FeignException.Conflict exception) {
            throw new ConflictException("El documento ya existe");
        } catch (FeignException.BadRequest exception) {
            throw new BadRequestException("Extensión o referencia de documento no permitida");
        }
    }

    @Override
    public Content read(String reference) {
        try {
            var response = support.read(reference);
            if (!response.hasBody()) {
                throw new NotFoundException("Documento no disponible");
            }
            MediaType type = response.getHeaders().getContentType();
            return new Content(filename(reference), type == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : type.toString(),
                    response.getBody());
        } catch (FeignException.NotFound exception) {
            throw new NotFoundException("Documento no encontrado");
        }
    }

    private static String filename(String reference) {
        return reference.substring(reference.lastIndexOf('/') + 1);
    }
}
