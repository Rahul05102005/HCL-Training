import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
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
  const { currentTournament } = useSelector((state: RootState) => state.tournaments);
  const { user, isAuthenticated } = useSelector((state: RootState) => state.auth);

  const [activeScoreMatch, setActiveScoreMatch] = useState<Match | null>(null);
  const [activeFinalizeMatch, setActiveFinalizeMatch] = useState<Match | null>(null);
  const [matchPlayers, setMatchPlayers] = useState<Player[]>([]);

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
    try {
      const [resHome, resAway] = await Promise.all([
        api.get(`/teams/${match.homeTeamId}/players`),
        api.get(`/teams/${match.awayTeamId}/players`),
      ]);
      setMatchPlayers([...(resHome.data.data || []), ...(resAway.data.data || [])]);
    } catch {
      setMatchPlayers([]);
    }
  };

  const refreshTournamentState = () => {
    dispatch(fetchLiveMatches());
    if (currentTournament) {
      dispatch(fetchTournamentPulse(currentTournament.id));
      dispatch(fetchTournamentMatches(currentTournament.id));
    }
  };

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
      {renderRoleDashboard()}

      {activeScoreMatch && (
        <ScoreModal
          match={activeScoreMatch}
          players={matchPlayers}
          isOpen={!!activeScoreMatch}
          onClose={() => setActiveScoreMatch(null)}
          onSubmit={async (data) => {
            await dispatch(addScoreEvent({ matchId: activeScoreMatch.id, data }));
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
            await dispatch(finalizeMatch({ matchId: activeFinalizeMatch.id, data }));
            refreshTournamentState();
          }}
        />
      )}
    </>
  );
};
