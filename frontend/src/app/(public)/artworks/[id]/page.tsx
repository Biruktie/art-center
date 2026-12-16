import { PageScaffold } from "@/components/layout/PageScaffold";

export default async function ArtworkDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <PageScaffold
      kicker="Artwork Detail"
      title={`Artwork ${id}`}
      description="Full artwork presentation with zoom lens, view-in-a-room preview, authenticity declaration, inquiry, manual reservation, and commission links."
      jiraHint="Connect to ART-34–ART-40 (artwork) and ART-42/46 (inquiry & reservation)."
      primaryAction={{ href: "/messages", label: "Inquire or commission" }}
    />
  );
}
