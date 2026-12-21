import sessionApi from "../api/client";
import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import {
  Trophy,
  Activity,
  Calendar,
  Users,
  LogIn,
  LogOut,
  PlusCircle,
  Moon,
  Sun,
  Menu,
  X,
} from 'lucide-react';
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
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [theme, setTheme] = useState<'light' | 'dark'>(() =>
    document.documentElement.dataset.theme === 'light' ? 'light' : 'dark'
  );

  useEffect(() => {
    setMobileMenuOpen(false);
  }, [location.pathname]);

  const toggleTheme = () => {
    const nextTheme = theme === 'dark' ? 'light' : 'dark';
    document.documentElement.dataset.theme = nextTheme;
    document.documentElement.classList.toggle('dark', nextTheme === 'dark');
    localStorage.setItem('sportx-theme', nextTheme);
    setTheme(nextTheme);
  };

  const handleLogout = () => {
    setMobileMenuOpen(false);
    const refreshToken = localStorage.getItem('sportx_refresh_token');
    if (refreshToken) void sessionApi.post('/auth/logout', { refreshToken }).catch(() => undefined);
    dispatch(logout());
    navigate('/login');
  };

  const canCreateTournament =
    isAuthenticated && (user?.role === 'ROLE_ADMIN' || user?.role === 'ROLE_ORGANIZER');

  const navLinks = [
    { name: 'Dashboard', path: '/', icon: Activity },
    { name: 'Matches', path: '/matches', icon: Calendar },
    { name: 'Standings', path: '/standings', icon: Trophy },
    { name: 'Teams & Squads', path: '/teams', icon: Users },
  ];

  const renderTournamentSelector = (className: string) => (
    <select
      aria-label="Select active tournament"
      value={currentTournament?.id || ''}
      disabled={tournaments.length === 0}
      onChange={(e) => {
        const selected = tournaments.find((t) => t.id === Number(e.target.value));
        if (selected) dispatch(setCurrentTournament(selected));
      }}
      className={className}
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
  );

  return (
    <header className="sticky top-0 z-50 glass-panel border-b border-slate-800 bg-[#0a0f1d]/90">
      <div className="max-w-[1440px] mx-auto px-4 sm:px-6">
        <div className="flex h-16 lg:h-20 items-center justify-between gap-3 xl:gap-4">
          {/* Left section: Theme toggle + SportX logo and branding */}
          <div className="flex items-center gap-2.5 shrink-0">
            <button
              type="button"
              onClick={toggleTheme}
              aria-label={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              className="inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-400 hover:text-brand-400 hover:bg-slate-800/50 transition-colors focus:outline-none focus:ring-2 focus:ring-brand-500 shrink-0"
            >
              {theme === 'dark' ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>

            <Link to="/" className="flex items-center gap-2.5 group shrink-0">
              <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-brand-600 to-emerald-400 flex items-center justify-center shadow-lg shadow-brand-500/20 group-hover:scale-105 transition-transform shrink-0">
                <Trophy className="w-5 h-5 text-white" />
              </div>
              <div className="leading-tight">
                <span className="text-xl font-bold tracking-tight bg-gradient-to-r from-white via-slate-100 to-slate-400 bg-clip-text text-transparent whitespace-nowrap">
                  Sport<span className="text-brand-400">X</span>
                </span>
                <span className="block text-[10px] uppercase tracking-wider text-slate-400 font-mono -mt-0.5 whitespace-nowrap">
                  Tournament OS
                </span>
              </div>
            </Link>
          </div>

          {/* Middle section: Tournament selector + Navigation links */}
          <div className="hidden md:flex flex-1 min-w-0 items-center justify-center gap-3 2xl:gap-4 px-2">
            <div className="min-w-0 w-full max-w-[260px] xl:w-48 2xl:w-60 xl:flex-none">
              {renderTournamentSelector(
                'w-full h-9 truncate bg-slate-900/90 text-sm text-slate-200 border border-slate-700 rounded-xl px-3 focus:outline-none focus:border-brand-500 transition-colors'
              )}
            </div>

            <div className="hidden xl:block h-6 w-px bg-slate-800 shrink-0" aria-hidden="true" />

            <nav aria-label="Main navigation" className="hidden xl:flex items-center gap-1 2xl:gap-1.5 shrink-0">
              {navLinks.map((link) => {
                const Icon = link.icon;
                const isActive = location.pathname === link.path;
                return (
                  <Link
                    key={link.path}
                    to={link.path}
                    className={`inline-flex shrink-0 items-center gap-1.5 whitespace-nowrap h-9 px-2.5 2xl:px-3 rounded-lg text-sm font-medium transition-all ${
                      isActive
                        ? 'bg-brand-500/10 text-brand-400 border border-brand-500/20 shadow-sm'
                        : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
                    }`}
                  >
                    <Icon className="w-4 h-4 shrink-0" />
                    <span>{link.name}</span>
                  </Link>
                );
              })}
            </nav>
          </div>

          {/* Right section: New Tournament + User profile + Logout + Mobile menu toggle */}
          <div className="flex items-center gap-2.5 sm:gap-3 shrink-0">
            {canCreateTournament && (
              <button
                type="button"
                onClick={onOpenCreateTournament}
                className="hidden sm:inline-flex items-center gap-1.5 whitespace-nowrap h-9 px-3.5 rounded-xl text-xs font-semibold bg-brand-500 hover:bg-brand-600 text-white shadow-md shadow-brand-500/20 transition-all active:scale-95 shrink-0"
              >
                <PlusCircle className="w-3.5 h-3.5 shrink-0" />
                <span>New Tournament</span>
              </button>
            )}

            {isAuthenticated ? (
              <div className="flex items-center gap-2.5 shrink-0">
                <div className="hidden sm:flex flex-col text-right leading-tight max-w-[120px] 2xl:max-w-[150px]">
                  <span className="text-xs font-semibold text-slate-200 truncate">{user?.fullName}</span>
                  <span className="text-[10px] font-mono text-emerald-400 uppercase tracking-wider truncate">
                    {user?.role.replace('ROLE_', '')}
                  </span>
                </div>
                <button
                  type="button"
                  onClick={handleLogout}
                  title="Logout"
                  aria-label="Logout"
                  className="inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-400 hover:text-red-400 hover:bg-slate-800/50 transition-colors shrink-0"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <Link
                to="/login"
                className="inline-flex items-center gap-2 whitespace-nowrap h-9 px-3.5 rounded-xl text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 transition-all shrink-0"
              >
                <LogIn className="w-3.5 h-3.5 shrink-0" />
                <span>Sign In</span>
              </Link>
            )}

            <button
              type="button"
              onClick={() => setMobileMenuOpen((open) => !open)}
              aria-label={mobileMenuOpen ? 'Close navigation menu' : 'Open navigation menu'}
              aria-expanded={mobileMenuOpen}
              className="xl:hidden inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-300 hover:text-white hover:bg-slate-800/50 border border-slate-700 transition-colors shrink-0"
            >
              {mobileMenuOpen ? <X className="w-4 h-4" /> : <Menu className="w-4 h-4" />}
            </button>
          </div>
        </div>
      </div>

      {/* Responsive dropdown navigation menu for widths below 1280px */}
      {mobileMenuOpen && (
        <div className="xl:hidden border-t border-slate-800 bg-slate-900 px-4 py-4 space-y-3 shadow-lg">
          {isAuthenticated && (
            <div className="sm:hidden flex items-center justify-between pb-2 border-b border-slate-800">
              <div className="min-w-0">
                <div className="text-xs font-semibold text-slate-200 truncate">{user?.fullName}</div>
                <div className="text-[10px] font-mono text-emerald-400 uppercase tracking-wider">
                  {user?.role.replace('ROLE_', '')}
                </div>
              </div>
              {canCreateTournament && (
                <button
                  type="button"
                  onClick={() => {
                    setMobileMenuOpen(false);
                    onOpenCreateTournament?.();
                  }}
                  className="inline-flex items-center gap-1.5 whitespace-nowrap h-9 px-3 rounded-xl text-xs font-semibold bg-brand-500 hover:bg-brand-600 text-white shadow-sm shrink-0"
                >
                  <PlusCircle className="w-3.5 h-3.5 shrink-0" />
                  <span>New Tournament</span>
                </button>
              )}
            </div>
          )}

          <div className="md:hidden">
            <label className="block text-[10px] font-mono uppercase tracking-wider text-slate-400 mb-1">
              Active Tournament
            </label>
            {renderTournamentSelector(
              'w-full h-10 bg-slate-900/90 text-sm text-slate-200 border border-slate-700 rounded-xl px-3 focus:outline-none focus:border-brand-500'
            )}
          </div>

          <nav aria-label="Responsive navigation" className="grid grid-cols-1 sm:grid-cols-2 gap-1.5">
            {navLinks.map((link) => {
              const Icon = link.icon;
              const isActive = location.pathname === link.path;
              return (
                <Link
                  key={link.path}
                  to={link.path}
                  onClick={() => setMobileMenuOpen(false)}
                  className={`flex items-center gap-2.5 px-3 py-2.5 rounded-xl text-sm font-medium transition-all ${
                    isActive
                      ? 'bg-brand-500/10 text-brand-400 border border-brand-500/20'
                      : 'text-slate-300 hover:text-white hover:bg-slate-800/60'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span>{link.name}</span>
                </Link>
              );
            })}
          </nav>
        </div>
      )}
    </header>
  );
};
