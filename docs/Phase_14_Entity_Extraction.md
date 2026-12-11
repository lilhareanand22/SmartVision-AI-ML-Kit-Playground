# 🔍 Phase 14: Entity Extraction

> **Phase**: 14  
> **Status**: Completed  
> **ML Kit API**: `com.google.mlkit:entity-extraction` (`16.0.0-beta6`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.entityextraction`  

---

## 1. What is ML Kit Entity Extraction?

Google ML Kit **Entity Extraction** is an on-device Named Entity Recognition (NER) and structured parsing API that identifies **11+ actionable entity types** inside unstructured text across 15 languages:

- **Contact & Action Entities**: `ADDRESS`, `EMAIL`, `PHONE`, `URL`
- **Temporal & Travel**: `DATE_TIME` (parsed into exact Unix epoch `timestampMillis` relative to a reference time/locale!), `FLIGHT_NUMBER` (airline + flight #)
- **Finance & Commerce**: `MONEY` (currency + integer/fractional parts), `IBAN` (country code + IBAN), `PAYMENT_CARD` (network + card number), `ISBN`, `TRACKING_NUMBER` (carrier + tracking ID)

---

## 2. How Does It Work Internally?

```
Raw Text ("Flight AA102 departs tomorrow at 9:30 AM...")
        │
        ▼
[1. Model Availability Check (`downloadModelIfNeeded`)]
   Downloads compact language-specific NER model (~5–15 MB) via RemoteModelManager.
        │
        ▼
[2. Span Tagging & Disambiguation (Bi-LSTM / CRF + Rule Validators)]
   Identifies `[start, end)` character spans and resolves overlapping entities.
   Applies checksum validation (Luhn for Payment Cards, Mod-97 for IBAN, ISBN-10/13).
        │
        ▼
[3. Structured Semantic Normalization]
   - Resolves relative dates ("tomorrow at 9:30 AM") to `DateTimeEntity.timestampMillis`
     using `referenceTime` and `referenceTimeZone`.
   - Extracts `FlightNumberEntity.airlineCode`, `MoneyEntity.unnormalizedCurrency`, etc.
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `EntityExtractorOptions.Builder(language)` | Configures extractor language (`ENGLISH`, `SPANISH`, `HINDI`, etc.). |
| `EntityExtraction.getClient(options)` | Factory creating an `EntityExtractor`. |
| `EntityExtractor.downloadModelIfNeeded()` | Downloads the language model if not already cached locally. |
| `EntityExtractionParams.Builder(text)` | Optional `setEntityTypesFilter()`, `setReferenceTime()`, `setReferenceTimeZone()`, `setPreferredLocale()`. |
| `EntityAnnotation` | Exposes `annotatedText`, `start`, `end`, and `entities: List<Entity>`. |
| `Entity` subclasses | `DateTimeEntity`, `FlightNumberEntity`, `MoneyEntity`, `TrackingNumberEntity`, `IbanEntity`, `IsbnEntity`, `PaymentCardEntity`. |

---

## 4. Implementation Walkthrough

### 4.1 Domain & Data Layer (`feature/entityextraction/`)
- `ExtractedEntityType`, `ExtractedEntityInfo`, `EntityExtractionResult`.
- `EntityExtractionProcessor`: Downloads model if needed, calls `annotate(params).awaitResult()`, maps every `Entity` subclass into structured `details` and actionable `actionUri`s (`tel:`, `mailto:`, `https://`, `geo:0,0?q=...`).
- `EntityExtractionRepositoryImpl` (`@DefaultDispatcher`) & `EntityExtractionModule` (`@ViewModelScoped`).

### 4.2 Presentation Layer (`feature/entityextraction/presentation/`)
- `EntityExtractionContract` & `EntityExtractionViewModel`: Pre-loads 3 rich domain samples (*Travel Itinerary*, *Invoice & Finance*, *Shipping & Books*) and supports filtering by `ExtractedEntityType`.
- `EntityExtractionScreen`: Uses `buildAnnotatedString` with `SpanStyle` to underline and highlight detected `[start..end]` spans inline, plus actionable cards with Copy and Open Action chips.

---

## 5. Real-World Use Cases & Business Applications

1. **Smart Messaging (Linkify 2.0)**: Auto-highlight dates ("Create Calendar Event"), addresses ("Open in Maps"), and tracking numbers ("Track Package") inside chat bubbles.
2. **Email & Travel Assistants**: Parse flight confirmations (`AA102`) and check-in dates offline to display rich boarding-pass cards.
3. **Expense & Fintech Apps**: Extract `MONEY` amounts and `IBAN` codes from OCR'd invoices (Phase 1 + Phase 14!).
4. **CRM & Lead Capture**: Auto-populate phone, email, and street address fields from pasted notes.
5. **E-Commerce & Logistics**: Detect carrier tracking numbers (UPS, FedEx, DHL) in support chats.

---

## 6. Performance Considerations

- **Filter `entityTypesFilter` When Needed**: If you only care about `DATE_TIME` and `ADDRESS`, pass `setEntityTypesFilter(setOf(Entity.TYPE_DATE_TIME, Entity.TYPE_ADDRESS))` in `EntityExtractionParams` to skip unneeded parsers.
- **Set `referenceTime` for Relative Dates**: For historical messages (e.g., an email received 3 days ago saying *"tomorrow"*), pass the message's `sentTimestamp` to `EntityExtractionParams.Builder(text).setReferenceTime(...)` so relative dates resolve accurately!
- **Close Extractor**: Call `extractor.close()` in `ViewModel.onCleared()`.

---

## 7. Top 10 Interview Questions & Answers

### Q1: How does ML Kit Entity Extraction resolve relative phrases like "next Friday at 5 PM"?
**Answer**:
`DateTimeEntity` resolves relative expressions against `EntityExtractionParams.referenceTime` (defaults to `System.currentTimeMillis()`) and `referenceTimeZone` (defaults to device timezone), returning an exact `timestampMillis` and `dateTimeGranularity` (`GRANULARITY_HOUR`, `GRANULARITY_DAY`, etc.).

---

### Q2: Why can a single `EntityAnnotation` contain multiple `Entity` objects?
**Answer**:
A single text span can legitimately match more than one entity type (for example, a 10-digit number might match both `TYPE_PHONE` and `TYPE_TRACKING_NUMBER`). `EntityAnnotation.entities` returns all matching interpretations so the app can choose based on context.

---

### Q3: How does ML Kit validate `IBAN`, `ISBN`, and `PAYMENT_CARD` entities?
**Answer**:
Beyond pattern/context matching, ML Kit applies mathematical checksum algorithms (**Luhn** check for payment cards, **Mod-97** for IBAN, **ISBN-10/13** check digits) to minimize false positives on random numbers.

---

### Q4: How do you render highlighted entity spans cleanly in Jetpack Compose?
**Answer**:
Use `buildAnnotatedString` and apply `addStyle(SpanStyle(...), start = entity.start, end = entity.end)` for each `EntityAnnotation`, always clamping `[start, end]` to `[0, sourceText.length]` to guard against index bounds issues.

---

### Q5: How does Entity Extraction differ from Android's legacy `Linkify`?
**Answer**:
`Linkify` uses static regexes (only URLs, emails, phones) and breaks on natural language like *"tomorrow at noon"* or *"Flight AA102"*. ML Kit Entity Extraction uses on-device ML + locale-aware parsers to extract 11 entity categories with structured semantic fields (`DateTimeEntity.timestampMillis`, `MoneyEntity.integerPart`, etc.).

---

### Q6: How do you combine Text Recognition (Phase 1) with Entity Extraction (Phase 14)?
**Answer**:
Pass `RecognizedTextResult.fullText` from Phase 1 OCR directly into `ExtractEntitiesUseCase(text)` to build a smart receipt/business-card scanner that extracts phone numbers, emails, totals (`MoneyEntity`), and dates offline!

---

### Q7: What is `EntityExtractor.downloadModelIfNeeded()`?
**Answer**:
Entity Extraction models are downloaded on demand per language (~5–15 MB). Calling `downloadModelIfNeeded(DownloadConditions)` ensures the model is cached locally before `annotate()` runs.

---

### Q8: How do you build a safe Google Maps intent for `Entity.TYPE_ADDRESS`?
**Answer**:
URL-encode the address string via `Uri.encode(annotatedText)` and construct `"geo:0,0?q=${Uri.encode(annotatedText)}"`, wrapped in `runCatching` in case no Maps app is installed.

---

### Q9: What does `DateTimeEntity.dateTimeGranularity` tell you?
**Answer**:
It indicates the precision of the parsed date/time (`GRANULARITY_YEAR`, `MONTH`, `DAY`, `HOUR`, `MINUTE`, `SECOND`), so your app knows whether to create an all-day calendar event (`DAY`) or a timed event (`HOUR`/`MINUTE`).

---

### Q10: Is Entity Extraction safe to run on sensitive financial or medical text?
**Answer**:
Yes—inference runs 100% on-device after the language model is downloaded, so PII (credit card numbers, IBANs, addresses, phone numbers) never leaves the user's phone.
