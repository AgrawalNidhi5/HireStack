import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  Layers,
  Mail,
  Lock,
  ArrowRight,
  AlertCircle,
  Sparkles
} from 'lucide-react';
import { ApiError } from '../types';

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      await login(email, password);

      const user = JSON.parse(
          localStorage.getItem('hirestack_user') || '{}'
      );

      if (user.role === 'ADMIN') {
        navigate('/admin/dashboard');
      } else if (user.role === 'RECRUITER') {
        navigate('/recruiter/dashboard');
      } else {
        navigate('/student/dashboard');
      }

    } catch (err: unknown) {
      const apiErr = err as ApiError;
      setError(apiErr.message || 'Invalid email or password');

    } finally {
      setLoading(false);
    }
  };

  const fillDemoStudent = () => {
    setEmail('nidhi@test.com');
    setPassword('');
    setError(null);
  };

  const fillDemoRecruiter = () => {
    setEmail('recruiter@hirestack.com');
    setPassword('');
    setError(null);
  };

  const fillDemoAdmin = () => {
    setEmail('admin@hirestack.com');
    setPassword('');
    setError(null);
  };

  return (
      <div className="min-h-[80vh] flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-md space-y-8 bg-white p-8 rounded-2xl border border-slate-200/80 shadow-xl shadow-slate-100">

          <div className="text-center space-y-2">
            <div className="inline-flex w-12 h-12 rounded-2xl bg-indigo-600 items-center justify-center text-white shadow-md shadow-indigo-100 mb-2">
              <Layers className="w-6 h-6" />
            </div>

            <h2 className="text-2xl font-bold tracking-tight text-slate-900">
              Welcome back to HireStack
            </h2>

            <p className="text-sm text-slate-600">
              Sign in to access your dashboard and opportunities
            </p>
          </div>

          {/* Demo Account Email Selection */}
          <div className="bg-slate-50 border border-slate-200/80 rounded-xl p-3.5 space-y-2">

            <div className="flex items-center gap-1.5 text-xs font-semibold text-slate-700">
              <Sparkles className="w-3.5 h-3.5 text-indigo-600" />
              <span>Demo Account Quick Fill:</span>
            </div>

            <div className="grid grid-cols-3 gap-2">

              <button
                  type="button"
                  onClick={fillDemoStudent}
                  className="text-xs py-1.5 px-2 bg-white hover:bg-slate-100 text-slate-700 font-medium rounded-lg border border-slate-200 transition-colors text-center"
              >
                Student
              </button>

              <button
                  type="button"
                  onClick={fillDemoRecruiter}
                  className="text-xs py-1.5 px-2 bg-white hover:bg-slate-100 text-slate-700 font-medium rounded-lg border border-slate-200 transition-colors text-center"
              >
                Recruiter
              </button>

              <button
                  type="button"
                  onClick={fillDemoAdmin}
                  className="text-xs py-1.5 px-2 bg-indigo-50/50 hover:bg-indigo-100 text-indigo-700 font-medium rounded-lg border border-indigo-200 transition-colors text-center"
              >
                Admin
              </button>

            </div>

            <p className="text-xs text-slate-500">
              Select a demo account and enter its password manually.
            </p>

          </div>

          {error && (
              <div className="flex items-center gap-2 p-3.5 text-sm rounded-xl bg-rose-50 border border-rose-200 text-rose-700">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{error}</span>
              </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Email Address
              </label>

              <div className="relative">

                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                  <Mail className="w-4 h-4" />
                </div>

                <input
                    type="email"
                    required
                    autoComplete="username"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="you@domain.com"
                    className="w-full pl-10 pr-3.5 py-2.5 bg-white border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all"
                />

              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Password
              </label>

              <div className="relative">

                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-slate-400">
                  <Lock className="w-4 h-4" />
                </div>

                <input
                    type="password"
                    required
                    autoComplete="current-password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    className="w-full pl-10 pr-3.5 py-2.5 bg-white border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all"
                />

              </div>
            </div>

            <button
                type="submit"
                disabled={loading}
                className="w-full py-2.5 px-4 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl text-sm shadow-md shadow-indigo-100 transition-all flex items-center justify-center gap-2 disabled:opacity-50"
            >
              {loading ? (
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
              ) : (
                  <>
                    <span>Sign In</span>
                    <ArrowRight className="w-4 h-4" />
                  </>
              )}
            </button>

          </form>

          <p className="text-center text-xs text-slate-600">
            Don't have an account?{' '}
            <Link
                to="/register"
                className="font-semibold text-indigo-600 hover:text-indigo-700"
            >
              Create an account
            </Link>
          </p>

        </div>
      </div>
  );
};
