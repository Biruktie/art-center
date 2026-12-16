import { PageScaffold } from "@/components/layout/PageScaffold";

export default function AuctionsPage() {
  return (
    <PageScaffold
      kicker="Live Auctions"
      title="Auctions & lots"
      description="Browse active and scheduled auction lots with live East Africa Time countdowns, reserve indicators, and buy-now availability."
      jiraHint="Connect to ART-49–ART-55 auction listing queries."
      primaryAction={{ href: "/auctions/au1", label: "Open sample auction room" }}
    />
  );
}
