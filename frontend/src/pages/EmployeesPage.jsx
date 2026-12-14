import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { UserPlus, Trash2, Copy, Check, ExternalLink, RefreshCw } from 'lucide-react';
import { api } from '../services/api';
import { VerdictBadge } from '../components/common/VerdictBadge';

const ALL_LANGUAGES = ['Java', 'Python', 'JavaScript', 'SQL'];

export function EmployeesPage() {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [roleTitle, setRoleTitle] = useState('');
  const [department, setDepartment] = useState('');
  const [selectedLangs, setSelectedLangs] = useState(['Java', 'Python']);
  const [creating, setCreating] = useState(false);
  const [latestCreated, setLatestCreated] = useState(null);
  const [copiedCode, setCopiedCode] = useState('');

  const load = async () => {
    try {
      setEmployees(await api.employees.list());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const toggleLang = (lang) => {
    setSelectedLangs((prev) =>
      prev.includes(lang) ? prev.filter((l) => l !== lang) : [...prev, lang]
    );
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (selectedLangs.length === 0) {
      setError('Select at least one language claimed on the employee resume.');
      return;
    }
    setError('');
    setCreating(true);
    try {
      const assessment = await api.employees.create({
        fullName,
        email,
        roleTitle,
        department,
        resumeLanguages: selectedLangs,
      });
      setLatestCreated(assessment);
      setFullName('');
      setEmail('');
      setRoleTitle('');
      setDepartment('');
      await load();
    } catch (err) {
      setError(err.message);
    } finally {
      setCreating(false);
    }
  };

  const handleRegenerate = async (empId) => {
    setError('');
    try {
      const assessment = await api.employees.regenerateAssessment(empId);
      setLatestCreated(assessment);
      await load();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDelete = async (empId) => {
    try {
      await api.employees.remove(empId);
      setEmployees((prev) => prev.filter((e) => e.id !== empId));
    } catch (err) {
      setError(err.message);
    }
  };

  const copyInviteLink = (code) => {
    navigator.clipboard.writeText(`${window.location.origin}/assess/${code}`);
    setCopiedCode(code);
    setTimeout(() => setCopiedCode(''), 1800);
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-[#2A180D]">Employees &amp; Resume Skill Tests</h1>
        <p className="mt-1 text-sm text-slate-600">
          Add employees and select the programming languages on their resume. SkillChecker automatically generates one coding challenge per language.
        </p>
      </div>

      {error && (
        <div className="rounded-xl border border-rose-300 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {error}
        </div>
      )}

      {latestCreated && (
        <div className="rounded-2xl border border-emerald-300 bg-emerald-50/90 p-5 text-sm text-emerald-900">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="font-bold">
                Assessment Ready for {latestCreated.employeeName} ({latestCreated.tasks.length} coding problems assigned)
              </p>
              <p className="mt-1 text-xs text-emerald-800">
                Access Code: <strong className="font-mono">{latestCreated.accessCode}</strong> — Share this link with the employee so they can solve their language challenges.
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => copyInviteLink(latestCreated.accessCode)}
                className="inline-flex items-center gap-1.5 rounded-xl bg-white px-3.5 py-2 text-xs font-bold text-emerald-800 ring-1 ring-emerald-300 hover:bg-emerald-100"
              >
                {copiedCode === latestCreated.accessCode ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                Copy Test Link
              </button>
              <Link
                to={`/assess/${latestCreated.accessCode}`}
                className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-700 px-3.5 py-2 text-xs font-bold text-white hover:bg-emerald-800"
              >
                Open Test UI <ExternalLink className="h-3.5 w-3.5" />
              </Link>
            </div>
          </div>
        </div>
      )}

      {/* Add Employee Form */}
      <form onSubmit={handleCreate} className="mocha-card space-y-4 rounded-2xl p-6">
        <h2 className="flex items-center gap-2 text-base font-bold text-[#2A180D]">
          <UserPlus className="h-4 w-4 text-[#8A5732]" />
          Add Employee &amp; Auto-Assign Coding Problems
        </h2>

        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <input
            type="text"
            required
            placeholder="Employee Full Name"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
          />
          <input
            type="email"
            required
            placeholder="Employee Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
          />
          <input
            type="text"
            required
            placeholder="Role (e.g. Software Engineer)"
            value={roleTitle}
            onChange={(e) => setRoleTitle(e.target.value)}
            className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
          />
          <input
            type="text"
            placeholder="Department (optional)"
            value={department}
            onChange={(e) => setDepartment(e.target.value)}
            className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2.5 text-sm text-[#2A180D] outline-none focus:border-[#8A5732]"
          />
        </div>

        <div>
          <label className="mb-2 block text-xs font-bold uppercase tracking-wider text-[#724424]">
            Languages Listed on Employee&apos;s Resume (1 coding problem assigned per language)
          </label>
          <div className="flex flex-wrap gap-2.5">
            {ALL_LANGUAGES.map((lang) => {
              const active = selectedLangs.includes(lang);
              return (
                <button
                  key={lang}
                  type="button"
                  onClick={() => toggleLang(lang)}
                  className={`rounded-xl border px-4 py-2 text-xs font-bold transition ${
                    active
                      ? 'border-[#8A5732] bg-[#8A5732] text-white shadow-sm'
                      : 'border-[#D4B69C] bg-[#FCF8F4] text-[#5A341B] hover:bg-[#F5EAE0]'
                  }`}
                >
                  {lang}
                </button>
              );
            })}
          </div>
        </div>

        <div className="flex justify-end">
          <button
            type="submit"
            disabled={creating}
            className="rounded-xl btn-brown px-6 py-2.5 text-sm font-bold text-white shadow-md shadow-[#D4B69C]/60 hover:brightness-105 disabled:opacity-60"
          >
            {creating ? 'Generating Assessment...' : 'Create Employee & Generate Coding Test'}
          </button>
        </div>
      </form>

      {/* Employee List */}
      <div className="mocha-card rounded-2xl p-6">
        <h2 className="mb-4 text-base font-bold text-[#2A180D]">Employee Roster ({employees.length})</h2>
        {loading ? (
          <div className="h-32 animate-pulse rounded-xl bg-[#FCF8F4]" />
        ) : employees.length === 0 ? (
          <p className="py-6 text-center text-sm text-slate-500">No employees added yet.</p>
        ) : (
          <div className="space-y-3">
            {employees.map((emp) => (
              <div
                key={emp.id}
                className="flex flex-col justify-between gap-4 rounded-2xl border border-[#E8D5C4] bg-[#FCF8F4] p-4 sm:flex-row sm:items-center"
              >
                <div>
                  <div className="flex flex-wrap items-center gap-2.5">
                    <span className="text-base font-bold text-[#2A180D]">{emp.fullName}</span>
                    <VerdictBadge verdict={emp.latestVerdict} />
                    {emp.latestScore != null && (
                      <span className="font-mono text-xs font-bold text-[#724424]">{emp.latestScore}%</span>
                    )}
                  </div>
                  <p className="mt-0.5 text-xs text-slate-600">
                    {emp.roleTitle} {emp.department ? `· ${emp.department}` : ''} · {emp.email}
                  </p>
                  <div className="mt-2 flex flex-wrap gap-1.5">
                    {emp.resumeLanguages.map((l) => (
                      <span key={l} className="rounded-md bg-[#F5EAE0] px-2 py-0.5 text-[11px] font-semibold text-[#5A341B]">
                        {l}
                      </span>
                    ))}
                  </div>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  {emp.latestAccessCode && (
                    <>
                      <button
                        type="button"
                        onClick={() => copyInviteLink(emp.latestAccessCode)}
                        className="inline-flex items-center gap-1.5 rounded-xl border border-[#D4B69C] bg-white px-3 py-1.5 font-mono text-xs font-semibold text-[#5A341B] hover:bg-[#F5EAE0]"
                      >
                        {copiedCode === emp.latestAccessCode ? <Check className="h-3.5 w-3.5 text-emerald-600" /> : <Copy className="h-3.5 w-3.5" />}
                        {emp.latestAccessCode}
                      </button>
                      <Link
                        to={`/assess/${emp.latestAccessCode}`}
                        className="inline-flex items-center gap-1 rounded-xl bg-[#8A5732] px-3 py-1.5 text-xs font-bold text-white hover:bg-[#724424]"
                      >
                        Launch Test <ExternalLink className="h-3.5 w-3.5" />
                      </Link>
                    </>
                  )}
                  <button
                    type="button"
                    onClick={() => handleRegenerate(emp.id)}
                    title="Assign fresh coding assessment"
                    className="rounded-xl border border-[#E8D5C4] bg-white p-2 text-[#724424] hover:bg-[#F5EAE0]"
                  >
                    <RefreshCw className="h-4 w-4" />
                  </button>
                  <button
                    type="button"
                    onClick={() => handleDelete(emp.id)}
                    title="Delete employee"
                    className="rounded-xl border border-rose-200 bg-white p-2 text-rose-600 hover:bg-rose-50"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
