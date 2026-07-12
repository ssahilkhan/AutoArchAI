import { create } from "zustand";
import { STORAGE_KEYS } from "@/config";

type Theme = "light" | "dark" | "system";

interface ThemeState {
  theme: Theme;
  resolvedTheme: "light" | "dark";
  setTheme: (theme: Theme) => void;
}

function getSystemTheme(): "light" | "dark" {
  return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
}

function applyTheme(resolved: "light" | "dark") {
  document.documentElement.classList.toggle("dark", resolved === "dark");
}

const stored = localStorage.getItem(STORAGE_KEYS.THEME) as Theme | null;
const initial = stored || "system";
const initialResolved = initial === "system" ? getSystemTheme() : initial;
applyTheme(initialResolved);

export const useThemeStore = create<ThemeState>((set) => ({
  theme: initial,
  resolvedTheme: initialResolved,

  setTheme: (theme) => {
    const resolved = theme === "system" ? getSystemTheme() : theme;
    localStorage.setItem(STORAGE_KEYS.THEME, theme);
    applyTheme(resolved);
    set({ theme, resolvedTheme: resolved });
  },
}));
