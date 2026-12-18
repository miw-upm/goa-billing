package es.upm.api.adapter.out.billing.mongo.expense;

import es.upm.api.domain.model.Expense;
import es.upm.api.domain.model.TaxCategory;
import es.upm.api.domain.model.external.EngagementSnapshot;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class ExpenseEntity {
    @Id
    private String id;
    private LocalDateTime recordedAt;
    private String series;
    private Integer number;
    private String invoiceNumber;
    private String engagementId;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal baseAmount;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal deductibleAmount;
    private Integer vatRate;
    private SupplierInfoEntity supplier;
    private TaxCategory taxCategory;
    @NotNull
    private Integer depreciationRate;
    private LocalDate issueDate;
    private String description;
    private BigDecimal withholdingTax;
    private String documentPath;

    public ExpenseEntity(Expense expense) {
        BeanUtils.copyProperties(expense, this);
        this.id = expense.getId() == null ? null : expense.getId().toString();
        this.engagementId = expense.getEngagement() == null || expense.getEngagement().getId() == null
                ? null : expense.getEngagement().getId().toString();
        this.supplier = expense.getSupplier() == null ? null : new SupplierInfoEntity(expense.getSupplier());
    }

    public Expense toDomain() {
        Expense expense = new Expense();
        BeanUtils.copyProperties(this, expense);
        expense.setId(this.id == null ? null : UUID.fromString(this.id));
        expense.setEngagement(this.engagementId == null ? null
                : EngagementSnapshot.builder().id(UUID.fromString(this.engagementId)).build());
        expense.setSupplier(this.supplier == null ? null : this.supplier.toDomain());
        return expense;
    }
}
