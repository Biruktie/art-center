"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiClientError, apiFetch } from "@/lib/api/client";
import { GlassCard, StatusBanner } from "@/components/ui";

type QueueMode = "CURATORS" | "INSTITUTIONS" | "REINSTATEMENTS" | "ROLES";

interface PageEnvelope<T> {
  content: T[];
  totalElements: number;
}

interface CuratorApp {
  id: string;
  applicantId: string;
  status: string;
  curatorialBio: string;
  affiliatedInstitution?: string | null;
  portfolioUrls: string[];
  submittedAt: string;
}

interface InstitutionVerif {
  institutionId: string;
  name: string;
  institutionType: string;
  location: string;
  verificationStatus: string;
  supportingDocuments: string[];
  verificationNote?: string | null;
}

interface ReinstatementItem {
  id: string;
  artistId: string;
  explanation: string;
  supportingUrls: string[];
  status: string;
  submittedAt: string;
}

export function GovernanceReviewPanel() {
  const queryClient = useQueryClient();
  const [mode, setMode] = useState<QueueMode>("CURATORS");
  const [reason, setReason] = useState("");
  const [message, setMessage] = useState("");
  const [errorMsg, setErrorMsg] = useState("");

  // Role action inputs (ART-31)
  const [targetUserId, setTargetUserId] = useState("");
  const [roleType, setRoleType] = useState<"ARTIST" | "CURATOR" | "INSTITUTION_REP">("ARTIST");
  const [roleAction, setRoleAction] = useState<"SUSPEND" | "REVOKE" | "REINSTATE">("SUSPEND");

  const curatorsQuery = useQuery({
    queryKey: ["admin", "curator-applications", "PENDING"],
    enabled: mode === "CURATORS",
    queryFn: () =>
      apiFetch<PageEnvelope<CuratorApp>>(
        "/api/v1/onboarding/curator/applications?status=PENDING&page=0&size=25",
      ),
    retry: false,
  });

  const institutionsQuery = useQuery({
    queryKey: ["admin", "institution-verifications", "PENDING"],
    enabled: mode === "INSTITUTIONS",
    queryFn: () =>
      apiFetch<PageEnvelope<InstitutionVerif>>(
        "/api/v1/admin/institutions/verifications?status=PENDING&page=0&size=25",
      ),
    retry: false,
  });

  const reinstatementsQuery = useQuery({
    queryKey: ["admin", "reinstatements", "PENDING"],
    enabled: mode === "REINSTATEMENTS",
    queryFn: () =>
      apiFetch<PageEnvelope<ReinstatementItem>>(
        "/api/v1/admin/reinstatements?status=PENDING&page=0&size=25",
      ),
    retry: false,
  });

  const decideMutation = useMutation({
    mutationFn: ({ url, decision }: { url: string; decision: "APPROVE" | "REJECT" }) =>
      apiFetch(url, {
        method: "POST",
        body: JSON.stringify({ decision, reason: reason.trim() || undefined }),
      }),
    onSuccess: (_data, vars) => {
      setErrorMsg("");
      setMessage(`Decision recorded: ${vars.decision}.`);
      setReason("");
      void queryClient.invalidateQueries({ queryKey: ["admin"] });
    },
    onError: (err) => {
      setMessage("");
      setErrorMsg(err instanceof ApiClientError ? err.message : "Action failed.");
    },
  });

  const roleActionMutation = useMutation({
    mutationFn: () =>
      apiFetch(`/api/v1/admin/roles/${targetUserId.trim()}/revoke`, {
        method: "POST",
        body: JSON.stringify({ roleType, action: roleAction, reason: reason.trim() }),
      }),
    onSuccess: () => {
      setErrorMsg("");
      setMessage(`${roleType} role updated (${roleAction}).`);
      setReason("");
    },
    onError: (err) => {
      setMessage("");
      setErrorMsg(err instanceof ApiClientError ? err.message : "Role action failed.");
    },
  });

  function handleDecision(url: string, decision: "APPROVE" | "REJECT") {
    if (decision === "REJECT" && reason.trim().length < 5) {
      setErrorMsg("A rejection reason of at least 5 characters is required.");
      return;
    }
    decideMutation.mutate({ url, decision });
  }

  return (
    <section className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="label text-accent">ART-31 · ART-32 · ART-66 · ART-68</p>
          <h2 className="font-display text-3xl mt-1">Governance & authorization queue</h2>
        </div>
        <div className="flex flex-wrap gap-2">
          {(["CURATORS", "INSTITUTIONS", "REINSTATEMENTS", "ROLES"] as QueueMode[]).map((m) => (
            <button
              key={m}
              type="button"
              onClick={() => {
                setMode(m);
                setMessage("");
                setErrorMsg("");
              }}
              className={`chip ${mode === m ? "is-on" : ""}`}
            >
              {m}
            </button>
          ))}
        </div>
      </div>

      {message ? <StatusBanner tone="success">{message}</StatusBanner> : null}
      {errorMsg ? <StatusBanner tone="error">{errorMsg}</StatusBanner> : null}

      <GlassCard className="p-6 space-y-4">
        <label className="block space-y-2">
          <span className="label">Reviewer reason / decision note</span>
          <textarea
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            rows={2}
            placeholder="Required (5+ chars) for rejections and role suspend/revoke actions..."
            className="w-full bg-transparent border rule rounded-xl p-3 text-sm"
          />
        </label>

        {mode === "CURATORS" ? (
          <div className="space-y-3">
            {curatorsQuery.isLoading ? <p className="opacity-70 text-sm">Loading queue...</p> : null}
            {curatorsQuery.data?.content.length === 0 ? (
              <p className="opacity-70 text-sm">No pending curator applications.</p>
            ) : null}
            {curatorsQuery.data?.content.map((app) => (
              <div key={app.id} className="border rule rounded-xl p-4 space-y-2">
                <div className="flex flex-wrap justify-between gap-2">
                  <p className="font-medium text-sm">Applicant: {app.applicantId}</p>
                  <span className="label text-accent">{app.status}</span>
                </div>
                <p className="text-sm opacity-80">{app.curatorialBio}</p>
                {app.affiliatedInstitution ? (
                  <p className="text-xs opacity-70">Institution: {app.affiliatedInstitution}</p>
                ) : null}
                <div className="flex gap-2 pt-2">
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(`/api/v1/admin/curator-applications/${app.id}/decision`, "APPROVE")
                    }
                    className="btn btn-ink"
                  >
                    Approve Curator
                  </button>
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(`/api/v1/admin/curator-applications/${app.id}/decision`, "REJECT")
                    }
                    className="btn btn-line"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : mode === "INSTITUTIONS" ? (
          <div className="space-y-3">
            {institutionsQuery.isLoading ? <p className="opacity-70 text-sm">Loading queue...</p> : null}
            {institutionsQuery.data?.content.length === 0 ? (
              <p className="opacity-70 text-sm">No pending institutional verification requests.</p>
            ) : null}
            {institutionsQuery.data?.content.map((inst) => (
              <div key={inst.institutionId} className="border rule rounded-xl p-4 space-y-2">
                <div className="flex flex-wrap justify-between gap-2">
                  <p className="font-medium">
                    {inst.name} · <span className="opacity-70 text-sm">{inst.location}</span>
                  </p>
                  <span className="label text-accent">{inst.verificationStatus}</span>
                </div>
                <p className="text-xs opacity-70">
                  Documents: {inst.supportingDocuments.join(", ") || "None"}
                </p>
                <div className="flex gap-2 pt-2">
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(
                        `/api/v1/admin/institutions/${inst.institutionId}/verification/decision`,
                        "APPROVE",
                      )
                    }
                    className="btn btn-ink"
                  >
                    Verify Institution
                  </button>
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(
                        `/api/v1/admin/institutions/${inst.institutionId}/verification/decision`,
                        "REJECT",
                      )
                    }
                    className="btn btn-line"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : mode === "REINSTATEMENTS" ? (
          <div className="space-y-3">
            {reinstatementsQuery.isLoading ? <p className="opacity-70 text-sm">Loading queue...</p> : null}
            {reinstatementsQuery.data?.content.length === 0 ? (
              <p className="opacity-70 text-sm">No pending artist reinstatement requests.</p>
            ) : null}
            {reinstatementsQuery.data?.content.map((req) => (
              <div key={req.id} className="border rule rounded-xl p-4 space-y-2">
                <div className="flex flex-wrap justify-between gap-2">
                  <p className="font-medium text-sm">Artist: {req.artistId}</p>
                  <span className="label text-accent">{req.status}</span>
                </div>
                <p className="text-sm opacity-80">{req.explanation}</p>
                <div className="flex gap-2 pt-2">
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(`/api/v1/admin/reinstatements/${req.id}/decision`, "APPROVE")
                    }
                    className="btn btn-ink"
                  >
                    Approve Reinstatement
                  </button>
                  <button
                    type="button"
                    disabled={decideMutation.isPending}
                    onClick={() =>
                      handleDecision(`/api/v1/admin/reinstatements/${req.id}/decision`, "REJECT")
                    }
                    className="btn btn-line"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="space-y-4">
            <p className="text-sm opacity-75">
              Suspend, revoke, or reinstate a specific professional role without suspending the
              user&apos;s general ArtCenter account.
            </p>
            <div className="grid gap-3 md:grid-cols-3">
              <input
                type="text"
                value={targetUserId}
                onChange={(e) => setTargetUserId(e.target.value)}
                placeholder="Target User UUID"
                className="bg-transparent border rule rounded-xl p-3 text-sm"
              />
              <select
                value={roleType}
                onChange={(e) =>
                  setRoleType(e.target.value as "ARTIST" | "CURATOR" | "INSTITUTION_REP")
                }
                className="bg-transparent border rule rounded-xl p-3 text-sm"
              >
                <option value="ARTIST">ARTIST</option>
                <option value="CURATOR">CURATOR</option>
                <option value="INSTITUTION_REP">INSTITUTION_REP</option>
              </select>
              <select
                value={roleAction}
                onChange={(e) =>
                  setRoleAction(e.target.value as "SUSPEND" | "REVOKE" | "REINSTATE")
                }
                className="bg-transparent border rule rounded-xl p-3 text-sm"
              >
                <option value="SUSPEND">SUSPEND</option>
                <option value="REVOKE">REVOKE</option>
                <option value="REINSTATE">REINSTATE</option>
              </select>
            </div>
            <button
              type="button"
              disabled={roleActionMutation.isPending}
              onClick={() => {
                if (!targetUserId.trim()) {
                  setErrorMsg("Enter a target user UUID.");
                  return;
                }
                if (reason.trim().length < 5) {
                  setErrorMsg("Provide a reason of at least 5 characters.");
                  return;
                }
                roleActionMutation.mutate();
              }}
              className="btn btn-ink"
            >
              Apply role action
            </button>
          </div>
        )}
      </GlassCard>
    </section>
  );
}
