import React, { useState } from 'react';
import { signInWithEmail, signUpWithEmail } from '../lib/supabase';

export const AuthScreen: React.FC = () => {
  const [mode, setMode] = useState<'login' | 'signup'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [infoMsg, setInfoMsg] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    setInfoMsg(null);

    const cleanEmail = email.trim();
    if (!cleanEmail || password.length < 6) {
      setErrorMsg('Masukkan email yang valid dan kata sandi minimal 6 karakter.');
      return;
    }

    setLoading(true);
    if (mode === 'login') {
      const { error } = await signInWithEmail(cleanEmail, password);
      if (error) setErrorMsg(error);
    } else {
      const { error, needsConfirmation } = await signUpWithEmail(cleanEmail, password);
      if (error) {
        setErrorMsg(error);
      } else if (needsConfirmation) {
        setInfoMsg('Pendaftaran berhasil. Periksa email Anda untuk konfirmasi lalu masuk.');
        setMode('login');
      }
    }
    setLoading(false);
  };

  return (
    <div className="min-h-screen w-full max-w-[390px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col justify-center px-page-margin py-gutter-xl border-x border-light-outline-variant/30 dark:border-dark-outline-variant/30">
      <div className="flex flex-col gap-gutter-lg">
        {/* Brand Header */}
        <div className="flex items-center gap-gutter-sm">
          <div className="w-11 h-11 rounded-md overflow-hidden bg-dark-surface-container-lowest border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center">
            <img
              src={`${import.meta.env.BASE_URL}logo-ranu-camera.jpg`}
              alt="Logo Ranu Camera"
              className="w-full h-full object-cover"
            />
          </div>
          <div className="flex flex-col">
            <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface">
              Ranu Camera
            </h1>
            <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              AKSES KELUARGA · SUPABASE AUTH
            </span>
          </div>
        </div>

        {/* Mode Switcher */}
        <div
          role="tablist"
          aria-label="Pilih masuk atau daftar"
          className="grid grid-cols-2 p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant"
        >
          <button
            type="button"
            role="tab"
            aria-selected={mode === 'login'}
            onClick={() => {
              setMode('login');
              setErrorMsg(null);
            }}
            className={`px-gutter-md py-gutter-xs rounded-full font-label text-label-lg transition-colors duration-state-change ${
              mode === 'login'
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
            }`}
          >
            Masuk
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={mode === 'signup'}
            onClick={() => {
              setMode('signup');
              setErrorMsg(null);
            }}
            className={`px-gutter-md py-gutter-xs rounded-full font-label text-label-lg transition-colors duration-state-change ${
              mode === 'signup'
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
            }`}
          >
            Daftar Akun
          </button>
        </div>

        {/* Form Card */}
        <form
          onSubmit={handleSubmit}
          className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg flex flex-col gap-gutter-md"
        >
          <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
            {mode === 'login'
              ? 'Masuk untuk memantau kamera rumah dan rekaman bersama keluarga.'
              : 'Buat akun baru untuk HP anggota keluarga atau perangkat kamera.'}
          </p>

          <label className="flex flex-col gap-gutter-xs">
            <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Email
            </span>
            <input
              type="email"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="nama@email.com"
              className="w-full rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant px-gutter-md py-gutter-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:outline-none focus:ring-2 focus:ring-dark-outline"
            />
          </label>

          <label className="flex flex-col gap-gutter-xs">
            <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Kata Sandi
            </span>
            <input
              type="password"
              required
              minLength={6}
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Minimal 6 karakter"
              className="w-full rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant px-gutter-md py-gutter-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:outline-none focus:ring-2 focus:ring-dark-outline"
            />
          </label>

          {errorMsg && (
            <div className="rounded-md bg-dark-error-container/80 border border-dark-error px-gutter-md py-gutter-sm">
              <p className="font-body text-body-md text-dark-on-error-container">{errorMsg}</p>
            </div>
          )}

          {infoMsg && (
            <div className="rounded-md bg-light-surface-container-high dark:bg-dark-surface-container-high border border-success/50 px-gutter-md py-gutter-sm">
              <p className="font-body text-body-md text-light-on-surface dark:text-dark-on-surface">
                {infoMsg}
              </p>
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full min-h-[44px] rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-label text-label-lg transition-opacity duration-state-change hover:opacity-90 disabled:opacity-60"
          >
            {loading
              ? 'Memproses...'
              : mode === 'login'
                ? 'Masuk ke CamBekas'
                : 'Buat Akun Baru'}
          </button>
        </form>
      </div>
    </div>
  );
};
