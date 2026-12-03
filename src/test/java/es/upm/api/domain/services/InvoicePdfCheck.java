package es.upm.api.domain.services;

import es.upm.api.configurations.DatabaseSeederDev;
import es.upm.api.domain.model.Invoice;
import es.upm.api.domain.model.OriginalInvoice;
import es.upm.api.domain.model.external.CompanyProfileFullSnapshot;
import es.upm.api.domain.model.external.CompanyProfileSnapshot;
import es.upm.api.domain.ports.out.billing.PaymentGateway;
import es.upm.api.domain.ports.out.engagement.EngagementGateway;
import es.upm.api.domain.ports.out.user.UserFinder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@ActiveProfiles("test")
class InvoicePdfCheck {
    private static final Logger LOG = LogManager.getLogger(InvoicePdfCheck.class);
    private static final String TEST_IBAN = "ES0000000000000000000000";

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InvoicePdfService invoicePdfService;

    @MockitoBean
    private PaymentGateway paymentGateway;

    @MockitoBean
    private EngagementGateway engagementGateway;

    @MockitoBean
    private UserFinder userFinder;

    @MockitoBean
    private CompanyProfileService companyProfileService;

    @BeforeEach
    void configureCompanyProfile() throws IOException {
        given(this.companyProfileService.read()).willReturn(new CompanyProfileSnapshot(
                "Despacho de prueba", "Responsable de prueba", "00000000T", "Calle de prueba, 1", "28000",
                "Madrid", "Madrid", "ES", "+34 600 000 000", "contacto@example.com",
                "privacidad@example.com", "https://example.com", "https://example.com/privacidad", "000 del ICAM"
        ));
        given(this.companyProfileService.readFull()).willReturn(new CompanyProfileFullSnapshot(
                "Administración", "administracion@example.com",
                new CompanyProfileFullSnapshot.BankAccount(TEST_IBAN, "Banco de prueba", "Titular de prueba")
        ));
        ByteArrayOutputStream image = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB), "png", image);
        given(this.companyProfileService.readImages()).willReturn(
                new CompanyProfileService.PdfImages(image.toByteArray(), image.toByteArray()));
    }

    @Test
    void testGenerateIssuedInvoicePdfCheck() throws Exception {
        byte[] pdf = this.invoiceService.generatePdf(UUID.fromString(DatabaseSeederDev.ID_14));
        assertThat(this.firstPage(pdf)).contains("Despacho de prueba", "Responsable de prueba", TEST_IBAN);
        Path output = Path.of("target", "invoice-issued-check.pdf");
        Files.write(output, pdf);
        LOG.info("PDF generado en: {}", output.toAbsolutePath());
    }

    @Test
    void testGenerateProformaInvoicePdfCheck() throws Exception {
        byte[] pdf = this.invoiceService.generatePdf(UUID.fromString(DatabaseSeederDev.ID_15));
        assertThat(this.firstPage(pdf)).contains("PROFORMA", "Despacho de prueba").doesNotContain(TEST_IBAN);
        Path output = Path.of("target", "invoice-second-check.pdf");
        Files.write(output, pdf);
        LOG.info("PDF generado en: {}", output.toAbsolutePath());
    }

    @Test
    void testGenerateRectificationInvoicePdfCheck() throws Exception {
        Invoice invoice = this.invoiceService.read(UUID.fromString(DatabaseSeederDev.ID_18));
        invoice.setOriginalInvoice(OriginalInvoice.builder()
                .series(invoice.getSeries())
                .number(invoice.getNumber())
                .emissionDate(invoice.getEmissionDate())
                .reason("Rectificación de prueba")
                .build());
        byte[] pdf = this.invoicePdfService.generatePdf(invoice, false);
        assertThat(this.firstPage(pdf)).contains("RECTIFICATIVA", "Despacho de prueba");
    }

    private String firstPage(byte[] pdf) throws IOException {
        PdfReader reader = new PdfReader(pdf);
        try {
            return new PdfTextExtractor(reader).getTextFromPage(1);
        } finally {
            reader.close();
        }
    }
}
