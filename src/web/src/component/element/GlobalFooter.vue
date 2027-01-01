<script setup lang="ts">

import { TAPPAA_MOD_DATA } from '@/main'

</script>

<template>

    <USeparator />

    <UFooter>
        <template #left>
            made in <UIcon name="tabler-flags:scotland"/> with <UIcon name="mdi:heart" class="text-red-600"/>
        </template>

        <template #right>
            <div class="inline-flex items-center gap-2">
                <p class="text-muted"> v{{ TAPPAA_MOD_DATA.version }} </p>
                <UButton icon="simple-icons:modrinth" to="https://modrinth.com/project/XuOmlpzu" variant="ghost"/>
                <UButton icon="simple-icons:kofi" to="https://ko-fi.com/diamonddevv/5/" variant="ghost"/>
                <UButton icon="simple-icons:github" to="https://github.com/diamonddevv/tappaa/" variant="ghost"/>
            </div>
        </template>

        <template #default>
            <p class="text-muted m-auto text-sm text-center">
                (C) fynn chapman (diamonddevv) {{ new Date().getFullYear() }}.
                <br>
                not an official minecraft service, not affiliated with microsoft or mojang AB.
            </p>
        </template>
    </UFooter>

</template>