<script setup lang="ts">

import { ref, h } from "vue";
import Player from "@/component/player/Player.vue";
import { endpoint_DuelStatsArr, fetchTappaaApi } from "@/util/api";
import { playerNameFromUuid } from "@/util/playerutil";

const COLUMNS = ref([
    {
        accessorKey: "rank",
        header: "Rank",
        meta: {
            class: { td: "text-primary text-lg font-bold" }
        }
    },
    {
        accessorKey: "uuid",
        header: "Player",
        cell: (row) => h(Player, { uuid: row.getValue('uuid') })
    },
    {
        accessorKey: "kills",
        header: "Kills",
    },
    {
        accessorKey: "deaths",
        header: "Deaths",
    },
    {
        accessorKey: "totem_pops",
        header: "Totem Pops",
    },
    {
        accessorKey: "wins",
        header: "Wins",
    },
    {
        accessorKey: "games_played",
        header: "Games Played",
    }
])

const VISIBILITY = ref({
    sortCol: false,
})

const DATA = ref([])


function stat_comparator(a, b) {
    const numCompare = (a, b) => a > b ? -1 : (a == b ? 0 : 1)

    let kdr1 = (a.kills + a.deaths) != 0 ? (a.kills / (a.kills + a.deaths)) : 0
    let kdr2 = (b.kills + b.deaths) != 0 ? (b.kills / (b.kills + b.deaths)) : 0

    let kdrComp = numCompare(kdr1, kdr2)
    if (kdrComp != 0) return kdrComp;
    else numCompare(a.totemPops, b.totemPops)
}

async function apifetch() {
    fetchTappaaApi(endpoint_DuelStatsArr())
    .then(d => d.stats)
    .then(async (stats: JsonDuelStat[]) => {
        let badUuids = []
        for (let stat of stats) {
            await playerNameFromUuid(stat.uuid).then(name => {
                if (name == null) {
                    badUuids.push(stat.uuid)
                }
            })
        }
        return stats.filter(stat => !badUuids.includes(stat.uuid))
    })
    .then(stats => {
        DATA.value = stats
            .sort(stat_comparator)
            .map((s, idx) => ({ ...s, rank: idx + 1 }))
    })
}

setInterval(apifetch, 1000)

</script>

<template>
    <div class="md:pl-25 md:pr-25 md:pb-20">
        
    <UPageSection title="Duels Leaderboard">
        <template #headline>
            <div class="flex justify-center">
                <UBadge label="Live" size="lg" />
            </div>
        </template>
    </UPageSection>

    <UTable :data="DATA" :columns="COLUMNS" v-model:column-visibility="VISIBILITY">
        <template #empty>
            <p class="text-muted">No data!</p>
        </template>

        <template #loading>
            <p class="text-muted">Loading data..</p>
        </template>
    </UTable>

    
    </div>
</template>
