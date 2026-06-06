import { createRouter, createWebHistory } from 'vue-router'

const basePath = import.meta.env.BASE_URL || '/'

const router = createRouter({
  history: createWebHistory(basePath),
  routes: [
    { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
    { path: '/showcase', name: 'showcase', component: () => import('../views/CompetitionShowcaseView.vue') },
    { path: '/apply', name: 'apply', component: () => import('../views/ApplicationView.vue') },
    { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
    { path: '/venues', name: 'venues', component: () => import('../views/VenuesView.vue'), meta: { requiresAuth: true } },
    { path: '/players', name: 'players', component: () => import('../views/PlayersView.vue'), meta: { requiresAuth: true } },
    { path: '/competitions', name: 'competitions', component: () => import('../views/CompetitionsView.vue'), meta: { requiresAuth: true } },
    { path: '/competitions/:id', name: 'competition-detail', component: () => import('../views/CompetitionDetailView.vue'), meta: { requiresAuth: true } },
    { path: '/admin/applications', name: 'admin-applications', component: () => import('../views/ApplicationsReviewView.vue'), meta: { requiresAdmin: true } },
  ],
})

router.beforeEach((to, _from, next) => {
  const credential = localStorage.getItem('credential')

  if (to.meta.requiresAdmin) {
    if (!credential) {
      return next({ name: 'login', query: { redirect: to.fullPath } })
    }
    // 管理员验证在页面加载后通过 auth store 做更精确判断
    return next()
  }

  if (to.meta.requiresAuth && !credential) {
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }

  next()
})

export default router
