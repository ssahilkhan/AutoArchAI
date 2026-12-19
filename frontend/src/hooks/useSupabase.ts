import { createClient } from "@/utils/supabase/client";
import { useEffect, useState } from "react";

export function useSupabase() {
  const [supa] = useState(() => createClient());
  const [session, setSession] = useState<any>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // Get initial session
    supa.auth.getSession().then(({ data }) => {
      setSession(data.session);
      setError(data.error?.message ?? null);
    });

    // Listen for session changes
    const { data: { subscription } } = supa.auth.onAuthStateChange(
      (event: string, session: any) => {
        setSession(session);
      }
    );

    return () => {
      subscription.unsubscribe();
    };
  }, [supa]);

  return { supa, session, error };
}