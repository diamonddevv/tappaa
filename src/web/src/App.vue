<script setup lang="ts">
import { watch } from 'vue'
import { RouterView } from 'vue-router';
import { sseHandler } from '@/util/sse'
import { router } from './main';
import GlobalHeader from './component/element/GlobalHeader.vue';
import GlobalFooter from './component/element/GlobalFooter.vue';
import { playerNameFromUuid } from './util/playerutil';
import { ticksToMinsSecs } from './util/util';
import { rawTeamNameFromId } from './util/api';

function setTitle(route) {
  let metaTitle = route.meta.title
  document.title = "tappaa" + (metaTitle == null ? "" : ` | ${metaTitle}`) 
}

watch(router.currentRoute, (n, o) => setTitle(n))

setTitle(router.currentRoute.value)

sseHandler.addEventListener("tappaa:duel_notification", async event => {
  let data = JSON.parse(event.data)
  
  switch (data.type) {
    case "tappaa:player_died": {
      let playerDied: PlayerDiedDuelNotification = data
      console.log(`[${ticksToMinsSecs(playerDied.time)}] ${await playerNameFromUuid(playerDied.player)} ` 
        + (
          playerDied.killer != null 
          ? `was killed by ${await playerNameFromUuid(playerDied.killer)}` 
          : "died"
        )
      )
      break;
    }

    case "tappaa:player_used_totem": {
      let usedTotem: PlayerUsedTotemDuelNotification = data
      console.log(`[${ticksToMinsSecs(usedTotem.time)}] ${await playerNameFromUuid(usedTotem.player)} was saved by a totem`)
      break;
    }

    case "tappaa:player_eliminated": {
      let playerElim: PlayerEliminatedDuelNotification = data
      console.log(`[${ticksToMinsSecs(playerElim.time)}] ${await playerNameFromUuid(playerElim.player)} was eliminated`)
      break;
    }

    case "tappaa:team_eliminated": {
      let teamElim: TeamEliminatedDuelNotification = data
      console.log(`[${ticksToMinsSecs(teamElim.time)}] ${await rawTeamNameFromId(teamElim.team)} was eliminated`)
      break;
    }
  }

})

</script>

<template>

<UApp>
  <GlobalHeader />
  <RouterView />
  <GlobalFooter />
</UApp>

</template>