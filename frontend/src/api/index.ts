import axios from 'axios'

const api = axios.create({
  baseURL: '/competition/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

// 请求拦截：自动附加凭证
api.interceptors.request.use(config => {
  const cred = localStorage.getItem('credential')
  if (cred) {
    config.headers['X-Credential'] = cred
  }
  return config
})

// 响应拦截：401 时清除凭证
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('credential')
      // 如果不在登录页，跳转
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

// === 类型定义 ===

export interface UserResponse {
  id: string
  displayName: string | null
  role: string
}

export interface ApplicationResponse {
  id: string
  reason: string
  contact: string | null
  status: string
  credential: string | null
  reviewNote: string | null
  reviewedBy: string | null
  reviewedAt: string | null
  createdAt: string
}

export interface Venue {
  id: string
  name: string
  location: string | null
  tracks: Track[]
}

export interface Track {
  id: string
  name: string
  capacity: number
  status: string
}

export interface Player {
  id: string
  name: string
  team: string | null
  contact: string | null
}

export interface Competition {
  id: string
  name: string
  status: string
  visibility: string
  creatorId: string | null
  stages: StageSummary[]
  registeredPlayers: Player[]
}

export interface StageSummary {
  id: string
  name: string
  order: number
  status: string
  type: string
}

export interface Match {
  id: string
  player1: Player | null
  player2: Player | null
  format: string
  status: string
  scheduledTime: string | null
  winner: Player | null
}

export interface Registration {
  id: string
  player: Player
  track: Track
  status: string
  seedRank: number
}

// === API 调用 ===

// 认证
export const authApi = {
  login: (credential: string) =>
    api.post<UserResponse>('/auth/login', { credential }).then(r => r.data),
  activate: (credential: string, displayName: string) =>
    api.post<UserResponse>('/auth/activate', { credential, displayName }).then(r => r.data),
}

// 权限申请
export const applicationApi = {
  submit: (data: { reason: string; contact?: string }) =>
    api.post<ApplicationResponse>('/applications', data).then(r => r.data),
  get: (id: string) =>
    api.get<ApplicationResponse>(`/applications/${id}`).then(r => r.data),
  list: (status?: string) =>
    api.get<ApplicationResponse[]>('/applications', { params: status ? { status } : {} }).then(r => r.data),
  review: (id: string, data: { approved: boolean; reviewNote?: string }) =>
    api.post<ApplicationResponse>(`/applications/${id}/review`, data).then(r => r.data),
}

// CSV 导入
export interface CsvImportResult {
  totalRows: number
  successCount: number
  failedCount: number
  imported: ImportedPlayerResult[]
  errors: ImportRowError[]
}

export interface ImportedPlayerResult {
  rowNumber: number
  playerId: string
  name: string
  team: string | null
  registrationId: string
}

export interface ImportRowError {
  rowNumber: number
  rowData: string
  reason: string
}

// 场地
export const venueApi = {
  list: () => api.get<Venue[]>('/venues').then(r => r.data),
  get: (id: string) => api.get<Venue>(`/venues/${id}`).then(r => r.data),
  create: (data: { name: string; location?: string }) => api.post<Venue>('/venues', data).then(r => r.data),
  update: (id: string, data: { name: string; location?: string }) => api.put<Venue>(`/venues/${id}`, data).then(r => r.data),
  addTrack: (venueId: string, data: { name: string; capacity: number }) =>
    api.post<Track>(`/venues/${venueId}/tracks`, data).then(r => r.data),
}

// 选手
export const playerApi = {
  list: () => api.get<Player[]>('/players').then(r => r.data),
  get: (id: string) => api.get<Player>(`/players/${id}`).then(r => r.data),
  create: (data: { name: string; team?: string; contact?: string }) => api.post<Player>('/players', data).then(r => r.data),
  update: (id: string, data: { name: string; team?: string; contact?: string }) => api.put<Player>(`/players/${id}`, data).then(r => r.data),
  delete: (id: string) => api.delete(`/players/${id}`),
}

// 报名
export const registrationApi = {
  register: (trackId: string, playerId: string) =>
    api.post<Registration>(`/tracks/${trackId}/register`, { playerId }).then(r => r.data),
  confirm: (id: string) => api.put<Registration>(`/registrations/${id}/confirm`).then(r => r.data),
  cancel: (id: string) => api.put<Registration>(`/registrations/${id}/cancel`).then(r => r.data),
  listByTrack: (trackId: string) => api.get<Registration[]>(`/tracks/${trackId}/registrations`).then(r => r.data),
  importCsv: (trackId: string, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post<CsvImportResult>(`/tracks/${trackId}/import-csv`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data)
  },
}

// 赛事
export const competitionApi = {
  list: () => api.get<Competition[]>('/competitions').then(r => r.data),
  get: (id: string) => api.get<Competition>(`/competitions/${id}`).then(r => r.data),
  create: (data: { name: string }) => api.post<Competition>('/competitions', data).then(r => r.data),
  addStage: (id: string, data: Record<string, unknown>) =>
    api.post<StageSummary>(`/competitions/${id}/stages`, data).then(r => r.data),
  openRegistration: (id: string) => api.post<Competition>(`/competitions/${id}/open-registration`).then(r => r.data),
  registerPlayer: (id: string, playerId: string) =>
    api.post<Competition>(`/competitions/${id}/register`, { playerId }).then(r => r.data),
  start: (id: string) => api.post<Competition>(`/competitions/${id}/start`).then(r => r.data),
  advance: (id: string) => api.post<Competition>(`/competitions/${id}/advance`).then(r => r.data),
  publish: (id: string) => api.post<Competition>(`/competitions/${id}/publish`).then(r => r.data),
  rankings: (id: string) => api.get<Player[]>(`/competitions/${id}/rankings`).then(r => r.data),
}

// 比赛
export const matchApi = {
  get: (id: string) => api.get<Match>(`/matches/${id}`).then(r => r.data),
  start: (id: string) => api.post<Match>(`/matches/${id}/start`).then(r => r.data),
  recordResult: (id: string, winnerId: string) =>
    api.post<Match>(`/matches/${id}/result`, { winnerId }).then(r => r.data),
}
