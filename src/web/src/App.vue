<script setup lang="ts">
import { watch } from 'vue'
import { RouterView } from 'vue-router';
import { sseHandler } from '@/util/sse'
import { router } from './main';
import GlobalHeader from './component/element/GlobalHeader.vue';
import GlobalFooter from './component/element/GlobalFooter.vue';
import { playerNameFromUuid } from './util/playerutil';
import { ticksToMinsSecs } from './util/util';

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