import { useThemeStore } from "@/store";

export function useTheme() {
  const { theme, resolvedTheme, setTheme } = useThemeStore();
  const toggle = () => setTheme(resolvedTheme === "dark" ? "light" : "dark");
  return { theme, resolvedTheme, setTheme, toggle };
}
