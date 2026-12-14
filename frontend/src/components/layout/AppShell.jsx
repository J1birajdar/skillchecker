import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Award, LayoutDashboard, Users, BookOpenCheck, LogOut, Menu, X } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

const LINKS = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/employees', label: 'Employees & Tests', icon: Users },
  { to: '/problems', label: 'Problem Bank', icon: BookOpenCheck },
];

export function AppShell({ children }) {
  const { recruiter, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const navContent = (
    <div className="flex h-full flex-col justify-between bg-white/95 p-4">
      <div>
        <Link to="/dashboard" className="flex items-center gap-3 px-2 py-2.5">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl btn-brown text-white shadow-md shadow-[#D4B69C]/60">
            <Award className="h-5 w-5" />
          </div>
          <div>
            <span className="block text-base font-extrabold tracking-tight text-[#2A180D]">SkillChecker</span>
            <span className="block text-[11px] font-medium text-[#8A5732]">Resume Skill Verifier</span>
          </div>
        </Link>

        <nav className="mt-6 space-y-1.5">
          {LINKS.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              onClick={() => setOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-semibold transition ${
                  isActive
                    ? 'bg-[#F5EAE0] text-[#3D2314] ring-1 ring-[#D4B69C]'
                    : 'text-slate-600 hover:bg-[#FCF8F4] hover:text-[#3D2314]'
                }`
              }
            >
              <Icon className="h-4 w-4 text-[#8A5732]" />
              {label}
            </NavLink>
          ))}
        </nav>
      </div>

      <div className="space-y-3 border-t border-[#F5EAE0] pt-4">
        <Link
          to="/"
          className="block rounded-xl border border-[#E8D5C4] bg-[#FCF8F4]/70 px-3 py-2 text-center text-xs font-semibold text-[#724424] hover:bg-[#F5EAE0]"
        >
          Open Employee Portal
        </Link>

        <div className="flex items-center justify-between rounded-xl border border-[#E8D5C4] bg-[#FCF8F4] px-3 py-2.5">
          <div className="min-w-0">
            <p className="truncate text-xs font-bold text-[#2A180D]">{recruiter?.fullName}</p>
            <p className="truncate text-[11px] text-[#8A5732]">{recruiter?.companyName}</p>
          </div>
          <button
            type="button"
            onClick={handleLogout}
            title="Sign out"
            className="rounded-lg p-1.5 text-[#FCF8F4]0 hover:bg-rose-50 hover:text-rose-600"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="flex min-h-screen">
      <aside className="hidden w-64 shrink-0 border-r border-[#E8D5C4]/80 lg:block">
        <div className="sticky top-0 h-screen">{navContent}</div>
      </aside>

      {open && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-[#2A180D]/30 backdrop-blur-sm" onClick={() => setOpen(false)} />
          <div className="relative z-10 w-64 border-r border-[#E8D5C4]">
            <button
              type="button"
              onClick={() => setOpen(false)}
              className="absolute right-3 top-4 rounded-lg p-1 text-[#8A5732]"
            >
              <X className="h-5 w-5" />
            </button>
            {navContent}
          </div>
        </div>
      )}

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex items-center justify-between border-b border-[#E8D5C4] bg-white/85 px-4 py-3 backdrop-blur-md lg:hidden">
          <button type="button" onClick={() => setOpen(true)} className="rounded-lg border border-[#E8D5C4] p-2 text-[#724424]">
            <Menu className="h-5 w-5" />
          </button>
          <span className="font-extrabold text-[#2A180D]">SkillChecker</span>
          <div className="w-9" />
        </header>

        <main className="mx-auto w-full max-w-7xl flex-1 p-4 sm:p-6 lg:p-8">{children}</main>
      </div>
    </div>
  );
}
