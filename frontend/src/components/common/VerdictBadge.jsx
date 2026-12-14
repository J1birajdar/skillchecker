const VERDICT_STYLES = {
  VERIFIED: 'bg-emerald-100 text-emerald-800 border-emerald-300',
  PARTIAL: 'bg-amber-100 text-amber-800 border-amber-300',
  FAILED: 'bg-rose-100 text-rose-800 border-rose-300',
  PENDING: 'bg-[#F5EAE0] text-[#5A341B] border-[#D4B69C]',
};

export function VerdictBadge({ verdict }) {
  const style = VERDICT_STYLES[verdict] || VERDICT_STYLES.PENDING;
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${style}`}>
      {verdict}
    </span>
  );
}
