<script lang="ts">
  import { onMount, onDestroy } from 'svelte';
  import { Game } from '$lib/draw/Game';
  import type { Tool, SocketLike } from '$lib/draw/Game';

  export let roomId: string;
  export let socket: SocketLike;

  let canvasEl: HTMLCanvasElement;
  let game: Game;
  let selectedTool: Tool = 'rect';

  const tools: { id: Tool; label: string; icon: string }[] = [
    { id: 'pencil', label: 'Pencil',    icon: '✏️' },
    { id: 'rect',   label: 'Rectangle', icon: '▭'  },
    { id: 'circle', label: 'Circle',    icon: '○'  },
  ];

  function setTool(t: Tool) {
    selectedTool = t;
    game?.setTool(t);
  }

  function clearCanvas() {
    if (confirm('Clear the entire canvas for everyone?')) {
      game?.clearCanvas(true);
    }
  }

  onMount(() => {
    canvasEl.width  = window.innerWidth;
    canvasEl.height = window.innerHeight;
    game = new Game(canvasEl, roomId, socket);
    game.setTool(selectedTool);

    const resize = () => {
      canvasEl.width  = window.innerWidth;
      canvasEl.height = window.innerHeight;
      game?.clearCanvas();
    };
    window.addEventListener('resize', resize);
    return () => window.removeEventListener('resize', resize);
  });

  onDestroy(() => game?.destroy());
</script>

<div class="wrapper">
  <canvas bind:this={canvasEl}></canvas>

  <!-- Toolbar -->
  <aside class="toolbar">
    {#each tools as t}
      <button
        class="tool-btn"
        class:active={selectedTool === t.id}
        on:click={() => setTool(t.id)}
        title={t.label}
      >
        {t.icon}
      </button>
    {/each}

    <div class="divider"></div>

    <button class="tool-btn danger" on:click={clearCanvas} title="Clear canvas">
      🗑️
    </button>
  </aside>

  <!-- Room badge -->
  <div class="room-badge">
    <span class="dot-live"></span>
    Room: <strong>{roomId}</strong>
  </div>

  <!-- Back button -->
  <a href="/" class="back-btn" title="Back to home">
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
      <path d="M19 12H5M12 5l-7 7 7 7"/>
    </svg>
    Home
  </a>
</div>

<style>
  .wrapper {
    position: relative;
    width: 100vw; height: 100vh;
    overflow: hidden; background: #0d0d12;
  }

  canvas {
    display: block; cursor: crosshair;
  }

  .toolbar {
    position: fixed; top: 50%; left: 16px;
    transform: translateY(-50%);
    background: rgba(15,15,22,0.92);
    border: 1px solid rgba(167,139,250,0.2);
    border-radius: 16px; padding: 10px 8px;
    display: flex; flex-direction: column; gap: 6px;
    backdrop-filter: blur(16px);
    box-shadow: 0 8px 40px rgba(0,0,0,0.5);
  }

  .tool-btn {
    width: 44px; height: 44px; border-radius: 10px;
    border: 1px solid transparent;
    background: transparent; color: #6b7280;
    font-size: 18px;
    display: flex; align-items: center; justify-content: center;
    cursor: pointer; transition: all 0.15s;
  }
  .tool-btn:hover {
    background: rgba(167,139,250,0.1);
    color: #a78bfa;
  }
  .tool-btn.active {
    background: rgba(167,139,250,0.2);
    border-color: rgba(167,139,250,0.5);
    color: #a78bfa;
    box-shadow: 0 0 16px rgba(167,139,250,0.2);
  }
  .tool-btn.danger:hover {
    background: rgba(239,68,68,0.1);
    color: #f87171;
    border-color: rgba(239,68,68,0.3);
  }

  .divider {
    height: 1px;
    background: rgba(255,255,255,0.08);
    margin: 2px 0;
  }

  .room-badge {
    position: fixed; bottom: 16px; right: 16px;
    background: rgba(15,15,22,0.9);
    border: 1px solid rgba(167,139,250,0.2);
    border-radius: 10px; padding: 8px 14px;
    font-size: 12px; color: #6b7280;
    font-family: 'Space Mono', monospace;
    display: flex; align-items: center; gap: 8px;
    backdrop-filter: blur(12px);
  }
  .room-badge strong { color: #a78bfa; }
  .dot-live {
    width: 7px; height: 7px; border-radius: 50%;
    background: #10b981;
    box-shadow: 0 0 6px #10b981;
    animation: pulse 2s ease-in-out infinite;
  }
  @keyframes pulse {
    0%, 100% { opacity: 1; }
    50% { opacity: 0.4; }
  }

  .back-btn {
    position: fixed; top: 16px; left: 80px;
    background: rgba(15,15,22,0.9);
    border: 1px solid rgba(255,255,255,0.08);
    border-radius: 10px; padding: 8px 14px;
    font-size: 13px; color: #6b7280; font-weight: 600;
    display: flex; align-items: center; gap: 6px;
    backdrop-filter: blur(12px);
    transition: all 0.15s;
  }
  .back-btn:hover { color: #f3f4f6; border-color: rgba(255,255,255,0.15); }
</style>