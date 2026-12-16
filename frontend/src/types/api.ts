export interface HealthStatusResponse {
  status: string;
  service: string;
  timestamp: string;
  discoveryStatus: string;
}

export interface ArtworkSummary {
  id: string;
  title: string;
  artistId: string;
  artistName: string;
  imageUrl: string;
  medium: string;
  dimensions: string;
  year: number;
  priceEtb: number;
  status: "Available" | "In auction" | "Reserved" | "Sold" | "Exhibited";
}
