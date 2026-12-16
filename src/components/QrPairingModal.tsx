import React, { useState } from 'react';
import { Icon } from './Icon';
import { QrMatrixSvg } from './QrMatrixSvg';

interface QrPairingModalProps {
  isOpen: boolean;
  onClose: () => void;
  cameraCount: number;
  maxCameras: number;
  onPairCamera: (name: string, model: string, code: string) => void;
}

export const QrPairingModal: React.FC<QrPairingModalProps> = ({
  isOpen,
  onClose,
  cameraCount,
  maxCameras,
  onPairCamera,
}) => {
  const [pairingCode, setPairingCode] = useState('CBK-7419');
  const [cameraName, setCameraName] = useState('Gudang Belakang');
  const [deviceModel, setDeviceModel] = useState('Vivo Y12');

  if (!isOpen) return null;

  const isAtLimit = cameraCount >= maxCameras;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (isAtLimit) return;
    onPairCamera(cameraName.trim() || 'Kamera Baru', deviceModel.trim() || 'Android HP Bekas', pairingCode);
    onClose();
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="qr-modal-title"
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/75 p-gutter-md"
    >
      <div className="w-full max-w-[370px] rounded-lg bg-light-surface-container dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant p-gutter-lg flex flex-col gap-gutter-md">
        <header className="flex items-center justify-between gap-gutter-sm">
          <div className="flex flex-col">
            <h2 id="qr-modal-title" className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">
              Pindai QR Pairing
            </h2>
            <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Maksimal {maxCameras} kamera ({cameraCount}/{maxCameras} terpasang)
            </span>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup dialog"
            className="w-9 h-9 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-high flex items-center justify-center text-light-on-surface dark:text-dark-on-surface"
          >
            <Icon name="close" className="text-[18px]" />
          </button>
        </header>

        {/* Simulated Viewfinder */}
        <div className="relative w-full aspect-square max-h-[190px] rounded-md bg-dark-surface-container-lowest border border-dark-outline-variant flex flex-col items-center justify-center gap-gutter-sm overflow-hidden">
          <div className="w-28 h-28 border-2 border-dark-primary/70 rounded-md relative flex items-center justify-center bg-white p-1.5">
            <QrMatrixSvg value={pairingCode || 'CBK-7419'} size={96} />
            <div className="absolute inset-x-0 top-1/2 h-0.5 bg-success/90" />
          </div>
          <span className="font-mono text-mono-sm text-dark-on-surface-variant">
            Arahkan ke kode QR di HP Mode Kamera
          </span>
        </div>

        {isAtLimit ? (
          <div className="rounded-md bg-light-surface-container-high dark:bg-dark-surface-container-high border border-light-outline-variant dark:border-dark-outline-variant p-gutter-md flex items-start gap-gutter-sm">
            <Icon name="info" className="text-[18px] text-warning shrink-0 mt-0.5" />
            <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Batas MVP 3 kamera aktif sudah tercapai. Putuskan tautan salah satu kamera di Pengaturan untuk menambah perangkat baru.
            </p>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="flex flex-col gap-gutter-sm">
            <label className="flex flex-col gap-gutter-xs">
              <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Kode Pairing Sekali Pakai
              </span>
              <input
                type="text"
                value={pairingCode}
                onChange={(e) => setPairingCode(e.target.value)}
                className="w-full rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant px-gutter-md py-gutter-sm font-mono text-mono-sm text-light-on-surface dark:text-dark-on-surface focus:outline-none focus:ring-2 focus:ring-dark-outline"
              />
            </label>
            <div className="grid grid-cols-2 gap-gutter-sm">
              <label className="flex flex-col gap-gutter-xs">
                <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  Nama Lokasi
                </span>
                <input
                  type="text"
                  value={cameraName}
                  onChange={(e) => setCameraName(e.target.value)}
                  className="w-full rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant px-gutter-sm py-gutter-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:outline-none focus:ring-2 focus:ring-dark-outline"
                />
              </label>
              <label className="flex flex-col gap-gutter-xs">
                <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  Perangkat
                </span>
                <input
                  type="text"
                  value={deviceModel}
                  onChange={(e) => setDeviceModel(e.target.value)}
                  className="w-full rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant dark:border-dark-outline-variant px-gutter-sm py-gutter-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:outline-none focus:ring-2 focus:ring-dark-outline"
                />
              </label>
            </div>
            <button
              type="submit"
              className="mt-gutter-xs w-full inline-flex items-center justify-center gap-gutter-sm px-gutter-lg py-gutter-sm min-h-[44px] rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-label text-label-lg transition-colors duration-state-change hover:opacity-90 active:scale-[0.98]"
            >
              <Icon name="add_link" className="text-[18px]" />
              <span>Tautkan Kamera</span>
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
