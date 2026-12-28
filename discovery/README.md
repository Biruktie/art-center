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
