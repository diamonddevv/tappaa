<script setup>

import { ref, h } from "vue";
import Player from "@/component/player/Player.vue";

const COLUMNS = ref([
    {
        accessorKey: "uuid",
        header: "Player",
        cell: (row) => h(Player, { uuid: row.getValue('uuid') })
    },
    {
        accessorKey: "kills",
        header: "Kills",
        enableSorting: true
    }
])

const SORTING = ref([
    {
        id: "kills",
        desc: true
    }
])

const DATA = ref([
    {
        uuid: "diamonddev__",
        kills: 10,
    },
    {
        uuid: "I_am_Booster",
        kills: 1
    },
    {
        uuid: "Full_Copper",
        kills: 3
    },
    {
        uuid: "DrNec",
        kills: 0
    }
])

</script>

<template>
    <div class="pl-25 pr-25 pb-20">
        
    <UPageSection title="Duels Leaderboard">
        <template #headline>
            <div class="flex justify-center">
                <UBadge label="Live" size="lg" />
            </div>
        </template>
    </UPageSection>

    <UTable :data="DATA" :columns="COLUMNS" v-model:sorting="SORTING">
        <template #empty>
            <p class="text-muted">No data!</p>
        </template>

        <template #loading>
            <p class="text-muted">Loading data..</p>
        </template>
    </UTable>

    
    </div>
</template>
