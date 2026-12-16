import { PageScaffold } from "@/components/layout/PageScaffold";

export default async function ArtistProfilePage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <PageScaffold
      kicker="Artist Portfolio"
      title={`Artist ${id}`}
      description="Verified badge, custom commission rates, portfolio layouts (Salon / Grid / Editorial), completed-transaction reviews, and CV."
      jiraHint="Connect to ART-116 (artist profile & rates), ART-78 (follow), and ART-80/117 (reviews)."
      primaryAction={{ href: "/messages", label: "Request a commission" }}
    />
  );
}
