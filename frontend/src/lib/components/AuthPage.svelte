<script lang="ts">
  import { goto } from '$app/navigation';
  import { auth } from '$lib/auth';

  export let isSignin: boolean = true;

  let email = '';
  let password = '';
  let loading = false;
  let error = '';

  async function submit() {
    if (!email || !password) { error = 'Please fill in all fields.'; return; }
    loading = true; error = '';
    try {
      if (isSignin) {
        await auth.signin(email, password);
      } else {
        await auth.signup(email, password);
      }
      goto('/');
    } catch (e: any) {
      error = e?.response?.data?.message ?? 'Something went wrong. Please try again.';
    } finally {
      loading = false;
    }
  }
</script>

<div class="page">
  <div class="card">
    <a href="/" class="back-link">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M19 12H5M12 5l-7 7 7 7"/>
      </svg>
      Back to home
    </a>

    <div class="logo">✦</div>
    <h1>{isSignin ? 'Welcome back' : 'Create account'}</h1>
    <p class="sub">{isSignin ? 'Sign in to your canvas' : 'Join and start drawing'}</p>

    {#if error}
      <div class="error">{error}</div>
    {/if}

    <div class="form">
      <label for="email">Email</label>
      <input id="email" type="email" bind:value={email} placeholder="you@example.com" autocomplete="email"/>

      <label for="password">Password</label>
      <input
        id="password" type="password" bind:value={password}
        placeholder="••••••••"
        autocomplete={isSignin ? 'current-password' : 'new-password'}
        on:keydown={(e) => e.key === 'Enter' && submit()}
      />

      <button class="btn-submit" on:click={submit} disabled={loading}>
        {#if loading}
          <span class="spinner"></span>
        {:else}
          {isSignin ? 'Sign in' : 'Create account'}
        {/if}
      </button>
    </div>

    <p class="switch">
      {isSignin ? "Don't have an account?" : 'Already have an account?'}
      <a href={isSignin ? '/signup' : '/signin'}>
        {isSignin ? 'Sign up' : 'Sign in'}
      </a>
    </p>
  </div>
</div>

<style>
  .page {
    min-height: 100vh; background: #0d0d12;
    display: flex; align-items: center; justify-content: center;
    padding: 24px;
  }
  .card {
    width: 100%; max-width: 420px;
    background: rgba(18,18,28,0.95);
    border: 1px solid rgba(167,139,250,0.15);
    border-radius: 24px; padding: 44px;
    box-shadow: 0 30px 80px rgba(0,0,0,0.6);
  }
  .back-link {
    display: inline-flex; align-items: center; gap: 6px;
    color: #6b7280; font-size: 13px;
    font-family: 'Space Mono', monospace;
    margin-bottom: 32px;
    transition: color 0.15s;
  }
  .back-link:hover { color: #a78bfa; }

  .logo { font-size: 32px; color: #a78bfa; text-align: center; margin-bottom: 16px; }
  h1 {
    font-size: 26px; font-weight: 800;
    text-align: center; letter-spacing: -0.5px;
    margin-bottom: 6px;
  }
  .sub {
    color: #6b7280; font-size: 14px; text-align: center;
    font-family: 'Space Mono', monospace; margin-bottom: 32px;
  }

  .error {
    background: rgba(239,68,68,0.1);
    border: 1px solid rgba(239,68,68,0.3);
    color: #f87171; border-radius: 10px;
    padding: 10px 14px; font-size: 13px;
    margin-bottom: 20px;
  }

  .form {
    display: flex; flex-direction: column; gap: 10px;
  }
  label {
    font-size: 12px; font-weight: 600;
    color: #9ca3af; letter-spacing: 0.5px;
    text-transform: uppercase; margin-top: 6px;
  }
  input {
    background: rgba(255,255,255,0.04);
    border: 1px solid rgba(255,255,255,0.08);
    border-radius: 10px; padding: 12px 16px;
    font-size: 14px; color: #f3f4f6; outline: none;
    transition: border-color 0.15s, box-shadow 0.15s;
  }
  input::placeholder { color: #374151; }
  input:focus {
    border-color: rgba(167,139,250,0.5);
    box-shadow: 0 0 0 3px rgba(167,139,250,0.1);
  }

  .btn-submit {
    margin-top: 10px; background: #7c3aed; color: white;
    border: none; border-radius: 12px; padding: 14px;
    font-size: 15px; font-weight: 700;
    display: flex; align-items: center; justify-content: center;
    min-height: 50px; transition: all 0.15s;
  }
  .btn-submit:hover:not(:disabled) {
    background: #6d28d9;
    box-shadow: 0 0 30px rgba(124,58,237,0.4);
  }
  .btn-submit:disabled { opacity: 0.6; cursor: not-allowed; }

  .spinner {
    width: 18px; height: 18px;
    border: 2px solid rgba(255,255,255,0.3);
    border-top-color: white; border-radius: 50%;
    animation: spin 0.7s linear infinite;
  }
  @keyframes spin { to { transform: rotate(360deg); } }

  .switch {
    margin-top: 24px; text-align: center;
    font-size: 13px; color: #6b7280;
    font-family: 'Space Mono', monospace;
  }
  .switch a { color: #a78bfa; font-weight: 700; }
  .switch a:hover { text-decoration: underline; }
</style>