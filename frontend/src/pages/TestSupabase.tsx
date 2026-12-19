import { useSupabase } from "@/hooks/useSupabase";
import { Page } from "react-router-dom";

export default function TestSupabase() {
  const { supa, session, error } = useSupabase();

  const handleSupabaseSignUp = async () => {
    const { data, error } = await supa.auth.signUp({
      email: `test${Date.now()}@example.com`,
      password: "password123",
    });

    if (error) {
      alert("Supabase Error: " + error.message);
      console.error("Full error:", error);
    } else {
      alert("Supabase user created: " + data.user?.email);
      console.log("User ID:", data.user?.id);
    }
  };

  const handleSupabaseLogin = async () => {
    const { data, error } = await supa.auth.signInWithPassword({
      email: `test${Date.now() % 1000}@example.com`,
      password: "password123",
    });

    if (error) {
      alert("Login failed: " + error.message);
    } else {
      alert("Logged in! Access token: " + (data.session?.access_token?.substring(0, 20) + "..."));
    }
  };

  return (
    <div style={{ padding: "2rem", maxWidth: "400px", fontFamily: "sans-serif" }}>
      <h2>Supabase Auth Test</h2>
      <p>
        This tests Supabase registration & login independently of your backend.
        No Java/Maven needed.
      </p>

      <div style={{ marginBottom: "1.5rem" }}>
        <h3>Sign Up</h3>
        <button
          onClick={handleSupabaseSignUp}
          style={{
            padding: "0.75rem 1.5rem",
            fontSize: "1rem",
            background: "#3fcce0",
            color: "white",
            border: "none",
            borderRadius: "6px",
            cursor: "pointer",
            marginBottom: "1rem",
          }}
        >
          Sign up with Supabase
        </button>
        {error && (
          <p style={{ color: "red", marginTop: "0.5rem" }}>
            {error.message}
          </p>
        )}
      </div>

      <div>
        <h3>Log In</h3>
        <button
          onClick={handleSupabaseLogin}
          style={{
            padding: "0.75rem 1.5rem",
            fontSize: "1rem",
            background: "#3fcce0",
            color: "white",
            border: "none",
            borderRadius: "6px",
            cursor: "pointer",
          }}
        >
          Log in with Supabase
        </button>
      </div>
    </div>
  );
}