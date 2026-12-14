import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Award, Play, Send, CheckCircle2, XCircle, Loader2, ArrowLeft } from 'lucide-react';
import { api } from '../services/api';
import { VerdictBadge } from '../components/common/VerdictBadge';

export function CandidateAssessmentPage() {
  const { accessCode } = useParams();
  const [assessment, setAssessment] = useState(null);
  const [activeTaskIdx, setActiveTaskIdx] = useState(0);
  const [codeByTask, setCodeByTask] = useState({});
  const [runResult, setRunResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [executing, setExecuting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.publicAssessments
      .load(accessCode)
      .then((data) => {
        setAssessment(data);
        const initialCode = {};
        data.tasks.forEach((t) => {
          initialCode[t.id] = t.latestCode || t.starterCode || '';
        });
        setCodeByTask(initialCode);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [accessCode]);

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center text-sm font-semibold text-[#724424]">
        Loading your SkillChecker coding workspace...
      </div>
    );
  }

  if (error && !assessment) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center p-6 text-center">
        <div className="mocha-card max-w-md rounded-3xl p-8">
          <h1 className="text-xl font-extrabold text-[#2A180D]">Assessment Not Found</h1>
          <p className="mt-2 text-sm text-rose-700">{error}</p>
          <Link to="/" className="mt-5 inline-flex items-center gap-2 rounded-xl bg-[#8A5732] px-4 py-2 text-sm font-bold text-white">
            <ArrowLeft className="h-4 w-4" /> Return Home
          </Link>
        </div>
      </div>
    );
  }

  const activeTask = assessment.tasks[activeTaskIdx];
  const currentCode = codeByTask[activeTask.id] ?? '';

  const handleRun = async (isSubmit) => {
    setError('');
    setExecuting(true);
    try {
      const res = isSubmit
        ? await api.publicAssessments.submit(accessCode, activeTask.id, currentCode)
        : await api.publicAssessments.runSamples(accessCode, activeTask.id, currentCode);
      setRunResult(res);

      if (isSubmit) {
        const refreshed = await api.publicAssessments.load(accessCode);
        setAssessment(refreshed);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setExecuting(false);
    }
  };

  return (
    <div className="min-h-screen p-4 sm:p-6">
      <div className="mx-auto max-w-7xl space-y-5">
        {/* Header */}
        <header className="mocha-card flex flex-wrap items-center justify-between gap-4 rounded-2xl px-6 py-4">
          <div className="flex items-center gap-3">
            <Link to="/" className="flex h-10 w-10 items-center justify-center rounded-xl btn-brown text-white">
              <Award className="h-5 w-5" />
            </Link>
            <div>
              <div className="flex items-center gap-2.5">
                <h1 className="text-lg font-extrabold text-[#2A180D]">{assessment.employeeName}</h1>
                <VerdictBadge verdict={assessment.verdict} />
              </div>
              <p className="text-xs text-slate-600">
                {assessment.roleTitle} · Code: <span className="font-mono font-bold text-[#724424]">{assessment.accessCode}</span>
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {assessment.tasks.map((task, idx) => (
              <button
                key={task.id}
                type="button"
                onClick={() => {
                  setActiveTaskIdx(idx);
                  setRunResult(null);
                  setError('');
                }}
                className={`inline-flex items-center gap-1.5 rounded-xl border px-3.5 py-2 text-xs font-bold transition ${
                  idx === activeTaskIdx
                    ? 'border-[#8A5732] bg-[#8A5732] text-white shadow-sm'
                    : 'border-[#E8D5C4] bg-[#FCF8F4] text-[#5A341B] hover:bg-[#F5EAE0]'
                }`}
              >
                {task.verified && <CheckCircle2 className="h-3.5 w-3.5 text-emerald-300" />}
                {task.language}
                {task.status === 'SUBMITTED' && <span className="font-mono opacity-85">({task.bestScore}%)</span>}
              </button>
            ))}
          </div>
        </header>

        {error && (
          <div className="rounded-xl border border-rose-300 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            {error}
          </div>
        )}

        {/* Split Problem + Code Editor */}
        <div className="grid gap-5 lg:grid-cols-12">
          <section className="mocha-card space-y-4 rounded-2xl p-6 lg:col-span-5">
            <div className="flex items-center justify-between">
              <span className="rounded-lg bg-[#F5EAE0] px-3 py-1 text-xs font-bold text-[#5A341B]">
                {activeTask.language} Challenge
              </span>
              <span className="rounded-lg bg-[#FCF8F4] px-2.5 py-1 text-xs font-semibold text-[#724424]">
                {activeTask.difficulty}
              </span>
            </div>

            <h2 className="text-xl font-extrabold text-[#2A180D]">{activeTask.problemTitle}</h2>
            <p className="text-sm leading-relaxed text-slate-700">{activeTask.problemDescription}</p>

            <div className="space-y-3 pt-2">
              <h3 className="text-xs font-bold uppercase tracking-wider text-[#724424]">Sample Test Cases</h3>
              {activeTask.sampleTestCases.map((tc, i) => (
                <div key={i} className="rounded-xl border border-[#E8D5C4] bg-[#FCF8F4] p-3 font-mono text-xs">
                  <div className="text-[#724424] font-semibold">Input:</div>
                  <pre className="mt-1 whitespace-pre-wrap text-slate-800">{tc.inputData}</pre>
                  <div className="mt-2 text-[#724424] font-semibold">Expected Output:</div>
                  <pre className="mt-1 whitespace-pre-wrap text-emerald-800">{tc.expectedOutput}</pre>
                </div>
              ))}
            </div>
          </section>

          <section className="mocha-card flex flex-col rounded-2xl p-5 lg:col-span-7">
            <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
              <span className="font-mono text-xs font-bold text-[#5A341B]">
                Editor — {activeTask.language}
              </span>
              <div className="flex gap-2">
                <button
                  type="button"
                  disabled={executing}
                  onClick={() => handleRun(false)}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-[#D4B69C] bg-white px-4 py-2 text-xs font-bold text-[#5A341B] hover:bg-[#FCF8F4] disabled:opacity-50"
                >
                  {executing ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <Play className="h-3.5 w-3.5" />}
                  Run Samples
                </button>
                <button
                  type="button"
                  disabled={executing}
                  onClick={() => handleRun(true)}
                  className="inline-flex items-center gap-1.5 rounded-xl btn-brown px-5 py-2 text-xs font-bold text-white shadow-md shadow-[#D4B69C]/60 hover:brightness-105 disabled:opacity-50"
                >
                  {executing ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : <Send className="h-3.5 w-3.5" />}
                  Submit &amp; Verify
                </button>
              </div>
            </div>

            <textarea
              rows={15}
              spellCheck={false}
              value={currentCode}
              onChange={(e) =>
                setCodeByTask((prev) => ({ ...prev, [activeTask.id]: e.target.value }))
              }
              className="mocha-editor w-full flex-1 rounded-xl p-4 font-mono text-xs leading-relaxed outline-none focus:border-[#8A5732] focus:ring-2 focus:ring-[#E8D5C4]"
            />

            {runResult && (
              <div className="mt-4 space-y-3 rounded-xl border border-[#E8D5C4] bg-[#FCF8F4] p-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-sm font-bold text-[#2A180D]">
                    {runResult.compileSuccess
                      ? `Passed ${runResult.passedTests} / ${runResult.totalTests} test cases (${runResult.score}%)`
                      : 'Compilation / Syntax Error'}
                  </span>
                  <span className="font-mono text-xs text-[#8A5732]">{runResult.executionTimeMs} ms</span>
                </div>

                {!runResult.compileSuccess && runResult.compileError && (
                  <pre className="overflow-x-auto rounded-lg border border-rose-300 bg-rose-50 p-3 font-mono text-xs text-rose-800">
                    {runResult.compileError}
                  </pre>
                )}

                <div className="grid gap-2 sm:grid-cols-2">
                  {runResult.results.map((r) => (
                    <div
                      key={r.index}
                      className={`rounded-lg border p-3 text-xs ${
                        r.passed
                          ? 'border-emerald-300 bg-emerald-50/70 text-emerald-900'
                          : 'border-rose-300 bg-rose-50/70 text-rose-900'
                      }`}
                    >
                      <div className="flex items-center justify-between font-bold">
                        <span className="flex items-center gap-1.5">
                          {r.passed ? <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600" /> : <XCircle className="h-3.5 w-3.5 text-rose-600" />}
                          Test #{r.index} ({r.sample ? 'Sample' : 'Hidden'})
                        </span>
                        <span className="font-mono">{r.timeMs}ms</span>
                      </div>
                      {!r.passed && (
                        <div className="mt-1.5 font-mono text-[11px]">
                          <div>Expected: {r.expectedOutput}</div>
                          <div>Actual: {r.actualOutput}</div>
                          {r.errorMessage && <div className="text-rose-700">Error: {r.errorMessage}</div>}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
