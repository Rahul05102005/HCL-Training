import React, { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { Trophy, Activity, Calendar, Users, LogIn, LogOut, PlusCircle, Moon, Sun } from 'lucide-react';
import { useSelector, useDispatch } from 'react-redux';
import { RootState, AppDispatch } from '../store';
import { logout } from '../store/authSlice';
import { setCurrentTournament } from '../store/tournamentSlice';

interface NavbarProps {
  onOpenCreateTournament?: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({ onOpenCreateTournament }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const dispatch = useDispatch<AppDispatch>();
  const { user, isAuthenticated } = useSelector((state: RootState) => state.auth);
  const { tournaments, currentTournament } = useSelector((state: RootState) => state.tournaments);
  const [theme, setTheme] = useState<'light' | 'dark'>(() =>
    document.documentElement.dataset.theme === 'light' ? 'light' : 'dark'
  );

  const toggleTheme = () => {
    const nextTheme = theme === 'dark' ? 'light' : 'dark';
    document.documentElement.dataset.theme = nextTheme;
    document.documentElement.classList.toggle('dark', nextTheme === 'dark');
    localStorage.setItem('sportx-theme', nextTheme);
    setTheme(nextTheme);
  };

  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  const navLinks = [
    { name: 'Dashboard', path: '/', icon: Activity },
    { name: 'Matches', path: '/matches', icon: Calendar },
    { name: 'Standings', path: '/standings', icon: Trophy },
    { name: 'Teams & Squads', path: '/teams', icon: Users },
  ];

  return (
    <header className="sticky top-0 z-50 glass-panel border-b border-slate-800 bg-[#0a0f1d]/90">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex flex-wrap items-center justify-between gap-x-4 gap-y-2 py-3 lg:h-20 lg:flex-nowrap lg:py-0">
          {/* Brand Logo + Theme Toggle + Tournament Selector */}
          <div className="flex min-w-0 items-center gap-3 shrink-0">
            <button
              type="button"
              onClick={toggleTheme}
              aria-label={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              className="p-2 rounded-lg text-slate-400 hover:text-brand-400 hover:bg-slate-800/50 transition-colors focus:outline-none focus:ring-2 focus:ring-brand-500 shrink-0"
            >
              {theme === 'dark' ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>

            <Link to="/" className="flex items-center gap-2.5 group shrink-0">
              <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-brand-600 to-emerald-400 flex items-center justify-center shadow-lg shadow-brand-500/20 group-hover:scale-105 transition-transform shrink-0">
                <Trophy className="w-5 h-5 text-white" />
              </div>
              <div className="leading-tight">
                <span className="text-xl font-bold tracking-tight bg-gradient-to-r from-white via-slate-100 to-slate-400 bg-clip-text text-transparent">
                  Sport<span className="text-brand-400">X</span>
                </span>
                <span className="block text-[10px] uppercase tracking-wider text-slate-400 font-mono -mt-0.5">
                  Tournament OS
                </span>
              </div>
            </Link>

            {/* Tournament Selector Dropdown — visible on every tab */}
            <div className="hidden md:flex items-center border-l border-slate-800 pl-3 lg:pl-4">
              <select
                aria-label="Select active tournament"
                value={currentTournament?.id || ''}
                disabled={tournaments.length === 0}
                onChange={(e) => {
                  const selected = tournaments.find((t) => t.id === Number(e.target.value));
                  if (selected) dispatch(setCurrentTournament(selected));
                }}
                className="w-44 lg:w-48 xl:w-64 truncate bg-slate-900/90 text-sm text-slate-200 border border-slate-700 rounded-xl px-3 py-2 focus:outline-none focus:border-brand-500 transition-colors"
              >
                {tournaments.length > 0 ? (
                  tournaments.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.name} ({t.sportName})
                    </option>
                  ))
                ) : (
                  <option value="">Loading tournaments...</option>
                )}
              </select>
            </div>
          </div>

          {/* Navigation Links */}
          <nav
            aria-label="Main navigation"
            className="order-3 flex w-full min-w-0 flex-wrap items-center justify-center gap-1 border-t border-slate-800/60 pt-2 lg:order-none lg:w-auto lg:flex-1 lg:flex-nowrap lg:border-0 lg:pt-0"
          >
            {navLinks.map((link) => {
              const Icon = link.icon;
              const isActive = location.pathname === link.path;
              return (
                <Link
                  key={link.path}
                  to={link.path}
                  className={`flex shrink-0 items-center gap-2 whitespace-nowrap px-3 py-2 rounded-lg text-sm font-medium transition-all ${
                    isActive
                      ? 'bg-brand-500/10 text-brand-400 border border-brand-500/20 shadow-sm'
                      : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  {link.name}
                </Link>
              );
            })}
          </nav>

          {/* User Auth & Actions */}
          <div className="order-2 ml-auto flex shrink-0 items-center gap-2 sm:gap-3 lg:order-none lg:ml-0">
            {isAuthenticated && (user?.role === 'ROLE_ADMIN' || user?.role === 'ROLE_ORGANIZER') && (
              <button
                type="button"
                onClick={onOpenCreateTournament}
                className="hidden sm:inline-flex items-center gap-1.5 whitespace-nowrap px-3 py-2 rounded-xl text-xs font-semibold bg-brand-500 hover:bg-brand-600 text-white shadow-md shadow-brand-500/20 transition-all active:scale-95 shrink-0"
              >
                <PlusCircle className="w-3.5 h-3.5 shrink-0" />
                New Tournament
              </button>
            )}

            {isAuthenticated ? (
              <div className="flex items-center gap-2.5 shrink-0">
                <div className="hidden xl:flex flex-col text-right leading-tight max-w-[9rem] truncate">
                  <span className="text-xs font-semibold text-slate-200 truncate">{user?.fullName}</span>
                  <span className="text-[10px] font-mono text-emerald-400 uppercase tracking-wider">
                    {user?.role.replace('ROLE_', '')}
                  </span>
                </div>
                <button
                  type="button"
                  onClick={handleLogout}
                  title="Logout"
                  aria-label="Logout"
                  className="p-2 rounded-lg text-slate-400 hover:text-red-400 hover:bg-slate-800/50 transition-colors shrink-0"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <Link
                to="/login"
                className="flex items-center gap-2 whitespace-nowrap px-3.5 py-2 rounded-xl text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 transition-all shrink-0"
              >
                <LogIn className="w-3.5 h-3.5 shrink-0" />
                Sign In
              </Link>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};
