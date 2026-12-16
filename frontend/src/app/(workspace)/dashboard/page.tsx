import { PageScaffold } from "@/components/layout/PageScaffold";

export default function DashboardPage() {
  return (
    <PageScaffold
      kicker="Workspace"
      title="Role-based dashboard"
      description="Unified workspace for Collector (bids, transactions, saved), Artist (artwork CRUD, analytics, commissions), Curator (exhibitions & open calls), Admin (approvals, moderation, appeals, audit logs), Notifications, and Privacy/Data Export."
      jiraHint="Connect tabs to ART-27/28 (onboarding), ART-34–40 (artworks), ART-47 (mutual completion), ART-59 (curation), ART-83–85 (moderation), ART-94–99 (notifications/privacy/audit)."
    />
  );
}
