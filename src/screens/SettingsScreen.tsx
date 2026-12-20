import React, { useState } from 'react';
import { SystemSettings, VideoQuality } from '../types';
import { Icon } from '../components/Icon';
import { ToggleSwitch } from '../components/ToggleSwitch';

interface SettingsScreenProps {
  settings: SystemSettings;
  userEmail?: string | null;
  onUpdateSettings: (patch: Partial<SystemSettings>) => void;
  onUnlinkDevice: () => void;
  onSignOut?: () => void;
}

export const SettingsScreen: React.FC<SettingsScreenProps> = ({
  settings,
  userEmail,
  onUpdateSettings,
  onUnlinkDevice,
  onSignOut,
}) => {
  const [confirmUnlink, setConfirmUnlink] = useState(false);
  const displayEmail = userEmail || settings.googleEmail;
  const initialLetter = displayEmail.charAt(0).toUpperCase() || 'U';

  return (
    <div className="flex flex-col gap-gutter-lg">
      {/* Page Title */}
      <section className="flex flex-col gap-gutter-xs">
        <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface text-balance">
          Pengaturan Perangkat
        </h1>
        <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
          Konfigurasi sistem untuk Mode Monitor &amp; Mode Kamera
        </p>
      </section>

      {/* Section 1: Akun & Google Drive */}
      <section aria-labelledby="sec-akun" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-akun"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Akun &amp; Penyimpanan
        </h2>

        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant divide-y divide-light-outline-variant dark:divide-dark-outline-variant">
          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex items-center gap-gutter-sm min-w-0">
              <div className="w-10 h-10 shrink-0 rounded-full bg-light-surface-container-highest dark:bg-dark-surface-container-highest border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center">
                <span className="font-headline text-title-md text-light-on-surface dark:text-dark-on-surface">
                  {initialLetter}
                </span>
              </div>
              <div className="flex flex-col min-w-0">
                <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                  Akun Terdaftar
                </span>
                <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant truncate">
                  {displayEmail}
                </span>
              </div>
            </div>
            <span
              role="status"
              className="shrink-0 inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-light-surface-container-highest dark:bg-dark-surface-container-highest text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant font-label text-label-sm"
            >
              <span className="inline-block w-1.5 h-1.5 rounded-full bg-success" aria-hidden="true" />
              <span>Aktif</span>
            </span>
          </div>

          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Simpan ke Google Drive
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Unggah klip gerak otomatis (Wi-Fi saja)
              </span>
            </div>
            <ToggleSwitch
              checked={settings.driveAutoUpload}
              onChange={(next) => onUpdateSettings({ driveAutoUpload: next })}
              label="Simpan ke Google Drive"
            />
          </div>
        </article>
      </section>

      {/* Section 2: Kualitas Video & Jaringan */}
      <section aria-labelledby="sec-video" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-video"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Video &amp; Jaringan
        </h2>

        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant divide-y divide-light-outline-variant dark:divide-dark-outline-variant">
          <div className="p-gutter-md flex flex-col gap-gutter-sm">
            <div className="flex items-center justify-between gap-gutter-sm">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Kualitas Live View
              </span>
              <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                H.264 HW
              </span>
            </div>
            <div
              role="radiogroup"
              aria-label="Pilih resolusi video"
              className="grid grid-cols-3 gap-gutter-xs p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant"
            >
              {(['720p', '480p', '360p'] as VideoQuality[]).map((q) => {
                const active = settings.videoQuality === q;
                return (
                  <button
                    key={q}
                    type="button"
                    role="radio"
                    aria-checked={active}
                    onClick={() => onUpdateSettings({ videoQuality: q })}
                    className={`px-gutter-sm py-gutter-xs rounded-full font-mono text-mono-sm tabular-nums transition-colors duration-state-change ${
                      active
                        ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                        : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                    }`}
                  >
                    {q}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Mode Hemat Data
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Turun otomatis ke 480p di jaringan 4G/5G
              </span>
            </div>
            <ToggleSwitch
              checked={settings.dataSaver}
              onChange={(next) => onUpdateSettings({ dataSaver: next })}
              label="Mode Hemat Data"
            />
          </div>
        </article>
      </section>

      {/* Section 3: Daya & Keandalan 24 Jam */}
      <section aria-labelledby="sec-daya" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-daya"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Daya &amp; Keandalan 24 Jam
        </h2>

        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant divide-y divide-light-outline-variant dark:divide-dark-outline-variant">
          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Mode Hemat Baterai
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Matikan layar HP bekas saat merekam
              </span>
            </div>
            <ToggleSwitch
              checked={settings.batterySaver}
              onChange={(next) => onUpdateSettings({ batterySaver: next })}
              label="Mode Hemat Baterai"
            />
          </div>

          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Peringatan Suhu Tinggi
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Kirim peringatan bila suhu melebihi 42°C
              </span>
            </div>
            <ToggleSwitch
              checked={settings.thermalAlert}
              onChange={(next) => onUpdateSettings({ thermalAlert: next })}
              label="Peringatan Suhu Tinggi"
            />
          </div>

          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Mulai Otomatis &amp; Pulih
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Aktif kembali setelah HP menyala ulang
              </span>
            </div>
            <ToggleSwitch
              checked={settings.autoStartBoot}
              onChange={(next) => onUpdateSettings({ autoStartBoot: next })}
              label="Mulai Otomatis dan Pulih"
            />
          </div>
        </article>
      </section>

      {/* Section 4: Notifikasi, Integrasi & Tampilan */}
      <section aria-labelledby="sec-integrasi" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-integrasi"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Notifikasi &amp; Integrasi
        </h2>

        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant divide-y divide-light-outline-variant dark:divide-dark-outline-variant">
          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Notifikasi Deteksi Gerak
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Jeda antar-notifikasi 30 detik
              </span>
            </div>
            <ToggleSwitch
              checked={settings.motionNotifications}
              onChange={(next) => onUpdateSettings({ motionNotifications: next })}
              label="Notifikasi Deteksi Gerak"
            />
          </div>

          <div className="p-gutter-md flex flex-col gap-gutter-sm">
            <div className="flex items-center justify-between gap-gutter-md">
              <div className="flex flex-col gap-gutter-xs">
                <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                  Server RTSP Lokal
                </span>
                <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                  Port {settings.rtspPort} · Wajib kata sandi
                </span>
              </div>
              <ToggleSwitch
                checked={settings.rtspEnabled}
                onChange={(next) => onUpdateSettings({ rtspEnabled: next })}
                label="Server RTSP Lokal"
              />
            </div>

            {settings.rtspEnabled && (
              <div className="rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col gap-gutter-xs">
                <span className="font-mono text-mono-sm text-light-on-surface dark:text-dark-on-surface">
                  rtsp://192.168.1.42:{settings.rtspPort}/live
                </span>
                <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  User: cambekas · Pass: ••••••••
                </span>
              </div>
            )}
          </div>

          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Tema Obsidian Gelap
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Mode gelap kontras rendah untuk malam hari
              </span>
            </div>
            <ToggleSwitch
              checked={settings.theme === 'dark'}
              onChange={(next) => onUpdateSettings({ theme: next ? 'dark' : 'light' })}
              label="Tema Obsidian Gelap"
            />
          </div>
        </article>
      </section>

      {/* Isolated Destructive Actions */}
      <section className="pt-gutter-xs pb-gutter-md flex flex-col gap-gutter-sm">
        {onSignOut && (
          <button
            type="button"
            onClick={onSignOut}
            className="w-full inline-flex items-center justify-center gap-gutter-sm px-gutter-lg py-gutter-sm min-h-[44px] rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface font-label text-label-lg transition-colors duration-state-change ease-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high"
          >
            <Icon name="logout" className="text-[18px]" />
            <span>Keluar Akun</span>
          </button>
        )}
        {!confirmUnlink ? (
          <button
            type="button"
            onClick={() => setConfirmUnlink(true)}
            className="w-full inline-flex items-center justify-center gap-gutter-sm px-gutter-lg py-gutter-sm min-h-[44px] rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant text-light-error dark:text-dark-error font-label text-label-lg transition-colors duration-state-change ease-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high"
          >
            <Icon name="link_off" className="text-[18px]" />
            <span>Putuskan Tautan Perangkat</span>
          </button>
        ) : (
          <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-error dark:border-dark-error p-gutter-md flex flex-col gap-gutter-sm">
            <p className="font-body text-body-md text-light-on-surface dark:text-dark-on-surface">
              Putuskan tautan kamera terakhir dari akun ini?
            </p>
            <div className="grid grid-cols-2 gap-gutter-sm">
              <button
                type="button"
                onClick={() => setConfirmUnlink(false)}
                className="min-h-10 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high font-label text-label-sm text-light-on-surface dark:text-dark-on-surface"
              >
                Batal
              </button>
              <button
                type="button"
                onClick={() => {
                  setConfirmUnlink(false);
                  onUnlinkDevice();
                }}
                className="min-h-10 rounded-full bg-dark-error-container text-dark-on-error-container font-label text-label-sm"
              >
                Ya, Putuskan
              </button>
            </div>
          </div>
        )}
      </section>
    </div>
  );
};
