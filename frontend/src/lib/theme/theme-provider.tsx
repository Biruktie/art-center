"use client";

import React, { createContext, useContext, useEffect, useState } from "react";

export type ThemeMode = "midnight" | "dusk" | "light";
export type ThemeFont = "cormorant" | "fraunces" | "modern";
export type ThemeDensity = "airy" | "compact";
export type ThemeMotion = "full" | "reduced";
export type AccentId = "gold" | "vermilion" | "cobalt" | "jade" | "rose";

export interface ThemePrefs {
  mode: ThemeMode;
  accent: AccentId;
  font: ThemeFont;
  density: ThemeDensity;
  motion: ThemeMotion;
}

export const ACCENT_PALETTES: Record<AccentId, [string, string, string]> = {
  gold: ["212 175 55", "255 226 140", "Gold leaf"],
  vermilion: ["224 72 47", "240 140 90", "Vermilion"],
  cobalt: ["38 67 217", "110 140 255", "Cobalt"],
  jade: ["70 200 160", "160 240 210", "Jade"],
  rose: ["232 120 150", "255 190 205", "Rose"],
};

const DEFAULT_PREFS: ThemePrefs = {
  mode: "midnight",
  accent: "gold",
  font: "cormorant",
  density: "airy",
  motion: "full",
};

const STORAGE_KEY = "artcenter:prefs";

interface ThemeContextValue {
  prefs: ThemePrefs;
  setPref: <K extends keyof ThemePrefs>(key: K, value: ThemePrefs[K]) => void;
  resetPrefs: () => void;
}

const ThemeContext = createContext<ThemeContextValue | null>(null);

function applyPrefsToDom(prefs: ThemePrefs) {
  const root = document.documentElement;
  root.setAttribute("data-mode", prefs.mode);
  root.setAttribute("data-font", prefs.font);
  root.setAttribute("data-density", prefs.density);
  const pal = ACCENT_PALETTES[prefs.accent];
  if (pal) {
    root.style.setProperty("--accent", pal[0]);
    root.style.setProperty("--accent-2", pal[1]);
  }
  const sysReduced =
    typeof window !== "undefined" &&
    window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
  root.classList.toggle("reduce-motion", prefs.motion === "reduced" || sysReduced);
}

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  const [prefs, setPrefs] = useState<ThemePrefs>(() => {
    if (typeof window === "undefined") return DEFAULT_PREFS;
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        return { ...DEFAULT_PREFS, ...JSON.parse(raw) };
      }
    } catch {
      // Ignore corrupt localStorage entries
    }
    return DEFAULT_PREFS;
  });

  useEffect(() => {
    applyPrefsToDom(prefs);
  }, [prefs]);

  const setPref = <K extends keyof ThemePrefs>(key: K, value: ThemePrefs[K]) => {
    setPrefs((prev) => {
      const next = { ...prev, [key]: value };
      if (key === "mode" && value === "light" && prev.accent === "gold") {
        next.accent = "vermilion";
        next.font = "fraunces";
      } else if (key === "mode" && value !== "light" && prev.accent === "vermilion") {
        next.accent = "gold";
        next.font = "cormorant";
      }
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
      } catch {
        // Ignore storage quota errors
      }
      return next;
    });
  };

  const resetPrefs = () => {
    try {
      localStorage.removeItem(STORAGE_KEY);
    } catch {
      // Ignore
    }
    setPrefs(DEFAULT_PREFS);
  };

  return (
    <ThemeContext.Provider value={{ prefs, setPref, resetPrefs }}>{children}</ThemeContext.Provider>
  );
}

export function useTheme() {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error("useTheme must be used inside ThemeProvider");
  return ctx;
}
