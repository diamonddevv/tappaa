<script setup>

import { ref } from "vue"
import { playerNameFromUuid, getOrCachePlayerMugImg } from "@/playerutil.js"
import PlayerHeadImg from "@/component/PlayerHeadImg.vue";

const props = defineProps({
  uuid: String
})

const name = ref("")

playerNameFromUuid(props.uuid).then(v => {
  name.value = v
})

</script>

<template>
  <PlayerHeadImg :uuid="props.uuid" :size="16"/> {{ name }}
</template>