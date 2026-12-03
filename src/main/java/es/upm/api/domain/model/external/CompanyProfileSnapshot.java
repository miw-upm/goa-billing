package es.upm.api.domain.model.external;

public record CompanyProfileSnapshot(
        String tradeName, String legalName, String taxId, String streetAddress, String postalCode,
        String city, String province, String countryCode, String phone, String contactEmail,
        String privacyEmail, String website, String privacyPolicyUrl, String barRegistration
) {
}
