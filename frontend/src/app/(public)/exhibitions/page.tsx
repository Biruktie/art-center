import { PageScaffold } from "@/components/layout/PageScaffold";

export default function ExhibitionsPage() {
  return (
    <PageScaffold
      kicker="Exhibitions"
      title="Current & upcoming shows"
      description="Explore curated virtual and in-person exhibitions, open calls for artists, and archived exhibition histories."
      jiraHint="Connect to ART-58–ART-63 exhibition index endpoints."
      primaryAction={{ href: "/exhibitions/ex1", label: "Open sample exhibition" }}
    />
  );
}
