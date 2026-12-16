import React, { useEffect, useState } from 'react';
import { X, Settings2 } from 'lucide-react';
import api from '../../api/client';
import { Sport, Tournament } from '../../types';

interface EditTournamentModalProps {
  tournament: Tournament | null;
  sports: Sport[];
  isOpen: boolean;
  onClose: () => void;
  onSaved: () => void;
}

export const EditTournamentModal: React.FC<EditTournamentModalProps> = ({
  tournament,
  sports,
  isOpen,
  onClose,
  onSaved,
}) => {
  const [name, setName] = useState('');
  const [sportId, setSportId] = useState<number>(1);
  const [format, setFormat] = useState('ROUND_ROBIN');
  const [minTeams, setMinTeams] = useState<number>(4);
  const [maxTeams, setMaxTeams] = useState<number>(8);
  const [description, setDescription] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (tournament) {
      setName(tournament.name);
      setSportId(tournament.sportId);
      setFormat(tournament.format);
      setMinTeams(tournament.minTeams);
      setMaxTeams(tournament.maxTeams);
      setDescription(tournament.description || '');
      setError(null);
    }
  }, [tournament]);

  if (!isOpen || !tournament) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (name.trim().length < 4) {
      setError('Tournament name must be at least 4 characters long.');
      return;
    }
    if (minTeams < 2 || maxTeams < 2) {
      setError('Minimum and maximum team counts must be at least 2.');
      return;
    }
    if (minTeams > maxTeams) {
      setError('Minimum team count cannot exceed maximum team count.');
      return;
    }
    try {
      setSaving(true);
      setError(null);
      await api.patch(`/tournaments/${tournament.id}`, {
        name: name.trim(),
        sportId: Number(sportId),
        format,
        minTeams: Number(minTeams),
        maxTeams: Number(maxTeams),
        description: description.trim(),
      });
      onSaved();
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Failed to update tournament');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/75 backdrop-blur-sm">
      <div className="bg-slate-900 border border-slate-700 w-full max-w-lg rounded-2xl p-6 shadow-2xl relative max-h-[90vh] overflow-y-auto">
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-400 hover:text-white p-1 rounded-lg hover:bg-slate-800"
        >
          <X className="w-5 h-5" />
        </button>

        <h3 className="text-lg font-bold text-white mb-1 flex items-center gap-2">
          <Settings2 className="w-5 h-5 text-indigo-400" />
          Edit Tournament Configuration
        </h3>
        <p className="text-xs text-slate-400 mb-5">Update metadata, capacity bounds, or format for {tournament.name}.</p>

        {error && (
          <div className="mb-4 p-3 rounded-lg bg-red-900/40 border border-red-500/50 text-xs text-red-300">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1">Tournament Name</label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Sport</label>
              <select
                value={sportId}
                onChange={(e) => setSportId(Number(e.target.value))}
                className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
              >
                {sports.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Format</label>
              <select
                value={format}
                onChange={(e) => setFormat(e.target.value)}
                className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
              >
                <option value="ROUND_ROBIN">Round Robin</option>
                <option value="KNOCKOUT">Knockout</option>
                <option value="HYBRID">Hybrid</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Min Teams</label>
              <input
                type="number"
                min={2}
                max={256}
                value={minTeams}
                onChange={(e) => setMinTeams(Number(e.target.value))}
                className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1">Max Teams</label>
              <input
                type="number"
                min={2}
                max={256}
                value={maxTeams}
                onChange={(e) => setMaxTeams(Number(e.target.value))}
                className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-300 mb-1">Description</label>
            <textarea
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              className="w-full bg-slate-800 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white focus:outline-none focus:border-brand-500"
            />
          </div>

          <div className="pt-2 flex justify-end gap-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-xs font-semibold rounded-lg bg-slate-800 text-slate-300 hover:bg-slate-700"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving}
              className="px-4 py-2 text-xs font-semibold rounded-lg bg-indigo-500 hover:bg-indigo-600 text-white disabled:opacity-50"
            >
              {saving ? 'Saving...' : 'Save Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
