// NOTE: This is Next.js-specific middleware.
// Vite/React projects typically handle session refresh via useEffect or API interceptors.
// Keeping for reference - not actively used in this Vite project.

import { createServerClient } from "@supabase/ssr";
import { type NextRequest, NextResponse } from "next/server";

const supabaseUrl = process.env.VITE_SUPABASE_URL;
const supabaseKey = process.env.VITE_SUPABASE_ANON_KEY;

export function middleware(request: NextRequest) {
  const response = NextResponse.next({ request });

  const supabase = createServerClient(
    supabaseUrl!,
    supabaseKey!,
    {
      cookies: {
        getAll() {
          return request.cookies.getAll();
        },
        setAll(cookiesToSet) {
          cookiesToSet.forEach(({ name, value, options }) =>
            request.cookies.set(name, value)
          );
          response.cookies.set(name, value);
        },
      },
    }
  );

  // Refresh session if expired
  supabase.auth.getSession().then(({ data: { session } }) => {
    if (session) {
      // Session is valid, response already has cookie set
    }
  });

  return response;
}