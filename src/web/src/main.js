import './asset/css/main.css'

import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import ui from '@nuxt/ui/vue-plugin'
import App from './App.vue'

import Index from './page/Index.vue'
import LeaderboardPage from './page/LeaderboardPage.vue'


export const TAPPAA_MOD_DATA = {
    version: import.meta.env.VITE_MOD_VERSION_FROM_GRADLE
}

const routes = [
    { path: "/", component: Index, meta: { title: null } },

    { path: "/leaderboard", component: LeaderboardPage, meta: { title: "global leaderboard" } },
    
    { path: "/:pathMatch(.*)*", redirect: "/" } // keep last
]

const app = createApp(App)
export const router = createRouter({
    history: createWebHistory(),
    routes
})

app.use(router)
app.use(ui)

app.mount('#app')
