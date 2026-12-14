import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Award, Code2, ShieldCheck, ArrowRight, Terminal } from 'lucide-react';

export function LandingPage() {
  const [accessCode, setAccessCode] = useState('');
  const navigate = useNavigate();

  const handleStartTest = (e) => {
    e.preventDefault();
    const cleaned = accessCode.trim().toUpperCase();
    if (!cleaned) return;
    navigate(`/assess/${encodeURIComponent(cleaned)}`);
  };

  return (
    <div className="min-h-screen px-4 py-10 sm:px-6 lg:px-8">
      <div className="mx-auto max-w-5xl">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl btn-brown text-white shadow-lg shadow-[#D4B69C]/60">
              <Award className="h-6 w-6" />
            </div>
            <div>
              <span className="block text-xl font-extrabold tracking-tight text-[#2A180D]">SkillChecker</span>
              <span className="block text-xs font-medium text-[#8A5732]">Smart Technical Skill Assessment</span>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <Link
              to="/login"
              className="rounded-xl border border-[#D4B69C] bg-white px-4 py-2 text-sm font-semibold text-[#5A341B] hover:bg-[#FCF8F4]"
            >
              Recruiter Sign In
            </Link>
            <Link
              to="/register"
              className="rounded-xl btn-brown px-4 py-2 text-sm font-semibold text-white shadow-md shadow-[#D4B69C]/60 hover:brightness-105"
            >
              Create Account
            </Link>
          </div>
        </header>

        <section className="mt-12 grid gap-8 lg:grid-cols-12 lg:items-center">
          <div className="lg:col-span-7">
            <span className="inline-flex items-center gap-2 rounded-full border border-[#D4B69C] bg-[#F5EAE0]/80 px-3.5 py-1 text-xs font-bold text-[#5A341B]">
              <ShieldCheck className="h-3.5 w-3.5 text-[#8A5732]" />
              Verify Resume Languages with Real Code Execution
            </span>
            <h1 className="mt-4 text-3xl font-extrabold tracking-tight text-[#2A180D] sm:text-4xl">
              Know whether employees can actually code in the languages on their resume.
            </h1>
            <p className="mt-4 text-base leading-relaxed text-slate-600">
              Recruiters add an employee and select the languages listed on their resume (Java, Python, JavaScript, SQL). SkillChecker assigns one coding problem per language and executes submitted code against real test cases in MySQL-backed assessments.
            </p>

            <div className="mt-6 grid gap-3 sm:grid-cols-2">
              <div className="mocha-card rounded-2xl p-4">
                <Code2 className="h-5 w-5 text-[#8A5732]" />
                <h3 className="mt-2 text-sm font-bold text-[#2A180D]">1 Problem Per Resume Language</h3>
                <p className="mt-1 text-xs text-slate-600">Every claimed language is verified individually with automated test suites.</p>
              </div>
              <div className="mocha-card rounded-2xl p-4">
                <Terminal className="h-5 w-5 text-[#8A5732]" />
                <h3 className="mt-2 text-sm font-bold text-[#2A180D]">Real Java/Python/JS/SQL Runner</h3>
                <p className="mt-1 text-xs text-slate-600">Compiles and executes candidate solutions live with pass/fail scoring.</p>
              </div>
            </div>
          </div>

          <div className="mocha-card rounded-3xl p-7 lg:col-span-5">
            <h2 className="text-lg font-extrabold text-[#2A180D]">Employee Assessment Portal</h2>
            <p className="mt-1 text-sm text-slate-600">
              Received an assessment code from HR? Enter it below to launch your coding challenge.
            </p>

            <form onSubmit={handleStartTest} className="mt-5 space-y-4">
              <div>
                <label className="mb-1.5 block text-xs font-bold uppercase tracking-wider text-[#724424]">
                  Assessment Access Code
                </label>
                <input
                  type="text"
                  required
                  value={accessCode}
                  onChange={(e) => setAccessCode(e.target.value)}
                  placeholder="e.g. SC-A9K2P4"
                  className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-4 py-3 font-mono text-sm font-semibold uppercase text-[#2A180D] placeholder-[#BC926E] outline-none focus:border-[#8A5732] focus:ring-2 focus:ring-[#E8D5C4]"
                />
              </div>
              <button
                type="submit"
                className="flex w-full items-center justify-center gap-2 rounded-xl btn-brown py-3 text-sm font-bold text-white shadow-lg shadow-[#D4B69C]/60 hover:brightness-105"
              >
                Start Coding Assessment
                <ArrowRight className="h-4 w-4" />
              </button>
            </form>
          </div>
        </section>
      </div>
    </div>
  );
}
