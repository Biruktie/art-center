"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";

import { register as createAccount } from "@/lib/api/auth";
import { ApiClientError } from "@/lib/api/client";

export default function SignupPage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [email, setEmail] = useState("");
  const [phoneNumber, setPhoneNumber] = useState("");
  const [password, setPassword] = useState("");

  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();

    setError("");
    setIsLoading(true);

    try {
      const user = await createAccount({
        firstName,
        lastName,
        email,
        phoneNumber,
        password,
      });

      queryClient.setQueryData(["auth", "registration"], user);

      router.push("/verify");
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
      } else {
        setError("Something went wrong. Please try again.");
      }
    } finally {
      setIsLoading(false);
    }
  }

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

      <form onSubmit={handleSubmit} className="mt-8 space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label htmlFor="firstName" className="label">
              First name
            </label>

            <input
              id="firstName"
              type="text"
              value={firstName}
              onChange={(e) => setFirstName(e.target.value)}
              autoComplete="given-name"
              required
              className="w-full mt-2"
            />
          </div>

          <div>
            <label htmlFor="lastName" className="label">
              Last name
            </label>

            <input
              id="lastName"
              type="text"
              value={lastName}
              onChange={(e) => setLastName(e.target.value)}
              autoComplete="family-name"
              required
              className="w-full mt-2"
            />
          </div>
        </div>

        <div>
          <label htmlFor="email" className="label">
            Email address
          </label>

          <input
            id="email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            autoComplete="email"
            placeholder="you@example.com"
            required
            className="w-full mt-2"
          />
        </div>

        <div>
          <label htmlFor="phoneNumber" className="label">
            International mobile number
          </label>

          <input
            id="phoneNumber"
            type="tel"
            value={phoneNumber}
            onChange={(e) => setPhoneNumber(e.target.value)}
            autoComplete="tel"
            placeholder="+251912345678"
            pattern="^\+[1-9][0-9]{7,14}$"
            title="Enter a valid international phone number."
            required
            className="w-full mt-2"
          />

          <p className="mt-1 text-xs opacity-60">Include your country code, e.g. +251.</p>
        </div>

        <div>
          <label htmlFor="password" className="label">
            Password
          </label>

          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="new-password"
            minLength={10}
            maxLength={128}
            required
            className="w-full mt-2"
          />

          <p className="mt-1 text-xs opacity-60">Use between 10 and 128 characters.</p>
        </div>

        {error && (
          <p role="alert" className="text-sm text-red-600">
            {error}
          </p>
        )}

        <button
          type="submit"
          disabled={isLoading}
          className="btn btn-ink w-full disabled:opacity-50"
        >
          {isLoading ? "Creating account..." : "Continue"}
        </button>
      </form>

      <p className="mt-6 text-sm opacity-75">
        Registration powered by <strong>ART-13</strong>.
      </p>
    </div>
  );
}
