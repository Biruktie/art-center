import type { Metadata } from "next";
import "./globals.css";
import { Providers } from "@/components/layout/Providers";

export const metadata: Metadata = {
  title: "ArtCenter · Ethiopian & Contemporary Art Platform",
  description:
    "Discover original artworks, participate in live auctions, commission artists, and walk virtual exhibitions.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" data-mode="midnight" data-font="cormorant" data-density="airy">
      <body>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
