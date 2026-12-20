import React from 'react';
import { Icon } from './Icon';

interface HeaderProps {
  onScanQr: () => void;
  modeLabel?: string;
}

export const Header: React.FC<HeaderProps> = ({ onScanQr, modeLabel = 'WEBRTC · E2EE' }) => {
  return (
    <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant dark:border-dark-outline-variant px-page-margin py-gutter-md flex items-center justify-between gap-gutter-sm">
      <div className="flex items-center gap-gutter-sm">
        <div className="w-9 h-9 rounded-md overflow-hidden bg-dark-surface-container-lowest border border-light-outline-variant dark:border-dark-outline-variant flex items-center justify-center">
          <img
            src={`${import.meta.env.BASE_URL}logo-ranu-camera.jpg`}
            alt="Logo Ranu Camera"
            className="w-full h-full object-cover"
          />
        </div>
        <div className="flex flex-col">
          <span className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface tracking-tight">
            Ranu Camera
          </span>
          <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
            {modeLabel}
          </span>
        </div>
      </div>

      <button
        type="button"
        onClick={onScanQr}
        className="inline-flex items-center justify-center gap-gutter-xs px-gutter-md py-gutter-xs min-h-10 rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-label text-label-sm transition-colors duration-state-change ease-state-change hover:opacity-90 active:scale-[0.98] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-outline dark:focus-visible:ring-dark-outline"
      >
        <Icon name="qr_code_scanner" className="text-[16px]" />
        <span>Pindai QR</span>
      </button>
    </header>
  );
};
