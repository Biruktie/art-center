"use client";

import dynamic from "next/dynamic";
import { use } from "react";

const GalleryRoom3D = dynamic(() => import("@/components/gallery3d/GalleryRoom3D"), {
  ssr: false,
  loading: () => (
    <div className="fixed inset-0 grid place-items-center bg-[#0d0c10] text-white">
      <p className="font-display text-3xl italic">Hanging the works…</p>
    </div>
  ),
});

export default function ExhibitionRoomPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  return <GalleryRoom3D exhibitionId={id} />;
}
