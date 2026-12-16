export function formatEtb(amount: number): string {
  return `ETB ${Math.round(amount).toLocaleString("en-US")}`;
}

export function formatShortNumber(value: number): string {
  if (value >= 1000) {
    return `${(value / 1000).toFixed(value >= 100000 ? 0 : 1).replace(/\.0$/, "")}k`;
  }
  return String(value);
}

export function formatDateRange(startIso: string, endIso: string): string {
  const opts: Intl.DateTimeFormatOptions = { month: "short", day: "numeric" };
  const start = new Date(startIso).toLocaleDateString("en-GB", opts);
  const end = new Date(endIso).toLocaleDateString("en-GB", { ...opts, year: "numeric" });
  return `${start} – ${end}`;
}
