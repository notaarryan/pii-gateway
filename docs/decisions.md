# Design decisions

Short records of the design choices behind the detection model: the context, the decision, why, and what was rejected.

## 1. Fail fast with `requireNonNull` in `PiiMatches`
**Context:** The `PiiMatches` helpers can receive a null list or a null `PiiType` from calling code.
**Decision:** Throw immediately with `Objects.requireNonNull`.
**Why:** A null here is a bug in our own code, not user input. Failing fast points straight at the bug. An empty result would silently mean "no PII found", and unmasked text could reach the AI. The gateway must fail closed.
**Alternative rejected:** Returning `Optional.empty()` or an empty list/map, which hides the bug behind what looks like a valid "no matches" answer.

## 2. `PiiMatch` as a record
**Context:** A match carries a type, start, end and value.
**Decision:** An immutable record with a validating compact constructor.
**Why:** Once validated, a match can never be changed into an invalid state. Accessors, `equals` and `hashCode` come for free.
**Alternative rejected:** A regular class with getters and setters: mutable (it could become invalid after validation) and full of boilerplate.

## 3. Half-open intervals `[start, end)`
**Context:** A match needs its position in the original text.
**Decision:** `start` is inclusive, `end` is exclusive.
**Why:** `text.substring(start, end)` returns exactly the value, length is `end - start`, and adjacent matches don't overlap. It's the same convention as Java's `String` and `List` APIs, so there's no `+1`/`-1` anywhere.
**Alternative rejected:** An inclusive end, which needs `+1` everywhere and invites off-by-one bugs.

## 4. No raw PII in `toString` or exception messages
**Context:** Objects and exceptions end up in logs and stack traces.
**Decision:** `toString` masks the value; exception messages never include it.
**Why:** Logs are stored, copied and read by many people and tools. A PII gateway that leaks PII into its own logs defeats its purpose and creates a privacy-compliance problem.
**Alternative rejected:** The default record `toString`, which prints every field, including the value.

## 5. `PiiMatches` as a static utility class
**Context:** Helpers such as `sortedByStart` operate on lists of matches.
**Decision:** A `final` class with static methods and a private constructor.
**Why:** The helpers are stateless (list in, result out), so there is nothing to instantiate. The private constructor blocks pointless instances. Same pattern as `java.util.Collections`.
**Alternative rejected:** Methods on `PiiMatch` (a single match knows nothing about the list), or a wrapper collection class (more code than currently needed).

## 6. `EnumMap` in `groupByType`
**Context:** Grouping matches by `PiiType`.
**Decision:** Collect into an `EnumMap`.
**Why:** The keys are enum constants. `EnumMap` is backed by an array indexed by the enum's position, so it is compact and fast, and it iterates in declaration order, which makes output predictable.
**Alternative rejected:** The default `HashMap` from `groupingBy`: no guaranteed order and more overhead.

## 7. `Stream.min` in `firstOfType`
**Context:** Finding the earliest match of a given type.
**Decision:** Filter by type, then take the `min` by start.
**Why:** One pass, works on unsorted input, and returns `Optional` when there is no match.
**Alternative rejected:** Sorting and taking the first (slower, n log n), or assuming the input is already sorted (a hidden precondition callers can break).

## 8. Fixed fake value in invalid-offset tests
**Context:** Tests check that invalid start/end pairs are rejected with `IllegalArgumentException`.
**Decision:** Use a fixed value (`dummy@example.com`) instead of building one with `"x".repeat(end - start)`.
**Why:** When `end < start`, `String.repeat` gets a negative count and throws the same `IllegalArgumentException` before the `PiiMatch` constructor runs, so the test would pass even if the offset check were deleted. With a fixed value, the constructor's own check is what throws, because offset checks run before the length check. `example.com` is reserved for examples, so it's never a real address.
**Alternative rejected:** Building the value from the offsets with the `match(start, end)` helper.

## 9. Detector interface + abstract RegexDetector + EmailDetector
**Context:** Every PII type needs its own detector. Most can use regex, but names will need NLP (OpenNLP).
**Decision:** `Detector` interface, abstract `RegexDetector`, final `EmailDetector`.
**Why:** The `find()` loop is written once in `RegexDetector`, and detectors that don't use regex (like `NameDetector`) can still implement `Detector` with their own implementation of the same `find()` method.
**Rejected:** Interface only (every regex detector would duplicate the `find()` loop); abstract class only (`NameDetector` would be forced to carry a `Pattern` it never uses).
**Details**
- `Pattern` + `PiiType` are passed through the constructor as `private final` fields, so the pattern is compiled once and can never change. Rejected: an abstract `getPattern()` method, which could recompile on every call.
- The `RegexDetector` constructor is `protected`, because `RegexDetector` is abstract, so only subclasses ever call it.
- `find()` is `final`, so no subclass can override it and break the contract (ordered by start, never null, throws on null text). A validation hook comes later for Luhn.
- `find()` returns `List.copyOf`, because the result is unmodifiable: if a later step accidentally removes a match, it throws `UnsupportedOperationException` instead of silently dropping PII that then reaches the AI.
- `EmailDetector` is `final`, because it does one job and nothing should extend it and change how emails are detected.
- The TLD quantifier is `{2,}` not `{2,7}`, because with `{2,7}`, `a@b.photography` matched only `a@b.photogr`, leaving `aphy` unmasked. Recall over precision.

## 10. Phone number detection (NANP)

- **Formats matched:** `519-555-1234`, `(519) 555-1234`, dots/spaces/no separator, and an optional `+1` / `1` prefix. Mixed separators are allowed.
- **Area code and exchange must start with 2–9**, because real NANP numbers never start with 0 or 1, so this costs no recall and avoids junk matches like card fragments or random IDs.
- **Digit boundary on both sides** (`(?<!\d)` … `(?!\d)`), because 10 digits inside a 16-digit card would be partly masked and the rest would leak.
- **Brackets must be balanced.** `(519-555-1234` still matches the 10 digits; only the stray `(` is left out, so nothing leaks.
- **The match includes the `+1` prefix and brackets**, so the whole number becomes one token.
- **Not matched:** 7-digit local numbers (too many junk matches; revisit with evaluation data) and extensions (`x22` alone identifies nobody; the match stops before it).
- **Tradeoff:** loose on separators (recall first: a missed phone is a leak, an extra match only masks something harmless), strict on digit rules.

## 11. Extra validation step for card and SIN detectors (2026-12-06)

**Context:** Card and SIN numbers can't be identified by shape alone. Many
16-digit or 9-digit strings (order IDs, tracking numbers) aren't PII.
Each regex candidate needs an extra Luhn check before it becomes a match.

**Options considered:**
- **A. Type-switch inside `RegexDetector.find`** (`if type == CREDIT_CARD || SIN`):
  the base class has to know its subclasses, and every new detector with a
  check means editing it. Breaks Open/Closed.
- **B. Card/SIN override `find`:** duplicates the matching loop (offsets,
  `PiiMatch` creation) in each subclass; would mean removing `final`.
- **C1. Validator passed into the constructor (Strategy):** flexible, but
  no runtime swapping is needed, and Email/Phone constructors would change.
- **C2. Overridable hook called by the `final find` loop (Template Method):**
  chosen.

**Decision:** `RegexDetector` has `protected boolean isValid(String candidate)`
with a default of `true`. `find` stays `final` and calls it on each regex
candidate. `CardDetector` and `SinDetector` override it: they strip their
own separators (`[- ]`), then call the static `LuhnValidator.isValid`.
Email/Phone don't override, so their behaviour is unchanged (their tests
stayed green).

**Because:** C2 keeps the matching loop in one place and lets a new detector
add a check without editing the base class ("less coupled").

**Luhn throws on non-digit input instead of returning false, because:**
a bug in the separator stripping would make Luhn return false for a real card, so it would silently go to the AI unmasked; throwing makes that bug fail loudly in tests instead (fail closed).

**Consequences:** separator stripping lives in each detector (a shared
helper can be pulled up if a third detector needs it). Cards are limited to
16-digit and 15-digit Amex (4-6-5) shapes for now; the full 13–19 range can
be added if Session-9-style evaluation shows misses.

## 12. Account numbers: keyword-labelled or cheque format only

**Context:** Canadian bank account numbers have no checksum and no fixed length
(the federal direct deposit form says "various lengths"), so a bare run of digits
can't be told apart from an order, invoice or tracking number.

**Options:** (A) any 7–12 digit run; (B) digits right after a keyword
(account, acct, acc, a/c; case-insensitive); (C) the full
branch-institution-account format (e.g. 12345-001-1234567); or a combination.

**Decision:** B + C, 7–12 digits (the same range Microsoft Purview's built-in
Canada bank account number detector uses). The keyword sits in a lookbehind, so
the match value is only the digits. The cheque format masks the whole string,
because branch + institution + account together identify the account.

**Because:** A would mask every order and tracking number and make the AI useless; B + C cover how people actually share account numbers (labelled in chat, or pasted cheque details), and the evaluator measures what slips through.

**Tradeoff:** a bare, unlabelled account number is missed, and so are misspelled
keywords outside the listed variants. ACCOUNT_NUMBER recall gets measured by the
evaluator; fuzzy keyword matching only if the numbers justify it.