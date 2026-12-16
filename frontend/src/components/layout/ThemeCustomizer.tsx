"use client";

import { useState } from "react";
import {
  ACCENT_PALETTES,
  AccentId,
  ThemeDensity,
  ThemeFont,
  ThemeMode,
  useTheme,
} from "@/lib/theme/theme-provider";

export function ThemeCustomizer() {
  const { prefs, setPref, resetPrefs } = useTheme();
  const [open, setOpen] = useState(false);

  return (
    <div className="fixed right-5 bottom-5 z-[70]">
      {open && (
        <div
          role="dialog"
          aria-label="Customize appearance"
          className="mb-3 w-[300px] glass rounded-2xl p-5 shadow-2xl border rule"
        >
          <div className="flex justify-between items-center mb-2">
            <p className="font-display text-2xl italic">Make it yours</p>
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label="Close"
              className="text-2xl leading-none opacity-60 hover:opacity-100"
            >
              &times;
            </button>
          </div>

          <p className="label opacity-60 mt-3 mb-2">Accent</p>
          <div className="flex gap-2">
            {(Object.keys(ACCENT_PALETTES) as AccentId[]).map((id) => {
              const [c1, c2, label] = ACCENT_PALETTES[id];
              const active = prefs.accent === id;
              return (
                <button
                  key={id}
                  type="button"
                  aria-label={`${label} accent`}
                  title={label}
                  onClick={() => setPref("accent", id)}
                  className={`w-7 h-7 rounded-full outline-2 outline-offset-2 transition ${
                    active ? "outline-ink scale-105" : "outline-transparent"
                  }`}
                  style={{ background: `linear-gradient(135deg, rgb(${c1}), rgb(${c2}))` }}
                />
              );
            })}
          </div>

          <p className="label opacity-60 mt-4 mb-2">Mode</p>
          <div className="flex border rule rounded-full p-0.5 text-xs">
            {(
              [
                ["midnight", "Nocturne"],
                ["dusk", "Dusk"],
                ["light", "Atelier"],
              ] as [ThemeMode, string][]
            ).map(([m, label]) => (
              <button
                key={m}
                type="button"
                onClick={() => setPref("mode", m)}
                className={`flex-1 py-1.5 rounded-full transition ${
                  prefs.mode === m ? "bg-accent text-[#120f08] font-semibold" : "opacity-75"
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <p className="label opacity-60 mt-4 mb-2">Typography</p>
          <div className="flex border rule rounded-full p-0.5 text-xs">
            {(
              [
                ["cormorant", "Cormorant"],
                ["fraunces", "Fraunces"],
                ["modern", "DM Serif"],
              ] as [ThemeFont, string][]
            ).map(([f, label]) => (
              <button
                key={f}
                type="button"
                onClick={() => setPref("font", f)}
                className={`flex-1 py-1.5 rounded-full transition ${
                  prefs.font === f ? "bg-accent text-[#120f08] font-semibold" : "opacity-75"
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <p className="label opacity-60 mt-4 mb-2">Layout</p>
          <div className="flex border rule rounded-full p-0.5 text-xs">
            {(
              [
                ["airy", "Airy"],
                ["compact", "Compact"],
              ] as [ThemeDensity, string][]
            ).map(([d, label]) => (
              <button
                key={d}
                type="button"
                onClick={() => setPref("density", d)}
                className={`flex-1 py-1.5 rounded-full transition ${
                  prefs.density === d ? "bg-accent text-[#120f08] font-semibold" : "opacity-75"
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <div className="mt-4 flex items-center justify-between text-xs">
            <button
              type="button"
              onClick={() => setPref("motion", prefs.motion === "full" ? "reduced" : "full")}
              className="ulink opacity-80"
            >
              Motion: {prefs.motion === "full" ? "Full" : "Calm"}
            </button>
            <button type="button" onClick={resetPrefs} className="underline opacity-65">
              Reset
            </button>
          </div>
        </div>
      )}

      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        aria-expanded={open}
        className="flex items-center gap-2.5 glass rounded-full px-4 py-2.5 text-xs font-semibold shadow-xl hover:-translate-y-0.5 transition"
      >
        <span
          className="w-4 h-4 rounded-full"
          style={{
            background:
              "conic-gradient(rgb(var(--accent)), rgb(var(--accent-2)), rgb(var(--accent)))",
          }}
        />
        <span>Make it yours</span>
      </button>
    </div>
  );
}
