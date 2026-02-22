<script lang="ts">
  import { page } from '$app/stores';
  import RoomCanvas from '$lib/components/RoomCanvas.svelte';
  $: roomId = $page.params.roomId;
</script>

<svelte:head>
  <title>{roomId} – DrawTogether</title>
</svelte:head>

<RoomCanvas {roomId} />