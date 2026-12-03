package es.upm.api.adapter.out.support.feign;

import es.upm.api.configurations.FeignConfig;
import es.upm.api.domain.model.external.CompanyProfileSnapshot;
import es.upm.miw.mail.Email;
import feign.form.FormData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;

@FeignClient(name = GoaSupportClient.GOA_SUPPORT, configuration = FeignConfig.class)
public interface GoaSupportClient {
    String GOA_SUPPORT = "goa-support";
    String EMAILS = "/emails";
    String HTML = "/html";
    String ATTACHMENT = "/attachment";
    String COMPANY_PROFILE = "/company-profile";

    @GetMapping(COMPANY_PROFILE)
    CompanyProfileSnapshot readCompanyProfile();

    @GetMapping(value = COMPANY_PROFILE + "/logo", produces = MediaType.IMAGE_PNG_VALUE)
    byte[] readCompanyLogo();

    @PostMapping(value = EMAILS + HTML + ATTACHMENT, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    void sendHtml(
            @RequestPart("email") Email email,
            @RequestPart("attachment") FormData attachment);
}

