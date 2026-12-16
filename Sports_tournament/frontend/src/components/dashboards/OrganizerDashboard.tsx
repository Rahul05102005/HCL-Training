import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import {
  ClipboardCheck,
  Users,
  Zap,
  Calendar,
  Bell,
  CheckCircle2,
  AlertTriangle,
  PlusCircle,
  Trophy,
  ArrowRight,
  ShieldCheck,
  Pencil,
} from 'lucide-react';
import { AppDispatch, RootState } from '../../store';
import { fetchTournaments, fetchTournamentPulse, fetchTournamentTeams, setCurrentTournament } from '../../store/tournamentSlice';
import { fetchTournamentMatches, fetchLiveMatches } from '../../store/matchSlice';
import { Sport, Venue } from '../../types';
import api from '../../api/client';
import { FixtureSchedulerCard } from './FixtureSchedulerCard';
import { EditTournamentModal } from './EditTournamentModal';

interface OrganizerDashboardProps {
  onOpenCreateTournament?: () => void;
}

export const OrganizerDashboard: React.FC<OrganizerDashboardProps> = ({ onOpenCreateTournament }) => {
  const dispatch = useDispatch<AppDispatch>();
  const { user } = useSelector((state: RootState) => state.auth);
  const { tournaments, currentTournament, pulse, teams } = useSelector((state: RootState) => state.tournaments);
  const { matches } = useSelector((state: RootState) => state.matches);

  const [venues, setVenues] = useState<Venue[]>([]);
  const [sports, setSports] = useState<Sport[]>([]);
  const [isEditOpen, setIsEditOpen] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [statusMessage, setStatusMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const [showRegisterTeam, setShowRegisterTeam] = useState(false);
  const [teamName, setTeamName] = useState('');
  const [shortName, setShortName] = useState('');
  const [collegeName, setCollegeName] = useState('');
  const [submittingTeam, setSubmittingTeam] = useState(false);

  useEffect(() => {
    Promise.all([api.get('/venues'), api.get('/sports')])
      .then(([venuesRes, sportsRes]) => {
        setVenues(venuesRes.data?.data || []);
        setSports(sportsRes.data?.data || []);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (currentTournament) {
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
    }
  }, [currentTournament?.id, dispatch]);

  const myTournaments = tournaments.filter((t) => t.organizerId === user?.id);
  const isOwnerOfCurrent = !!currentTournament && currentTournament.organizerId === user?.id;

  const refreshData = () => {
    dispatch(fetchTournaments());
    dispatch(fetchLiveMatches());
    if (currentTournament) {
      dispatch(fetchTournamentPulse(currentTournament.id));
      dispatch(fetchTournamentMatches(currentTournament.id));
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
    }
  };

  const handleGenerateFixtures = async () => {
    if (!currentTournament) return;
    try {
      setGenerating(true);
      setStatusMessage(null);
      await api.post(`/tournaments/${currentTournament.id}/fixtures/generate`);
      setStatusMessage({
        type: 'success',
        text: 'Round-Robin fixtures generated with venue and rest-period clash buffers.',
      });
      refreshData();
    } catch (err: any) {
      setStatusMessage({
        type: 'error',
        text: err.response?.data?.message || err.message || 'Failed to generate fixtures.',
      });
    } finally {
      setGenerating(false);
    }
  };

  const handleQuickRegisterTeam = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentTournament) return;
    try {
      setSubmittingTeam(true);
      setStatusMessage(null);
      await api.post('/teams', {
        name: teamName.trim(),
        shortName: shortName.trim().toUpperCase(),
        collegeName: collegeName.trim(),
        tournamentId: currentTournament.id,
      });
      setTeamName('');
      setShortName('');
      setCollegeName('');
      setShowRegisterTeam(false);
      setStatusMessage({ type: 'success', text: 'College team enrolled into tournament.' });
      refreshData();
    } catch (err: any) {
      setStatusMessage({
        type: 'error',
        text: err.response?.data?.message || err.message || 'Failed to register team.',
      });
    } finally {
      setSubmittingTeam(false);
    }
  };

  const validSquadCount = teams.filter((t) => t.squadValid).length;
  const minTeamsMet = !!currentTournament && teams.length >= currentTournament.minTeams;
  const fixturesReady = (pulse?.totalFixtures ?? 0) > 0;
  const allSquadsValid = teams.length > 0 && validSquadCount === teams.length;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {statusMessage && (
        <div
          className={`p-4 rounded-xl text-sm flex items-center justify-between border ${
            statusMessage.type === 'success'
              ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-300'
              : 'bg-red-500/10 border-red-500/30 text-red-300'
          }`}
        >
          <span>{statusMessage.text}</span>
          <button onClick={() => setStatusMessage(null)} className="font-bold ml-4 hover:text-white">
            ✕
          </button>
        </div>
      )}

      {/* Organizer Studio Hero */}
      <div className="rounded-3xl p-8 border border-sky-500/30 bg-gradient-to-br from-slate-900 via-[#0c2038] to-slate-950 shadow-2xl space-y-6">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-mono font-bold uppercase tracking-wider bg-sky-500/20 text-sky-300 border border-sky-500/40">
                <ClipboardCheck className="w-3.5 h-3.5" />
                Organizer Operations Studio
              </span>
              <span className="text-xs text-slate-400">
                Managing {myTournaments.length} {myTournaments.length === 1 ? 'tournament' : 'tournaments'}
              </span>
            </div>
            <h1 className="text-3xl font-black text-white tracking-tight">
              {currentTournament?.name || 'Select a Tournament'}
            </h1>
            <p className="text-xs text-slate-300 max-w-2xl">
              Track squad eligibility, enroll college teams, generate clash-free fixtures, and schedule custom matchdays.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            {onOpenCreateTournament && (
              <button
                onClick={onOpenCreateTournament}
                className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold bg-slate-800 hover:bg-slate-700 text-white border border-slate-700"
              >
                <PlusCircle className="w-4 h-4 text-sky-400" />
                Create Tournament
              </button>
            )}
            {isOwnerOfCurrent && (
              <>
                <button
                  onClick={() => setIsEditOpen(true)}
                  className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold bg-slate-800 hover:bg-slate-700 text-white border border-slate-700"
                >
                  <Pencil className="w-4 h-4 text-sky-400" />
                  Edit Tournament
                </button>
                <button
                  onClick={handleGenerateFixtures}
                  disabled={generating}
                  className="flex items-center gap-2 px-5 py-2.5 rounded-xl text-xs font-bold bg-gradient-to-r from-sky-500 to-brand-500 hover:from-sky-600 hover:to-brand-600 text-white shadow-lg shadow-sky-500/25 disabled:opacity-50"
                >
                  <Zap className="w-4 h-4" />
                  {generating ? 'Generating...' : 'Auto-Generate Fixtures'}
                </button>
              </>
            )}
          </div>
        </div>

        {/* My Managed Tournaments Switcher */}
        {myTournaments.length > 0 && (
          <div className="flex flex-wrap items-center gap-2 pt-4 border-t border-sky-500/20">
            <span className="text-[11px] font-mono uppercase text-slate-400 mr-1">My Tournaments:</span>
            {myTournaments.map((t) => (
              <button
                key={t.id}
                onClick={() => dispatch(setCurrentTournament(t))}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-all border ${
                  currentTournament?.id === t.id
                    ? 'bg-sky-500/25 border-sky-400 text-white'
                    : 'bg-slate-900/70 border-slate-800 text-slate-400 hover:text-white'
                }`}
              >
                {t.name}
              </button>
            ))}
          </div>
        )}

        {/* 4-Step Launch Readiness Pipeline */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 pt-4 border-t border-sky-500/20">
          <div className="p-4 rounded-2xl bg-slate-950/60 border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold text-slate-400">
              <span>1. Team Enrollment</span>
              {minTeamsMet ? (
                <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              ) : (
                <AlertTriangle className="w-4 h-4 text-amber-400" />
              )}
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">
              {teams.length} / {currentTournament?.maxTeams ?? 0}
            </div>
            <div className="text-[11px] text-slate-500">Min required: {currentTournament?.minTeams ?? 4}</div>
          </div>

          <div className="p-4 rounded-2xl bg-slate-950/60 border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold text-slate-400">
              <span>2. Squad Eligibility</span>
              {allSquadsValid ? (
                <ShieldCheck className="w-4 h-4 text-emerald-400" />
              ) : (
                <AlertTriangle className="w-4 h-4 text-amber-400" />
              )}
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">
              {validSquadCount} / {teams.length}
            </div>
            <div className="text-[11px] text-slate-500">Teams meeting min squad size</div>
          </div>

          <div className="p-4 rounded-2xl bg-slate-950/60 border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold text-slate-400">
              <span>3. Fixtures Scheduled</span>
              <Calendar className={`w-4 h-4 ${fixturesReady ? 'text-emerald-400' : 'text-slate-500'}`} />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{pulse?.totalFixtures ?? 0}</div>
            <div className="text-[11px] text-slate-500">{matches.filter((m) => m.matchStatus === 'SCHEDULED').length} upcoming</div>
          </div>

          <div className="p-4 rounded-2xl bg-slate-950/60 border border-slate-800">
            <div className="flex items-center justify-between text-xs font-semibold text-slate-400">
              <span>4. Event Progress</span>
              <Trophy className="w-4 h-4 text-sky-400" />
            </div>
            <div className="text-2xl font-bold text-sky-400 font-mono mt-1">{pulse?.completionPercentage ?? 0}%</div>
            <div className="text-[11px] text-slate-500">
              {pulse?.completedMatches ?? 0} completed • {pulse?.liveMatchesCount ?? 0} live
            </div>
          </div>
        </div>
      </div>

      {/* Main Organizer Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left 2 Columns: Squad Readiness Audit + Custom Match Scheduler */}
        <div className="lg:col-span-2 space-y-6">
          {/* Enrolled Teams & Squad Audit */}
          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="text-lg font-bold text-white flex items-center gap-2">
                  <Users className="w-5 h-5 text-sky-400" />
                  Squad Eligibility Audit
                </h2>
                <p className="text-xs text-slate-400">Verify enrolled college rosters before matchday kickoff.</p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setShowRegisterTeam((v) => !v)}
                  className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-sky-500/20 text-sky-300 border border-sky-500/40 hover:bg-sky-500/30"
                >
                  {showRegisterTeam ? 'Close Form' : '+ Enroll Team'}
                </button>
                <Link
                  to="/teams"
                  className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 inline-flex items-center gap-1"
                >
                  Edit Rosters <ArrowRight className="w-3 h-3" />
                </Link>
              </div>
            </div>

            {showRegisterTeam && (
              <form
                onSubmit={handleQuickRegisterTeam}
                className="p-4 rounded-xl bg-slate-950/70 border border-sky-500/30 grid grid-cols-1 sm:grid-cols-3 gap-3"
              >
                <input
                  type="text"
                  placeholder="Team Name (e.g. GCT Titans)"
                  value={teamName}
                  onChange={(e) => setTeamName(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                />
                <input
                  type="text"
                  placeholder="Code (e.g. GCT)"
                  maxLength={5}
                  value={shortName}
                  onChange={(e) => setShortName(e.target.value)}
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white uppercase"
                />
                <div className="flex gap-2">
                  <input
                    type="text"
                    placeholder="College Name"
                    value={collegeName}
                    onChange={(e) => setCollegeName(e.target.value)}
                    required
                    className="flex-1 bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                  />
                  <button
                    type="submit"
                    disabled={submittingTeam}
                    className="px-3 py-2 rounded-lg text-xs font-bold bg-sky-500 hover:bg-sky-600 text-white disabled:opacity-50"
                  >
                    {submittingTeam ? '...' : 'Add'}
                  </button>
                </div>
              </form>
            )}

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {teams.map((t) => (
                <div
                  key={t.id}
                  className="p-4 rounded-xl bg-slate-950/60 border border-slate-800 flex items-center justify-between"
                >
                  <div>
                    <div className="text-sm font-bold text-white">
                      {t.name} <span className="text-xs font-mono text-sky-400">({t.shortName})</span>
                    </div>
                    <div className="text-[11px] text-slate-400">{t.collegeName}</div>
                    <div className="text-[11px] text-slate-500 mt-0.5">
                      Manager: {t.managerName || 'Faculty In-Charge'}
                    </div>
                  </div>
                  <div className="text-right shrink-0">
                    <span
                      className={`inline-block px-2 py-0.5 rounded text-[10px] font-mono font-bold ${
                        t.squadValid
                          ? 'bg-emerald-500/20 text-emerald-300'
                          : 'bg-amber-500/20 text-amber-300'
                      }`}
                    >
                      {t.squadValid ? 'READY' : 'NEEDS PLAYERS'}
                    </span>
                    <div className="text-[11px] font-mono text-slate-400 mt-1">{t.playerCount} players</div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <FixtureSchedulerCard
            tournament={currentTournament}
            teams={teams}
            venues={venues}
            onFixtureCreated={refreshData}
          />
        </div>

        {/* Right Column: Upcoming Matchday Queue & Tournament Alerts */}
        <div className="space-y-6">
          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
                <Calendar className="w-4 h-4 text-sky-400" />
                Upcoming Matchdays
              </h3>
              <Link to="/matches" className="text-xs text-sky-400 hover:underline">
                View All
              </Link>
            </div>
            <div className="space-y-2.5">
              {matches
                .filter((m) => m.matchStatus === 'SCHEDULED')
                .slice(0, 5)
                .map((m) => (
                  <div key={m.id} className="p-3 rounded-xl bg-slate-950/60 border border-slate-800 text-xs">
                    <div className="font-bold text-white">
                      {m.homeTeamName} vs {m.awayTeamName}
                    </div>
                    <div className="text-[11px] text-slate-400 mt-0.5">
                      {new Date(m.scheduledTime).toLocaleString([], {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit',
                      })}{' '}
                      • {m.venueName}
                    </div>
                  </div>
                ))}
              {matches.filter((m) => m.matchStatus === 'SCHEDULED').length === 0 && (
                <p className="text-xs text-slate-500">No upcoming fixtures scheduled yet.</p>
              )}
            </div>
          </div>

          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-3">
            <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
              <Bell className="w-4 h-4 text-amber-400" />
              Operational Alerts
            </h3>
            {pulse?.recentAnnouncements && pulse.recentAnnouncements.length > 0 ? (
              pulse.recentAnnouncements.map((ann, idx) => (
                <div key={idx} className="p-3 rounded-xl bg-slate-950/70 border border-slate-800 text-xs text-slate-300">
                  {ann}
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-400">No active alerts for this tournament.</p>
            )}
          </div>
        </div>
      </div>

      <EditTournamentModal
        tournament={currentTournament}
        sports={sports}
        isOpen={isEditOpen}
        onClose={() => setIsEditOpen(false)}
        onSaved={() => {
          setStatusMessage({ type: 'success', text: 'Tournament details updated successfully.' });
          refreshData();
        }}
      />
    </div>
  );
};
