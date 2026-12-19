import { createServerClient } from "@supabase/ssr";
import { cookies } from "next/headers";

// This file is kept for reference, but this project uses Vite/React
// Session refresh in Vite is typically done via useEffect + supa.auth.getSession()
export const createServerClient = () => {
  throw new Error("Use createClient from './client.ts' for Vite/React");
};