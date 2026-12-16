import Link from "next/link";

export default function VerifyPage() {
  return (
    <div className="max-w-md w-full mx-auto">
      <p className="label text-accent">Steps 2 &amp; 3 · Verify email &amp; phone</p>
      <h1 className="font-display text-5xl mt-3">
        Two quick <em>codes</em>
      </h1>
      <p className="mt-4 text-sm opacity-75 leading-relaxed">
        Account activation requires both <strong>Email Verification (ART-14)</strong> and{" "}
        <strong>Phone SMS OTP Verification (ART-15)</strong>.
      </p>
      <div className="mt-6 flex gap-3">
        <Link href="/feed" className="btn btn-ink">
          Go to feed
        </Link>
        <Link href="/apply" className="btn btn-line">
          Apply as artist
        </Link>
      </div>
    </div>
  );
}
