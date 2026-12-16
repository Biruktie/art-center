import Link from "next/link";

export default function ResetPasswordPage() {
  return (
    <div className="max-w-md w-full mx-auto">
      <p className="label text-accent">Account Recovery</p>
      <h1 className="font-display text-5xl mt-3">
        Reset <em>password</em>
      </h1>
      <p className="mt-4 text-sm opacity-75 leading-relaxed">
        Token-based password recovery completion view (<strong>ART-19 / FR-IAM-004</strong>).
      </p>
      <div className="mt-6">
        <Link href="/login" className="btn btn-line">
          Back to login
        </Link>
      </div>
    </div>
  );
}
