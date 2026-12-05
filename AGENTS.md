# Guía de estilo y arquitectura de goa-billing

`goa-billing` gestiona facturas, gastos, pagos e informes fiscales. Sigue la misma arquitectura de puertos y adaptadores que `goa-engagement`. Las versiones de Java, Spring Boot y Spring Cloud se consultan en el `pom.xml`.

## Arquitectura general

```text
Cliente -> goa-gateway -> goa-billing
goa-billing -> MongoDB
goa-billing -> goa-user / goa-engagement / goa-support (Feign)
```

El gateway y los microservicios usan Eureka para el registro y descubrimiento de servicios. Billing incorpora `goa-commons` como biblioteca.

## Estructura

```text
es.upm.api/
  adapter/
    in/resources/
      dtos/
      httperrors/
    out/
      billing/mongo/
        expense/
        invoice/
        payment/
      engagement/feign/
      support/feign/
      user/feign/
  domain/
    model/
      creation/
      criteria/
      external/
      report/
      validations/
    ports/out/
      billing/
      engagement/
      support/
      user/
    services/
  configurations/
```

## Entrada HTTP

Los recursos `InvoiceResource`, `ExpenseResource`, `PaymentResource` y `TaxAgencyResource` exponen las operaciones de facturación. `SystemResource` expone información del servicio.

- Los controladores usan el sufijo `Resource`, definen las rutas mediante constantes y delegan los casos de uso en los servicios de dominio.
- Los contratos específicos de HTTP se sitúan en `adapter.in.resources.dtos`. Por ejemplo, `InvoiceCreationDto` representa la entrada para crear una factura, y `Model130Dto` y `Model303Dto` representan respuestas fiscales.
- La autorización de los recursos se expresa con `@PreAuthorize` y las constantes de `Security`. Las reglas de acceso HTTP están en `ResourceServerConfig`.
- `ApiExceptionHandler` traduce las excepciones a respuestas HTTP.

## Dominio y puertos

`Invoice`, `Expense` y `Payment` son los modelos principales. Los servicios coordinan sus casos de uso. Por ejemplo, al facturar una hoja de encargo, `InvoiceService` consulta la hoja mediante `EngagementGateway` y persiste la factura mediante `InvoiceGateway`. Los adaptadores implementan ambos contratos fuera del dominio.

- `model.creation` contiene los datos de las operaciones de creación y rectificación. `model.criteria` agrupa los filtros de búsqueda con sufijo `FindCriteria`.
- `model.external` contiene los datos que billing utiliza de otros servicios, con sufijo `Snapshot`.
- `model.report` contiene los resultados y tipos de los informes fiscales. `model.validations` agrupa las validaciones propias de facturación.
- `InvoicePdfService` se ocupa del PDF de factura y `InvoiceTemplateService` de la plantilla del correo. `CompanyProfileService` proporciona los datos de empresa obtenidos de support.

## Persistencia MongoDB

Los adaptadores de `adapter.out.billing.mongo` implementan `ExpenseGateway`, `InvoiceGateway` y `PaymentGateway`. Cada paquete agrupa adaptador, repositorio y entidades de su agregado.

Las entidades llevan el sufijo `Entity` y encapsulan el mapeo entre el dominio y MongoDB. Al modificar ese mapeo, hay que conservar el formato de los documentos existentes. En facturas, gastos y pagos, el identificador es `UUID` en el dominio y `String` en la entidad Mongo.

## Integraciones externas

| Servicio | Cliente Feign | Responsabilidad |
| --- | --- | --- |
| goa-user | `GoaUserClient` | Consulta de usuarios y consumo de enlaces de acceso. |
| goa-engagement | `EngagementWebClient` | Lectura y cierre de hojas de encargo. |
| goa-support | `GoaSupportClient` | Perfil público, logo y envío de correo HTML con adjunto. |
| goa-support | `GoaSupportCompanyClient` | Perfil completo de empresa y sello. |

Los servicios de dominio acceden a estas integraciones mediante los puertos de salida. `FeignConfig` reenvía el JWT de la petición cuando está disponible y usa el token técnico de `TokenManager` en su ausencia. `GoaSupportCompanyClient` usa siempre el token técnico.

## Configuración y pruebas

La configuración técnica reside en `configurations`. `DatabaseSeederDev` carga datos de ejemplo en los perfiles `dev` y `test`.

Las pruebas siguen las convenciones `*Test` para pruebas unitarias o de repositorio, `*IT` para integración y `*FT` para pruebas funcionales. `InvoicePdfCheck` permite comprobar el PDF de factura.
