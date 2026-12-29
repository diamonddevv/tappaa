<script setup lang="ts">
import PlayerHeadImg from '@/component/player/PlayerHeadImg.vue';
import { ref } from 'vue';
import { TAPPAA_MOD_DATA } from '@/main';
import { onlinePlayerUuids } from '@/util/api';

const hero_links = [
    {
        label: "Leaderboard",
        icon: "material-symbols-light:leaderboard",
        to: "/leaderboard"
    }
]

const online = ref([])
onlinePlayerUuids().then(uuids => online.value = uuids)

</script>


<template>

    <UPageHero :links="hero_links">

        <template #title>
            <img src="/tappaa.png" class="rounded-2xl m-auto" />
            <p>tappaa</p>
        </template>

        <template #description>
            <p>v{{ TAPPAA_MOD_DATA.version }}</p>
        </template>

    </UPageHero>

    <UPageSection title="Online Players" class="-mt-40">
        <template #body>
            <ul class="m-auto">
                <li v-for="uuid in online"> <Player :uuid="uuid"/> </li>
            </ul>
        </template>
    </UPageSection>

</template>