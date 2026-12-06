# Dependency rules

1. Domain contains entities, value objects, policies, repository interfaces and use cases.
2. Data contains Room entities/DAOs, converters, mappers and repository implementations.
3. Presentation contains Compose UI, ViewModels, UiState and UiEvent.
4. Android framework types stay outside Domain.
5. Feature modules do not import another feature's Data or Presentation packages.
6. Cross-feature interaction uses public domain contracts or events.
7. XP uses integer hundredths and HALF_UP; never Float/Double.
8. Ledger records are append-only; corrections are compensating records.
