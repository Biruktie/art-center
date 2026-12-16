import { PageScaffold } from "@/components/layout/PageScaffold";

export default function ExplorePage() {
  return (
    <PageScaffold
      kicker="Discovery"
      title="Discover artworks"
      description="Search artworks, artists, exhibitions, and institutions with category filters, sorting, Grid/List views, and reference-image similarity search."
      jiraHint="Connect to ART-72, ART-73, and ART-76 endpoints in src/lib/api/."
    />
  );
}
