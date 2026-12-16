import Link from "next/link";

export default function LoginPage() {
  return (
    <div className="max-w-md w-full mx-auto">
      <p className="label text-accent">Welcome back</p>
      <h1 className="font-display text-5xl mt-3">
        Log <em>in</em>
      </h1>
      <p className="mt-3 text-sm opacity-70">
        New to ArtCenter?{" "}
        <Link href="/signup" className="ulink text-accent">
          Create an account
        </Link>
      </p>

      <div className="mt-8 space-y-4">
        <p className="text-sm opacity-75">
          Auth scaffold ready for <strong>ART-16</strong> (Email &amp; password) and{" "}
          <strong>ART-23</strong> (Google Sign-In).
        </p>
        <div className="flex flex-wrap gap-3 pt-2">
          <Link href="/verify" className="btn btn-ink">
            Go to verification
          </Link>
          <Link href="/reset-password" className="btn btn-line">
            Forgot password
          </Link>
        </div>
      </div>
    </div>
  );
}
