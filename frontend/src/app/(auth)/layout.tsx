import Link from "next/link";

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <main className="min-h-[100svh] grid lg:grid-cols-12">
      <aside className="hidden lg:flex lg:col-span-6 relative flex-col justify-between p-10 bg-panel border-r rule">
        <Link href="/" className="font-display text-3xl tracking-[0.12em] uppercase">
          Art<span className="text-accent">·</span>Center
        </Link>
        <blockquote className="font-display text-4xl leading-tight max-w-lg">
          “Every collection begins with <em className="text-accent">one</em> painting you cannot
          stop thinking about.”
        </blockquote>
        <p className="text-xs opacity-60">
          Verified accounts · Email &amp; SMS OTP protection · Off-platform payment tracking
        </p>
      </aside>
      <section className="lg:col-span-6 flex flex-col justify-center px-6 sm:px-14 py-16">
        {children}
      </section>
    </main>
  );
}
