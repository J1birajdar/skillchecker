import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Award, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState('');
  const [companyName, setCompanyName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await register(fullName, email, companyName, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.validationErrors ? Object.values(err.validationErrors)[0] : err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center px-4 py-12">
      <div className="mocha-card w-full max-w-md rounded-3xl p-8">
        <div className="flex flex-col items-center text-center">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl btn-brown text-white shadow-md shadow-[#D4B69C]/60">
            <Award className="h-6 w-6" />
          </div>
          <h1 className="mt-4 text-2xl font-extrabold text-[#2A180D]">Create Recruiter Account</h1>
          <p className="mt-1 text-sm text-slate-600">Start verifying employee programming skills</p>
        </div>

        {error && (
          <div className="mt-5 rounded-xl border border-rose-300 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#724424]">Full Name</label>
            <input
              type="text"
              required
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              placeholder="Jyoti Birajdar"
              className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-4 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
            />
          </div>
          <div>
            <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#724424]">Company</label>
            <input
              type="text"
              required
              value={companyName}
              onChange={(e) => setCompanyName(e.target.value)}
              placeholder="Acme Tech"
              className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-4 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
            />
          </div>
          <div>
            <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#724424]">Work Email</label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="hr@company.com"
              className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-4 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
            />
          </div>
          <div>
            <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#724424]">Password (min 6 chars)</label>
            <input
              type="password"
              required
              minLength={6}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Create a password"
              className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-4 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
            />
          </div>
          <button
            type="submit"
            disabled={submitting}
            className="flex w-full items-center justify-center gap-2 rounded-xl btn-brown py-2.5 text-sm font-bold text-white shadow-md shadow-[#D4B69C]/60 hover:brightness-105 disabled:opacity-60"
          >
            {submitting ? 'Creating account...' : 'Create Account'}
            <ArrowRight className="h-4 w-4" />
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-bold text-[#724424] hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
