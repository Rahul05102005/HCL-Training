import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import {
  UserCheck,
  ShieldCheck,
  Users,
  Calendar,
  Trophy,
  Plus,
  UserPlus,
  Award,
  ArrowRight,
  CheckCircle2,
} from 'lucide-react';
import { AppDispatch, RootState } from '../../store';
import { fetchTournamentTeams } from '../../store/tournamentSlice';
import { Player, Standing, Team } from '../../types';
import api from '../../api/client';

export const PlayerDashboard: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { user } = useSelector((state: RootState) => state.auth);
  const { currentTournament, teams } = useSelector((state: RootState) => state.tournaments);
  const { matches } = useSelector((state: RootState) => state.matches);

  const [myTeam, setMyTeam] = useState<Team | null>(null);
  const [myProfile, setMyProfile] = useState<Player | null>(null);
  const [teammates, setTeammates] = useState<Player[]>([]);
  const [standings, setStandings] = useState<Standing[]>([]);
  const [loadingRoster, setLoadingRoster] = useState(false);

  // Quick Team Registration / Add Teammate states
  const [showCreateTeam, setShowCreateTeam] = useState(false);
  const [teamName, setTeamName] = useState('');
  const [shortName, setShortName] = useState('');
  const [collegeName, setCollegeName] = useState('');
  const [showAddPlayer, setShowAddPlayer] = useState(false);
  const [playerName, setPlayerName] = useState('');
  const [jerseyNumber, setJerseyNumber] = useState('12');
  const [position, setPosition] = useState('Midfielder');
  const [rollNo, setRollNo] = useState('');
  const [playerEmail, setPlayerEmail] = useState('');
  const [banner, setBanner] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  useEffect(() => {
    if (currentTournament) {
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
      api.get(`/standings/tournament/${currentTournament.id}`)
        .then((res) => setStandings(res.data?.data || []))
        .catch(() => setStandings([]));
    }
  }, [currentTournament?.id, dispatch]);

  useEffect(() => {
    let cancelled = false;

    const locatePlayerTeam = async () => {
      if (teams.length === 0) {
        setMyTeam(null);
        setMyProfile(null);
        setTeammates([]);
        return;
      }

      setLoadingRoster(true);
      try {
        const rosters = await Promise.all(
          teams.map(async (team) => {
            const res = await api.get(`/teams/${team.id}/players`, {
              params: { page: 0, size: 50, sort: 'jerseyNumber', direction: 'asc' },
            });
            return { team, players: (res.data?.data || []) as Player[] };
          })
        );

        if (cancelled) return;

        let matchedTeam: Team | null = null;
        let matchedPlayer: Player | null = null;
        let matchedSquad: Player[] = [];

        for (const entry of rosters) {
          const found = entry.players.find(
            (p) =>
              (user?.email && p.contactEmail?.toLowerCase() === user.email.toLowerCase()) ||
              (user?.fullName && p.fullName.toLowerCase() === user.fullName.toLowerCase())
          );
          if (found) {
            matchedTeam = entry.team;
            matchedPlayer = found;
            matchedSquad = entry.players;
            break;
          }
        }

        if (!matchedTeam) {
          const managed = rosters.find((entry) => entry.team.managerId === user?.id);
          if (managed) {
            matchedTeam = managed.team;
            matchedSquad = managed.players;
          } else {
            matchedTeam = rosters[0].team;
            matchedSquad = rosters[0].players;
          }
        }

        setMyTeam(matchedTeam);
        setMyProfile(matchedPlayer);
        setTeammates(matchedSquad);
      } catch {
        if (!cancelled) {
          setMyTeam(teams[0] || null);
          setTeammates([]);
        }
      } finally {
        if (!cancelled) setLoadingRoster(false);
      }
    };

    locatePlayerTeam();
    return () => {
      cancelled = true;
    };
  }, [teams, user?.email, user?.fullName, user?.id]);

  const handleRegisterTeam = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!currentTournament) return;
    try {
      setBanner(null);
      await api.post('/teams', {
        name: teamName.trim(),
        shortName: shortName.trim().toUpperCase(),
        collegeName: collegeName.trim(),
        tournamentId: currentTournament.id,
      });
      setTeamName('');
      setShortName('');
      setCollegeName('');
      setShowCreateTeam(false);
      setBanner({ type: 'success', text: 'Your college team has been registered! You can now build your squad roster.' });
      dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
    } catch (err: any) {
      setBanner({ type: 'error', text: err.response?.data?.message || err.message || 'Could not register team.' });
    }
  };

  const handleAddTeammate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!myTeam) return;
    try {
      setBanner(null);
      await api.post(`/teams/${myTeam.id}/players`, {
        fullName: playerName.trim(),
        jerseyNumber: Number(jerseyNumber),
        position: position.trim(),
        studentRollNo: rollNo.trim().toUpperCase(),
        contactEmail: playerEmail.trim(),
        isCaptain: false,
      });
      setPlayerName('');
      setRollNo('');
      setPlayerEmail('');
      setShowAddPlayer(false);
      setBanner({ type: 'success', text: 'Teammate added to your squad roster!' });
      if (currentTournament) {
        dispatch(fetchTournamentTeams({ tournamentId: currentTournament.id, page: 0, size: 50 }));
      }
    } catch (err: any) {
      setBanner({ type: 'error', text: err.response?.data?.message || err.message || 'Could not add teammate.' });
    }
  };

  const isManagerOfTeam = !!myTeam && myTeam.managerId === user?.id;
  const myTeamMatches = myTeam
    ? matches.filter((m) => m.homeTeamId === myTeam.id || m.awayTeamId === myTeam.id)
    : [];
  const myStanding = myTeam ? standings.find((s) => s.teamId === myTeam.id) : undefined;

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

      {/* Athlete Locker Room Hero */}
      <div className="rounded-3xl p-8 border border-emerald-500/30 bg-gradient-to-br from-slate-900 via-[#0b231d] to-slate-950 shadow-2xl space-y-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-mono font-bold uppercase tracking-wider bg-emerald-500/20 text-emerald-300 border border-emerald-500/40">
                <UserCheck className="w-3.5 h-3.5" />
                Athlete &amp; Squad Locker Room
              </span>
              {myProfile?.isCaptain && (
                <span className="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-bold bg-amber-500/20 text-amber-300 border border-amber-500/40">
                  TEAM CAPTAIN
                </span>
              )}
            </div>
            <h1 className="text-3xl font-black text-white tracking-tight">
              Welcome, {user?.fullName || 'Student Athlete'}
            </h1>
            <p className="text-xs text-slate-300 max-w-2xl">
              {myProfile
                ? `Active Roster: ${myTeam?.name} (${myTeam?.collegeName}) • Jersey #${myProfile.jerseyNumber ?? '-'} • ${myProfile.position}`
                : 'View your squad roster, track your team fixtures and points table rank, or enroll a new college team.'}
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={() => setShowCreateTeam((v) => !v)}
              className="flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold bg-emerald-500 hover:bg-emerald-600 text-white shadow-lg shadow-emerald-500/25"
            >
              <Plus className="w-4 h-4" />
              {showCreateTeam ? 'Close Registration' : 'Register My Team'}
            </button>
            <Link
              to="/standings"
              className="flex items-center gap-1.5 px-4 py-2.5 rounded-xl text-xs font-semibold bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700"
            >
              Full Standings <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>

        {/* Athlete Quick Stats */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 pt-6 border-t border-emerald-500/20">
          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="text-xs text-slate-400 font-semibold uppercase">My Squad</div>
            <div className="text-lg font-bold text-white mt-1 truncate">{myTeam?.name || 'Not Assigned'}</div>
            <div className="text-[11px] text-emerald-400 font-mono">
              {myTeam ? `${myTeam.playerCount} Players • ${myTeam.squadValid ? 'Valid' : 'Needs Players'}` : 'Register below'}
            </div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="text-xs text-slate-400 font-semibold uppercase">Athlete Role</div>
            <div className="text-lg font-bold text-white font-mono mt-1">
              {myProfile ? `#${myProfile.jerseyNumber ?? '-'} ${myProfile.position}` : isManagerOfTeam ? 'Team Manager' : 'Student'}
            </div>
            <div className="text-[11px] text-slate-500">
              {myProfile?.studentRollNo || user?.email}
            </div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="text-xs text-slate-400 font-semibold uppercase">Table Rank</div>
            <div className="text-2xl font-bold text-emerald-400 font-mono mt-1">
              {myStanding ? `#${myStanding.rank}` : '—'}
            </div>
            <div className="text-[11px] text-slate-500">
              {myStanding ? `${myStanding.points} pts • GD ${myStanding.goalDifference}` : 'No finalized matches'}
            </div>
          </div>

          <div className="bg-slate-950/60 p-4 rounded-2xl border border-slate-800">
            <div className="text-xs text-slate-400 font-semibold uppercase">Team Fixtures</div>
            <div className="text-2xl font-bold text-white font-mono mt-1">{myTeamMatches.length}</div>
            <div className="text-[11px] text-slate-500">
              {myTeamMatches.filter((m) => m.matchStatus === 'SCHEDULED').length} upcoming matches
            </div>
          </div>
        </div>
      </div>

      {/* Team Registration Form (when toggled) */}
      {showCreateTeam && (
        <form
          onSubmit={handleRegisterTeam}
          className="p-6 rounded-2xl glass-panel border border-emerald-500/30 space-y-4"
        >
          <h3 className="text-base font-bold text-white">Register New College Team in {currentTournament?.name}</h3>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <input
              type="text"
              placeholder="Team Name (e.g. TCE Eagles)"
              value={teamName}
              onChange={(e) => setTeamName(e.target.value)}
              required
              className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-xs text-white"
            />
            <input
              type="text"
              placeholder="Short Code (e.g. TCE)"
              maxLength={5}
              value={shortName}
              onChange={(e) => setShortName(e.target.value)}
              className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-xs text-white uppercase"
            />
            <input
              type="text"
              placeholder="College / Institution Name"
              value={collegeName}
              onChange={(e) => setCollegeName(e.target.value)}
              required
              className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-xs text-white"
            />
          </div>
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setShowCreateTeam(false)}
              className="px-4 py-2 rounded-lg text-xs font-semibold bg-slate-800 text-slate-300"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-4 py-2 rounded-lg text-xs font-bold bg-emerald-500 hover:bg-emerald-600 text-white"
            >
              Submit Team Entry
            </button>
          </div>
        </form>
      )}

      {/* Main Split: My Squad Roster & My Team Fixtures + Standings */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left 2 Columns: My Teammates + My Team Fixtures */}
        <div className="lg:col-span-2 space-y-6">
          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h2 className="text-lg font-bold text-white flex items-center gap-2">
                  <Users className="w-5 h-5 text-emerald-400" />
                  {myTeam ? `${myTeam.name} — Squad Locker Room` : 'Squad Roster'}
                </h2>
                <p className="text-xs text-slate-400">
                  {myProfile ? 'Your active squadmates and eligibility status' : 'Previewing active tournament squad'}
                </p>
              </div>
              {isManagerOfTeam && (
                <button
                  onClick={() => setShowAddPlayer((v) => !v)}
                  className="px-3 py-1.5 rounded-lg text-xs font-semibold bg-emerald-500/20 text-emerald-300 border border-emerald-500/40 hover:bg-emerald-500/30 inline-flex items-center gap-1.5"
                >
                  <UserPlus className="w-3.5 h-3.5" />
                  Add Teammate
                </button>
              )}
            </div>

            {showAddPlayer && isManagerOfTeam && (
              <form
                onSubmit={handleAddTeammate}
                className="p-4 rounded-xl bg-slate-950/70 border border-emerald-500/30 grid grid-cols-1 sm:grid-cols-3 gap-3"
              >
                <input
                  type="text"
                  placeholder="Player Full Name"
                  value={playerName}
                  onChange={(e) => setPlayerName(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                />
                <input
                  type="number"
                  min={1}
                  max={99}
                  placeholder="Jersey #"
                  value={jerseyNumber}
                  onChange={(e) => setJerseyNumber(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                />
                <input
                  type="text"
                  placeholder="Position"
                  value={position}
                  onChange={(e) => setPosition(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                />
                <input
                  type="text"
                  placeholder="Roll No (e.g. 22CS109)"
                  value={rollNo}
                  onChange={(e) => setRollNo(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white uppercase"
                />
                <input
                  type="email"
                  placeholder="Student Email"
                  value={playerEmail}
                  onChange={(e) => setPlayerEmail(e.target.value)}
                  required
                  className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white"
                />
                <button
                  type="submit"
                  className="px-3 py-2 rounded-lg text-xs font-bold bg-emerald-500 hover:bg-emerald-600 text-white"
                >
                  Save Player
                </button>
              </form>
            )}

            {loadingRoster ? (
              <p className="text-xs text-slate-400">Loading squad roster...</p>
            ) : teammates.length > 0 ? (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {teammates.map((p) => {
                  const isMe = myProfile?.id === p.id;
                  return (
                    <div
                      key={p.id}
                      className={`p-3.5 rounded-xl border flex items-center justify-between ${
                        isMe
                          ? 'bg-emerald-500/10 border-emerald-500/40'
                          : 'bg-slate-950/60 border-slate-800'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <div className="w-9 h-9 rounded-lg bg-slate-900 border border-slate-700 flex items-center justify-center font-mono font-bold text-emerald-400 text-xs">
                          #{p.jerseyNumber ?? '-'}
                        </div>
                        <div>
                          <div className="text-xs font-bold text-white flex items-center gap-1.5">
                            {p.fullName}
                            {isMe && (
                              <span className="px-1.5 py-0.5 rounded text-[9px] font-mono bg-emerald-500/30 text-emerald-200">
                                YOU
                              </span>
                            )}
                            {p.isCaptain && (
                              <span className="px-1.5 py-0.5 rounded text-[9px] font-mono bg-amber-500/20 text-amber-300">
                                C
                              </span>
                            )}
                          </div>
                          <div className="text-[11px] text-slate-400">
                            {p.position} • {p.studentRollNo}
                          </div>
                        </div>
                      </div>
                      <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
                    </div>
                  );
                })}
              </div>
            ) : (
              <p className="text-xs text-slate-400">No players registered on this squad yet.</p>
            )}
          </div>

          {/* My Team Schedule & Results */}
          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
            <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
              <Calendar className="w-4 h-4 text-sky-400" />
              {myTeam ? `${myTeam.name} Fixtures & Results` : 'Team Fixtures'}
            </h3>
            <div className="space-y-3">
              {myTeamMatches.length > 0 ? (
                myTeamMatches.map((m) => (
                  <div
                    key={m.id}
                    className="p-4 rounded-xl bg-slate-950/60 border border-slate-800 flex flex-wrap items-center justify-between gap-3"
                  >
                    <div>
                      <div className="text-sm font-bold text-white">
                        {m.homeTeamName}{' '}
                        <span className="font-mono text-emerald-400 mx-1">
                          {m.matchStatus === 'SCHEDULED' ? 'vs' : `${m.homeScore} : ${m.awayScore}`}
                        </span>{' '}
                        {m.awayTeamName}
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
                    <span className="px-2.5 py-1 rounded-full text-[10px] font-mono font-bold bg-slate-800 text-slate-200 border border-slate-700">
                      {m.matchStatus}
                    </span>
                  </div>
                ))
              ) : (
                <p className="text-xs text-slate-500">No fixtures scheduled for this team yet.</p>
              )}
            </div>
          </div>
        </div>

        {/* Right Column: Tournament Table Snapshot */}
        <div className="space-y-6">
          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
                <Trophy className="w-4 h-4 text-amber-400" />
                Points Table Snapshot
              </h3>
              <Link to="/standings" className="text-xs text-emerald-400 hover:underline">
                Full Table
              </Link>
            </div>

            {standings.length > 0 ? (
              <div className="space-y-2">
                {standings.map((s) => {
                  const isMine = myTeam?.id === s.teamId;
                  return (
                    <div
                      key={s.id}
                      className={`p-3 rounded-xl border flex items-center justify-between text-xs ${
                        isMine
                          ? 'bg-emerald-500/15 border-emerald-500/40'
                          : 'bg-slate-950/60 border-slate-800'
                      }`}
                    >
                      <div className="flex items-center gap-2.5">
                        <span className="w-5 h-5 rounded-full bg-slate-800 font-mono font-bold text-[11px] flex items-center justify-center text-slate-200">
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
                      <span className="font-mono font-black text-sm text-emerald-400">{s.points} pts</span>
                    </div>
                  );
                })}
              </div>
            ) : (
              <p className="text-xs text-slate-400">Standings appear once matches are completed.</p>
            )}
          </div>

          <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-2">
            <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-emerald-300">
              <ShieldCheck className="w-4 h-4" />
              Eligibility Status
            </div>
            <p className="text-xs text-slate-300 leading-relaxed">
              {myTeam?.squadValid
                ? `${myTeam.name} satisfies the tournament minimum squad rule and is cleared for matchday selection.`
                : `Teams need to satisfy the sport's minimum squad size in Teams & Squads before kickoff.`}
            </p>
            <Link
              to="/teams"
              className="inline-flex items-center gap-1 text-xs font-semibold text-emerald-400 hover:underline pt-1"
            >
              Inspect All Squads <Award className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};
