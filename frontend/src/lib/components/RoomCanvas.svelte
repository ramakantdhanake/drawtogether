<script lang="ts">
  import { onMount, onDestroy } from 'svelte';
  import { goto } from '$app/navigation';
  import { WS_URL } from '$lib/config';
  import { auth } from '$lib/auth';
  import Canvas from '$lib/components/Canvas.svelte';
  import type { SocketLike } from '$lib/draw/Game';

  export let roomId: string;

  let status: 'checking-auth' | 'connecting' | 'connected' | 'error' = 'checking-auth';
  let errorMsg = '';
  let fakeSocket: SocketLike | null = null;
  let stompClient: any = null;

  onMount(async () => {
    // Auth guard
    const user = $auth;
    if (!user) {
      goto('/signin');
      return;
    }

    status = 'connecting';

    const SockJS = (await import('sockjs-client')).default;
    const { Client } = await import('@stomp/stompjs');

    const client = new Client({
      webSocketFactory: () => new SockJS(`${WS_URL}/ws`),
      connectHeaders: { Authorization: `Bearer ${user.token}` },
      reconnectDelay: 5000,

      onConnect: () => {
        stompClient = client;

        const sock: SocketLike = {
          onmessage: null,
          send: (data: string) => {
            const parsed = JSON.parse(data);
            client.publish({
              destination: '/app/draw',
              body: JSON.stringify({
                type: parsed.type ?? 'chat',
                message: parsed.message ?? null,
                roomId: parsed.roomId
              })
            });
          }
        };

        // Subscribe to room topic
        client.subscribe(`/topic/${roomId}`, (msg) => {
          if (sock.onmessage) {
            sock.onmessage({ data: msg.body });
          }
        });

        // Join room
        client.publish({
          destination: '/app/join',
          body: JSON.stringify({ type: 'join', roomId })
        });

        fakeSocket = sock;
        status = 'connected';
      },

      onDisconnect: () => {
        if (status === 'connected') status = 'error';
        errorMsg = 'Disconnected from server.';
      },

      onStompError: (frame) => {
        status = 'error';
        errorMsg = frame.headers['message'] ?? 'Failed to connect to WebSocket server.';
      }
    });

    client.activate();
  });

  onDestroy(() => {
    stompClient?.deactivate();
  });
</script>

{#if status === 'checking-auth' || status === 'connecting'}
  <div class="status-screen">
    <div class="spinner-ring"></div>
    <p>
      {status === 'checking-auth' ? 'Checking authentication…' : `Connecting to room `}
      {#if status === 'connecting'}
        <strong>{roomId}</strong>
      {/if}
    </p>
  </div>

{:else if status === 'error'}
  <div class="status-screen error">
    <div class="error-icon">⚠️</div>
    <p>{errorMsg}</p>
    <div class="error-actions">
      <a href="/">← Back to home</a>
      <button on:click={() => window.location.reload()}>Retry</button>
    </div>
  </div>

{:else if status === 'connected' && fakeSocket}
  <Canvas {roomId} socket={fakeSocket} />
{/if}

<style>
  .status-screen {
    min-height: 100vh; background: #0d0d12;
    display: flex; flex-direction: column;
    align-items: center; justify-content: center; gap: 20px;
  }
  .status-screen p {
    color: #9ca3af; font-size: 14px;
    font-family: 'Space Mono', monospace;
  }
  .status-screen p strong { color: #a78bfa; }
  .status-screen.error { gap: 16px; }

  .spinner-ring {
    width: 44px; height: 44px;
    border: 3px solid rgba(167,139,250,0.15);
    border-top-color: #a78bfa; border-radius: 50%;
    animation: spin 0.9s linear infinite;
  }
  @keyframes spin { to { transform: rotate(360deg); } }

  .error-icon { font-size: 40px; }
  .error-actions {
    display: flex; gap: 12px; align-items: center;
    margin-top: 8px;
  }
  .error-actions a, .error-actions button {
    padding: 8px 18px; border-radius: 8px;
    font-size: 13px; font-weight: 600;
    font-family: 'Syne', sans-serif;
  }
  .error-actions a {
    color: #a78bfa;
    border: 1px solid rgba(167,139,250,0.3);
  }
  .error-actions button {
    background: #7c3aed; color: white; border: none;
    cursor: pointer;
  }
</style>