import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import {
  Shield,
  Trophy,
  Users,
  MapPin,
  Dumbbell,
  Zap,
  PlusCircle,
  Pencil,
  Trash2,
  Radio,
  ArrowRight,
  SlidersHorizontal,
} from 'lucide-react';
import { AppDispatch, RootState } from '../../store';
import { fetchTournaments, fetchTournamentPulse, fetchTournamentTeams, setCurrentTournament } from '../../store/tournamentSlice';
import { fetchLiveMatches, fetchTournamentMatches } from '../../store/matchSlice';
import { Match, Sport, Tournament, Venue } from '../../types';
import api from '../../api/client';
import { FixtureSchedulerCard } from './FixtureSchedulerCard';
import { EditTournamentModal } from './EditTournamentModal';

interface AdminDashboardProps {
  onOpenCreateTournament?: () => void;
  onOpenScoreModal: (match: Match) => void;
  onOpenFinalizeModal: (match: Match) => void;
}

export const AdminDashboard: React.FC<AdminDashboardProps> = ({
  onOpenCreateTournament,
  onOpenScoreModal,
  onOpenFinalizeModal,
}) => {
  const dispatch = useDispatch<AppDispatch>();
  const { user } = useSelector((state: RootState) => state.auth);
  const { tournaments, currentTournament, pulse, teams } = useSelector((state: RootState) => state.tournaments);
  const { liveMatches } = useSelector((state: RootState) => state.matches);

  const [sports, setSports] = useState<Sport[]>([]);
  const [venues, setVenues] = useState<Venue[]>([]);
  const [catalogTab, setCatalogTab] = useState<'sports' | 'venues'>('sports');
  const [editingTournament, setEditingTournament] = useState<Tournament | null>(null);
  const [busyTournamentId, setBusyTournamentId] = useState<number | null>(null);
  const [banner, setBanner] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  useEffect(() => {
    Promise.all([api.get('/sports'), api.get('/venues')])
      .then(([sportsRes, venuesRes]) => {
        setSports(sportsRes.data?.data || []);
        setVenues(venuesRes.data?.data || []);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (currentTournament) {
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
    }
  }, [currentTournament?.id, dispatch]);

  const refreshWorkspace = () => {
    dispatch(fetchTournaments());
    dispatch(fetchLiveMatches());
    if (currentTournament) {
      dispatch(fetchTournamentPulse(currentTournament.id));
      dispatch(fetchTournamentMatches(currentTournament.id));
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
    }
  };

  const handleGenerateFixtures = async (tournamentId: number) => {
    try {
      setBusyTournamentId(tournamentId);
      setBanner(null);
      await api.post(`/tournaments/${tournamentId}/fixtures/generate`);
      setBanner({ type: 'success', text: `Generated conflict-free Round-Robin fixtures for tournament #${tournamentId}.` });
      refreshWorkspace();
    } catch (err: any) {
      setBanner({ type: 'error', text: err.response?.data?.message || err.message || 'Fixture generation failed.' });
    } finally {
      setBusyTournamentId(null);
    }
  };

  const handleDeleteTournament = async (tournament: Tournament) => {
    try {
      setBusyTournamentId(tournament.id);
      setBanner(null);
      await api.delete(`/tournaments/${tournament.id}`);
      setBanner({ type: 'success', text: `Deleted empty tournament "${tournament.name}".` });
      if (currentTournament?.id === tournament.id) {
        dispatch(setCurrentTournament(null));
      }
      dispatch(fetchTournaments());
    } catch (err: any) {
      setBanner({
        type: 'error',
        text: err.response?.data?.message || err.message || 'Only empty tournaments can be deleted.',
      });
    } finally {
      setBusyTournamentId(null);
    }
  };

  const totalTeamsAcrossPlatform = tournaments.reduce((sum, t) => sum + (t.currentTeamsCount || 0), 0);
  const ongoingCount = tournaments.filter((t) => t.status === 'ONGOING').length;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {banner && (
        <div
          className={`p-4 rounded-xl text-sm flex items-center justify-between border ${
            banner.type === 'success'
              ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-300'
              : 'bg-red-500/10 border-red-500/30 text-red-300'
          }`}
        >
          <span>{banner.text}</span>
          <button onClick={() => setBanner(null)} className="font-bold ml-4 hover:text-white">
            ✕
          </button>
        </div>
      )}

      {/* Admin Governance Command Header */}
      <div className="rounded-3xl p-8 border border-indigo-500/30 bg-gradient-to-br from-slate-900 via-[#111833] to-slate-950 shadow-2xl space-y-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-mono font-bold uppercase tracking-wider bg-indigo-500/20 text-indigo-300 border border-indigo-500/40">
                <Shield className="w-3.5 h-3.5" />
                System Administrator Console
              </span>
              <span className="text-xs text-slate-400 font-mono">{user?.fullName}</span>
            </div>
            <h1 className="text-3xl font-black text-white tracking-tight">Platform Governance &amp; Master Registry</h1>
            <p className="text-xs text-slate-300 max-w-2xl">
              Full control across all tournaments, venue capacities, sport rulebooks, conflict-free fixture scheduling, and live match oversight.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            {onOpenCreateTournament && (
              <button
                onClick={onOpenCreateTournament}
                className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold bg-indigo-500 hover:bg-indigo-600 text-white shadow-lg shadow-indigo-500/25 transition-all"
              >
                <PlusCircle className="w-4 h-4" />
                Launch Tournament
              </button>
            )}
            <Link
              to="/teams"
              className="flex items-center gap-1.5 px-4 py-2.5 rounded-xl text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700"
            >
              Manage Squads <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>

        {/* Platform-wide KPI Strip */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 pt-6 border-t border-indigo-500/20">
          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold uppercase text-slate-400">
              <span>All Tournaments</span>
              <Trophy className="w-4 h-4 text-indigo-400" />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{tournaments.length}</div>
            <div className="text-[11px] text-slate-500">{ongoingCount} ongoing right now</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold uppercase text-slate-400">
              <span>Platform Teams</span>
              <Users className="w-4 h-4 text-sky-400" />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{totalTeamsAcrossPlatform}</div>
            <div className="text-[11px] text-slate-500">Enrolled across events</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold uppercase text-slate-400">
              <span>Sports &amp; Venues</span>
              <MapPin className="w-4 h-4 text-emerald-400" />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">
              {sports.length} / {venues.length}
            </div>
            <div className="text-[11px] text-slate-500">Disciplines / active grounds</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold uppercase text-slate-400">
              <span>Live Globally</span>
              <Radio className="w-4 h-4 text-red-400 animate-pulse" />
            </div>
            <div className="text-2xl font-bold text-red-400 font-mono mt-1">{liveMatches.length}</div>
            <div className="text-[11px] text-slate-500">
              {pulse ? `${pulse.completionPercentage}% active tourney done` : 'Across all arenas'}
            </div>
          </div>
        </div>
      </div>

      {/* All-Tournaments Portfolio Table */}
      <div className="rounded-2xl glass-panel border border-slate-800 overflow-hidden">
        <div className="p-6 border-b border-slate-800 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div>
            <h2 className="text-lg font-bold text-white flex items-center gap-2">
              <SlidersHorizontal className="w-5 h-5 text-indigo-400" />
              Tournament Portfolio &amp; Configuration Control
            </h2>
            <p className="text-xs text-slate-400">
              Inspect, edit metadata, generate fixtures, or remove empty tournaments across all organizers.
            </p>
          </div>
          <span className="text-xs font-mono text-slate-400">{tournaments.length} total records</span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-900/90 text-slate-400 font-mono text-[11px] uppercase border-b border-slate-800">
              <tr>
                <th className="py-3.5 px-4">Tournament</th>
                <th className="py-3.5 px-3">Sport &amp; Format</th>
                <th className="py-3.5 px-3">Organizer</th>
                <th className="py-3.5 px-3 text-center">Teams</th>
                <th className="py-3.5 px-3 text-center">Status</th>
                <th className="py-3.5 px-4 text-right">Admin Controls</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60">
              {tournaments.map((t) => {
                const isSelected = currentTournament?.id === t.id;
                const isBusy = busyTournamentId === t.id;
                return (
                  <tr key={t.id} className={isSelected ? 'bg-indigo-500/10' : 'hover:bg-slate-800/30'}>
                    <td className="py-3.5 px-4">
                      <button
                        onClick={() => dispatch(setCurrentTournament(t))}
                        className="text-left group"
                      >
                        <div className="font-bold text-white group-hover:text-indigo-300 flex items-center gap-2">
                          {t.name}
                          {isSelected && (
                            <span className="px-1.5 py-0.5 rounded text-[9px] font-mono bg-indigo-500/30 text-indigo-200">
                              ACTIVE
                            </span>
                          )}
                        </div>
                        <div className="text-[11px] text-slate-400 font-mono">
                          {t.startDate} → {t.endDate}
                        </div>
                      </button>
                    </td>
                    <td className="py-3.5 px-3">
                      <div className="text-slate-200 font-semibold">{t.sportName}</div>
                      <div className="text-[11px] text-slate-400 font-mono">{t.format}</div>
                    </td>
                    <td className="py-3.5 px-3 text-slate-300">{t.organizerName}</td>
                    <td className="py-3.5 px-3 text-center font-mono text-slate-200">
                      {t.currentTeamsCount} / {t.maxTeams}
                    </td>
                    <td className="py-3.5 px-3 text-center">
                      <span className="px-2 py-0.5 rounded-full text-[10px] font-mono font-bold bg-slate-800 text-amber-300 border border-slate-700">
                        {t.status}
                      </span>
                    </td>
                    <td className="py-3.5 px-4">
                      <div className="flex items-center justify-end gap-1.5">
                        <button
                          onClick={() => setEditingTournament(t)}
                          className="p-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700"
                          title="Edit Tournament"
                        >
                          <Pencil className="w-3.5 h-3.5" />
                        </button>
                        <button
                          onClick={() => handleGenerateFixtures(t.id)}
                          disabled={isBusy}
                          className="px-2.5 py-1.5 rounded-lg bg-brand-500/20 hover:bg-brand-500/30 text-brand-300 border border-brand-500/40 font-semibold inline-flex items-center gap-1 disabled:opacity-50"
                          title="Auto-Generate Fixtures"
                        >
                          <Zap className="w-3 h-3" />
                          Fixtures
                        </button>
                        <button
                          onClick={() => handleDeleteTournament(t)}
                          disabled={isBusy}
                          className="p-1.5 rounded-lg bg-red-500/10 hover:bg-red-500/20 text-red-400 border border-red-500/30 disabled:opacity-50"
                          title="Delete Empty Tournament"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      {/* Split Workspace: Fixture Scheduler + Master Sports/Venues Registry */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <FixtureSchedulerCard
          tournament={currentTournament}
          teams={teams}
          venues={venues}
          onFixtureCreated={refreshWorkspace}
        />

        {/* Sports & Venues Master Registry */}
        <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
              {catalogTab === 'sports' ? (
                <Dumbbell className="w-4 h-4 text-emerald-400" />
              ) : (
                <MapPin className="w-4 h-4 text-amber-400" />
              )}
              Master System Catalog
            </h3>
            <div className="flex items-center gap-1 bg-slate-900 p-1 rounded-lg border border-slate-800 text-xs">
              <button
                onClick={() => setCatalogTab('sports')}
                className={`px-3 py-1 rounded-md font-semibold ${
                  catalogTab === 'sports' ? 'bg-indigo-500 text-white' : 'text-slate-400 hover:text-white'
                }`}
              >
                Sports ({sports.length})
              </button>
              <button
                onClick={() => setCatalogTab('venues')}
                className={`px-3 py-1 rounded-md font-semibold ${
                  catalogTab === 'venues' ? 'bg-indigo-500 text-white' : 'text-slate-400 hover:text-white'
                }`}
              >
                Venues ({venues.length})
              </button>
            </div>
          </div>

          {catalogTab === 'sports' ? (
            <div className="space-y-2.5 max-h-80 overflow-y-auto pr-1">
              {sports.map((s) => (
                <div
                  key={s.id}
                  className="p-3.5 rounded-xl bg-slate-950/60 border border-slate-800 flex items-center justify-between"
                >
                  <div>
                    <div className="text-sm font-bold text-white">{s.name}</div>
                    <div className="text-[11px] text-slate-400">
                      Category: {s.category} • Match Duration: {s.matchDurationMinutes ?? 90} mins
                    </div>
                  </div>
                  <span className="px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold bg-indigo-500/15 text-indigo-300 border border-indigo-500/30">
                    Squad {s.minSquadSize}–{s.maxSquadSize}
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <div className="space-y-2.5 max-h-80 overflow-y-auto pr-1">
              {venues.map((v) => (
                <div key={v.id} className="p-3.5 rounded-xl bg-slate-950/60 border border-slate-800 space-y-1">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-bold text-white">{v.name}</span>
                    <span className="px-2 py-0.5 rounded text-[10px] font-mono font-bold bg-emerald-500/20 text-emerald-300">
                      {v.status} • {v.capacity ?? 'N/A'} seats
                    </span>
                  </div>
                  <div className="text-[11px] text-slate-400">{v.location}</div>
                  {v.facilities && <div className="text-[11px] text-slate-500">{v.facilities}</div>}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Global Live Match Oversight */}
      {liveMatches.length > 0 && (
        <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
              <Radio className="w-4 h-4 text-red-400 animate-pulse" />
              Admin Live Match Oversight
            </h3>
            <Link to="/matches" className="text-xs text-indigo-400 hover:underline">
              Open Full Match Center
            </Link>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {liveMatches.map((m) => (
              <div
                key={m.id}
                className="p-4 rounded-xl bg-slate-950/70 border border-slate-800 flex items-center justify-between gap-4"
              >
                <div>
                  <div className="text-[11px] font-mono text-red-400 font-bold">
                    LIVE {m.currentMinute ? `${m.currentMinute}'` : ''} • {m.tournamentName}
                  </div>
                  <div className="text-sm font-bold text-white mt-0.5">
                    {m.homeTeamName} ({m.homeScore}) vs ({m.awayScore}) {m.awayTeamName}
                  </div>
                  <div className="text-[11px] text-slate-400">
                    {m.venueName} • Ref: {m.refereeName}
                  </div>
                </div>
                <div className="flex flex-col gap-1.5 shrink-0">
                  <button
                    onClick={() => onOpenScoreModal(m)}
                    className="px-2.5 py-1 rounded-lg text-[11px] font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700"
                  >
                    + Event
                  </button>
                  <button
                    onClick={() => onOpenFinalizeModal(m)}
                    className="px-2.5 py-1 rounded-lg text-[11px] font-semibold bg-emerald-500 hover:bg-emerald-600 text-white"
                  >
                    Finalize
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      <EditTournamentModal
        tournament={editingTournament}
        sports={sports}
        isOpen={!!editingTournament}
        onClose={() => setEditingTournament(null)}
        onSaved={() => {
          setBanner({ type: 'success', text: 'Tournament configuration updated successfully.' });
          refreshWorkspace();
        }}
      />
    </div>
  );
};
