import React, { useEffect, useRef, useState } from 'react';
import { CameraLens, DetectionSettings, VideoQuality } from '../types';
import { Icon } from '../components/Icon';
import { ToggleSwitch } from '../components/ToggleSwitch';
import { QrMatrixSvg } from '../components/QrMatrixSvg';
import { SignalingState, startCameraBroadcast } from '../lib/webrtc';
import { isSupabaseConfigured } from '../lib/supabase';

interface CameraModeScreenProps {
  onBackToMonitor: () => void;
  detection: DetectionSettings;
  onUpdateDetection: (patch: Partial<DetectionSettings>) => void;
}

export const CameraModeScreen: React.FC<CameraModeScreenProps> = ({
  onBackToMonitor,
  detection,
  onUpdateDetection,
}) => {
  const [isStreaming, setIsStreaming] = useState(false);
  const [lens, setLens] = useState<CameraLens>('belakang');
  const [quality, setQuality] = useState<VideoQuality>('720p');
  const [useRealWebcam, setUseRealWebcam] = useState(false);
  const [webcamError, setWebcamError] = useState<string | null>(null);
  const [qrCodeValue, setQrCodeValue] = useState('CBK-8492');
  const [rtcState, setRtcState] = useState<SignalingState>('idle');
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const streamRef = useRef<MediaStream | null>(null);

  const handleRegenerateQr = () => {
    const rand = Math.floor(1000 + Math.random() * 9000);
    setQrCodeValue(`CBK-${rand}`);
  };

  useEffect(() => {
    let cancelled = false;
    if ((useRealWebcam || isStreaming) && navigator.mediaDevices?.getUserMedia) {
      navigator.mediaDevices
        .getUserMedia({
          video: { facingMode: lens === 'depan' ? 'user' : 'environment' },
          audio: true,
        })
        .then((s) => {
          if (cancelled) {
            s.getTracks().forEach((t) => t.stop());
            return;
          }
          streamRef.current = s;
          if (videoRef.current) {
            videoRef.current.srcObject = s;
          }
          setUseRealWebcam(true);
          setWebcamError(null);
        })
        .catch(() => {
          setWebcamError('Izin kamera browser ditolak atau perangkat tidak tersedia.');
          setUseRealWebcam(false);
          setIsStreaming(false);
        });
    } else if (!useRealWebcam && !isStreaming && streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    return () => {
      cancelled = true;
    };
  }, [useRealWebcam, isStreaming, lens]);

  useEffect(() => {
    if (!isStreaming || !streamRef.current || !isSupabaseConfigured) {
      setRtcState('idle');
      return;
    }
    const stop = startCameraBroadcast(qrCodeValue, streamRef.current, setRtcState);
    return () => stop();
  }, [isStreaming, qrCodeValue, useRealWebcam]);

  const storagePercent = Math.min(
    100,
    Math.round((detection.storageUsedGb / detection.storageQuotaGb) * 100)
  );

  return (
    <div className="flex flex-col gap-gutter-lg">
      {/* Header row with back to Monitor */}
      <section className="flex items-center justify-between gap-gutter-sm">
        <div className="flex flex-col gap-gutter-xs">
          <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface">
            Beranda Kamera
          </h1>
          <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Mode Kamera · HP Android Bekas
          </p>
        </div>
        <button
          type="button"
          onClick={onBackToMonitor}
          className="shrink-0 inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant font-label text-label-sm text-light-on-surface dark:text-dark-on-surface"
        >
          <Icon name="swap_horiz" className="text-[16px]" />
          <span>Mode Monitor</span>
        </button>
      </section>

      {/* Local Camera Preview + Start/Stop */}
      <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant overflow-hidden flex flex-col">
        <div className="relative w-full aspect-video bg-dark-surface-container-lowest flex items-center justify-center overflow-hidden">
          {useRealWebcam ? (
            <video
              ref={videoRef}
              autoPlay
              playsInline
              muted
              className="w-full h-full object-cover"
            />
          ) : (
            <div className="flex flex-col items-center justify-center gap-gutter-sm text-dark-on-surface-variant p-gutter-md text-center">
              <Icon
                name={isStreaming ? 'sensors' : 'videocam'}
                className={`text-[36px] ${isStreaming ? 'text-success' : 'text-dark-primary'}`}
              />
              <span className="font-mono text-mono-sm text-dark-on-surface">
                {isStreaming
                  ? `SIARAN AKTIF · ${quality} · ${lens.toUpperCase()}`
                  : 'PRATINJAU KAMERA LOKAL'}
              </span>
              <button
                type="button"
                onClick={() => setUseRealWebcam(true)}
                className="px-gutter-md py-gutter-xs rounded-full bg-dark-surface-container-high border border-dark-outline-variant font-label text-label-sm text-dark-on-surface hover:bg-dark-surface-container-highest"
              >
                Aktifkan Kamera Perangkat
              </button>
              {webcamError && (
                <span className="font-body text-label-sm text-dark-error">{webcamError}</span>
              )}
            </div>
          )}

          <div className="absolute top-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between">
            <span className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/90 text-dark-on-surface border border-dark-outline-variant font-label text-label-sm">
              <span
                className={`w-1.5 h-1.5 rounded-full ${
                  isStreaming ? 'bg-success animate-pulse' : 'bg-warning'
                }`}
              />
              <span>{isStreaming ? 'ONLINE · SIAGA 24 JAM' : 'STANDBY'}</span>
            </span>
            <span className="font-mono text-mono-sm text-dark-on-surface px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/85 border border-dark-outline-variant">
              {quality}
              {isStreaming && isSupabaseConfigured
                ? ` · ${rtcState === 'connected' ? 'RTC AKTIF' : 'MENUNGGU'}`
                : ''}
            </span>
          </div>
        </div>

        {/* Status Telemetry Row */}
        <div className="p-gutter-md border-b border-light-outline-variant dark:border-dark-outline-variant grid grid-cols-3 gap-gutter-sm">
          <div className="flex items-center gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
            <Icon name="battery_charging_90" className="text-[16px]" />
            <span>94%</span>
          </div>
          <div className="flex items-center gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
            <Icon name="thermostat" className="text-[16px]" />
            <span>33°C</span>
          </div>
          <div className="flex items-center justify-end gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            <Icon name="wifi" className="text-[16px]" />
            <span>Wi-Fi</span>
          </div>
        </div>

        {/* Lens & Quality Controls */}
        <div className="p-gutter-md flex flex-col gap-gutter-md">
          <div className="grid grid-cols-2 gap-gutter-sm">
            <button
              type="button"
              onClick={() => setLens((l) => (l === 'belakang' ? 'depan' : 'belakang'))}
              className="min-h-10 px-gutter-md py-gutter-xs rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center gap-gutter-xs font-label text-label-sm text-light-on-surface dark:text-dark-on-surface"
            >
              <Icon name="flip_camera_android" className="text-[18px]" />
              <span>Lensa {lens === 'belakang' ? 'Belakang' : 'Depan'}</span>
            </button>

            <div
              role="radiogroup"
              aria-label="Kualitas siaran"
              className="grid grid-cols-3 p-1 rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant"
            >
              {(['720p', '480p', '360p'] as VideoQuality[]).map((q) => (
                <button
                  key={q}
                  type="button"
                  role="radio"
                  aria-checked={quality === q}
                  onClick={() => setQuality(q)}
                  className={`rounded-full font-mono text-mono-sm tabular-nums transition-colors duration-state-change ${
                    quality === q
                      ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                      : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                  }`}
                >
                  {q}
                </button>
              ))}
            </div>
          </div>

          <button
            type="button"
            onClick={() => setIsStreaming((s) => !s)}
            className={`w-full min-h-[44px] rounded-full px-gutter-lg py-gutter-sm flex items-center justify-center gap-gutter-sm font-label text-label-lg transition-colors duration-state-change ${
              isStreaming
                ? 'bg-dark-error-container text-dark-on-error-container border border-dark-error'
                : 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary hover:opacity-90'
            }`}
          >
            <Icon name={isStreaming ? 'stop_circle' : 'play_circle'} className="text-[20px]" />
            <span>{isStreaming ? 'Hentikan Kamera' : 'Mulai Kamera'}</span>
          </button>
        </div>
      </article>

      {/* QR Pairing Card (FR-02) */}
      <section aria-labelledby="sec-qr-pair" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-qr-pair"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Pairing QR Sekali Pakai
        </h2>
        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-md flex items-center gap-gutter-md">
          <div className="w-20 h-20 shrink-0 rounded-md bg-white p-1.5 flex items-center justify-center border border-light-outline-variant">
            <QrMatrixSvg value={qrCodeValue} size={68} />
          </div>
          <div className="flex flex-col gap-gutter-xs min-w-0 flex-1">
            <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Pindai dari HP Utama
            </span>
            <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Gunakan akun Google yang sama untuk menautkan perangkat ini.
            </p>
            <div className="flex items-center justify-between gap-gutter-sm pt-gutter-xs">
              <span className="font-mono text-mono-sm text-light-on-surface dark:text-dark-on-surface tabular-nums">
                KODE: {qrCodeValue}
              </span>
              <button
                type="button"
                onClick={handleRegenerateQr}
                className="inline-flex items-center gap-1 font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-on-surface dark:hover:text-dark-on-surface"
              >
                <Icon name="refresh" className="text-[14px]" />
                <span>Perbarui</span>
              </button>
            </div>
          </div>
        </article>
      </section>

      {/* Pengaturan Deteksi Gerak & Penyimpanan (PRD 4.4 & 7) */}
      <section aria-labelledby="sec-deteksi" className="flex flex-col gap-gutter-sm">
        <h2
          id="sec-deteksi"
          className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider"
        >
          Pengaturan Deteksi
        </h2>
        <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant divide-y divide-light-outline-variant dark:divide-dark-outline-variant">
          <div className="p-gutter-md flex items-center justify-between gap-gutter-md">
            <div className="flex flex-col gap-gutter-xs">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Deteksi Gerak On-Device
              </span>
              <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Rekam otomatis &amp; kirim notifikasi
              </span>
            </div>
            <ToggleSwitch
              checked={detection.motionEnabled}
              onChange={(next) => onUpdateDetection({ motionEnabled: next })}
              label="Deteksi Gerak On-Device"
            />
          </div>

          <div className="p-gutter-md flex flex-col gap-gutter-sm">
            <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Sensitivitas Gerakan
            </span>
            <div className="grid grid-cols-3 gap-gutter-xs p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant">
              {(['rendah', 'sedang', 'tinggi'] as const).map((level) => (
                <button
                  key={level}
                  type="button"
                  onClick={() => onUpdateDetection({ sensitivity: level })}
                  className={`px-gutter-sm py-gutter-xs rounded-full font-label text-label-sm capitalize transition-colors duration-state-change ${
                    detection.sensitivity === level
                      ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                      : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                  }`}
                >
                  {level}
                </button>
              ))}
            </div>
          </div>

          <div className="p-gutter-md flex flex-col gap-gutter-sm">
            <div className="flex items-center justify-between">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Jeda Kejadian (Cooldown)
              </span>
              <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                {detection.cooldownSeconds} dtk
              </span>
            </div>
            <div className="grid grid-cols-3 gap-gutter-xs p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant">
              {([15, 30, 60] as const).map((sec) => (
                <button
                  key={sec}
                  type="button"
                  onClick={() => onUpdateDetection({ cooldownSeconds: sec })}
                  className={`px-gutter-sm py-gutter-xs rounded-full font-mono text-mono-sm tabular-nums transition-colors duration-state-change ${
                    detection.cooldownSeconds === sec
                      ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                      : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                  }`}
                >
                  {sec} dtk
                </button>
              ))}
            </div>
          </div>

          <div className="p-gutter-md flex flex-col gap-gutter-sm">
            <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Hasil Rekam Otomatis
            </span>
            <div className="grid grid-cols-2 gap-gutter-xs p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant">
              <button
                type="button"
                onClick={() => onUpdateDetection({ captureFormat: 'video' })}
                className={`px-gutter-sm py-gutter-xs rounded-full font-label text-label-sm transition-colors duration-state-change ${
                  detection.captureFormat === 'video'
                    ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                    : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                }`}
              >
                Video Bersuara
              </button>
              <button
                type="button"
                onClick={() => onUpdateDetection({ captureFormat: 'photo' })}
                className={`px-gutter-sm py-gutter-xs rounded-full font-label text-label-sm transition-colors duration-state-change ${
                  detection.captureFormat === 'photo'
                    ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                    : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                }`}
              >
                Foto HD
              </button>
            </div>
          </div>

          {/* Local Storage Quota */}
          <div className="p-gutter-md flex flex-col gap-gutter-xs">
            <div className="flex items-center justify-between">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Kuota Memori Lokal
              </span>
              <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                {detection.storageUsedGb.toFixed(1)} / {detection.storageQuotaGb.toFixed(1)} GB
              </span>
            </div>
            <div className="w-full h-1.5 rounded-full bg-light-surface-container-highest dark:bg-dark-surface-container-highest overflow-hidden">
              <div
                className="h-full rounded-full bg-light-primary dark:bg-dark-primary"
                style={{ width: `${storagePercent}%` }}
              />
            </div>
            <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Rekaman terlama dihapus otomatis saat kuota penuh
            </span>
          </div>
        </article>
      </section>
    </div>
  );
};
