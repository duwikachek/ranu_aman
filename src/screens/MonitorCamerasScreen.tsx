import React, { useState } from 'react';
import { AppMode, CameraDevice } from '../types';
import { Icon } from '../components/Icon';
import { SimulatedFeed } from '../components/SimulatedFeed';

interface MonitorCamerasScreenProps {
  appMode: AppMode;
  onChangeMode: (mode: AppMode) => void;
  cameras: CameraDevice[];
  onSelectCamera: (cameraId: string) => void;
  onOpenCameraHome: () => void;
  dataSaver: boolean;
}

export const MonitorCamerasScreen: React.FC<MonitorCamerasScreenProps> = ({
  appMode,
  onChangeMode,
  cameras,
  onSelectCamera,
  onOpenCameraHome,
  dataSaver,
}) => {
  const [layoutMode, setLayoutMode] = useState<'list' | 'grid'>('list');
  const activeCount = cameras.filter((c) => c.status !== 'offline').length;

  return (
    <div className="flex flex-col gap-gutter-lg">
      {/* Mode Switcher (Mode Monitor / Mode Kamera) */}
      <section aria-label="Pemilih mode perangkat" className="flex flex-col gap-gutter-sm">
        <div
          role="tablist"
          aria-label="Mode aplikasi"
          className="grid grid-cols-2 p-gutter-xs rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant"
        >
          <button
            type="button"
            role="tab"
            aria-selected={appMode === 'monitor'}
            onClick={() => onChangeMode('monitor')}
            className={`px-gutter-md py-gutter-xs rounded-full font-label text-label-lg transition-colors duration-state-change ease-state-change ${
              appMode === 'monitor'
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-on-surface dark:hover:text-dark-on-surface'
            }`}
          >
            Mode Monitor
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={appMode === 'kamera'}
            onClick={() => onChangeMode('kamera')}
            className={`px-gutter-md py-gutter-xs rounded-full font-label text-label-lg transition-colors duration-state-change ease-state-change ${
              appMode === 'kamera'
                ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-on-surface dark:hover:text-dark-on-surface'
            }`}
          >
            Mode Kamera
          </button>
        </div>

        {appMode === 'monitor' ? (
          <div className="pt-gutter-md flex flex-col gap-gutter-md">
            {/* Summary & Grid Status Row */}
            <div className="flex items-center justify-between gap-gutter-sm">
              <div className="flex flex-col">
                <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface text-balance">
                  Daftar Kamera
                </h1>
                <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-balance">
                  {activeCount} perangkat aktif · {dataSaver ? 'Hemat kuota' : 'Standar'}
                </p>
              </div>
              <div className="flex items-center gap-gutter-xs">
                <button
                  type="button"
                  onClick={() => setLayoutMode((m) => (m === 'list' ? 'grid' : 'list'))}
                  aria-label={layoutMode === 'list' ? 'Tampilan grid multi-kamera' : 'Tampilan daftar kamera'}
                  title={layoutMode === 'list' ? 'Mode Grid' : 'Mode Daftar'}
                  className="w-8 h-8 rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center text-light-on-surface dark:text-dark-on-surface transition-colors duration-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high"
                >
                  <Icon name={layoutMode === 'list' ? 'grid_view' : 'view_agenda'} className="text-[16px]" />
                </button>
                <span className="shrink-0 whitespace-nowrap font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums px-gutter-sm py-gutter-xs rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant">
                  {cameras.length} / 3
                </span>
              </div>
            </div>

            {/* Camera List / Grid (1-3 Cameras per PRD FR-05) */}
            {cameras.length === 0 ? (
              <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg flex flex-col gap-gutter-xs">
                <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                  Belum ada kamera terpasang
                </h2>
                <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  Buka Mode Kamera di HP bekas, lalu tekan Pindai QR di kanan atas untuk menautkan kamera (maks. 3 kamera).
                </p>
              </div>
            ) : (
            <div className={layoutMode === 'grid' ? 'grid grid-cols-2 gap-gutter-sm' : 'grid grid-cols-1 gap-gutter-md'}>
              {cameras.map((cam) => {
                const isLowLight = cam.status === 'low-light' || cam.lowLightEnabled;
                const isOffline = cam.status === 'offline';

                return (
                  <button
                    key={cam.id}
                    type="button"
                    onClick={() => onSelectCamera(cam.id)}
                    className="w-full text-left rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant overflow-hidden flex flex-col transition-colors duration-state-change ease-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-outline dark:focus-visible:ring-dark-outline"
                  >
                    <div className="relative w-full aspect-video bg-light-surface-container-lowest dark:bg-dark-surface-container-lowest overflow-hidden">
                      <SimulatedFeed
                        src={cam.previewImage}
                        alt={`Pratinjau kamera ${cam.name}`}
                        lowLight={isLowLight}
                        flashlight={cam.flashlightEnabled}
                        isOffline={isOffline}
                      />

                      <div className="absolute top-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between gap-gutter-sm">
                        <span
                          role="status"
                          className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/90 text-dark-on-surface border border-dark-outline-variant font-label text-label-sm"
                        >
                          <span
                            className={`inline-block w-1.5 h-1.5 rounded-full ${
                              isOffline ? 'bg-dark-error' : isLowLight ? 'bg-warning' : 'bg-success'
                            }`}
                            aria-hidden="true"
                          />
                          <span>
                            {isOffline ? 'OFFLINE' : isLowLight && layoutMode === 'list' ? 'CAHAYA RENDAH' : 'LIVE'}
                          </span>
                        </span>
                        {layoutMode === 'list' && (
                          <span className="font-mono text-mono-sm text-dark-on-surface tabular-nums px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/85 border border-dark-outline-variant">
                            {cam.quality} · 14:32 WIB
                          </span>
                        )}
                      </div>

                      {layoutMode === 'list' && (
                        <div className="absolute bottom-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between gap-gutter-sm">
                          <span className="font-mono text-mono-sm text-dark-on-surface-variant tabular-nums">
                            {cam.lastEventText}
                          </span>
                          <span className="inline-flex items-center gap-gutter-xs font-label text-label-sm text-dark-on-surface">
                            <span>Buka 720p</span>
                            <Icon name="open_in_full" className="text-[16px]" />
                          </span>
                        </div>
                      )}
                    </div>

                    <div className={`${layoutMode === 'grid' ? 'p-gutter-sm' : 'p-gutter-md'} flex flex-col gap-gutter-sm`}>
                      <header className="flex items-center justify-between gap-gutter-sm">
                        <div className="flex flex-col min-w-0">
                          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface truncate">
                            {cam.name}
                          </h2>
                          {layoutMode === 'list' && (
                            <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                              {cam.deviceModel} ·{' '}
                              {cam.driveAuto
                                ? 'Drive Otomatis'
                                : cam.lowLightEnabled
                                  ? 'Eksposur Malam'
                                  : cam.lens === 'belakang'
                                    ? 'Kamera Belakang'
                                    : 'Kamera Depan'}
                            </span>
                          )}
                        </div>
                        <Icon
                          name="chevron_right"
                          className="text-[20px] shrink-0 text-light-on-surface-variant dark:text-dark-on-surface-variant"
                        />
                      </header>

                      {layoutMode === 'list' && (
                        <div className="pt-gutter-sm border-t border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-between gap-gutter-sm">
                        <div className="flex items-center gap-gutter-md">
                          <span className="inline-flex items-center gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                            <Icon
                              name={
                                cam.isCharging
                                  ? cam.battery >= 90
                                    ? 'battery_charging_90'
                                    : 'battery_charging_80'
                                  : 'battery_5_bar'
                              }
                              className="text-[16px]"
                            />
                            <span>{cam.battery}%</span>
                          </span>
                          <span className="inline-flex items-center gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                            <Icon name="thermostat" className="text-[16px]" />
                            <span>{cam.temperature}°C</span>
                          </span>
                        </div>
                        <span className="inline-flex items-center gap-gutter-xs font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                          <Icon
                            name={cam.networkType === 'wifi' ? 'wifi' : 'signal_cellular_alt'}
                            className="text-[16px]"
                          />
                          <span>{cam.networkLabel}</span>
                        </span>
                      </div>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
            )}
          </div>
        ) : (
          /* Mode Kamera Quick Preview Card */
          <div className="pt-gutter-md flex flex-col gap-gutter-md">
            <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg flex flex-col gap-gutter-md">
              <header className="flex items-center justify-between gap-gutter-sm">
                <h2 className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">
                  Jadikan HP Ini Kamera
                </h2>
                <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                  24 JAM
                </span>
              </header>
              <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                Aktifkan Mode Kamera pada HP Android bekas Anda, colokkan pengisi daya, lalu pindai kode QR dari HP utama.
              </p>
              <button
                type="button"
                onClick={onOpenCameraHome}
                className="w-full inline-flex items-center justify-center gap-gutter-sm px-gutter-lg py-gutter-sm min-h-[44px] rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-label text-label-lg transition-colors duration-state-change ease-state-change hover:opacity-90 active:scale-[0.98]"
              >
                <span>Buka Beranda Kamera</span>
              </button>
            </article>
          </div>
        )}
      </section>
    </div>
  );
};
