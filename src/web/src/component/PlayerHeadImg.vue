<script setup>

import { ref } from "vue";
import { getOrCachePlayerMugImg } from "@/playerutil.js";

const props = defineProps({
  uuid: String,
  size: Number
})

const img = ref()
getOrCachePlayerMugImg(props.uuid, props.size).then(v => {
  img.value = v;
})

</script>

<template>
  <img :src="img">
</template>

<style scoped>

</style>