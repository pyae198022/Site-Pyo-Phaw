import React, { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';

function RegisterForm({ onNavigate }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const { register, isAuthenticated } = useAuth();

  useEffect(() => {
    if (isAuthenticated) onNavigate('dashboard');
  }, [isAuthenticated, onNavigate]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setSubmitting(true);
    try {
      await register({ email, password });
      setSuccess('Account created. Please sign in.');
      onNavigate('login');
    } catch (err) {
      setError(err.message || 'Registration failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="space-y-6 p-6 sm:p-8 rounded-2xl bg-white/90 backdrop-blur border border-white/20 max-w-md w-full mx-auto"
    >
      <h2 className="text-2xl font-bold text-gray-900 text-center">Create account</h2>

      {error && (
        <div className="bg-red-100 border-red-400 text-red-700 px-4 py-3 rounded-md text-sm mb-4">
          {error}
        </div>
      )}
      {success && (
        <div className="bg-green-100 border-green-400 text-green-700 px-4 py-3 rounded-md text-sm mb-4">
          {success}
        </div>
      )}

      <div className="space-y-4">
        <div>
          <label htmlFor="email" className="block text-sm font-medium text-gray-500 mb-1">
            Email address
          </label>
          <input
            id="email"
            type="email"
            value={email}
            onChange={e => setEmail(e.target.value)}
            required
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="farmer@example.com"
          />
        </div>

        <div>
          <label htmlFor="password" className="block text-sm font-medium text-gray-500 mb-1">
            Password
          </label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            required
            minLength={8}
            className="w-full px-4 py-3 rounded-xl border border-gray-300 focus:border-forest-500 focus:outline-none transition-colors"
            placeholder="********"
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="w-full py-3 rounded-xl font-medium transition-colors disabled:opacity-60 cursor-not-allowed bg-forest-600 text-white hover:bg-forest-700"
      >
        {submitting ? 'Creating...' : 'Create account'}
      </button>

      <p className="text-center text-xs text-gray-500 mt-4">
        Already have an account?{' '}
        <button type="button" className="text-forest-700 underline" onClick={() => onNavigate('login')}>
          Sign in
        </button>
      </p>
    </form>
  );
}

export default function RegisterPage({ onNavigate }) {
  return (
    <div className="min-h-screen bg-gradient-to-br from-forest-700 via-forest-800 to-forest-950 p-6 sm:p-8">
      <div className="max-w-md w-full mx-auto">
        <RegisterForm onNavigate={onNavigate} />
      </div>
    </div>
  );
}
