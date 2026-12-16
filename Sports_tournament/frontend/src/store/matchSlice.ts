import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import api from '../api/client';
import { Match, ScoreEvent } from '../types';

interface MatchState {
  matches: Match[];
  matchesCurrentPage: number;
  matchesTotalPages: number;
  matchesTotalCount: number;
  liveMatches: Match[];
  currentMatch: Match | null;
  scoreEvents: ScoreEvent[];
  isLoading: boolean;
  error: string | null;
}

const initialState: MatchState = {
  matches: [],
  matchesCurrentPage: 0,
  matchesTotalPages: 0,
  matchesTotalCount: 0,
  liveMatches: [],
  currentMatch: null,
  scoreEvents: [],
  isLoading: false,
  error: null,
};

export const fetchTournamentMatches = createAsyncThunk(
  'matches/fetchByTournament',
  async (
    query: number | { tournamentId: number; status?: string; page?: number; size?: number; sort?: string; direction?: string },
    { rejectWithValue }
  ) => {
    try {
      const options = typeof query === 'number' ? { tournamentId: query } : query;
      const params: Record<string, string | number> = {
        page: options.page ?? 0,
        size: options.size ?? 10,
        sort: options.sort ?? 'fixture.scheduledTime',
        direction: options.direction ?? 'asc',
      };
      if (options.status && options.status !== 'ALL') {
        params.status = options.status;
      }
      const response = await api.get(`/tournaments/${options.tournamentId}/matches`, { params });
      return {
        matches: response.data.data as Match[],
        page: Number(response.headers['x-page'] ?? params.page),
        totalPages: Number(response.headers['x-total-pages'] ?? 0),
        totalCount: Number(response.headers['x-total-elements'] ?? response.data.data?.length ?? 0),
      };
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch matches');
    }
  }
);

export const fetchLiveMatches = createAsyncThunk(
  'matches/fetchLive',
  async (_, { rejectWithValue }) => {
    try {
      const response = await api.get('/matches/live');
      return response.data.data as Match[];
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch live matches');
    }
  }
);

export const fetchMatchDetails = createAsyncThunk(
  'matches/fetchDetails',
  async (matchId: number, { rejectWithValue }) => {
    try {
      const matchRes = await api.get(`/matches/${matchId}`);
      const eventsRes = await api.get(`/matches/${matchId}/score-events`);
      return {
        match: matchRes.data.data as Match,
        events: eventsRes.data.data as ScoreEvent[],
      };
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch match details');
    }
  }
);

export const addScoreEvent = createAsyncThunk(
  'matches/addScoreEvent',
  async ({ matchId, data }: { matchId: number; data: any }, { rejectWithValue }) => {
    try {
      const response = await api.post(`/matches/${matchId}/score-events`, data);
      return { event: response.data.data as ScoreEvent, matchId };
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to log score event');
    }
  }
);

export const finalizeMatch = createAsyncThunk(
  'matches/finalize',
  async ({ matchId, data }: { matchId: number; data: any }, { rejectWithValue }) => {
    try {
      const response = await api.post(`/matches/${matchId}/finalize`, data);
      return response.data.data as Match;
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to finalize match');
    }
  }
);

const matchSlice = createSlice({
  name: 'matches',
  initialState,
  reducers: {
    setCurrentMatch: (state, action: PayloadAction<Match | null>) => {
      state.currentMatch = action.payload;
    }
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchTournamentMatches.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchTournamentMatches.fulfilled, (state, action) => {
        state.isLoading = false;
        state.error = null;
        state.matches = action.payload.matches;
        state.matchesCurrentPage = action.payload.page;
        state.matchesTotalPages = action.payload.totalPages;
        state.matchesTotalCount = action.payload.totalCount;
      })
      .addCase(fetchTournamentMatches.rejected, (state, action) => {
        state.isLoading = false;
        state.error = (action.payload as string) || 'Failed to fetch matches';
      })
      .addCase(fetchLiveMatches.fulfilled, (state, action: PayloadAction<Match[]>) => {
        state.liveMatches = action.payload;
      })
      .addCase(fetchLiveMatches.rejected, (state, action) => {
        state.error = (action.payload as string) || 'Failed to fetch live matches';
      })
      .addCase(fetchMatchDetails.fulfilled, (state, action) => {
        state.currentMatch = action.payload.match;
        state.scoreEvents = action.payload.events;
      })
      .addCase(addScoreEvent.fulfilled, (state, action) => {
        state.scoreEvents.push(action.payload.event);
        if (state.currentMatch && state.currentMatch.id === action.payload.matchId) {
          state.currentMatch.matchStatus = 'LIVE';
          if (['GOAL', 'POINT'].includes(action.payload.event.eventType)) {
            if (state.currentMatch.homeTeamId === action.payload.event.teamId) {
              state.currentMatch.homeScore += 1;
            } else if (state.currentMatch.awayTeamId === action.payload.event.teamId) {
              state.currentMatch.awayScore += 1;
            }
          }
        }
      })
      .addCase(finalizeMatch.fulfilled, (state, action: PayloadAction<Match>) => {
        state.currentMatch = action.payload;
        const idx = state.matches.findIndex(m => m.id === action.payload.id);
        if (idx !== -1) {
          state.matches[idx] = action.payload;
        }
        state.liveMatches = state.liveMatches.filter(m => m.id !== action.payload.id);
      });
  }
});

export const { setCurrentMatch } = matchSlice.actions;
export default matchSlice.reducer;
