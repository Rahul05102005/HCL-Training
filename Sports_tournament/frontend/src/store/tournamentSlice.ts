import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit';
import api from '../api/client';
import { Tournament, TournamentPulse, Team } from '../types';

interface TournamentState {
  tournaments: Tournament[];
  currentTournament: Tournament | null;
  pulse: TournamentPulse | null;
  teams: Team[];
  teamsCurrentPage: number;
  teamsTotalPages: number;
  teamsTotalCount: number;
  isLoading: boolean;
  teamsLoading: boolean;
  error: string | null;
  teamsError: string | null;
}

const initialState: TournamentState = {
  tournaments: [],
  currentTournament: null,
  pulse: null,
  teams: [],
  teamsCurrentPage: 0,
  teamsTotalPages: 0,
  teamsTotalCount: 0,
  isLoading: false,
  teamsLoading: false,
  error: null,
  teamsError: null,
};

export const fetchTournaments = createAsyncThunk(
  'tournaments/fetchAll',
  async (_, { rejectWithValue }) => {
    try {
      const response = await api.get('/tournaments');
      return response.data.data as Tournament[];
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch tournaments');
    }
  }
);

export const fetchTournamentById = createAsyncThunk(
  'tournaments/fetchById',
  async (id: number, { rejectWithValue }) => {
    try {
      const response = await api.get(`/tournaments/${id}`);
      return response.data.data as Tournament;
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch tournament');
    }
  }
);

export const fetchTournamentPulse = createAsyncThunk(
  'tournaments/fetchPulse',
  async (id: number, { rejectWithValue }) => {
    try {
      const response = await api.get(`/tournaments/${id}/pulse`);
      return response.data.data as TournamentPulse;
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch tournament pulse');
    }
  }
);

export const fetchTournamentTeams = createAsyncThunk(
  'tournaments/fetchTeams',
  async (
    query: number | { tournamentId: number; search?: string; page?: number; size?: number; sort?: string; direction?: string },
    { rejectWithValue }
  ) => {
    try {
      const options = typeof query === 'number' ? { tournamentId: query } : query;
      const params: Record<string, string | number> = {
        page: options.page ?? 0,
        size: options.size ?? 6,
        sort: options.sort ?? 'name',
        direction: options.direction ?? 'asc',
      };
      if (options.search && options.search.trim() !== '') {
        params.search = options.search.trim();
      }
      const response = await api.get(`/tournaments/${options.tournamentId}/teams`, { params });
      return {
        teams: response.data.data as Team[],
        page: Number(response.headers['x-page'] ?? params.page),
        totalPages: Number(response.headers['x-total-pages'] ?? 0),
        totalCount: Number(response.headers['x-total-elements'] ?? response.data.data?.length ?? 0),
      };
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to fetch teams');
    }
  }
);

export const createTournament = createAsyncThunk(
  'tournaments/create',
  async (data: any, { rejectWithValue }) => {
    try {
      const response = await api.post('/tournaments', data);
      return response.data.data as Tournament;
    } catch (err: any) {
      return rejectWithValue(err.response?.data?.message || 'Failed to create tournament');
    }
  }
);

const tournamentSlice = createSlice({
  name: 'tournaments',
  initialState,
  reducers: {
    setCurrentTournament: (state, action: PayloadAction<Tournament | null>) => {
      state.currentTournament = action.payload;
    }
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchTournaments.pending, (state) => {
        state.isLoading = true;
        state.error = null;
      })
      .addCase(fetchTournaments.fulfilled, (state, action: PayloadAction<Tournament[]>) => {
        state.isLoading = false;
        state.error = null;
        state.tournaments = action.payload;
        if (!state.currentTournament && action.payload.length > 0) {
          state.currentTournament = action.payload[0];
        } else if (state.currentTournament) {
          const updated = action.payload.find((t) => t.id === state.currentTournament?.id);
          if (updated) state.currentTournament = updated;
        }
      })
      .addCase(fetchTournaments.rejected, (state, action) => {
        state.isLoading = false;
        state.error = (action.payload as string) || 'Failed to load tournaments';
      })
      .addCase(fetchTournamentPulse.fulfilled, (state, action: PayloadAction<TournamentPulse>) => {
        state.pulse = action.payload;
        state.error = null;
      })
      .addCase(fetchTournamentPulse.rejected, (state, action) => {
        state.error = (action.payload as string) || 'Failed to load tournament pulse';
      })
      .addCase(fetchTournamentTeams.pending, (state) => {
        state.teamsLoading = true;
        state.teamsError = null;
      })
      .addCase(fetchTournamentTeams.fulfilled, (state, action) => {
        state.teamsLoading = false;
        state.teamsError = null;
        state.teams = action.payload.teams;
        state.teamsCurrentPage = action.payload.page;
        state.teamsTotalPages = action.payload.totalPages;
        state.teamsTotalCount = action.payload.totalCount;
      })
      .addCase(fetchTournamentTeams.rejected, (state, action) => {
        state.teamsLoading = false;
        state.teamsError = (action.payload as string) || 'Failed to load teams';
      })
      .addCase(createTournament.fulfilled, (state, action: PayloadAction<Tournament>) => {
        state.tournaments.unshift(action.payload);
        state.currentTournament = action.payload;
      });
  }
});

export const { setCurrentTournament } = tournamentSlice.actions;
export default tournamentSlice.reducer;
