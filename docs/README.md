# Documentation Map

Status date: 2026-10-07

Current release governance authority: [Privacy and Release Operating Contract](operations/PRIVACY-RELEASE-OPERATING-CONTRACT.md). It records the Türkiye-only Shopify-hosted privacy model, intentional Android `visitorConsent` omission, role contracts, deletion/support process and release/incident/recovery rules. The bounded Gürbakır [closed-test candidate preparation](phase3/GURBAKIR-CLOSED-TEST-CANDIDATE.md) is underway; public production release readiness is not established.

The owner-authorized [Gür Bakır SDK 24 Closed Alpha transition](operations/GURBAKIR-SDK24-CLOSED-ALPHA.md)
records the application-only Android 7 minimum, preserved shared API-23 policy,
and the release gates for the replacement v3 candidate.

The [TumiArt Stage 3 preflight and Stage 4 blueprint](multi-brand/TUMIART-STAGE-3-PREFLIGHT-AND-STAGE-4-BLUEPRINT.md)
records the independently verified Public/Mobile registration, scoped custom-account-origin
operator correction, current Home/commerce gaps and next-phase implementation inputs.
PR #46 merged the operator correction; its exact merged-main CI passed.
The [Stage 4 P0/P1 candidate](multi-brand/TUMIART-STAGE-4-P0-P1.md) adds the
independent development scaffold and CI enrollment. Authenticated TumiArt runtime
acceptance, final UI, production identity/signing and release readiness remain open.
The [Stage 4 P2 theme work](multi-brand/TUMIART-STAGE-4-P2.md) records
the default-preserving typography seam, TumiArt light/dark mapping and licensed
font provenance. Its integration and later screen acceptance remain separate.

The user accepted the [TumiArt V3.2 four-screen static visual target](multi-brand/TUMIART-STAGE-4-VISUAL-DESIGN-V3-2.md)
on 2026-10-16. That record supersedes historical v1 compositions as the screen-design target
without altering Stage 4 sequencing, the P2 local/PR boundary, runtime UI acceptance,
merchant image licensing or release readiness. The full visual bundle remains ignored local evidence.

The bounded [Gallery readability polish](multi-brand/TUMIART-GALLERY-READABILITY-POLISH.md)
records the later description, artwork-label and discovery-rhythm corrections,
their exact evidence and remaining native acceptance limits.

The [TumiArt Stage 4 P3 native catalog work](multi-brand/TUMIART-STAGE-4-P3.md)
starts after P2 PR #48 and its four passing merged-main checks. It applies V3.2 to
discovery and collection listing through an explicit application opt-in.
P3 PR #49 subsequently merged as `c34acba633eef2ae6f939c123997c912fa90a7ac`;
[exact merged-main run 38988797933](https://github.com/projectapp13-4/multi-brand-commerce-android/actions/runs/38988797933) passed all four jobs.
Earlier draft checkpoints remain historical.

The owner-approved [TumiArt native design direction and grouped Stage 4 roadmap](multi-brand/TUMIART-STAGE-4-NATIVE-DESIGN-AND-ROADMAP.md)
records the cross-screen design principles, provisional type roles, P4 PDP priority,
P5 Home and lower-risk visual-harmonization grouping, and the conditional P6/P7 gates.
The [P4 Codex execution brief](multi-brand/TUMIART-STAGE-4-P4-CODEX-BRIEF.md)
sets the implementation boundary, evidence requirements and interruption-safe checkpoints.
The [P4 implementation and evidence record](multi-brand/TUMIART-STAGE-4-P4.md) covers
the TumiArt-only artwork PDP and native product typography seam from that verified P3 base.
Owner native visual/commerce acceptance, integration and API23 live TLS remain separate gates.
P4 PR #50 subsequently merged as `1114ad7c3e2ea89bed18e4124e2a879fc6dfec00`;
exact merged-main run 39039166266 passed all four jobs. This lifecycle update
supersedes the earlier draft integration status without rewriting its evidence.
The [P5 native Home candidate](multi-brand/TUMIART-STAGE-4-P5.md) records verified
fallback references, the Gallery Home opt-in, recovery invariants and restrained
navigation harmonization. Merchant Home-v2 provisioning remains separately
authorized; P5 does not establish native owner acceptance or release readiness.

The [P6 functional acceptance candidate](multi-brand/TUMIART-STAGE-4-P6.md)
records controlled native account/Cart/Checkout evidence, the explicit-null
buyer-detachment correction, provisioned Home smoke and remaining TLS,
TalkBack and provider-lifecycle limits. P6 does not authorize P7 or release work.

The separately requested [P7-A pre-signing candidate](multi-brand/TUMIART-STAGE-4-P7-A.md)
records production-profile isolation, the TumiArt-only API29 candidate floor,
verified legal routing and explicit remaining acceptance gates. The owner defers
account-deletion page publication; production bindings, publisher/operational
ownership and basic TalkBack acceptance remain unresolved. P7-A is not signing ready.


The current pre-tester platform implementation is recorded in
[Gür Bakır pre-tester platform alignment](product-quality/GURBAKIR-PRETESTER-PLATFORM-PR1.md).
The second pull request's current implementation and visual evidence are in
[Gür Bakır pre-tester UI refinement](product-quality/GURBAKIR-PRETESTER-UI-PR2.md).
The shared commerce v3 refinement and its acceptance status are tracked in
[Multi-Brand commerce UI v3](product-quality/MULTIBRAND-COMMERCE-UI-V3.md).
The [shared Android storefront](product-quality/SHARED-STOREFRONT.md) describes
the subsequent merchandise-first flow, navigation and device review.
That workstream's dated 0.3.0 artifact and Turkish runtime smoke remain historical
evidence. The current [shared commerce remediation program](remediation/PRODUCTION-DEFECT-REMEDIATION-PLAN.md)
addresses the thirteen verified production defects through protected PRs before
selecting a fresh final v3 source and replacement-key-signed artifact. Remediation
is in progress; no final corrected source, new artifact acceptance or Play upload
is claimed. The pre-tester documents above retain their historical PR checkpoints.

The remediation contracts and dated pre-merge evidence are recorded in
[Wave 1: identity isolation](remediation/WAVE-1-IDENTITY-ISOLATION.md) and
[Wave 2A: mutation outcomes](remediation/WAVE-2A-MUTATION-OUTCOMES.md), and
[Wave 2B: cancellation and feedback](remediation/WAVE-2B-CANCELLATION-AND-FEEDBACK.md), and
[Wave 3: protected state and checkout](remediation/WAVE-3-PROTECTED-STATE-AND-CHECKOUT.md), and
[Wave 4: accessible forms and controls](remediation/WAVE-4-ACCESSIBLE-FORMS-AND-CONTROLS.md), and
[Wave 5: Wishlist lifetime and local controls](remediation/WAVE-5-WISHLIST-LIFECYCLE-AND-LOCAL-CONTROLS.md).
The program plan records later protected wave acceptance; the individual
handoffs retain their scoped checkpoints. Wave 4 is accepted after protected
PR-head and exact merged-main verification. Wave 5 is implemented with current
local focused/API 30/API 23 and reviewed proportional broad/isolation evidence;
protected PR-head and merged-main acceptance remain pending. The final source and replacement-key-signed candidate
remain separate program obligations.

Current ownership correction (2026-09-26): the same contract distinguishes merchant, app-provider and deployment-model-dependent operations. Gürbakır uses a project-managed Play/signing/release path while Shopify policy, first-line support, privacy/deletion and domain content remain merchant-owned. This is the current reading of older role-assignment statements; historical audits are preserved.

This is the repository documentation entry point. It distinguishes current
authority and constraints from historical evidence so that older records remain
useful without becoming present-state instructions.

This public repository is the forward-development authority. Its
[migration handoff](PUBLIC-REPOSITORY-MIGRATION-HANDOFF.md) records the fresh
history, protected bootstrap, and historical-archive cutover evidence.

## Current project status

- The accepted platform remains native Android: Kotlin + Jetpack Compose,
  single-activity architecture, typed Navigation Compose routes,
  ViewModel/`StateFlow` unidirectional data flow, Hilt, Apollo Kotlin, Room,
  DataStore, Android Keystore-backed protected state, Shopify Storefront and
  Customer Account APIs, Checkout Kit, and bounded Firebase infrastructure.
- Multi-Brand Gates 0–9 are complete/closed within their recorded scopes.
  Gate 7's historical technical closure: protected
  PR #6 merged the final candidate `e0a62e9047f2cc6d3241bdb3b4c963fdbdae27e0`
  as merge commit `3b22707f27f71973383cf176503f8d967ece9b05`,
  and exact merged-main push run `34816195929` completed `validate`, API 30
  `instrumentation`, and API 23 `minimum-sdk-instrumentation` successfully.
- Gate 7 implements bounded Shopify-driven Home editorial content through an
  application-selected metaobject root, finite native collection-grid and
  featured-product rendering, typed Product/Collection actions, editorial-only
  LKG persistence and deterministic fallback/expiry behavior. Android retains
  executable/navigation/capability/security authority and live commerce truth.
- [`multi-brand/GATE-7-COMPLETION-HANDOFF.md`](multi-brand/GATE-7-COMPLETION-HANDOFF.md)
  remains the historically accurate pre-merge implementation/evidence record;
  it is not rewritten to claim later lifecycle events.
- Gate 8 provisioning/onboarding is technically closed. Implementation PR #8
  merged as `d71353bddb9a4610b1ff9908404b90ac4261911d`; corrective PRs #9,
  #10 and #11 merged through final main
  `77455f5e8f2711a85194626892f1ad6fab081e86`; and exact merged-main run
  `35030134061` passed `validate`, API 30 `instrumentation`, and API 23
  `minimum-sdk-instrumentation`. Configured development/staging acceptance
  passed with trusted bindings, preserved Menu and selected Home content, one
  DRAFT/unselected acceptance probe, and repeated zero-write idempotence.
  [`multi-brand/GATE-8-COMPLETION-HANDOFF.md`](multi-brand/GATE-8-COMPLETION-HANDOFF.md)
  remains the historical pre-merge record rather than the closure authority.
- The merged Gate 9 implementation adds development-only `:trial` as the
  second real application/store pilot and bounded Home v2 image/video support.
  Real Trial v1/v2 provider checkpoints and local source/artifact validation
  exist. The exact Trial cart provider lifecycle now passes after enabling only
  the required customer-read scope for the query's nested buyer field. Physical
  add/cart, development-store password gate, real checkout form/reopen, explicit
  Test Payment Gateway confirmation, app callback and completed-cart cleanup pass
  with synthetic Trial data only. Samsung API33 configured Gürbakır/Trial update, same-handle,
  logged-out cart/process-death isolation, bounded player/measurement, Firebase
  debug runtime and Trial publish/change/remove/rollback evidence now exist.
  Live Firebase instrumentation is explicitly opt-in as of `fcbbe84`; credential-free
  API 23/API 30 lanes keep the normal identity test running and report the two provider
  proofs as skipped/not requested, while configured opt-in still executes both proofs.
  Real Trial PKCE/profile/address/order-empty/restart/logout acceptance passes its
  executed substeps. Two-app authenticated restore, single-app logout and independent
  restart prove Gürbakır/Trial session isolation. Physical Home-video rotation/rebuild plus controlled real-player
  first-frame and post-frame deadline/cancellation pass at `a2c4ded`; owner-attested
  wired and Bluetooth route-change pause/no-auto-resume closes A8 without being
  misrepresented as agent-captured evidence. Authenticated account-linked Bogus order,
  Orders/Order Detail and data-preserving reopen pass. PR #14 approved HEAD
  `bbf8ab82c644ce29782ab7037e4a9ca6ea2cfa9a` merged normally as
  `c77afedaa3c89735c4f1ea06d1fdeaf2820e7f94`; exact PR-head run `35851940911`
  and exact merged-main run `35877081839` passed `validate`, API 30 and API 23.
  RUN B3 on exact main `8214217` then observed naturally elapsed Trial token
  expiry, private-path refresh/read and restart. A focused lifecycle run verified
  two fresh hosted OTP sign-ins, encrypted-session persistence, explicit logout
  and signed-out restart. Gate 9 acceptance is **closed for its defined
  nonproduction staging + Trial pilot scope**; see
  [`multi-brand/GATE-9-PILOT-ACCEPTANCE-AND-HANDOFF.md`](multi-brand/GATE-9-PILOT-ACCEPTANCE-AND-HANDOFF.md).
  Trial is never a production application.
- Phase 3 functional implementation and integrated acceptance are complete
  through **P3-15**. A later no-order synthetic deletion case verified the public
  request path, merchant intake and accepted merchant-to-Shopify erasure handoff.
  The owner reports sending an acknowledgement; its delivery is not independently
  witnessed. Shopify's case-specific processing is pending, not a project wait
  gate. Production operator, restricted-record, processor/retention and notice
  governance remain P3-16 release inputs.
- **P3-16 public production/release readiness remains open.** The separately
  authorized Gürbakır closed-test candidate preparation has begun. Repository
  migration, builds, tests, public CI and Multi-Brand Gate closure do not
  constitute public production-release proof.
- A scoped pre-P3-16 [account deletion route/process continuation](phase3/PRE-P3-16-ACCOUNT-DELETION-ROUTE-AND-PROCESS.md)
  adds a dedicated merchant page and typed application route. Public form
  rendering, two test-only submissions and merchant receipt are witnessed. The
  no-order synthetic customer's erasure handoff was accepted by Shopify. Its
  final redaction is unobserved; the scheduled provider date does not block
  engineering preparation. Production merchant-process governance remains open.

## Authority order

Use the narrowest current source for the question:

1. approved Gürbakır requirements and
   [`phase3/PHASE-3-PRODUCT-DECISIONS.md`](phase3/PHASE-3-PRODUCT-DECISIONS.md)
   define product scope and intentional differences;
2. current source/configuration and tests define implemented behavior;
3. [`architecture`](architecture) and accepted [`decisions`](decisions) define
   the current target and durable rationale;
4. [`phase3/PHASE-3-ACCEPTANCE-MATRIX.md`](phase3/PHASE-3-ACCEPTANCE-MATRIX.md)
   and current handoffs define functional acceptance and release boundaries;
5. current official Android, Kotlin, Shopify, Firebase, OAuth, and related
   documentation governs external contracts;
6. approved project-owned non-production observations validate runtime facts;
7. compact [`reference-model`](reference-model) documents preserve historical
   behavioral and boundary knowledge only where higher authority is silent.

Historical handoffs, research, plans, and reports retain their checkpoint
scope. They do not override current source or later accepted decisions.

## Current authority

| Path | Role |
|---|---|
| [`OWNER-AUTHORITY-AND-APPROVAL-BOUNDARIES.md`](OWNER-AUTHORITY-AND-APPROVAL-BOUNDARIES.md) | Durable decision and approval boundary |
| [`architecture`](architecture) | Accepted Multi-Brand target, brand boundaries, onboarding, and migration-sensitive identities |
| [`decisions`](decisions) | Accepted platform, navigation, SDK, and Multi-Brand ADRs |
| [`multi-brand/README.md`](multi-brand/README.md) | Current Gate index and unfinished continuation point |
| [`multi-brand/GATE-9-PILOT-ACCEPTANCE-AND-HANDOFF.md`](multi-brand/GATE-9-PILOT-ACCEPTANCE-AND-HANDOFF.md) | Closed Gate 9 pilot acceptance on exact evidence source `8214217`, current A1–A14 matrix, and preserved historical checkpoints |
| [`operations/MULTI-BRAND-OWNER-OPERATIONS-TR.md`](operations/MULTI-BRAND-OWNER-OPERATIONS-TR.md) | Turkish Shopify/Firebase/content/release owner operations and rollback guide |
| [`PUBLIC-REPOSITORY-MIGRATION-HANDOFF.md`](PUBLIC-REPOSITORY-MIGRATION-HANDOFF.md) | Fresh-history public bootstrap, rights, protection, CI, and authority-cutover evidence |
| [`phase3/README.md`](phase3/README.md) | Current functional status index |
| [`phase3/PHASE-3-PRODUCT-DECISIONS.md`](phase3/PHASE-3-PRODUCT-DECISIONS.md) | Final product decisions |
| [`phase3/PHASE-3-ACCEPTANCE-MATRIX.md`](phase3/PHASE-3-ACCEPTANCE-MATRIX.md) | Feature-by-feature acceptance status |
| [`phase3/P3-13-HANDOFF.md`](phase3/P3-13-HANDOFF.md) | Account-deletion mobile/external boundary |
| [`phase3/P3-15-HANDOFF.md`](phase3/P3-15-HANDOFF.md) | Integrated functional acceptance |
| [`phase3/P3-16-HANDOFF.md`](phase3/P3-16-HANDOFF.md) | Historical pre-campaign production/release entry audit |
| [`phase3/GURBAKIR-CLOSED-TEST-CANDIDATE.md`](phase3/GURBAKIR-CLOSED-TEST-CANDIDATE.md) | Current bounded Gürbakır closed-test preparation and remaining release gates |
| [`product-quality/SHARED-STOREFRONT.md`](product-quality/SHARED-STOREFRONT.md) | Current shared storefront navigation, shopping flows and device review |
| [`product-quality/UI-REFINEMENT-WORKSTREAM-HISTORY-AND-HANDOFF.md`](product-quality/UI-REFINEMENT-WORKSTREAM-HISTORY-AND-HANDOFF.md) | History and owner decisions from the August UI workstream |
| [`product-quality/MULTIBRAND-COMMERCE-UI-V3.md`](product-quality/MULTIBRAND-COMMERCE-UI-V3.md) | Shared commerce v3 implementation, exact-source visual iterations and outstanding acceptance/release gates |
| [`preparation/ARCHITECTURE-DIRECTION.md`](preparation/ARCHITECTURE-DIRECTION.md) | Durable native application direction |

## Current constraints and supporting references

- [`preparation/SOURCE-OF-TRUTH-AND-PROVENANCE.md`](preparation/SOURCE-OF-TRUTH-AND-PROVENANCE.md)
  governs clean-room, provenance, reference, and secret handling.
- Selected [`phase2`](phase2) proof and threat-model records remain relevant to
  dependencies, configuration, Storefront, Customer Account, Checkout Kit,
  Firebase, and trust boundaries.
- Remaining [`phase3`](phase3), [`product-quality`](product-quality),
  [`testing`](testing), and [`reports`](reports) records retain their explicitly
  scoped constraints and evidence.
- [`reference-model/COMMERCE-BEHAVIOR.md`](reference-model/COMMERCE-BEHAVIOR.md)
  preserves neutral feature, navigation, state, UX, and relationship knowledge.
- [`reference-model/SYSTEM-BOUNDARIES-AND-LIMITATIONS.md`](reference-model/SYSTEM-BOUNDARIES-AND-LIMITATIONS.md)
  preserves neutral provider, network, data, storage, trust, and uncertainty
  knowledge.

The two reference-model documents are deliberately non-forensic and
non-authoritative. The original analysis remains in the private historical
archive and is not required for normal development.

## Historical Multi-Brand evidence

The [`multi-brand`](multi-brand) directory retains accepted research and plans
plus Gate 1–8 historical completion handoffs and the Gate 9 pilot handoff.
Handoffs preserve the evidence and lifecycle wording of their checkpoints;
current status is recorded in the indexes and the Gate 9 handoff's dated
closure reconciliation.

## Historical phase relationship

Phase 2, Phase 3, preparation, testing, and Product Quality records were written
at different checkpoints. A file is not obsolete merely because it uses
Gürbakır terminology or records historical context. Concrete Gürbakır facts are
intentional; live constraints remain in force until explicitly superseded.

The private migration ledger classifies every document as current authority,
current constraint/reference, historical evidence worth retaining, content to
consolidate, obsolete/superseded, or private historical-only. Exclusion from
the public tree occurs only after unique information is mapped to retained
authority or the neutral reference model.

## Publication and licensing boundary

The root `LICENSE`, `TRADEMARKS.md`, `ASSET-LICENSES.md`,
`THIRD_PARTY_NOTICES.md`, and `SECURITY.md` govern the public repository
boundary. Apache-2.0 does not grant Gürbakır or third-party trademark/asset
rights. Any unresolved asset-rights entry blocks public visibility.
