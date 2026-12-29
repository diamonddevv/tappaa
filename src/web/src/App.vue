<script setup>
import { watch } from 'vue'
import { RouterView } from 'vue-router';
import { sseHandler } from '@/util/sse'
import { router } from './main';

function setTitle(route) {
  let metaTitle = route.meta.title
  document.title = "tappaa" + (metaTitle == null ? "" : ` | ${metaTitle}`) 
}

watch(router.currentRoute, (n, o) => setTitle(n))

setTitle(router.currentRoute.value)

</script>

<template>

<UApp>
  <RouterView />
</UApp>

</template>