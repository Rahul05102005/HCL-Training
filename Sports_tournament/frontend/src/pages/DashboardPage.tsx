import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { AlertCircle, RefreshCw } from 'lucide-react';
import { RootState, AppDispatch } from '../store';
import { fetchTournamentPulse, fetchTournaments } from '../store/tournamentSlice';
import { fetchTournamentMatches, fetchLiveMatches, addScoreEvent, finalizeMatch } from '../store/matchSlice';
import { Match, Player } from '../types';
import { ScoreModal } from '../components/ScoreModal';
import { FinalizeModal } from '../components/FinalizeModal';
import { AdminDashboard } from '../components/dashboards/AdminDashboard';
import { OrganizerDashboard } from '../components/dashboards/OrganizerDashboard';
import { RefereeDashboard } from '../components/dashboards/RefereeDashboard';
import { PlayerDashboard } from '../components/dashboards/PlayerDashboard';
import { SpectatorDashboard } from '../components/dashboards/SpectatorDashboard';
import api from '../api/client';

interface DashboardPageProps {
  onOpenCreateTournament?: () => void;
}

export const DashboardPage: React.FC<DashboardPageProps> = ({ onOpenCreateTournament }) => {
  const dispatch = useDispatch<AppDispatch>();
  const { currentTournament, error: tournamentError } = useSelector((state: RootState) => state.tournaments);
  const { error: matchError } = useSelector((state: RootState) => state.matches);
  const { user, isAuthenticated } = useSelector((state: RootState) => state.auth);

  const [activeScoreMatch, setActiveScoreMatch] = useState<Match | null>(null);
  const [activeFinalizeMatch, setActiveFinalizeMatch] = useState<Match | null>(null);
  const [matchPlayers, setMatchPlayers] = useState<Player[]>([]);
  const [modalError, setModalError] = useState<string | null>(null);

  useEffect(() => {
    dispatch(fetchTournaments());
    dispatch(fetchLiveMatches());
  }, [dispatch]);

  useEffect(() => {
    if (currentTournament) {
      dispatch(fetchTournamentPulse(currentTournament.id));
      dispatch(fetchTournamentMatches(currentTournament.id));
    }
  }, [currentTournament, dispatch]);

  const handleOpenScoreModal = async (match: Match) => {
    setActiveScoreMatch(match);
    setModalError(null);
    try {
      const [resHome, resAway] = await Promise.all([
        api.get(`/teams/${match.homeTeamId}/players`),
        api.get(`/teams/${match.awayTeamId}/players`),
      ]);
      setMatchPlayers([...(resHome.data.data || []), ...(resAway.data.data || [])]);
    } catch (err: any) {
      setMatchPlayers([]);
      setModalError(err.response?.data?.message || err.message || 'Could not load team players for scoring.');
    }
  };

  const refreshTournamentState = () => {
    dispatch(fetchTournaments());
    dispatch(fetchLiveMatches());
    if (currentTournament) {
      dispatch(fetchTournamentPulse(currentTournament.id));
      dispatch(fetchTournamentMatches(currentTournament.id));
    }
  };

  const combinedError = modalError || tournamentError || matchError;

  const renderRoleDashboard = () => {
    if (!isAuthenticated || !user) {
      return <SpectatorDashboard />;
    }

    switch (user.role) {
      case 'ROLE_ADMIN':
        return (
          <AdminDashboard
            onOpenCreateTournament={onOpenCreateTournament}
            onOpenScoreModal={handleOpenScoreModal}
            onOpenFinalizeModal={setActiveFinalizeMatch}
          />
        );
      case 'ROLE_ORGANIZER':
        return <OrganizerDashboard onOpenCreateTournament={onOpenCreateTournament} />;
      case 'ROLE_REFEREE':
        return (
          <RefereeDashboard
            onOpenScoreModal={handleOpenScoreModal}
            onOpenFinalizeModal={setActiveFinalizeMatch}
          />
        );
      case 'ROLE_PLAYER':
        return <PlayerDashboard />;
      case 'ROLE_VIEWER':
      default:
        return <SpectatorDashboard />;
    }
  };

  return (
    <>
      {combinedError && (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-6">
          <div
            role="alert"
            className="p-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-xs flex flex-wrap items-center justify-between gap-3"
          >
            <div className="flex items-center gap-2">
              <AlertCircle className="w-4 h-4 text-red-400 shrink-0" />
              <span>{combinedError}</span>
            </div>
            <button
              type="button"
              onClick={() => {
                setModalError(null);
                refreshTournamentState();
              }}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-semibold bg-red-500/20 hover:bg-red-500/30 border border-red-500/40 text-red-200 transition-colors"
            >
              <RefreshCw className="w-3.5 h-3.5" />
              Retry
            </button>
          </div>
        </div>
      )}

      {renderRoleDashboard()}

      {activeScoreMatch && (
        <ScoreModal
          match={activeScoreMatch}
          players={matchPlayers}
          isOpen={!!activeScoreMatch}
          onClose={() => setActiveScoreMatch(null)}
          onSubmit={async (data) => {
            await dispatch(addScoreEvent({ matchId: activeScoreMatch.id, data })).unwrap();
            refreshTournamentState();
          }}
        />
      )}

      {activeFinalizeMatch && (
        <FinalizeModal
          match={activeFinalizeMatch}
          isOpen={!!activeFinalizeMatch}
          onClose={() => setActiveFinalizeMatch(null)}
          onSubmit={async (data) => {
            await dispatch(finalizeMatch({ matchId: activeFinalizeMatch.id, data })).unwrap();
            refreshTournamentState();
          }}
        />
      )}
    </>
  );
};
