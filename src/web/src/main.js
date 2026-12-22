import './asset/css/main.css'

import { createApp } from 'vue'
import { createMemoryHistory, createRouter } from 'vue-router'
import ui from '@nuxt/ui/vue-plugin'
import App from './App.vue'

import LeaderboardPage from './page/LeaderboardPage.vue'

const routes = [
    { path: "/", component: LeaderboardPage }
]

const app = createApp(App)
export const router = createRouter({
    history: createMemoryHistory(),
    routes
})

app.use(router)
app.use(ui)

app.mount('#app')
