import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import {
  Flag,
  Radio,
  Clock,
  CheckCircle2,
  Plus,
  FileText,
  ChevronDown,
  ChevronUp,
  Award,
  Play,
} from 'lucide-react';
import { AppDispatch, RootState } from '../../store';
import { addScoreEvent, fetchLiveMatches, fetchTournamentMatches } from '../../store/matchSlice';
import { fetchTournamentPulse } from '../../store/tournamentSlice';
import { Match, ScoreEvent } from '../../types';
import api from '../../api/client';

interface RefereeDashboardProps {
  onOpenScoreModal: (match: Match) => void;
  onOpenFinalizeModal: (match: Match) => void;
}

export const RefereeDashboard: React.FC<RefereeDashboardProps> = ({
  onOpenScoreModal,
  onOpenFinalizeModal,
}) => {
  const dispatch = useDispatch<AppDispatch>();
  const { user } = useSelector((state: RootState) => state.auth);
  const { currentTournament } = useSelector((state: RootState) => state.tournaments);
  const { matches, liveMatches } = useSelector((state: RootState) => state.matches);

  const [onlyMyAssignments, setOnlyMyAssignments] = useState(true);
  const [expandedMatchId, setExpandedMatchId] = useState<number | null>(null);
  const [matchEvents, setMatchEvents] = useState<Record<number, ScoreEvent[]>>({});
  const [quickBusyId, setQuickBusyId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);

  const isAssignedToMe = (match: Match) => {
    if (!user?.fullName || !match.refereeName) return false;
    return match.refereeName.toLowerCase().includes(user.fullName.toLowerCase());
  };

  const assignedMatches = matches.filter(isAssignedToMe);
  const effectiveMatches =
    onlyMyAssignments && assignedMatches.length > 0 ? assignedMatches : matches;

  const activeLive = (onlyMyAssignments && liveMatches.some(isAssignedToMe)
    ? liveMatches.filter(isAssignedToMe)
    : liveMatches);

  const scheduledQueue = effectiveMatches.filter((m) => m.matchStatus === 'SCHEDULED');
  const completedReports = effectiveMatches.filter((m) => m.matchStatus === 'COMPLETED');

  const refreshAll = () => {
    dispatch(fetchLiveMatches());
    if (currentTournament) {
      dispatch(fetchTournamentMatches(currentTournament.id));
      dispatch(fetchTournamentPulse(currentTournament.id));
    }
  };

  const loadTimeline = async (matchId: number) => {
    try {
      const res = await api.get(`/matches/${matchId}/score-events`, {
        params: { page: 0, size: 20, sort: 'minuteOccurred', direction: 'asc' },
      });
      setMatchEvents((prev) => ({ ...prev, [matchId]: res.data?.data || [] }));
    } catch {
      setMatchEvents((prev) => ({ ...prev, [matchId]: [] }));
    }
  };

  const toggleTimeline = (matchId: number) => {
    if (expandedMatchId === matchId) {
      setExpandedMatchId(null);
    } else {
      setExpandedMatchId(matchId);
      loadTimeline(matchId);
    }
  };

  useEffect(() => {
    if (expandedMatchId !== null) {
      loadTimeline(expandedMatchId);
    }
  }, [matches, liveMatches]);

  const handleQuickPoint = async (match: Match, teamId: number, teamLabel: string) => {
    try {
      setQuickBusyId(match.id);
      setFeedback(null);
      await dispatch(
        addScoreEvent({
          matchId: match.id,
          data: {
            teamId,
            eventType: 'GOAL',
            minuteOccurred: match.currentMinute ? Math.min(150, match.currentMinute + 1) : 1,
            extraInfo: `Quick official score logged for ${teamLabel}`,
          },
        })
      ).unwrap();
      setFeedback(`Logged +1 score event for ${teamLabel} in ${match.homeTeamName} vs ${match.awayTeamName}.`);
      refreshAll();
      if (expandedMatchId === match.id) loadTimeline(match.id);
    } catch (err: any) {
      setFeedback(typeof err === 'string' ? err : 'Failed to log score event.');
    } finally {
      setQuickBusyId(null);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {feedback && (
        <div className="p-4 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-200 text-xs flex items-center justify-between">
          <span>{feedback}</span>
          <button onClick={() => setFeedback(null)} className="font-bold ml-4 hover:text-white">
            ✕
          </button>
        </div>
      )}

      {/* Referee Match Official Header */}
      <div className="rounded-3xl p-8 border border-amber-500/30 bg-gradient-to-br from-slate-900 via-[#241a0d] to-slate-950 shadow-2xl space-y-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-mono font-bold uppercase tracking-wider bg-amber-500/20 text-amber-300 border border-amber-500/40">
                <Flag className="w-3.5 h-3.5" />
                Referee Match Official Console
              </span>
              <span className="text-xs text-slate-300 font-semibold">{user?.fullName}</span>
            </div>
            <h1 className="text-3xl font-black text-white tracking-tight">Live Pitch Control &amp; Match Reports</h1>
            <p className="text-xs text-slate-300 max-w-2xl">
              Record real-time goals, points, and disciplinary cards, manage kickoffs, and finalize match results atomically.
            </p>
          </div>

          <div className="flex items-center gap-1.5 bg-slate-900/90 p-1.5 rounded-xl border border-slate-800 text-xs w-fit">
            <button
              onClick={() => setOnlyMyAssignments(true)}
              className={`px-3 py-1.5 rounded-lg font-semibold transition-all ${
                onlyMyAssignments ? 'bg-amber-500 text-slate-950' : 'text-slate-400 hover:text-white'
              }`}
            >
              My Assignments ({assignedMatches.length})
            </button>
            <button
              onClick={() => setOnlyMyAssignments(false)}
              className={`px-3 py-1.5 rounded-lg font-semibold transition-all ${
                !onlyMyAssignments ? 'bg-amber-500 text-slate-950' : 'text-slate-400 hover:text-white'
              }`}
            >
              All Matches ({matches.length})
            </button>
          </div>
        </div>

        {/* Official KPI Strip */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 pt-6 border-t border-amber-500/20">
          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase">
              <span>Assigned</span>
              <Flag className="w-4 h-4 text-amber-400" />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{assignedMatches.length}</div>
            <div className="text-[11px] text-slate-500">Fixtures in active event</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase">
              <span>Live On Pitch</span>
              <Radio className="w-4 h-4 text-red-400 animate-pulse" />
            </div>
            <div className="text-2xl font-bold text-red-400 font-mono mt-1">{activeLive.length}</div>
            <div className="text-[11px] text-slate-500">Active scoring control</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase">
              <span>Kickoff Queue</span>
              <Clock className="w-4 h-4 text-sky-400" />
            </div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{scheduledQueue.length}</div>
            <div className="text-[11px] text-slate-500">Awaiting start</div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase">
              <span>Finalized</span>
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
            </div>
            <div className="text-2xl font-bold text-emerald-400 font-mono mt-1">{completedReports.length}</div>
            <div className="text-[11px] text-slate-500">Locked &amp; standings synced</div>
          </div>
        </div>
      </div>

      {/* Live Pitch Control Deck */}
      <div className="space-y-4">
        <h2 className="text-lg font-bold text-white flex items-center gap-2">
          <Radio className="w-5 h-5 text-red-400 animate-pulse" />
          Live Pitch Control Deck
        </h2>

        {activeLive.length > 0 ? (
          <div className="grid grid-cols-1 gap-5">
            {activeLive.map((match) => {
              const isExpanded = expandedMatchId === match.id;
              const events = matchEvents[match.id] || [];
              const busy = quickBusyId === match.id;

              return (
                <div
                  key={match.id}
                  className="p-6 rounded-2xl bg-slate-900/90 border border-amber-500/40 shadow-xl space-y-5"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                    <div className="flex items-center gap-2 font-mono">
                      <span className="px-2.5 py-0.5 rounded-full bg-red-500/20 text-red-400 border border-red-500/30 font-bold">
                        LIVE {match.currentMinute ? `• ${match.currentMinute}'` : ''}
                      </span>
                      <span className="text-slate-300 font-semibold">{match.roundName}</span>
                      <span className="text-slate-500">• {match.tournamentName}</span>
                    </div>
                    <span className="text-slate-400">{match.venueName}</span>
                  </div>

                  {/* Live Scoreboard + Quick Increment Controls */}
                  <div className="grid grid-cols-1 md:grid-cols-7 items-center gap-4">
                    <div className="md:col-span-3 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 p-4 rounded-xl bg-slate-950/70 border border-slate-800">
                      <div>
                        <div className="text-lg font-bold text-white">{match.homeTeamName}</div>
                        <div className="text-[11px] text-slate-400">{match.homeCollegeName}</div>
                      </div>
                      <button
                        onClick={() => handleQuickPoint(match, match.homeTeamId, match.homeTeamName)}
                        disabled={busy}
                        className="px-3 py-1.5 rounded-lg text-xs font-bold bg-amber-500/20 text-amber-300 border border-amber-500/40 hover:bg-amber-500/30 disabled:opacity-50 inline-flex items-center gap-1 w-fit"
                      >
                        <Plus className="w-3.5 h-3.5" /> +1 Score
                      </button>
                    </div>

                    <div className="md:col-span-1 text-center font-mono">
                      <div className="inline-block px-5 py-3 rounded-2xl bg-slate-950 border border-amber-500/30">
                        <span className="text-3xl font-black text-amber-400">
                          {match.homeScore} : {match.awayScore}
                        </span>
                      </div>
                    </div>

                    <div className="md:col-span-3 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 p-4 rounded-xl bg-slate-950/70 border border-slate-800">
                      <div>
                        <div className="text-lg font-bold text-white">{match.awayTeamName}</div>
                        <div className="text-[11px] text-slate-400">{match.awayCollegeName}</div>
                      </div>
                      <button
                        onClick={() => handleQuickPoint(match, match.awayTeamId, match.awayTeamName)}
                        disabled={busy}
                        className="px-3 py-1.5 rounded-lg text-xs font-bold bg-amber-500/20 text-amber-300 border border-amber-500/40 hover:bg-amber-500/30 disabled:opacity-50 inline-flex items-center gap-1 w-fit"
                      >
                        <Plus className="w-3.5 h-3.5" /> +1 Score
                      </button>
                    </div>
                  </div>

                  {/* Official Action Bar */}
                  <div className="pt-4 border-t border-slate-800 flex flex-wrap items-center justify-between gap-3">
                    <button
                      onClick={() => toggleTimeline(match.id)}
                      className="px-3 py-1.5 rounded-lg text-xs font-semibold text-slate-300 hover:bg-slate-800 inline-flex items-center gap-1"
                    >
                      Event Timeline {isExpanded ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
                    </button>

                    <div className="flex items-center gap-2.5">
                      <button
                        onClick={() => onOpenScoreModal(match)}
                        className="px-3.5 py-2 rounded-xl text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-white border border-slate-700 inline-flex items-center gap-1.5"
                      >
                        <Award className="w-3.5 h-3.5 text-amber-400" />
                        Log Player Event / Card
                      </button>
                      <button
                        onClick={() => onOpenFinalizeModal(match)}
                        className="px-4 py-2 rounded-xl text-xs font-bold bg-emerald-500 hover:bg-emerald-600 text-white shadow-md shadow-emerald-500/20"
                      >
                        Finalize &amp; Lock Match
                      </button>
                    </div>
                  </div>

                  {isExpanded && (
                    <div className="pt-3 border-t border-slate-800/80 space-y-2">
                      {events.length > 0 ? (
                        events.map((ev) => (
                          <div
                            key={ev.id}
                            className="flex flex-wrap items-center gap-2.5 text-xs p-2.5 rounded-lg bg-slate-950/70 border border-slate-800"
                          >
                            <span className="font-mono font-bold text-amber-400">{ev.minuteOccurred}'</span>
                            <span className="px-2 py-0.5 rounded bg-slate-800 text-[10px] font-mono font-bold text-slate-200">
                              {ev.eventType}
                            </span>
                            <span className="font-semibold text-white">{ev.teamName}</span>
                            {ev.playerName && <span className="text-slate-400">({ev.playerName})</span>}
                            {ev.extraInfo && <span className="text-slate-500 italic">— {ev.extraInfo}</span>}
                          </div>
                        ))
                      ) : (
                        <p className="text-xs text-slate-500">No events logged yet.</p>
                      )}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        ) : (
          <div className="p-8 rounded-2xl bg-slate-900/50 border border-slate-800 text-center space-y-2">
            <Play className="w-8 h-8 text-slate-600 mx-auto" />
            <p className="text-sm font-semibold text-slate-300">No live matches on your pitch right now</p>
            <p className="text-xs text-slate-500">Start scoring any scheduled fixture below to bring it live.</p>
          </div>
        )}
      </div>

      {/* Bottom Split: Kickoff Queue + Finalized Match Reports */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
          <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
            <Clock className="w-4 h-4 text-sky-400" />
            Upcoming Kickoff Queue
          </h3>
          <div className="space-y-3">
            {scheduledQueue.length > 0 ? (
              scheduledQueue.map((m) => (
                <div
                  key={m.id}
                  className="p-4 rounded-xl bg-slate-950/60 border border-slate-800 flex items-center justify-between gap-3"
                >
                  <div>
                    <div className="text-sm font-bold text-white">
                      {m.homeTeamName} vs {m.awayTeamName}
                    </div>
                    <div className="text-[11px] text-slate-400">
                      {new Date(m.scheduledTime).toLocaleString([], {
                        month: 'short',
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit',
                      })}{' '}
                      • {m.venueName} • {m.roundName}
                    </div>
                  </div>
                  <button
                    onClick={() => onOpenScoreModal(m)}
                    className="px-3 py-1.5 rounded-lg text-xs font-bold bg-amber-500 hover:bg-amber-600 text-slate-950 shrink-0"
                  >
                    Kick Off
                  </button>
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-500">No scheduled matches in queue.</p>
            )}
          </div>
        </div>

        <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
          <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
            <FileText className="w-4 h-4 text-emerald-400" />
            Completed Official Match Reports
          </h3>
          <div className="space-y-3">
            {completedReports.length > 0 ? (
              completedReports.map((m) => (
                <div key={m.id} className="p-4 rounded-xl bg-slate-950/60 border border-slate-800 space-y-1.5">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-bold text-white">
                      {m.homeTeamName} {m.homeScore} – {m.awayScore} {m.awayTeamName}
                    </span>
                    <span className="px-2 py-0.5 rounded text-[10px] font-mono bg-emerald-500/20 text-emerald-300">
                      FINAL
                    </span>
                  </div>
                  <div className="text-[11px] text-slate-400">
                    {m.roundName} • {m.venueName}
                  </div>
                  {m.notes && (
                    <div className="text-xs text-slate-300 bg-slate-900/80 p-2.5 rounded-lg border border-slate-800">
                      “{m.notes}”
                    </div>
                  )}
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-500">No finalized match reports yet.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
