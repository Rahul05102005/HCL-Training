import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { Trophy, Activity, Calendar, Shield, Users, LogIn, LogOut, PlusCircle } from 'lucide-react';
import { useSelector, useDispatch } from 'react-redux';
import { RootState, AppDispatch } from '../store';
import { logout } from '../store/authSlice';
import { setCurrentTournament } from '../store/tournamentSlice';
import { useState } from 'react';
import { Moon, Sun } from 'lucide-react';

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
        <div className="flex flex-wrap items-center gap-x-4 gap-y-2 py-3 2xl:h-20 2xl:flex-nowrap 2xl:py-0">
          {/* Brand Logo */}
          <div className="flex min-w-0 flex-1 items-center gap-3">
            <button
              type="button"
              onClick={toggleTheme}
              aria-label={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
              className="p-2 rounded-lg text-slate-400 hover:text-brand-400 hover:bg-slate-800/50 transition-colors focus:outline-none focus:ring-2 focus:ring-brand-500"
            >
              {theme === 'dark' ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}
            </button>
            <Link to="/" className="flex items-center gap-2 group">
              <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-brand-600 to-emerald-400 flex items-center justify-center shadow-lg shadow-brand-500/20 group-hover:scale-105 transition-transform">
                <Trophy className="w-5 h-5 text-white" />
              </div>
              <div>
                <span className="text-xl font-bold tracking-tight bg-gradient-to-r from-white via-slate-100 to-slate-400 bg-clip-text text-transparent">
                  Sport<span className="text-brand-400">X</span>
                </span>
                <span className="block text-[10px] uppercase tracking-wider text-slate-400 font-mono -mt-1">
                  Tournament OS
                </span>
              </div>
            </Link>

            {/* Tournament Selector Dropdown */}
            {tournaments.length > 0 && (
              <div className="hidden min-w-0 flex-1 items-center border-l border-slate-800 pl-4 md:flex xl:ml-2 xl:pl-4 2xl:max-w-80">
                <select
                  value={currentTournament?.id || ''}
                  onChange={(e) => {
                    const selected = tournaments.find((t) => t.id === Number(e.target.value));
                    if (selected) dispatch(setCurrentTournament(selected));
                  }}
                  className="w-full min-w-0 truncate bg-slate-900/90 text-sm text-slate-200 border border-slate-700 rounded-lg px-3 py-1.5 focus:outline-none focus:border-brand-500 transition-colors"
                >
                  {tournaments.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.name} ({t.sportName})
                    </option>
                  ))}
                </select>
              </div>
            )}
          </div>

          {/* Navigation Links */}
          <nav aria-label="Main navigation" className="order-3 flex w-full min-w-0 flex-wrap items-center justify-center gap-1 border-t border-slate-800/60 pt-2 2xl:order-none 2xl:w-auto 2xl:flex-1 2xl:border-0 2xl:pt-0">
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
                  <Icon className="w-4 h-4" />
                  {link.name}
                </Link>
              );
            })}
          </nav>

          {/* User Auth & Actions */}
          <div className="order-2 ml-auto flex shrink-0 items-center gap-2 sm:gap-3 2xl:order-none 2xl:ml-0">
            {isAuthenticated && (user?.role === 'ROLE_ADMIN' || user?.role === 'ROLE_ORGANIZER') && (
              <button
                onClick={onOpenCreateTournament}
                className="hidden sm:flex max-w-[9rem] items-center justify-center gap-1.5 whitespace-normal px-3 py-1.5 text-center leading-tight rounded-lg text-xs font-semibold bg-brand-500 hover:bg-brand-600 text-white shadow-md shadow-brand-500/20 transition-all active:scale-95 2xl:max-w-none 2xl:whitespace-nowrap"
              >
                <PlusCircle className="w-3.5 h-3.5" />
                New Tournament
              </button>
            )}

            {isAuthenticated ? (
              <div className="flex items-center gap-3">
                <div className="hidden sm:flex flex-col text-right">
                  <span className="text-xs font-semibold text-slate-200">{user?.fullName}</span>
                  <span className="text-[10px] font-mono text-emerald-400 uppercase tracking-wider">
                    {user?.role.replace('ROLE_', '')}
                  </span>
                </div>
                <button
                  onClick={handleLogout}
                  title="Logout"
                  className="p-2 rounded-lg text-slate-400 hover:text-red-400 hover:bg-slate-800/50 transition-colors"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <Link
                to="/login"
                className="flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 transition-all"
              >
                <LogIn className="w-3.5 h-3.5" />
                Sign In
              </Link>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};

