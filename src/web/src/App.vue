<script setup>

import { ref } from "vue";
import Player from "@/component/Player.vue";

const DDV_UUID = ref("5ffd343ad0264430a78bcf4b859dedf4")
const uuids = ref([])

function getLeaderboard() {
  uuids.value = null

  fetch("/api/game/duel/stats")
      .then(data => data.json())
      .then(json => {

        let usefulShit = []

        for (let obj of json.stats) {
          usefulShit.push(obj.uuid)
        }

        uuids.value = usefulShit
      })
}

getLeaderboard()

</script>

<template>

  <a v-if="uuids == null">fetching data..</a>
  <ul v-else>
    <li v-for="uuid in uuids">
      <Player :uuid="uuid"/>
    </li>
  </ul>


</template>

<style scoped>

</style>
