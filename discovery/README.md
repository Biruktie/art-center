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
