package es.upm.api.domain.model.external;

public record CompanyProfileFullSnapshot(String administrationName, String administrationEmail, BankAccount bankAccount) {

    public record BankAccount(String iban, String bankName, String accountHolder) {
    }
}
