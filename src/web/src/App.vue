<script setup lang="ts">
import { watch } from 'vue'
import { RouterView } from 'vue-router';
import { sseHandler } from '@/util/sse'
import { router } from './main';
import GlobalHeader from './component/element/GlobalHeader.vue';
import GlobalFooter from './component/element/GlobalFooter.vue';

function setTitle(route) {
  let metaTitle = route.meta.title
  document.title = "tappaa" + (metaTitle == null ? "" : ` | ${metaTitle}`) 
}

watch(router.currentRoute, (n, o) => setTitle(n))

setTitle(router.currentRoute.value)

</script>

<template>

<UApp>
  <GlobalHeader />
  <RouterView />
  <GlobalFooter />
</UApp>

</template>