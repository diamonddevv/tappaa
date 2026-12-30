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

const online = ref([])
setInterval(() => {

    onlinePlayerUuids()
    .then(async uuids => {
        let data = []

        for (let uuid of uuids) {

            let { team, teamId } = await playerInfo(uuid).then(async p => {
                let team = await groupTeamInfo(p.team)
                let teamId = p.team
                return { team, teamId }
            })

            let color = team.text_color
            let webIcon = team.web_icon || "material-symbols-light:square"

            let obj = { uuid: uuid, key: `${uuid}:${teamId}`, teamInfo: { icon: webIcon, color: color } }

            data.push(obj)
        }

        online.value = data
    })
    
}, 1000)

</script>


<template>

    <UPageHero :links="hero_links" class="-mt-20">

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

    <UPageSection title="Online Players" class="-mt-20 sm:-mt-40">
        <template #description>
            <ul>
                <li v-for="playerData in online"> <Player :key="playerData.key" :uuid="playerData.uuid" :team-info="playerData.teamInfo"/> </li>
            </ul>
        </template>
    </UPageSection>

</template>