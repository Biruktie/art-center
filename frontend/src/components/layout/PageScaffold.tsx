import Link from "next/link";

interface PageScaffoldProps {
  kicker: string;
  title: string;
  description: string;
  jiraHint: string;
  primaryAction?: { href: string; label: string };
}

export function PageScaffold({
  kicker,
  title,
  description,
  jiraHint,
  primaryAction,
}: PageScaffoldProps) {
  return (
    <main className="pt-[110px] mx-auto max-w-[1440px] px-5 md:px-10 min-h-[70vh]">
      <p className="label text-accent">{kicker}</p>
      <h1 className="font-display text-5xl md:text-7xl tracking-tight mt-3">{title}</h1>
      <p className="mt-4 max-w-2xl opacity-75 text-lg leading-relaxed">{description}</p>
      <div className="mt-8 glass rounded-2xl p-6 max-w-2xl">
        <p className="label opacity-60">Implementation Scaffold</p>
        <p className="mt-2 text-sm opacity-80">{jiraHint}</p>
        <div className="mt-5 flex flex-wrap gap-3">
          {primaryAction && (
            <Link href={primaryAction.href} className="btn btn-ink">
              {primaryAction.label}
            </Link>
          )}
          <Link href="/" className="btn btn-line">
            Back to home
          </Link>
        </div>
      </div>
    </main>
  );
}
