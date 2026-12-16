import React, { useEffect, useState } from 'react';
import { CameraDevice, EventClip } from '../types';
import { Icon } from '../components/Icon';
import { SimulatedFeed } from '../components/SimulatedFeed';

interface EventsGalleryScreenProps {
  clips: EventClip[];
  cameras: CameraDevice[];
  onDeleteClip: (id: string) => void;
  onShareClip: (clip: EventClip) => void;
}

export const EventsGalleryScreen: React.FC<EventsGalleryScreenProps> = ({
  clips,
  cameras,
  onDeleteClip,
  onShareClip,
}) => {
  const [filterCam, setFilterCam] = useState<string>('all');
  const [selectedId, setSelectedId] = useState<string>(clips[0]?.id ?? '');
  const [isPlaying, setIsPlaying] = useState(false);
  const [elapsedSec, setElapsedSec] = useState(14);

  const selectedClip = clips.find((c) => c.id === selectedId) ?? clips[0];
  const filteredClips =
    filterCam === 'all' ? clips : clips.filter((c) => c.cameraId === filterCam);

  useEffect(() => {
    if (!isPlaying || !selectedClip || selectedClip.type === 'photo') return;
    const timer = setInterval(() => {
      setElapsedSec((prev) => {
        if (prev >= selectedClip.durationSec) {
          setIsPlaying(false);
          return 0;
        }
        return prev + 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [isPlaying, selectedClip]);

  const handleSelectClip = (clip: EventClip) => {
    setSelectedId(clip.id);
    setIsPlaying(false);
    setElapsedSec(clip.type === 'photo' ? 0 : Math.min(14, clip.durationSec));
  };

  const formatTime = (sec: number) => {
    const m = String(Math.floor(sec / 60)).padStart(2, '0');
    const s = String(sec % 60).padStart(2, '0');
    return `${m}:${s}`;
  };

  const progressPct =
    selectedClip && selectedClip.durationSec > 0
      ? Math.min(100, Math.round((elapsedSec / selectedClip.durationSec) * 100))
      : 100;

  return (
    <div className="flex flex-col gap-gutter-lg">
      {/* Page Title */}
      <section className="flex items-start justify-between gap-gutter-sm">
        <div className="flex flex-col gap-gutter-xs">
          <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface text-balance">
            Analisis &amp; Rekaman
          </h1>
          <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
            Pemutaran ulang klip gerak &amp; arsip Drive
          </p>
        </div>
        <span className="shrink-0 whitespace-nowrap font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums px-gutter-sm py-gutter-xs rounded-full bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant">
          14 HARI
        </span>
      </section>

      {/* Featured Playback Card */}
      {selectedClip ? (
        <section aria-label="Pemutar klip terpilih" className="flex flex-col gap-gutter-sm">
          <article className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant overflow-hidden flex flex-col">
            <div className="relative w-full aspect-video bg-dark-surface-container-lowest overflow-hidden">
              <SimulatedFeed src={selectedClip.thumbnail} alt={selectedClip.title} />

              {/* Top Overlay Status */}
              <div className="absolute top-gutter-sm left-gutter-sm right-gutter-sm flex items-center justify-between gap-gutter-sm">
                <span
                  role="status"
                  className="inline-flex items-center gap-gutter-xs px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/90 text-dark-on-surface border border-dark-outline-variant font-label text-label-sm"
                >
                  <span
                    className={`inline-block w-1.5 h-1.5 rounded-full ${
                      selectedClip.syncStatus === 'DRIVE' ? 'bg-success' : 'bg-dark-primary'
                    }`}
                  />
                  <span>{selectedClip.syncStatus}</span>
                </span>
                <span className="font-mono text-mono-sm text-dark-on-surface tabular-nums px-gutter-sm py-gutter-xs rounded-full bg-dark-surface-container-lowest/85 border border-dark-outline-variant">
                  {selectedClip.resolution} · {selectedClip.timestamp}
                </span>
              </div>

              {/* Center Play/Pause Button (for video) */}
              {selectedClip.type === 'video' && (
                <button
                  type="button"
                  onClick={() => setIsPlaying((p) => !p)}
                  aria-label={isPlaying ? 'Jeda rekaman' : 'Putar rekaman'}
                  className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-12 h-12 rounded-full bg-dark-primary/95 text-dark-on-primary flex items-center justify-center transition-transform duration-state-change active:scale-95 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-dark-outline"
                >
                  <Icon
                    name={isPlaying ? 'pause' : 'play_arrow'}
                    className="text-[26px]"
                    filled
                  />
                </button>
              )}

              {/* Bottom Timeline Scrubber */}
              <div className="absolute bottom-gutter-sm left-gutter-sm right-gutter-sm flex flex-col gap-gutter-xs">
                {selectedClip.type === 'video' ? (
                  <input
                    type="range"
                    min={0}
                    max={selectedClip.durationSec || 30}
                    value={elapsedSec}
                    aria-label="Posisi pemutaran klip"
                    onChange={(e) => setElapsedSec(Number(e.target.value))}
                    className="cam-slider w-full bg-dark-surface-container-highest cursor-pointer"
                  />
                ) : (
                  <div className="w-full h-1 rounded-full bg-dark-surface-container-highest overflow-hidden">
                    <div
                      className="h-full rounded-full bg-dark-primary transition-all duration-150"
                      style={{ width: `${progressPct}%` }}
                    />
                  </div>
                )}
                <div className="flex items-center justify-between gap-gutter-sm">
                  <span className="font-mono text-mono-sm text-dark-on-surface tabular-nums">
                    {selectedClip.type === 'video'
                      ? `${formatTime(elapsedSec)} / ${selectedClip.durationLabel}`
                      : 'Foto Statis'}
                  </span>
                  <span className="font-mono text-mono-sm text-dark-on-surface-variant tabular-nums">
                    {selectedClip.type === 'video' ? 'Pra-rekam 3 dtk' : 'Resolusi Tinggi'}
                  </span>
                </div>
              </div>
            </div>

            {/* Clip Info & Actions */}
            <div className="p-gutter-md flex flex-col gap-gutter-sm">
              <header className="flex items-center justify-between gap-gutter-sm">
                <div className="flex flex-col">
                  <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                    {selectedClip.title}
                  </h2>
                  <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    {selectedClip.subtitle}
                  </span>
                </div>
              </header>

              <footer className="pt-gutter-sm border-t border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-between gap-gutter-sm">
                <button
                  type="button"
                  onClick={() => onShareClip(selectedClip)}
                  className="inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs min-h-9 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface font-label text-label-sm transition-colors duration-state-change hover:bg-light-surface-container-highest dark:hover:bg-dark-surface-container-highest"
                >
                  <Icon name="share" className="text-[16px]" />
                  <span>Bagikan</span>
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setIsPlaying(false);
                    onDeleteClip(selectedClip.id);
                  }}
                  className="inline-flex items-center gap-gutter-xs px-gutter-md py-gutter-xs min-h-9 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant text-light-error dark:text-dark-error font-label text-label-sm transition-colors duration-state-change hover:bg-light-surface-container-highest dark:hover:bg-dark-surface-container-highest"
                >
                  <Icon name="delete" className="text-[16px]" />
                  <span>Hapus</span>
                </button>
              </footer>
            </div>
          </article>
        </section>
      ) : (
        <div className="rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg text-center">
          <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Belum ada rekaman kejadian tersimpan.
          </p>
        </div>
      )}

      {/* Glanceable Analytics Strip */}
      <section aria-label="Ringkasan penyimpanan dan kejadian" className="grid grid-cols-3 gap-gutter-sm items-stretch">
        <div className="h-full rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col justify-between gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Hari Ini
          </span>
          <span className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface tabular-nums">
            {clips.length} Klip
          </span>
        </div>
        <div className="h-full rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col justify-between gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Memori HP
          </span>
          <span className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface tabular-nums">
            1,8 GB
          </span>
        </div>
        <div className="h-full rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-sm flex flex-col justify-between gap-gutter-xs">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Drive Sync
          </span>
          <span className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface tabular-nums">
            100%
          </span>
        </div>
      </section>

      {/* Camera Filter Chips & List */}
      <section aria-label="Filter kamera" className="flex flex-col gap-gutter-md">
        <div
          role="tablist"
          aria-label="Saring berdasarkan kamera"
          className="flex items-center gap-gutter-xs overflow-x-auto no-scrollbar pb-gutter-xs"
        >
          {[
            { id: 'all', label: 'Semua' },
            ...cameras.map((cam) => ({ id: cam.id, label: cam.name })),
          ].map((chip) => {
            const active = filterCam === chip.id;
            return (
              <button
                key={chip.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setFilterCam(chip.id)}
                className={`shrink-0 px-gutter-md py-gutter-xs rounded-full font-label text-label-sm transition-colors duration-state-change ${
                  active
                    ? 'bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                    : 'bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface-variant dark:text-dark-on-surface-variant'
                }`}
              >
                {chip.label}
              </button>
            );
          })}
        </div>

        {/* Event Clips List */}
        <div className="flex flex-col gap-gutter-sm">
          <div className="flex items-center justify-between gap-gutter-sm">
            <h2 className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant uppercase tracking-wider">
              Hari Ini · 15 Des 2026
            </h2>
            <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
              {filteredClips.length} Klip
            </span>
          </div>

          <div className="flex flex-col gap-gutter-sm">
            {filteredClips.map((clip) => {
              const isSelected = selectedClip?.id === clip.id;
              return (
                <button
                  key={clip.id}
                  type="button"
                  onClick={() => handleSelectClip(clip)}
                  className={`w-full text-left rounded-lg border p-gutter-sm flex items-center gap-gutter-sm transition-colors duration-state-change hover:bg-light-surface-container-high dark:hover:bg-dark-surface-container-high ${
                    isSelected
                      ? 'bg-light-surface-container-high dark:bg-dark-surface-container-high border-light-outline dark:border-dark-outline'
                      : 'bg-light-surface-container dark:bg-dark-surface-container border-light-outline-variant dark:border-dark-outline-variant'
                  }`}
                >
                  <div className="relative w-24 shrink-0 aspect-video rounded-sm overflow-hidden bg-dark-surface-container-lowest">
                    <SimulatedFeed src={clip.thumbnail} alt={clip.title} />
                    <span className="absolute bottom-1 right-1 px-1 rounded-sm bg-dark-surface-container-lowest/90 font-mono text-mono-sm text-dark-on-surface tabular-nums">
                      {clip.durationLabel}
                    </span>
                  </div>
                  <div className="flex-1 min-w-0 flex flex-col gap-gutter-xs">
                    <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface truncate">
                      {clip.cameraName}
                    </span>
                    <span className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant truncate">
                      {clip.trigger === 'motion'
                        ? clip.type === 'video'
                          ? 'Gerakan terdeteksi · Video'
                          : 'Foto resolusi tinggi'
                        : 'Rekam manual · Video'}
                    </span>
                    <div className="flex items-center gap-gutter-sm">
                      <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                        {clip.timestamp}
                      </span>
                      <span className="font-mono text-mono-sm text-light-on-surface dark:text-dark-on-surface">
                        · {clip.syncStatus === 'DRIVE' ? 'Drive' : 'Lokal'}
                      </span>
                    </div>
                  </div>
                  <Icon
                    name={clip.type === 'video' ? 'play_circle' : 'photo_camera'}
                    className="text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant shrink-0"
                  />
                </button>
              );
            })}
          </div>
        </div>
      </section>
    </div>
  );
};
