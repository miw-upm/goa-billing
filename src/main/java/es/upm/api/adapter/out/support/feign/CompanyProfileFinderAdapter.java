package es.upm.api.adapter.out.support.feign;

import es.upm.api.adapter.out.email.feign.GoaSupportClient;

import es.upm.api.domain.model.external.CompanyProfileFullSnapshot;
import es.upm.api.domain.model.external.CompanyProfileSnapshot;
import es.upm.api.domain.ports.out.support.CompanyProfileFinder;
import es.upm.miw.exception.BadGatewayException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class CompanyProfileFinderAdapter implements CompanyProfileFinder {
    private final GoaSupportClient goaSupportClient;
    private final GoaSupportCompanyClient goaSupportCompanyClient;

    @Override
    public CompanyProfileFullSnapshot readFull() {
        try {
            return this.goaSupportCompanyClient.readFullCompanyProfile();
        } catch (FeignException | RestClientException exception) {
            throw new BadGatewayException("No se pudo leer el perfil completo de goa-support", exception);
        }
    }

    @Override
    public byte[] readLogo() {
        try {
            return this.goaSupportClient.readCompanyLogo();
        } catch (FeignException | RestClientException exception) {
            throw new BadGatewayException("No se pudo leer el logo de goa-support", exception);
        }
    }

    @Override
    public byte[] readStamp() {
        try {
            return this.goaSupportCompanyClient.readCompanyStamp();
        } catch (FeignException | RestClientException exception) {
            throw new BadGatewayException("No se pudo leer el sello de goa-support", exception);
        }
    }

    @Override
    public CompanyProfileSnapshot read() {
        try {
            return this.goaSupportClient.readCompanyProfile();
        } catch (FeignException | RestClientException exception) {
            throw new BadGatewayException("No se pudo leer el perfil de goa-support", exception);
        }
    }
}

