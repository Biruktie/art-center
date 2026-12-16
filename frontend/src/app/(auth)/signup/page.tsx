import Link from "next/link";

export default function SignupPage() {
  return (
    <div className="max-w-md w-full mx-auto">
      <p className="label text-accent">Step 1 of 3 · Your account</p>
      <h1 className="font-display text-5xl mt-3">
        Join <em>ArtCenter</em>
      </h1>
      <p className="mt-3 text-sm opacity-70">
        Already a member?{" "}
        <Link href="/login" className="ulink text-accent">
          Log in
        </Link>
      </p>
      <p className="mt-8 text-sm opacity-75">
        Registration scaffold ready for <strong>ART-13</strong> (email, password, and international{" "}
        <code>+251</code> mobile number collection).
      </p>
      <div className="mt-6">
        <Link href="/verify" className="btn btn-ink">
          Continue to email &amp; SMS OTP verification
        </Link>
      </div>
    </div>
  );
}
