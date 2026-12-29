<script setup lang="ts">
import { TAPPAA_MOD_DATA } from '@/main';

console.log(TAPPAA_MOD_DATA.version)

</script>


<template>

    <UPageHero>

        <template #title>
            <img src="/tappaa.png" class="rounded-2xl m-auto" />
            <p>tappaa</p>
        </template>

        <template #description>
            <p>version: {{ TAPPAA_MOD_DATA.version }}</p>
        </template>

    </UPageHero>

</template>