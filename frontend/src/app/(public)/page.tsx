"use client";

import Image from "next/image";
import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api/client";
import type { HealthStatusResponse } from "@/types/api";

export default function HomePage() {
  const { data: health, isError } = useQuery({
    queryKey: ["backend-health"],
    queryFn: () => apiFetch<HealthStatusResponse>("/api/v1/health"),
    retry: false,
  });

  return (
    <main>
      <section className="relative min-h-[100svh] pt-[120px] pb-16 mx-auto max-w-[1440px] px-5 md:px-10 grid lg:grid-cols-12 gap-10 items-center">
        <div className="lg:col-span-7">
          <p className="label text-accent flex items-center gap-2.5">
            <span className="live-dot" />
            Ethiopian &amp; contemporary art · Nocturne / Atelier
          </p>
          <h1 className="font-display font-light text-[clamp(3.6rem,9vw,8.5rem)] leading-[0.88] tracking-tight mt-5">
            Art, <em className="text-accent">held</em>
            <br />
            after dark.
          </h1>
          <p className="mt-7 max-w-xl text-lg opacity-80 leading-relaxed">
            Discover original works by Ethiopian and contemporary artists, bid in live auctions,
            commission custom pieces, and walk curated exhibitions in 3D.
          </p>

          <div className="mt-9 flex flex-wrap gap-3">
            <Link href="/explore" className="btn btn-ink">
              Explore the collection
            </Link>
            <Link href="/exhibitions/ex1/room" className="btn btn-line">
              Walk the 3D room
            </Link>
          </div>

          <div className="mt-10 inline-flex items-center gap-3 glass rounded-full px-4 py-2 text-xs">
            <span
              className={`w-2 h-2 rounded-full ${
                health?.status === "UP" ? "bg-emerald-400" : isError ? "bg-amber-400" : "bg-stone"
              }`}
            />
            <span>
              Backend API:{" "}
              {health?.status === "UP"
                ? `Connected (${health.discoveryStatus})`
                : isError
                  ? "Offline (start Spring Boot on :8080)"
                  : "Checking..."}
            </span>
          </div>
        </div>

        <div className="lg:col-span-5 grid grid-cols-2 gap-4">
          <div className="relative aspect-[4/5] overflow-hidden rounded-2xl border rule">
            <Image
              src="/images/artworks/art-03.jpg"
              alt="Blue Hour in Piassa"
              fill
              className="object-cover"
              priority
            />
          </div>
          <div className="relative aspect-[4/5] overflow-hidden rounded-2xl border rule mt-8">
            <Image
              src="/images/artworks/art-10.jpg"
              alt="After the Rain, Bole"
              fill
              className="object-cover"
              priority
            />
          </div>
        </div>
      </section>
    </main>
  );
}
