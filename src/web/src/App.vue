<script setup>

import { ref } from "vue";
import Player from "@/component/Player.vue";

const DDV_UUID = "5ffd343ad0264430a78bcf4b859dedf4"

const uuid = ref(DDV_UUID)

</script>

<template>

  <Player :uuid="uuid"/>

</template>

<style scoped>

</style>
