import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Users, ShieldCheck, Clock, Award, ArrowUpRight, Copy, Check } from 'lucide-react';
import { api } from '../services/api';
import { VerdictBadge } from '../components/common/VerdictBadge';

function KpiCard({ icon: Icon, label, value, sub }) {
  return (
    <div className="mocha-card rounded-2xl p-5">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-bold uppercase tracking-wider text-[#8A5732]">{label}</p>
          <p className="mt-2 text-3xl font-extrabold text-[#2A180D]">{value}</p>
          {sub && <p className="mt-1 text-xs text-slate-600">{sub}</p>}
        </div>
        <div className="rounded-xl bg-[#F5EAE0] p-2.5 text-[#724424]">
          <Icon className="h-5 w-5" />
        </div>
      </div>
    </div>
  );
}

export function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [copiedCode, setCopiedCode] = useState('');

  useEffect(() => {
    api.dashboard
      .stats()
      .then(setStats)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const copyCode = (code) => {
    navigator.clipboard.writeText(`${window.location.origin}/assess/${code}`);
    setCopiedCode(code);
    setTimeout(() => setCopiedCode(''), 1800);
  };

  if (loading) {
    return <div className="h-64 animate-pulse rounded-3xl bg-white/70" />;
  }
  if (error) {
    return <div className="rounded-2xl border border-rose-300 bg-rose-50 p-5 text-sm text-rose-700">{error}</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-[#2A180D]">Skill Verification Dashboard</h1>
          <p className="mt-1 text-sm text-slate-600">
            Track which employees truly pass coding challenges for the languages listed on their resume.
          </p>
        </div>
        <Link
          to="/employees"
          className="rounded-xl btn-brown px-5 py-2.5 text-sm font-bold text-white shadow-md shadow-[#D4B69C]/60 hover:brightness-105"
        >
          + Add Employee &amp; Assign Test
        </Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <KpiCard icon={Users} label="Employees" value={stats.totalEmployees} sub="Registered candidates" />
        <KpiCard icon={ShieldCheck} label="Verified Skills" value={stats.verifiedAssessments} sub="Passed all resume tests" />
        <KpiCard icon={Clock} label="Pending Tests" value={stats.pendingAssessments} sub={`${stats.totalAssessments} total assigned`} />
        <KpiCard icon={Award} label="Average Score" value={`${stats.averageScore}%`} sub="Completed assessments" />
      </div>

      {/* Language Pass Rates */}
      <div className="mocha-card rounded-2xl p-6">
        <h2 className="text-base font-bold text-[#2A180D]">Verification Rate by Resume Language</h2>
        {stats.languageStats.length === 0 ? (
          <p className="mt-4 text-sm text-slate-500">Add employees to see per-language verification rates.</p>
        ) : (
          <div className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {stats.languageStats.map((ls) => (
              <div key={ls.language} className="rounded-xl border border-[#E8D5C4] bg-[#FCF8F4] p-4">
                <div className="flex items-center justify-between">
                  <span className="font-bold text-[#2A180D]">{ls.language}</span>
                  <span className="font-mono text-sm font-bold text-[#724424]">{ls.passRate}%</span>
                </div>
                <div className="mt-2 h-2 overflow-hidden rounded-full bg-[#F5EAE0]">
                  <div className="h-full rounded-full bg-[#8A5732]" style={{ width: `${ls.passRate}%` }} />
                </div>
                <p className="mt-2 text-xs text-slate-600">
                  {ls.verifiedTasks} verified / {ls.totalTasks} assigned
                </p>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Recent Assessments */}
      <div className="mocha-card rounded-2xl p-6">
        <h2 className="mb-4 text-base font-bold text-[#2A180D]">Recent Employee Assessments</h2>
        {stats.recentAssessments.length === 0 ? (
          <p className="py-6 text-center text-sm text-slate-500">No assessments created yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-[#E8D5C4] text-xs font-bold uppercase tracking-wider text-[#724424]">
                <tr>
                  <th className="pb-3 pr-4">Employee</th>
                  <th className="pb-3 pr-4">Resume Languages</th>
                  <th className="pb-3 pr-4">Access Code</th>
                  <th className="pb-3 pr-4">Score</th>
                  <th className="pb-3 pr-4">Verdict</th>
                  <th className="pb-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#F5EAE0]">
                {stats.recentAssessments.map((item) => (
                  <tr key={item.id} className="hover:bg-[#FCF8F4]/50">
                    <td className="py-3 pr-4">
                      <div className="font-semibold text-[#2A180D]">{item.employeeName}</div>
                      <div className="text-xs text-slate-500">{item.roleTitle}</div>
                    </td>
                    <td className="py-3 pr-4">
                      <div className="flex flex-wrap gap-1">
                        {item.resumeLanguages.map((lang) => (
                          <span key={lang} className="rounded-md bg-[#F5EAE0] px-2 py-0.5 text-xs font-semibold text-[#5A341B]">
                            {lang}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="py-3 pr-4">
                      <button
                        type="button"
                        onClick={() => copyCode(item.accessCode)}
                        className="inline-flex items-center gap-1.5 rounded-lg border border-[#E8D5C4] bg-[#FCF8F4] px-2.5 py-1 font-mono text-xs font-semibold text-[#5A341B] hover:bg-[#F5EAE0]"
                        title="Copy employee test link"
                      >
                        {item.accessCode}
                        {copiedCode === item.accessCode ? <Check className="h-3 w-3 text-emerald-600" /> : <Copy className="h-3 w-3" />}
                      </button>
                    </td>
                    <td className="py-3 pr-4 font-mono font-bold text-[#2A180D]">{item.overallScore}%</td>
                    <td className="py-3 pr-4">
                      <VerdictBadge verdict={item.verdict} />
                    </td>
                    <td className="py-3 text-right">
                      <Link
                        to={`/assessments/${item.id}`}
                        className="inline-flex items-center gap-1 rounded-lg bg-[#F5EAE0] px-3 py-1.5 text-xs font-bold text-[#5A341B] hover:bg-[#E8D5C4]"
                      >
                        Report <ArrowUpRight className="h-3.5 w-3.5" />
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
