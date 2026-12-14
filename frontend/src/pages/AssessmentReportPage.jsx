import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft, CheckCircle2, XCircle, Clock } from 'lucide-react';
import { api } from '../services/api';
import { VerdictBadge } from '../components/common/VerdictBadge';

export function AssessmentReportPage() {
  const { id } = useParams();
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    api.assessments
      .get(id)
      .then(setReport)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="h-64 animate-pulse rounded-2xl bg-white/70" />;
  if (error) return <div className="rounded-xl border border-rose-300 bg-rose-50 p-4 text-sm text-rose-700">{error}</div>;
  if (!report) return null;

  return (
    <div className="space-y-6">
      <Link to="/dashboard" className="inline-flex items-center gap-2 text-sm font-semibold text-[#724424] hover:underline">
        <ArrowLeft className="h-4 w-4" />
        Back to Dashboard
      </Link>

      <div className="mocha-card rounded-2xl p-6">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-extrabold text-[#2A180D]">{report.employeeName}</h1>
              <VerdictBadge verdict={report.verdict} />
            </div>
            <p className="mt-1 text-sm text-slate-600">
              {report.roleTitle} · {report.employeeEmail} · Access Code:{' '}
              <span className="font-mono font-bold text-[#5A341B]">{report.accessCode}</span>
            </p>
          </div>
          <div className="rounded-2xl border border-[#E8D5C4] bg-[#FCF8F4] px-5 py-3 text-center">
            <div className="text-xs font-bold uppercase text-[#8A5732]">Overall Score</div>
            <div className="font-mono text-2xl font-extrabold text-[#2A180D]">{report.overallScore}%</div>
          </div>
        </div>
      </div>

      <div className="space-y-4">
        {report.tasks.map((task) => (
          <div key={task.id} className="mocha-card rounded-2xl p-6">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#F5EAE0] pb-4">
              <div>
                <div className="flex items-center gap-2">
                  <span className="rounded-lg bg-[#F5EAE0] px-2.5 py-0.5 text-xs font-bold text-[#5A341B]">
                    {task.language}
                  </span>
                  <span className="text-sm font-bold text-[#2A180D]">{task.problemTitle}</span>
                </div>
                <p className="mt-1 text-xs text-slate-600">
                  {task.lastFeedback || 'Candidate has not submitted code for this language yet.'}
                </p>
              </div>

              <div className="flex items-center gap-3">
                <span className="font-mono text-sm font-bold text-[#3D2314]">
                  {task.passedTests}/{task.totalTests} tests ({task.bestScore}%)
                </span>
                {task.status === 'PENDING' ? (
                  <span className="inline-flex items-center gap-1 rounded-full bg-[#F5EAE0] px-3 py-1 text-xs font-semibold text-[#724424]">
                    <Clock className="h-3.5 w-3.5" /> Pending
                  </span>
                ) : task.verified ? (
                  <span className="inline-flex items-center gap-1 rounded-full bg-emerald-100 px-3 py-1 text-xs font-bold text-emerald-800">
                    <CheckCircle2 className="h-3.5 w-3.5" /> Skill Verified
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1 rounded-full bg-rose-100 px-3 py-1 text-xs font-bold text-rose-800">
                    <XCircle className="h-3.5 w-3.5" /> Not Verified
                  </span>
                )}
              </div>
            </div>

            {task.latestCode && (
              <pre className="mocha-editor mt-4 max-h-72 overflow-auto rounded-xl p-4 font-mono text-xs leading-relaxed">
                <code>{task.latestCode}</code>
              </pre>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
