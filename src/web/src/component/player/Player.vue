<script setup>

import { ref } from "vue"
import { playerNameFromUuid, getOrCachePlayerMugImg } from "@/util/playerutil.js"
import PlayerHeadImg from "@/component/player/PlayerHeadImg.vue";

const props = defineProps({
  uuid: String
})

const name = ref("")

playerNameFromUuid(props.uuid).then(v => {
  name.value = v
})

</script>

<template>

  <!-- dont render a player if their name comes up empty.
  this means the player's account doesnt exist, so theyre
  probably using a cracked client. -->

  <span v-if="name" class="inline-flex items-center gap-1">
    <PlayerHeadImg :uuid="props.uuid" :size="16"/> {{ name }}
  </span>
</template>