<script setup lang="ts">

import { ref } from "vue";
import { getOrCachePlayerMugImg } from "@/util/playerutil";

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