import { PageScaffold } from "@/components/layout/PageScaffold";

export default function FeedPage() {
  return (
    <PageScaffold
      kicker="Personalized Feed"
      title="Your activity feed"
      description="Updates from artists, curators, and institutions you follow, ending-soon auction alerts, and trending works."
      jiraHint="Connect to ART-77 (trending/popularity) and ART-78 (following & activity feeds)."
    />
  );
}
