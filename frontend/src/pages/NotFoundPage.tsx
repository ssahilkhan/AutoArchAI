import { Link } from "react-router-dom";
import { Button } from "@/components";

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gray-950 text-center">
      <h1 className="text-6xl font-bold text-white">404</h1>
      <p className="mt-4 text-xl text-gray-300">Page not found</p>
      <p className="mt-2 text-sm text-gray-500">The page you're looking for doesn't exist.</p>
      <Link to="/" className="mt-8">
        <Button>Back to Dashboard</Button>
      </Link>
    </div>
  );
}
