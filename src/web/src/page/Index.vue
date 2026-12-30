<script setup lang="ts">
import { ref } from 'vue';
import { groupTeamInfo, onlinePlayerUuids, playerInfo } from '@/util/api';
import Player from '@/component/player/Player.vue';

const hero_links = [
    {
        label: "Leaderboard",
        icon: "material-symbols-light:leaderboard",
        to: "/leaderboard"
    },
    {
        label: "wiki",
        icon: "material-symbols-light:book",
        to: "https://diamonddevv.github.io/project/tappaa",
        color: "secondary"
    }
]

const nav_links = [
    {
        label: "Groups",
        icon: "material-symbols-light:group"
    },
    {
        label: "Duels",
        icon: "material-symbols-light:swords"
    },
    {
        label: "Recent",
        icon: "material-symbols-light:history"
    },
]

const online = ref([])
setInterval(() => {

    onlinePlayerUuids()
    .then(async uuids => {
        let data = []

        for (let uuid of uuids) {

            let { team, teamId } = await playerInfo(uuid).then(async p => {
                if (p.team) {
                    let team = await groupTeamInfo(p.team)
                    let teamId = p.team
                    return { team, teamId }
                } else {
                    return { team: null, teamId: "no_team" }
                }
            })

            let color = team ? team.text_color : null
            let webIcon = team ? (team.web_icon || "material-symbols-light:square") : null

            let obj = { uuid: uuid, key: `${uuid}:${teamId}`, teamInfo: team ? { icon: webIcon, color: color } : null }

            data.push(obj)
        }

        online.value = data
    })
    
}, 1000)

</script>


<template>

    <UPageHero :links="hero_links" class="-mt-20" :ui="{footer: '-mb-20 sm:-mb-35'}">

        <template #title>
            <div>
                <img src="/tappaa.png" class="rounded-2xl m-auto ring-4" />
                <p>tappaa</p>
            </div>
        </template>

        <template #description>
            <p> server dashboard </p>
        </template>

    </UPageHero>

    <UContainer class="h-10">
        <UNavigationMenu :items="nav_links" class="w-full justify-center" />
    </UContainer>


    <UPageSection title="Online Players" :ui="{title: '-mt-10 sm:-mt-20', description: '-mb-20'}">
        <template #description>
            <ul>
                <li v-for="playerData in online"> <Player :key="playerData.key" :uuid="playerData.uuid" :team-info="playerData.teamInfo"/> </li>
            </ul>
        </template>
    </UPageSection>

</template>