import { PageScaffold } from "@/components/layout/PageScaffold";

export default async function AuctionRoomPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <PageScaffold
      kicker="Live Auction Room"
      title={`Lot ${id}`}
      description="Live countdown ring, atomic bid submission with idempotency keys, quick-bid steps, bid withdrawal, buy-now, and anonymized bid history."
      jiraHint="Connect to ART-50, ART-51, ART-53, and ART-100 endpoints using TanStack Query polling."
    />
  );
}
