<script setup>

import { ref } from "vue"
import { playerNameFromUuid, getOrCachePlayerMugImg } from "@/playerutil.js"

const props = defineProps({
  uuid: String
})

const img = ref()
const name = ref("")

getOrCachePlayerMugImg(props.uuid, 16).then(v => {
  img.value = v;
})

playerNameFromUuid(props.uuid).then(v => {
  name.value = v
})

</script>

<template>
  <img :src="img"> {{ name }}
</template>