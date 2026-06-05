import { createRouter, createWebHistory } from 'vue-router'

// 部署到子路径时（如 /competition/），需要传入 base path
const basePath = import.meta.env.BASE_URL || '/'

const router = createRouter({
  history: createWebHistory(basePath),
  routes: [
    { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
    { path: '/venues', name: 'venues', component: () => import('../views/VenuesView.vue') },
    { path: '/players', name: 'players', component: () => import('../views/PlayersView.vue') },
    { path: '/competitions', name: 'competitions', component: () => import('../views/CompetitionsView.vue') },
    { path: '/competitions/:id', name: 'competition-detail', component: () => import('../views/CompetitionDetailView.vue') },
  ],
})

export default router
