<script setup lang="ts">

import { ref } from "vue"
import { playerNameFromUuid, getOrCachePlayerMugImg } from "@/util/playerutil"
import PlayerHeadImg from "@/component/player/PlayerHeadImg.vue";
import { getMcColor } from "@/util/mccolor";

const props = defineProps({
  uuid: String,
  teamInfo: Object
})

const name = ref()

const teamIcon = ref()
const teamColor = ref()

playerNameFromUuid(props.uuid).then(v => {
  name.value = v
})


if (props.teamInfo) {

  teamIcon.value = props.teamInfo.icon || "material-symbols-light:square"
  teamColor.value = getMcColor(props.teamInfo.color)

}

</script>

<template>

  <!-- dont render a player if their name comes up empty.
  this means the player's account doesnt exist, so theyre
  probably using a cracked client. -->

  <span v-if="name" class="inline-flex items-center gap-1">
    <PlayerHeadImg :uuid="props.uuid" :size="16"/>
    <p class="team-colored-playername">{{ name }}</p>
    <UIcon v-if="teamInfo" class="team-colored-playername" :name="teamIcon" />
  </span>
</template>

<style scoped>

.team-colored-playername {
  color: v-bind(teamColor);
}

</style>