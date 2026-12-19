import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useForm } from "react-hook-form";
import { authApi } from "@/api";
import { useAuthStore } from "@/store";
import { Button } from "@/components";

interface RegisterForm {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export function RegisterPage() {
  const { register, handleSubmit, formState: { errors } } = useForm<RegisterForm>();
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const authLogin = useAuthStore((s) => s.login);
  const navigate = useNavigate();

  const onSubmit = async (data: RegisterForm) => {
    setError("");
    setLoading(true);
    try {
      const res = await authApi.register(data);
      authLogin(res.data.user, res.data.accessToken, res.data.refreshToken);
      navigate("/");
    } catch (e: any) {
      setError(e.response?.data?.message || "Registration failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <h2 className="text-xl font-semibold text-white">Create account</h2>
      {error && <p className="rounded-lg bg-red-500/10 p-3 text-sm text-red-400">{error}</p>}
      <div className="grid grid-cols-2 gap-3">
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-300">First name</label>
          <input {...register("firstName", { required: "First name is required" })} className="w-full rounded-lg border border-gray-700 bg-gray-800 px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50" />
          {errors.firstName && <p className="mt-1 text-xs text-red-400">{errors.firstName.message}</p>}
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-gray-300">Last name</label>
          <input {...register("lastName", { required: "Last name is required" })} className="w-full rounded-lg border border-gray-700 bg-gray-800 px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50" />
          {errors.lastName && <p className="mt-1 text-xs text-red-400">{errors.lastName.message}</p>}
        </div>
      </div>
      <div>
        <label className="mb-1 block text-sm font-medium text-gray-300">Email</label>
        <input type="email" {...register("email", { required: "Email is required" })} className="w-full rounded-lg border border-gray-700 bg-gray-800 px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50" />
        {errors.email && <p className="mt-1 text-xs text-red-400">{errors.email.message}</p>}
      </div>
      <div>
        <label className="mb-1 block text-sm font-medium text-gray-300">Password</label>
        <input type="password" {...register("password", { required: "Password is required", minLength: { value: 8, message: "Password must be at least 8 characters" } })} className="w-full rounded-lg border border-gray-700 bg-gray-800 px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50" />
        {errors.password && <p className="mt-1 text-xs text-red-400">{errors.password.message}</p>}
      </div>
      <Button type="submit" loading={loading} className="w-full">Create account</Button>
      <p className="text-center text-sm text-gray-400">
        Already have an account? <Link to="/login" className="text-primary-400 hover:underline">Sign in</Link>
      </p>
    </form>
  );
}
