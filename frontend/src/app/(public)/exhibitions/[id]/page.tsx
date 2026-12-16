import { PageScaffold } from "@/components/layout/PageScaffold";

export default async function ExhibitionDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <PageScaffold
      kicker="Exhibition Detail"
      title={`Exhibition ${id}`}
      description="Curatorial statement, exhibition lifecycle progress, participating artworks, open-call submission form, and 3D room entry."
      jiraHint="Connect to ART-59 (open calls/selection), ART-60 (lifecycle/visibility), and ART-61 (favorites/interest)."
      primaryAction={{ href: `/exhibitions/${id}/room`, label: "Enter 3D exhibition room" }}
    />
  );
}
