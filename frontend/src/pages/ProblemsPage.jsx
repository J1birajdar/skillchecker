import { useEffect, useState } from 'react';
import { Plus, Trash2, BookOpenCheck } from 'lucide-react';
import { api } from '../services/api';

export function ProblemsPage() {
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);

  const [title, setTitle] = useState('');
  const [language, setLanguage] = useState('Java');
  const [difficulty, setDifficulty] = useState('EASY');
  const [description, setDescription] = useState('');
  const [starterCode, setStarterCode] = useState('');
  const [sampleInput, setSampleInput] = useState('');
  const [sampleExpected, setSampleExpected] = useState('');
  const [hiddenInput, setHiddenInput] = useState('');
  const [hiddenExpected, setHiddenExpected] = useState('');

  const load = async () => {
    try {
      setProblems(await api.problems.list());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const testCases = [{ inputData: sampleInput, expectedOutput: sampleExpected, sample: true }];
      if (hiddenInput.trim() || hiddenExpected.trim()) {
        testCases.push({ inputData: hiddenInput, expectedOutput: hiddenExpected, sample: false });
      }
      await api.problems.create({
        title,
        language,
        difficulty,
        description,
        starterCode,
        testCases,
      });
      setShowForm(false);
      setTitle('');
      setDescription('');
      setStarterCode('');
      setSampleInput('');
      setSampleExpected('');
      setHiddenInput('');
      setHiddenExpected('');
      await load();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDelete = async (id) => {
    try {
      await api.problems.remove(id);
      setProblems((prev) => prev.filter((p) => p.id !== id));
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-extrabold text-[#2A180D]">Coding Problem Bank</h1>
          <p className="mt-1 text-sm text-slate-600">
            Problems automatically assigned to verify employee coding ability in each resume language.
          </p>
        </div>
        <button
          type="button"
          onClick={() => setShowForm((v) => !v)}
          className="inline-flex items-center gap-2 rounded-xl btn-brown px-4 py-2.5 text-sm font-bold text-white shadow-md shadow-[#D4B69C]/60"
        >
          <Plus className="h-4 w-4" />
          {showForm ? 'Close Form' : 'Add Custom Problem'}
        </button>
      </div>

      {error && (
        <div className="rounded-xl border border-rose-300 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {error}
        </div>
      )}

      {showForm && (
        <form onSubmit={handleCreate} className="mocha-card space-y-4 rounded-2xl p-6">
          <h2 className="text-base font-bold text-[#2A180D]">Create Custom Coding Problem</h2>
          <div className="grid gap-4 sm:grid-cols-3">
            <input
              type="text"
              required
              placeholder="Problem Title"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2 text-sm outline-none focus:border-[#8A5732]"
            />
            <select
              value={language}
              onChange={(e) => setLanguage(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2 text-sm outline-none focus:border-[#8A5732]"
            >
              <option value="Java">Java</option>
              <option value="Python">Python</option>
              <option value="JavaScript">JavaScript</option>
              <option value="SQL">SQL</option>
            </select>
            <select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] px-3.5 py-2 text-sm outline-none focus:border-[#8A5732]"
            >
              <option value="EASY">EASY</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HARD">HARD</option>
            </select>
          </div>

          <textarea
            required
            rows={3}
            placeholder="Problem description and stdin/stdout format..."
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 text-sm outline-none focus:border-[#8A5732]"
          />
          <textarea
            required
            rows={5}
            placeholder="Starter code template..."
            value={starterCode}
            onChange={(e) => setStarterCode(e.target.value)}
            className="w-full rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 font-mono text-xs outline-none focus:border-[#8A5732]"
          />

          <div className="grid gap-4 sm:grid-cols-2">
            <textarea
              required
              rows={2}
              placeholder="Sample stdin input"
              value={sampleInput}
              onChange={(e) => setSampleInput(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 font-mono text-xs outline-none focus:border-[#8A5732]"
            />
            <textarea
              required
              rows={2}
              placeholder="Sample expected stdout"
              value={sampleExpected}
              onChange={(e) => setSampleExpected(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 font-mono text-xs outline-none focus:border-[#8A5732]"
            />
            <textarea
              rows={2}
              placeholder="Hidden test stdin input (optional)"
              value={hiddenInput}
              onChange={(e) => setHiddenInput(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 font-mono text-xs outline-none focus:border-[#8A5732]"
            />
            <textarea
              rows={2}
              placeholder="Hidden test expected stdout (optional)"
              value={hiddenExpected}
              onChange={(e) => setHiddenExpected(e.target.value)}
              className="rounded-xl border border-[#D4B69C] bg-[#FCF8F4] p-3 font-mono text-xs outline-none focus:border-[#8A5732]"
            />
          </div>

          <div className="flex justify-end">
            <button
              type="submit"
              className="rounded-xl bg-[#724424] px-5 py-2 text-sm font-bold text-white hover:bg-[#5A341B]"
            >
              Save Problem
            </button>
          </div>
        </form>
      )}

      {loading ? (
        <div className="h-40 animate-pulse rounded-2xl bg-white/70" />
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {problems.map((p) => (
            <div key={p.id} className="mocha-card flex flex-col justify-between rounded-2xl p-5">
              <div>
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span className="rounded-lg bg-[#F5EAE0] px-2.5 py-0.5 text-xs font-bold text-[#5A341B]">
                      {p.language}
                    </span>
                    <span className="rounded-lg bg-[#FCF8F4] px-2 py-0.5 text-[11px] font-semibold text-[#724424]">
                      {p.difficulty}
                    </span>
                  </div>
                  {!p.systemDefault && (
                    <button
                      type="button"
                      onClick={() => handleDelete(p.id)}
                      className="text-rose-500 hover:text-rose-700"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  )}
                </div>
                <h3 className="mt-3 flex items-center gap-2 text-base font-bold text-[#2A180D]">
                  <BookOpenCheck className="h-4 w-4 text-[#8A5732]" />
                  {p.title}
                </h3>
                <p className="mt-2 text-xs leading-relaxed text-slate-600">{p.description}</p>
              </div>
              <div className="mt-4 border-t border-[#F5EAE0] pt-3 text-xs font-semibold text-[#724424]">
                {p.testCases.length} automated test case(s) · {p.systemDefault ? 'Built-in Challenge' : 'Custom Challenge'}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
