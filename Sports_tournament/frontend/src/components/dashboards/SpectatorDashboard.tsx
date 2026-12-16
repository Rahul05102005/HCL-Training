import React, { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import {
  Tv,
  Trophy,
  Calendar,
  Radio,
  Users,
  CheckCircle,
  Bell,
  ChevronDown,
  ChevronUp,
  LogIn,
  Play,
} from 'lucide-react';
import { RootState } from '../../store';
import { ScoreEvent, Standing } from '../../types';
import api from '../../api/client';

export const SpectatorDashboard: React.FC = () => {
  const { isAuthenticated, user } = useSelector((state: RootState) => state.auth);
  const { currentTournament, pulse } = useSelector((state: RootState) => state.tournaments);
  const { liveMatches, matches } = useSelector((state: RootState) => state.matches);

  const [standings, setStandings] = useState<Standing[]>([]);
  const [expandedMatchId, setExpandedMatchId] = useState<number | null>(null);
  const [matchEvents, setMatchEvents] = useState<Record<number, ScoreEvent[]>>({});

  useEffect(() => {
    if (currentTournament) {
      api.get(`/standings/tournament/${currentTournament.id}`)
        .then((res) => setStandings(res.data?.data || []))
        .catch(() => setStandings([]));
    }
  }, [currentTournament?.id]);

  const toggleTimeline = async (matchId: number) => {
    if (expandedMatchId === matchId) {
      setExpandedMatchId(null);
      return;
    }
    setExpandedMatchId(matchId);
    try {
      const res = await api.get(`/matches/${matchId}/score-events`, {
        params: { page: 0, size: 15, sort: 'minuteOccurred', direction: 'asc' },
      });
      setMatchEvents((prev) => ({ ...prev, [matchId]: res.data?.data || [] }));
    } catch {
      setMatchEvents((prev) => ({ ...prev, [matchId]: [] }));
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Spectator Broadcast Hero */}
      <div className="relative overflow-hidden rounded-3xl p-8 glass-panel-glow border border-slate-700/80 bg-gradient-to-br from-slate-900 via-slate-900 to-[#0c1a2e]">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[10px] font-mono font-bold uppercase tracking-wider bg-brand-500/20 text-brand-300 border border-brand-500/30">
                <Tv className="w-3.5 h-3.5" />
                {isAuthenticated ? `Spectator Hub • ${user?.fullName}` : 'Public Matchday Fan Hub'}
              </span>
              <span className="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-bold uppercase bg-sky-500/20 text-sky-400 border border-sky-500/30">
                {currentTournament?.sportName || 'Collegiate Sports'}
              </span>
              <span className="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-bold uppercase bg-amber-500/20 text-amber-400 border border-amber-500/30">
                {currentTournament?.status || 'LIVE'}
              </span>
            </div>
            <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight">
              {currentTournament?.name || 'Tournament Broadcast'}
            </h1>
            <p className="text-sm text-slate-300 max-w-2xl leading-relaxed">
              {currentTournament?.description ||
                'Follow live collegiate match scores, minute-by-minute goal timelines, and verified league standings.'}
            </p>
          </div>

          {!isAuthenticated && (
            <Link
              to="/login"
              className="flex items-center gap-2 px-5 py-3 rounded-xl font-bold text-xs bg-brand-500 hover:bg-brand-600 text-white shadow-lg shadow-brand-500/25 w-fit shrink-0"
            >
              <LogIn className="w-4 h-4" />
              Sign In for Role Tools
            </Link>
          )}
        </div>

        {/* Public Pulse Stats */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-8 pt-8 border-t border-slate-800">
          <div className="bg-slate-900/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-slate-400 text-xs font-semibold uppercase">
              <span>Teams</span>
              <Users className="w-4 h-4 text-sky-400" />
            </div>
            <div className="text-2xl font-bold text-white mt-1 font-mono">{pulse?.totalTeams ?? 0}</div>
            <div className="text-[11px] text-slate-500">Competing colleges</div>
          </div>

          <div className="bg-slate-900/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-slate-400 text-xs font-semibold uppercase">
              <span>Fixtures</span>
              <Calendar className="w-4 h-4 text-purple-400" />
            </div>
            <div className="text-2xl font-bold text-white mt-1 font-mono">{pulse?.totalFixtures ?? 0}</div>
            <div className="text-[11px] text-slate-500">Scheduled matches</div>
          </div>

          <div className="bg-slate-900/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-slate-400 text-xs font-semibold uppercase">
              <span>Live Now</span>
              <Radio className="w-4 h-4 text-red-400 animate-pulse" />
            </div>
            <div className="text-2xl font-bold text-red-400 mt-1 font-mono">{pulse?.liveMatchesCount ?? 0}</div>
            <div className="text-[11px] text-slate-500">In play</div>
          </div>

          <div className="bg-slate-900/60 p-4 rounded-2xl border border-slate-800">
            <div className="flex items-center justify-between text-slate-400 text-xs font-semibold uppercase">
              <span>Completed</span>
              <CheckCircle className="w-4 h-4 text-brand-400" />
            </div>
            <div className="text-2xl font-bold text-brand-400 mt-1 font-mono">{pulse?.completionPercentage ?? 0}%</div>
            <div className="text-[11px] text-slate-500">
              {pulse?.completedMatches ?? 0} / {pulse?.totalFixtures ?? 0} finished
            </div>
          </div>
        </div>
      </div>

      {/* Main Broadcast Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left 2 Columns: Live Match Broadcasts + Recent Results + Upcoming */}
        <div className="lg:col-span-2 space-y-6">
          <div className="flex items-center justify-between">
            <h2 className="text-xl font-bold text-white flex items-center gap-2">
              <Radio className="w-5 h-5 text-red-500" />
              Live Match Broadcast
            </h2>
            <Link to="/matches" className="text-xs text-brand-400 hover:underline">
              Full Match Center
            </Link>
          </div>

          {liveMatches.length > 0 ? (
            <div className="space-y-4">
              {liveMatches.map((match) => {
                const isExpanded = expandedMatchId === match.id;
                const events = matchEvents[match.id] || [];
                return (
                  <div
                    key={match.id}
                    className="p-6 rounded-2xl bg-gradient-to-r from-slate-900 via-slate-850 to-slate-900 border border-emerald-500/30 shadow-xl space-y-4"
                  >
                    <div className="flex items-center justify-between text-xs">
                      <div className="flex items-center gap-2">
                        <span className="h-2.5 w-2.5 rounded-full bg-red-500 animate-pulse" />
                        <span className="font-bold font-mono uppercase text-red-400">
                          {match.matchStatus} {match.currentMinute ? `• ${match.currentMinute}'` : ''}
                        </span>
                        <span className="text-slate-400">• {match.roundName}</span>
                      </div>
                      <span className="text-slate-400">{match.venueName}</span>
                    </div>

                    <div className="flex items-center justify-between py-2">
                      <div className="flex-1 text-center md:text-left">
                        <h4 className="text-lg font-bold text-white">{match.homeTeamName}</h4>
                        <p className="text-xs text-slate-400">{match.homeCollegeName}</p>
                      </div>
                      <div className="px-6 py-3 rounded-2xl bg-slate-950 border border-slate-800 font-mono">
                        <span className="text-3xl font-extrabold text-brand-400">
                          {match.homeScore} : {match.awayScore}
                        </span>
                      </div>
                      <div className="flex-1 text-center md:text-right">
                        <h4 className="text-lg font-bold text-white">{match.awayTeamName}</h4>
                        <p className="text-xs text-slate-400">{match.awayCollegeName}</p>
                      </div>
                    </div>

                    <div className="pt-3 border-t border-slate-800 flex items-center justify-between text-xs text-slate-400">
                      <span>Referee: {match.refereeName}</span>
                      <button
                        onClick={() => toggleTimeline(match.id)}
                        className="text-brand-400 hover:text-brand-300 font-semibold inline-flex items-center gap-1"
                      >
                        Match Commentary {isExpanded ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
                      </button>
                    </div>

                    {isExpanded && (
                      <div className="pt-3 border-t border-slate-800/80 space-y-2">
                        {events.length > 0 ? (
                          events.map((ev) => (
                            <div
                              key={ev.id}
                              className="flex flex-wrap items-center gap-2 text-xs p-2 rounded-lg bg-slate-950/70 border border-slate-800"
                            >
                              <span className="font-mono font-bold text-brand-400">{ev.minuteOccurred}'</span>
                              <span className="px-2 py-0.5 rounded bg-slate-800 text-[10px] font-mono text-slate-200">
                                {ev.eventType}
                              </span>
                              <span className="font-semibold text-white">{ev.teamName}</span>
                              {ev.playerName && <span className="text-slate-400">({ev.playerName})</span>}
                              {ev.extraInfo && <span className="text-slate-500 italic">— {ev.extraInfo}</span>}
                            </div>
                          ))
                        ) : (
                          <p className="text-xs text-slate-500">No commentary events logged yet.</p>
                        )}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="p-8 rounded-2xl bg-slate-900/40 border border-slate-800 text-center space-y-2">
              <Play className="w-8 h-8 text-slate-600 mx-auto" />
              <p className="text-sm font-semibold text-slate-300">No live matches on air right now</p>
              <p className="text-xs text-slate-500">Check upcoming kickoff times below.</p>
            </div>
          )}

          {/* Recent Results & Upcoming Fixtures */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="space-y-3">
              <h3 className="text-sm font-bold text-white uppercase tracking-wider">Recent Final Scores</h3>
              {pulse?.recentResults && pulse.recentResults.length > 0 ? (
                pulse.recentResults.slice(0, 4).map((m) => (
                  <div key={m.id} className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800 text-xs space-y-1">
                    <div className="flex items-center justify-between font-bold text-white">
                      <span>
                        {m.homeTeamName} {m.homeScore} – {m.awayScore} {m.awayTeamName}
                      </span>
                      <span className="text-[10px] font-mono text-emerald-400">FT</span>
                    </div>
                    <div className="text-[11px] text-slate-400">{m.roundName} • {m.venueName}</div>
                  </div>
                ))
              ) : (
                <p className="text-xs text-slate-500">No completed results yet.</p>
              )}
            </div>

            <div className="space-y-3">
              <h3 className="text-sm font-bold text-white uppercase tracking-wider">Upcoming Kickoffs</h3>
              {matches
                .filter((m) => m.matchStatus === 'SCHEDULED')
                .slice(0, 4)
                .map((m) => (
                  <div key={m.id} className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800 text-xs space-y-1">
                    <div className="font-bold text-white">
                      {m.homeTeamName} vs {m.awayTeamName}
                    </div>
                    <div className="text-[11px] text-slate-400">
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
            </div>
          </div>
        </div>

        {/* Right Column: Live Standings Leaderboard + Fan Alerts */}
        <div className="space-y-6">
          <div className="p-6 rounded-2xl glass-panel border border-brand-500/20 space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
                <Trophy className="w-4 h-4 text-amber-400" />
                Live Standings
              </h3>
              <Link to="/standings" className="text-xs text-brand-400 hover:underline">
                Full Table
              </Link>
            </div>

            {standings.length > 0 ? (
              <div className="space-y-2">
                {standings.slice(0, 5).map((s) => (
                  <div
                    key={s.id}
                    className="p-3 rounded-xl bg-slate-950/70 border border-slate-800 flex items-center justify-between text-xs"
                  >
                    <div className="flex items-center gap-2.5">
                      <span
                        className={`w-5 h-5 rounded-full font-mono font-bold text-[11px] flex items-center justify-center ${
                          s.rank === 1 ? 'bg-amber-500/20 text-amber-300' : 'bg-slate-800 text-slate-300'
                        }`}
                      >
                        {s.rank}
                      </span>
                      <div>
                        <div className="font-bold text-white">{s.teamName}</div>
                        <div className="text-[10px] text-slate-400 font-mono">
                          PL {s.played} • W{s.won} D{s.drawn} L{s.lost} • GD{' '}
                          {s.goalDifference > 0 ? `+${s.goalDifference}` : s.goalDifference}
                        </div>
                      </div>
                    </div>
                    <span className="font-mono font-black text-brand-400">{s.points} pts</span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-slate-400">Standings update automatically as matches conclude.</p>
            )}
          </div>

          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-3">
            <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
              <Bell className="w-4 h-4 text-amber-400" />
              Tournament Bulletins
            </h3>
            {pulse?.recentAnnouncements && pulse.recentAnnouncements.length > 0 ? (
              pulse.recentAnnouncements.map((ann, idx) => (
                <div key={idx} className="p-3 rounded-xl bg-slate-950/70 border border-slate-800 text-xs text-slate-300">
                  {ann}
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-400">No active bulletins right now.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
