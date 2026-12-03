package es.upm.api.domain.ports.out.support;

import es.upm.miw.mail.Email;

public interface EmailWriter {
    void sendHtml(Email email, byte[] attachment, String fileName);
}
