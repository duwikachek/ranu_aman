import React, { useEffect, useRef, useState } from 'react';
import { CameraDevice, VideoQuality } from '../types';
import { Icon } from '../components/Icon';
import { SimulatedFeed } from '../components/SimulatedFeed';
import { SignalingState, startMonitorViewer } from '../lib/webrtc';
import { isSupabaseConfigured } from '../lib/supabase';

interface LiveViewScreenProps {
  cameras: CameraDevice[];
  selectedCameraId: string;
  onSelectCamera: (id: string) => void;
  onUpdateCamera: (id: string, patch: Partial<CameraDevice>) => void;
  onCapturePhoto: (camera: CameraDevice) => void;
  onSaveRecording: (camera: CameraDevice, durationSec: number) => void;
}

export const LiveViewScreen: React.FC<LiveViewScreenProps> = ({
  cameras,
  selectedCameraId,
  onSelectCamera,
  onUpdateCamera,
  onCapturePhoto,
  onSaveRecording,
}) => {
  const camera = cameras.find((c) => c.id === selectedCameraId) ?? cameras[0];
  const [isTalking, setIsTalking] = useState(false);
  const [isRecording, setIsRecording] = useState(false);
  const [recordSeconds, setRecordSeconds] = useState(0);
  const [shutterFlash, setShutterFlash] = useState(false);
  const [clockText, setClockText] = useState('14:32:08 WIB');
  const [remoteStream, setRemoteStream] = useState<MediaStream | null>(null);
  const [rtcState, setRtcState] = useState<SignalingState>('idle');
  const remoteVideoRef = useRef<HTMLVideoElement | null>(null);

  // Connect WebRTC viewer via Supabase Realtime Broadcast
  useEffect(() => {
    if (!camera || !isSupabaseConfigured) {
      setRemoteStream(null);
      setRtcState('idle');
      return;
    }
    const stop = startMonitorViewer(
      camera.id,
      (stream) => setRemoteStream(stream),
      setRtcState
    );
    return () => {
      stop();
      setRemoteStream(null);
    };
  }, [camera?.id]);

  useEffect(() => {
    if (remoteVideoRef.current && remoteStream) {
      remoteVideoRef.current.srcObject = remoteStream;
    }
  }, [remoteStream]);

  // Update simulated live clock every second
  useEffect(() => {
    const updateClock = () => {
      const now = new Date();
      const hh = String(now.getHours()).padStart(2, '0');
      const mm = String(now.getMinutes()).padStart(2, '0');
      const ss = String(now.getSeconds()).padStart(2, '0');
      setClockText(`${hh}:${mm}:${ss} WIB`);
    };
    updateClock();
    const timer = setInterval(updateClock, 1000);
    return () => clearInterval(timer);
  }, []);

  // Recording timer
  useEffect(() => {
    if (!isRecording) return;
    const timer = setInterval(() => {
      setRecordSeconds((s) => s + 1);
    }, 1000);
    return () => clearInterval(timer);
  }, [isRecording]);

  if (!camera) {
    return (
      <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg text-center">
        <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
          Belum ada kamera. Tekan Pindai QR di kanan atas untuk menautkan kamera.
        </p>
      </div>
    );
  }

  const handleToggleRecord = () => {
    if (isRecording) {
      onSaveRecording(camera, Math.max(recordSeconds, 5));
      setIsRecording(false);
      setRecordSeconds(0);
    } else {
      setRecordSeconds(0);
      setIsRecording(true);
    }
  };

  const handlePhoto = () => {
    setShutterFlash(true);
    setTimeout(() => setShutterFlash(false), 180);
    onCapturePhoto(camera);
  };

  const formatTimer = (sec: number) => {
    const m = String(Math.floor(sec / 60)).padStart(2, '0');
    const s = String(sec % 60).padStart(2, '0');
    return `${m}:${s}`;
  };

  return (
    <div className="flex flex-col gap-gutter-md">
      {/* Camera Switcher Pills */}
      <div
        role="tablist"
        aria-label="Pilih kamera live"
        className="flex items-center gap-gutter-xs overflow-x-auto no-scrollbar pb-gutter-xs"
      >
        {cameras.map((cam) => {
          const active = cam.id === camera.id;
          return (
            <button
              key={cam.id}
              type="button"
              role="tab"
              aria-selected={active}
              onClick={() => onSelectCamera(cam.id)}
              className={`shrink-0 inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs rounded-full font-label text-label-sm transition-colors duration-state-change ${
                active
                  ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                  : 'bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface-variant dark:text-dark-on-surface-variant'
              }`}
            >
              <span
                className={`w-1.5 h-1.5 rounded-full ${
                  cam.status === 'offline'
                    ? 'bg-dark-error'
                    : cam.lowLightEnabled
                      ? 'bg-warning'
                      : 'bg-success'
                }`}
              />
              <span>{cam.name}</span>
            </button>
          );
        })}
      </div>

      {/* Main 720p Live Viewport */}
      <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant overflow-hidden flex flex-col">
        <div className="relative w-full aspect-video bg-dark-surface-container-lowest overflow-hidden">
          {remoteStream && rtcState === 'connected' ? (
            <video
              ref={remoteVideoRef}
              autoPlay
              playsInline
              muted={!camera.audioEnabled}
              style={{ transform: `scale(${camera.zoom})` }}
              className="w-full h-full object-cover transition-transform duration-150 ease-out"
            />
          ) : (
            <SimulatedFeed
              src={camera.previewImage}
              alt={`Live view ${camera.name}`}
              zoom={camera.zoom}
              lowLight={camera.lowLightEnabled}
              flashlight={camera.flashlightEnabled}
              isOffline={camera.status === 'offline'}
              showReticle
            />
          )}

          {shutterFlash && (
            <div className="pointer-events-none absolute inset-0 bg-white/75 transition-opacity duration-150" />
          )}

          {/* Top Live Telemetry */}
          <div className="absolute top-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between gap-gutter-sm">
            <div className="flex items-center gap-gutter-xs">
              <button
                type="button"
                onClick={() => {
                  const order: VideoQuality[] = ['720p', '480p', '360p'];
                  const next = order[(order.indexOf(camera.quality) + 1) % order.length];
                  onUpdateCamera(camera.id, { quality: next });
                }}
                title="Ketuk untuk ganti resolusi"
                className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/90 text-dark-on-surface border border-dark-outline-variant font-label text-label-sm"
              >
                <span className="w-1.5 h-1.5 rounded-full bg-success animate-pulse" />
                <span>LIVE {camera.quality}</span>
              </button>
              {isTalking && (
                <span className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-success text-black font-label text-label-sm">
                  <Icon name="graphic_eq" className="text-[14px]" />
                  <span>BICARA</span>
                </span>
              )}
              {isRecording && (
                <span className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-dark-error-container text-dark-on-error-container font-mono text-mono-sm tabular-nums">
                  <span className="w-1.5 h-1.5 rounded-full bg-dark-error animate-pulse" />
                  <span>REC {formatTimer(recordSeconds)}</span>
                </span>
              )}
            </div>
            <span className="font-mono text-mono-sm text-dark-on-surface tabular-nums px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/85 border border-dark-outline-variant">
              {clockText}
            </span>
          </div>

          {/* Bottom Lens & Latency Info */}
          <div className="absolute bottom-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between gap-gutter-sm">
            <span className="font-mono text-mono-sm text-dark-on-surface-variant tabular-nums">
              {camera.deviceModel} · Lensa {camera.lens === 'belakang' ? 'Belakang' : 'Depan'}
            </span>
            <span className="font-mono text-mono-sm text-dark-on-surface tabular-nums">
              {camera.zoom.toFixed(1)}x · 42 ms
            </span>
          </div>
        </div>

        {/* Digital Zoom Slider (FR-11) */}
        <div className="p-gutter-md border-b border-light-outline-variant dark:border-dark-outline-variant flex items-center gap-gutter-sm">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant shrink-0">
            Zoom
          </span>
          <button
            type="button"
            aria-label="Perkecil zoom"
            onClick={() => onUpdateCamera(camera.id, { zoom: Math.max(1, +(camera.zoom - 0.5).toFixed(1)) })}
            className="w-7 h-7 shrink-0 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center text-light-on-surface dark:text-dark-on-surface"
          >
            <Icon name="remove" className="text-[16px]" />
          </button>
          <input
            type="range"
            min="1"
            max="4"
            step="0.1"
            value={camera.zoom}
            aria-label="Zoom digital"
            onChange={(e) => onUpdateCamera(camera.id, { zoom: parseFloat(e.target.value) })}
            className="cam-slider flex-1 bg-light-surface-container-highest dark:bg-dark-surface-container-highest"
          />
          <button
            type="button"
            aria-label="Perbesar zoom"
            onClick={() => onUpdateCamera(camera.id, { zoom: Math.min(4, +(camera.zoom + 0.5).toFixed(1)) })}
            className="w-7 h-7 shrink-0 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center text-light-on-surface dark:text-dark-on-surface"
          >
            <Icon name="add" className="text-[16px]" />
          </button>
          <span className="font-mono text-mono-sm text-light-on-surface dark:text-dark-on-surface tabular-nums w-9 text-right">
            {camera.zoom.toFixed(1)}x
          </span>
        </div>

        {/* Quick Camera Controls (FR-10, FR-13, FR-14, FR-21) */}
        <div className="p-gutter-md grid grid-cols-4 gap-gutter-xs">
          <button
            type="button"
            onClick={() =>
              onUpdateCamera(camera.id, {
                lens: camera.lens === 'belakang' ? 'depan' : 'belakang',
              })
            }
            className="flex flex-col items-center justify-center gap-gutter-xs py-gutter-sm rounded-md bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface transition-colors duration-state-change hover:bg-light-surface-container-highest dark:hover:bg-dark-surface-container-highest"
          >
            <Icon name="flip_camera_android" className="text-[20px]" />
            <span className="font-label text-label-sm">
              {camera.lens === 'belakang' ? 'Belakang' : 'Depan'}
            </span>
          </button>

          <button
            type="button"
            aria-pressed={camera.flashlightEnabled}
            onClick={() =>
              onUpdateCamera(camera.id, { flashlightEnabled: !camera.flashlightEnabled })
            }
            className={`flex flex-col items-center justify-center gap-gutter-xs py-gutter-sm rounded-md border transition-colors duration-state-change ${
              camera.flashlightEnabled
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary border-transparent'
                : 'bg-light-surface-container-high dark:bg-dark-surface-container-high border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface'
            }`}
          >
            <Icon name={camera.flashlightEnabled ? 'flashlight_on' : 'flashlight_off'} className="text-[20px]" />
            <span className="font-label text-label-sm">Senter</span>
          </button>

          <button
            type="button"
            aria-pressed={camera.lowLightEnabled}
            onClick={() =>
              onUpdateCamera(camera.id, { lowLightEnabled: !camera.lowLightEnabled })
            }
            className={`flex flex-col items-center justify-center gap-gutter-xs py-gutter-sm rounded-md border transition-colors duration-state-change ${
              camera.lowLightEnabled
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary border-transparent'
                : 'bg-light-surface-container-high dark:bg-dark-surface-container-high border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface'
            }`}
          >
            <Icon name="nightlight" className="text-[20px]" />
            <span className="font-label text-label-sm">Malam</span>
          </button>

          <button
            type="button"
            aria-pressed={camera.audioEnabled}
            onClick={() => onUpdateCamera(camera.id, { audioEnabled: !camera.audioEnabled })}
            className={`flex flex-col items-center justify-center gap-gutter-xs py-gutter-sm rounded-md border transition-colors duration-state-change ${
              camera.audioEnabled
                ? 'bg-light-surface-container-high dark:bg-dark-surface-container-high border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface'
                : 'bg-light-surface-container-low dark:bg-dark-surface-container-low border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface-variant dark:text-dark-on-surface-variant opacity-75'
            }`}
          >
            <Icon name={camera.audioEnabled ? 'volume_up' : 'volume_off'} className="text-[20px]" />
            <span className="font-label text-label-sm">
              {camera.audioEnabled ? 'Audio' : 'Bisu'}
            </span>
          </button>
        </div>
      </article>

      {/* Walkie-Talkie Push-to-Talk & Manual Capture (FR-20, FR-35) */}
      <section className="flex flex-col gap-gutter-sm">
        <button
          type="button"
          onPointerDown={() => setIsTalking(true)}
          onPointerUp={() => setIsTalking(false)}
          onPointerLeave={() => setIsTalking(false)}
          onPointerCancel={() => setIsTalking(false)}
          className={`w-full min-h-[56px] rounded-full px-gutter-lg py-gutter-md flex items-center justify-center gap-gutter-sm font-label text-label-lg transition-all duration-state-change select-none ${
            isTalking
              ? 'bg-success text-black scale-[0.98]'
              : 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary hover:opacity-90'
          }`}
        >
          <Icon name={isTalking ? 'graphic_eq' : 'mic'} className="text-[22px]" />
          <span>{isTalking ? 'Berbicara ke Kamera...' : 'Tahan untuk Bicara'}</span>
        </button>

        <div className="grid grid-cols-2 gap-gutter-sm">
          <button
            type="button"
            onClick={handleToggleRecord}
            className={`min-h-[44px] rounded-full px-gutter-md py-gutter-sm border flex items-center justify-center gap-gutter-xs font-label text-label-sm transition-colors duration-state-change ${
              isRecording
                ? 'bg-dark-error-container border-dark-error text-dark-on-error-container'
                : 'bg-light-surface-container dark:bg-dark-surface-container border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high'
            }`}
          >
            <Icon name={isRecording ? 'stop_circle' : 'fiber_manual_record'} className="text-[18px]" />
            <span>{isRecording ? `Simpan (${formatTimer(recordSeconds)})` : 'Rekam Manual'}</span>
          </button>

          <button
            type="button"
            onClick={handlePhoto}
            className="min-h-[44px] rounded-full px-gutter-md py-gutter-sm bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface flex items-center justify-center gap-gutter-xs font-label text-label-sm transition-colors duration-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high"
          >
            <Icon name="photo_camera" className="text-[18px]" />
            <span>Foto HD</span>
          </button>
        </div>
      </section>

      {/* Telemetry Strip */}
      <section className="grid grid-cols-3 gap-gutter-sm">
        <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Baterai
          </span>
          <span className="font-mono text-title-md text-light-on-surface dark:text-dark-on-surface tabular-nums">
            {camera.battery}%
          </span>
        </div>
        <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Suhu
          </span>
          <span className="font-mono text-title-md text-light-on-surface dark:text-dark-on-surface tabular-nums">
            {camera.temperature}°C
          </span>
        </div>
        <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Jaringan
          </span>
          <span className="font-mono text-title-md text-light-on-surface dark:text-dark-on-surface truncate">
            {camera.networkLabel}
          </span>
        </div>
      </section>
    </div>
  );
};
