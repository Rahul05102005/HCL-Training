import React, { useEffect, useState } from 'react';
import { CalendarPlus, MapPin, ShieldAlert, CheckCircle2 } from 'lucide-react';
import api from '../../api/client';
import { Team, Tournament, Venue } from '../../types';

interface FixtureSchedulerCardProps {
  tournament: Tournament | null;
  teams: Team[];
  venues: Venue[];
  onFixtureCreated: () => void;
}

function getDefaultDateTime(tournament: Tournament | null): string {
  const tomorrow = new Date(Date.now() + 86400000);
  tomorrow.setHours(16, 0, 0, 0);
  if (!tournament) {
    return tomorrow.toISOString().slice(0, 16);
  }
  const start = new Date(`${tournament.startDate}T16:00:00`);
  const end = new Date(`${tournament.endDate}T16:00:00`);
  const candidate = tomorrow < start ? start : tomorrow > end ? end : tomorrow;
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${candidate.getFullYear()}-${pad(candidate.getMonth() + 1)}-${pad(candidate.getDate())}T${pad(candidate.getHours())}:${pad(candidate.getMinutes())}`;
}

export const FixtureSchedulerCard: React.FC<FixtureSchedulerCardProps> = ({
  tournament,
  teams,
  venues,
  onFixtureCreated,
}) => {
  const [homeTeamId, setHomeTeamId] = useState<string>('');
  const [awayTeamId, setAwayTeamId] = useState<string>('');
  const [venueId, setVenueId] = useState<string>('');
  const [scheduledTime, setScheduledTime] = useState<string>(() => getDefaultDateTime(tournament));
  const [roundName, setRoundName] = useState<string>('League Match');
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  useEffect(() => {
    setScheduledTime(getDefaultDateTime(tournament));
    setFeedback(null);
    if (teams.length >= 2) {
      setHomeTeamId(String(teams[0].id));
      setAwayTeamId(String(teams[1].id));
    } else {
      setHomeTeamId('');
      setAwayTeamId('');
    }
  }, [tournament?.id, teams]);

  useEffect(() => {
    if (!venueId && venues.length > 0) {
      setVenueId(String(venues[0].id));
    }
  }, [venues, venueId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!tournament) return;
    setFeedback(null);

    if (!homeTeamId || !awayTeamId) {
      setFeedback({ type: 'error', text: 'Select both home and away teams.' });
      return;
    }
    if (homeTeamId === awayTeamId) {
      setFeedback({ type: 'error', text: 'Home and away teams must be different.' });
      return;
    }

    try {
      setSubmitting(true);
      await api.post('/fixtures', {
        tournamentId: tournament.id,
        homeTeamId: Number(homeTeamId),
        awayTeamId: Number(awayTeamId),
        venueId: venueId ? Number(venueId) : undefined,
        scheduledTime: scheduledTime.length === 16 ? `${scheduledTime}:00` : scheduledTime,
        roundName: roundName.trim() || 'Regular Round',
      });
      setFeedback({ type: 'success', text: 'Fixture scheduled with venue & rest-period clash validation.' });
      onFixtureCreated();
    } catch (err: any) {
      setFeedback({
        type: 'error',
        text: err.response?.data?.message || err.message || 'Could not schedule fixture.',
      });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="p-6 rounded-2xl glass-panel border border-slate-800 space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h3 className="text-sm font-bold text-white uppercase tracking-wider flex items-center gap-2">
            <CalendarPlus className="w-4 h-4 text-sky-400" />
            Conflict-Free Fixture Scheduler
          </h3>
          <p className="text-[11px] text-slate-400 mt-0.5">
            Enforces 2h venue buffer and 3h team rest period automatically
          </p>
        </div>
      </div>

      {feedback && (
        <div
          className={`p-3 rounded-xl text-xs flex items-start gap-2 border ${
            feedback.type === 'success'
              ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-300'
              : 'bg-red-500/10 border-red-500/30 text-red-300'
          }`}
        >
          {feedback.type === 'success' ? (
            <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5" />
          ) : (
            <ShieldAlert className="w-4 h-4 shrink-0 mt-0.5" />
          )}
          <span>{feedback.text}</span>
        </div>
      )}

      {teams.length < 2 ? (
        <p className="text-xs text-slate-400">
          Enroll at least 2 teams in {tournament?.name || 'this tournament'} to schedule a fixture.
        </p>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-3">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-[11px] font-semibold text-slate-300 mb-1">Home Team</label>
              <select
                value={homeTeamId}
                onChange={(e) => setHomeTeamId(e.target.value)}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-brand-500"
              >
                {teams.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name} ({t.shortName})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-slate-300 mb-1">Away Team</label>
              <select
                value={awayTeamId}
                onChange={(e) => setAwayTeamId(e.target.value)}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-brand-500"
              >
                {teams.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.name} ({t.shortName})
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-[11px] font-semibold text-slate-300 mb-1 flex items-center gap-1">
                <MapPin className="w-3 h-3 text-slate-400" />
                Venue
              </label>
              <select
                value={venueId}
                onChange={(e) => setVenueId(e.target.value)}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-brand-500"
              >
                <option value="">Unassigned Venue</option>
                {venues.map((v) => (
                  <option key={v.id} value={v.id}>
                    {v.name} ({v.capacity ?? '-'} cap)
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-slate-300 mb-1">Round Label</label>
              <input
                type="text"
                value={roundName}
                onChange={(e) => setRoundName(e.target.value)}
                placeholder="e.g. Semi-Final 1"
                maxLength={50}
                className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-brand-500"
              />
            </div>
          </div>

          <div>
            <label className="block text-[11px] font-semibold text-slate-300 mb-1">
              Kickoff Date &amp; Time ({tournament?.startDate} to {tournament?.endDate})
            </label>
            <input
              type="datetime-local"
              value={scheduledTime}
              onChange={(e) => setScheduledTime(e.target.value)}
              required
              className="w-full bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-xs text-white focus:outline-none focus:border-brand-500 font-mono"
            />
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full py-2.5 px-4 rounded-xl text-xs font-bold bg-sky-500 hover:bg-sky-600 text-white shadow-md shadow-sky-500/20 transition-all disabled:opacity-50"
          >
            {submitting ? 'Validating & Scheduling...' : 'Schedule Fixture'}
          </button>
        </form>
      )}
    </div>
  );
};
