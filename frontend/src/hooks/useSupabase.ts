import { createBrowserClient } from "@supabase/ssr";
import { useEffect, useState } from "react";

export function useSupabase() {
  const supa = createBrowserClient(
    import.meta.env.VITE_SUPABASE_URL as string,
    import.meta.env.VITE_SUPABASE_ANON_KEY as string
  );

  const [session, setSession] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // Get initial session
    supa.auth.getSession().then(({ data, error: supaError }) => {
      if (supaError) {
        setError(supaError.message ?? String(supaError));
      } else if (data?.session) {
        setSession(data.session.access_token ?? null);
      }
    });

    // Listen for session changes
    const { data: { subscription} } = supa.auth.onAuthStateChange(
      (event: any, session: any) => {
        if (session?.access_token) {
          setSession(session.access_token);
        } else {
          setSession(null);
        }
      }
    );

    return () => {
      subscription.unsubscribe();
    };
  }, [supa]);

  return { supa, session, error };
}