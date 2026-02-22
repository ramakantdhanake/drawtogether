<script lang="ts">
  import { goto } from '$app/navigation';
  import { auth } from '$lib/auth';
  import { onMount } from 'svelte';

  let roomInput = '';
  let user = $auth;

  onMount(() => {
    const unsub = auth.subscribe(u => (user = u));
    return unsub;
  });

  function createRoom() {
    const id = Math.random().toString(36).substring(2, 10);
    goto(`/canvas/${id}`);
  }

  function joinRoom() {
    const id = roomInput.trim();
    if (id) goto(`/canvas/${id}`);
  }

  function signout() {
    auth.signout();
    user = null;
  }
</script>

<svelte:head>
  <title>DrawTogether – Collaborative Whiteboard</title>
</svelte:head>

<div class="page">
  <div class="grid-bg" aria-hidden="true"></div>

  <!-- Glow orbs -->
  <div class="orb orb-1" aria-hidden="true"></div>
  <div class="orb orb-2" aria-hidden="true"></div>

  <!-- Nav -->
  <header>
    <nav>
      <div class="logo">
        <span class="logo-icon">✦</span>
        DrawTogether
      </div>
      <div class="nav-right">
        {#if user}
          <span class="nav-email">{user.email}</span>
          <button class="btn-ghost" on:click={signout}>Sign out</button>
        {:else}
          <a href="/signin" class="btn-ghost">Sign in</a>
          <a href="/signup" class="btn-outline-nav">Sign up</a>
        {/if}
      </div>
    </nav>
  </header>

  <!-- Hero -->
  <main>
    <section class="hero">
      <div class="badge">⚡ Real-time collaboration</div>
      <h1>
        Draw together,<br />
        <span class="gradient-text">create anything.</span>
      </h1>
      <p class="subtitle">
        An infinite canvas for your team. Sketch diagrams, brainstorm ideas,<br />
        and collaborate in real-time — no friction, no setup needed.
      </p>

      <div class="cta-group">
        <button class="btn-primary" on:click={createRoom}>
          Create new canvas
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <path d="M5 12h14M12 5l7 7-7 7"/>
          </svg>
        </button>

        <div class="join-group">
          <input
            type="text"
            bind:value={roomInput}
            placeholder="Enter room ID…"
            on:keydown={(e) => e.key === 'Enter' && joinRoom()}
          />
          <button class="btn-secondary" on:click={joinRoom}>Join room</button>
        </div>
      </div>
    </section>

    <!-- Canvas preview mockup -->
    <div class="canvas-preview" aria-hidden="true">
      <div class="preview-bar">
        <span class="dot red"></span>
        <span class="dot yellow"></span>
        <span class="dot green"></span>
        <span class="preview-title">canvas · room-abc123</span>
      </div>
      <div class="preview-body">
        <svg width="100%" height="100%" viewBox="0 0 600 300">
          <rect x="40" y="40" width="150" height="80" rx="4"
            stroke="#a78bfa" stroke-width="2" fill="none" opacity="0.8"/>
          <circle cx="340" cy="120" r="55"
            stroke="#60a5fa" stroke-width="2" fill="none" opacity="0.7"/>
          <path d="M250 200 Q310 140 370 190 Q420 230 480 170"
            stroke="#34d399" stroke-width="2" fill="none" opacity="0.6" stroke-linecap="round"/>
          <rect x="420" y="50" width="120" height="60" rx="4"
            stroke="#f472b6" stroke-width="2" fill="none" opacity="0.7"/>
          <!-- Cursors -->
          <g opacity="0.9">
            <polygon points="120,180 128,196 132,190 140,198 136,204 128,196 124,202" 
              fill="#a78bfa" />
            <text x="145" y="200" fill="#a78bfa" font-size="11" font-family="monospace">Alice</text>
          </g>
          <g opacity="0.8">
            <polygon points="320,60 328,76 332,70 340,78 336,84 328,76 324,82" 
              fill="#60a5fa" />
            <text x="345" y="80" fill="#60a5fa" font-size="11" font-family="monospace">Bob</text>
          </g>
        </svg>
        <!-- Toolbar mockup -->
        <div class="preview-toolbar">
          <div class="tool-icon active">✏️</div>
          <div class="tool-icon">▭</div>
          <div class="tool-icon">○</div>
        </div>
      </div>
    </div>

    <!-- Features -->
    <section class="features">
      <div class="feature">
        <div class="feature-icon">⚡</div>
        <h3>Real-time sync</h3>
        <p>Every stroke appears instantly for all collaborators via WebSocket + STOMP.</p>
      </div>
      <div class="feature">
        <div class="feature-icon">🎨</div>
        <h3>3 Drawing tools</h3>
        <p>Freehand pencil, rectangles, and circles. Simple and fast.</p>
      </div>
      <div class="feature">
        <div class="feature-icon">💾</div>
        <h3>Auto-saved</h3>
        <p>Every shape is saved to PostgreSQL. Reload and your canvas is still there.</p>
      </div>
      <div class="feature">
        <div class="feature-icon">🔗</div>
        <h3>Shareable rooms</h3>
        <p>Share any room ID or URL and anyone with an account can jump in instantly.</p>
      </div>
    </section>
  </main>

  <footer>
    <p>Built with SvelteKit + Spring Boot + PostgreSQL + STOMP WebSocket</p>
  </footer>
</div>

<style>
  .page {
    min-height: 100vh;
    position: relative;
    overflow-x: hidden;
  }

  .grid-bg {
    position: fixed; inset: 0;
    background-image:
      linear-gradient(rgba(167,139,250,0.04) 1px, transparent 1px),
      linear-gradient(90deg, rgba(167,139,250,0.04) 1px, transparent 1px);
    background-size: 52px 52px;
    pointer-events: none; z-index: 0;
  }

  .orb {
    position: fixed; border-radius: 50%;
    filter: blur(90px); pointer-events: none; z-index: 0;
  }
  .orb-1 {
    width: 500px; height: 500px;
    background: rgba(124,58,237,0.12);
    top: -100px; left: -100px;
  }
  .orb-2 {
    width: 400px; height: 400px;
    background: rgba(96,165,250,0.08);
    bottom: 0; right: -100px;
  }

  header {
    position: relative; z-index: 10;
    padding: 20px 40px;
    border-bottom: 1px solid rgba(255,255,255,0.06);
  }
  nav {
    max-width: 1100px; margin: 0 auto;
    display: flex; align-items: center; justify-content: space-between;
  }
  .logo {
    font-size: 18px; font-weight: 800;
    color: #f3f4f6; letter-spacing: -0.5px;
    display: flex; align-items: center; gap: 8px;
  }
  .logo-icon { color: #a78bfa; font-size: 20px; }

  .nav-right { display: flex; align-items: center; gap: 12px; }
  .nav-email {
    font-size: 13px; color: #6b7280;
    font-family: 'Space Mono', monospace;
  }
  .btn-ghost {
    background: none; border: none;
    color: #9ca3af; font-size: 14px; font-weight: 600;
    padding: 7px 14px; border-radius: 8px;
    transition: color 0.15s, background 0.15s;
  }
  .btn-ghost:hover { color: #f3f4f6; background: rgba(255,255,255,0.05); }
  .btn-outline-nav {
    border: 1px solid rgba(167,139,250,0.4);
    color: #a78bfa; font-size: 14px; font-weight: 600;
    padding: 7px 16px; border-radius: 8px;
    transition: all 0.15s;
  }
  .btn-outline-nav:hover { background: rgba(167,139,250,0.1); }

  main {
    position: relative; z-index: 1;
    max-width: 1100px; margin: 0 auto;
    padding: 80px 40px 60px;
  }

  .hero { text-align: center; margin-bottom: 60px; }

  .badge {
    display: inline-flex; align-items: center; gap: 6px;
    background: rgba(167,139,250,0.12);
    border: 1px solid rgba(167,139,250,0.3);
    color: #a78bfa; border-radius: 999px;
    padding: 5px 16px; font-size: 12px; font-weight: 700;
    letter-spacing: 0.5px; text-transform: uppercase;
    margin-bottom: 28px;
  }

  h1 {
    font-size: clamp(44px, 7vw, 76px);
    font-weight: 800; line-height: 1.05;
    letter-spacing: -2px; margin-bottom: 20px;
  }
  .gradient-text {
    background: linear-gradient(135deg, #a78bfa 0%, #60a5fa 100%);
    -webkit-background-clip: text; -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  .subtitle {
    color: #6b7280; font-size: 16px; line-height: 1.7;
    font-family: 'Space Mono', monospace;
    margin-bottom: 48px;
  }

  .cta-group {
    display: flex; flex-direction: column;
    align-items: center; gap: 16px;
  }

  .btn-primary {
    background: #7c3aed; color: white; border: none;
    border-radius: 12px; padding: 14px 32px;
    font-size: 16px; font-weight: 700;
    display: flex; align-items: center; gap: 10px;
    transition: all 0.2s;
  }
  .btn-primary:hover {
    background: #6d28d9;
    box-shadow: 0 0 40px rgba(124,58,237,0.5);
    transform: translateY(-2px);
  }

  .join-group {
    display: flex; gap: 8px; align-items: center;
  }
  .join-group input {
    background: rgba(255,255,255,0.05);
    border: 1px solid rgba(255,255,255,0.1);
    border-radius: 10px; padding: 12px 18px;
    font-size: 14px; color: #f3f4f6; outline: none;
    font-family: 'Space Mono', monospace; width: 220px;
    transition: border-color 0.15s;
  }
  .join-group input::placeholder { color: #4b5563; }
  .join-group input:focus { border-color: rgba(167,139,250,0.5); }

  .btn-secondary {
    background: rgba(167,139,250,0.1);
    border: 1px solid rgba(167,139,250,0.3);
    color: #a78bfa; border-radius: 10px;
    padding: 12px 22px; font-size: 14px; font-weight: 700;
    transition: all 0.15s;
  }
  .btn-secondary:hover { background: rgba(167,139,250,0.2); }

  /* Canvas preview mockup */
  .canvas-preview {
    border: 1px solid rgba(255,255,255,0.08);
    border-radius: 16px; overflow: hidden;
    margin-bottom: 80px;
    box-shadow: 0 30px 80px rgba(0,0,0,0.5);
  }
  .preview-bar {
    background: rgba(20,20,30,0.95);
    padding: 12px 16px;
    display: flex; align-items: center; gap: 8px;
    border-bottom: 1px solid rgba(255,255,255,0.06);
  }
  .dot {
    width: 12px; height: 12px; border-radius: 50%;
  }
  .dot.red    { background: #ef4444; }
  .dot.yellow { background: #f59e0b; }
  .dot.green  { background: #10b981; }
  .preview-title {
    margin-left: 8px; font-size: 12px;
    color: #6b7280; font-family: 'Space Mono', monospace;
  }
  .preview-body {
    background: #0d0d12; height: 300px; position: relative;
  }
  .preview-toolbar {
    position: absolute; left: 16px; top: 50%;
    transform: translateY(-50%);
    background: rgba(20,20,30,0.9);
    border: 1px solid rgba(167,139,250,0.2);
    border-radius: 12px; padding: 8px;
    display: flex; flex-direction: column; gap: 4px;
  }
  .tool-icon {
    width: 36px; height: 36px; border-radius: 8px;
    display: flex; align-items: center; justify-content: center;
    font-size: 16px; cursor: pointer;
    transition: background 0.15s;
  }
  .tool-icon.active {
    background: rgba(167,139,250,0.2);
    border: 1px solid rgba(167,139,250,0.4);
  }

  .features {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 20px; margin-bottom: 60px;
  }
  .feature {
    background: rgba(20,20,30,0.6);
    border: 1px solid rgba(255,255,255,0.07);
    border-radius: 16px; padding: 28px;
    transition: border-color 0.2s, transform 0.2s;
  }
  .feature:hover {
    border-color: rgba(167,139,250,0.3);
    transform: translateY(-3px);
  }
  .feature-icon { font-size: 28px; margin-bottom: 14px; }
  .feature h3 {
    font-size: 16px; font-weight: 700;
    color: #f3f4f6; margin-bottom: 8px;
  }
  .feature p {
    font-size: 13px; color: #6b7280;
    line-height: 1.7; font-family: 'Space Mono', monospace;
  }

  footer {
    position: relative; z-index: 1;
    text-align: center; padding: 32px;
    border-top: 1px solid rgba(255,255,255,0.06);
    color: #374151; font-size: 12px;
    font-family: 'Space Mono', monospace;
  }
</style>