# Python discovery component

The FastAPI service is an optional internal boundary for discovery work. Its
personalized recommendation endpoint is deferred/post-MVP and is not required
for MVP browsing or search:

`POST /v1/recommendations/personalized`

Send the internal token and a JSON object with:

- `candidates`: candidate artwork IDs, required `isPublic` eligibility, and
  available category, medium, tags, and editorial rank.
- `editorialArtworkIds`: optional curator-ordered artwork IDs.
- `preferences`: optional preferred categories, mediums, and tags.
- `behaviorSignals`: optional `view`, `like`, `save`, or `dismiss` events,
  including artwork attributes when available.
- `searchSort`: set only when the caller is preserving an explicit search sort.
- `limit`: optional result count.

The response contains ranked artwork IDs and scores. Non-public candidates are
always removed. Missing signals are omitted and the remaining signals are
reweighted; when no ranking signals are available, eligible candidates retain
their input order. If `searchSort` is non-blank, eligible candidates are
returned in input order without recommendation reordering. The existing
`/v1/recommendations` contract remains unchanged.

## Similar artworks by reference image (deferred/post-MVP)

`POST /v1/recommendations/similar-by-image` is an optional ART-8 capability and
is not an MVP dependency. It uses the authenticated ART-12 Python boundary.
Send a multipart request containing:

- `file`: the reference image. It must be a valid JPEG, PNG, or WebP with a
  matching filename extension and MIME type, and must not exceed the configured
  10 MB media limit.
- `candidates`: a JSON array. The ART-12 caller supplies only candidate feature
  vectors and authoritative visibility/eligibility flags available to the
  requesting user. Each item has `artworkId`, `isVisible`, `isEligible`, and
  `visualFeatures`. `visualFeatures` is a 24-value RGB histogram (8 bins for
  each channel), compatible with the discovery histogram representation.
- `limit`: optional result count from 1 to 50 (default 8).

Discovery filters candidates unless both visibility and eligibility are true,
then ranks by cosine similarity. An empty candidate list or unavailable scoring
service returns an empty `results` array. Service failures use
`status: "unavailable"` and `error: "SIMILARITY_UNAVAILABLE"`; invalid images
return a structured 400 or 413 error. Every response includes `advisoryNotice`:
visual similarity is not proof of authenticity, ownership, copyright, or
provenance.

The existing `/v1/similarity/search`, search, and recommendation contracts and
behavior are unchanged.

## Trending and popularity (FR-DSC-007)

Trending and popularity are scored only inside this Python discovery component.
The internal caller sends candidate artwork discoverability flags and engagement
events through `POST /v1/discovery/trending` or `POST /v1/discovery/popular`.
Events may use `events` or `signals` and support `view`, `favorite`, `save`,
`follow`, `inquiry`, and `exhibition_interest`. `artworkId`, `eventType` (or
`action`), `occurredAt`, `eventId`, `userId`, and `isBot` are optional where
documented below.

- **Trending window:** 168 hours (7 days), with a 48-hour half-life. The score
  for an event is `signalWeight * 0.5^(eventAgeHours / 48)`.
- **Popularity window:** 30 days. Popularity uses cumulative, non-decaying
  event weights for the 30-day window. Set `popularityWindowDays` to `0` to
  use an all-time cumulative window.
- **Signal weights:** view `1`, favorite `3`, save `4`, follow `5`,
  inquiry `6`, exhibition-interest `7`.

Duplicate event IDs are discarded. Repeated events for the same actor, artwork,
and action are capped at 3 per window (configurable with
`DISCOVERY_MAX_EVENTS_PER_ACTOR_ENTITY` or the request's
`maxEventsPerActorEntity`). Events marked `isBot` receive a `0.1` weight.
Unique actors add a small logarithmic diversity bonus. Missing timestamps use
the scoring `asOf` time; future or out-of-window events are ignored.

Candidate artwork is discoverable only when `isDiscoverable` is true and all
supplied `isVisible`, `isEligible`, and `isPublic` flags are true. Hidden,
private, and ineligible candidates are removed before scoring. Empty or partial
event streams return partial or empty safe results; scoring exceptions return
`status: "unavailable"` instead of affecting existing search or recommendation
behavior.
