package es.upm.api.domain.services;

import es.upm.api.domain.model.external.CompanyProfileSnapshot;
import es.upm.miw.exception.InfrastructureException;
import es.upm.miw.mail.Email;
import es.upm.miw.mail.EmailTemplateRenderer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class InvoiceTemplateService {
    private static final String SUBJECT = "Factura generada";
    private static final String HTML_TEMPLATE_PATH = "templates/issued-invoice.html";

    private final CompanyProfileService companyProfileService;

    public Email buildHtmlEmail(String to, String firstName) {
        CompanyProfileSnapshot company = this.companyProfileService.read();
        if (company == null) {
            throw new InfrastructureException("El perfil de empresa no está disponible");
        }
        String body = EmailTemplateRenderer.render(HTML_TEMPLATE_PATH, Map.of(
                "FIRST_NAME", firstName,
                "COMPANY_NAME", HtmlUtils.htmlEscape(company.tradeName()),
                "COMPANY_ADDRESS", HtmlUtils.htmlEscape(company.streetAddress()),
                "COMPANY_PHONE", HtmlUtils.htmlEscape(company.phone()),
                "PRIVACY_EMAIL", HtmlUtils.htmlEscape(company.privacyEmail())
        ));
        return Email.builder().to(to).subject(SUBJECT).body(body).build();
    }
}
